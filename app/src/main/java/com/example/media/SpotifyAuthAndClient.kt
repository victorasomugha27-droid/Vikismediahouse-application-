package com.example.media

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

private val Context.spotifyDataStore: DataStore<Preferences> by preferencesDataStore(name = "spotify_oauth_store")

data class SpotifySessionState(
    val isConfigured: Boolean = false,
    val isConnected: Boolean = false,
    val isAuthorizing: Boolean = false,
    val isSessionExpired: Boolean = false,
    val accountDisplayName: String = "",
    val accountHintEmail: String = DEFAULT_ACCOUNT_HINT,
    val currentTrackTitle: String = "",
    val currentTrackArtist: String = "",
    val currentAlbumArtUrl: String? = null,
    val isPlayingRemotely: Boolean = false,
    val volumePercent: Int = 80,
    val fallbackPlaylistUri: String = DEFAULT_PLAYLIST_URI,
    val fallbackPlaylistId: String = extractPlaylistId(DEFAULT_PLAYLIST_URI),
    val errorMessage: String? = null
) {
    companion object {
        const val DEFAULT_ACCOUNT_HINT = "victorasomugha99@gmail.com"
        const val DEFAULT_PLAYLIST_URI = "spotify:playlist:37i9dQZF1DWYkaDif7Ztb6"

        fun extractPlaylistId(uriOrId: String): String {
            val cleaned = uriOrId.trim()
            val match = Regex("""(?:spotify:playlist:|open\.spotify\.com/playlist/)([A-Za-z0-9]{10,40})""")
                .find(cleaned)
            if (match != null) return match.groupValues[1]
            return if (Regex("^[A-Za-z0-9]{10,40}$").matches(cleaned)) cleaned else "37i9dQZF1DWYkaDif7Ztb6"
        }
    }
}

class SpotifyAuthAndClient(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val appContext = context.applicationContext
    private val dataStore = appContext.spotifyDataStore

    private val clientId: String
        get() = BuildConfig.SPOTIFY_CLIENT_ID.trim()
            .takeIf { it.isNotEmpty() && !it.startsWith("MY_") }
            .orEmpty()

    private val configuredPlaylistUri: String
        get() = BuildConfig.SPOTIFY_FALLBACK_PLAYLIST_URI.trim()
            .ifEmpty { SpotifySessionState.DEFAULT_PLAYLIST_URI }

    private val _state = MutableStateFlow(
        SpotifySessionState(
            isConfigured = clientId.isNotEmpty(),
            fallbackPlaylistUri = configuredPlaylistUri,
            fallbackPlaylistId = SpotifySessionState.extractPlaylistId(configuredPlaylistUri)
        )
    )
    val state: StateFlow<SpotifySessionState> = _state.asStateFlow()

    suspend fun initialize() {
        val prefs = dataStore.data.first()
        val access = prefs[KEY_ACCESS_TOKEN].orEmpty()
        val refresh = prefs[KEY_REFRESH_TOKEN].orEmpty()
        val expiresAt = prefs[KEY_EXPIRES_AT_MS] ?: 0L
        val displayName = prefs[KEY_USER_NAME].orEmpty()
        val configured = clientId.isNotEmpty()
        val hasTokens = access.isNotEmpty() || refresh.isNotEmpty()

        _state.update {
            it.copy(
                isConfigured = configured,
                isConnected = hasTokens && System.currentTimeMillis() < expiresAt,
                isSessionExpired = hasTokens && refresh.isEmpty() && System.currentTimeMillis() >= expiresAt,
                accountDisplayName = displayName,
                fallbackPlaylistUri = configuredPlaylistUri,
                fallbackPlaylistId = SpotifySessionState.extractPlaylistId(configuredPlaylistUri)
            )
        }

        if (configured && hasTokens) {
            val validToken = getValidAccessToken()
            if (validToken != null) {
                fetchUserProfileAndPlayback(validToken)
            }
        }
    }

    /**
     * Generates a real Spotify OAuth 2.0 Authorization Code with PKCE intent.
     * No Client Secret is ever stored inside the Android app.
     */
    suspend fun buildAuthorizeIntent(): Result<Intent> {
        if (clientId.isEmpty()) {
            return Result.failure(
                IllegalStateException("Add SPOTIFY_CLIENT_ID in the AI Studio Secrets panel to enable Spotify OAuth sign-in.")
            )
        }
        val verifier = generateRandomUrlSafe(64)
        val stateNonce = generateRandomUrlSafe(24)
        val challenge = sha256Base64Url(verifier)

        dataStore.edit { prefs ->
            prefs[KEY_PKCE_VERIFIER] = verifier
            prefs[KEY_OAUTH_STATE] = stateNonce
        }

        val authUri = Uri.Builder()
            .scheme("https")
            .authority("accounts.spotify.com")
            .appendPath("authorize")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("state", stateNonce)
            .appendQueryParameter("scope", OAUTH_SCOPES)
            .build()

        _state.update { it.copy(isAuthorizing = true, errorMessage = null) }
        return Result.success(Intent(Intent.ACTION_VIEW, authUri))
    }

    suspend fun handleRedirectUri(uri: Uri): Boolean {
        if (uri.scheme != "vikismedia" || uri.host != "spotify-callback") return false
        val error = uri.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            _state.update {
                it.copy(
                    isAuthorizing = false,
                    errorMessage = "Spotify authorization cancelled or declined ($error)."
                )
            }
            return true
        }
        val code = uri.getQueryParameter("code").orEmpty()
        val returnedState = uri.getQueryParameter("state").orEmpty()
        val prefs = dataStore.data.first()
        val expectedState = prefs[KEY_OAUTH_STATE].orEmpty()
        val verifier = prefs[KEY_PKCE_VERIFIER].orEmpty()

        // Clear one-time PKCE secrets immediately
        dataStore.edit {
            it.remove(KEY_OAUTH_STATE)
            it.remove(KEY_PKCE_VERIFIER)
        }

        if (code.isBlank() || expectedState.isBlank() || returnedState != expectedState || verifier.isBlank()) {
            _state.update {
                it.copy(
                    isAuthorizing = false,
                    errorMessage = "Could not verify Spotify sign-in response. Please try connecting again."
                )
            }
            return true
        }

        val exchanged = exchangeCodeForTokens(code, verifier)
        _state.update { it.copy(isAuthorizing = false) }
        if (exchanged != null) {
            fetchUserProfileAndPlayback(exchanged)
        }
        return true
    }

    private suspend fun exchangeCodeForTokens(code: String, codeVerifier: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val form = FormBody.Builder()
                    .add("client_id", clientId)
                    .add("grant_type", "authorization_code")
                    .add("code", code)
                    .add("redirect_uri", REDIRECT_URI)
                    .add("code_verifier", codeVerifier)
                    .build()
                val req = Request.Builder()
                    .url(TOKEN_ENDPOINT)
                    .post(form)
                    .build()
                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        _state.update {
                            it.copy(
                                isConnected = false,
                                errorMessage = "Spotify token exchange failed (HTTP ${resp.code})."
                            )
                        }
                        return@withContext null
                    }
                    persistTokenJson(JSONObject(raw), preserveOldRefresh = false)
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isConnected = false,
                        errorMessage = e.localizedMessage ?: "Network error while signing into Spotify."
                    )
                }
                null
            }
        }

    suspend fun getValidAccessToken(): String? = withContext(Dispatchers.IO) {
        if (clientId.isEmpty()) return@withContext null
        val prefs = dataStore.data.first()
        val access = prefs[KEY_ACCESS_TOKEN].orEmpty()
        val refresh = prefs[KEY_REFRESH_TOKEN].orEmpty()
        val expiresAt = prefs[KEY_EXPIRES_AT_MS] ?: 0L

        if (access.isNotEmpty() && System.currentTimeMillis() + REFRESH_SKEW_MS < expiresAt) {
            return@withContext access
        }
        if (refresh.isEmpty()) {
            if (access.isNotEmpty()) {
                _state.update {
                    it.copy(
                        isConnected = false,
                        isSessionExpired = true,
                        errorMessage = "Your Spotify session expired. Tap Connect Spotify to renew."
                    )
                }
            }
            return@withContext null
        }

        // Refresh expired access token cleanly
        try {
            val form = FormBody.Builder()
                .add("client_id", clientId)
                .add("grant_type", "refresh_token")
                .add("refresh_token", refresh)
                .build()
            val req = Request.Builder()
                .url(TOKEN_ENDPOINT)
                .post(form)
                .build()
            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    _state.update {
                        it.copy(
                            isConnected = false,
                            isSessionExpired = true,
                            errorMessage = "Spotify session expired. Please reconnect your account."
                        )
                    }
                    return@withContext null
                }
                persistTokenJson(JSONObject(raw), preserveOldRefresh = true)
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun persistTokenJson(json: JSONObject, preserveOldRefresh: Boolean): String? {
        val access = json.optString("access_token").trim()
        if (access.isEmpty()) return null
        val newRefresh = json.optString("refresh_token").trim()
        val expiresInSec = json.optLong("expires_in", 3600L).coerceAtLeast(60L)
        val expiresAtMs = System.currentTimeMillis() + (expiresInSec * 1000L)

        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = access
            prefs[KEY_EXPIRES_AT_MS] = expiresAtMs
            if (newRefresh.isNotEmpty()) {
                prefs[KEY_REFRESH_TOKEN] = newRefresh
            } else if (!preserveOldRefresh) {
                prefs.remove(KEY_REFRESH_TOKEN)
            }
        }
        _state.update {
            it.copy(
                isConnected = true,
                isSessionExpired = false,
                errorMessage = null
            )
        }
        return access
    }

    suspend fun fetchUserProfileAndPlayback(tokenOverride: String? = null) = withContext(Dispatchers.IO) {
        val token = tokenOverride ?: getValidAccessToken() ?: return@withContext
        try {
            val meReq = Request.Builder()
                .url("https://api.spotify.com/v1/me")
                .header("Authorization", "Bearer $token")
                .build()
            client.newCall(meReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val obj = JSONObject(resp.body?.string().orEmpty())
                    val name = obj.optString("display_name").ifBlank { obj.optString("id") }
                    val email = obj.optString("email").ifBlank { SpotifySessionState.DEFAULT_ACCOUNT_HINT }
                    dataStore.edit { it[KEY_USER_NAME] = name }
                    _state.update {
                        it.copy(
                            isConnected = true,
                            isSessionExpired = false,
                            accountDisplayName = name,
                            accountHintEmail = email
                        )
                    }
                }
            }

            // Pull currently playing / active device state
            val playReq = Request.Builder()
                .url("https://api.spotify.com/v1/me/player")
                .header("Authorization", "Bearer $token")
                .build()
            client.newCall(playReq).execute().use { resp ->
                if (resp.code == 200) {
                    val obj = JSONObject(resp.body?.string().orEmpty())
                    val item = obj.optJSONObject("item")
                    val title = item?.optString("name").orEmpty()
                    val artistsArr = item?.optJSONArray("artists") ?: JSONArray()
                    val artist = buildList {
                        for (i in 0 until artistsArr.length()) {
                            artistsArr.optJSONObject(i)?.optString("name")?.let { if (it.isNotBlank()) add(it) }
                        }
                    }.joinToString(", ")
                    val artUrl = item?.optJSONObject("album")
                        ?.optJSONArray("images")
                        ?.optJSONObject(0)
                        ?.optString("url")
                    val deviceVol = obj.optJSONObject("device")?.optInt("volume_percent", 80) ?: 80
                    _state.update {
                        it.copy(
                            currentTrackTitle = title,
                            currentTrackArtist = artist,
                            currentAlbumArtUrl = artUrl,
                            isPlayingRemotely = obj.optBoolean("is_playing", false),
                            volumePercent = deviceVol
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Keep UI gracefully showing embedded fallback playlist
        }
    }

    suspend fun playFallbackContext(): Result<Unit> = withContext(Dispatchers.IO) {
        val token = getValidAccessToken() ?: return@withContext Result.failure(
            IllegalStateException("Connect Spotify to control playback directly on your Spotify device.")
        )
        val body = JSONObject().apply {
            put("context_uri", configuredPlaylistUri)
        }.toString().toRequestBody(JSON_MEDIA_TYPE)
        sendPlayerCommand(
            Request.Builder()
                .url("https://api.spotify.com/v1/me/player/play")
                .header("Authorization", "Bearer $token")
                .put(body)
                .build(),
            isNowPlaying = true
        )
    }

    suspend fun togglePlayPause(): Result<Unit> = withContext(Dispatchers.IO) {
        val token = getValidAccessToken() ?: return@withContext Result.failure(
            IllegalStateException("Spotify session not active.")
        )
        val currentlyPlaying = _state.value.isPlayingRemotely
        val endpoint = if (currentlyPlaying) "pause" else "play"
        sendPlayerCommand(
            Request.Builder()
                .url("https://api.spotify.com/v1/me/player/$endpoint")
                .header("Authorization", "Bearer $token")
                .put("".toRequestBody(JSON_MEDIA_TYPE))
                .build(),
            isNowPlaying = !currentlyPlaying
        )
    }

    suspend fun skipNext(): Result<Unit> = withContext(Dispatchers.IO) {
        val token = getValidAccessToken() ?: return@withContext Result.failure(
            IllegalStateException("Spotify session not active.")
        )
        val result = sendPlayerCommand(
            Request.Builder()
                .url("https://api.spotify.com/v1/me/player/next")
                .header("Authorization", "Bearer $token")
                .post("".toRequestBody(JSON_MEDIA_TYPE))
                .build(),
            isNowPlaying = true
        )
        if (result.isSuccess) fetchUserProfileAndPlayback(token)
        result
    }

    suspend fun skipPrevious(): Result<Unit> = withContext(Dispatchers.IO) {
        val token = getValidAccessToken() ?: return@withContext Result.failure(
            IllegalStateException("Spotify session not active.")
        )
        val result = sendPlayerCommand(
            Request.Builder()
                .url("https://api.spotify.com/v1/me/player/previous")
                .header("Authorization", "Bearer $token")
                .post("".toRequestBody(JSON_MEDIA_TYPE))
                .build(),
            isNowPlaying = true
        )
        if (result.isSuccess) fetchUserProfileAndPlayback(token)
        result
    }

    suspend fun setVolumePercent(volumePercent: Int): Result<Unit> = withContext(Dispatchers.IO) {
        val clamped = volumePercent.coerceIn(0, 100)
        _state.update { it.copy(volumePercent = clamped) }
        val token = getValidAccessToken() ?: return@withContext Result.success(Unit)
        sendPlayerCommand(
            Request.Builder()
                .url("https://api.spotify.com/v1/me/player/volume?volume_percent=$clamped")
                .header("Authorization", "Bearer $token")
                .put("".toRequestBody(JSON_MEDIA_TYPE))
                .build(),
            isNowPlaying = _state.value.isPlayingRemotely
        )
    }

    suspend fun disconnect() {
        dataStore.edit { it.clear() }
        _state.update {
            SpotifySessionState(
                isConfigured = clientId.isNotEmpty(),
                fallbackPlaylistUri = configuredPlaylistUri,
                fallbackPlaylistId = SpotifySessionState.extractPlaylistId(configuredPlaylistUri)
            )
        }
    }

    private fun sendPlayerCommand(request: Request, isNowPlaying: Boolean): Result<Unit> {
        return try {
            client.newCall(request).execute().use { resp ->
                when {
                    resp.isSuccessful -> {
                        _state.update { it.copy(isPlayingRemotely = isNowPlaying, errorMessage = null) }
                        Result.success(Unit)
                    }
                    resp.code == 401 -> {
                        _state.update {
                            it.copy(
                                isConnected = false,
                                isSessionExpired = true,
                                errorMessage = "Spotify session expired. Tap Connect Spotify to renew."
                            )
                        }
                        Result.failure(IllegalStateException("Spotify session expired."))
                    }
                    resp.code == 404 -> {
                        _state.update {
                            it.copy(errorMessage = "Open Spotify on this device or use the embedded playlist player below.")
                        }
                        Result.failure(IllegalStateException("No active Spotify device found."))
                    }
                    else -> {
                        _state.update {
                            it.copy(errorMessage = "Spotify playback request failed (HTTP ${resp.code}). Using embedded playlist below.")
                        }
                        Result.failure(IllegalStateException("Spotify returned HTTP ${resp.code}."))
                    }
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val REDIRECT_URI = "vikismedia://spotify-callback"
        private const val TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token"
        private const val OAUTH_SCOPES = "user-read-private user-read-email user-read-playback-state user-modify-playback-state playlist-read-private"
        private const val REFRESH_SKEW_MS = 120_000L
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private val KEY_ACCESS_TOKEN = stringPreferencesKey("spotify_access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("spotify_refresh_token")
        private val KEY_EXPIRES_AT_MS = longPreferencesKey("spotify_expires_at_ms")
        private val KEY_USER_NAME = stringPreferencesKey("spotify_user_name")
        private val KEY_PKCE_VERIFIER = stringPreferencesKey("spotify_pkce_verifier")
        private val KEY_OAUTH_STATE = stringPreferencesKey("spotify_oauth_state")

        private fun generateRandomUrlSafe(byteCount: Int): String {
            val bytes = ByteArray(byteCount)
            SecureRandom().nextBytes(bytes)
            return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        }

        private fun sha256Base64Url(value: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.US_ASCII))
            return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        }
    }
}

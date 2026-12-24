package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EnquiryCategory
import com.example.data.MediaBookmark
import com.example.data.MediaType
import com.example.data.NewsroomClient
import com.example.data.NewsroomFeedState
import com.example.data.ServiceEnquiry
import com.example.data.UiState
import com.example.data.UserNotification
import com.example.data.UserProfile
import com.example.data.VikisRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VikisViewModel(
    private val repository: VikisRepository,
    private val newsroomClient: NewsroomClient,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?,
    initialPhotoUrl: String?
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleStreamError("profile", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val bookmarksState: StateFlow<UiState<List<MediaBookmark>>> = repository.observeBookmarks(currentUserId)
        .map<List<MediaBookmark>, UiState<List<MediaBookmark>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("bookmarks", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val enquiriesState: StateFlow<UiState<List<ServiceEnquiry>>> = repository.observeEnquiries(currentUserId)
        .map<List<ServiceEnquiry>, UiState<List<ServiceEnquiry>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("enquiries", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val notificationsState: StateFlow<UiState<List<UserNotification>>> = repository.observeNotifications(currentUserId)
        .map<List<UserNotification>, UiState<List<UserNotification>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("notifications", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _newsroomState = MutableStateFlow<NewsroomFeedState>(NewsroomFeedState.Loading)
    val newsroomState: StateFlow<NewsroomFeedState> = _newsroomState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isActionLoading = MutableStateFlow(false)
    val isActionLoading: StateFlow<Boolean> = _isActionLoading.asStateFlow()

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                photoUrl = initialPhotoUrl
            )
            res.onFailure {
                _statusMessage.value = "Could not sync your profile right now: ${it.localizedMessage}"
            }
        }
        refreshNewsroom()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshNewsroom() {
        viewModelScope.launch {
            _newsroomState.value = NewsroomFeedState.Loading
            _newsroomState.value = newsroomClient.fetchPublicNewsroom()
        }
    }

    fun toggleBookmark(
        mediaId: String,
        mediaType: MediaType,
        title: String,
        subtitle: String,
        currentlySaved: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.toggleBookmark(mediaId, mediaType, title, subtitle, currentlySaved)
            result.onSuccess {
                _statusMessage.value = if (currentlySaved) "Removed from saved list." else "Saved to your account."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Unable to update saved items."
            }
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch {
            repository.removeBookmark(bookmarkId)
                .onSuccess { _statusMessage.value = "Bookmark removed." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to remove bookmark." }
        }
    }

    fun activateFreeTrial() {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.startOneMonthFreeTrial()
                .onSuccess { _statusMessage.value = "1-month free trial activated on your profile." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to activate trial." }
            _isActionLoading.value = false
        }
    }

    fun logPaymentEnquiry(note: String, contactPhone: String?) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.logPaymentEnquiry(note, contactPhone)
                .onSuccess {
                    _statusMessage.value = "Enquiry saved. Payment remains unverified until confirmed by an authorized provider."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Unable to save payment enquiry."
                }
            _isActionLoading.value = false
        }
    }

    fun submitEnquiry(
        category: EnquiryCategory,
        title: String,
        details: String,
        contactPhone: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.submitServiceEnquiry(category, title, details, contactPhone)
                .onSuccess {
                    _statusMessage.value = "Enquiry submitted pending desk review."
                    onSuccess()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Please check your enquiry details."
                }
            _isActionLoading.value = false
        }
    }

    fun updatePreferences(
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean
    ) {
        viewModelScope.launch {
            repository.updateAlertPreferences(
                prefTvAlerts = prefTvAlerts,
                prefNewsAlerts = prefNewsAlerts,
                prefRadioAlerts = prefRadioAlerts,
                prefMembershipAlerts = prefMembershipAlerts
            ).onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not save notification preference."
            }
        }
    }

    fun toggleNotificationRead(notificationId: String, currentlyRead: Boolean) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId, !currentlyRead)
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Could not update notification."
                }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
                .onSuccess { _statusMessage.value = "Notification deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not delete notification." }
        }
    }

    fun loadLatestDigest() {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.loadLatestDigestNotifications()
                .onSuccess { _statusMessage.value = "Latest editorial digest loaded into your inbox." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to load digest." }
            _isActionLoading.value = false
        }
    }

    private suspend fun handleStreamError(
        streamName: String,
        error: Throwable,
        emitError: suspend (UiState.Error) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        emitError(UiState.Error(rootError.message ?: "Unable to sync $streamName."))
    }

    private companion object {
        const val TAG = "VikisViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

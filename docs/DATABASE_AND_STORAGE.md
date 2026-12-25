# Viki’s Media House — Database, File Storage & Provider Configuration

This document describes the active data architecture, security model, backup process, and optional provider integrations for the **Viki’s Media House** Android application.

> **Deployment Separation:** This app is completely separate from `vikis-media-house-2cf.pages.dev` and does not edit or redirect that website.

---

## 1. Cloud Firestore Database

- **Edition / Database ID:** Named database configured in `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`).
- **Rule File:** `/firestore.rules` (default-deny net at root; every collection scoped strictly to `request.auth.uid`).
- **Schema Blueprint:** `/firebase-blueprint.json`
- **Local Rules Tests:** `/firestore.test.js`

### Collections

| Path | Entity | Purpose | Access |
| --- | --- | --- | --- |
| `/users/{userId}` | `UserProfile` | Member display name, email, photo URL, bio, home region, membership trial status, and alert preferences. | Owner `get`/`create`/`update`/`delete`; `list` denied. Paid status cannot be self-assigned. |
| `/users/{userId}/bookmarks/{bookmarkId}` | `MediaBookmark` | Saved news stories, TV channels, sports items, movies, radio items, and marketplace goods/services. | Owner only. |
| `/users/{userId}/follows/{followId}` | `UserFollow` | Followed football and basketball leagues and teams synced across devices. | Owner only. |
| `/users/{userId}/enquiries/{enquiryId}` | `ServiceEnquiry` | Marketplace/service enquiries and unverified payment enquiries. | Owner only; `status` locked to `SUBMITTED_PENDING_REVIEW`. |
| `/users/{userId}/notifications/{notificationId}` | `UserNotification` | In-app notification inbox items (`NEWS`, `SPORTS`, `TV`, `RADIO`, `MEMBERSHIP`, `MARKETPLACE`, `SYSTEM`). | Owner only; client updates restricted to `read` & `updatedAt`. |

### Key Security Controls

- All writes validate `userId == request.auth.uid`, field allowlists (`hasOnly`), string length bounds, and server timestamps (`<= request.time`).
- `membershipStatus` starts at `FREE`, can transition once to `TRIAL_ACTIVE`, and can record `PAYMENT_ENQUIRY_SENT`. Confirmed paid billing **must** be written by a trusted backend webhook (Paystack / Flutterwave) using the Firebase Admin SDK.
- All external URLs written to `photoUrl` and `logoUrl` must use `https://`.
- `createdAt` and ownership identifiers are immutable on update.

---

## 2. File Storage Setup (`storage.rules`)

Currently, **profile photo selection** uses Android's zero-permission **Photo Picker** (`ActivityResultContracts.PickVisualMedia`) and stores a compressed JPEG locally in private app storage (`filesDir/uploads/profile_avatar.jpg`), requiring **no** broad storage permissions.

To enable **cross-device Cloud Storage uploads** (avatars, editorial story photos, user attachments):

1. Open the **Firebase Console** for this project.
2. Enable **Storage** and choose the same region as your Firestore database.
3. Deploy `/storage.rules` (included at the workspace root):
   - `/users/{userId}/avatar/{fileName}` — private image upload (< 5 MB, `jpeg`/`png`/`webp`), owner only.
   - `/users/{userId}/uploads/{fileName}` — private upload (< 10 MB, image or PDF), owner only.
   - `/editorial/articles/{fileName}` — public read, server/Admin SDK writes only.
4. Add `implementation(libs.firebase.storage)` to `app/build.gradle.kts` (after checking `dependency-advisor`) and swap the local avatar persistence call in `AccountScreen` / `VikisRepository` to upload to `users/{uid}/avatar/profile.jpg` and store the resulting `https://` download URL in `UserProfile.photoUrl`.

---

## 3. Authentication & Password Recovery

- **Active Now:** **Google Sign-In via Jetpack Credential Manager** (`GetSignInWithGoogleOption`). New users register automatically on first sign-in, and returning users sign in securely with no password stored inside the app.
- **Password Recovery:** For Google-linked accounts, Account & Sign-In directs users straight to Google Account Recovery (`https://accounts.google.com/signin/recovery`).
- **Optional Email/Password Auth:** This workspace's auto-provisioned backend enables Google Sign-In only. If you want standalone email/password registration & Firebase password reset emails:
  1. Enable **Email/Password** in **Firebase Console → Authentication → Sign-in method**.
  2. Configure authorized email templates & action URLs.
  3. Add interactive email/password flows carefully alongside Google Sign-In (never disable zero-trust Firestore rules).

---

## 4. Backups & Disaster Recovery

1. **In-App User Export (Active Now):** Members can tap **Export My Data Backup (JSON)** inside **Account & Membership** to save a portable JSON snapshot of their profile, bookmarks, followed teams/leagues, enquiries, and notifications using Android's Storage Access Framework (`CreateDocument`).
2. **Scheduled Cloud Firestore Backups (Recommended for Production):**
   - Enable daily **Point-in-Time Recovery (PITR)** or scheduled managed exports to a Cloud Storage bucket via `gcloud firestore backups schedules create` on your GCP project.
   - Retain exports for at least 30 days in a separate region for disaster recovery.
3. **Local News & Sports Caches:**
   - `news_cache.json`, `sports_matches_cache.json`, `sports_tables_cache.json`, and `partner_market_cache.json` live inside app-private `filesDir` and automatically rebuild when network sync runs.

---

## 5. External Data Sources & Environment Keys (`.env`)

Configure optional keys via **AI Studio Secrets** (never commit secrets or hardcode them in Kotlin):

| Key | Required? | Purpose |
| --- | --- | --- |
| `NEWS_API_KEY` | Optional | Supplements the 12+ built-in public RSS feeds (Channels TV, Premium Times, Punch, Vanguard, BBC Africa/World/Tech/Sport/Entertainment, Google News Abia/Business/Lifestyle, ESPN). |
| `SPORTY_TV_SCHEDULE_URL` | Optional | Custom JSON schedule feed for additional competitions (e.g., NPFL fixtures or licensed Sporty TV feeds). |
| `SPORTY_TV_STREAM_URL` | Optional | Authorized HLS (`.m3u8`) or MP4 live stream URL played inside the in-app fullscreen player. |
| `SPOTIFY_CLIENT_ID` | Optional | PKCE OAuth Client ID for Spotify audio fallback (`vikismedia://spotify-callback`). Never store a client secret in the APK. |
| `SPOTIFY_FALLBACK_PLAYLIST_URI` | Optional | Default Spotify playlist URI for audio fallback. |

### Sports Coverage & Official Highlights Notes

- **Live Scoreboards & Tables:** Powered by public ESPN JSON endpoints covering **Premier League**, **La Liga**, **Serie A**, **Bundesliga**, **Ligue 1**, **UEFA Champions League**, **UEFA Europa League**, **Saudi Pro League**, **Belgian Pro League**, **J1 League**, **MLS**, **Africa Cup of Nations**, **CAF Champions League**, **Nigerian League (`nga.1`)**, and the **NBA** (Eastern & Western Conferences).
- **NPFL & Highlights Availability:** Free public feeds sometimes omit Nigerian league tables or licensed video highlight URLs. When a competition table or official post-match highlight video is unavailable, the app displays an honest status message rather than fabricating scores or rendering a broken player. To add full NPFL coverage and official highlight feeds, point `SPORTY_TV_SCHEDULE_URL` at a licensed provider (such as API-Football or Sportradar) returning verified `streamUrl` or `youtubeVideoId` values.

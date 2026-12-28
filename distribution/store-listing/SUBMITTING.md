# Free alternative-store submission

This repository prepares a signed Android release APK and listing files for
manual submission to third-party Android app stores. It does not create store
accounts or submit/publish the app on your behalf. Check each store's current
eligibility, fees, content rules, and file requirements before submitting.

## One-time release signing setup

The store workflow uses the release signing configuration in
`app/build.gradle.kts` (key alias `upload`). Configure these repository Actions
secrets:

- `ANDROID_UPLOAD_KEYSTORE_BASE64`: base64-encoded upload keystore
- `ANDROID_UPLOAD_STORE_PASSWORD`: keystore password
- `ANDROID_UPLOAD_KEY_PASSWORD`: key password

If there is no existing upload key, generate one on a trusted local computer:

```sh
./scripts/create-upload-key.sh
```

The script prompts for keystore details/passwords and writes the key outside the
repository at `~/.android/vikis-media-upload-key.jks` by default. Keep the
passwords in a password manager and make a secure backup before using it. Never
commit or email the keystore or passwords. Do not generate a different key for
each build; the same key is needed for future APK updates.

Add the key and its passwords as repository Actions secrets in
**Settings → Secrets and variables → Actions**:

1. Encode the keystore without printing it to a log:
   `base64 -w 0 ~/.android/vikis-media-upload-key.jks` on Linux, or
   `base64 ~/.android/vikis-media-upload-key.jks | tr -d '\n'` on macOS.
   Paste the output into `ANDROID_UPLOAD_KEYSTORE_BASE64`.
2. Set `ANDROID_UPLOAD_STORE_PASSWORD` and `ANDROID_UPLOAD_KEY_PASSWORD` to
   the passwords entered when creating the key. If the same password was used,
   set both secrets to that value.

The workflow fails before building if any signing secret is missing.

## Build the submission bundle

1. Open **Actions → Prepare Android store submission → Run workflow** on the
   latest `main` branch.
2. After it succeeds, download the `vikis-media-store-submission-*` artifact.
   The ZIP contains the signed APK, app icon, listing copy, and build version.
3. Before upload, publish a privacy policy and replace the missing
   `privacyPolicyUrl` value in `listing.json`; review the final listing and add
   screenshots in the target store's required sizes.
4. Create the developer account and submit the APK and listing materials using
   the store's own developer portal. Free-submission candidates include
   Uptodown, Aptoide, and APKPure; verify current submission terms directly with
   each store.

The APK is built with the app's existing release signing key so future updates
can be signed consistently. Do not distribute a debug APK as the store build.
F-Droid is not included as a target: it has free/open-source and build
reproducibility requirements that have not been established for this app.

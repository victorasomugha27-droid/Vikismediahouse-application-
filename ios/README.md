# Viki’s Media House for iOS

This is a native SwiftUI iOS app project, separate from the website and Android app. It requires Xcode 26 or newer and targets iOS 17 or newer. Firebase is configured from `Config/GoogleService-Info.plist`; Google Sign-In uses Firebase Auth, and new profiles are created in the Android app’s named Firestore database.

1. Open `VikisMediaHouse.xcodeproj` in Xcode.
2. Select the `VikisMediaHouse` target and set your Apple Developer team under **Signing & Capabilities**.
3. Choose an iPhone or simulator and run the app. To install on a device outside Xcode, archive and distribute it with an Apple provisioning profile.

## Build an unsigned IPA without a Mac

The repository includes a manual GitHub Actions workflow at `.github/workflows/ios-personal-build.yml`. After these files are committed and pushed:

1. In GitHub, open **Actions → Build iOS app for personal install → Run workflow**.
2. When it finishes, download the `VikisMediaHouse-unsigned-ipa` artifact.
3. On Windows, use a sideloading utility such as Sideloadly to sign that IPA with your own Apple ID and install it on your connected iPhone. Download the utility from its official site and enter Apple credentials only into the local app, never into chat or GitHub.

This workflow only compiles and packages the app; the IPA is unsigned until you sign it. Free Apple ID installs are for personal testing and generally need refreshing every 7 days. TestFlight/App Store distribution requires Apple Developer Program membership.

The app includes native Home, TV, News, Audio and Explore tabs; searchable/filterable stories with locally saved bookmarks; TV links and schedule; audio playback; and WhatsApp enquiry links. Cloud bookmark syncing, live newsroom/sports feeds, push notifications, and payment processing still need iOS-side integration. Enable the Google provider in Firebase Authentication before testing sign-in. Restrict the Firebase API key to this iOS bundle ID and the APIs the app uses in Google Cloud Console.

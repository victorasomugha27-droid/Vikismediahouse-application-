import SwiftUI
import AVKit
import FirebaseCore
import FirebaseAuth
import FirebaseFirestore
import GoogleSignIn
import UIKit

private enum Palette {
    static let ink = Color(red: 0.10, green: 0.13, blue: 0.17)
    static let muted = Color(red: 0.43, green: 0.46, blue: 0.49)
    static let gold = Color(red: 0.82, green: 0.59, blue: 0.24)
    static let canvas = Color(red: 0.97, green: 0.96, blue: 0.93)
}

private enum AppTab: String, CaseIterable {
    case home = "Home"
    case tv = "TV"
    case news = "News"
    case audio = "Audio"
    case more = "More"

    var symbol: String {
        switch self {
        case .home: "house"
        case .tv: "play.rectangle"
        case .news: "newspaper"
        case .audio: "headphones"
        case .more: "square.grid.2x2"
        }
    }
}

private struct Story: Identifiable {
    let id: String
    let section: String
    let title: String
    let summary: String
    let symbol: String
}

private struct AudioTrack: Identifiable {
    let title: String
    let subtitle: String
    let url: URL?
    var id: String { title }
}

private let stories = [
    Story(id: "abia-budget", section: "ABIA STATE", title: "Gov. Alex Otti signs ₦1.2T budget and flags off High Court", summary: "Residential housing, judicial expansion, and civil service pay updates from Umuahia.", symbol: "building.columns"),
    Story(id: "wizkid", section: "ENTERTAINMENT", title: "Wizkid passes 10B Spotify streams", summary: "Catch music updates, official videos, and the latest Afrobeats releases.", symbol: "music.note"),
    Story(id: "politics", section: "NIGERIA POLITICS", title: "APC, PDP and Labour Party 2027 alignments", summary: "Coverage on Tinubu, Atiku, Peter Obi, and Abia coalition debates.", symbol: "person.3"),
    Story(id: "football", section: "SPORTS", title: "CAF awards in Lagos: Hakimi and Sadio Mané", summary: "Super Eagles, Osimhen, Super Falcons, and the biggest football stories.", symbol: "sportscourt"),
    Story(id: "live-tv", section: "LIVE TV", title: "Channels TV, Al Jazeera and DW News", summary: "Explore live news broadcasts and music streams in Viki’s TV.", symbol: "tv")
]

private let sections: [(String, String, String)] = [
    ("Sports Hub", "Live scores, tables and highlights across NPFL, NBA, EPL, La Liga, UCL and more.", "trophy"),
    ("Movies & Videos", "Music videos, movies, and entertainment highlights.", "film"),
    ("Marketplace", "Browse partner offerings and send a direct enquiry.", "storefront"),
    ("Services", "Advertising, event coverage, jingles and digital PR.", "megaphone"),
    ("Jobs", "Explore job opportunities and application information.", "briefcase"),
    ("Radio Ads", "Ask about Don FM 103.7 and Ikoro 93.3 FM advertising.", "radio"),
    ("Notifications", "Your news, sports, TV and membership updates.", "bell"),
    ("Account & Membership", "Manage your profile, saved items, and membership.", "person.crop.circle")
]

@main
struct VikisMediaHouseApp: App {
    init() {
        FirebaseApp.configure()
    }

    var body: some Scene {
        WindowGroup {
            MainView()
                .onOpenURL { url in
                    GIDSignIn.sharedInstance.handle(url)
                }
        }
    }
}

@MainActor
private final class AuthSession: ObservableObject {
    @Published private(set) var user: FirebaseAuth.User?
    @Published var errorMessage: String?

    private let auth = Auth.auth()
    private let database = Firestore.firestore(
        database: "ai-studio-android-vikismed-fe916973-13f0-463f-9e1e-b5693bbaac66"
    )
    private var authListener: AuthStateDidChangeListenerHandle?

    init() {
        authListener = auth.addStateDidChangeListener { [weak self] _, user in
            DispatchQueue.main.async { self?.user = user }
        }
    }

    func signInWithGoogle() async {
        errorMessage = nil
        guard let clientID = FirebaseApp.app()?.options.clientID,
              let presenter = Self.topViewController() else {
            errorMessage = "Google Sign-In is not configured for this app."
            return
        }

        GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientID)
        do {
            let result = try await GIDSignIn.sharedInstance.signIn(withPresenting: presenter)
            guard let idToken = result.user.idToken?.tokenString else {
                errorMessage = "Google Sign-In did not return an ID token."
                return
            }
            let credential = GoogleAuthProvider.credential(
                withIDToken: idToken,
                accessToken: result.user.accessToken.tokenString
            )
            let authResult = try await auth.signIn(with: credential)
            try await createProfileIfNeeded(for: authResult.user)
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    func signOut() {
        do {
            try auth.signOut()
            GIDSignIn.sharedInstance.signOut()
            errorMessage = nil
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    private func createProfileIfNeeded(for user: FirebaseAuth.User) async throws {
        let profile = database.collection("users").document(user.uid)
        let snapshot = try await profile.getDocument()
        guard !snapshot.exists else { return }

        var data: [String: Any] = [
            "userId": user.uid,
            "displayName": String((user.displayName ?? "Viki Member").prefix(100)),
            "membershipStatus": "FREE",
            "prefTvAlerts": true,
            "prefNewsAlerts": true,
            "prefRadioAlerts": true,
            "prefMembershipAlerts": true,
            "prefSportsAlerts": true,
            "createdAt": FieldValue.serverTimestamp(),
            "updatedAt": FieldValue.serverTimestamp()
        ]
        if let email = user.email { data["email"] = String(email.prefix(150)) }
        if let photoURL = user.photoURL { data["photoUrl"] = String(photoURL.absoluteString.prefix(500)) }
        try await profile.setData(data)

        try await profile.collection("notifications").document("welcome_001").setData([
            "userId": user.uid,
            "title": "Welcome to Viki’s Media House",
            "body": "Inform. Educate. Entertain. Activate your 1-month free trial inside Account anytime.",
            "category": "SYSTEM",
            "read": false,
            "createdAt": FieldValue.serverTimestamp(),
            "updatedAt": FieldValue.serverTimestamp()
        ])
    }

    private static func topViewController() -> UIViewController? {
        let root = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap(\.windows)
            .first(where: \.isKeyWindow)?
            .rootViewController
        if let presented = root?.presentedViewController {
            return topViewController(from: presented)
        }
        return root
    }

    private static func topViewController(from controller: UIViewController) -> UIViewController {
        guard let presented = controller.presentedViewController else { return controller }
        return topViewController(from: presented)
    }
}

private struct MainView: View {
    @State private var selectedTab: AppTab = .home
    @State private var selectedSection: String?
    @AppStorage("savedStoryIDs") private var savedStoryIDs = ""
    @StateObject private var authSession = AuthSession()

    private var savedIDs: Set<String> {
        Set(savedStoryIDs.split(separator: ",").map(String.init))
    }

    var body: some View {
        TabView(selection: $selectedTab) {
            HomeView(open: openTab, savedIDs: savedIDs, toggleSaved: toggleSaved).tag(AppTab.home).tabItem { Label("Home", systemImage: AppTab.home.symbol) }
            TVView().tag(AppTab.tv).tabItem { Label("TV", systemImage: AppTab.tv.symbol) }
            NewsView(savedIDs: savedIDs, toggleSaved: toggleSaved).tag(AppTab.news).tabItem { Label("News", systemImage: AppTab.news.symbol) }
            AudioView().tag(AppTab.audio).tabItem { Label("Audio", systemImage: AppTab.audio.symbol) }
            MoreView(openSection: { selectedSection = $0 }).tag(AppTab.more).tabItem { Label("More", systemImage: AppTab.more.symbol) }
        }
        .tint(Palette.gold)
        .preferredColorScheme(.light)
        .sheet(item: Binding(
            get: { selectedSection.map(SectionDestination.init(title:)) },
            set: { selectedSection = $0?.title }
        )) { destination in
            SectionDetailView(title: destination.title, authSession: authSession)
        }
    }

    private func openTab(_ tab: AppTab) { selectedTab = tab }

    private func toggleSaved(_ story: Story) {
        var ids = savedIDs
        if ids.contains(story.id) { ids.remove(story.id) } else { ids.insert(story.id) }
        savedStoryIDs = ids.sorted().joined(separator: ",")
    }
}

private struct SectionDestination: Identifiable {
    let title: String
    var id: String { title }
}

private struct Page<Content: View>: View {
    let title: String
    let subtitle: String
    @ViewBuilder var content: Content

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 22) {
                    VStack(alignment: .leading, spacing: 7) {
                        Text(title).font(.system(size: 30, weight: .bold, design: .rounded)).foregroundStyle(Palette.ink)
                        Text(subtitle).font(.subheadline).foregroundStyle(Palette.muted)
                    }
                    content
                }
                .padding(20)
            }
            .background(Palette.canvas.ignoresSafeArea())
            .toolbar(.hidden, for: .navigationBar)
        }
    }
}

private struct HomeView: View {
    let open: (AppTab) -> Void
    let savedIDs: Set<String>
    let toggleSaved: (Story) -> Void

    var body: some View {
        Page(title: "Viki’s Media", subtitle: "Inform. Educate. Entertain.") {
            VStack(alignment: .leading, spacing: 16) {
                HStack {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("YOUR DAILY BRIEFING").font(.caption.weight(.bold)).tracking(1.2).foregroundStyle(Palette.gold)
                        Text("Stories that\nmove you forward.").font(.system(size: 29, weight: .bold, design: .rounded)).foregroundStyle(.white)
                    }
                    Spacer()
                    Image(systemName: "sparkles.tv").font(.system(size: 42)).foregroundStyle(Palette.gold)
                }
                Text("News, sports, music and culture — all in one place.")
                    .font(.subheadline).foregroundStyle(.white.opacity(0.78))
                Button { open(.news) } label: {
                    Label("Explore the newsroom", systemImage: "arrow.right")
                        .font(.subheadline.weight(.semibold))
                        .padding(.horizontal, 15).padding(.vertical, 11)
                        .background(Palette.gold, in: Capsule()).foregroundStyle(Palette.ink)
                }
            }
            .padding(22)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Palette.ink, in: RoundedRectangle(cornerRadius: 24))

            HStack(spacing: 10) {
                QuickTile(title: "Live TV", symbol: "play.rectangle.fill", tint: .red) { open(.tv) }
                QuickTile(title: "Listen", symbol: "headphones", tint: Palette.gold) { open(.audio) }
                QuickTile(title: "News", symbol: "newspaper.fill", tint: .blue) { open(.news) }
            }

            SectionHeading("Top stories", action: "All news")
            ForEach(stories.prefix(3)) { story in
                StoryCard(story: story, saved: savedIDs.contains(story.id)) { toggleSaved(story) }
            }

            Button { open(.more) } label: {
                HStack(spacing: 12) {
                    Image(systemName: "trophy.fill").font(.title2).foregroundStyle(Palette.gold)
                    VStack(alignment: .leading, spacing: 3) {
                        Text("Football & NBA Hub").font(.headline).foregroundStyle(Palette.ink)
                        Text("Scores, tables and highlights").font(.caption).foregroundStyle(Palette.muted)
                    }
                    Spacer()
                    Image(systemName: "chevron.right").foregroundStyle(Palette.muted)
                }
                .padding(16).background(.white, in: RoundedRectangle(cornerRadius: 18))
            }.buttonStyle(.plain)
        }
    }
}

private struct QuickTile: View {
    let title: String
    let symbol: String
    let tint: Color
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            VStack(spacing: 10) {
                Image(systemName: symbol).font(.title2).foregroundStyle(tint)
                Text(title).font(.caption.weight(.semibold)).foregroundStyle(Palette.ink)
            }
            .frame(maxWidth: .infinity).padding(.vertical, 16)
            .background(.white, in: RoundedRectangle(cornerRadius: 17))
        }.buttonStyle(.plain)
    }
}

private struct SectionHeading: View {
    let title: String
    var action: String? = nil
    init(_ title: String, action: String? = nil) { self.title = title; self.action = action }
    var body: some View {
        HStack {
            Text(title).font(.title3.bold()).foregroundStyle(Palette.ink)
            Spacer()
            if let action { Text(action).font(.caption.weight(.semibold)).foregroundStyle(Palette.gold) }
        }
    }
}

private struct StoryCard: View {
    let story: Story
    let saved: Bool
    let toggleSaved: () -> Void

    var body: some View {
        HStack(alignment: .top, spacing: 14) {
            RoundedRectangle(cornerRadius: 14)
                .fill(Palette.ink)
                .overlay(Image(systemName: story.symbol).font(.title2).foregroundStyle(Palette.gold))
                .frame(width: 72, height: 78)
            VStack(alignment: .leading, spacing: 6) {
                Text(story.section).font(.system(size: 10, weight: .bold)).tracking(1).foregroundStyle(Palette.gold)
                Text(story.title).font(.subheadline.weight(.semibold)).foregroundStyle(Palette.ink).fixedSize(horizontal: false, vertical: true)
                Text(story.summary).font(.caption).foregroundStyle(Palette.muted).lineLimit(2)
            }
            Spacer(minLength: 0)
            Button(action: toggleSaved) {
                Image(systemName: saved ? "bookmark.fill" : "bookmark")
                    .font(.subheadline).foregroundStyle(Palette.gold).padding(.top, 2)
            }.accessibilityLabel(saved ? "Remove bookmark" : "Save story")
        }
        .padding(14).background(.white, in: RoundedRectangle(cornerRadius: 18))
    }
}

private struct NewsView: View {
    let savedIDs: Set<String>
    let toggleSaved: (Story) -> Void
    @State private var category = "All"
    @State private var search = ""
    private let categories = ["All", "Abia", "Politics", "Entertainment", "Sports"]

    private var filtered: [Story] {
        stories.filter { story in
            (category == "All" || story.section.localizedCaseInsensitiveContains(category))
                && (search.isEmpty || story.title.localizedCaseInsensitiveContains(search) || story.summary.localizedCaseInsensitiveContains(search))
        }
    }

    var body: some View {
        Page(title: "Newsroom", subtitle: "Local reporting, national headlines and original perspectives.") {
            HStack {
                Image(systemName: "magnifyingglass").foregroundStyle(Palette.muted)
                TextField("Search stories", text: $search).font(.subheadline)
            }
            .padding(13).background(.white, in: RoundedRectangle(cornerRadius: 14))
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 9) {
                    ForEach(categories, id: \.self) { item in
                        Button(item) { category = item }
                            .font(.caption.weight(.semibold))
                            .padding(.horizontal, 14).padding(.vertical, 9)
                            .foregroundStyle(category == item ? .white : Palette.ink)
                            .background(category == item ? Palette.ink : .white, in: Capsule())
                    }
                }
            }
            ForEach(filtered) { story in
                StoryCard(story: story, saved: savedIDs.contains(story.id)) { toggleSaved(story) }
            }
        }
    }
}

private struct TVView: View {
    private let channels = [
        ("Channels Television Live", "Nigeria’s 24-hour news broadcast", "newspaper", "-c8LoR84Xjs"),
        ("Al Jazeera English Live", "International news coverage", "globe", "gCNeDWCI0vo"),
        ("DW News Livestream", "News from Germany and the world", "tv", "LuKwFajn37U")
    ]

    var body: some View {
        Page(title: "Viki’s TV", subtitle: "Television, live news and scheduled shows.") {
            NoticeCard(text: "Open verified live channel broadcasts in YouTube. Viki’s own scheduled programs appear below.")
            SectionHeading("Channels")
            ForEach(channels, id: \.0) { channel in
                Link(destination: URL(string: "https://www.youtube.com/watch?v=\(channel.3)")!) {
                HStack(spacing: 14) {
                    Image(systemName: channel.2).font(.title2).foregroundStyle(Palette.gold)
                        .frame(width: 50, height: 50).background(Palette.ink, in: RoundedRectangle(cornerRadius: 14))
                    VStack(alignment: .leading, spacing: 4) {
                        Text(channel.0).font(.subheadline.weight(.semibold)).foregroundStyle(Palette.ink)
                        Text(channel.1).font(.caption).foregroundStyle(Palette.muted)
                    }
                    Spacer()
                    Image(systemName: "play.circle").font(.title2).foregroundStyle(Palette.gold)
                }.padding(14).background(.white, in: RoundedRectangle(cornerRadius: 17))
                }.buttonStyle(.plain)
            }
            SectionHeading("Today’s schedule")
            ScheduleRow(time: "07:00 WAT", title: "Morning Abia Briefing", category: "Newsdesk")
            ScheduleRow(time: "09:00 WAT", title: "Nigeria Economic Digest", category: "National Desk")
            ScheduleRow(time: "12:30 WAT", title: "Made in Aba Trade Watch", category: "Business Desk")
            ScheduleRow(time: "15:00 WAT", title: "Agro Horizon Report", category: "Agriculture Desk")
            ScheduleRow(time: "17:00 WAT", title: "Sports Arena Africa", category: "Sports Desk")
            ScheduleRow(time: "19:30 WAT", title: "Prime Dialogue & Live Studio", category: "Flagship Desk")
            ScheduleRow(time: "21:00 WAT", title: "Nollywood & Music Roundup", category: "Entertainment Desk")
        }
    }
}

private struct ScheduleRow: View {
    let time: String
    let title: String
    let category: String
    var body: some View {
        HStack(spacing: 14) {
            Text(time).font(.subheadline.bold()).monospacedDigit().foregroundStyle(Palette.gold)
            VStack(alignment: .leading, spacing: 3) {
                Text(title).font(.subheadline.weight(.semibold)).foregroundStyle(Palette.ink)
                Text(category).font(.caption).foregroundStyle(Palette.muted)
            }
            Spacer()
        }.padding(15).background(.white, in: RoundedRectangle(cornerRadius: 15))
    }
}

private struct AudioView: View {
    @State private var player: AVPlayer?
    @State private var playing: String?
    @State private var unavailableTrack: String?
    private let tracks: [AudioTrack] = [
        AudioTrack(title: "Radio Paradise Live Mix", subtitle: "Listener-supported · Free radio", url: URL(string: "https://stream.radioparadise.com/aac-128")),
        AudioTrack(title: "Sunset Drive Instrumental", subtitle: "Free MP3 · Upbeat groove", url: URL(string: "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")),
        AudioTrack(title: "Evening Lounge Breeze", subtitle: "Free MP3 · Relaxed", url: URL(string: "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3")),
        AudioTrack(title: "Emerald Horizon Beat", subtitle: "Free MP3 · Focus & flow", url: URL(string: "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"))
    ]

    var body: some View {
        Page(title: "Audio Lounge", subtitle: "Radio, music discoveries and audio updates.") {
            NoticeCard(text: "Choose an available station to play. Streams that are not configured are clearly marked rather than replaced with a broken player.")
            ForEach(tracks) { track in
                Button { togglePlayback(track) } label: {
                    HStack(spacing: 14) {
                        Image(systemName: playing == track.title ? "pause.fill" : "play.fill")
                            .font(.headline).foregroundStyle(Palette.gold)
                            .frame(width: 48, height: 48).background(Palette.ink, in: Circle())
                        VStack(alignment: .leading, spacing: 4) {
                            Text(track.title).font(.subheadline.weight(.semibold)).foregroundStyle(Palette.ink)
                            Text(track.subtitle).font(.caption).foregroundStyle(Palette.muted)
                        }
                        Spacer()
                        Image(systemName: "waveform").foregroundStyle(Palette.gold.opacity(0.8))
                    }.padding(14).background(.white, in: RoundedRectangle(cornerRadius: 17))
                }.buttonStyle(.plain)
            }
            if let unavailableTrack {
                Text("Unable to play \(unavailableTrack). Check your connection and try again.")
                    .font(.caption).foregroundStyle(.red)
            }
        }
        .onDisappear {
            player?.pause()
            player = nil
            playing = nil
        }
    }

    private func togglePlayback(_ track: AudioTrack) {
        unavailableTrack = nil
        if playing == track.title {
            player?.pause()
            playing = nil
            return
        }
        guard let url = track.url else {
            unavailableTrack = track.title
            return
        }
        player?.pause()
        let nextPlayer = AVPlayer(url: url)
        player = nextPlayer
        playing = track.title
        nextPlayer.play()
    }
}

private struct MoreView: View {
    let openSection: (String) -> Void
    var body: some View {
        Page(title: "Explore", subtitle: "Everything from Viki’s Media House, together.") {
            ForEach(sections, id: \.0) { item in
                Button { openSection(item.0) } label: {
                    HStack(spacing: 14) {
                        Image(systemName: item.2).font(.title3).foregroundStyle(Palette.gold)
                            .frame(width: 45, height: 45).background(Palette.ink, in: RoundedRectangle(cornerRadius: 13))
                        VStack(alignment: .leading, spacing: 4) {
                            Text(item.0).font(.subheadline.weight(.semibold)).foregroundStyle(Palette.ink)
                            Text(item.1).font(.caption).foregroundStyle(Palette.muted).multilineTextAlignment(.leading).lineLimit(2)
                        }
                        Spacer()
                        Image(systemName: "chevron.right").font(.caption.bold()).foregroundStyle(Palette.muted)
                    }.padding(13).background(.white, in: RoundedRectangle(cornerRadius: 17))
                }.buttonStyle(.plain)
            }
            VStack(alignment: .leading, spacing: 8) {
                Text("Viki’s Media House").font(.headline).foregroundStyle(.white)
                Text("Inform. Educate. Entertain.").font(.subheadline).foregroundStyle(.white.opacity(0.75))
                Text("Membership · ₦2,000 / month").font(.caption.weight(.semibold)).foregroundStyle(Palette.gold)
            }.frame(maxWidth: .infinity, alignment: .leading).padding(18).background(Palette.ink, in: RoundedRectangle(cornerRadius: 18))
        }
    }
}

private struct SectionDetailView: View {
    let title: String
    @ObservedObject var authSession: AuthSession

    var body: some View {
        Page(title: title, subtitle: detail(for: title)) {
            if title == "Sports Hub" {
                NoticeCard(text: "Follow football and basketball updates, fixtures, results, standings and league news.")
                ForEach(["NPFL · Nigeria", "NBA · East & West", "Premier League", "La Liga", "UEFA Champions League", "Saudi Pro League"], id: \.self) { league in
                    Label(league, systemImage: "sportscourt").font(.subheadline.weight(.medium))
                        .foregroundStyle(Palette.ink).padding(15).frame(maxWidth: .infinity, alignment: .leading)
                        .background(.white, in: RoundedRectangle(cornerRadius: 14))
                }
            } else {
                NoticeCard(text: detail(for: title))
                if title == "Marketplace" || title == "Services" || title == "Jobs" || title == "Radio Ads" {
                    Link(destination: URL(string: "https://wa.me/2349017134610?text=Hello%20Viki%27s%20Media%20House%2C%20I%20would%20like%20to%20enquire%20about%20\(title.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? title).")!) {
                        Label("Enquire on WhatsApp", systemImage: "message.fill")
                            .font(.subheadline.weight(.semibold)).frame(maxWidth: .infinity).padding(15)
                            .background(Palette.gold, in: RoundedRectangle(cornerRadius: 14)).foregroundStyle(Palette.ink)
                    }
                }
                if title == "Account & Membership" {
                    VStack(alignment: .leading, spacing: 12) {
                        Text("Membership offers a 1-month free trial, then ₦2,000/month. Payments are not marked confirmed until verified by a payment provider.")
                            .font(.caption).foregroundStyle(Palette.muted)
                        if let user = authSession.user {
                            Label(user.displayName ?? user.email ?? "Signed in", systemImage: "person.crop.circle.fill")
                                .font(.subheadline.weight(.semibold)).foregroundStyle(Palette.ink)
                            Button("Sign out", systemImage: "rectangle.portrait.and.arrow.right") {
                                authSession.signOut()
                            }
                            .font(.subheadline.weight(.semibold)).tint(Palette.gold)
                        } else {
                            Button {
                                Task { await authSession.signInWithGoogle() }
                            } label: {
                                Label("Continue with Google", systemImage: "g.circle.fill")
                                    .font(.subheadline.weight(.semibold)).frame(maxWidth: .infinity).padding(15)
                                    .background(Palette.ink, in: RoundedRectangle(cornerRadius: 14))
                                    .foregroundStyle(.white)
                            }
                        }
                        if let error = authSession.errorMessage {
                            Text(error).font(.caption).foregroundStyle(.red)
                        }
                    }
                }
            }
        }
    }

    private func detail(for title: String) -> String {
        sections.first(where: { $0.0 == title })?.1 ?? "Explore Viki’s Media House."
    }
}

private struct NoticeCard: View {
    let text: String
    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Image(systemName: "info.circle.fill").foregroundStyle(Palette.gold)
            Text(text).font(.caption).foregroundStyle(Palette.muted).fixedSize(horizontal: false, vertical: true)
        }.frame(maxWidth: .infinity, alignment: .leading).padding(14)
            .background(.white, in: RoundedRectangle(cornerRadius: 15))
    }
}

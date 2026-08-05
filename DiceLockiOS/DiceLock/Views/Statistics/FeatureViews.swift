import SwiftUI
import SwiftData

struct StatisticsView: View {
    @Environment(\.modelContext) private var modelContext
    @State private var period = "Daily"
    @State private var unlocks: [UnlockRecordModel] = []

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    header("Statistics")
                    Picker("Period", selection: $period) {
                        Text("Daily").tag("Daily")
                        Text("Weekly").tag("Weekly")
                        Text("Monthly").tag("Monthly")
                    }
                    .pickerStyle(.segmented)

                    GlassCard {
                        VStack(alignment: .leading, spacing: 12) {
                            Text("Most Used App").font(.headline)
                            Text(mostUsedApp)
                            Text("Total Rolls").font(.headline)
                            Text("\(unlocks.count)")
                        }
                    }

                    GlassCard {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("Recent Activity").font(.headline)
                            ForEach(unlocks.prefix(10), id: \.timestamp) { record in
                                HStack {
                                    Text(record.timestamp.formatted(date: .abbreviated, time: .shortened))
                                    Spacer()
                                    Text(record.selectedPackageId)
                                }
                                .font(.footnote)
                            }
                        }
                    }
                }
                .padding(24)
            }
        }
        .onAppear(perform: load)
    }

    private var mostUsedApp: String {
        let grouped = Dictionary(grouping: unlocks, by: \.selectedPackageId)
        return grouped.max(by: { $0.value.count < $1.value.count })?.key ?? "—"
    }

    private func load() {
        unlocks = (try? modelContext.fetch(FetchDescriptor<UnlockRecordModel>(
            sortBy: [SortDescriptor(\.timestamp, order: .reverse)]
        ))) ?? []
    }

    private func header(_ title: String) -> some View {
        Text(title).font(.largeTitle.bold()).frame(maxWidth: .infinity, alignment: .leading)
    }
}

struct AchievementsView: View {
    @Query(sort: \AchievementModel.title) private var achievements: [AchievementModel]

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    Text("Achievements").font(.largeTitle.bold()).frame(maxWidth: .infinity, alignment: .leading)
                    ForEach(achievements, id: \.id) { item in
                        GlassCard {
                            VStack(alignment: .leading, spacing: 6) {
                                Text(item.title).font(.title3.bold())
                                Text(item.achievementDescription)
                                Text(item.unlockedAt == nil ? "Locked" : "Unlocked ✓")
                                    .foregroundStyle(DiceTheme.accent)
                            }
                        }
                    }
                }
                .padding(24)
            }
        }
    }
}

struct SettingsView: View {
    @ObservedObject var settingsStore: SettingsStore

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 12) {
                    Text("Settings").font(.largeTitle.bold()).frame(maxWidth: .infinity, alignment: .leading)
                    toggleRow("Dark Mode", settingsStore.settings.darkMode) {
                        settingsStore.update { $0.darkMode.toggle() }
                    }
                    toggleRow("Smart Mode", settingsStore.settings.smartModeEnabled) {
                        settingsStore.update { $0.smartModeEnabled.toggle() }
                    }
                    toggleRow("Sound", settingsStore.settings.soundEnabled) {
                        settingsStore.update { $0.soundEnabled.toggle() }
                    }
                    toggleRow("Vibration", settingsStore.settings.vibrationEnabled) {
                        settingsStore.update { $0.vibrationEnabled.toggle() }
                    }
                    toggleRow("Daily Reminder", settingsStore.settings.dailyReminderEnabled) {
                        settingsStore.update { $0.dailyReminderEnabled.toggle() }
                        NotificationScheduler.shared.scheduleDailyReminders(enabled: settingsStore.settings.dailyReminderEnabled)
                    }
                    toggleRow("Challenge Mode", settingsStore.settings.challengeModeEnabled) {
                        settingsStore.update { $0.challengeModeEnabled.toggle() }
                    }
                    toggleRow("Premium (demo)", settingsStore.settings.premiumEnabled) {
                        settingsStore.update { $0.premiumEnabled.toggle() }
                    }
                    GlassCard {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("Premium Features").font(.headline)
                            Text("• Roll Again once/day")
                            Text("• Custom dice themes")
                            Text("• Cloud sync & profiles")
                        }
                    }
                }
                .padding(24)
            }
        }
    }

    private func toggleRow(_ title: String, _ isOn: Bool, action: @escaping () -> Void) -> some View {
        GlassCard {
            Toggle(title, isOn: Binding(get: { isOn }, set: { _ in action() }))
                .font(.headline)
        }
    }
}

struct ChallengeView: View {
    @State private var steps = 0
    @State private var answer = ""
    @State private var quoteRemaining = 30
    @State private var breathingRemaining = 120
    @State private var reps = 0
    let a = Int.random(in: 5...14)
    let b = Int.random(in: 5...14)

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    Text("Challenge Mode").font(.largeTitle.bold()).frame(maxWidth: .infinity, alignment: .leading)
                    challengeCard("Walk 500 steps", "Steps: \(steps)/500") {
                        steps = min(500, steps + 50)
                    } done: steps >= 500
                    challengeCard("Quick Math", "What is \(a) + \(b)?") {
                        EmptyView()
                    } done: Int(answer) == a + b
                    TextField("Answer", text: $answer)
                        .textFieldStyle(.roundedBorder)
                    challengeCard("Read quote 30s", "\(quoteRemaining)s remaining") {
                        EmptyView()
                    } done: quoteRemaining == 0
                    challengeCard("Breathing 2 min", "\(breathingRemaining)s remaining") {
                        EmptyView()
                    } done: breathingRemaining == 0
                    challengeCard("10 push-ups", "Reps: \(reps)/10") {
                        reps = min(10, reps + 1)
                    } done: reps >= 10
                }
                .padding(24)
            }
        }
        .onReceive(Timer.publish(every: 1, on: .main, in: .common).autoconnect()) { _ in
            if quoteRemaining > 0 { quoteRemaining -= 1 }
            if breathingRemaining > 0 { breathingRemaining -= 1 }
        }
    }

    private func challengeCard<C: View>(_ title: String, _ subtitle: String, @ViewBuilder action: () -> C, done: Bool) -> some View {
        GlassCard {
            VStack(alignment: .leading, spacing: 8) {
                Text(title).font(.headline)
                Text(subtitle)
                action()
                if done {
                    Text("Extra roll earned ✓").foregroundStyle(DiceTheme.teal)
                }
            }
        }
    }
}

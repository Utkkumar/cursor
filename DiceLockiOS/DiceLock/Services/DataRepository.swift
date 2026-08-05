import Foundation
import SwiftData
import UserNotifications

@MainActor
final class SettingsStore: ObservableObject {
    @Published var settings: UserSettings {
        didSet { persist() }
    }

    private let defaults = UserDefaults.standard
    private enum Keys {
        static let prefix = "dicelock.settings."
    }

    init() {
        settings = UserSettings(
            darkMode: defaults.object(forKey: Keys.prefix + "darkMode") as? Bool ?? true,
            useMaterialYou: defaults.object(forKey: Keys.prefix + "materialYou") as? Bool ?? true,
            animationSpeed: defaults.object(forKey: Keys.prefix + "animationSpeed") as? Double ?? 1,
            diceTheme: defaults.string(forKey: Keys.prefix + "diceTheme") ?? "classic",
            soundEnabled: defaults.object(forKey: Keys.prefix + "sound") as? Bool ?? true,
            vibrationEnabled: defaults.object(forKey: Keys.prefix + "vibration") as? Bool ?? true,
            dailyReminderEnabled: defaults.object(forKey: Keys.prefix + "dailyReminder") as? Bool ?? true,
            smartModeEnabled: defaults.object(forKey: Keys.prefix + "smartMode") as? Bool ?? false,
            onboardingCompleted: defaults.object(forKey: Keys.prefix + "onboarding") as? Bool ?? false,
            setupCompleted: defaults.object(forKey: Keys.prefix + "setup") as? Bool ?? false,
            premiumEnabled: defaults.object(forKey: Keys.prefix + "premium") as? Bool ?? false,
            rollAgainUsedToday: defaults.object(forKey: Keys.prefix + "rollAgain") as? Bool ?? false,
            challengeModeEnabled: defaults.object(forKey: Keys.prefix + "challenge") as? Bool ?? false
        )
    }

    func update(_ transform: (inout UserSettings) -> Void) {
        var copy = settings
        transform(&copy)
        settings = copy
    }

    private func persist() {
        defaults.set(settings.darkMode, forKey: Keys.prefix + "darkMode")
        defaults.set(settings.useMaterialYou, forKey: Keys.prefix + "materialYou")
        defaults.set(settings.animationSpeed, forKey: Keys.prefix + "animationSpeed")
        defaults.set(settings.diceTheme, forKey: Keys.prefix + "diceTheme")
        defaults.set(settings.soundEnabled, forKey: Keys.prefix + "sound")
        defaults.set(settings.vibrationEnabled, forKey: Keys.prefix + "vibration")
        defaults.set(settings.dailyReminderEnabled, forKey: Keys.prefix + "dailyReminder")
        defaults.set(settings.smartModeEnabled, forKey: Keys.prefix + "smartMode")
        defaults.set(settings.onboardingCompleted, forKey: Keys.prefix + "onboarding")
        defaults.set(settings.setupCompleted, forKey: Keys.prefix + "setup")
        defaults.set(settings.premiumEnabled, forKey: Keys.prefix + "premium")
        defaults.set(settings.rollAgainUsedToday, forKey: Keys.prefix + "rollAgain")
        defaults.set(settings.challengeModeEnabled, forKey: Keys.prefix + "challenge")
    }
}

@MainActor
final class NotificationScheduler {
    static let shared = NotificationScheduler()

    func requestAuthorization() async -> Bool {
        await withCheckedContinuation { continuation in
            UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge]) { granted, _ in
                continuation.resume(returning: granted)
            }
        }
    }

    func scheduleDailyReminders(enabled: Bool) {
        UNUserNotificationCenter.current().removeAllPendingNotificationRequests()
        guard enabled else { return }

        schedule(id: "morning", hour: 8, title: "Good luck!", body: "Let's keep screen time under control.")
        schedule(id: "night", hour: 21, title: "Nice work today!", body: "You saved time with DiceLock.")
    }

    private func schedule(id: String, hour: Int, title: String, body: String) {
        var date = DateComponents()
        date.hour = hour
        date.minute = 0

        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body

        let trigger = UNCalendarNotificationTrigger(dateMatching: date, repeats: true)
        let request = UNNotificationRequest(identifier: id, content: content, trigger: trigger)
        UNUserNotificationCenter.current().add(request)
    }
}

@MainActor
final class DataRepository: ObservableObject {
    let modelContext: ModelContext
    private let diceRoller = SecureDiceRoller()

    init(modelContext: ModelContext) {
        self.modelContext = modelContext
    }

    func fetchApps() throws -> [ControlledAppModel] {
        let descriptor = FetchDescriptor<ControlledAppModel>(
            sortBy: [SortDescriptor(\.diceGroupIndex), SortDescriptor(\.diceNumber)]
        )
        return try modelContext.fetch(descriptor)
    }

    func enabledApps() throws -> [ControlledAppModel] {
        try fetchApps().filter(\.isEnabled)
    }

    func saveSelectedApps(_ items: [AppCatalogItem]) throws {
        let assignments = DiceAssigner.assignDiceNumbers(for: items.map(\.id))
        for (index, item) in items.enumerated() {
            let assignment = assignments[index]
            let model = ControlledAppModel(
                packageId: item.id,
                appName: item.name,
                diceGroupIndex: assignment.group,
                diceNumber: assignment.number,
                urlScheme: item.urlScheme
            )
            modelContext.insert(model)
        }
        try modelContext.save()
    }

    func updateAllocations(_ map: [String: Int]) throws {
        let apps = try fetchApps()
        for app in apps {
            if let minutes = map[app.packageId] {
                app.dailyAllocationMinutes = minutes
                app.remainingMinutes = max(0, minutes - app.usedMinutesToday)
            }
        }
        try modelContext.save()
    }

    func roll(requestedPackageId: String, smartMode: Bool) throws -> DiceRollResult {
        let apps = try fetchApps()
        guard let requested = apps.first(where: { $0.packageId == requestedPackageId }) else {
            throw NSError(domain: "DiceLock", code: 1)
        }
        let groupApps = apps.filter { $0.diceGroupIndex == requested.diceGroupIndex && $0.isEnabled }
        let eligible = groupApps.filter { $0.remainingMinutes > 0 }
        let pool = eligible.isEmpty ? groupApps : eligible
        let selected = diceRoller.weightedRoll(apps: pool, smartMode: smartMode)
        return DiceRollResult(
            requestedPackageId: requestedPackageId,
            selectedApp: selected,
            diceGroupIndex: requested.diceGroupIndex,
            diceResult: selected.diceNumber,
            grantedMinutes: selected.remainingMinutes
        )
    }

    func recordUnlock(_ result: DiceRollResult) throws {
        modelContext.insert(
            UnlockRecordModel(
                requestedPackageId: result.requestedPackageId,
                selectedPackageId: result.selectedApp.packageId,
                diceGroupIndex: result.diceGroupIndex,
                diceResult: result.diceResult,
                grantedMinutes: result.grantedMinutes
            )
        )

        let today = DateUtils.todayKey()
        let descriptor = FetchDescriptor<DailyUsageModel>(predicate: #Predicate { $0.dateKey == today })
        let usage = try modelContext.fetch(descriptor).first ?? DailyUsageModel(dateKey: today)
        if usage.modelContext == nil { modelContext.insert(usage) }
        usage.unlockCount += 1

        let statsDescriptor = FetchDescriptor<LifetimeStatsModel>()
        let stats = try modelContext.fetch(statsDescriptor).first ?? LifetimeStatsModel()
        if stats.modelContext == nil { modelContext.insert(stats) }
        stats.totalRolls += 1

        try modelContext.save()
        try evaluateAchievements()
    }

    func consumeMinutes(packageId: String, minutes: Int) throws {
        guard let app = try fetchApps().first(where: { $0.packageId == packageId }) else { return }
        app.usedMinutesToday = min(app.dailyAllocationMinutes, app.usedMinutesToday + minutes)
        app.remainingMinutes = max(0, app.dailyAllocationMinutes - app.usedMinutesToday)

        let today = DateUtils.todayKey()
        let descriptor = FetchDescriptor<DailyUsageModel>(predicate: #Predicate { $0.dateKey == today })
        let usage = try modelContext.fetch(descriptor).first ?? DailyUsageModel(dateKey: today)
        if usage.modelContext == nil { modelContext.insert(usage) }
        usage.totalScreenTimeMinutes += minutes

        try modelContext.save()
    }

    func resetDailyLimits() throws {
        for app in try fetchApps() {
            app.remainingMinutes = app.dailyAllocationMinutes
            app.usedMinutesToday = 0
        }
        try modelContext.save()
    }

    func seedAchievementsIfNeeded() throws {
        let descriptor = FetchDescriptor<AchievementModel>()
        guard try modelContext.fetch(descriptor).isEmpty else { return }
        let defaults = [
            AchievementModel(id: "first_roll", title: "First Roll", achievementDescription: "Complete your first dice roll.", iconName: "dice"),
            AchievementModel(id: "streak_3", title: "3 Day Streak", achievementDescription: "Stay in control for 3 days.", iconName: "flame"),
            AchievementModel(id: "streak_7", title: "7 Day Streak", achievementDescription: "One full week of mindful usage.", iconName: "flame.fill"),
            AchievementModel(id: "no_social_today", title: "No Social Media Today", achievementDescription: "Skip social apps for a full day.", iconName: "shield"),
            AchievementModel(id: "saved_10_hours", title: "Saved 10 Hours", achievementDescription: "Reclaim 10 hours from distractions.", iconName: "clock"),
            AchievementModel(id: "saved_100_hours", title: "Saved 100 Hours", achievementDescription: "A century of hours saved.", iconName: "trophy"),
        ]
        defaults.forEach { modelContext.insert($0) }
        try modelContext.save()
    }

    private func evaluateAchievements() throws {
        let stats = try modelContext.fetch(FetchDescriptor<LifetimeStatsModel>()).first
        let unlocks = try modelContext.fetch(FetchDescriptor<UnlockRecordModel>())
        let achievements = try modelContext.fetch(FetchDescriptor<AchievementModel>())
        if unlocks.count >= 1 { unlock(id: "first_roll", in: achievements) }
        if (stats?.totalHoursSaved ?? 0) >= 10 { unlock(id: "saved_10_hours", in: achievements) }
        if (stats?.totalHoursSaved ?? 0) >= 100 { unlock(id: "saved_100_hours", in: achievements) }
        if (stats?.currentStreak ?? 0) >= 3 { unlock(id: "streak_3", in: achievements) }
        if (stats?.currentStreak ?? 0) >= 7 { unlock(id: "streak_7", in: achievements) }
        try modelContext.save()
    }

    private func unlock(id: String, in achievements: [AchievementModel]) {
        guard let item = achievements.first(where: { $0.id == id }), item.unlockedAt == nil else { return }
        item.unlockedAt = .now
    }
}

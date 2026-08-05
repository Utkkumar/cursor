import Foundation
import SwiftData

@Model
final class ControlledAppModel {
    @Attribute(.unique) var packageId: String
    var appName: String
    var diceGroupIndex: Int
    var diceNumber: Int
    var dailyAllocationMinutes: Int
    var remainingMinutes: Int
    var usedMinutesToday: Int
    var isEnabled: Bool
    var urlScheme: String?

    init(
        packageId: String,
        appName: String,
        diceGroupIndex: Int,
        diceNumber: Int,
        dailyAllocationMinutes: Int = 30,
        remainingMinutes: Int = 30,
        usedMinutesToday: Int = 0,
        isEnabled: Bool = true,
        urlScheme: String? = nil
    ) {
        self.packageId = packageId
        self.appName = appName
        self.diceGroupIndex = diceGroupIndex
        self.diceNumber = diceNumber
        self.dailyAllocationMinutes = dailyAllocationMinutes
        self.remainingMinutes = remainingMinutes
        self.usedMinutesToday = usedMinutesToday
        self.isEnabled = isEnabled
        self.urlScheme = urlScheme
    }
}

@Model
final class UnlockRecordModel {
    var timestamp: Date
    var requestedPackageId: String
    var selectedPackageId: String
    var diceGroupIndex: Int
    var diceResult: Int
    var grantedMinutes: Int

    init(
        timestamp: Date = .now,
        requestedPackageId: String,
        selectedPackageId: String,
        diceGroupIndex: Int,
        diceResult: Int,
        grantedMinutes: Int
    ) {
        self.timestamp = timestamp
        self.requestedPackageId = requestedPackageId
        self.selectedPackageId = selectedPackageId
        self.diceGroupIndex = diceGroupIndex
        self.diceResult = diceResult
        self.grantedMinutes = grantedMinutes
    }
}

@Model
final class DailyUsageModel {
    @Attribute(.unique) var dateKey: String
    var totalScreenTimeMinutes: Int
    var unlockCount: Int
    var hoursSaved: Double

    init(dateKey: String, totalScreenTimeMinutes: Int = 0, unlockCount: Int = 0, hoursSaved: Double = 0) {
        self.dateKey = dateKey
        self.totalScreenTimeMinutes = totalScreenTimeMinutes
        self.unlockCount = unlockCount
        self.hoursSaved = hoursSaved
    }
}

@Model
final class AchievementModel {
    @Attribute(.unique) var id: String
    var title: String
    var achievementDescription: String
    var unlockedAt: Date?
    var iconName: String

    init(id: String, title: String, achievementDescription: String, unlockedAt: Date? = nil, iconName: String) {
        self.id = id
        self.title = title
        self.achievementDescription = achievementDescription
        self.unlockedAt = unlockedAt
        self.iconName = iconName
    }
}

@Model
final class LifetimeStatsModel {
    @Attribute(.unique) var id: String
    var totalHoursSaved: Double
    var longestStreak: Int
    var currentStreak: Int
    var totalRolls: Int

    init(
        id: String = "lifetime",
        totalHoursSaved: Double = 0,
        longestStreak: Int = 0,
        currentStreak: Int = 0,
        totalRolls: Int = 0
    ) {
        self.id = id
        self.totalHoursSaved = totalHoursSaved
        self.longestStreak = longestStreak
        self.currentStreak = currentStreak
        self.totalRolls = totalRolls
    }
}

struct AppCatalogItem: Identifiable, Hashable {
    let id: String
    let name: String
    let urlScheme: String?

    static let popularApps: [AppCatalogItem] = [
        AppCatalogItem(id: "com.burbn.instagram", name: "Instagram", urlScheme: "instagram://"),
        AppCatalogItem(id: "com.facebook.Facebook", name: "Facebook", urlScheme: "fb://"),
        AppCatalogItem(id: "com.google.ios.youtube", name: "YouTube", urlScheme: "youtube://"),
        AppCatalogItem(id: "com.atebits.Tweetie2", name: "X", urlScheme: "twitter://"),
        AppCatalogItem(id: "com.reddit.Reddit", name: "Reddit", urlScheme: "reddit://"),
        AppCatalogItem(id: "com.toyopagroup.picaboo", name: "Snapchat", urlScheme: "snapchat://"),
        AppCatalogItem(id: "net.whatsapp.WhatsApp", name: "WhatsApp", urlScheme: "whatsapp://"),
        AppCatalogItem(id: "com.burbn.barcelona", name: "Threads", urlScheme: "barcelona://"),
        AppCatalogItem(id: "com.zhiliaoapp.musically", name: "TikTok", urlScheme: "tiktok://"),
        AppCatalogItem(id: "com.hammerandchisel.discord", name: "Discord", urlScheme: "discord://"),
        AppCatalogItem(id: "com.linkedin.LinkedIn", name: "LinkedIn", urlScheme: "linkedin://"),
        AppCatalogItem(id: "com.netflix.Netflix", name: "Netflix", urlScheme: "nflx://"),
    ]
}

struct DiceRollResult: Equatable {
    let requestedPackageId: String
    let selectedApp: ControlledAppModel
    let diceGroupIndex: Int
    let diceResult: Int
    let grantedMinutes: Int

    var isMatch: Bool { requestedPackageId == selectedApp.packageId }
}

enum DicePhase: Equatable {
    case rolling
    case win
    case mismatch
}

enum ChallengeType: String, CaseIterable, Identifiable {
    case steps, math, quote, breathing, pushups
    var id: String { rawValue }
}

struct UserSettings: Equatable {
    var darkMode: Bool
    var useMaterialYou: Bool
    var animationSpeed: Double
    var diceTheme: String
    var soundEnabled: Bool
    var vibrationEnabled: Bool
    var dailyReminderEnabled: Bool
    var smartModeEnabled: Bool
    var onboardingCompleted: Bool
    var setupCompleted: Bool
    var premiumEnabled: Bool
    var rollAgainUsedToday: Bool
    var challengeModeEnabled: Bool

    static let `default` = UserSettings(
        darkMode: true,
        useMaterialYou: true,
        animationSpeed: 1,
        diceTheme: "classic",
        soundEnabled: true,
        vibrationEnabled: true,
        dailyReminderEnabled: true,
        smartModeEnabled: false,
        onboardingCompleted: false,
        setupCompleted: false,
        premiumEnabled: false,
        rollAgainUsedToday: false,
        challengeModeEnabled: false
    )
}

enum AppRoute: Hashable {
    case onboarding
    case permissions
    case appSelection
    case diceAssignment
    case allocation
    case home
    case diceRoll(requestedPackageId: String)
    case statistics
    case achievements
    case settings
    case challenge
    case timeUp
}

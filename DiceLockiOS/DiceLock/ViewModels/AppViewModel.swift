import Foundation
import SwiftData
import Combine

@MainActor
final class AppViewModel: ObservableObject {
    @Published var route: AppRoute = .onboarding
    @Published var apps: [ControlledAppModel] = []
    @Published var selectedCatalogIds: Set<String> = []
    @Published var allocations: [String: Int] = [:]
    @Published var dicePhase: DicePhase = .rolling
    @Published var diceResult: DiceRollResult?
    @Published var showTimeUp = false

    let settingsStore: SettingsStore
    private var repository: DataRepository?

    init(settingsStore: SettingsStore) {
        self.settingsStore = settingsStore
        updateInitialRoute()
    }

    func configure(modelContext: ModelContext) {
        repository = DataRepository(modelContext: modelContext)
        refreshApps()
        try? repository?.seedAchievementsIfNeeded()
    }

    func updateInitialRoute() {
        let settings = settingsStore.settings
        if !settings.onboardingCompleted {
            route = .onboarding
        } else if !settings.setupCompleted {
            route = .appSelection
        } else {
            route = .home
        }
    }

    func refreshApps() {
        apps = (try? repository?.fetchApps()) ?? []
    }

    var dashboardProgress: Double {
        let allocated = apps.reduce(0) { $0 + $1.dailyAllocationMinutes }
        guard allocated > 0 else { return 0 }
        let used = apps.reduce(0) { $0 + $1.usedMinutesToday }
        return min(1, Double(used) / Double(allocated))
    }

    var unlockCountToday: Int {
        // simplified for companion app
        0
    }

    func completeOnboarding() {
        settingsStore.update { $0.onboardingCompleted = true }
        route = .permissions
    }

    func completePermissions() async {
        _ = await NotificationScheduler.shared.requestAuthorization()
        NotificationScheduler.shared.scheduleDailyReminders(enabled: settingsStore.settings.dailyReminderEnabled)
        route = .appSelection
    }

    func toggleSelection(_ id: String) {
        if selectedCatalogIds.contains(id) {
            selectedCatalogIds.remove(id)
        } else {
            selectedCatalogIds.insert(id)
        }
    }

    func saveSelectedApps() {
        let items = AppCatalogItem.popularApps.filter { selectedCatalogIds.contains($0.id) }
        guard !items.isEmpty else { return }
        try? repository?.saveSelectedApps(items)
        refreshApps()
        route = .diceAssignment
    }

    func saveAllocations() {
        let map = allocations.isEmpty
            ? Dictionary(uniqueKeysWithValues: apps.map { ($0.packageId, $0.dailyAllocationMinutes) })
            : allocations
        try? repository?.updateAllocations(map)
        refreshApps()
        settingsStore.update { $0.setupCompleted = true }
        route = .home
    }

    func beginRoll(for packageId: String) {
        route = .diceRoll(requestedPackageId: packageId)
        dicePhase = .rolling
        diceResult = nil
        Task {
            try? await Task.sleep(for: .seconds(1.8))
            guard let repository else { return }
            do {
                let result = try repository.roll(
                    requestedPackageId: packageId,
                    smartMode: settingsStore.settings.smartModeEnabled
                )
                diceResult = result
                try repository.recordUnlock(result)
                dicePhase = result.isMatch ? .win : .mismatch
            } catch {
                dicePhase = .mismatch
            }
        }
    }

    func rollAgain(for packageId: String) {
        settingsStore.update { $0.rollAgainUsedToday = true }
        beginRoll(for: packageId)
    }

    func startSelectedApp() {
        guard let app = diceResult?.selectedApp else { return }
        SessionTracker.shared.startSession(app: app)
        AppLauncher.open(app: app)
        route = .home
    }

    func endActiveSession() {
        guard let repository else { return }
        let result = SessionTracker.shared.endSession()
        if let packageId = result.packageId {
            try? repository.consumeMinutes(packageId: packageId, minutes: result.elapsedMinutes)
            refreshApps()
        }
    }

    func checkTimeUp() {
        if SessionTracker.shared.isTimeUp {
            endActiveSession()
            showTimeUp = true
            route = .timeUp
        }
    }
}

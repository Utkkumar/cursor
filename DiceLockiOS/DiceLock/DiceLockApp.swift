import SwiftUI
import SwiftData

@main
struct DiceLockApp: App {
    var body: some Scene {
        WindowGroup {
            RootView()
        }
        .modelContainer(for: [
            ControlledAppModel.self,
            UnlockRecordModel.self,
            DailyUsageModel.self,
            AchievementModel.self,
            LifetimeStatsModel.self,
        ])
    }
}

import SwiftUI

struct RootView: View {
    @Environment(\.modelContext) private var modelContext
    @StateObject private var settingsStore = SettingsStore()
    @StateObject private var viewModel: AppViewModel

    init() {
        let store = SettingsStore()
        _settingsStore = StateObject(wrappedValue: store)
        _viewModel = StateObject(wrappedValue: AppViewModel(settingsStore: store))
    }

    var body: some View {
        NavigationStack {
            screen
                .preferredColorScheme(settingsStore.settings.darkMode ? .dark : .light)
        }
        .onAppear {
            viewModel.configure(modelContext: modelContext)
        }
        .environmentObject(settingsStore)
    }

    @ViewBuilder
    private var screen: some View {
        switch viewModel.route {
        case .onboarding:
            OnboardingView { viewModel.completeOnboarding() }
        case .permissions:
            PermissionsView { Task { await viewModel.completePermissions() } }
        case .appSelection:
            AppSelectionView(viewModel: viewModel)
        case .diceAssignment:
            DiceAssignmentView(viewModel: viewModel)
        case .allocation:
            AllocationView(viewModel: viewModel)
        case .home:
            HomeView(viewModel: viewModel)
        case .diceRoll(let packageId):
            DiceRollView(viewModel: viewModel, requestedPackageId: packageId)
        case .statistics:
            StatisticsView()
                .toolbar { backButton { viewModel.route = .home } }
        case .achievements:
            AchievementsView()
                .toolbar { backButton { viewModel.route = .home } }
        case .settings:
            SettingsView(settingsStore: settingsStore)
                .toolbar { backButton { viewModel.route = .home } }
        case .challenge:
            ChallengeView()
                .toolbar { backButton { viewModel.route = .home } }
        case .timeUp:
            TimeUpView { viewModel.route = .home }
        }
    }

    private func backButton(action: @escaping () -> Void) -> some ToolbarContent {
        ToolbarItem(placement: .topBarLeading) {
            Button("Back", action: action)
        }
    }
}

#Preview {
    RootView()
        .modelContainer(for: [
            ControlledAppModel.self,
            UnlockRecordModel.self,
            DailyUsageModel.self,
            AchievementModel.self,
            LifetimeStatsModel.self,
        ], inMemory: true)
}

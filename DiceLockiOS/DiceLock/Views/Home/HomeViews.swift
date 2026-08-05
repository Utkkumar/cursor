import SwiftUI

struct HomeView: View {
    @ObservedObject var viewModel: AppViewModel
    @ObservedObject private var session = SessionTracker.shared

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    HStack {
                        SectionHeaderView(title: "DiceLock", subtitle: "Today's dashboard")
                        Spacer()
                        Menu {
                            Button("Statistics") { viewModel.route = .statistics }
                            Button("Achievements") { viewModel.route = .achievements }
                            Button("Challenge Mode") { viewModel.route = .challenge }
                            Button("Settings") { viewModel.route = .settings }
                        } label: {
                            Image(systemName: "ellipsis.circle.fill")
                                .font(.title2)
                                .foregroundStyle(DiceTheme.accent)
                        }
                    }

                    GlassCard {
                        HStack {
                            ProgressRingView(progress: viewModel.dashboardProgress, label: "Daily Progress")
                            Spacer()
                            VStack(alignment: .leading, spacing: 12) {
                                statRow("Screen Time", TimeFormatter.format(minutes: viewModel.apps.reduce(0) { $0 + $1.usedMinutesToday }))
                                if session.activePackageId != nil {
                                    statRow("Session", TimeFormatter.format(minutes: max(0, session.remainingSeconds / 60)))
                                }
                            }
                        }
                    }

                    Text("Tap an app to roll the dice")
                        .font(.headline)
                        .frame(maxWidth: .infinity, alignment: .leading)

                    ForEach(viewModel.apps, id: \.packageId) { app in
                        Button {
                            viewModel.beginRoll(for: app.packageId)
                        } label: {
                            GlassCard {
                                HStack {
                                    VStack(alignment: .leading) {
                                        Text(app.appName).font(.title3.bold())
                                        Text("\(TimeFormatter.format(minutes: app.remainingMinutes)) left")
                                    }
                                    Spacer()
                                    Text("\(app.usedMinutesToday)/\(app.dailyAllocationMinutes)m")
                                        .font(.footnote)
                                        .foregroundStyle(.secondary)
                                }
                            }
                        }
                        .buttonStyle(.plain)
                    }

                    if session.activePackageId != nil {
                        PrimaryButton(title: "End Session") {
                            viewModel.endActiveSession()
                            viewModel.checkTimeUp()
                        }
                    }
                }
                .padding(24)
            }
        }
        .onReceive(Timer.publish(every: 1, on: .main, in: .common).autoconnect()) { _ in
            session.tick()
            viewModel.checkTimeUp()
        }
    }

    private func statRow(_ title: String, _ value: String) -> some View {
        VStack(alignment: .leading) {
            Text(title).font(.caption).foregroundStyle(.secondary)
            Text(value).font(.headline.bold())
        }
        .padding(12)
        .background(DiceTheme.teal.opacity(0.12), in: RoundedRectangle(cornerRadius: 12))
    }
}

struct DiceRollView: View {
    @ObservedObject var viewModel: AppViewModel
    let requestedPackageId: String

    var body: some View {
        ZStack {
            DiceLockBackground()
            VStack(spacing: 24) {
                switch viewModel.dicePhase {
                case .rolling:
                    Text("Rolling…").font(.largeTitle.bold())
                    DiceFaceView(value: 6, rolling: true)
                case .win:
                    confettiBanner("🎉 Your app today is")
                    GlassCard {
                        VStack(spacing: 8) {
                            Text(viewModel.diceResult?.selectedApp.appName ?? "")
                                .font(.title.bold())
                            Text("You now have \(TimeFormatter.format(minutes: viewModel.diceResult?.grantedMinutes ?? 0))")
                        }
                        .frame(maxWidth: .infinity)
                    }
                    PrimaryButton(title: "Tap Start") {
                        viewModel.startSelectedApp()
                    }
                case .mismatch:
                    GlassCard {
                        VStack(alignment: .leading, spacing: 12) {
                            Text("Sorry!").font(.title.bold())
                            Text("Today's roll selected \(viewModel.diceResult?.selectedApp.appName ?? "another app").")
                            Text("Would you like to use it instead?")
                        }
                    }
                    PrimaryButton(title: "Open \(viewModel.diceResult?.selectedApp.appName ?? "App")") {
                        viewModel.startSelectedApp()
                    }
                    if viewModel.settingsStore.settings.premiumEnabled && !viewModel.settingsStore.settings.rollAgainUsedToday {
                        Button("Roll Again") {
                            viewModel.rollAgain(for: requestedPackageId)
                        }
                        .buttonStyle(.bordered)
                    }
                    Button("Exit") { viewModel.route = .home }
                        .buttonStyle(.bordered)
                }
            }
            .padding(24)
        }
    }

    private func confettiBanner(_ text: String) -> some View {
        Text(text)
            .font(.headline.bold())
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding()
            .background(
                LinearGradient(colors: [DiceTheme.accent, DiceTheme.gold, DiceTheme.teal], startPoint: .leading, endPoint: .trailing),
                in: RoundedRectangle(cornerRadius: 20)
            )
    }
}

struct TimeUpView: View {
    let onReturnHome: () -> Void

    var body: some View {
        ZStack {
            DiceLockBackground()
            VStack(spacing: 24) {
                GlassCard {
                    VStack(spacing: 12) {
                        Text("Time's Up!").font(.largeTitle.bold())
                        Text("Come back tomorrow.")
                    }
                    .frame(maxWidth: .infinity)
                }
                PrimaryButton(title: "Return Home", action: onReturnHome)
            }
            .padding(24)
        }
    }
}

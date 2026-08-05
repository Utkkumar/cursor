import SwiftUI

struct AppSelectionView: View {
    @ObservedObject var viewModel: AppViewModel

    var body: some View {
        ZStack {
            DiceLockBackground()
            VStack(spacing: 16) {
                SectionHeaderView(
                    title: "Step 1 · Select Apps",
                    subtitle: "Choose the apps DiceLock should manage."
                )
                .padding(.horizontal, 24)

                List(AppCatalogItem.popularApps) { item in
                    Button {
                        viewModel.toggleSelection(item.id)
                    } label: {
                        HStack {
                            VStack(alignment: .leading) {
                                Text(item.name).font(.headline)
                                Text(item.id).font(.caption).foregroundStyle(.secondary)
                            }
                            Spacer()
                            Image(systemName: viewModel.selectedCatalogIds.contains(item.id) ? "checkmark.circle.fill" : "circle")
                                .foregroundStyle(DiceTheme.accent)
                        }
                    }
                    .listRowBackground(Color.clear)
                }
                .scrollContentBackground(.hidden)

                PrimaryButton(title: "Continue (\(viewModel.selectedCatalogIds.count))") {
                    viewModel.saveSelectedApps()
                }
                .padding(.horizontal, 24)
                .disabled(viewModel.selectedCatalogIds.isEmpty)
            }
        }
    }
}

struct DiceAssignmentView: View {
    @ObservedObject var viewModel: AppViewModel

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    SectionHeaderView(
                        title: "Step 2 · Dice Assignment",
                        subtitle: "Each app gets a dice number. Extra dice are created automatically."
                    )
                    ForEach(groupedApps.keys.sorted(), id: \.self) { group in
                        GlassCard {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("Dice \(group + 1)").font(.title3.bold())
                                ForEach(groupedApps[group] ?? [], id: \.packageId) { app in
                                    Text("\(app.appName) → \(app.diceNumber)")
                                }
                            }
                        }
                    }
                    PrimaryButton(title: "Continue") {
                        viewModel.route = .allocation
                    }
                }
                .padding(24)
            }
        }
    }

    private var groupedApps: [Int: [ControlledAppModel]] {
        Dictionary(grouping: viewModel.apps, by: \.diceGroupIndex)
    }
}

struct AllocationView: View {
    @ObservedObject var viewModel: AppViewModel
    private let presets = [15, 20, 30, 45, 60]

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    SectionHeaderView(
                        title: "Step 3 · Daily Time",
                        subtitle: "Set daily minutes for each app. Resets at midnight."
                    )
                    ForEach(viewModel.apps, id: \.packageId) { app in
                        GlassCard {
                            VStack(alignment: .leading, spacing: 12) {
                                Text(app.appName).font(.title3.bold())
                                Text(TimeFormatter.format(minutes: viewModel.allocations[app.packageId] ?? app.dailyAllocationMinutes))
                                ScrollView(.horizontal, showsIndicators: false) {
                                    HStack {
                                        ForEach(presets, id: \.self) { preset in
                                            Button("\(preset)m") {
                                                viewModel.allocations[app.packageId] = preset
                                            }
                                            .buttonStyle(.bordered)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    PrimaryButton(title: "Finish Setup") {
                        viewModel.saveAllocations()
                    }
                }
                .padding(24)
            }
        }
    }
}

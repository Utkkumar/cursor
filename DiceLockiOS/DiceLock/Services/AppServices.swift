import Foundation

enum DiceAssigner {
    static func assignDiceNumbers(for packageIds: [String]) -> [(group: Int, number: Int)] {
        packageIds.enumerated().map { index, _ in
            (index / 6, (index % 6) + 1)
        }
    }
}

struct SecureDiceRoller {
    func roll(maxInclusive: Int) -> Int {
        Int.random(in: 1...maxInclusive, using: &SystemRandomNumberGenerator())
    }

    func weightedRoll(apps: [ControlledAppModel], smartMode: Bool) -> ControlledAppModel {
        guard !apps.isEmpty else { fatalError("No apps to roll") }
        guard smartMode else {
            return apps.randomElement(using: &SystemRandomNumberGenerator()) ?? apps[0]
        }

        let weights = apps.map { max($0.remainingMinutes, 1) }
        let total = weights.reduce(0, +)
        var pick = Int.random(in: 0..<total, using: &SystemRandomNumberGenerator())
        for (index, app) in apps.enumerated() {
            pick -= weights[index]
            if pick < 0 { return app }
        }
        return apps[apps.count - 1]
    }
}

enum TimeFormatter {
    static func format(minutes: Int) -> String {
        if minutes <= 0 { return "0 mins" }
        if minutes < 60 { return "\(minutes) mins" }
        let hours = minutes / 60
        let mins = minutes % 60
        return mins == 0 ? "\(hours)h" : "\(hours)h \(mins)m"
    }
}

enum DateUtils {
    static func todayKey() -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: .now)
    }
}

@MainActor
final class SessionTracker: ObservableObject {
    static let shared = SessionTracker()

    @Published private(set) var activePackageId: String?
    @Published private(set) var sessionStart: Date?
    @Published private(set) var remainingSeconds: Int = 0

    func startSession(app: ControlledAppModel) {
        activePackageId = app.packageId
        sessionStart = .now
        remainingSeconds = app.remainingMinutes * 60
    }

    func tick() {
        guard remainingSeconds > 0 else { return }
        remainingSeconds -= 1
    }

    func endSession() -> (packageId: String?, elapsedMinutes: Int) {
        defer {
            activePackageId = nil
            sessionStart = nil
            remainingSeconds = 0
        }
        guard let packageId = activePackageId, let start = sessionStart else {
            return (nil, 0)
        }
        let elapsed = max(1, Int(Date.now.timeIntervalSince(start) / 60))
        return (packageId, elapsed)
    }

    var isTimeUp: Bool { remainingSeconds <= 0 && activePackageId != nil }
}

enum AppLauncher {
    static func open(app: ControlledAppModel) {
        guard
            let scheme = app.urlScheme,
            let url = URL(string: scheme),
            UIApplication.shared.canOpenURL(url)
        else { return }
        UIApplication.shared.open(url)
    }
}

import UIKit

import SwiftUI

struct OnboardingView: View {
    let onContinue: () -> Void

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 24) {
                    Text("🎲")
                        .font(.system(size: 72))
                    SectionHeaderView(
                        title: "Welcome to DiceLock",
                        subtitle: "Instead of endlessly opening social media, DiceLock makes you earn access. Every time you want to use an app, the dice decides which app you get."
                    )
                    GlassCard {
                        VStack(alignment: .leading, spacing: 12) {
                            Text("• Gamified access to distracting apps")
                            Text("• Daily time limits that reset at midnight")
                            Text("• Smart mode favors apps with remaining time")
                            Text("• Challenge mode to earn extra rolls")
                            Text("• iOS companion flow — open DiceLock before social apps")
                        }
                    }
                    PrimaryButton(title: "Get Started", action: onContinue)
                }
                .padding(24)
            }
        }
    }
}

struct PermissionsView: View {
    let onContinue: () -> Void
    @State private var notificationsGranted = false

    var body: some View {
        ZStack {
            DiceLockBackground()
            ScrollView {
                VStack(spacing: 16) {
                    SectionHeaderView(
                        title: "Permissions",
                        subtitle: "DiceLock on iOS uses notifications and an intentional companion flow. Apple does not allow third-party apps to block other apps like Android does."
                    )
                    GlassCard {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("Notifications").font(.title3.bold())
                            Text("Morning and evening wellness reminders.")
                            Text(notificationsGranted ? "Granted ✓" : "Recommended")
                        }
                    }
                    GlassCard {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("Companion Habit").font(.title3.bold())
                            Text("Open DiceLock before Instagram, TikTok, or other selected apps.")
                        }
                    }
                    PrimaryButton(title: notificationsGranted ? "Continue" : "Enable Notifications") {
                        Task {
                            notificationsGranted = await NotificationScheduler.shared.requestAuthorization()
                            if notificationsGranted { onContinue() }
                        }
                    }
                }
                .padding(24)
            }
        }
    }
}

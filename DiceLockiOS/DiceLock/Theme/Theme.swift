import SwiftUI

enum DiceTheme {
    static let background = Color(red: 0.06, green: 0.07, blue: 0.09)
    static let surface = Color(red: 0.09, green: 0.10, blue: 0.13)
    static let accent = Color(red: 0.49, green: 0.51, blue: 1.0)
    static let teal = Color(red: 0.13, green: 0.83, blue: 0.93)
    static let gold = Color(red: 0.98, green: 0.75, blue: 0.14)
}

struct DiceLockBackground: View {
    var body: some View {
        LinearGradient(
            colors: [DiceTheme.background, DiceTheme.surface, DiceTheme.accent.opacity(0.15)],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
        .ignoresSafeArea()
    }
}

struct GlassCard<Content: View>: View {
    @ViewBuilder var content: Content

    var body: some View {
        content
            .padding(20)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 24, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 24, style: .continuous)
                    .stroke(Color.white.opacity(0.08), lineWidth: 1)
            )
    }
}

struct ProgressRingView: View {
    let progress: Double
    let label: String

    var body: some View {
        VStack(spacing: 8) {
            ZStack {
                Circle()
                    .stroke(Color.white.opacity(0.12), lineWidth: 8)
                    .frame(width: 96, height: 96)
                Circle()
                    .trim(from: 0, to: progress)
                    .stroke(DiceTheme.accent, style: StrokeStyle(lineWidth: 8, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                    .frame(width: 96, height: 96)
                    .animation(.easeInOut(duration: 0.5), value: progress)
                Text("\(Int(progress * 100))%")
                    .font(.title2.bold())
            }
            Text(label)
                .font(.footnote)
                .foregroundStyle(.secondary)
        }
    }
}

struct PrimaryButton: View {
    let title: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.headline)
                .frame(maxWidth: .infinity)
                .padding()
                .background(DiceTheme.accent, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                .foregroundStyle(.black.opacity(0.85))
        }
    }
}

struct SectionHeaderView: View {
    let title: String
    let subtitle: String?

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(.largeTitle.bold())
            if let subtitle {
                Text(subtitle)
                    .font(.body)
                    .foregroundStyle(.secondary)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

struct DiceFaceView: View {
    let value: Int
    let rolling: Bool

    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 28, style: .continuous)
                .fill(.white)
                .frame(width: 160, height: 160)
                .shadow(color: .black.opacity(0.25), radius: 16, y: 8)
            Text(rolling ? "🎲" : "\(value)")
                .font(.system(size: rolling ? 64 : 56, weight: .bold))
                .foregroundStyle(DiceTheme.accent)
                .rotationEffect(.degrees(rolling ? 360 : 0))
                .animation(rolling ? .linear(duration: 1.2).repeatForever(autoreverses: false) : .default, value: rolling)
        }
    }
}

import SwiftUI

struct ContentView: View {
    @AppStorage("clickInterval") private var interval = 0.5
    @AppStorage("selectedPreset") private var selectedPreset = "Équilibré"
    @State private var showGuide = false

    private let presets: [(String, Double, String)] = [
        ("Doux", 1.0, "Rythme lent"),
        ("Équilibré", 0.5, "Réglage conseillé"),
        ("Rapide", 0.2, "Rythme soutenu")
    ]

    private var intervalLabel: String {
        interval.formatted(.number.precision(.fractionLength(2))) + " s"
    }

    var body: some View {
        ZStack {
            LinearGradient(colors: [Color(red: 0.035, green: 0.04, blue: 0.10), Color(red: 0.10, green: 0.045, blue: 0.19)], startPoint: .topLeading, endPoint: .bottomTrailing)
                .ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: 22) {
                    header
                    statusCard
                    intervalCard
                    presetCard
                    accessibilityCard
                    disclaimer
                }
                .padding(20)
                .frame(maxWidth: 560)
                .frame(maxWidth: .infinity)
            }
        }
        .sheet(isPresented: $showGuide) {
            guideSheet
                .presentationDetents([.medium, .large])
                .presentationDragIndicator(.visible)
        }
    }

    private var header: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 19).fill(LinearGradient(colors: [.purple, Color(red: 0.1, green: 0.75, blue: 1)], startPoint: .topLeading, endPoint: .bottomTrailing))
                Image(systemName: "cursorarrow.click.2").font(.system(size: 28, weight: .bold)).foregroundStyle(.white)
            }
            .frame(width: 62, height: 62)
            VStack(alignment: .leading, spacing: 4) {
                Text("CRACK CLICKER").font(.system(size: 21, weight: .black, design: .rounded)).tracking(1.2)
                Text("ÉDITION iOS • COMPAGNON").font(.system(size: 10, weight: .bold)).tracking(1.8).foregroundStyle(.cyan)
            }
            Spacer()
            Image(systemName: "sparkles").font(.title2).foregroundStyle(.purple.opacity(0.9))
        }
        .padding(.top, 12)
    }

    private var statusCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Label("MODE iOS", systemImage: "iphone").font(.headline)
                Spacer()
                Text("COMPAGNON").font(.system(size: 10, weight: .heavy)).tracking(1).padding(.horizontal, 10).padding(.vertical, 6).background(.cyan.opacity(0.14), in: Capsule()).foregroundStyle(.cyan)
            }
            Text("Ton espace de réglages").font(.title2.bold())
            Text("Configure ton rythme et retrouve les réglages d’accessibilité utiles sur iPhone.")
                .font(.subheadline).foregroundStyle(.white.opacity(0.68))
        }
        .padding(18)
        .background(.white.opacity(0.07), in: RoundedRectangle(cornerRadius: 22))
        .overlay(RoundedRectangle(cornerRadius: 22).stroke(.white.opacity(0.09)))
    }

    private var intervalCard: some View {
        VStack(alignment: .leading, spacing: 15) {
            HStack {
                Label("INTERVALLE", systemImage: "timer").font(.caption.bold()).tracking(1.2).foregroundStyle(.cyan)
                Spacer()
                Text(intervalLabel).font(.title3.monospacedDigit().bold()).foregroundStyle(.white)
            }
            Slider(value: $interval, in: 0.1...2.0, step: 0.1)
                .tint(.purple)
            HStack {
                Text("0,1 s").font(.caption).foregroundStyle(.white.opacity(0.5))
                Spacer()
                Text("2,0 s").font(.caption).foregroundStyle(.white.opacity(0.5))
            }
            Text("Ce réglage est indicatif : iOS ne permet pas à cette application de déclencher des tapotements automatiques dans d’autres apps.")
                .font(.footnote).foregroundStyle(.white.opacity(0.58))
        }
        .padding(18)
        .background(.white.opacity(0.07), in: RoundedRectangle(cornerRadius: 22))
    }

    private var presetCard: some View {
        VStack(alignment: .leading, spacing: 13) {
            Label("PRÉRÉGLAGES", systemImage: "slider.horizontal.3")
                .font(.caption.bold())
                .tracking(1.2)
                .foregroundStyle(.cyan)

            ForEach(presets.indices, id: \.self) { index in
                presetButton(at: index)
            }
        }
        .padding(18)
        .background(.white.opacity(0.07), in: RoundedRectangle(cornerRadius: 22))
    }

    private func presetButton(at index: Int) -> some View {
        let preset = presets[index]
        let isSelected = selectedPreset == preset.0
        return Button {
            selectedPreset = preset.0
            interval = preset.1
        } label: {
            HStack {
                VStack(alignment: .leading, spacing: 3) {
                    Text(preset.0).font(.body.weight(.semibold))
                    Text(preset.2)
                        .font(.caption)
                        .foregroundStyle(.white.opacity(0.55))
                }
                Spacer()
                Image(systemName: isSelected ? "checkmark.circle.fill" : "circle")
                    .foregroundStyle(isSelected ? .cyan : .white.opacity(0.25))
            }
            .padding(13)
            .background(
                isSelected ? Color.purple.opacity(0.22) : Color.white.opacity(0.045),
                in: RoundedRectangle(cornerRadius: 14)
            )
        }
        .buttonStyle(.plain)
    }

    private var accessibilityCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Label("OUTILS iOS", systemImage: "accessibility").font(.caption.bold()).tracking(1.2).foregroundStyle(.cyan)
            Text("AssistiveTouch & Contrôle de sélection").font(.headline)
            Text("iOS propose des fonctions d’accessibilité intégrées. Elles se configurent dans Réglages et restent sous ton contrôle.")
                .font(.subheadline).foregroundStyle(.white.opacity(0.65))
            Button { showGuide = true } label: {
                HStack {
                    Text("Voir le guide iPhone")
                    Spacer()
                    Image(systemName: "arrow.up.right")
                }
                .font(.subheadline.bold())
                .foregroundStyle(.white)
                .padding(15)
                .background(LinearGradient(colors: [.purple, Color(red: 0.22, green: 0.35, blue: 0.95)], startPoint: .leading, endPoint: .trailing), in: RoundedRectangle(cornerRadius: 14))
            }
            .buttonStyle(.plain)
        }
        .padding(18)
        .background(.white.opacity(0.07), in: RoundedRectangle(cornerRadius: 22))
    }

    private var disclaimer: some View {
        Text("Crack Clicker iOS est une application compagnon de réglages et d’aide. Elle ne contient pas d’auto-clicker en arrière-plan et ne contrôle pas les autres applications.")
            .font(.caption2).foregroundStyle(.white.opacity(0.42)).multilineTextAlignment(.center).padding(.horizontal, 8)
    }

    private var guideSheet: some View {
        NavigationStack {
            List {
                Section("AssistiveTouch") {
                    Text("Ouvre Réglages → Accessibilité → Toucher → AssistiveTouch, puis active la fonction.")
                    Text("Tu peux personnaliser le menu AssistiveTouch et créer un geste personnalisé.")
                }
                Section("Contrôle de sélection") {
                    Text("Ouvre Réglages → Accessibilité → Contrôle de sélection pour découvrir les options de navigation adaptées.")
                }
                Section {
                    Text("Ces outils d’accessibilité ne garantissent pas des clics répétitifs automatiques dans les jeux. Les possibilités dépendent de la version d’iOS et de l’application utilisée.")
                }
            }
            .navigationTitle("Guide iPhone")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Terminé") { showGuide = false }
                }
            }
        }
        .preferredColorScheme(.dark)
    }
}

#Preview {
    ContentView()
}

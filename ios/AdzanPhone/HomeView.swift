import SwiftUI

/** Beranda: today's six times, the next prayer highlighted with a countdown, and the city. */
struct HomeView: View {
  @Environment(Prefs.self) private var prefs
  @Environment(Model.self) private var model
  @Environment(\.openURL) private var openURL
  @State private var pickCity = false

  var body: some View {
    let p = Palette.of(prefs.settings.palette)
    let city = City.byId(prefs.settings.cityId)
    ScrollView {
      VStack(alignment: .leading, spacing: 20) {
        if model.alertsDenied {
          VStack(alignment: .leading, spacing: 8) {
            Text("Notifikasi mati. Adzan dan pengingat tidak akan muncul.").foregroundStyle(p.text)
            Button("Buka Pengaturan") { openURL(URL(string: UIApplication.openSettingsURLString)!) }
              .buttonStyle(.borderedProminent)
          }
          .padding()
          .frame(maxWidth: .infinity, alignment: .leading)
          .background(p.surface, in: RoundedRectangle(cornerRadius: 12))
        }
        if let city {
          Text(city.name).font(.system(.largeTitle, design: .serif).bold()).foregroundStyle(p.text)
          if let today = model.days.first {
            TimelineView(.periodic(from: .now, by: 1)) { ctx in
              times(today, next: Schedule.next(after: ctx.date, in: Array(model.days.prefix(2))), now: ctx.date, p)
            }
          } else {
            Text("Memuat jadwal…").foregroundStyle(p.dim)
          }
        } else {
          Text("Pilih kota untuk melihat jadwal shalat dan menerima adzan.").foregroundStyle(p.text)
          Button("Pilih kota") { pickCity = true }.buttonStyle(.borderedProminent)
        }
      }
      .padding()
    }
    .background(p.ground.ignoresSafeArea())
    .navigationTitle("Beranda")
    .toolbar { NavigationLink("Setelan") { SettingsView() } }
    .navigationDestination(isPresented: $pickCity) { CityPicker() }
  }

  @ViewBuilder private func times(_ today: DayTimes, next: (prayer: Prayer, at: Date)?, now: Date, _ p: Palette) -> some View {
    VStack(alignment: .leading, spacing: 12) {
      if let next {
        let left = Int(next.at.timeIntervalSince(now))
        Text("\(next.prayer.label) dalam \(String(format: "%02d:%02d:%02d", left / 3600, left / 60 % 60, left % 60))")
          .font(.title2.monospacedDigit()).foregroundStyle(p.accent)
      }
      ForEach(Prayer.allCases, id: \.self) { prayer in
        let hl = next.map { $0.prayer == prayer && Calendar.current.isDate($0.at, inSameDayAs: today.times[prayer] ?? .distantPast) } ?? false
        HStack {
          Text(prayer.label)
          Spacer()
          Text(today.times[prayer].map { Notifications.hm($0, .current) } ?? "--:--").monospacedDigit()
        }
        .font(.title3.weight(hl ? .bold : .regular))
        .foregroundStyle(hl ? p.ground : (prayer.obligatory ? p.text : p.dim))
        .padding(.horizontal, 16).padding(.vertical, 12)
        .background(hl ? p.accent : p.surface, in: RoundedRectangle(cornerRadius: 10))
      }
      Text(today.estimated ? "Perkiraan, bukan jadwal Kemenag" : "Sumber: Kemenag RI").font(.footnote).foregroundStyle(p.dim)
    }
  }
}

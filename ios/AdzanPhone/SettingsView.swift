import SwiftUI

/** Setelan, in the TV settings' order and wording. */
struct SettingsView: View {
  @Environment(Prefs.self) private var prefs

  var body: some View {
    @Bindable var prefs = prefs
    let s = prefs.settings
    let p = Palette.of(s.palette)
    Form {
      Section {
        NavigationLink { CityPicker() } label: {
          LabeledContent("Kota", value: City.byId(s.cityId)?.name ?? "Belum diatur")
        }
      }
      Section {
        Toggle("Adzan otomatis", isOn: $prefs.settings.adhanOn)
      } footer: {
        Text(s.adhanOn ? "Notifikasi di setiap waktu shalat wajib" : "Tidak ada notifikasi adzan. Jadwal tetap tampil")
      }
      Section {
        Toggle("Pengingat", isOn: $prefs.settings.reminderOn)
        if s.reminderOn {
          Stepper("Waktu pengingat: \(s.reminderMinutes) menit sebelum", value: $prefs.settings.reminderMinutes, in: 1...10)
          check("Semua shalat", s.reminderPrayers == Set(Prayer.five), nil)
          ForEach(Prayer.five, id: \.self) { check($0.label, s.reminderPrayers.contains($0), $0) }
        }
      } header: {
        Text("Pengingat")
      } footer: {
        Text(s.reminderOn ? "Ingatkan untuk shalat yang dipilih" : "Tidak ada pengingat sebelum adzan")
      }
      Section("Tema warna") {
        Picker("Tema warna", selection: $prefs.settings.palette) {
          ForEach(Palette.all) { Text($0.name).tag($0.id) }
        }
      }
    }
    .scrollContentBackground(.hidden)
    .background(p.ground.ignoresSafeArea())
    .navigationTitle("Setelan")
  }

  private func check(_ label: String, _ on: Bool, _ prayer: Prayer?) -> some View {
    Button {
      prefs.settings.reminderPrayers = Settings.toggle(prefs.settings.reminderPrayers, prayer)
    } label: {
      HStack {
        Text(label).foregroundStyle(.primary)
        Spacer()
        if on { Image(systemName: "checkmark") }
      }
    }
  }
}

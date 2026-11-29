import CoreLocation
import SwiftUI

/** Kota: search the bundled list, or Deteksi ulang picks the row nearest the phone. */
struct CityPicker: View {
  @Environment(Prefs.self) private var prefs
  @Environment(\.dismiss) private var dismiss
  @State private var query = ""
  @State private var searching = false
  @State private var message: String?
  @State private var busy = false
  @State private var locator = Locator()

  var body: some View {
    let p = Palette.of(prefs.settings.palette)
    let shown = City.search(query)
    List {
      Section {
        Button(busy ? "Memproses…" : "Deteksi ulang") { Task { await detect() } }.disabled(busy)
        if let message { Text(message).foregroundStyle(p.dim) }
      }
      Section {
        if shown.isEmpty { Text("Kota tidak ditemukan").foregroundStyle(p.dim) }
        ForEach(shown) { c in
          Button { choose(c) } label: {
            HStack {
              Text(c.name).foregroundStyle(.primary)
              Spacer()
              if c.id == prefs.settings.cityId { Image(systemName: "checkmark") }
            }
          }
        }
      }
    }
    .searchable(text: $query, isPresented: $searching, prompt: "Cari nama kota")
    .scrollContentBackground(.hidden)
    .background(p.ground.ignoresSafeArea())
    .navigationTitle("Pilih kota")
  }

  private func choose(_ c: City) {
    prefs.settings.cityId = c.id
    dismiss()
  }

  private func detect() async {
    busy = true
    defer { busy = false }
    message = "Mendeteksi lokasi…"
    do {
      let loc = try await locator.locate()
      guard let c = City.nearest(lat: loc.coordinate.latitude, lon: loc.coordinate.longitude) else { throw CLError(.locationUnknown) }
      message = nil
      choose(c)
    } catch CLError.denied {
      message = "Izin lokasi ditolak. Cari kota secara manual."
      searching = true
    } catch {
      message = "Kota tidak terdeteksi, pilih manual"
      searching = true
    }
  }
}

/** One-shot when-in-use location; coarse accuracy is enough to find the nearest city. */
@MainActor final class Locator: NSObject, CLLocationManagerDelegate {
  private let manager = CLLocationManager()
  private var waiting: CheckedContinuation<CLLocation, Error>?

  override init() {
    super.init()
    manager.delegate = self
    manager.desiredAccuracy = kCLLocationAccuracyKilometer
  }

  func locate() async throws -> CLLocation {
    waiting?.resume(throwing: CancellationError())
    return try await withCheckedThrowingContinuation { c in
      waiting = c
      switch manager.authorizationStatus {
      case .notDetermined: manager.requestWhenInUseAuthorization()
      case .denied, .restricted: finish(.failure(CLError(.denied)))
      default: manager.requestLocation()
      }
    }
  }

  private func finish(_ r: Result<CLLocation, Error>) {
    waiting?.resume(with: r)
    waiting = nil
  }

  nonisolated func locationManagerDidChangeAuthorization(_ m: CLLocationManager) {
    let status = m.authorizationStatus
    Task { @MainActor in
      guard waiting != nil else { return }
      switch status {
      case .notDetermined: break
      case .denied, .restricted: finish(.failure(CLError(.denied)))
      default: manager.requestLocation()
      }
    }
  }

  nonisolated func locationManager(_ m: CLLocationManager, didUpdateLocations locs: [CLLocation]) {
    guard let l = locs.last else { return }
    Task { @MainActor in finish(.success(l)) }
  }

  nonisolated func locationManager(_ m: CLLocationManager, didFailWithError e: Error) {
    Task { @MainActor in finish(.failure(e)) }
  }
}

import Foundation
import Observation

/** The six daily times Kemenag publishes; Terbit is shown but never called. */
enum Prayer: String, CaseIterable, Codable {
  case subuh, terbit, dzuhur, ashar, maghrib, isya

  var label: String { rawValue.capitalized }
  var obligatory: Bool { self != .terbit }
  /** The five prayers an adhan or reminder can be for. */
  static let five = allCases.filter(\.obligatory)
}

/** The TV's settings, saved as one value so any change reschedules once. */
struct Settings: Codable, Equatable {
  var cityId: String?
  var adhanOn = true
  var reminderOn = true
  var reminderMinutes = 5
  var reminderPrayers = Set(Prayer.five)
  var palette = "kiswah"

  /** "Semua shalat" (nil) selects all; the last selected prayer stays, like the TV's ReminderClock.toggle. */
  static func toggle(_ selected: Set<Prayer>, _ prayer: Prayer?) -> Set<Prayer> {
    guard let prayer else { return Set(Prayer.five) }
    if !selected.contains(prayer) { return selected.union([prayer]) }
    return selected.count == 1 ? selected : selected.subtracting([prayer])
  }
}

@Observable final class Prefs {
  private static let key = "settings"

  var settings: Settings {
    didSet { UserDefaults.standard.set(try? JSONEncoder().encode(settings), forKey: Self.key) }
  }

  init() {
    let data = UserDefaults.standard.data(forKey: Self.key)
    var s = data.flatMap { try? JSONDecoder().decode(Settings.self, from: $0) } ?? Settings()
    s.reminderMinutes = min(max(s.reminderMinutes, 1), 10)
    if s.reminderPrayers.isEmpty { s.reminderPrayers = Set(Prayer.five) }
    settings = s
  }
}

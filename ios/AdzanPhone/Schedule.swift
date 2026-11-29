import Adhan
import Foundation

/** One day's times as instants. [estimated] is true when calculated on the phone instead of from Kemenag. */
struct DayTimes: Equatable {
  let times: [Prayer: Date]
  let estimated: Bool
}

/** A row of the bundled cities.json: [id, name, province, lat, lon, dip, twilight]; ids are myQuran ids. */
struct City: Identifiable, Hashable {
  let id: String
  let rawName: String
  let lat, lon: Double
  /** Degrees that lower sunrise/sunset and Subuh/Isya for the city's elevation, fitted with the coordinates. */
  var dip = 0.0, twilight = 0.0

  /** "KOTA BANDUNG" reads "Kota Bandung". */
  var name: String { rawName.capitalized }

  static let all: [City] = {
    guard let url = Bundle.main.url(forResource: "cities", withExtension: "json"),
          let data = try? Data(contentsOf: url),
          let rows = try? JSONSerialization.jsonObject(with: data) as? [[Any]]
    else { return [] }
    return rows.compactMap { r in
      guard r.count >= 7, let id = r[0] as? String, let name = r[1] as? String,
            let lat = (r[3] as? NSNumber)?.doubleValue, let lon = (r[4] as? NSNumber)?.doubleValue,
            let dip = (r[5] as? NSNumber)?.doubleValue, let twilight = (r[6] as? NSNumber)?.doubleValue else { return nil }
      return City(id: id, rawName: name, lat: lat, lon: lon, dip: dip, twilight: twilight)
    }
  }()

  static func byId(_ id: String?) -> City? { all.first { $0.id == id } }

  static func search(_ q: String) -> [City] {
    let q = q.trimmingCharacters(in: .whitespaces)
    return q.isEmpty ? all : all.filter { $0.rawName.localizedCaseInsensitiveContains(q) }
  }

  static func nearest(lat: Double, lon: Double) -> City? {
    let k = cos(lat * .pi / 180)
    return all.min { a, b in
      pow(a.lat - lat, 2) + pow((a.lon - lon) * k, 2) < pow(b.lat - lat, 2) + pow((b.lon - lon) * k, 2)
    }
  }
}

enum Schedule {
  /**
   * Offline Kemenag-style times, as the TV's FallbackCalculator: Fajr 20°, Isha 18°, Shafi'i, ihtiyat minutes,
   * with [dip] lowering sunrise/sunset and [twilight] lowering Subuh/Isya (0 is a flat horizon).
   */
  static func calculate(lat: Double, lon: Double, dip: Double = 0, twilight: Double = 0, day: DateComponents) -> DayTimes? {
    let at = Coordinates(latitude: lat, longitude: lon)
    var p = CalculationMethod.other.params
    p.fajrAngle = 20 + twilight
    p.ishaAngle = 18 + twilight
    p.madhab = .shafi
    p.adjustments = PrayerAdjustments(fajr: 2, sunrise: -2, dhuhr: 2, asr: 2, maghrib: 2, isha: 2)
    // adhan has no sunrise/sunset altitude setting, so a second run's Fajr/Isha angles stand in for them:
    // the same solver, rounding and ihtiyat as its own sunrise (-50') and sunset
    var h = p
    h.fajrAngle = 50.0 / 60 + dip
    h.ishaAngle = 50.0 / 60 + dip
    h.adjustments = PrayerAdjustments(fajr: -2, isha: 2)
    guard let t = PrayerTimes(coordinates: at, date: day, calculationParameters: p),
          let horizon = PrayerTimes(coordinates: at, date: day, calculationParameters: h) else { return nil }
    return DayTimes(times: [.subuh: t.fajr, .terbit: horizon.fajr, .dzuhur: t.dhuhr, .ashar: t.asr, .maghrib: horizon.isha, .isya: t.isha], estimated: true)
  }

  /**
   * [count] days from [start]: month cache first, then myQuran, then [calculate].
   * The cache is the raw myQuran month body in Caches/<cityId>-<yyyy>-<mm>.json.
   */
  static func days(city: City, from start: Date, count: Int, calendar: Calendar = .current) async -> [DayTimes] {
    let cache = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
    var months: [String: [String: DayTimes]] = [:]
    var out: [DayTimes] = []
    for i in 0..<count {
      guard let date = calendar.date(byAdding: .day, value: i, to: calendar.startOfDay(for: start)) else { continue }
      let c = calendar.dateComponents([.year, .month, .day], from: date)
      let (y, m, d) = (c.year!, c.month!, c.day!)
      let monthKey = String(format: "%@-%04d-%02d", city.id, y, m)
      if months[monthKey] == nil {
        let file = cache.appendingPathComponent("\(monthKey).json")
        if let data = try? Data(contentsOf: file), let parsed = try? MyQuran.parse(data, calendar: calendar) {
          months[monthKey] = parsed
        } else if let data = try? await MyQuran.fetchMonth(cityId: city.id, year: y, month: m),
                  let parsed = try? MyQuran.parse(data, calendar: calendar) {
          try? data.write(to: file)
          months[monthKey] = parsed
        } else {
          months[monthKey] = [:] // offline: calculate this month, retry on the next refresh
        }
      }
      let dayKey = String(format: "%04d-%02d-%02d", y, m, d)
      if let day = months[monthKey]?[dayKey] ?? calculate(lat: city.lat, lon: city.lon, dip: city.dip, twilight: city.twilight, day: c) { out.append(day) }
    }
    return out
  }

  /** First obligatory prayer strictly after [now]; a prayer whose minute is now has already started (TV PrayerClock). */
  static func next(after now: Date, in days: [DayTimes]) -> (prayer: Prayer, at: Date)? {
    days.flatMap { d in d.times.map { (prayer: $0.key, at: $0.value) } }
      .filter { $0.prayer.obligatory && $0.at > now }
      .min { $0.at < $1.at }
  }
}

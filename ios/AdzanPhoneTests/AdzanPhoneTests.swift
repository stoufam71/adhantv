import XCTest
@testable import AdzanPhone

final class AdzanPhoneTests: XCTestCase {
  private var cal: Calendar = {
    var c = Calendar(identifier: .gregorian)
    c.timeZone = TimeZone(identifier: "Asia/Jakarta")!
    return c
  }()

  private func at(_ d: Int, _ h: Int, _ m: Int) -> Date {
    cal.date(from: DateComponents(year: 2026, month: 11, day: d, hour: h, minute: m))!
  }

  /** Bandung-like times on day [d]: Maghrib at 17:50. */
  private func day(_ d: Int) -> DayTimes {
    DayTimes(times: [.subuh: at(d, 4, 1), .terbit: at(d, 5, 19), .dzuhur: at(d, 11, 36), .ashar: at(d, 14, 57), .maghrib: at(d, 17, 50), .isya: at(d, 19, 2)], estimated: false)
  }

  func testAE1ReminderOnlyForMaghrib() {
    var s = Settings()
    s.adhanOn = false
    s.reminderPrayers = [.maghrib]
    s.reminderMinutes = 5
    let plan = Notifications.plan(days: [day(14)], settings: s, cityName: "Kota Bandung", now: at(14, 12, 0), calendar: cal)
    XCTAssertTrue(plan.contains { $0.at == at(14, 17, 45) && $0.title == "Maghrib 5 menit lagi" && $0.body == "17:50 · Kota Bandung" })
    XCTAssertFalse(plan.contains { $0.at == at(14, 17, 50) })
  }

  func testAdhanText() {
    var s = Settings()
    s.reminderOn = false
    let plan = Notifications.plan(days: [day(14)], settings: s, cityName: "Kota Bandung", now: at(14, 17, 0), calendar: cal)
    XCTAssertEqual(plan.first, Alert(id: plan.first?.id ?? "", title: "Waktunya Maghrib", body: "17:50 · Kota Bandung", at: at(14, 17, 50)))
    XCTAssertFalse(plan.contains { $0.title.contains("Terbit") })
  }

  func testWindowCapsAt64AndEndsWithOpenApp() {
    let days = (14...30).map(day)
    let plan = Notifications.plan(days: days, settings: Settings(), cityName: "Kota Bandung", now: at(14, 0, 0), calendar: cal)
    XCTAssertEqual(plan.count, 64)
    XCTAssertEqual(plan.last?.title, Notifications.openAppTitle)
    XCTAssertEqual(Set(plan.map(\.id)).count, 64)
    let alerts = plan.dropLast()
    XCTAssertTrue(alerts.allSatisfy { $0.at < plan.last!.at })
    XCTAssertEqual(alerts.map(\.at), alerts.map(\.at).sorted())
  }

  func testShortWindowStillEndsWithOpenApp() {
    let plan = Notifications.plan(days: [day(14)], settings: Settings(), cityName: "Kota Bandung", now: at(14, 18, 0), calendar: cal)
    XCTAssertEqual(plan.map(\.title), ["Isya 5 menit lagi", "Waktunya Isya", Notifications.openAppTitle])
  }

  func testNothingOnSchedulesNothing() {
    var s = Settings()
    s.adhanOn = false
    s.reminderOn = false
    XCTAssertEqual(Notifications.plan(days: [day(14)], settings: s, cityName: "x", now: at(14, 0, 0), calendar: cal), [])
  }

  func testNearestCityIsBandung() {
    let c = City.nearest(lat: -6.91, lon: 107.61)
    XCTAssertEqual(c?.id, "1219")
    XCTAssertEqual(c?.rawName, "KOTA BANDUNG")
    XCTAssertEqual(c?.name, "Kota Bandung")
  }

  func testMyQuranDecoding() throws {
    let json = #"{"status":true,"data":{"id":"1219","lokasi":"KOTA BANDUNG","daerah":"JAWA BARAT","jadwal":[{"tanggal":"Sabtu, 14/11/2026","imsak":"03:52","subuh":"04:02","terbit":"05:20","dhuha":"05:48","dzuhur":"11:37","ashar":"14:58","maghrib":"17:50","isya":"19:03","date":"2026-11-14"}]}}"#
    let days = try MyQuran.parse(Data(json.utf8), calendar: cal)
    XCTAssertEqual(days["2026-11-14"]?.times[.maghrib], at(14, 17, 50))
    XCTAssertEqual(days["2026-11-14"]?.times[.subuh], at(14, 4, 2))
    XCTAssertEqual(days["2026-11-14"]?.estimated, false)
    XCTAssertThrowsError(try MyQuran.parse(Data(#"{"status":false,"message":"x"}"#.utf8), calendar: cal))
  }

  /** Expected minutes from the npm `adhan` port with the TV parameters (see the U7 brief). */
  func testFallbackMatchesTV() throws {
    let t = try XCTUnwrap(Schedule.calculate(lat: -6.9175, lon: 107.6191, day: DateComponents(year: 2026, month: 11, day: 14)))
    let got = Prayer.allCases.map { Notifications.hm(t.times[$0]!, cal) }
    XCTAssertEqual(got, ["04:01", "05:19", "11:36", "14:57", "17:49", "19:02"])
    XCTAssertTrue(t.estimated)
  }

  /** Kemenag (myQuran) January 2026 times; the calculator uses each city's fitted row from cities.json. */
  func testFallbackWithDipsMatchesKemenag() throws {
    let kemenag: [(String, String, Int, [String])] = [
      ("1219", "Asia/Jakarta", 1, ["04:15", "05:30", "11:56", "15:22", "18:16", "19:27"]),
      ("1219", "Asia/Jakarta", 15, ["04:23", "05:37", "12:02", "15:26", "18:21", "19:31"]),
      ("1219", "Asia/Jakarta", 31, ["04:31", "05:43", "12:06", "15:26", "18:23", "19:31"]),
      ("3319", "Asia/Jayapura", 1, ["04:21", "05:40", "12:01", "15:27", "18:16", "19:31"]),
      ("3319", "Asia/Jayapura", 15, ["04:29", "05:46", "12:07", "15:31", "18:21", "19:35"]),
      ("3319", "Asia/Jayapura", 31, ["04:36", "05:52", "12:11", "15:32", "18:24", "19:36"]),
    ]
    for (id, zone, d, want) in kemenag {
      let city = try XCTUnwrap(City.byId(id))
      var c = Calendar(identifier: .gregorian)
      c.timeZone = TimeZone(identifier: zone)!
      let t = try XCTUnwrap(Schedule.calculate(lat: city.lat, lon: city.lon, dip: city.dip, twilight: city.twilight,
                                               day: DateComponents(year: 2026, month: 1, day: d)))
      for (p, w) in zip(Prayer.allCases, want) {
        let got = t.times[p]!
        let kemenagAt = c.date(bySettingHour: Int(w.prefix(2))!, minute: Int(w.suffix(2))!, second: 0,
                               of: c.date(from: DateComponents(year: 2026, month: 1, day: d))!)!
        XCTAssertLessThanOrEqual(abs(got.timeIntervalSince(kemenagAt)), 120, "\(id) \(p) Jan \(d): \(Notifications.hm(got, c)) vs \(w)")
      }
    }
  }

  func testNextSkipsTerbitAndCurrentMinute() {
    XCTAssertEqual(Schedule.next(after: at(14, 4, 1), in: [day(14)])?.prayer, .dzuhur)
  }

  func testToggleKeepsLastPrayer() {
    XCTAssertEqual(Settings.toggle([.maghrib], .maghrib), [.maghrib])
    XCTAssertEqual(Settings.toggle([.maghrib, .isya], .maghrib), [.isya])
    XCTAssertEqual(Settings.toggle([.isya], nil), Set(Prayer.five))
  }
}

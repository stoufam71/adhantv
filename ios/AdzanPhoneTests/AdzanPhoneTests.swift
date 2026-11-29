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

  func testNextSkipsTerbitAndCurrentMinute() {
    XCTAssertEqual(Schedule.next(after: at(14, 4, 1), in: [day(14)])?.prayer, .dzuhur)
  }

  func testToggleKeepsLastPrayer() {
    XCTAssertEqual(Settings.toggle([.maghrib], .maghrib), [.maghrib])
    XCTAssertEqual(Settings.toggle([.maghrib, .isya], .maghrib), [.isya])
    XCTAssertEqual(Settings.toggle([.isya], nil), Set(Prayer.five))
  }
}

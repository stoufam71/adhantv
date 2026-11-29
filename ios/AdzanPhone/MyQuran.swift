import Foundation

/** Kemenag (Bimas Islam) prayer schedules via api.myquran.com. */
enum MyQuran {
  private struct Month: Decodable {
    struct Body: Decodable { let jadwal: [Day] }
    struct Day: Decodable { let date, subuh, terbit, dzuhur, ashar, maghrib, isya: String }
    let data: Body
  }

  static func monthURL(cityId: String, year: Int, month: Int) -> URL {
    URL(string: String(format: "https://api.myquran.com/v2/sholat/jadwal/%@/%04d/%02d", cityId, year, month))!
  }

  /** Throws on a bad response, so a cache is only written from a body that parses. */
  static func fetchMonth(cityId: String, year: Int, month: Int) async throws -> Data {
    var req = URLRequest(url: monthURL(cityId: cityId, year: year, month: month), timeoutInterval: 10)
    req.setValue("AdzanTV/1.0", forHTTPHeaderField: "User-Agent")
    let (data, resp) = try await URLSession.shared.data(for: req)
    guard (resp as? HTTPURLResponse)?.statusCode == 200 else { throw URLError(.badServerResponse) }
    _ = try parse(data, calendar: .current)
    return data
  }

  /** Each day of a month body, keyed "yyyy-MM-dd", with times in [calendar]'s zone. */
  static func parse(_ json: Data, calendar: Calendar) throws -> [String: DayTimes] {
    let month = try JSONDecoder().decode(Month.self, from: json)
    var out: [String: DayTimes] = [:]
    for d in month.data.jadwal {
      let ymd = d.date.split(separator: "-").compactMap { Int($0) }
      guard ymd.count == 3 else { throw URLError(.cannotParseResponse) }
      let raw: [Prayer: String] = [.subuh: d.subuh, .terbit: d.terbit, .dzuhur: d.dzuhur, .ashar: d.ashar, .maghrib: d.maghrib, .isya: d.isya]
      var times: [Prayer: Date] = [:]
      for (p, hm) in raw {
        let parts = hm.split(separator: ":").compactMap { Int($0) }
        guard parts.count == 2,
              let at = calendar.date(from: DateComponents(year: ymd[0], month: ymd[1], day: ymd[2], hour: parts[0], minute: parts[1]))
        else { throw URLError(.cannotParseResponse) }
        times[p] = at
      }
      out[d.date] = DayTimes(times: times, estimated: false)
    }
    return out
  }
}

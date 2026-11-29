import BackgroundTasks
import Foundation
import UserNotifications

/** A local notification to schedule, before it becomes a UNNotificationRequest. */
struct Alert: Equatable {
  let id: String
  let title: String
  let body: String
  let at: Date
}

enum Notifications {
  /** iOS keeps at most 64 pending local notifications per app. */
  static let limit = 64
  static let openAppTitle = "Buka Adzan untuk memperbarui jadwal"
  static let refreshTask = "id.adzantv.phone.refresh"

  /**
   * The rolling window (KTD9): adhan and reminder alerts strictly after [now], earliest first, up to 63,
   * then one alert a minute after the last asking the user to open the app. Empty when nothing is on.
   */
  static func plan(days: [DayTimes], settings: Settings, cityName: String, now: Date, calendar: Calendar = .current) -> [Alert] {
    var alerts: [Alert] = []
    for day in days {
      for (prayer, at) in day.times where prayer.obligatory {
        let body = "\(hm(at, calendar)) · \(cityName)"
        let stamp = Int(at.timeIntervalSince1970)
        if settings.adhanOn {
          alerts.append(Alert(id: "adhan-\(stamp)", title: "Waktunya \(prayer.label)", body: body, at: at))
        }
        if settings.reminderOn && settings.reminderPrayers.contains(prayer) {
          let remindAt = at.addingTimeInterval(TimeInterval(-60 * settings.reminderMinutes))
          alerts.append(Alert(id: "reminder-\(stamp)", title: "\(prayer.label) \(settings.reminderMinutes) menit lagi", body: body, at: remindAt))
        }
      }
    }
    let window = Array(alerts.filter { $0.at > now }.sorted { $0.at < $1.at }.prefix(limit - 1))
    guard let last = window.last else { return [] }
    return window + [Alert(id: "open-app", title: openAppTitle, body: "", at: last.at.addingTimeInterval(60))]
  }

  static func hm(_ date: Date, _ calendar: Calendar) -> String {
    let c = calendar.dateComponents([.hour, .minute], from: date)
    return String(format: "%02d:%02d", c.hour!, c.minute!)
  }

  /** Replaces every pending notification with [alerts] and asks iOS for the next background refresh. */
  static func apply(_ alerts: [Alert]) async {
    let center = UNUserNotificationCenter.current()
    center.removeAllPendingNotificationRequests()
    for a in alerts {
      let content = UNMutableNotificationContent()
      content.title = a.title
      content.body = a.body
      content.sound = .default
      let when = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute, .second], from: a.at)
      try? await center.add(UNNotificationRequest(identifier: a.id, content: content, trigger: UNCalendarNotificationTrigger(dateMatching: when, repeats: false)))
    }
    let req = BGAppRefreshTaskRequest(identifier: refreshTask)
    req.earliestBeginDate = Date().addingTimeInterval(6 * 3600)
    try? BGTaskScheduler.shared.submit(req)
  }
}

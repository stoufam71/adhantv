import SwiftUI
import UserNotifications

@main
struct AdzanPhoneApp: App {
  @State private var prefs = Prefs()
  @State private var model = Model()
  @Environment(\.scenePhase) private var phase

  init() { UNUserNotificationCenter.current().delegate = Presenter.shared }

  var body: some Scene {
    WindowGroup {
      let p = Palette.of(prefs.settings.palette)
      NavigationStack { HomeView() }
        .environment(prefs)
        .environment(model)
        .tint(p.accent)
        .preferredColorScheme(.dark)
        .task { await model.refresh(prefs.settings, askPermission: true) }
        .onChange(of: prefs.settings) { _, s in Task { await model.refresh(s) } }
        .onChange(of: phase) { _, ph in if ph == .active { Task { await model.refresh(prefs.settings) } } }
    }
    .backgroundTask(.appRefresh(Notifications.refreshTask)) {
      await Model.reschedule(Prefs().settings)
    }
  }
}

/** Shows alerts while the app is open too; iOS hides them by default, and Huawei Health only forwards what is shown. */
final class Presenter: NSObject, UNUserNotificationCenterDelegate {
  static let shared = Presenter()
  func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification) async -> UNNotificationPresentationOptions {
    [.banner, .list, .sound]
  }
}

/** Today's and the coming days' times plus notification permission, shared by both screens. */
@MainActor @Observable final class Model {
  var days: [DayTimes] = []
  var alertsDenied = false
  private var pending: Task<[DayTimes], Never>?

  func refresh(_ s: Settings, askPermission: Bool = false) async {
    let center = UNUserNotificationCenter.current()
    if askPermission { _ = try? await center.requestAuthorization(options: [.alert, .sound]) }
    alertsDenied = await center.notificationSettings().authorizationStatus == .denied
    // one reschedule at a time, in order, so the latest settings are the ones left pending
    let previous = pending
    let task = Task { _ = await previous?.value; return await Self.reschedule(s) }
    pending = task
    let result = await task.value
    if pending == task { days = result }
  }

  /** Loads the schedule and rebuilds the notification window; also run from the background refresh task. */
  @discardableResult nonisolated static func reschedule(_ s: Settings) async -> [DayTimes] {
    guard let city = City.byId(s.cityId) else {
      await Notifications.apply([])
      return []
    }
    // 10 alerts a day at most, so 8 days always fill the 63-alert window
    let days = await Schedule.days(city: city, from: Date(), count: 8)
    await Notifications.apply(Notifications.plan(days: days, settings: s, cityName: city.name, now: Date()))
    return days
  }
}

import SwiftUI

/** A dark-room palette copied from the TV's ui/Theme.kt. */
struct Palette: Identifiable {
  let id: String
  let name: String
  let ground, surface, line, accent, text, dim: Color

  static let all = [
    Palette(id: "kiswah", name: "Kiswah", ground: hex(0x0B0A08), surface: hex(0x17140F), line: hex(0xB8964F), accent: hex(0xD9B76A), text: hex(0xD8CDB4), dim: hex(0x8C8370)),
    Palette(id: "nabawi", name: "Hijau Nabawi", ground: hex(0x071A15), surface: hex(0x0E2A22), line: hex(0xB8964F), accent: hex(0xD9B76A), text: hex(0xDCD3BC), dim: hex(0x8FA89C)),
    Palette(id: "iznik", name: "Teal Iznik", ground: hex(0x061A1C), surface: hex(0x0D2A2D), line: hex(0xB8964F), accent: hex(0x4FB3A9), text: hex(0xDAD6C8), dim: hex(0x86A3A0)),
    Palette(id: "lapis", name: "Lapis Malam", ground: hex(0x060E1F), surface: hex(0x0D1C38), line: hex(0xB8964F), accent: hex(0xD9B76A), text: hex(0xD8CFBA), dim: hex(0x8593AD)),
  ]

  static func of(_ id: String) -> Palette { all.first { $0.id == id } ?? all[0] }

  private static func hex(_ v: UInt32) -> Color {
    Color(red: Double(v >> 16 & 0xFF) / 255, green: Double(v >> 8 & 0xFF) / 255, blue: Double(v & 0xFF) / 255)
  }
}

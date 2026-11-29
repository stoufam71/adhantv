package id.adzantv.phone.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/** The TV's four dark palettes (app/src/main/java/id/adzantv/ui/Theme.kt), without the ornament colour. */
class Palette(
  val id: String,
  val name: String,
  val ground: Color,
  val surface: Color,
  val line: Color,
  val accent: Color, // next prayer
  val text: Color,
  val dim: Color, // secondary text
)

val Palettes = listOf(
  Palette("kiswah", "Kiswah", Color(0xFF0B0A08), Color(0xFF17140F), Color(0xFFB8964F), Color(0xFFD9B76A), Color(0xFFD8CDB4), Color(0xFF8C8370)),
  Palette("nabawi", "Hijau Nabawi", Color(0xFF071A15), Color(0xFF0E2A22), Color(0xFFB8964F), Color(0xFFD9B76A), Color(0xFFDCD3BC), Color(0xFF8FA89C)),
  Palette("iznik", "Teal Iznik", Color(0xFF061A1C), Color(0xFF0D2A2D), Color(0xFFB8964F), Color(0xFF4FB3A9), Color(0xFFDAD6C8), Color(0xFF86A3A0)),
  Palette("lapis", "Lapis Malam", Color(0xFF060E1F), Color(0xFF0D1C38), Color(0xFFB8964F), Color(0xFFD9B76A), Color(0xFFD8CFBA), Color(0xFF8593AD)),
)

fun paletteOf(id: String?): Palette = Palettes.firstOrNull { it.id == id } ?: Palettes[0]

/** Material3 defaults are a light purple theme; every role here comes from the palette. */
fun Palette.scheme(): ColorScheme = darkColorScheme(
  primary = accent,
  onPrimary = ground,
  secondaryContainer = surface,
  onSecondaryContainer = text,
  background = ground,
  onBackground = text,
  surface = ground,
  onSurface = text,
  surfaceContainer = surface,
  surfaceVariant = surface,
  onSurfaceVariant = dim,
  outline = line,
  outlineVariant = dim.copy(alpha = 0.4f),
)

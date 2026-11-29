package id.adzantv.phone

import android.content.Context
import org.json.JSONArray
import kotlin.math.cos

/** One row of assets/cities.json: myQuran id, Kemenag name, province, and coordinates and elevation dips fitted to its times. */
data class CityRow(
  val id: String,
  val name: String,
  val province: String,
  val lat: Double,
  val lon: Double,
  val dip: Double,
  val twilight: Double,
)

/** Kemenag names are upper case: "KAB. ACEH BARAT" reads "Kab. Aceh Barat". */
fun titleCase(s: String) = s.lowercase().split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

object CityList {
  fun load(ctx: Context): List<CityRow> = parse(ctx.assets.open("cities.json").bufferedReader().use { it.readText() })

  fun parse(json: String): List<CityRow> {
    val arr = JSONArray(json)
    return (0 until arr.length()).map { arr.getJSONArray(it) }
      .map { CityRow(it.getString(0), it.getString(1), it.getString(2), it.getDouble(3), it.getDouble(4), it.getDouble(5), it.getDouble(6)) }
  }

  /** Equirectangular distance is exact enough at city spacing within Indonesia. */
  fun nearest(rows: List<CityRow>, lat: Double, lon: Double): CityRow {
    val k = cos(Math.toRadians(lat))
    return rows.minBy { (it.lat - lat).let { d -> d * d } + ((it.lon - lon) * k).let { d -> d * d } }
  }
}

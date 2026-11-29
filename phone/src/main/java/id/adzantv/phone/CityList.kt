package id.adzantv.phone

import android.content.Context
import org.json.JSONArray
import kotlin.math.cos

/** One row of assets/cities.json: myQuran id, Kemenag name, province and coordinates fitted to its times. */
data class CityRow(val id: String, val name: String, val province: String, val lat: Double, val lon: Double)

object CityList {
  fun load(ctx: Context): List<CityRow> = parse(ctx.assets.open("cities.json").bufferedReader().use { it.readText() })

  fun parse(json: String): List<CityRow> {
    val arr = JSONArray(json)
    return (0 until arr.length()).map { arr.getJSONArray(it) }
      .map { CityRow(it.getString(0), it.getString(1), it.getString(2), it.getDouble(3), it.getDouble(4)) }
  }

  /** Equirectangular distance is exact enough at city spacing within Indonesia. */
  fun nearest(rows: List<CityRow>, lat: Double, lon: Double): CityRow {
    val k = cos(Math.toRadians(lat))
    return rows.minBy { (it.lat - lat).let { d -> d * d } + ((it.lon - lon) * k).let { d -> d * d } }
  }
}

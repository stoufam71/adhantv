package id.adzantv.phone

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class CityListTest {
  // Gradle runs unit tests from the module directory
  private val rows = CityList.parse(File("src/main/assets/cities.json").readText())

  @Test fun parsesEveryRow() {
    assertEquals(517, rows.size)
  }

  @Test fun nearestToBandungIsKotaBandung() {
    val c = CityList.nearest(rows, -6.91, 107.61)
    assertEquals("1219" to "KOTA BANDUNG", c.id to c.name)
  }

  @Test fun kabupatenIsTitleCased() {
    assertEquals("Kab. Aceh Barat", titleCase("KAB. ACEH BARAT"))
  }
}

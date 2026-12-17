package com.indiabuilds.atlas

import com.indiabuilds.atlas.data.AtlasLoader
import com.indiabuilds.atlas.data.Status
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AtlasDataTest {

    private val dir = File("src/commonMain/composeResources/files")

    private fun read(name: String) = File(dir, name).readText()

    @Test
    fun atlasParses() {
        val atlas = AtlasLoader.loadAtlas(read("atlas_all.json"))
        assertEquals(1313, atlas.items.size, "items")
        assertEquals(48, atlas.sectors.size, "sectors")
        assertEquals(34, atlas.programmes.size, "programmes")
        assertEquals(33, atlas.partners.size, "partners")
        assertEquals("15 December 2026", atlas.asOf)
        assertEquals(62, atlas.items.count { it.path != null }, "route corridors")
        assertEquals(621, atlas.items.count { it.status == Status.OP }, "operational")
        assertEquals(412, atlas.items.count { it.status == Status.UC }, "under construction")
        assertEquals(206, atlas.items.count { it.status == Status.PROP }, "proposed")
        assertEquals(74, atlas.items.count { it.status == Status.PART }, "partly operational")
        assertTrue(atlas.items.all { it.name.isNotBlank() && it.haystack.isNotBlank() })
        assertTrue(atlas.sectorMap.containsKey(atlas.items.first().sector))
    }

    @Test
    fun placesAndGeoParse() {
        val places = AtlasLoader.loadPlaces(read("places.json"))
        assertEquals(225, places.size, "places")
        assertTrue(places.all { it.name.isNotBlank() })

        val geo = AtlasLoader.loadGeo(read("india_geo.json"))
        assertEquals(36, geo.size, "state polygons")
        assertTrue(geo.all { it.rings.isNotEmpty() && it.rings.first().size % 2 == 0 })
    }
}

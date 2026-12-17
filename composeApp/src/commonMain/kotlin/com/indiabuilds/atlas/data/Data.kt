package com.indiabuilds.atlas.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------- colours

/** Parses "#RRGGBB" / "#AARRGGBB" into a Compose Color. */
fun parseHexColor(hex: String): Color {
    val h = hex.removePrefix("#")
    val v = h.toLong(16)
    return when (h.length) {
        6 -> Color(0xFF000000L or v)
        8 -> Color(v)
        else -> Color(0xFF9E9E9E)
    }
}

// ---------------------------------------------------------------- model

enum class Status(val key: String, val label: String, val color: Color) {
    OP("op", "Operational", Color(0xFF34D399)),
    PART("part", "Partly operational", Color(0xFF2DD4BF)),
    UC("uc", "Under construction", Color(0xFFFBBF24)),
    PROP("prop", "Proposed / approved", Color(0xFF818CF8));

    companion object {
        fun of(key: String): Status = entries.firstOrNull { it.key == key } ?: PROP
    }
}

val KIND_ORDER = listOf("startup", "deal", "lab", "army", "navy", "iaf", "redev")
val KIND_LABELS = mapOf(
    "startup" to "Startup", "deal" to "Deal", "lab" to "Gov lab",
    "army" to "Army", "navy" to "Navy", "iaf" to "Air Force", "redev" to "Redevelopment"
)

data class Sector(val key: String, val label: String, val group: String, val color: Color)

data class Project(
    val id: String,
    val name: String,
    val sector: String,
    val fam: String,
    val status: Status,
    val state: String,
    val lat: Double?,
    val lon: Double?,
    val description: String,
    val facts: List<String>,
    val tags: List<String>,
    val col: Set<String>,
    val path: List<Pair<Double, Double>>?,
    val haystack: String
)

data class Programme(val name: String, val category: String, val description: String, val facts: List<String>)

data class Partner(
    val country: String,
    val org: String,
    val area: String,
    val status: Status,
    val sector: String,
    val description: String,
    val facts: List<String>
)

data class Place(val name: String, val state: String, val lat: Double, val lon: Double, val kind: String, val prio: Int)

class GeoState(val name: String, val rings: List<FloatArray>, val cx: Float, val cy: Float, val area: Float) {
    val bbox: FloatArray = run {
        var x0 = Float.MAX_VALUE; var y0 = Float.MAX_VALUE
        var x1 = -Float.MAX_VALUE; var y1 = -Float.MAX_VALUE
        for (r in rings) {
            var i = 0
            while (i + 1 < r.size) {
                if (r[i] < x0) x0 = r[i]
                if (r[i] > x1) x1 = r[i]
                if (r[i + 1] < y0) y0 = r[i + 1]
                if (r[i + 1] > y1) y1 = r[i + 1]
                i += 2
            }
        }
        floatArrayOf(x0, y0, x1, y1)
    }
}

data class Atlas(
    val name: String,
    val asOf: String,
    val sectors: List<Sector>,
    val items: List<Project>,
    val programmes: List<Programme>,
    val partners: List<Partner>
) {
    val sectorMap: Map<String, Sector> = sectors.associateBy { it.key }
    val states: List<String> = items.map { it.state }.filter { it.isNotBlank() }.distinct().sorted()
    val kinds: List<String> = KIND_ORDER.filter { k -> items.any { k in it.tags } }
}

// ---------------------------------------------------------------- projection

const val LON0 = 67.5
const val LAT1 = 37.5
const val LON_K = 0.93
val WORLD_W = ((98.0 - LON0) * LON_K).toFloat()
val WORLD_H = (LAT1 - 6.0).toFloat()

fun worldX(lon: Double): Float = ((lon - LON0) * LON_K).toFloat()
fun worldY(lat: Double): Float = (LAT1 - lat).toFloat()

fun buildLandPath(states: List<GeoState>): Path {
    val path = Path()
    path.fillType = PathFillType.EvenOdd
    for (s in states) for (r in s.rings) {
        var i = 0
        while (i + 1 < r.size) {
            val x = worldX(r[i].toDouble())
            val y = worldY(r[i + 1].toDouble())
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            i += 2
        }
        path.close()
    }
    return path
}

fun buildStatePath(s: GeoState): Path {
    val path = Path()
    path.fillType = PathFillType.EvenOdd
    for (r in s.rings) {
        var i = 0
        while (i + 1 < r.size) {
            val x = worldX(r[i].toDouble())
            val y = worldY(r[i + 1].toDouble())
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            i += 2
        }
        path.close()
    }
    return path
}

fun buildRoutePath(pts: List<Pair<Double, Double>>): Path {
    val path = Path()
    pts.forEachIndexed { i, (lat, lon) ->
        val x = worldX(lon)
        val y = worldY(lat)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
}

fun distKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val p1 = lat1 * PI / 180.0
    val p2 = lat2 * PI / 180.0
    val dp = (lat2 - lat1) * PI / 180.0
    val dl = (lon2 - lon1) * PI / 180.0
    val a = sin(dp / 2) * sin(dp / 2) + cos(p1) * cos(p2) * sin(dl / 2) * sin(dl / 2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}

/** Even-odd ray casting across all rings of a state. */
fun pointInState(s: GeoState, lon: Double, lat: Double): Boolean {
    val b = s.bbox
    if (lon < b[0] || lon > b[2] || lat < b[1] || lat > b[3]) return false
    var inside = false
    for (r in s.rings) {
        var j = r.size - 2
        var i = 0
        while (i + 1 < r.size) {
            val xi = r[i].toDouble(); val yi = r[i + 1].toDouble()
            val xj = r[j].toDouble(); val yj = r[j + 1].toDouble()
            if ((yi > lat) != (yj > lat) && lon < (xj - xi) * (lat - yi) / (yj - yi) + xi) inside = !inside
            j = i
            i += 2
        }
    }
    return inside
}

// ---------------------------------------------------------------- JSON loading

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

private fun JsonObject.str(key: String, fallback: String = ""): String =
    (this[key] as? JsonPrimitive)?.contentOrNullSafe() ?: fallback

private fun JsonPrimitive.contentOrNullSafe(): String? = if (this is JsonPrimitive) content else null

private fun JsonObject.num(key: String): Double? = (this[key] as? JsonPrimitive)?.doubleOrNull
private fun JsonObject.int(key: String, fallback: Int): Int = (this[key] as? JsonPrimitive)?.intOrNull ?: fallback
private fun JsonObject.arr(key: String): JsonArray? = (this[key] as? JsonArray)
private fun JsonArray.strings(): List<String> = mapNotNull { (it as? JsonPrimitive)?.contentOrNullSafe() }

object AtlasLoader {

    fun loadAtlas(text: String): Atlas {
        val root = json.parseToJsonElement(text).jsonObject
        val secArr = root.arr("sectors") ?: JsonArray(emptyList())
        val sectors = secArr.map {
            val o = it.jsonObject
            Sector(o.str("key"), o.str("label"), o.str("group"), parseHexColor(o.str("color", "#9E9E9E")))
        }
        val labelOf = sectors.associate { it.key to it.label }

        val itemArr = root.arr("items") ?: JsonArray(emptyList())
        val items = itemArr.map { el ->
            val o = el.jsonObject
            val pathArr = o.arr("path")
            val path = pathArr?.map { pt ->
                val a = pt.jsonArray
                Pair(a[0].jsonPrimitive.doubleOrNull ?: 0.0, a[1].jsonPrimitive.doubleOrNull ?: 0.0)
            }
            val name = o.str("n")
            val sector = o.str("s")
            val state = o.str("stt")
            val desc = o.str("d")
            val facts = o.arr("f")?.strings() ?: emptyList()
            val tags = o.arr("t")?.strings() ?: emptyList()
            Project(
                id = o.str("id"),
                name = name,
                sector = sector,
                fam = o.str("fam", sector),
                status = Status.of(o.str("st")),
                state = state,
                lat = o.num("lat"),
                lon = o.num("lon"),
                description = desc,
                facts = facts,
                tags = tags,
                col = (o.arr("col")?.strings() ?: emptyList()).toSet(),
                path = path,
                haystack = (name + " " + state + " " + desc + " " + (labelOf[sector] ?: "") + " " +
                    tags.joinToString(" ") + " " + facts.joinToString(" ")).lowercase()
            )
        }

        val programmes = root.arr("programmes")?.map {
            val o = it.jsonObject
            Programme(o.str("n"), o.str("c"), o.str("d"), o.arr("f")?.strings() ?: emptyList())
        } ?: emptyList()

        val partners = root.arr("partners")?.map {
            val o = it.jsonObject
            Partner(
                o.str("co"), o.str("org"), o.str("area"), Status.of(o.str("st")), o.str("s"),
                o.str("d"), o.arr("f")?.strings() ?: emptyList()
            )
        } ?: emptyList()

        return Atlas(root.str("name"), root.str("asOf"), sectors, items, programmes, partners)
    }

    fun loadPlaces(text: String): List<Place> =
        json.parseToJsonElement(text).jsonArray.map {
            val o = it.jsonObject
            Place(o.str("n"), o.str("st"), o.num("lat") ?: 0.0, o.num("lon") ?: 0.0, o.str("k"), o.int("p", 1))
        }

    fun loadGeo(text: String): List<GeoState> {
        val states = json.parseToJsonElement(text).jsonObject.arr("states") ?: JsonArray(emptyList())
        return states.map { el ->
            val s = el.jsonObject
            val rs = s.arr("r") ?: JsonArray(emptyList())
            val rings = rs.map { ringEl ->
                val a = ringEl.jsonArray
                FloatArray(a.size) { i -> (a[i].jsonPrimitive.doubleOrNull ?: 0.0).toFloat() }
            }
            val c = s.arr("c") ?: JsonArray(emptyList())
            GeoState(
                s.str("n"), rings,
                c.getOrNull(0)?.jsonPrimitive?.doubleOrNull?.toFloat() ?: 0f,
                c.getOrNull(1)?.jsonPrimitive?.doubleOrNull?.toFloat() ?: 0f,
                (s.num("a") ?: 0.0).toFloat()
            )
        }
    }
}

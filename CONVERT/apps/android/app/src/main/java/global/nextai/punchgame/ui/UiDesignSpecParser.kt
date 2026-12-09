package global.nextai.punchgame.ui

import android.content.Context
import android.content.res.XmlResourceParser
import androidx.compose.ui.graphics.Color
import global.nextai.punchgame.R
import global.nextai.punchgame.model.CharacterSkinType
import global.nextai.punchgame.model.PunchWeaponType
import org.xmlpull.v1.XmlPullParser

data class NineSliceBorder(
    val left: Int,
    val bottom: Int,
    val right: Int,
    val top: Int
)

data class XmlWeaponSkinPair(
    val index: Int,
    val weapon: PunchWeaponType,
    val weaponIcon: String,
    val weaponShopCard: String,
    val weaponUnlockRender: String,
    val weaponPrompt: String,
    val weaponCrosshair: String,
    val crosshairColor: Color,
    val weaponUnlockLvl: Int,
    val skin: CharacterSkinType,
    val skinSprite: String,
    val skinWidthPx: Int,
    val skinHeightPx: Int,
    val skinUnlockLvl: Int
)

data class XmlRoomTheme(
    val index: Int,
    val name: String,
    val wallTex: String,
    val floorTex: String,
    val rugTex: String,
    val posterPrimary: String,
    val posterSecondary: String,
    val propLeft: String,
    val propRight: String
)

data class XmlUiNodeSpec(
    val id: String,
    val sprite: String = "",
    val posX: Int = 0,
    val posY: Int = 0,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val color: Color = Color.White,
    val text: String = "",
    val slice9: Boolean = false
)

data class LoadedUiDesignSpec(
    val referenceWidthPx: Int,
    val referenceHeightPx: Int,
    val colors: Map<String, Color>,
    val nineSliceBorders: Map<String, NineSliceBorder>,
    val weaponSkinPairs: List<XmlWeaponSkinPair>,
    val roomThemes: List<XmlRoomTheme>,
    val screenNodes: Map<String, Map<String, XmlUiNodeSpec>>
) {
    fun color(id: String, fallback: Color = Color.White): Color = colors[id] ?: fallback
}

object UiDesignSpecParser {
    private var cachedSpec: LoadedUiDesignSpec? = null

    fun parseHexColor(hex: String, fallback: Color = Color.White): Color {
        val clean = hex.trim().removePrefix("#")
        return try {
            when (clean.length) {
                6 -> Color(("FF$clean").toLong(16))
                8 -> Color(clean.toLong(16))
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private fun parsePairInts(raw: String?, defaultA: Int = 0, defaultB: Int = 0): Pair<Int, Int> {
        if (raw.isNullOrBlank()) return defaultA to defaultB
        val sep = if (raw.contains("x")) "x" else ","
        val parts = raw.split(sep).map { it.trim() }
        val a = parts.getOrNull(0)?.toFloatOrNull()?.toInt() ?: defaultA
        val b = parts.getOrNull(1)?.toFloatOrNull()?.toInt() ?: defaultB
        return a to b
    }

    fun load(context: Context): LoadedUiDesignSpec {
        cachedSpec?.let { return it }

        val colors = mutableMapOf<String, Color>()
        val nineSlice = mutableMapOf<String, NineSliceBorder>()
        val pairs = mutableListOf<XmlWeaponSkinPair>()
        val themes = mutableListOf<XmlRoomTheme>()
        val screens = mutableMapOf<String, MutableMap<String, XmlUiNodeSpec>>()
        var refW = 1080
        var refH = 1920
        var currentScreenId: String? = null

        try {
            val parser: XmlResourceParser = context.resources.getXml(R.xml.ui_design_spec)
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "UiDesignSpecification" -> {
                            refW = parser.getAttributeValue(null, "referenceWidthPx")?.toIntOrNull() ?: 1080
                            refH = parser.getAttributeValue(null, "referenceHeightPx")?.toIntOrNull() ?: 1920
                        }
                        "Color" -> {
                            val id = parser.getAttributeValue(null, "id") ?: ""
                            val hex = parser.getAttributeValue(null, "hex") ?: "#FFFFFFFF"
                            if (id.isNotEmpty()) {
                                colors[id] = parseHexColor(hex)
                            }
                        }
                        "Sprite" -> {
                            val file = parser.getAttributeValue(null, "file") ?: ""
                            val borderRaw = parser.getAttributeValue(null, "borderLBRT") ?: "0,0,0,0"
                            val bParts = borderRaw.split(",").map { it.trim().toIntOrNull() ?: 0 }
                            if (file.isNotEmpty() && bParts.size == 4) {
                                nineSlice[file] = NineSliceBorder(bParts[0], bParts[1], bParts[2], bParts[3])
                            }
                        }
                        "Screen" -> {
                            val sId = parser.getAttributeValue(null, "id") ?: ""
                            if (sId.isNotEmpty()) {
                                currentScreenId = sId
                                screens.putIfAbsent(sId, mutableMapOf())
                            }
                        }
                        "Node" -> {
                            val sId = currentScreenId
                            val nId = parser.getAttributeValue(null, "id") ?: ""
                            if (sId != null && nId.isNotEmpty()) {
                                val sprite = parser.getAttributeValue(null, "sprite") ?: ""
                                val (px, py) = parsePairInts(parser.getAttributeValue(null, "pos"), 0, 0)
                                val (sw, sh) = parsePairInts(parser.getAttributeValue(null, "size"), 0, 0)
                                val cHex = parser.getAttributeValue(null, "color") ?: "#FFFFFFFF"
                                val text = parser.getAttributeValue(null, "text") ?: ""
                                val slice9 = parser.getAttributeValue(null, "slice9") == "true"
                                screens[sId]?.put(
                                    nId,
                                    XmlUiNodeSpec(
                                        id = nId,
                                        sprite = sprite,
                                        posX = px,
                                        posY = py,
                                        widthPx = sw,
                                        heightPx = sh,
                                        color = parseHexColor(cHex),
                                        text = text,
                                        slice9 = slice9
                                    )
                                )
                            }
                        }
                        "Pair" -> {
                            val idx = parser.getAttributeValue(null, "index")?.toIntOrNull() ?: pairs.size
                            val wCode = parser.getAttributeValue(null, "weaponCode") ?: "BOXING_GLOVE"
                            val wType = PunchWeaponType.entries.find { it.name == wCode || it.code == wCode }
                                ?: PunchWeaponType.BOXING_GLOVE
                            val sCode = parser.getAttributeValue(null, "skinCode") ?: "CLASSIC"
                            val sType = CharacterSkinType.entries.find { it.name == sCode || it.code == sCode }
                                ?: CharacterSkinType.CLASSIC
                            val (skinW, skinH) = parsePairInts(parser.getAttributeValue(null, "skinSize"), 150, 350)
                            pairs.add(
                                XmlWeaponSkinPair(
                                    index = idx,
                                    weapon = wType,
                                    weaponIcon = parser.getAttributeValue(null, "weaponIcon") ?: "punch.png",
                                    weaponShopCard = parser.getAttributeValue(null, "shopCard") ?: "1.png",
                                    weaponUnlockRender = parser.getAttributeValue(null, "unlockRender") ?: "PunchRender.png",
                                    weaponPrompt = parser.getAttributeValue(null, "prompt") ?: "Tap To Hit",
                                    weaponCrosshair = parser.getAttributeValue(null, "crosshair") ?: "target.png",
                                    crosshairColor = parseHexColor(parser.getAttributeValue(null, "crosshairColor") ?: "#D4FFFFFF"),
                                    weaponUnlockLvl = parser.getAttributeValue(null, "weaponUnlockLvl")?.toIntOrNull() ?: 1,
                                    skin = sType,
                                    skinSprite = parser.getAttributeValue(null, "skinSprite") ?: "Default.png",
                                    skinWidthPx = skinW,
                                    skinHeightPx = skinH,
                                    skinUnlockLvl = parser.getAttributeValue(null, "skinUnlockLvl")?.toIntOrNull() ?: 1
                                )
                            )
                        }
                        "Theme" -> {
                            val idx = parser.getAttributeValue(null, "index")?.toIntOrNull() ?: themes.size
                            themes.add(
                                XmlRoomTheme(
                                    index = idx,
                                    name = parser.getAttributeValue(null, "name") ?: "Room",
                                    wallTex = parser.getAttributeValue(null, "wallTex") ?: "Wall.png",
                                    floorTex = parser.getAttributeValue(null, "floorTex") ?: "Floor.png",
                                    rugTex = parser.getAttributeValue(null, "rugTex") ?: "Carpet.png",
                                    posterPrimary = parser.getAttributeValue(null, "posterPrimary") ?: "Punch-Me-Level.png",
                                    posterSecondary = parser.getAttributeValue(null, "posterSecondary") ?: "Do_You_Like_Our_Game.png",
                                    propLeft = parser.getAttributeValue(null, "propLeft") ?: "Apple.png",
                                    propRight = parser.getAttributeValue(null, "propRight") ?: "Glass.png"
                                )
                            )
                        }
                    }
                }
                eventType = parser.next()
            }
            parser.close()
        } catch (_: Exception) {
        }

        val spec = LoadedUiDesignSpec(
            referenceWidthPx = refW,
            referenceHeightPx = refH,
            colors = colors,
            nineSliceBorders = nineSlice,
            weaponSkinPairs = pairs,
            roomThemes = themes,
            screenNodes = screens
        )
        cachedSpec = spec
        return spec
    }
}

package global.nextai.punchgame.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import global.nextai.punchgame.R
import global.nextai.punchgame.audio.SoundManager
import global.nextai.punchgame.data.PlayerPersistedState
import global.nextai.punchgame.data.SecurePlayerRepository
import global.nextai.punchgame.engine.NextAiPunchPhysicsEngine
import global.nextai.punchgame.model.*
import global.nextai.punchgame.network.NextAiApiClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object SpriteBitmapCache {
    private val cache = mutableMapOf<String, ImageBitmap?>()

    fun get(context: Context, fileName: String): ImageBitmap? {
        if (fileName.isBlank()) return null
        if (cache.containsKey(fileName)) return cache[fileName]
        val bmp = try {
            context.assets.open("sprites/$fileName").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
        cache[fileName] = bmp
        return bmp
    }
}

@Composable
fun rememberSpriteBitmap(fileName: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(fileName) { SpriteBitmapCache.get(context, fileName) }
}

/**
 * Standard Unity UI.Image renderer:
 * - Preserves aspect ratio by default (`ContentScale.Fit`)
 * - Applies exact Unity `m_Color` multiplication (`BlendMode.Modulate`) when `tint != Color.White`
 */
@Composable
fun SpriteImage(
    fileName: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = 1f,
    tint: Color = Color.White
) {
    val bmp = rememberSpriteBitmap(fileName)
    if (bmp != null) {
        val colorFilter = if (tint == Color.White) null else ColorFilter.tint(tint, BlendMode.Modulate)
        Image(
            bitmap = bmp,
            contentDescription = fileName,
            modifier = modifier,
            contentScale = contentScale,
            alpha = alpha.coerceIn(0f, 1f),
            colorFilter = colorFilter
        )
    }
}

/**
 * True Unity 9-Slice (`m_Type = 1 Sliced`) Sprite Renderer using `borderLBRT` from `ui_design_spec.xml`.
 * Prevents corner/border distortion on `ui_Slot-Frame.png`, `Circle_512_sa1_116.png`, `circle_512.png`, `ui_Score-Bar.png`, etc.
 */
@Composable
fun NineSliceSpriteImage(
    fileName: String,
    border: NineSliceBorder?,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    alpha: Float = 1f
) {
    val bmp = rememberSpriteBitmap(fileName)
    if (bmp == null) return
    if (border == null || (border.left == 0 && border.right == 0 && border.top == 0 && border.bottom == 0)) {
        SpriteImage(
            fileName = fileName,
            modifier = modifier,
            contentScale = ContentScale.FillBounds,
            alpha = alpha,
            tint = tint
        )
        return
    }
    val colorFilter = if (tint == Color.White) null else ColorFilter.tint(tint, BlendMode.Modulate)
    Canvas(modifier = modifier) {
        val dstW = size.width.roundToInt().coerceAtLeast(1)
        val dstH = size.height.roundToInt().coerceAtLeast(1)
        val srcW = bmp.width
        val srcH = bmp.height

        val sL = border.left.coerceIn(0, srcW / 2)
        val sR = border.right.coerceIn(0, srcW / 2)
        val sT = border.top.coerceIn(0, srcH / 2)
        val sB = border.bottom.coerceIn(0, srcH / 2)

        // Scale corner thickness down proportionally if destination box is smaller than source borders
        val scaleCorner = minOf(
            1f,
            dstW.toFloat() / (sL + sR).coerceAtLeast(1).toFloat(),
            dstH.toFloat() / (sT + sB).coerceAtLeast(1).toFloat()
        )
        val dL = (sL * scaleCorner).roundToInt()
        val dR = (sR * scaleCorner).roundToInt()
        val dT = (sT * scaleCorner).roundToInt()
        val dB = (sB * scaleCorner).roundToInt()

        val srcXs = intArrayOf(0, sL, srcW - sR, srcW)
        val srcYs = intArrayOf(0, sT, srcH - sB, srcH)
        val dstXs = intArrayOf(0, dL, dstW - dR, dstW)
        val dstYs = intArrayOf(0, dT, dstH - dB, dstH)

        for (ry in 0..2) {
            for (rx in 0..2) {
                val sw = srcXs[rx + 1] - srcXs[rx]
                val sh = srcYs[ry + 1] - srcYs[ry]
                val dw = dstXs[rx + 1] - dstXs[rx]
                val dh = dstYs[ry + 1] - dstYs[ry]
                if (sw > 0 && sh > 0 && dw > 0 && dh > 0) {
                    drawImage(
                        image = bmp,
                        srcOffset = IntOffset(srcXs[rx], srcYs[ry]),
                        srcSize = IntSize(sw, sh),
                        dstOffset = IntOffset(dstXs[rx], dstYs[ry]),
                        dstSize = IntSize(dw, dh),
                        alpha = alpha.coerceIn(0f, 1f),
                        colorFilter = colorFilter
                    )
                }
            }
        }
    }
}

enum class OriginalScreenOverlay {
    NONE,
    SPLASH,
    AGE_WELCOME,
    NO_AD,
    SHOP,
    SETTINGS,
    LEVEL_COMPLETE,
    FEATURE_UNLOCK,
    RATE_US,
    THANKS
}

private val TARGET_NOUNS = listOf("Boss", "Uncle", "Ex", "Teacher", "Neighbor", "Friend", "Brother", "Sister", "Hater")

@Composable
fun NextAiPunchApp(
    repository: SecurePlayerRepository,
    soundManager: SoundManager
) {
    val context = LocalContext.current
    val uiSpec = remember { UiDesignSpecParser.load(context) }
    val pairs = uiSpec.weaponSkinPairs
    val roomThemes = uiSpec.roomThemes

    val scope = rememberCoroutineScope()
    var persisted by remember { mutableStateOf(repository.loadState()) }
    var activeOverlay by remember { mutableStateOf(OriginalScreenOverlay.NONE) }

    var selectedWeaponIndex by remember {
        mutableStateOf(
            pairs.indexOfFirst { it.weapon.code == persisted.selectedWeaponCode }.coerceAtLeast(0)
        )
    }
    var selectedSkinIndex by remember {
        mutableStateOf(
            pairs.indexOfFirst { it.skin.code == persisted.selectedSkinCode }.coerceAtLeast(0)
        )
    }
    val currentPair = pairs[selectedWeaponIndex.coerceIn(0, pairs.lastIndex)]
    val currentSkinPair = pairs[selectedSkinIndex.coerceIn(0, pairs.lastIndex)]

    var currentLevelNumber by remember { mutableStateOf(persisted.currentLevel.coerceAtLeast(1)) }
    var targetsKnocked by remember { mutableStateOf(0) }
    var isKoTransitioning by remember { mutableStateOf(false) }
    val targetsTotal = if (currentLevelNumber % 3 == 0) 2 else 1

    var weaponScrollExpanded by remember { mutableStateOf(true) }
    var showTutorialHand by remember { mutableStateOf(true) }
    var unlockedWeaponsMask by remember { mutableStateOf(0b0000111111) }
    var unlockedSkinsMask by remember { mutableStateOf(0b0000111111) }
    var pendingUnlockIndex by remember { mutableStateOf(6) }
    var watchedAdsForUnlock by remember { mutableStateOf(0) }

    // Settings Target Title & Safe Mode state
    var selectedPronoun by remember { mutableStateOf("My") }
    var selectedTargetNoun by remember { mutableStateOf("Boss") }
    var isSafeMode by remember { mutableStateOf(false) }

    val engine = remember { NextAiPunchPhysicsEngine() }
    var frameTick by remember { mutableStateOf(0L) }

    fun savePlayerUpdate(updated: PlayerPersistedState) {
        persisted = updated
        repository.saveState(updated)
    }

    LaunchedEffect(Unit) {
        soundManager.isSoundEnabled = persisted.isSoundOn
        soundManager.updateMusicState(persisted.isMusicOn)
        val fullTitle = if (selectedPronoun.isEmpty()) selectedTargetNoun else "$selectedPronoun $selectedTargetNoun"
        engine.customBubbleText = fullTitle
    }

    LaunchedEffect(currentPair.weapon) {
        while (true) {
            delay(16L)
            engine.stepPhysics(0.016f, currentPair.weapon)
            frameTick += 1L
        }
    }

    val currentTheme = roomThemes[(currentLevelNumber - 1).coerceAtLeast(0) % roomThemes.size]

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colorResource(R.color.black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val tick = frameTick

            // =================================================================
            // 1. FULL-SCREEN 2.5D/3D ROOM GAMEPLAY VIEWPORT (MainLevel.unity)
            // =================================================================
            OriginalRoomGameplayCanvas(
                tick = tick,
                engine = engine,
                levelNumber = currentLevelNumber,
                roomTheme = currentTheme,
                weaponPair = currentPair,
                skinPair = currentSkinPair,
                isSafeMode = isSafeMode,
                targetTitle = if (selectedPronoun.isEmpty()) selectedTargetNoun else "$selectedPronoun $selectedTargetNoun",
                onTapNormalized = { nx, ny ->
                    if (activeOverlay != OriginalScreenOverlay.NONE || isKoTransitioning) return@OriginalRoomGameplayCanvas
                    showTutorialHand = false
                    soundManager.playWeaponSound(currentPair.weapon)
                    val wasAlreadyKo = engine.isRagdollKo
                    val hit = engine.triggerPunchStrike(
                        nx * engine.arenaWidth,
                        ny * engine.arenaHeight,
                        currentPair.weapon
                    )
                    if (hit && !wasAlreadyKo && engine.isRagdollKo) {
                        isKoTransitioning = true
                        soundManager.playSound("ragdoll_ko")
                        targetsKnocked = (targetsKnocked + 1).coerceAtMost(targetsTotal)
                        scope.launch {
                            NextAiApiClient.postTelemetryEvent(
                                "STAGE_KO",
                                GameModeType.UNCLE_RAGDOLL_PUNCH.code,
                                currentPair.weapon.code,
                                currentLevelNumber,
                                engine.score
                            )
                            delay(700L)
                            if (targetsKnocked >= targetsTotal) {
                                soundManager.playSound("level_win")
                                activeOverlay = OriginalScreenOverlay.LEVEL_COMPLETE
                            } else {
                                engine.resetStage(currentLevelNumber, 100f, emptyList())
                            }
                            isKoTransitioning = false
                        }
                    }
                }
            )

            // =================================================================
            // 2. GAMEPLAY CANVAS HUD (100% Exact Unity level1_ui_tree.txt)
            // =================================================================
            // Top-Center: levelCount (pos: (0,-119), size: (378,91) -> 126x30.dp)
            // Tapping Level text advances/cycles level theme for testing without adding non-original buttons
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = dimensionResource(R.dimen.hud_top_margin))
                    .size(
                        width = dimensionResource(R.dimen.hud_level_box_width),
                        height = dimensionResource(R.dimen.hud_level_box_height)
                    )
                    .clickable {
                        soundManager.playSound("ui_click")
                        currentLevelNumber += 1
                        targetsKnocked = 0
                        isKoTransitioning = false
                        engine.resetStage(currentLevelNumber, 100f, emptyList())
                    },
                contentAlignment = Alignment.Center
            ) {
                OutlinedGameText(
                    text = stringResource(R.string.unity_level_format, currentLevelNumber),
                    fontSize = 26.sp,
                    fillColor = colorResource(R.color.unity_hud_level_text),
                    outlineColor = colorResource(R.color.unity_hud_level_outline)
                )
            }

            // Top-Right: CountingBar (pos: (-144,-139), size: (158,153) -> 53x51.dp)
            // Uses ONLY ui_Score-Bar.png + KillCounter (#FF000000 black text inside white lower slot)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(
                        top = dimensionResource(R.dimen.hud_top_margin),
                        end = dimensionResource(R.dimen.hud_side_margin)
                    )
                    .size(
                        width = dimensionResource(R.dimen.hud_counting_bar_width),
                        height = dimensionResource(R.dimen.hud_counting_bar_height)
                    )
                    .clickable {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.RATE_US
                    },
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(
                    fileName = "ui_Score-Bar.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = dimensionResource(R.dimen.hud_kill_counter_bottom)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$targetsKnocked/$targetsTotal",
                        color = colorResource(R.color.unity_hud_kill_counter_text),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // HelpTextCanvas (pos: (0,-548)) + HandIcon (pos: (29,36), size: (117,110) -> ui_Hand_1.png)
            val handWave = sin(tick * 0.14f)
            val badgeBounce = abs(sin(tick * 0.12f)) * 3f
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = dimensionResource(R.dimen.hud_help_prompt_top)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedGameText(
                    text = currentPair.weaponPrompt,
                    fontSize = 22.sp,
                    fillColor = colorResource(R.color.unity_hud_help_prompt_text),
                    outlineColor = colorResource(R.color.unity_hud_level_outline)
                )
                if (showTutorialHand) {
                    Spacer(modifier = Modifier.height(48.dp))
                    SpriteImage(
                        fileName = "ui_Hand_1.png",
                        modifier = Modifier
                            .size(
                                width = dimensionResource(R.dimen.hud_hand_icon_width),
                                height = dimensionResource(R.dimen.hud_hand_icon_height)
                            )
                            .offset(
                                x = (10f + handWave * 6f).dp,
                                y = (12f + handWave * 8f).dp
                            )
                    )
                }
            }

            // =================================================================
            // 3. OPTIONS CANVAS (Top-Left SettingsBtn, ShopBtn, ScrollSelectionInButton)
            // =================================================================
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(
                        start = dimensionResource(R.dimen.hud_side_margin),
                        top = dimensionResource(R.dimen.hud_top_margin)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // SettingsBtn (pos: (98,-113), size: (128,128) -> 43.dp) + alert (1) (size: (42,42) -> 14.dp)
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.hud_icon_btn_size))
                        .clickable {
                            soundManager.playSound("ui_click")
                            activeOverlay = OriginalScreenOverlay.SETTINGS
                        }
                ) {
                    SpriteImage(
                        fileName = "ui_Settings-Btn.png",
                        modifier = Modifier.fillMaxSize()
                    )
                    SpriteImage(
                        fileName = "ui_Exclamation-Mark.png",
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.hud_alert_badge_size))
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = (2f - badgeBounce).dp)
                    )
                }

                // ShopBtn (pos: (98,-261), size: (128,128) -> 43.dp) + alert (size: (42,42) -> 14.dp)
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.hud_icon_btn_size))
                        .clickable {
                            soundManager.playSound("ui_click")
                            activeOverlay = OriginalScreenOverlay.SHOP
                        }
                ) {
                    SpriteImage(
                        fileName = "ui_Shop-Btn.png",
                        modifier = Modifier.fillMaxSize()
                    )
                    SpriteImage(
                        fileName = "ui_Exclamation-Mark.png",
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.hud_alert_badge_size))
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = (2f - badgeBounce).dp)
                    )
                }

                // ScrollSelectionInButton -> ScrollBtn (collapsed 125x91) or Scroll View (expanded 126x726)
                val pillBorder = uiSpec.nineSliceBorders["Circle_512_sa1_116.png"]
                val pillTint = colorResource(R.color.unity_weapon_bar_pill_bg)
                val slotOutlineTint = colorResource(R.color.unity_weapon_slot_outline)
                val slotBgTint = colorResource(R.color.unity_weapon_slot_bg)
                val slotSelectedTint = colorResource(R.color.unity_weapon_slot_selected_bg)
                val slotLockedTint = colorResource(R.color.unity_weapon_slot_locked_overlay)
                val slotLvlTextColor = colorResource(R.color.unity_weapon_slot_lvl_text)

                if (!weaponScrollExpanded) {
                    // ScrollBtn: size=(125,91 -> 42x30.dp), sprite="Circle_512_0" type=1 color=#50000000
                    Box(
                        modifier = Modifier
                            .size(
                                width = dimensionResource(R.dimen.weapon_scroll_collapsed_w),
                                height = dimensionResource(R.dimen.weapon_scroll_collapsed_h)
                            )
                            .clickable {
                                soundManager.playSound("ui_click")
                                weaponScrollExpanded = true
                            },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        NineSliceSpriteImage(
                            fileName = "Circle_512_sa1_116.png",
                            border = pillBorder,
                            modifier = Modifier.fillMaxSize(),
                            tint = pillTint
                        )
                        SpriteImage(
                            fileName = "arrow.png",
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .size(
                                    width = dimensionResource(R.dimen.weapon_arrow_w),
                                    height = dimensionResource(R.dimen.weapon_arrow_h)
                                )
                        )
                    }
                } else {
                    // Scroll View: size=(126,726 -> 42x242.dp), sprite="Circle_512_0" type=1 color=#50000000
                    Box(
                        modifier = Modifier
                            .size(
                                width = dimensionResource(R.dimen.weapon_scroll_width),
                                height = dimensionResource(R.dimen.weapon_scroll_height)
                            )
                    ) {
                        NineSliceSpriteImage(
                            fileName = "Circle_512_sa1_116.png",
                            border = pillBorder,
                            modifier = Modifier.fillMaxSize(),
                            tint = pillTint
                        )

                        // Viewport (pos=(0,-12), size=(0,-153)) -> Scrollable Content
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                                .padding(top = 4.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.weapon_slot_spacing))
                        ) {
                            pairs.forEach { item ->
                                val isSelected = item.index == selectedWeaponIndex
                                val isUnlocked = (unlockedWeaponsMask and (1 shl item.index)) != 0

                                // ControllerContent 1: size=(116,112 -> 39x37.dp)
                                Box(
                                    modifier = Modifier
                                        .size(
                                            width = dimensionResource(R.dimen.weapon_slot_outline_w),
                                            height = dimensionResource(R.dimen.weapon_slot_outline_h)
                                        )
                                        .clickable {
                                            soundManager.playSound("ui_click")
                                            if (!isUnlocked) {
                                                pendingUnlockIndex = item.index
                                                activeOverlay = OriginalScreenOverlay.FEATURE_UNLOCK
                                            } else {
                                                selectedWeaponIndex = item.index
                                                savePlayerUpdate(persisted.copy(selectedWeaponCode = item.weapon.code))
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    // 1. Outline: size=(122,117 -> 41x39.dp), sprite="Circle_512_0" color=#FF000000
                                    SpriteImage(
                                        fileName = "Circle_512_sa1_116.png",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.FillBounds,
                                        tint = slotOutlineTint
                                    )
                                    // 2. Bg: size=(116,112 -> 39x37.dp), sprite="Circle_512_0" color=#ACFFFFFF
                                    SpriteImage(
                                        fileName = "Circle_512_sa1_116.png",
                                        modifier = Modifier.size(
                                            width = dimensionResource(R.dimen.weapon_slot_bg_w),
                                            height = dimensionResource(R.dimen.weapon_slot_bg_h)
                                        ),
                                        contentScale = ContentScale.FillBounds,
                                        tint = if (isSelected) slotSelectedTint else slotBgTint
                                    )
                                    // 3. contoller: size=(114,110 -> 38x37.dp), anchor=(0.5,0)
                                    SpriteImage(
                                        fileName = item.weaponIcon,
                                        modifier = Modifier
                                            .size(
                                                width = dimensionResource(R.dimen.weapon_slot_icon_w),
                                                height = dimensionResource(R.dimen.weapon_slot_icon_h)
                                            )
                                            .align(Alignment.BottomCenter)
                                    )
                                    // 4. LockedBar: size=(116,112), color=#572E2828 + Lock (36x54) + inner bar (116x28) + LvlDescription (#FF073544)
                                    if (!isUnlocked) {
                                        Box(
                                            modifier = Modifier.size(
                                                width = dimensionResource(R.dimen.weapon_slot_bg_w),
                                                height = dimensionResource(R.dimen.weapon_slot_bg_h)
                                            ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            SpriteImage(
                                                fileName = "Circle_512_sa1_116.png",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.FillBounds,
                                                tint = slotLockedTint
                                            )
                                            SpriteImage(
                                                fileName = "lock.png",
                                                modifier = Modifier
                                                    .size(
                                                        width = dimensionResource(R.dimen.weapon_slot_lock_w),
                                                        height = dimensionResource(R.dimen.weapon_slot_lock_h)
                                                    )
                                                    .offset(y = (-5).dp)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .height(dimensionResource(R.dimen.weapon_slot_inner_bar_h)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                SpriteImage(
                                                    fileName = "inner_bar.png",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.FillBounds
                                                )
                                                Text(
                                                    text = stringResource(R.string.unity_lvl_short_format, item.weaponUnlockLvl),
                                                    color = slotLvlTextColor,
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Close arrow at bottom of Scroll View (pos=(0,54 -> bottom 18.dp), size=(42,26 -> 14x9.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .size(24.dp, 16.dp)
                                .clickable {
                                    soundManager.playSound("ui_click")
                                    weaponScrollExpanded = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            SpriteImage(
                                fileName = "arrow.png",
                                modifier = Modifier
                                    .size(
                                        width = dimensionResource(R.dimen.weapon_arrow_w),
                                        height = dimensionResource(R.dimen.weapon_arrow_h)
                                    )
                                    .rotate(180f)
                            )
                        }
                    }
                }
            }

            // =================================================================
            // 4. OVERLAYS (ShopPopup, SettingsPopUp, LevelComplete, FeatureUnlock, RateUs, Thanks, NoAd, Splash, AgeWelcome)
            // =================================================================
            when (activeOverlay) {
                OriginalScreenOverlay.SHOP -> OriginalShopPopupOverlay(
                    uiSpec = uiSpec,
                    pairs = pairs,
                    selectedWeaponIndex = selectedWeaponIndex,
                    selectedSkinIndex = selectedSkinIndex,
                    unlockedWeaponsMask = unlockedWeaponsMask,
                    unlockedSkinsMask = unlockedSkinsMask,
                    onSelectWeapon = { idx ->
                        soundManager.playSound("ui_click")
                        if ((unlockedWeaponsMask and (1 shl idx)) == 0) {
                            pendingUnlockIndex = idx
                            activeOverlay = OriginalScreenOverlay.FEATURE_UNLOCK
                        } else {
                            selectedWeaponIndex = idx
                            savePlayerUpdate(persisted.copy(selectedWeaponCode = pairs[idx].weapon.code))
                        }
                    },
                    onSelectSkin = { idx ->
                        soundManager.playSound("ui_click")
                        unlockedSkinsMask = unlockedSkinsMask or (1 shl idx)
                        selectedSkinIndex = idx
                        savePlayerUpdate(persisted.copy(selectedSkinCode = pairs[idx].skin.code))
                    },
                    onBack = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.SETTINGS -> OriginalSettingsPopupOverlay(
                    selectedPronoun = selectedPronoun,
                    selectedNoun = selectedTargetNoun,
                    isSafeMode = isSafeMode,
                    isVibrationOn = persisted.isVibrationOn,
                    isMusicOn = persisted.isMusicOn,
                    isSoundOn = persisted.isSoundOn,
                    onUpdatePronoun = { p ->
                        soundManager.playSound("ui_click")
                        selectedPronoun = p
                        val full = if (p.isEmpty()) selectedTargetNoun else "$p $selectedTargetNoun"
                        engine.customBubbleText = full
                        savePlayerUpdate(persisted.copy(customBubbleTitle = full))
                    },
                    onUpdateNoun = { n ->
                        soundManager.playSound("ui_click")
                        selectedTargetNoun = n
                        val full = if (selectedPronoun.isEmpty()) n else "$selectedPronoun $n"
                        engine.customBubbleText = full
                        savePlayerUpdate(persisted.copy(customBubbleTitle = full))
                    },
                    onToggleSafeMode = {
                        soundManager.playSound("ui_click")
                        isSafeMode = !isSafeMode
                    },
                    onToggleVibration = {
                        soundManager.playSound("ui_click")
                        savePlayerUpdate(persisted.copy(isVibrationOn = !persisted.isVibrationOn))
                    },
                    onToggleMusic = {
                        val next = !persisted.isMusicOn
                        soundManager.updateMusicState(next)
                        savePlayerUpdate(persisted.copy(isMusicOn = next))
                    },
                    onToggleSound = {
                        val next = !persisted.isSoundOn
                        soundManager.isSoundEnabled = next
                        savePlayerUpdate(persisted.copy(isSoundOn = next))
                    },
                    onOpenPrivacyPolicy = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.AGE_WELCOME
                    },
                    onClose = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.LEVEL_COMPLETE -> OriginalLevelCompleteOverlay(
                    onNextLevel = {
                        soundManager.playSound("ui_click")
                        currentLevelNumber += 1
                        targetsKnocked = 0
                        engine.resetStage(currentLevelNumber, 100f, emptyList())
                        savePlayerUpdate(persisted.copy(currentLevel = currentLevelNumber))
                        when {
                            currentLevelNumber % 5 == 0 -> activeOverlay = OriginalScreenOverlay.RATE_US
                            currentLevelNumber % 3 == 0 -> {
                                pendingUnlockIndex = (currentLevelNumber % 9).coerceIn(1, 9)
                                activeOverlay = OriginalScreenOverlay.FEATURE_UNLOCK
                            }
                            else -> activeOverlay = OriginalScreenOverlay.NONE
                        }
                    }
                )

                OriginalScreenOverlay.FEATURE_UNLOCK -> OriginalFeatureUnlockOverlay(
                    pair = pairs[pendingUnlockIndex.coerceIn(0, pairs.lastIndex)],
                    watchedAds = watchedAdsForUnlock,
                    currentLevel = currentLevelNumber,
                    onWatchAd = {
                        soundManager.playSound("level_win")
                        watchedAdsForUnlock += 1
                        unlockedWeaponsMask = unlockedWeaponsMask or (1 shl pendingUnlockIndex)
                        selectedWeaponIndex = pendingUnlockIndex
                        activeOverlay = OriginalScreenOverlay.NONE
                    },
                    onPlayNow = {
                        soundManager.playSound("ui_click")
                        unlockedWeaponsMask = unlockedWeaponsMask or (1 shl pendingUnlockIndex)
                        selectedWeaponIndex = pendingUnlockIndex
                        activeOverlay = OriginalScreenOverlay.NONE
                    },
                    onNoAdAvailable = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NO_AD
                    },
                    onBack = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.RATE_US -> OriginalRateUsOverlay(
                    onSubmitRating = {
                        soundManager.playSound("level_win")
                        activeOverlay = OriginalScreenOverlay.THANKS
                    },
                    onLater = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.THANKS -> OriginalThanksOverlay(
                    uiSpec = uiSpec,
                    onOkay = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.NO_AD -> OriginalNoAdPanelOverlay(
                    onOkay = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.SPLASH -> OriginalSplashOverlay(
                    onContinue = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.AGE_WELCOME
                    }
                )

                OriginalScreenOverlay.AGE_WELCOME -> OriginalAgeWelcomeOverlay(
                    onContinue = {
                        soundManager.playSound("ui_click")
                        activeOverlay = OriginalScreenOverlay.NONE
                    }
                )

                OriginalScreenOverlay.NONE -> {}
            }
        }
    }
}

@Composable
private fun OutlinedGameText(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fillColor: Color = Color.White,
    outlineColor: Color = Color.Black,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = outlineColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = Shadow(
                    color = outlineColor,
                    offset = Offset(0f, 4f),
                    blurRadius = 2f
                )
            ),
            modifier = Modifier.offset(x = 1.5.dp, y = 1.5.dp)
        )
        Text(
            text = text,
            color = fillColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}

private data class StuckWeaponDecal(
    val type: PunchWeaponType,
    val localX: Float,
    val localY: Float,
    val angleDeg: Float
)

@Composable
private fun OriginalRoomGameplayCanvas(
    tick: Long,
    engine: NextAiPunchPhysicsEngine,
    levelNumber: Int,
    roomTheme: XmlRoomTheme,
    weaponPair: XmlWeaponSkinPair,
    skinPair: XmlWeaponSkinPair,
    isSafeMode: Boolean,
    targetTitle: String,
    onTapNormalized: (Float, Float) -> Unit
) {
    // Load Room Environment Textures from ui_design_spec.xml
    val bmpWallTex = rememberSpriteBitmap(roomTheme.wallTex)
    val bmpFloorTex = rememberSpriteBitmap(roomTheme.floorTex)
    val bmpRugTex = rememberSpriteBitmap(roomTheme.rugTex)
    val bmpPosterPrimary = rememberSpriteBitmap(roomTheme.posterPrimary)
    val bmpPosterSecondary = rememberSpriteBitmap(roomTheme.posterSecondary)
    val bmpPropLeft = rememberSpriteBitmap(roomTheme.propLeft)
    val bmpPropRight = rememberSpriteBitmap(roomTheme.propRight)

    val bmpSkin = rememberSpriteBitmap(skinPair.skinSprite)
    val bmpWeapon = rememberSpriteBitmap(weaponPair.weaponIcon)
    val bmpNameBubble = rememberSpriteBitmap("Speech-Bubble.png")
    val bmpTauntBubble = rememberSpriteBitmap("SpeechBubble.png")
    val tauntSprites = listOf("Really_.png", "You_Again__.png", "You_Suck_Text.png")
    val activeTauntFile = tauntSprites[(levelNumber + (tick / 180L).toInt()) % tauntSprites.size]
    val bmpTaunt = rememberSpriteBitmap(activeTauntFile)
    val bmpCrosshair = rememberSpriteBitmap(weaponPair.weaponCrosshair)
    val bmpCensored = rememberSpriteBitmap(if (levelNumber % 2 == 0) "ui_censoredEffectPurple.png" else "ui_cencered_EffectGreen.png")
    val bmpCrackedGlass = rememberSpriteBitmap("Glass.png")

    // Original Unity VFX, Projectile & Decal Sprites
    val bmpSpiderWeb = rememberSpriteBitmap("SpiderWeb.png")
    val bmpMuzzle = rememberSpriteBitmap("Muzzle8.png")
    val bmpMetalBall = rememberSpriteBitmap("Rusted_metal_ball.png")
    val bmpShockwave = rememberSpriteBitmap("glowyring.png")
    val bmpArrowProj = rememberSpriteBitmap("arrow_1.png")
    val bmpKnifeProj = rememberSpriteBitmap("KnifeRender.png")
    val bmpStar = rememberSpriteBitmap("Star.png")
    val bmpHeart = rememberSpriteBitmap("Heart.png")
    val bmpMusicNote = rememberSpriteBitmap("musical-note.png")
    val bmpFreez = rememberSpriteBitmap("Freez.png")

    val skyTopColor = colorResource(R.color.unity_room_sky_top)
    val skyBottomColor = colorResource(R.color.unity_room_sky_bottom)
    val floorTopColor = colorResource(R.color.unity_room_floor_top)
    val floorBottomColor = colorResource(R.color.unity_room_floor_bottom)

    var strikeAnimProgress by remember { mutableStateOf(1f) }
    var lastStrikeX by remember { mutableStateOf(0.5f) }
    var lastStrikeY by remember { mutableStateOf(0.42f) }
    val stuckDecals = remember(levelNumber) { mutableStateListOf<StuckWeaponDecal>() }
    var freezeFrames by remember(levelNumber) { mutableStateOf(0) }
    var acidFrames by remember(levelNumber) { mutableStateOf(0) }
    var webFrames by remember(levelNumber) { mutableStateOf(0) }
    var magicSpinFrames by remember(levelNumber) { mutableStateOf(0) }
    var glassCrackFrames by remember(levelNumber) { mutableStateOf(0) }
    var whipWrapFrames by remember(levelNumber) { mutableStateOf(0) }

    LaunchedEffect(tick) {
        if (strikeAnimProgress < 1f) {
            val animStepSpeed = when (weaponPair.weapon) {
                PunchWeaponType.WHIP_LASH -> 0.035f
                PunchWeaponType.SLINGSHOT -> 0.032f
                PunchWeaponType.HEAVY_CANNON, PunchWeaponType.ARROW_BOW, PunchWeaponType.THROWING_KNIFE -> 0.055f
                else -> 0.075f
            }
            strikeAnimProgress = (strikeAnimProgress + animStepSpeed).coerceAtMost(1f)
        }
        if (freezeFrames > 0) freezeFrames -= 1
        if (acidFrames > 0) acidFrames -= 1
        if (webFrames > 0) webFrames -= 1
        if (magicSpinFrames > 0) magicSpinFrames -= 1
        if (glassCrackFrames > 0) glassCrackFrames -= 1
        if (whipWrapFrames > 0) whipWrapFrames -= 1
    }

    val activePoseIndex = (levelNumber - 1).coerceAtLeast(0) % 8

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(weaponPair.weapon, levelNumber) {
                detectTapGestures { offset ->
                    val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                    val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0.08f, 0.88f)
                    lastStrikeX = nx
                    lastStrikeY = ny
                    strikeAnimProgress = 0f

                    when (weaponPair.weapon) {
                        PunchWeaponType.FREEZE_RAY -> freezeFrames = 95
                        PunchWeaponType.ACID_LIGHTNING -> acidFrames = 95
                        PunchWeaponType.SPIDER_WEB -> webFrames = 95
                        PunchWeaponType.MAGIC_HAND -> magicSpinFrames = 80
                        PunchWeaponType.WHIP_LASH -> whipWrapFrames = 32
                        PunchWeaponType.HEAVY_CANNON -> glassCrackFrames = 55
                        else -> {}
                    }
                    if (stuckDecals.size < 12) {
                        stuckDecals.add(
                            StuckWeaponDecal(
                                type = weaponPair.weapon,
                                localX = (nx - 0.5f) * 140f,
                                localY = (ny - 0.44f) * 260f,
                                angleDeg = ((nx - 0.5f) * 45f)
                            )
                        )
                    }
                    onTapNormalized(nx, ny)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val tSec = tick * 0.016f

        val isImpactMoment = when (weaponPair.weapon) {
            PunchWeaponType.WHIP_LASH -> strikeAnimProgress in 0.40f..0.64f
            PunchWeaponType.SLINGSHOT -> strikeAnimProgress in 0.68f..0.86f
            else -> strikeAnimProgress in 0.25f..0.62f
        }
        val shakeX = if (isImpactMoment) sin(tick * 1.9f) * 10f else 0f
        val shakeY = if (isImpactMoment) cos(tick * 2.3f) * 10f else 0f

        withTransform({
            translate(left = shakeX, top = shakeY)
        }) {
            val floorY = h * 0.65f

            // 1. Back Wall Surface + Authentic Wall Texture from resources.assets
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(skyTopColor, skyBottomColor),
                    startY = 0f,
                    endY = floorY
                ),
                size = Size(w, floorY)
            )
            if (bmpWallTex != null) {
                drawImage(
                    image = bmpWallTex,
                    dstOffset = IntOffset(0, 0),
                    dstSize = IntSize(w.roundToInt(), floorY.roundToInt()),
                    alpha = 0.28f
                )
            }

            // Room perspective corner lines
            val wallInX = w * 0.09f
            drawLine(Color(0x38FFFFFF), Offset(wallInX, 0f), Offset(wallInX, floorY), strokeWidth = 3f)
            drawLine(Color(0x38FFFFFF), Offset(w - wallInX, 0f), Offset(w - wallInX, floorY), strokeWidth = 3f)
            drawLine(Color(0x38FFFFFF), Offset(0f, h * 0.76f), Offset(wallInX, floorY), strokeWidth = 3f)
            drawLine(Color(0x38FFFFFF), Offset(w, h * 0.76f), Offset(w - wallInX, floorY), strokeWidth = 3f)

            // 2. Floor Surface + Authentic Floor & Carpet Textures from resources.assets
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(floorTopColor, floorBottomColor),
                    startY = floorY,
                    endY = h
                ),
                topLeft = Offset(0f, floorY),
                size = Size(w, h - floorY)
            )
            if (bmpFloorTex != null) {
                drawImage(
                    image = bmpFloorTex,
                    dstOffset = IntOffset(0, floorY.roundToInt()),
                    dstSize = IntSize(w.roundToInt(), (h - floorY).roundToInt()),
                    alpha = 0.26f
                )
            }
            if (bmpRugTex != null) {
                val rugW = (w * 0.66f).roundToInt()
                val rugH = (rugW * 0.28f).roundToInt()
                drawImage(
                    image = bmpRugTex,
                    dstOffset = IntOffset(((w - rugW) / 2f).roundToInt(), (floorY + (h - floorY) * 0.08f).roundToInt()),
                    dstSize = IntSize(rugW, rugH),
                    alpha = 0.85f
                )
            }

            // 3. Authentic Level Back-Wall Posters (`Punch-Me-Level.png`, `Annoying_news_network.png`, etc.)
            if (bmpPosterPrimary != null) {
                val signW = (w * 0.34f).roundToInt()
                val signH = (signW * (bmpPosterPrimary.height.toFloat() / bmpPosterPrimary.width.coerceAtLeast(1))).roundToInt().coerceAtMost((h * 0.24f).roundToInt())
                drawImage(
                    image = bmpPosterPrimary,
                    dstOffset = IntOffset(((w - signW) / 2f).roundToInt(), (h * 0.11f).roundToInt()),
                    dstSize = IntSize(signW, signH),
                    alpha = (0.90f + sin(tSec * 5f) * 0.06f).coerceIn(0.7f, 1f)
                )
            }
            if (bmpPosterSecondary != null) {
                val secW = (w * 0.22f).roundToInt()
                val secH = (secW * (bmpPosterSecondary.height.toFloat() / bmpPosterSecondary.width.coerceAtLeast(1))).roundToInt().coerceAtMost((h * 0.12f).roundToInt())
                drawImage(
                    image = bmpPosterSecondary,
                    dstOffset = IntOffset((w * 0.72f).roundToInt(), (h * 0.15f).roundToInt()),
                    dstSize = IntSize(secW, secH),
                    alpha = 0.88f
                )
            }

            // Desk & Interactive Physics Props (`Apple.png`, `Glass.png`, `ui_Camera.png`, etc.)
            val deskY = h * 0.58f
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(w * 0.2f, deskY),
                size = Size(w * 0.6f, 22f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRect(Color(0xFF78350F), Offset(w * 0.24f, deskY + 22f), Size(20f, h * 0.09f))
            drawRect(Color(0xFF78350F), Offset(w * 0.74f, deskY + 22f), Size(20f, h * 0.09f))

            val propBounce = if (engine.isRagdollKo || strikeAnimProgress < 0.7f) abs(sin(tSec * 12f)) * 75f else 0f
            val propSpread = if (engine.isRagdollKo) (1f - strikeAnimProgress) * 90f else 0f
            if (bmpPropLeft != null) {
                rotate(
                    degrees = if (propBounce > 5f) tSec * 240f else 0f,
                    pivot = Offset(w * 0.25f - propSpread + 25f, deskY - 52f - propBounce + 27f)
                ) {
                    drawImage(
                        image = bmpPropLeft,
                        dstOffset = IntOffset((w * 0.25f - propSpread).roundToInt(), (deskY - 54f - propBounce).roundToInt()),
                        dstSize = IntSize(52, 56)
                    )
                }
            }
            if (bmpPropRight != null) {
                rotate(
                    degrees = if (propBounce > 5f) -tSec * 220f else 0f,
                    pivot = Offset(w * 0.68f + propSpread + 22f, deskY - 70f - propBounce * 1.1f + 36f)
                ) {
                    drawImage(
                        image = bmpPropRight,
                        dstOffset = IntOffset((w * 0.68f + propSpread).roundToInt(), (deskY - 70f - propBounce * 1.1f).roundToInt()),
                        dstSize = IntSize(46, 72)
                    )
                }
            }

            // 4. Articulated 6-Slice Ragdoll Character with Exact Native Skin Aspect Ratio
            val torsoNode = engine.ragdollNodes.getOrNull(2)
            val headNode = engine.ragdollNodes.getOrNull(0)
            val normTorsoX = (torsoNode?.x ?: (engine.arenaWidth * 0.5f)) / engine.arenaWidth
            val normTorsoY = ((torsoNode?.y ?: (engine.arenaHeight * 0.38f)) / engine.arenaHeight) + 0.08f
            val levitateOffset = when {
                magicSpinFrames > 0 -> -h * 0.08f + sin(tSec * 9f) * 24f
                whipWrapFrames > 0 && strikeAnimProgress in 0.42f..0.82f -> -h * 0.055f + sin(tSec * 22f) * 8f
                else -> 0f
            }
            val ragX = normTorsoX * w
            val ragY = normTorsoY * h + levitateOffset
            val baseTiltAngle = ((headNode?.x ?: (engine.arenaWidth * 0.5f)) - (torsoNode?.x ?: (engine.arenaWidth * 0.5f))) * 0.48f +
                (if (magicSpinFrames > 0) (80 - magicSpinFrames) * 14f else 0f)

            val charH = (h * 0.29f).roundToInt()
            val skinAspect = skinPair.skinWidthPx.toFloat() / skinPair.skinHeightPx.coerceAtLeast(1).toFloat()
            val charW = (charH * skinAspect).roundToInt().coerceIn((w * 0.14f).roundToInt(), (w * 0.32f).roundToInt())

            if (bmpSkin != null) {
                val sliceCount = 6
                val srcW = bmpSkin.width
                val srcSliceH = (bmpSkin.height / sliceCount).coerceAtLeast(1)
                val dstSliceH = (charH / sliceCount).coerceAtLeast(1)

                rotate(degrees = baseTiltAngle, pivot = Offset(ragX, ragY + charH * 0.3f)) {
                    for (s in (sliceCount - 1) downTo 0) {
                        val upperWeight = (5 - s) / 5f
                        val smoothW = upperWeight * upperWeight
                        var poseOffsetX = 0f
                        var poseOffsetY = 0f
                        var poseSliceDeg = 0f

                        if (!engine.isRagdollKo && freezeFrames <= 0) {
                            when (activePoseIndex) {
                                0 -> {
                                    poseOffsetX = sin(tSec * 6.5f + s * 0.25f) * 20f * smoothW
                                    poseOffsetY = abs(cos(tSec * 6.5f)) * 12f * smoothW
                                    poseSliceDeg = sin(tSec * 6.5f) * 5f * smoothW
                                }
                                1 -> {
                                    val hipCurve = sin((s / 5f) * Math.PI.toFloat())
                                    poseOffsetX = sin(tSec * 10f) * 22f * hipCurve
                                    poseOffsetY = -abs(sin(tSec * 10f)) * 16f * upperWeight
                                    poseSliceDeg = cos(tSec * 10f) * 6f * hipCurve
                                }
                                2 -> {
                                    poseOffsetX = sin(tSec * 3.2f) * 48f + sin(tSec * 9.5f + s * 0.4f) * 8f * smoothW
                                    poseSliceDeg = -5f * smoothW * cos(tSec * 3.2f)
                                }
                                3 -> {
                                    poseOffsetX = sin(tSec * 4.2f) * 16f * smoothW
                                    poseSliceDeg = if (s == 0) sin(tSec * 4.2f) * 10f else 3f * smoothW
                                }
                                4 -> {
                                    val awayDir = if (lastStrikeX < 0.5f) 1f else -1f
                                    poseOffsetX = (awayDir * 24f + sin(tSec * 9f) * 14f) * smoothW
                                    poseSliceDeg = awayDir * 7f * smoothW
                                }
                                5 -> {
                                    poseOffsetY = sin(tSec * 14f + s * 0.4f) * 6f * smoothW
                                    poseOffsetX = cos(tSec * 7f) * 10f * smoothW
                                }
                                6 -> {
                                    poseOffsetX = sin(tSec * 11f) * 22f * smoothW
                                    poseOffsetY = abs(cos(tSec * 11f)) * 14f * smoothW
                                    poseSliceDeg = if (s <= 1) sin(tSec * 22f) * 8f * smoothW else 0f
                                }
                                else -> {
                                    poseOffsetX = sin(tSec * 7.5f - s * 0.35f) * 20f * smoothW
                                    poseSliceDeg = sin(tSec * 7.5f) * 6f * smoothW
                                }
                            }
                        } else if (freezeFrames > 0) {
                            poseOffsetX = sin(tick * 1.8f + s * 0.4f) * 3f
                        }

                        val hitWhipX = if (strikeAnimProgress < 0.65f) {
                            sin((1f - strikeAnimProgress) * 12f + s * 0.45f) * 26f * smoothW
                        } else 0f

                        val dstX = (ragX - charW / 2f + poseOffsetX + hitWhipX).roundToInt()
                        val dstY = (ragY - charH * 0.52f + s * dstSliceH + poseOffsetY).roundToInt()

                        val sliceFilter = when {
                            freezeFrames > 0 -> ColorFilter.tint(Color(0x8838BDF8), BlendMode.SrcAtop)
                            acidFrames > 0 -> ColorFilter.tint(Color(0x8884CC16), BlendMode.SrcAtop)
                            strikeAnimProgress < 0.25f -> ColorFilter.tint(Color(0x66FFFFFF), BlendMode.SrcAtop)
                            else -> null
                        }

                        rotate(
                            degrees = poseSliceDeg,
                            pivot = Offset(dstX + charW / 2f, dstY + dstSliceH / 2f)
                        ) {
                            drawImage(
                                image = bmpSkin,
                                srcOffset = IntOffset(0, s * srcSliceH),
                                srcSize = IntSize(srcW, srcSliceH),
                                dstOffset = IntOffset(dstX, dstY),
                                dstSize = IntSize(charW, dstSliceH + 1),
                                colorFilter = sliceFilter
                            )
                        }
                    }

                    // Safe Mode Censored Mosaic Sprite Overlay (`ui_cencered_EffectGreen.png` / `ui_censoredEffectPurple.png`)
                    if (isSafeMode && bmpCensored != null) {
                        drawImage(
                            image = bmpCensored,
                            dstOffset = IntOffset((ragX - charW * 0.55f).roundToInt(), (ragY - charH * 0.48f).roundToInt()),
                            dstSize = IntSize((charW * 1.1f).roundToInt(), (charH * 0.92f).roundToInt()),
                            alpha = 0.88f
                        )
                    }

                    // Freeze Ice Block Sprite (`Freez.png` from resources.assets:46509 `IceAge / Freez`)
                    if (freezeFrames > 0 && bmpFreez != null) {
                        val iceAlpha = (freezeFrames / 80f).coerceIn(0.35f, 0.85f)
                        drawImage(
                            image = bmpFreez,
                            dstOffset = IntOffset((ragX - charW * 0.62f).roundToInt(), (ragY - charH * 0.54f).roundToInt()),
                            dstSize = IntSize((charW * 1.24f).roundToInt(), (charH * 1.05f).roundToInt()),
                            alpha = iceAlpha
                        )
                    }

                    // Spider Web Cocoon Overlay (`SpiderWeb.png`)
                    if (webFrames > 0 && bmpSpiderWeb != null) {
                        val webAlpha = (webFrames / 55f).coerceIn(0.3f, 0.92f)
                        drawImage(
                            image = bmpSpiderWeb,
                            dstOffset = IntOffset((ragX - charW * 0.58f).roundToInt(), (ragY - charH * 0.36f).roundToInt()),
                            dstSize = IntSize((charW * 1.16f).roundToInt(), (charW * 1.16f).roundToInt()),
                            alpha = webAlpha
                        )
                    }

                    // Whip Lash Leather Coils Wrapping Target Torso (matching 4_sa1_98.png)
                    if (weaponPair.weapon == PunchWeaponType.WHIP_LASH && strikeAnimProgress in 0.42f..0.82f) {
                        val coilAlpha = when {
                            strikeAnimProgress < 0.50f -> ((strikeAnimProgress - 0.42f) / 0.08f).coerceIn(0f, 1f)
                            strikeAnimProgress > 0.72f -> ((0.82f - strikeAnimProgress) / 0.10f).coerceIn(0f, 1f)
                            else -> 1f
                        }
                        val coilHalfW = charW * 0.54f
                        val coilOffsets = listOf(-charH * 0.20f, -charH * 0.10f, 0f)
                        coilOffsets.forEachIndexed { idx, cyOff ->
                            val yC = ragY + cyOff
                            val tilt = (idx - 1) * 7f
                            val coilPath = Path().apply {
                                moveTo(ragX - coilHalfW, yC - tilt)
                                cubicTo(
                                    ragX - coilHalfW * 0.35f, yC + 14f - tilt,
                                    ragX + coilHalfW * 0.35f, yC + 14f + tilt,
                                    ragX + coilHalfW, yC + tilt
                                )
                            }
                            drawPath(
                                path = coilPath,
                                color = Color(0xFF3B1606).copy(alpha = coilAlpha),
                                style = Stroke(width = 16f, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = coilPath,
                                color = Color(0xFF92400E).copy(alpha = coilAlpha),
                                style = Stroke(width = 10f, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = coilPath,
                                color = Color(0xFFD97706).copy(alpha = coilAlpha * 0.65f),
                                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Stuck Arrows & Knives on Character Body
                    stuckDecals.forEach { decal ->
                        val dx = (ragX + decal.localX).roundToInt()
                        val dy = (ragY - charH * 0.12f + decal.localY).roundToInt()
                        rotate(degrees = decal.angleDeg, pivot = Offset(dx.toFloat(), dy.toFloat())) {
                            when (decal.type) {
                                PunchWeaponType.ARROW_BOW -> if (bmpArrowProj != null) {
                                    drawImage(
                                        image = bmpArrowProj,
                                        dstOffset = IntOffset(dx - 65, dy - 16),
                                        dstSize = IntSize(95, 32)
                                    )
                                }
                                PunchWeaponType.THROWING_KNIFE -> if (bmpKnifeProj != null) {
                                    drawImage(
                                        image = bmpKnifeProj,
                                        dstOffset = IntOffset(dx - 55, dy - 42),
                                        dstSize = IntSize(95, 76)
                                    )
                                }
                                else -> {}
                            }
                        }
                    }

                    // Orbiting 4-Star KO Halo
                    if (engine.isRagdollKo || strikeAnimProgress < 0.55f) {
                        val haloY = ragY - charH * 0.54f
                        for (k in 0..3) {
                            val ang = tSec * 5.5f + k * (Math.PI.toFloat() / 2f)
                            val sx = (ragX + cos(ang) * (charW * 0.42f)).roundToInt()
                            val sy = (haloY + sin(ang) * 20f).roundToInt()
                            if (bmpStar != null) {
                                drawImage(
                                    image = bmpStar,
                                    dstOffset = IntOffset(sx - 18, sy - 18),
                                    dstSize = IntSize(36, 36)
                                )
                            }
                        }
                    }
                }
            }

            // Ambient Pose Floating Notes / Hearts
            val noteBmp = if (activePoseIndex == 1 || activePoseIndex == 6) bmpMusicNote else if (activePoseIndex == 3) bmpHeart else null
            if (noteBmp != null && !engine.isRagdollKo) {
                for (n in 0..2) {
                    val phase = (tSec * 0.9f + n * 0.33f) % 1f
                    val nx = (ragX + sin(tSec * 4f + n * 2f) * 85f).roundToInt()
                    val ny = (ragY - charH * 0.3f - phase * 160f).roundToInt()
                    drawImage(
                        image = noteBmp,
                        dstOffset = IntOffset(nx - 18, ny - 18),
                        dstSize = IntSize(36, 36),
                        alpha = (1f - phase).coerceIn(0f, 1f)
                    )
                }
            }

            // 5. Speech Bubbles (`Speech-Bubble.png` & `SpeechBubble.png` + Taunt Sprites)
            if (!engine.isRagdollKo) {
                val bubbleBob = sin(tSec * 4.5f) * 8f
                if (bmpNameBubble != null) {
                    val nbW = (w * 0.22f).roundToInt()
                    val nbH = (nbW * 0.75f).roundToInt()
                    val nbX = (ragX - nbW * 1.12f).roundToInt()
                    val nbY = (ragY - h * 0.23f + bubbleBob).roundToInt()
                    drawImage(
                        image = bmpNameBubble,
                        dstOffset = IntOffset(nbX, nbY),
                        dstSize = IntSize(nbW, nbH)
                    )
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(15, 23, 42)
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        textSize = nbW * 0.16f
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        targetTitle,
                        nbX + nbW * 0.48f,
                        nbY + nbH * 0.50f,
                        paint
                    )
                }
                if (bmpTauntBubble != null) {
                    val tbW = (w * 0.28f).roundToInt()
                    val tbH = (tbW * 0.42f).roundToInt()
                    val tbX = (ragX + w * 0.05f).roundToInt()
                    val tbY = (ragY - h * 0.22f - bubbleBob * 0.7f).roundToInt()
                    drawImage(
                        image = bmpTauntBubble,
                        dstOffset = IntOffset(tbX, tbY),
                        dstSize = IntSize(tbW, tbH)
                    )
                    if (bmpTaunt != null) {
                        val tauntFilter = if (activeTauntFile == "You_Suck_Text.png") null else ColorFilter.tint(Color(0xFF0F172A))
                        drawImage(
                            image = bmpTaunt,
                            dstOffset = IntOffset(tbX + (tbW * 0.12f).roundToInt(), tbY + (tbH * 0.18f).roundToInt()),
                            dstSize = IntSize((tbW * 0.76f).roundToInt(), (tbH * 0.52f).roundToInt()),
                            colorFilter = tauntFilter
                        )
                    }
                }
            }

            // 6. Center Crosshair (`TargetCanvas`: exact Unity tint from ui_design_spec.xml)
            val normFistX = engine.fistPos.x / engine.arenaWidth
            val normFistY = engine.fistPos.y / engine.arenaHeight
            if (bmpCrosshair != null) {
                val chPulse = 1f + sin(tSec * 6f) * 0.05f
                val baseRatio = when (weaponPair.weapon) {
                    PunchWeaponType.SPIDER_WEB -> 0.26f // 300/1080
                    PunchWeaponType.WHIP_LASH -> 0.14f  // 151/1080
                    else -> 0.18f                       // 200/1080
                }
                val chW = (w * baseRatio * chPulse).roundToInt()
                val chH = if (weaponPair.weapon == PunchWeaponType.WHIP_LASH) (chW * 135f / 151f).roundToInt() else chW
                val cx = (lastStrikeX * w).roundToInt()
                val cy = (lastStrikeY * h).roundToInt()
                val chFilter = ColorFilter.tint(weaponPair.crosshairColor, BlendMode.Modulate)
                drawImage(
                    image = bmpCrosshair,
                    dstOffset = IntOffset(cx - chW / 2, cy - chH / 2),
                    dstSize = IntSize(chW, chH),
                    alpha = weaponPair.crosshairColor.alpha,
                    colorFilter = chFilter
                )
            }

            // 7. Shockwave Ring, Weapon Beams/Projectiles & Particles
            val strikeTargetPx = Offset(lastStrikeX * w, lastStrikeY * h)
            val shockwaveStart = when (weaponPair.weapon) {
                PunchWeaponType.WHIP_LASH -> 0.42f
                PunchWeaponType.SLINGSHOT -> 0.68f
                else -> 0.05f
            }
            if (strikeAnimProgress in shockwaveStart..0.95f && bmpShockwave != null) {
                val swProg = ((strikeAnimProgress - shockwaveStart) / (0.95f - shockwaveStart)).coerceIn(0f, 1f)
                val swRadius = (w * 0.05f + swProg * w * 0.25f).roundToInt()
                val swAlpha = (1f - swProg).coerceIn(0f, 0.9f)
                drawImage(
                    image = bmpShockwave,
                    dstOffset = IntOffset((strikeTargetPx.x - swRadius).roundToInt(), (strikeTargetPx.y - swRadius).roundToInt()),
                    dstSize = IntSize(swRadius * 2, swRadius * 2),
                    alpha = swAlpha
                )
            }

            engine.particles.forEach { p ->
                val px = (p.x / engine.arenaWidth) * w
                val py = (p.y / engine.arenaHeight) * h
                if (weaponPair.weapon == PunchWeaponType.MAGIC_HAND && bmpStar != null) {
                    val pSize = (38f * p.life.coerceIn(0.3f, 1f)).roundToInt()
                    drawImage(
                        image = bmpStar,
                        dstOffset = IntOffset((px - pSize / 2).roundToInt(), (py - pSize / 2).roundToInt()),
                        dstSize = IntSize(pSize, pSize),
                        alpha = p.life.coerceIn(0f, 1f)
                    )
                } else {
                    drawCircle(
                        color = Color(p.colorHex),
                        radius = 12f * p.life.coerceIn(0.2f, 1f),
                        center = Offset(px, py),
                        alpha = p.life.coerceIn(0f, 1f)
                    )
                }
            }

            // 8. First-Person Weapon Arm / Beam / Whip / Slingshot / Projectile at Bottom
            val p0 = Offset(
                (engine.shoulderPos.x / engine.arenaWidth) * w,
                (engine.shoulderPos.y / engine.arenaHeight) * h
            )
            val idleBob = sin(tSec * 4.2f) * 10f
            val idleSway = cos(tSec * 2.8f) * 8f
            val isArmStretchWeapon = weaponPair.weapon == PunchWeaponType.BOXING_GLOVE
            val isRangedWeapon = weaponPair.weapon == PunchWeaponType.SLINGSHOT ||
                weaponPair.weapon == PunchWeaponType.HEAVY_CANNON ||
                weaponPair.weapon == PunchWeaponType.ARROW_BOW ||
                weaponPair.weapon == PunchWeaponType.THROWING_KNIFE
            val isBeamWeapon = weaponPair.weapon == PunchWeaponType.MAGIC_HAND ||
                weaponPair.weapon == PunchWeaponType.FREEZE_RAY ||
                weaponPair.weapon == PunchWeaponType.ACID_LIGHTNING ||
                weaponPair.weapon == PunchWeaponType.SPIDER_WEB

            val p3 = if (engine.isPunching && isArmStretchWeapon) {
                Offset(normFistX * w, normFistY * h)
            } else {
                val recoilY = if (strikeAnimProgress < 0.45f && (isRangedWeapon || isBeamWeapon)) {
                    (0.45f - strikeAnimProgress) * 68f
                } else 0f
                Offset(w * 0.56f + idleSway, h * 0.82f + idleBob + recoilY)
            }

            // =================================================================
            // 8A. AUTHENTIC WHIP LASH ANIMATION (matching 4_sa1_98.png)
            // Phases: 0.00..0.18 Wind-up -> 0.18..0.46 Snap & Travelling Wave -> 0.42..0.78 Impact Crack & Coils -> 0.72..1.00 Retract
            // =================================================================
            if (weaponPair.weapon == PunchWeaponType.WHIP_LASH) {
                val p = strikeAnimProgress
                val handleSwingDeg = when {
                    p < 0.18f -> (p / 0.18f) * 32f
                    p < 0.42f -> 32f - ((p - 0.18f) / 0.24f) * 68f
                    p < 0.76f -> -36f + sin((p - 0.42f) * 28f) * 6f
                    p < 1.00f -> -36f * (1f - (p - 0.76f) / 0.24f)
                    else -> sin(tSec * 3.2f) * 4f
                }
                val handleShiftX = when {
                    p < 0.18f -> (p / 0.18f) * w * 0.08f
                    p < 0.42f -> w * 0.08f - ((p - 0.18f) / 0.24f) * w * 0.15f
                    p < 1.00f -> -w * 0.07f * (1f - ((p - 0.42f) / 0.58f).coerceIn(0f, 1f))
                    else -> idleSway * 0.7f
                }
                val handleShiftY = when {
                    p < 0.18f -> (p / 0.18f) * h * 0.03f
                    p < 0.42f -> h * 0.03f - ((p - 0.18f) / 0.24f) * h * 0.07f
                    p < 1.00f -> -h * 0.04f * (1f - ((p - 0.42f) / 0.58f).coerceIn(0f, 1f))
                    else -> idleBob * 0.6f
                }
                val handleAnchor = Offset(w * 0.64f + handleShiftX, h * 0.88f + handleShiftY)
                val rad = Math.toRadians((handleSwingDeg - 18f).toDouble())
                val dirX = sin(rad).toFloat()
                val dirY = -cos(rad).toFloat()
                val handleTip = Offset(handleAnchor.x + dirX * 92f, handleAnchor.y + dirY * 92f)

                // Dynamic tapered leather whip cord
                val segs = 22
                val cordPoints = ArrayList<Offset>(segs + 1)
                val targetReach = when {
                    p >= 1f -> 0f
                    p < 0.18f -> 0.12f * (p / 0.18f)
                    p < 0.46f -> 0.12f + 0.88f * ((p - 0.18f) / 0.28f)
                    p < 0.74f -> 1f
                    else -> (1f - (p - 0.74f) / 0.26f).coerceIn(0f, 1f)
                }

                if (p >= 1f) {
                    // Idle relaxed whip cord curving gracefully from handle tip
                    for (s in 0..segs) {
                        val u = s / segs.toFloat()
                        val sx = handleTip.x - u * w * 0.22f + sin(u * 4.5f + tSec * 3.2f) * 26f * u
                        val sy = handleTip.y - sin(u * Math.PI.toFloat()) * h * 0.09f - u * h * 0.04f
                        cordPoints.add(Offset(sx, sy))
                    }
                } else {
                    val activeEnd = Offset(
                        handleTip.x + (strikeTargetPx.x - handleTip.x) * targetReach,
                        handleTip.y + (strikeTargetPx.y - handleTip.y) * targetReach
                    )
                    val dx = activeEnd.x - handleTip.x
                    val dy = activeEnd.y - handleTip.y
                    val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
                    val perpX = -dy / dist
                    val perpY = dx / dist

                    for (s in 0..segs) {
                        val u = s / segs.toFloat()
                        val envelope = sin(u * Math.PI.toFloat())
                        val waveAmp = when {
                            p < 0.18f -> 85f * (p / 0.18f)
                            p < 0.46f -> 115f * (1f - ((p - 0.18f) / 0.28f) * 0.45f)
                            p < 0.74f -> 26f * sin((p - 0.46f) * 26f)
                            else -> 65f * ((p - 0.74f) / 0.26f)
                        }
                        val wave = sin(u * 8.5f - p * 26f) * waveAmp * envelope
                        val arch = (1f - p.coerceIn(0f, 1f)) * 45f * envelope
                        val px = handleTip.x + dx * u + perpX * (wave + arch)
                        val py = handleTip.y + dy * u + perpY * (wave + arch)
                        cordPoints.add(Offset(px, py))
                    }
                }

                // Draw tapered multi-layer braided leather whip in 3 smooth passes (zero segment-cap seams!)
                for (s in 0 until segs) {
                    val u = s / segs.toFloat()
                    val segWidth = (22f * (1f - u * 0.74f)).coerceAtLeast(4.5f)
                    drawLine(Color(0xFF3B1606), cordPoints[s], cordPoints[s + 1], strokeWidth = segWidth + 6f, cap = StrokeCap.Round)
                }
                for (s in 0 until segs) {
                    val u = s / segs.toFloat()
                    val segWidth = (22f * (1f - u * 0.74f)).coerceAtLeast(4.5f)
                    drawLine(Color(0xFF854D0E), cordPoints[s], cordPoints[s + 1], strokeWidth = segWidth, cap = StrokeCap.Round)
                }
                for (s in 0 until segs) {
                    val u = s / segs.toFloat()
                    val segWidth = (22f * (1f - u * 0.74f)).coerceAtLeast(4.5f)
                    drawLine(Color(0xFFD97706), cordPoints[s], cordPoints[s + 1], strokeWidth = segWidth * 0.34f, cap = StrokeCap.Round)
                }

                // Sonic Whip-Crack Starburst Flash at impact tip (0.42..0.62)
                if (p in 0.42f..0.64f) {
                    val crackT = (p - 0.42f) / 0.22f
                    val crackAlpha = (1f - crackT).coerceIn(0f, 1f)
                    val crackR = 26f + crackT * 62f
                    val tipPt = cordPoints.last()
                    for (ray in 0..7) {
                        val rAng = ray * (Math.PI.toFloat() / 4f) + crackT * 0.6f
                        val rLen = if (ray % 2 == 0) crackR else crackR * 0.55f
                        drawLine(
                            color = Color(0xFFFEF08A).copy(alpha = crackAlpha),
                            start = tipPt,
                            end = Offset(tipPt.x + cos(rAng) * rLen, tipPt.y + sin(rAng) * rLen),
                            strokeWidth = 7f * (1f - crackT * 0.5f),
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(
                        color = Color(0xFFFFFFFF).copy(alpha = crackAlpha * 0.95f),
                        radius = 18f * (1f - crackT * 0.4f),
                        center = tipPt
                    )
                    drawCircle(
                        color = Color(0xFFF59E0B).copy(alpha = crackAlpha * 0.55f),
                        radius = 34f * (1f - crackT * 0.2f),
                        center = tipPt
                    )
                }

                // First-Person Gloved Hand + Leather Whip Handle & Handguard (matching 4_sa1_98.png)
                rotate(degrees = handleSwingDeg - 18f, pivot = handleAnchor) {
                    // Gloved fist fingers
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(handleAnchor.x - 42f, handleAnchor.y - 6f),
                        size = Size(84f, 92f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Leather grip shaft
                    drawRoundRect(
                        color = Color(0xFF3B1606),
                        topLeft = Offset(handleAnchor.x - 24f, handleAnchor.y - 72f),
                        size = Size(48f, 138f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        color = Color(0xFF92400E),
                        topLeft = Offset(handleAnchor.x - 19f, handleAnchor.y - 68f),
                        size = Size(38f, 130f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Cream/tan diagonal grip wraps
                    for (wrap in 0..2) {
                        val wy = handleAnchor.y - 12f + wrap * 20f
                        drawLine(
                            color = Color(0xFFE5D3B3),
                            start = Offset(handleAnchor.x - 18f, wy),
                            end = Offset(handleAnchor.x + 18f, wy + 7f),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Flared round leather handguard collar
                    drawOval(
                        color = Color(0xFF3B1606),
                        topLeft = Offset(handleAnchor.x - 46f, handleAnchor.y - 94f),
                        size = Size(92f, 44f)
                    )
                    drawOval(
                        color = Color(0xFF92400E),
                        topLeft = Offset(handleAnchor.x - 40f, handleAnchor.y - 90f),
                        size = Size(80f, 35f)
                    )
                    drawOval(
                        color = Color(0xFFD97706),
                        topLeft = Offset(handleAnchor.x - 28f, handleAnchor.y - 86f),
                        size = Size(56f, 14f)
                    )
                }
            }
            // =================================================================
            // 8B. AUTHENTIC SLINGSHOT ANIMATION (matching 9.png)
            // Upright Wooden Y-Fork + Stretching Elastic Rubber Bands + Leather Pouch + Glossy 3D Red Ball
            // Phases: 0.00..0.34 Pull Back & Aim -> 0.34..0.52 Snap & Twang -> 0.35..0.76 Red Ball Flight -> 0.72..0.92 Impact -> 0.84..1.00 Reload
            // =================================================================
            else if (weaponPair.weapon == PunchWeaponType.SLINGSHOT) {
                val p = strikeAnimProgress
                val aimOffsetX = ((lastStrikeX - 0.5f) * w * 0.24f).coerceIn(-w * 0.12f, w * 0.12f)
                val aimTiltDeg = ((lastStrikeX - 0.5f) * 20f).coerceIn(-12f, 12f)

                val pullBackFactor = when {
                    p >= 1f -> 0f
                    p < 0.34f -> {
                        val t = p / 0.34f
                        t * (2f - t) // smooth ease-out draw
                    }
                    p < 0.44f -> {
                        val t = (p - 0.34f) / 0.10f
                        1f - t * 1.38f // explosive snap forward past center!
                    }
                    p < 0.74f -> {
                        val t = (p - 0.44f) / 0.30f
                        -0.38f * cos(t * 16f) * (1f - t) // realistic rubber band twang oscillation!
                    }
                    else -> 0f
                }

                val tensionShakeX = if (p in 0.20f..0.34f) sin(tick * 2.9f) * 3.5f else 0f
                val forkRecoilY = if (p in 0.34f..0.52f) sin(((p - 0.34f) / 0.18f) * Math.PI.toFloat()) * 16f else 0f

                val slingBase = Offset(w * 0.50f + idleSway * 0.35f + tensionShakeX, h * 0.89f + idleBob * 0.35f + forkRecoilY)
                val forkNeck = Offset(slingBase.x, slingBase.y - h * 0.075f)
                val prongSpread = w * 0.165f
                val prongRise = h * 0.088f
                val leftProng = Offset(forkNeck.x - prongSpread + aimOffsetX * 0.18f, forkNeck.y - prongRise)
                val rightProng = Offset(forkNeck.x + prongSpread + aimOffsetX * 0.18f, forkNeck.y - prongRise)
                val forkMid = Offset((leftProng.x + rightProng.x) / 2f, (leftProng.y + rightProng.y) / 2f + 10f)

                // Pouch pulls back OPPOSITE to target X and DOWNWARD toward camera
                val pouchPos = Offset(
                    forkMid.x - aimOffsetX * 0.65f * pullBackFactor.coerceAtLeast(0f),
                    forkMid.y + h * 0.025f + pullBackFactor * h * 0.105f
                )

                // 1) Draw Wooden Y-Fork Frame (Back Layer)
                val forkPathLeft = Path().apply {
                    moveTo(forkNeck.x - 16f, forkNeck.y + 8f)
                    quadraticTo(forkNeck.x - prongSpread * 0.72f, forkNeck.y - prongRise * 0.25f, leftProng.x, leftProng.y)
                }
                val forkPathRight = Path().apply {
                    moveTo(forkNeck.x + 16f, forkNeck.y + 8f)
                    quadraticTo(forkNeck.x + prongSpread * 0.72f, forkNeck.y - prongRise * 0.25f, rightProng.x, rightProng.y)
                }
                // Dark wood outline
                drawLine(Color(0xFF451A03), Offset(slingBase.x, slingBase.y + 42f), forkNeck, strokeWidth = 54f, cap = StrokeCap.Round)
                drawPath(forkPathLeft, Color(0xFF451A03), style = Stroke(width = 44f, cap = StrokeCap.Round))
                drawPath(forkPathRight, Color(0xFF451A03), style = Stroke(width = 44f, cap = StrokeCap.Round))
                // Warm wood fill
                drawLine(Color(0xFFC2640E), Offset(slingBase.x, slingBase.y + 42f), forkNeck, strokeWidth = 42f, cap = StrokeCap.Round)
                drawPath(forkPathLeft, Color(0xFFC2640E), style = Stroke(width = 34f, cap = StrokeCap.Round))
                drawPath(forkPathRight, Color(0xFFC2640E), style = Stroke(width = 34f, cap = StrokeCap.Round))
                // Wood highlight ridge
                drawPath(forkPathLeft, Color(0xFFF59E0B).copy(alpha = 0.55f), style = Stroke(width = 10f, cap = StrokeCap.Round))
                drawPath(forkPathRight, Color(0xFFF59E0B).copy(alpha = 0.55f), style = Stroke(width = 10f, cap = StrokeCap.Round))

                // Golden Brass Handle Collar with Silver Rivets (matching sling_shot.png)
                drawRoundRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(slingBase.x - 30f, forkNeck.y + 18f),
                    size = Size(60f, 52f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color(0xFFEAB308),
                    topLeft = Offset(slingBase.x - 26f, forkNeck.y + 22f),
                    size = Size(52f, 44f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawCircle(Color(0xFFE2E8F0), radius = 5.5f, center = Offset(slingBase.x - 14f, forkNeck.y + 44f))
                drawCircle(Color(0xFFE2E8F0), radius = 5.5f, center = Offset(slingBase.x, forkNeck.y + 44f))
                drawCircle(Color(0xFFE2E8F0), radius = 5.5f, center = Offset(slingBase.x + 14f, forkNeck.y + 44f))

                // Wooden Prong Caps + Dark Grey Band Clamps
                listOf(leftProng, rightProng).forEach { prong ->
                    drawOval(Color(0xFF451A03), Offset(prong.x - 24f, prong.y - 16f), Size(48f, 24f))
                    drawOval(Color(0xFFD97706), Offset(prong.x - 20f, prong.y - 13f), Size(40f, 18f))
                    drawRoundRect(Color(0xFF1E293B), Offset(prong.x - 26f, prong.y + 2f), Size(52f, 18f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFF64748B), Offset(prong.x - 22f, prong.y + 5f), Size(44f, 11f), CornerRadius(6f, 6f))
                }

                // 2) Launched Glossy 3D Red Ball in Flight (0.35..0.76) with Speed Trail & 3D Perspective Shrink!
                if (p in 0.35f..0.78f) {
                    val flightU = ((p - 0.35f) / 0.39f).coerceIn(0f, 1f)
                    val launchOrigin = Offset(forkMid.x, forkMid.y + 24f)
                    val arcLift = -sin(flightU * Math.PI.toFloat()) * h * 0.085f
                    val ballX = launchOrigin.x + (strikeTargetPx.x - launchOrigin.x) * flightU
                    val ballY = launchOrigin.y + (strikeTargetPx.y - launchOrigin.y) * flightU + arcLift
                    val ballRadius = (44f * (1f - flightU * 0.46f)).coerceAtLeast(22f)

                    // White/Red translucent speed streak behind the flying ball (matching 9.png)
                    val trailStart = Offset(
                        launchOrigin.x + (strikeTargetPx.x - launchOrigin.x) * (flightU - 0.32f).coerceAtLeast(0f),
                        launchOrigin.y + (strikeTargetPx.y - launchOrigin.y) * (flightU - 0.32f).coerceAtLeast(0f) + arcLift * 0.45f
                    )
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0x00FFFFFF), Color(0x88FFFFFF)),
                            start = trailStart,
                            end = Offset(ballX, ballY)
                        ),
                        start = trailStart,
                        end = Offset(ballX, ballY),
                        strokeWidth = ballRadius * 1.45f,
                        cap = StrokeCap.Round
                    )

                    // Glossy 3D Red Ball
                    drawCircle(
                        color = Color(0xFF450A0A),
                        radius = ballRadius + 3f,
                        center = Offset(ballX, ballY)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFCA5A5), Color(0xFFEF4444), Color(0xFF991B1B)),
                            center = Offset(ballX - ballRadius * 0.3f, ballY - ballRadius * 0.32f),
                            radius = ballRadius * 1.35f
                        ),
                        radius = ballRadius,
                        center = Offset(ballX, ballY)
                    )
                    // Crisp white specular highlight
                    drawOval(
                        color = Color(0xCCFFFFFF),
                        topLeft = Offset(ballX - ballRadius * 0.45f, ballY - ballRadius * 0.52f),
                        size = Size(ballRadius * 0.42f, ballRadius * 0.26f)
                    )
                }

                // 3) Stretching Elastic Rubber Bands (Left Prong -> Pouch -> Right Prong)
                val bandThickness = (15f - pullBackFactor.coerceAtLeast(0f) * 5.5f).coerceIn(8.5f, 16f)
                val slackDip = if (p >= 1f || p > 0.74f) 18f else 0f
                val leftBandPath = Path().apply {
                    moveTo(leftProng.x, leftProng.y + 10f)
                    quadraticTo(
                        (leftProng.x + pouchPos.x) / 2f,
                        (leftProng.y + pouchPos.y) / 2f + slackDip,
                        pouchPos.x - 42f,
                        pouchPos.y
                    )
                }
                val rightBandPath = Path().apply {
                    moveTo(rightProng.x, rightProng.y + 10f)
                    quadraticTo(
                        (rightProng.x + pouchPos.x) / 2f,
                        (rightProng.y + pouchPos.y) / 2f + slackDip,
                        pouchPos.x + 42f,
                        pouchPos.y
                    )
                }
                // Dark rubber border + inner elastic band highlight
                drawPath(leftBandPath, Color(0xFF1E293B), style = Stroke(width = bandThickness + 6f, cap = StrokeCap.Round))
                drawPath(rightBandPath, Color(0xFF1E293B), style = Stroke(width = bandThickness + 6f, cap = StrokeCap.Round))
                drawPath(leftBandPath, Color(0xFF475569), style = Stroke(width = bandThickness, cap = StrokeCap.Round))
                drawPath(rightBandPath, Color(0xFF475569), style = Stroke(width = bandThickness, cap = StrokeCap.Round))

                // 4) Glossy 3D Red Ball Seated Inside Pouch (Idle, Pull-Back 0..0.35, or Reloading 0.84..1.00)
                val showLoadedBall = p >= 1f || p < 0.35f || p >= 0.84f
                if (showLoadedBall) {
                    val reloadScale = if (p in 0.84f..1f) ((p - 0.84f) / 0.16f).coerceIn(0.2f, 1f) else 1f
                    val seatedR = (46f + pullBackFactor.coerceAtLeast(0f) * 8f) * reloadScale
                    val seatedCenter = Offset(pouchPos.x, pouchPos.y - 16f)
                    drawCircle(Color(0xFF450A0A), radius = seatedR + 3f, center = seatedCenter)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFCA5A5), Color(0xFFEF4444), Color(0xFF991B1B)),
                            center = Offset(seatedCenter.x - seatedR * 0.3f, seatedCenter.y - seatedR * 0.32f),
                            radius = seatedR * 1.35f
                        ),
                        radius = seatedR,
                        center = seatedCenter
                    )
                    drawOval(
                        color = Color(0xCCFFFFFF),
                        topLeft = Offset(seatedCenter.x - seatedR * 0.45f, seatedCenter.y - seatedR * 0.52f),
                        size = Size(seatedR * 0.42f, seatedR * 0.26f)
                    )
                }

                // 5) Grey Leather Pouch cradling the ball (foreground layer, matching 9.png!)
                rotate(degrees = aimTiltDeg * 0.5f, pivot = pouchPos) {
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(pouchPos.x - 62f, pouchPos.y - 24f),
                        size = Size(124f, 62f),
                        cornerRadius = CornerRadius(30f, 30f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF475569)),
                            startY = pouchPos.y - 20f,
                            endY = pouchPos.y + 34f
                        ),
                        topLeft = Offset(pouchPos.x - 56f, pouchPos.y - 18f),
                        size = Size(112f, 50f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Center red rivet pin on leather pouch (matching 9.png!)
                    drawCircle(Color(0xFF450A0A), radius = 12f, center = Offset(pouchPos.x, pouchPos.y + 8f))
                    drawCircle(Color(0xFFEF4444), radius = 9f, center = Offset(pouchPos.x, pouchPos.y + 8f))
                }
            }
            // =================================================================
            // 8C. ALL OTHER WEAPONS (Boxing Glove, Spider Web, Cannon, Arrow, Knife, Magic, Freeze, Acid)
            // =================================================================
            else {
                if (strikeAnimProgress < 0.85f) {
                    when (weaponPair.weapon) {
                        PunchWeaponType.MAGIC_HAND -> {
                            val boltPath = Path().apply {
                                moveTo(p3.x, p3.y)
                                for (b in 1..8) {
                                    val u = b / 8f
                                    val jx = p3.x + (strikeTargetPx.x - p3.x) * u + (if (b < 8) sin(tSec * 32f + b * 2f) * 32f else 0f)
                                    val jy = p3.y + (strikeTargetPx.y - p3.y) * u
                                    lineTo(jx, jy)
                                }
                            }
                            drawPath(boltPath, color = Color(0xFFC084FC), style = Stroke(width = 16f, cap = StrokeCap.Round))
                            drawPath(boltPath, color = Color(0xFFFEF08A), style = Stroke(width = 6f, cap = StrokeCap.Round))
                        }
                        PunchWeaponType.FREEZE_RAY, PunchWeaponType.ACID_LIGHTNING -> {
                            val streamColor = if (weaponPair.weapon == PunchWeaponType.FREEZE_RAY) Color(0xFFBAE6FD) else Color(0xFFA3E635)
                            for (b in 0..7) {
                                val u = ((strikeAnimProgress * 2.2f + b / 8f) % 1f)
                                val bx = p3.x + (strikeTargetPx.x - p3.x) * u + sin(tSec * 16f + b) * 26f * u
                                val by = p3.y + (strikeTargetPx.y - p3.y) * u
                                val bRadius = 12f + u * 26f
                                drawCircle(
                                    color = streamColor,
                                    radius = bRadius,
                                    center = Offset(bx, by),
                                    alpha = (0.85f * (1f - u * 0.45f)).coerceIn(0.15f, 0.9f)
                                )
                            }
                        }
                        PunchWeaponType.SPIDER_WEB -> {
                            val webProg = (strikeAnimProgress / 0.40f).coerceIn(0f, 1f)
                            val webEnd = Offset(
                                p3.x + (strikeTargetPx.x - p3.x) * webProg,
                                p3.y + (strikeTargetPx.y - p3.y) * webProg
                            )
                            drawLine(
                                color = Color.White,
                                start = p3,
                                end = webEnd,
                                strokeWidth = 9f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xAAFFFFFF),
                                start = Offset(p3.x - 10f, p3.y),
                                end = Offset(webEnd.x + 8f, webEnd.y),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                            if (webProg >= 0.85f && bmpSpiderWeb != null) {
                                drawImage(
                                    image = bmpSpiderWeb,
                                    dstOffset = IntOffset((strikeTargetPx.x - 65f).roundToInt(), (strikeTargetPx.y - 65f).roundToInt()),
                                    dstSize = IntSize(130, 130)
                                )
                            }
                        }
                        PunchWeaponType.HEAVY_CANNON, PunchWeaponType.ARROW_BOW, PunchWeaponType.THROWING_KNIFE -> {
                            val u = (strikeAnimProgress / 0.65f).coerceIn(0f, 1f)
                            val arcLift = -sin(u * Math.PI.toFloat()) * 110f
                            val prX = p3.x + (strikeTargetPx.x - p3.x) * u
                            val prY = p3.y + (strikeTargetPx.y - p3.y) * u + arcLift
                            if (weaponPair.weapon == PunchWeaponType.HEAVY_CANNON && strikeAnimProgress < 0.28f && bmpMuzzle != null) {
                                drawImage(
                                    image = bmpMuzzle,
                                    dstOffset = IntOffset((p3.x - 80f).roundToInt(), (p3.y - 120f).roundToInt()),
                                    dstSize = IntSize(160, 160)
                                )
                            }
                            if (u < 1f) {
                                if (weaponPair.weapon == PunchWeaponType.HEAVY_CANNON) {
                                    // 3D Iron Cannonball sphere (replaces square rust texture tile!)
                                    val cbR = (38f * (1f - u * 0.35f)).coerceAtLeast(22f)
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0xFF94A3B8), Color(0xFF334155), Color(0xFF0F172A)),
                                            center = Offset(prX - cbR * 0.3f, prY - cbR * 0.3f),
                                            radius = cbR * 1.4f
                                        ),
                                        radius = cbR,
                                        center = Offset(prX, prY)
                                    )
                                } else {
                                    val projBmp = if (weaponPair.weapon == PunchWeaponType.ARROW_BOW) bmpArrowProj else bmpKnifeProj
                                    if (projBmp != null) {
                                        val projAngle = if (weaponPair.weapon == PunchWeaponType.THROWING_KNIFE) u * 720f else -45f
                                        rotate(degrees = projAngle, pivot = Offset(prX, prY)) {
                                            drawImage(
                                                image = projBmp,
                                                dstOffset = IntOffset((prX - 48f).roundToInt(), (prY - 48f).roundToInt()),
                                                dstSize = IntSize(96, 96)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }

                // Cubic Bezier Stretchy Arm ONLY for Boxing Glove (Elastic Punch)
                if (isArmStretchWeapon) {
                    val p1 = Offset(p0.x - w * 0.08f, p0.y - (p0.y - p3.y) * 0.35f)
                    val p2 = Offset(p3.x + (p3.x - w * 0.5f) * 0.35f, p3.y + (p0.y - p3.y) * 0.35f)
                    val bezierPath = Path().apply {
                        moveTo(p0.x, p0.y)
                        cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
                    }
                    drawPath(
                        path = bezierPath,
                        color = Color(0xFFF59E0B),
                        style = Stroke(width = 42f, cap = StrokeCap.Round)
                    )
                }

                if (bmpWeapon != null) {
                    val punchScale = if (engine.isPunching && isArmStretchWeapon) 1.32f else 1.0f
                    val gloveSize = (w * 0.25f * punchScale).roundToInt()
                    val angleDeg = if (isArmStretchWeapon) {
                        (Math.toDegrees(atan2((p3.y - p0.y).toDouble(), (p3.x - p0.x).toDouble())).toFloat() + 90f) * 0.42f
                    } else {
                        ((lastStrikeX - 0.5f) * 28f).coerceIn(-16f, 16f)
                    }
                    rotate(degrees = angleDeg, pivot = p3) {
                        drawImage(
                            image = bmpWeapon,
                            dstOffset = IntOffset((p3.x - gloveSize / 2f).roundToInt(), (p3.y - gloveSize / 2f).roundToInt()),
                            dstSize = IntSize(gloveSize, gloveSize)
                        )
                    }
                }
            }

            // Cracked Screen Glass Overlay (`GlassBroken` from resources.assets:26 `size=(602,1150)`)
            if (glassCrackFrames > 0 && bmpCrackedGlass != null) {
                val glassW = (w * 0.55f).roundToInt()
                val glassH = (h * 0.58f).roundToInt()
                drawImage(
                    image = bmpCrackedGlass,
                    dstOffset = IntOffset((lastStrikeX * w - glassW / 2f).roundToInt(), (lastStrikeY * h - glassH / 2f).roundToInt()),
                    dstSize = IntSize(glassW, glassH),
                    alpha = (glassCrackFrames / 70f).coerceIn(0f, 0.85f)
                )
            }
        }
    }
}

// =============================================================================
// SCREEN 3: SelectionCanvasWithSkins -> ShopPopup (100% Exact Grid 880x480 + LowerBlurBar)
// =============================================================================
@Composable
private fun OriginalShopPopupOverlay(
    uiSpec: LoadedUiDesignSpec,
    pairs: List<XmlWeaponSkinPair>,
    selectedWeaponIndex: Int,
    selectedSkinIndex: Int,
    unlockedWeaponsMask: Int,
    unlockedSkinsMask: Int,
    onSelectWeapon: (Int) -> Unit,
    onSelectSkin: (Int) -> Unit,
    onBack: () -> Unit
) {
    val slotFrameBorder = uiSpec.nineSliceBorders["ui_Slot-Frame.png"]
    val lowerBlurTint = colorResource(R.color.unity_shop_lower_blur_tint)
    val unlockLvlTextColor = colorResource(R.color.unity_shop_unlock_lvl_text)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // ShopPopup BG: BG_sa1_39.png (288x512)
        SpriteImage(
            fileName = "BG_sa1_39.png",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // BackBtn: pos=(80,-80), size=(114,92 -> 38x31.dp)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 14.dp, top = 12.dp)
                .size(
                    width = dimensionResource(R.dimen.shop_back_btn_w),
                    height = dimensionResource(R.dimen.shop_back_btn_h)
                )
                .clickable { onBack() }
        ) {
            SpriteImage(fileName = "Back-Btn.png", modifier = Modifier.fillMaxSize())
        }

        // Scroll View -> Grid-item-Essential: cellSize=(880,480 -> 293x160.dp), paddingBottom=200 (67.dp)
        val navBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 52.dp, start = 14.dp, end = 14.dp),
            contentPadding = PaddingValues(bottom = 96.dp + navBottomPad),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(pairs) { idx, pair ->
                val weaponEquipped = (idx == selectedWeaponIndex)
                val weaponUnlocked = (unlockedWeaponsMask and (1 shl idx)) != 0
                val skinEquipped = (idx == selectedSkinIndex)
                val skinUnlocked = (unlockedSkinsMask and (1 shl idx)) != 0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.shop_row_height)),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: PunchItem-* (pos=(-157,0), size=(566,436 -> 189x145.dp))
                    Box(
                        modifier = Modifier
                            .size(
                                width = dimensionResource(R.dimen.shop_punch_card_w),
                                height = dimensionResource(R.dimen.shop_punch_card_h)
                            )
                            .clickable { onSelectWeapon(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        // Subtle Glow behind active card (ui_Glow-1.png)
                        if (weaponEquipped) {
                            SpriteImage(
                                fileName = "ui_Glow-1.png",
                                modifier = Modifier.fillMaxSize(1.06f),
                                contentScale = ContentScale.FillBounds,
                                alpha = 0.75f
                            )
                        }

                        // Native 566x436 Shop Card (1.png..10.png) at exact Fit aspect ratio (NO cropping!)
                        SpriteImage(
                            fileName = pair.weaponShopCard,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )

                        // slot: ui_Slot-Frame.png (9-slice border=[70,83,70,70]) when selected
                        if (weaponEquipped) {
                            NineSliceSpriteImage(
                                fileName = "ui_Slot-Frame.png",
                                border = slotFrameBorder,
                                modifier = Modifier.fillMaxSize()
                            )
                            // tick: pos=(77,75), size=(94,85 -> 31x28.dp), anchor=(0,0)
                            SpriteImage(
                                fileName = "ui_Check.png",
                                modifier = Modifier
                                    .size(
                                        width = dimensionResource(R.dimen.shop_tick_w),
                                        height = dimensionResource(R.dimen.shop_tick_h)
                                    )
                                    .align(Alignment.BottomStart)
                                    .offset(x = 12.dp, y = (-10).dp)
                            )
                        }

                        // Lock + Bar when locked
                        if (!weaponUnlocked) {
                            // Lock: pos=(-63,-80), size=(88,111 -> 29x37.dp), anchor=(1,1)
                            SpriteImage(
                                fileName = "ui_Lock_29.png",
                                modifier = Modifier
                                    .size(
                                        width = dimensionResource(R.dimen.shop_lock_w),
                                        height = dimensionResource(R.dimen.shop_lock_h)
                                    )
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-8).dp, y = 8.dp)
                            )
                            // Bar: pos=(5,54), size=(175,74 -> 58x25.dp), anchor=(0,0)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = 2.dp, y = (-12).dp)
                                    .size(
                                        width = dimensionResource(R.dimen.shop_bar_w),
                                        height = dimensionResource(R.dimen.shop_bar_h)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                SpriteImage(
                                    fileName = "ui_Bar.png",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                                Text(
                                    text = stringResource(R.string.unity_lvl_caps_format, pair.weaponUnlockLvl),
                                    color = unlockLvlTextColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    // Right Column: Skin-* (pos=(306,13), size=(209,470 -> 70x157.dp))
                    Box(
                        modifier = Modifier
                            .size(
                                width = dimensionResource(R.dimen.shop_skin_card_w),
                                height = dimensionResource(R.dimen.shop_skin_card_h)
                            )
                            .clickable { onSelectSkin(idx) },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        // slot: Character-Base.png (pos=(0,30 -> bottom 10.dp), size=(191,94 -> 64x31.dp))
                        SpriteImage(
                            fileName = "Character-Base.png",
                            modifier = Modifier
                                .size(
                                    width = dimensionResource(R.dimen.shop_char_base_w),
                                    height = dimensionResource(R.dimen.shop_char_base_h)
                                )
                                .align(Alignment.BottomCenter)
                                .offset(y = (-10).dp),
                            contentScale = ContentScale.Fit
                        )

                        // render: Standing Character Skin at exact native aspect ratio (pos=(0,0))
                        val skinWdp = (pair.skinWidthPx / 3f).dp
                        val skinHdp = (pair.skinHeightPx / 3f).dp
                        SpriteImage(
                            fileName = pair.skinSprite,
                            modifier = Modifier
                                .size(width = skinWdp, height = skinHdp)
                                .align(Alignment.Center)
                                .offset(y = (-4).dp),
                            contentScale = ContentScale.Fit
                        )

                        // Lock: pos=(0,45), size=(81,111), scale=(0.8,0.8) -> 22x30.dp
                        if (!skinUnlocked) {
                            SpriteImage(
                                fileName = "ui_Lock_29.png",
                                modifier = Modifier
                                    .size(22.dp, 30.dp)
                                    .align(Alignment.Center)
                                    .offset(y = (-12).dp)
                            )
                        }

                        // Bar: Character-Bar.png (pos=(0,-2), size=(203,65 -> 68x22.dp), anchor=(0.5,0))
                        Box(
                            modifier = Modifier
                                .size(
                                    width = dimensionResource(R.dimen.shop_char_bar_w),
                                    height = dimensionResource(R.dimen.shop_char_bar_h)
                                )
                                .align(Alignment.BottomCenter),
                            contentAlignment = Alignment.Center
                        ) {
                            SpriteImage(
                                fileName = "Character-Bar.png",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                            Text(
                                text = if (skinUnlocked) pair.skin.displayName.uppercase() else stringResource(R.string.unity_lvl_caps_format, pair.skinUnlockLvl),
                                color = unlockLvlTextColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // tick (1): pos=(24,21), size=(94,85), scale=(0.6,0.6) -> 19x17.dp
                        if (skinEquipped) {
                            SpriteImage(
                                fileName = "ui_Check.png",
                                modifier = Modifier
                                    .size(19.dp, 17.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp, y = (-10).dp)
                            )
                        }
                    }
                }
            }
        }

        // LowerBlurBar: pos=(0,0), size=(0,260 -> 87.dp), anchor=(0,0..1,0), sprite="Yeah.png", color=#D5347BC2
        SpriteImage(
            fileName = "Yeah.png",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.shop_lower_blur_h)),
            contentScale = ContentScale.FillBounds,
            tint = lowerBlurTint,
            alpha = lowerBlurTint.alpha
        )
    }
}

// =============================================================================
// SCREEN 4: OptionsCanvas -> SettingsPopUp (Frame-Base.png 874x991 -> 291x330.dp)
// =============================================================================
@Composable
private fun OriginalSettingsPopupOverlay(
    selectedPronoun: String,
    selectedNoun: String,
    isSafeMode: Boolean,
    isVibrationOn: Boolean,
    isMusicOn: Boolean,
    isSoundOn: Boolean,
    onUpdatePronoun: (String) -> Unit,
    onUpdateNoun: (String) -> Unit,
    onToggleSafeMode: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onClose: () -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val fullTitle = if (selectedPronoun.isEmpty()) selectedNoun else "$selectedPronoun $selectedNoun"

    val overlayColor = colorResource(R.color.unity_settings_overlay)
    val dropdownTargetColor = colorResource(R.color.unity_dropdown_selected_text)
    val radioLabelColor = colorResource(R.color.unity_dropdown_radio_label)
    val nameBarTint = colorResource(R.color.unity_dropdown_item_bg_tint)
    val checkTint = colorResource(R.color.unity_dropdown_check_tint)
    val scrollbarTrackTint = colorResource(R.color.unity_dropdown_scrollbar_track)
    val scrollbarHandleTint = colorResource(R.color.unity_dropdown_scrollbar_handle)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        // BG: Frame-Base.png (874x991 -> 291x330.dp)
        Box(
            modifier = Modifier.size(
                width = dimensionResource(R.dimen.settings_frame_w),
                height = dimensionResource(R.dimen.settings_frame_h)
            )
        ) {
            SpriteImage(
                fileName = "Frame-Base.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Header: Settings.png (318x75 -> 106x25.dp, pos=(0,-68))
            SpriteImage(
                fileName = "Settings.png",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .size(
                        width = dimensionResource(R.dimen.settings_header_w),
                        height = dimensionResource(R.dimen.settings_header_h)
                    )
            )

            // CloseBtn: UIMask.png (58x58 -> 19.dp) + Close.png (48x48 -> 16.dp) at pos=(-52,-51)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .size(dimensionResource(R.dimen.settings_close_bg_size))
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(fileName = "UIMask.png", modifier = Modifier.fillMaxSize())
                SpriteImage(
                    fileName = "Close.png",
                    modifier = Modifier.size(dimensionResource(R.dimen.settings_close_icon_size))
                )
            }

            // Label selection area: Slot-1.png (785x218 -> 262x73.dp, pos=(0,251))
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 46.dp)
                    .size(
                        width = dimensionResource(R.dimen.settings_slot1_w),
                        height = dimensionResource(R.dimen.settings_slot1_h)
                    )
            ) {
                SpriteImage(
                    fileName = "Slot-1.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                // aim.png (50x50 -> 17.dp) + Text_sa1_36.png (721x48 -> 240x16.dp)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp, start = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SpriteImage(
                        fileName = "aim.png",
                        modifier = Modifier.size(dimensionResource(R.dimen.settings_aim_size))
                    )
                    SpriteImage(
                        fileName = "Text_sa1_36.png",
                        modifier = Modifier
                            .weight(1f)
                            .height(dimensionResource(R.dimen.settings_desc_h))
                    )
                }

                // Back: Option-Btn.png (410x100 -> 137x33.dp) + TargetText (#FF4281A9) + Down-Arrow.png (35x22 -> 12x7.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .size(
                            width = dimensionResource(R.dimen.settings_option_btn_w),
                            height = dimensionResource(R.dimen.settings_option_btn_h)
                        )
                        .clickable { dropdownExpanded = !dropdownExpanded },
                    contentAlignment = Alignment.Center
                ) {
                    SpriteImage(
                        fileName = "Option-Btn.png",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = fullTitle,
                        color = dropdownTargetColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                    SpriteImage(
                        fileName = "Down-Arrow.png",
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(
                                width = dimensionResource(R.dimen.settings_drop_arrow_w),
                                height = dimensionResource(R.dimen.settings_drop_arrow_h)
                            )
                    )
                }
            }

            // Other Settings: Slot.png (785x480 -> 262x160.dp, pos=(0,-122))
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 126.dp)
                    .size(
                        width = dimensionResource(R.dimen.settings_slot_other_w),
                        height = dimensionResource(R.dimen.settings_slot_other_h)
                    )
            ) {
                SpriteImage(
                    fileName = "Slot.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    OriginalSettingToggleRow(
                        label = stringResource(R.string.unity_settings_safe_mode),
                        isOn = isSafeMode,
                        iconFile = if (isSafeMode) "Toggle-Text-On.png" else "Toggle-Text-Off.png",
                        iconWidth = if (isSafeMode) dimensionResource(R.dimen.settings_toggle_text_on_w) else dimensionResource(R.dimen.settings_toggle_text_off_w),
                        iconHeight = dimensionResource(R.dimen.settings_toggle_text_h),
                        onToggle = onToggleSafeMode
                    )
                    OriginalSettingToggleRow(
                        label = stringResource(R.string.unity_settings_haptic),
                        isOn = isVibrationOn,
                        iconFile = "Icon-Haptic.png",
                        iconWidth = dimensionResource(R.dimen.settings_toggle_icon_size),
                        iconHeight = dimensionResource(R.dimen.settings_toggle_icon_size),
                        onToggle = onToggleVibration
                    )
                    OriginalSettingToggleRow(
                        label = stringResource(R.string.unity_settings_music),
                        isOn = isMusicOn,
                        iconFile = "Icon-Music.png",
                        iconWidth = dimensionResource(R.dimen.settings_toggle_icon_size),
                        iconHeight = dimensionResource(R.dimen.settings_toggle_icon_size),
                        onToggle = onToggleMusic
                    )
                    OriginalSettingToggleRow(
                        label = stringResource(R.string.unity_settings_sound),
                        isOn = isSoundOn,
                        iconFile = "Icon-Sound.png",
                        iconWidth = dimensionResource(R.dimen.settings_toggle_icon_size),
                        iconHeight = dimensionResource(R.dimen.settings_toggle_icon_size),
                        onToggle = onToggleSound
                    )
                }
            }

            // PP: Privacy_Policy.png (258x38 -> 86x13.dp, pos=(0,-61) below Other Settings)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .size(
                        width = dimensionResource(R.dimen.settings_pp_w),
                        height = dimensionResource(R.dimen.settings_pp_h)
                    )
                    .clickable { onOpenPrivacyPolicy() }
            ) {
                SpriteImage(
                    fileName = "Privacy_Policy.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            // Dropdown OptionsObject: DropDown-Base.png (418x486 -> 139x162.dp)
            if (dropdownExpanded) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 116.dp)
                        .size(
                            width = dimensionResource(R.dimen.settings_dropdown_w),
                            height = dimensionResource(R.dimen.settings_dropdown_h)
                        )
                ) {
                    SpriteImage(
                        fileName = "DropDown-Base.png",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Radio Row: None, My, Your (pos=(-127,-71), (0,-71), (127,-71))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                stringResource(R.string.unity_pronoun_none) to "",
                                stringResource(R.string.unity_pronoun_my) to "My",
                                stringResource(R.string.unity_pronoun_your) to "Your"
                            ).forEach { (label, code) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { onUpdatePronoun(code) }
                                ) {
                                    Text(
                                        text = label,
                                        color = radioLabelColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Box(
                                        modifier = Modifier.size(
                                            width = dimensionResource(R.dimen.settings_pointer_base_w),
                                            height = dimensionResource(R.dimen.settings_pointer_base_h)
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SpriteImage(fileName = "Pointer-Base.png", modifier = Modifier.fillMaxSize())
                                        if (selectedPronoun == code) {
                                            SpriteImage(
                                                fileName = "Selecting-Pointer.png",
                                                modifier = Modifier.size(dimensionResource(R.dimen.settings_pointer_dot_size))
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Scrollable Name-Bar.png list + right Scrollbar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(start = 8.dp, end = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                TARGET_NOUNS.forEach { noun ->
                                    Box(
                                        modifier = Modifier
                                            .size(
                                                width = dimensionResource(R.dimen.settings_name_bar_w),
                                                height = dimensionResource(R.dimen.settings_name_bar_h)
                                            )
                                            .clickable {
                                                onUpdateNoun(noun)
                                                dropdownExpanded = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SpriteImage(
                                            fileName = "Name-Bar.png",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Fit,
                                            tint = nameBarTint
                                        )
                                        if (noun == selectedNoun) {
                                            SpriteImage(
                                                fileName = "Check.png",
                                                modifier = Modifier
                                                    .align(Alignment.CenterStart)
                                                    .padding(start = 6.dp)
                                                    .size(
                                                        width = dimensionResource(R.dimen.settings_check_w),
                                                        height = dimensionResource(R.dimen.settings_check_h)
                                                    ),
                                                tint = checkTint
                                            )
                                        }
                                        Text(
                                            text = noun,
                                            color = dropdownTargetColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }

                            // Scrollbar: circle_512.png (#FF8AD7F4) + Handle UISprite.png (#FF33ADCF)
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight(0.85f),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                SpriteImage(
                                    fileName = "circle_512.png",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.FillBounds,
                                    tint = scrollbarTrackTint
                                )
                                SpriteImage(
                                    fileName = "UISprite.png",
                                    modifier = Modifier.size(6.dp, 24.dp),
                                    contentScale = ContentScale.FillBounds,
                                    tint = scrollbarHandleTint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OriginalSettingToggleRow(
    label: String,
    isOn: Boolean,
    iconFile: String,
    iconWidth: androidx.compose.ui.unit.Dp,
    iconHeight: androidx.compose.ui.unit.Dp,
    onToggle: () -> Unit
) {
    val labelColor = colorResource(R.color.unity_settings_row_label)
    val baseW = dimensionResource(R.dimen.settings_toggle_base_w)
    val baseH = dimensionResource(R.dimen.settings_toggle_base_h)
    val knobSize = dimensionResource(R.dimen.settings_toggle_knob_size)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black
        )

        // Slider container: 188x64 -> 63x21.dp, Knob: 81x81 -> 27x27.dp overhanging track cleanly
        Box(
            modifier = Modifier
                .size(width = baseW, height = knobSize)
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            SpriteImage(
                fileName = if (isOn) "Toggle-Base-On.png" else "Toggle-Base-Off.png",
                modifier = Modifier.size(width = baseW, height = baseH),
                contentScale = ContentScale.Fit
            )
            Box(
                modifier = Modifier
                    .size(knobSize)
                    .align(if (isOn) Alignment.CenterEnd else Alignment.CenterStart),
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(
                    fileName = if (isOn) "Toggle-Btn-On.png" else "Toggle-Btn-Off.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                SpriteImage(
                    fileName = iconFile,
                    modifier = Modifier.size(width = iconWidth, height = iconHeight),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

// =============================================================================
// SCREEN 5: LevelCompleteCanvas -> LevelCompleteUi + succesIcon + NextBtn
// =============================================================================
@Composable
private fun OriginalLevelCompleteOverlay(
    onNextLevel: () -> Unit
) {
    var animStep by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            animStep += 0.08f
        }
    }

    val overlayColor = colorResource(R.color.unity_level_complete_overlay)
    val bmpConfetti = rememberSpriteBitmap("confetti.png")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // Confetti Particle Shower (`confetti.png` from resources.assets:318)
        if (bmpConfetti != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cw = (size.width * 0.55f).roundToInt()
                val ch = cw
                val yFall = ((animStep * 45f) % (size.height * 0.6f)).roundToInt()
                drawImage(
                    image = bmpConfetti,
                    dstOffset = IntOffset(((size.width - cw) / 2f).roundToInt(), yFall),
                    dstSize = IntSize(cw, ch),
                    alpha = 0.72f
                )
            }
        }

        // Level Complete Banner: ui_Level_Complete.png (667x265 -> 222x88.dp)
        SpriteImage(
            fileName = "ui_Level_Complete.png",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 72.dp)
                .size(
                    width = dimensionResource(R.dimen.complete_banner_w),
                    height = dimensionResource(R.dimen.complete_banner_h)
                )
                .offset(y = (sin(animStep * 1.4f) * 5f).dp)
        )

        // Munddi Mascot Celebration in Center
        SpriteImage(
            fileName = "Munddi.png",
            modifier = Modifier
                .align(Alignment.Center)
                .size(
                    width = dimensionResource(R.dimen.splash_munddi_width),
                    height = dimensionResource(R.dimen.splash_munddi_height)
                )
                .offset(y = (-24f + sin(animStep * 2.4f) * 7f).dp)
                .rotate(sin(animStep * 1.8f) * 6f)
        )

        // succesIcon: pos=(8,556), size=(590,148 -> 197x49.dp), anchor=(0.5,0)
        SpriteImage(
            fileName = "ui_SUCCESS.png",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 186.dp)
                .size(
                    width = dimensionResource(R.dimen.complete_success_w),
                    height = dimensionResource(R.dimen.complete_success_h)
                )
        )

        // NextBtn: pos=(0,350), size=(498,210 -> 166x70.dp), anchor=(0.5,0)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp)
                .size(
                    width = dimensionResource(R.dimen.complete_next_btn_w),
                    height = dimensionResource(R.dimen.complete_next_btn_h)
                )
                .offset(y = (abs(sin(animStep * 2f)) * (-5f)).dp)
                .clickable { onNextLevel() }
        ) {
            SpriteImage(fileName = "ui_BTN.png", modifier = Modifier.fillMaxSize())
        }
    }
}

// =============================================================================
// SCREEN 6: resources.assets -> FeatureUnlockPanel (with #FF69D6FC Glow & Line-Color)
// =============================================================================
@Composable
private fun OriginalFeatureUnlockOverlay(
    pair: XmlWeaponSkinPair,
    watchedAds: Int,
    currentLevel: Int,
    onWatchAd: () -> Unit,
    onPlayNow: () -> Unit,
    onNoAdAvailable: () -> Unit,
    onBack: () -> Unit
) {
    var animStep by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            animStep += 0.06f
        }
    }

    val backdropColor = colorResource(R.color.unity_feature_unlock_overlay)
    val glowTint = colorResource(R.color.unity_unlock_bg_glow_tint)
    val lineColorTint = colorResource(R.color.unity_unlock_line_color_tint)
    val counterTextColor = colorResource(R.color.unity_unlock_counter_text)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // BackBtn: pos=(62,-82), size=(114,92 -> 38x31.dp), anchor=(0,1)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 20.dp, top = 16.dp)
                .size(
                    width = dimensionResource(R.dimen.shop_back_btn_w),
                    height = dimensionResource(R.dimen.shop_back_btn_h)
                )
                .clickable { onBack() }
        ) {
            SpriteImage(fileName = "Back-Btn.png", modifier = Modifier.fillMaxSize())
        }

        // Glow: Bg-Glow.png (size=(996,1027 -> 332x342.dp), color=#FF69D6FC)
        SpriteImage(
            fileName = "Bg-Glow.png",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-63).dp)
                .size(
                    width = dimensionResource(R.dimen.unlock_glow_w),
                    height = dimensionResource(R.dimen.unlock_glow_h)
                )
                .rotate(animStep * 18f),
            tint = glowTint
        )

        // Frame_Rect: pos=(0,190 -> -63.dp), size=(651,835 -> 217x278.dp)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-63).dp)
                .size(
                    width = dimensionResource(R.dimen.unlock_frame_w),
                    height = dimensionResource(R.dimen.unlock_frame_h)
                )
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Weapon Render (PunchRender.png..KnifeRender.png, 399x512)
            SpriteImage(
                fileName = pair.weaponUnlockRender,
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = (sin(animStep * 2.2f) * 5f).dp),
                contentScale = ContentScale.Fit
            )
            // frame: Frame.png (651x835)
            SpriteImage(
                fileName = "Frame.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            // LineColor: Line-Color.png (color=#FF69D6FC)
            SpriteImage(
                fileName = "Line-Color.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                tint = lineColorTint
            )
            // ShinyObjects: Shine1..Shine4 (Shine.png 117x511 -> 39x170.dp)
            val shineSweepX = ((animStep * 55f) % 260f) - 130f
            SpriteImage(
                fileName = "Shine.png",
                modifier = Modifier
                    .size(
                        width = dimensionResource(R.dimen.unlock_shine_w),
                        height = dimensionResource(R.dimen.unlock_shine_h)
                    )
                    .offset(x = shineSweepX.dp)
                    .rotate(22f),
                alpha = 0.78f
            )
        }

        // AdBtn: pos=(0,644 -> bottom 154.dp), size=(525,122 -> 175x41.dp), sprite="Unlock-Btn.png"
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 136.dp)
                .size(
                    width = dimensionResource(R.dimen.unlock_btn_w),
                    height = dimensionResource(R.dimen.unlock_btn_h)
                )
                .clickable { onWatchAd() },
            contentAlignment = Alignment.Center
        ) {
            SpriteImage(
                fileName = "Unlock-Btn.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            // watchedAdsText: pos=(161,4 -> +54.dp), text="0/12", color=#FFFFFFFF
            Text(
                text = "$watchedAds/12",
                color = counterTextColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.offset(x = 52.dp, y = (-1).dp)
            )
        }

        // PlayNow: pos=(0,458 -> bottom 98.dp), size=(525,122 -> 175x41.dp), sprite="Play-Now-Btn.png"
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 82.dp)
                .size(
                    width = dimensionResource(R.dimen.unlock_btn_w),
                    height = dimensionResource(R.dimen.unlock_btn_h)
                )
                .clickable { onPlayNow() },
            contentAlignment = Alignment.Center
        ) {
            SpriteImage(
                fileName = "Play-Now-Btn.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            // playedLevelsCount: pos=(161,4 -> +54.dp), text="75/100", color=#FFFFFFFF
            Text(
                text = "${(currentLevel * 5).coerceAtMost(100)}/100",
                color = counterTextColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.offset(x = 52.dp, y = (-1).dp)
            )
        }
    }
}

// =============================================================================
// SCREEN 7A: RateUsCanvas -> RatePopup (level1_ui_tree.txt lines 185-214)
// =============================================================================
@Composable
private fun OriginalRateUsOverlay(
    onSubmitRating: () -> Unit,
    onLater: () -> Unit
) {
    var selectedStars by remember { mutableStateOf(5) }
    val overlayColor = colorResource(R.color.unity_rate_overlay)
    val titleColor = colorResource(R.color.unity_rate_title_text)
    val subtitleColor = colorResource(R.color.unity_rate_subtitle_text)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        // Container: pos=(0,-34), size=(923,737 -> 308x246.dp), sprite="ui_Frame.png"
        Box(
            modifier = Modifier.size(
                width = dimensionResource(R.dimen.popup_frame_w),
                height = dimensionResource(R.dimen.popup_frame_h)
            ),
            contentAlignment = Alignment.Center
        ) {
            SpriteImage(
                fileName = "ui_Frame.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            // Text (4): "Having A Blast?" color=#FF329EFF
            Text(
                text = stringResource(R.string.unity_rate_title),
                color = titleColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
            )

            // Text (5): "Show Some Love With A Rating" color=#FF444444
            Text(
                text = stringResource(R.string.unity_rate_subtitle),
                color = subtitleColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 58.dp)
            )

            // Image: ui_Star-Bar.png (923x181 -> 308x60.dp, pos=(0,-68)) + 5 OneStar (ui_Star.png 118x119 -> 39.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 14.dp)
                    .size(
                        width = dimensionResource(R.dimen.rate_star_bar_w),
                        height = dimensionResource(R.dimen.rate_star_bar_h)
                    ),
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(
                    fileName = "ui_Star-Bar.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (s in 1..5) {
                        Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.rate_star_size))
                                .clickable {
                                    selectedStars = s
                                    onSubmitRating()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (s <= selectedStars) {
                                SpriteImage(
                                    fileName = "ui_Star.png",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // Later: pos=(0,93), size=(246,74 -> 82x25.dp), sprite="ui_Not_Now.png"
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
                    .size(
                        width = dimensionResource(R.dimen.rate_later_btn_w),
                        height = dimensionResource(R.dimen.rate_later_btn_h)
                    )
                    .clickable { onLater() },
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(
                    fileName = "ui_Not_Now.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

// =============================================================================
// SCREEN 7B: RateUsCanvas -> ThanksPanel (level1_ui_tree.txt lines 215-222)
// =============================================================================
@Composable
private fun OriginalThanksOverlay(
    uiSpec: LoadedUiDesignSpec,
    onOkay: () -> Unit
) {
    val overlayColor = colorResource(R.color.unity_rate_overlay)
    val containerTint = colorResource(R.color.unity_thanks_container_tint)
    val titleColor = colorResource(R.color.unity_thanks_title_text)
    val subtitleColor = colorResource(R.color.unity_thanks_subtitle_text)
    val circleBorder = uiSpec.nineSliceBorders["circle_512.png"]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        // Container: size=(923,737 -> 308x246.dp), sprite="circle 512_1" type=1 color=#FFDBFFFF
        Box(
            modifier = Modifier.size(
                width = dimensionResource(R.dimen.popup_frame_w),
                height = dimensionResource(R.dimen.popup_frame_h)
            ),
            contentAlignment = Alignment.Center
        ) {
            NineSliceSpriteImage(
                fileName = "circle_512.png",
                border = circleBorder,
                modifier = Modifier.fillMaxSize(),
                tint = containerTint
            )

            // Text (3): "THANK YOU!" color=#FF2FA0FF
            Text(
                text = stringResource(R.string.unity_thanks_title),
                color = titleColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 22.dp)
            )

            // Text (4): "Your satisfaction Is Our Joy!" color=#FF404040
            Text(
                text = stringResource(R.string.unity_thanks_subtitle),
                color = subtitleColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
            )

            // Hand: ui_Hand.png (147x176 -> 49x59.dp) + heart: ui_Heart.png (82x86 -> 27x29.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(
                    fileName = "ui_Hand.png",
                    modifier = Modifier.size(
                        width = dimensionResource(R.dimen.thanks_hand_w),
                        height = dimensionResource(R.dimen.thanks_hand_h)
                    )
                )
                SpriteImage(
                    fileName = "ui_Heart.png",
                    modifier = Modifier
                        .size(
                            width = dimensionResource(R.dimen.thanks_heart_w),
                            height = dimensionResource(R.dimen.thanks_heart_h)
                        )
                        .offset(y = (-24).dp)
                )
            }

            // Close: Btn.png (322x156 -> 107x52.dp) + Image: ui_OKAY.png (193x48 -> 64x16.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .size(
                        width = dimensionResource(R.dimen.popup_okay_btn_w),
                        height = dimensionResource(R.dimen.popup_okay_btn_h)
                    )
                    .clickable { onOkay() },
                contentAlignment = Alignment.Center
            ) {
                SpriteImage(fileName = "Btn.png", modifier = Modifier.fillMaxSize())
                SpriteImage(
                    fileName = "ui_OKAY.png",
                    modifier = Modifier.size(
                        width = dimensionResource(R.dimen.popup_okay_text_w),
                        height = dimensionResource(R.dimen.popup_okay_text_h)
                    )
                )
            }
        }
    }
}

// =============================================================================
// SCREEN 1C: _Splash.unity -> NoAdPanel (level0_ui_tree.txt lines 15-20)
// =============================================================================
@Composable
private fun OriginalNoAdPanelOverlay(
    onOkay: () -> Unit
) {
    val overlayColor = colorResource(R.color.unity_noad_overlay)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        // FRAME: size=(923,737 -> 308x246.dp), sprite="ui_Frame.png"
        Box(
            modifier = Modifier.size(
                width = dimensionResource(R.dimen.popup_frame_w),
                height = dimensionResource(R.dimen.popup_frame_h)
            ),
            contentAlignment = Alignment.Center
        ) {
            SpriteImage(
                fileName = "ui_Frame.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            // Header: ui_No_Ad_Available.png (607x60 -> 202x20.dp)
            SpriteImage(
                fileName = "ui_No_Ad_Available.png",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
                    .size(
                        width = dimensionResource(R.dimen.noad_header_w),
                        height = dimensionResource(R.dimen.noad_header_h)
                    )
            )
            // Description: ui_Please_Try_Again_.png (459x52 -> 153x17.dp)
            SpriteImage(
                fileName = "ui_Please_Try_Again_.png",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 52.dp)
                    .size(
                        width = dimensionResource(R.dimen.noad_desc_w),
                        height = dimensionResource(R.dimen.noad_desc_h)
                    )
            )
            // ico: ui_No-Ad.png (304x263 -> 101x88.dp)
            SpriteImage(
                fileName = "ui_No-Ad.png",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 6.dp)
                    .size(
                        width = dimensionResource(R.dimen.noad_icon_w),
                        height = dimensionResource(R.dimen.noad_icon_h)
                    )
            )
            // okBtn: ui_Okay-Btn.png (322x156 -> 107x52.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .size(
                        width = dimensionResource(R.dimen.popup_okay_btn_w),
                        height = dimensionResource(R.dimen.popup_okay_btn_h)
                    )
                    .clickable { onOkay() }
            ) {
                SpriteImage(fileName = "ui_Okay-Btn.png", modifier = Modifier.fillMaxSize())
            }
        }
    }
}

// =============================================================================
// SCREEN 1A & 1B: _Splash.unity -> Splash + NeutralAgeScreen (level0_ui_tree.txt lines 4-14)
// =============================================================================
@Composable
private fun OriginalSplashOverlay(
    onContinue: () -> Unit
) {
    var animStep by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            animStep += 0.08f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onContinue() },
        contentAlignment = Alignment.Center
    ) {
        // BG: BG.png (144x256)
        SpriteImage(
            fileName = "BG.png",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // logo: Logo.png (792x531 -> 264x177.dp)
        SpriteImage(
            fileName = "Logo.png",
            modifier = Modifier
                .size(
                    width = dimensionResource(R.dimen.splash_logo_width),
                    height = dimensionResource(R.dimen.splash_logo_height)
                )
                .offset(y = (-5f + sin(animStep * 1.4f) * 4f).dp)
        )
        // mundi: Munddi.png (290x403 -> 97x134.dp)
        SpriteImage(
            fileName = "Munddi.png",
            modifier = Modifier
                .size(
                    width = dimensionResource(R.dimen.splash_munddi_width),
                    height = dimensionResource(R.dimen.splash_munddi_height)
                )
                .offset(y = (-5f + sin(animStep * 2.4f) * 7f).dp)
                .rotate(sin(animStep * 1.8f) * 6f)
        )
    }
}

@Composable
private fun OriginalAgeWelcomeOverlay(
    onContinue: () -> Unit
) {
    var animStep by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            animStep += 0.08f
        }
    }

    val overlayColor = colorResource(R.color.unity_splash_age_overlay)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        // Character: character.png (pos=(0,915), size=(980,1283 -> 327x428.dp))
        SpriteImage(
            fileName = "character.png",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-75).dp)
                .size(
                    width = dimensionResource(R.dimen.age_character_width),
                    height = dimensionResource(R.dimen.age_character_height)
                )
        )

        // Text: Text.png (pos=(0,0), size=(1014,1093 -> 338x364.dp)) + Terms.png + Privacy_Policy_.png
        Box(
            modifier = Modifier.size(
                width = dimensionResource(R.dimen.age_text_card_width),
                height = dimensionResource(R.dimen.age_text_card_height)
            ),
            contentAlignment = Alignment.Center
        ) {
            SpriteImage(
                fileName = "Text.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            // Terms: pos=(169,-93 -> +56.dp, +31.dp), size=(170,53 -> 57x18.dp)
            SpriteImage(
                fileName = "Terms.png",
                modifier = Modifier
                    .size(
                        width = dimensionResource(R.dimen.age_terms_width),
                        height = dimensionResource(R.dimen.age_terms_height)
                    )
                    .offset(x = 56.dp, y = 31.dp)
            )
            // PP: pos=(71,-164 -> +24.dp, +55.dp), size=(379,59 -> 126x20.dp)
            SpriteImage(
                fileName = "Privacy_Policy_.png",
                modifier = Modifier
                    .size(
                        width = dimensionResource(R.dimen.age_pp_width),
                        height = dimensionResource(R.dimen.age_pp_height)
                    )
                    .offset(x = 24.dp, y = 55.dp)
            )
        }

        // PlayBtn: Play-Btn.png (pos=(0,585), size=(456,196 -> 152x65.dp), anchor=(0.5,0))
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
                .size(
                    width = dimensionResource(R.dimen.age_play_btn_width),
                    height = dimensionResource(R.dimen.age_play_btn_height)
                )
                .offset(y = (sin(animStep * 2.2f) * 4f).dp)
                .clickable { onContinue() }
        ) {
            SpriteImage(
                fileName = "Play-Btn.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

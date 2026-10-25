package global.nextai.punchgame.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import global.nextai.punchgame.ads.AdMediationBridge
import global.nextai.punchgame.audio.SoundManager
import global.nextai.punchgame.data.PlayerPersistedState
import global.nextai.punchgame.data.SecurePlayerRepository
import global.nextai.punchgame.engine.NextAiPunchPhysicsEngine
import global.nextai.punchgame.model.*
import global.nextai.punchgame.network.NextAiApiClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SpriteBitmapCache {
    private val cache = mutableMapOf<String, ImageBitmap?>()

    fun get(context: Context, fileName: String): ImageBitmap? {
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

private val PrimaryRose = Color(0xFFF43F5E)
private val SecondaryGold = Color(0xFFFACC15)
private val BgDark = Color(0xFF18101C)
private val BgCard = Color(0xFF2B1B33)
private val AccentCyan = Color(0xFF38BDF8)
private val AccentGreen = Color(0xFF22C55E)
private val TextLight = Color(0xFFF8FAFC)
private val TextMuted = Color(0xFF94A3B8)

@Composable
fun NextAiPunchApp(
    repository: SecurePlayerRepository,
    soundManager: SoundManager
) {
    val scope = rememberCoroutineScope()
    var persisted by remember { mutableStateOf(repository.loadState()) }
    var activeTab by remember { mutableStateOf(MainTab.PUNCH_STAGES) }

    var selectedWeapon by remember {
        mutableStateOf(
            PunchWeaponType.values().find { it.code == persisted.selectedWeaponCode }
                ?: PunchWeaponType.BOXING_GLOVE
        )
    }
    var selectedSkin by remember {
        mutableStateOf(
            CharacterSkinType.values().find { it.code == persisted.selectedSkinCode }
                ?: CharacterSkinType.VIKING
        )
    }
    var activeStageIndex by remember {
        mutableStateOf((persisted.currentLevel - 1).coerceIn(0, NextAiCatalogRepository.stages.lastIndex))
    }
    val currentStage = NextAiCatalogRepository.stages[activeStageIndex]

    val engine = remember { NextAiPunchPhysicsEngine() }
    var frameTick by remember { mutableStateOf(0L) }
    var isHoldingPuzzleFill by remember { mutableStateOf(false) }
    var backendStatus by remember { mutableStateOf("Checking :4680...") }
    var telemetryLog by remember {
        mutableStateOf(
            listOf(
                "[BOOT] NextAI Elastic Punch v1.0.0 (global.nextai.punchgame)",
                "[ADS] Mounted 100% Google AdMob Official Test Ad Units",
                "[PHYSICS] Ready: 10 Weapons, 10 Skins, 15 Stages, 3 Modes"
            )
        )
    }
    var showSettingsModal by remember { mutableStateOf(false) }

    fun appendLog(msg: String) {
        telemetryLog = (listOf(msg) + telemetryLog).take(18)
    }

    fun savePlayerUpdate(updated: PlayerPersistedState) {
        persisted = updated
        repository.saveState(updated)
    }

    LaunchedEffect(Unit) {
        soundManager.isSoundEnabled = persisted.isSoundOn
        soundManager.updateMusicState(persisted.isMusicOn)
        backendStatus = NextAiApiClient.checkServerHealth()
        appendLog("[BACKEND] $backendStatus")
    }

    // 60FPS Physics & Animation Loop
    LaunchedEffect(activeTab, selectedWeapon, isHoldingPuzzleFill) {
        while (true) {
            delay(16L)
            engine.stepPhysics(0.016f, selectedWeapon)
            if (activeTab == MainTab.MECH_SPIDER) {
                engine.stepMechSpider(0.016f)
            } else if (activeTab == MainTab.PUZZLE_FILL) {
                val solved = engine.stepPuzzleFill(0.016f, isHoldingPuzzleFill)
                if (solved && isHoldingPuzzleFill) {
                    isHoldingPuzzleFill = false
                    soundManager.playSound("level_win")
                    savePlayerUpdate(
                        persisted.copy(
                            coins = persisted.coins + 180,
                            gems = persisted.gems + 8
                        )
                    )
                    appendLog("[PUZZLE] Conduits 100% Filled! Granted +180 Coins & +8 Gems")
                }
            }
            frameTick += 1L
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BgDark
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP HUD BAR
            TopHudBar(
                coins = persisted.coins,
                gems = persisted.gems,
                levelNumber = currentStage.levelNumber,
                isRemoveAds = persisted.isRemoveAds,
                backendStatus = backendStatus,
                onOpenSettings = {
                    soundManager.playSound("ui_click")
                    showSettingsModal = true
                },
                onOpenPaywall = {
                    soundManager.playSound("ui_click")
                    activeTab = MainTab.NO_ADS
                }
            )

            // 2. 5 NAVIGATION TABS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF120B16))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MainTab.values().forEach { tab ->
                    val isSelected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) PrimaryRose else BgCard)
                            .clickable {
                                soundManager.playSound("ui_click")
                                activeTab = tab
                                appendLog("[TAB] Switched to ${tab.title}")
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = tab.title,
                            color = if (isSelected) Color.White else TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. MAIN CONTENT AREA BY TAB
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // Reference frameTick so Canvas recomposes at 60FPS
                val tick = frameTick
                when (activeTab) {
                    MainTab.PUNCH_STAGES -> PunchStagesScreen(
                        tick = tick,
                        engine = engine,
                        stage = currentStage,
                        selectedWeapon = selectedWeapon,
                        selectedSkin = selectedSkin,
                        bubbleTitle = persisted.customBubbleTitle,
                        onSelectWeapon = { w ->
                            soundManager.playSound("ui_click")
                            selectedWeapon = w
                            savePlayerUpdate(persisted.copy(selectedWeaponCode = w.code))
                            appendLog("[EQUIP] Equipped ${w.displayName} (${w.forceMultiplier}x)")
                        },
                        onPunchCanvas = { x, y ->
                            soundManager.playWeaponSound(selectedWeapon)
                            val hit = engine.triggerPunchStrike(x, y, selectedWeapon)
                            if (hit) {
                                savePlayerUpdate(persisted.copy(coins = persisted.coins + 8))
                                if (engine.isRagdollKo) {
                                    soundManager.playSound("ragdoll_ko")
                                    appendLog("[KO!] Stage ${currentStage.levelNumber} Ragdoll Knocked Out! Teeth=${engine.teethKnockedOut}")
                                    scope.launch {
                                        NextAiApiClient.postTelemetryEvent(
                                            "STAGE_KO",
                                            GameModeType.UNCLE_RAGDOLL_PUNCH.code,
                                            selectedWeapon.code,
                                            currentStage.levelNumber,
                                            engine.score
                                        )
                                    }
                                }
                            }
                        },
                        onNextStage = {
                            soundManager.playSound("level_win")
                            val nextIdx = (activeStageIndex + 1) % NextAiCatalogRepository.stages.size
                            activeStageIndex = nextIdx
                            val nextStg = NextAiCatalogRepository.stages[nextIdx]
                            engine.resetStage(nextStg.levelNumber, nextStg.maxHp, nextStg.props)
                            savePlayerUpdate(
                                persisted.copy(
                                    currentLevel = nextStg.levelNumber,
                                    coins = persisted.coins + currentStage.rewardCoins,
                                    gems = persisted.gems + currentStage.rewardGems
                                )
                            )
                            appendLog("[STAGE] Advanced to ${nextStg.title} (+${currentStage.rewardCoins} Coins)")
                        },
                        onWatchRewarded2x = {
                            AdMediationBridge.triggerTestRewardedAd { bonusCoins, bonusGems ->
                                soundManager.playSound("level_win")
                                savePlayerUpdate(
                                    persisted.copy(
                                        coins = persisted.coins + bonusCoins,
                                        gems = persisted.gems + bonusGems
                                    )
                                )
                                appendLog("[TEST_AD] Rewarded Test Ad completed -> +$bonusCoins Coins, +$bonusGems Gems")
                            }
                        }
                    )

                    MainTab.MECH_SPIDER -> MechSpiderScreen(
                        tick = tick,
                        engine = engine,
                        selectedWeapon = selectedWeapon,
                        onStrikeSpider = { x, y ->
                            soundManager.playWeaponSound(selectedWeapon)
                            val hit = engine.strikeMechSpider(x, y, selectedWeapon)
                            if (hit) {
                                savePlayerUpdate(persisted.copy(coins = persisted.coins + 12))
                                if (engine.spiderCoreHp <= 0f) {
                                    soundManager.playSound("barrel_explode")
                                    appendLog("[BOSS_DOWN] Mech-Spider Core Destroyed! +300 Bonus Coins")
                                    savePlayerUpdate(persisted.copy(coins = persisted.coins + 300, gems = persisted.gems + 12))
                                }
                            }
                        },
                        onResetSpider = {
                            soundManager.playSound("ui_click")
                            engine.resetMechSpiderStage(currentStage.levelNumber)
                            appendLog("[SPIDER] Respawned 6-Leg IK Mech-Spider Boss")
                        }
                    )

                    MainTab.PUZZLE_FILL -> PuzzleFillScreen(
                        tick = tick,
                        engine = engine,
                        isHoldingFill = isHoldingPuzzleFill,
                        onToggleFill = { holding ->
                            soundManager.playSound("ui_click")
                            isHoldingPuzzleFill = holding
                        },
                        onResetPuzzle = {
                            soundManager.playSound("ui_click")
                            engine.resetPuzzleFillStage(currentStage.levelNumber)
                            appendLog("[PUZZLE] Reset Energy Conduits")
                        }
                    )

                    MainTab.WEAPONS_ARMORY -> WeaponsArmoryScreen(
                        persisted = persisted,
                        selectedWeapon = selectedWeapon,
                        selectedSkin = selectedSkin,
                        onEquipWeapon = { w ->
                            soundManager.playSound("ui_click")
                            selectedWeapon = w
                            savePlayerUpdate(persisted.copy(selectedWeaponCode = w.code))
                            appendLog("[ARMORY] Selected weapon: ${w.displayName}")
                        },
                        onEquipSkin = { s ->
                            soundManager.playSound("ui_click")
                            selectedSkin = s
                            savePlayerUpdate(persisted.copy(selectedSkinCode = s.code))
                            appendLog("[SKIN] Equipped character skin: ${s.displayName}")
                        },
                        onUpdateBubbleTitle = { title ->
                            soundManager.playSound("ui_click")
                            engine.customBubbleText = title
                            savePlayerUpdate(persisted.copy(customBubbleTitle = title))
                            appendLog("[BUBBLE] Set NameBubble text to '$title'")
                        }
                    )

                    MainTab.NO_ADS -> PaywallAndInspectorScreen(
                        persisted = persisted,
                        backendStatus = backendStatus,
                        telemetryLog = telemetryLog,
                        onSimulatePurchase = { sku ->
                            soundManager.playSound("level_win")
                            val grantNoAds = sku == "remove_ads_punch" || sku == "premium_weapons_controls"
                            val grantPremium = sku == "premium_weapons_controls"
                            savePlayerUpdate(
                                persisted.copy(
                                    coins = persisted.coins + 2500,
                                    gems = persisted.gems + 150,
                                    isRemoveAds = persisted.isRemoveAds || grantNoAds,
                                    isPremiumControls = persisted.isPremiumControls || grantPremium
                                )
                            )
                            appendLog("[IAP] Verified '$sku' -> Granted +2500 Coins, +150 Gems & VIP Flags")
                        },
                        onRefreshBackend = {
                            scope.launch {
                                backendStatus = NextAiApiClient.checkServerHealth()
                                appendLog("[SYNC] Backend health probe -> $backendStatus")
                            }
                        }
                    )
                }
            }
        }

        if (showSettingsModal) {
            AlertDialog(
                onDismissRequest = { showSettingsModal = false },
                containerColor = BgCard,
                title = {
                    Text("NextAI Settings & Audio Controls", color = TextLight, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SFX Audio (12 WAV Clips)", color = TextLight)
                            Switch(
                                checked = persisted.isSoundOn,
                                onCheckedChange = {
                                    soundManager.isSoundEnabled = it
                                    savePlayerUpdate(persisted.copy(isSoundOn = it))
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Background Music Loop", color = TextLight)
                            Switch(
                                checked = persisted.isMusicOn,
                                onCheckedChange = {
                                    soundManager.updateMusicState(it)
                                    savePlayerUpdate(persisted.copy(isMusicOn = it))
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Haptic Vibration", color = TextLight)
                            Switch(
                                checked = persisted.isVibrationOn,
                                onCheckedChange = {
                                    savePlayerUpdate(persisted.copy(isVibrationOn = it))
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showSettingsModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
                    ) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

@Composable
private fun TopHudBar(
    coins: Int,
    gems: Int,
    levelNumber: Int,
    isRemoveAds: Boolean,
    backendStatus: String,
    onOpenSettings: () -> Unit,
    onOpenPaywall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF100A14))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(PrimaryRose, SecondaryGold))),
                contentAlignment = Alignment.Center
            ) {
                Text("NX", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
            Column {
                Text(
                    text = "NextAI Elastic Punch",
                    color = TextLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Stage $levelNumber • ${if (backendStatus.startsWith("ONLINE")) "Cloud :4680" else "Standalone"}",
                    color = AccentCyan,
                    fontSize = 11.sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HudPill(text = "🪙 $coins")
            HudPill(text = "💎 $gems")
            Button(
                onClick = onOpenPaywall,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isRemoveAds) AccentGreen else PrimaryRose)
            ) {
                Text(if (isRemoveAds) "VIP" else "NO ADS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Text("⚙️", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun HudPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(BgCard)
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = text, color = SecondaryGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PunchStagesScreen(
    tick: Long,
    engine: NextAiPunchPhysicsEngine,
    stage: StageConfig,
    selectedWeapon: PunchWeaponType,
    selectedSkin: CharacterSkinType,
    bubbleTitle: String,
    onSelectWeapon: (PunchWeaponType) -> Unit,
    onPunchCanvas: (Float, Float) -> Unit,
    onNextStage: () -> Unit,
    onWatchRewarded2x: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Stage & HP Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BgCard)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stage.title, color = TextLight, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(
                    "Skin: ${selectedSkin.displayName} • Weapon: ${selectedWeapon.displayName}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "HP: ${engine.ragdollHp.toInt()} / ${engine.ragdollMaxHp.toInt()}",
                    color = if (engine.isRagdollKo) AccentGreen else PrimaryRose,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
                Text("Combo: ${engine.comboCount}x • Score: ${engine.score}", color = SecondaryGold, fontSize = 11.sp)
            }
        }

        val bgBitmap = rememberSpriteBitmap("Punch-Me-Level.png")
        val floorBitmap = rememberSpriteBitmap("Floor.png")
        val skinBitmap = rememberSpriteBitmap(selectedSkin.bodySprite)
        val weaponIconBitmap = rememberSpriteBitmap(selectedWeapon.iconSprite)
        val bubbleBitmap = rememberSpriteBitmap("SpeechBubble.png")
        val calloutBitmap = rememberSpriteBitmap("You_are_so_annoying.png")
        val freezeBitmap = rememberSpriteBitmap("Freez.png")
        val acidBitmap = rememberSpriteBitmap("AcidForProps.png")
        val baseBitmap = rememberSpriteBitmap("Character-Base.png")

        // Interactive 60FPS Ragdoll & Bezier Elastic Arm Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF09060E))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedWeapon, tick) {
                        detectTapGestures { offset ->
                            engine.arenaWidth = size.width.toFloat()
                            engine.arenaHeight = size.height.toFloat()
                            onPunchCanvas(offset.x, offset.y)
                        }
                    }
            ) {
                engine.arenaWidth = size.width
                engine.arenaHeight = size.height

                // Draw Authentic Extracted Background & Floor
                bgBitmap?.let { bmp ->
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(0, 0),
                        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                        alpha = 0.65f
                    )
                }
                floorBitmap?.let { bmp ->
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(0, (size.height * 0.78f).toInt()),
                        dstSize = IntSize(size.width.toInt(), (size.height * 0.22f).toInt())
                    )
                }

                // Draw Breakable Props
                engine.props.forEach { prop ->
                    if (!prop.isBroken) {
                        drawCircle(
                            color = Color(prop.type.colorHex),
                            radius = prop.type.radius,
                            center = Offset(prop.x, prop.y)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.35f),
                            radius = prop.type.radius,
                            center = Offset(prop.x, prop.y),
                            style = Stroke(width = 3f)
                        )
                    }
                }

                // Draw Ragdoll Skeleton Connections & Extracted Full-Body Character Sprite
                val nodes = engine.ragdollNodes
                if (nodes.size >= 8) {
                    val head = nodes[0]
                    val neck = nodes[1]
                    val torso = nodes[2]
                    val pelvis = nodes[3]
                    val lHand = nodes[4]
                    val rHand = nodes[5]
                    val lFoot = nodes[6]
                    val rFoot = nodes[7]

                    baseBitmap?.let { bmp ->
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset((pelvis.x - 110f).toInt(), (pelvis.y + 70f).toInt()),
                            dstSize = IntSize(220, 75)
                        )
                    }

                    if (skinBitmap != null) {
                        val spriteW = 190
                        val spriteH = 340
                        drawImage(
                            image = skinBitmap,
                            dstOffset = IntOffset((torso.x - spriteW / 2f).toInt(), (head.y - 65f).toInt()),
                            dstSize = IntSize(spriteW, spriteH)
                        )
                        if (engine.isFrozen && freezeBitmap != null) {
                            drawImage(
                                image = freezeBitmap,
                                dstOffset = IntOffset((torso.x - 100f).toInt(), (head.y - 70f).toInt()),
                                dstSize = IntSize(200, 350),
                                alpha = 0.78f
                            )
                        }
                        if (engine.isDissolved && acidBitmap != null) {
                            drawImage(
                                image = acidBitmap,
                                dstOffset = IntOffset((torso.x - 100f).toInt(), (head.y - 70f).toInt()),
                                dstSize = IntSize(200, 350),
                                alpha = 0.78f
                            )
                        }
                    } else {
                        val bodyColor = when {
                            engine.isFrozen -> Color(0xFF38BDF8)
                            engine.isDissolved -> Color(0xFF22C55E)
                            else -> Color(0xFFFACC15)
                        }
                        val skinAccent = Color(selectedSkin.primaryColorHex)
                        val pairs = listOf(
                            head to neck, neck to torso, torso to pelvis,
                            neck to lHand, neck to rHand, pelvis to lFoot, pelvis to rFoot
                        )
                        pairs.forEach { (a, b) ->
                            drawLine(
                                color = bodyColor,
                                start = Offset(a.x, a.y),
                                end = Offset(b.x, b.y),
                                strokeWidth = 22f,
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(color = skinAccent, radius = torso.radius, center = Offset(torso.x, torso.y))
                        drawCircle(color = bodyColor, radius = head.radius, center = Offset(head.x, head.y))
                    }

                    // Authentic Speech Bubble above head
                    if (bubbleBitmap != null) {
                        val bx = (head.x - 160f).toInt().coerceAtLeast(16)
                        val by = (head.y - head.radius - 135f).toInt().coerceAtLeast(16)
                        drawImage(
                            image = bubbleBitmap,
                            dstOffset = IntOffset(bx, by),
                            dstSize = IntSize(220, 96)
                        )
                        calloutBitmap?.let { cb ->
                            drawImage(
                                image = cb,
                                dstOffset = IntOffset(bx + 28, by + 16),
                                dstSize = IntSize(164, 58)
                            )
                        }
                    }
                }

                // Draw Cubic Bezier Elastic Arm from Shoulder to Fist
                val curvePts = engine.getElasticArmCurvePoints(16)
                if (curvePts.size > 1) {
                    val armPath = Path().apply {
                        moveTo(curvePts.first().x, curvePts.first().y)
                        curvePts.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
                    }
                    drawPath(
                        path = armPath,
                        color = Color(selectedWeapon.colorHex),
                        style = Stroke(width = 26f, cap = StrokeCap.Round)
                    )
                }

                // Draw Extracted Weapon Sprite at fistPos
                if (weaponIconBitmap != null) {
                    drawImage(
                        image = weaponIconBitmap,
                        dstOffset = IntOffset((engine.fistPos.x - 54f).toInt(), (engine.fistPos.y - 54f).toInt()),
                        dstSize = IntSize(108, 108)
                    )
                } else {
                    drawCircle(
                        color = Color(selectedWeapon.colorHex),
                        radius = 38f,
                        center = Offset(engine.fistPos.x, engine.fistPos.y)
                    )
                }

                // Draw Flying Particles & Knocked-Out Teeth
                engine.particles.forEach { p ->
                    drawCircle(
                        color = Color(p.colorHex).copy(alpha = p.life.coerceIn(0f, 1f)),
                        radius = if (p.isTooth) 9f else 6f,
                        center = Offset(p.x, p.y)
                    )
                }
            }

            // Overlay Helper Label
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "💬 Bubble: \"$bubbleTitle\" • Teeth KO: ${engine.teethKnockedOut}/6",
                    color = TextLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap anywhere on the arena to launch Elastic ${selectedWeapon.displayName}!",
                    color = AccentCyan,
                    fontSize = 11.sp
                )
            }

            if (engine.isRagdollKo) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xEE18101C))
                        .border(1.dp, SecondaryGold, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏆 STAGE CLEAR!", color = SecondaryGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Button(
                        onClick = onWatchRewarded2x,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                    ) {
                        Text("🎬 2x Test Ad (+250🪙)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onNextStage,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
                    ) {
                        Text("Next Stage ➔", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick 10-Weapon Selector Strip with Extracted Weapon Sprites
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PunchWeaponType.values().forEach { w ->
                val active = w == selectedWeapon
                val wBmp = rememberSpriteBitmap(w.iconSprite)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) PrimaryRose else BgCard)
                        .border(1.dp, Color(w.colorHex), RoundedCornerShape(10.dp))
                        .clickable { onSelectWeapon(w) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (wBmp != null) {
                        Image(
                            bitmap = wBmp,
                            contentDescription = w.displayName,
                            modifier = Modifier.size(34.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column {
                        Text(w.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${w.forceMultiplier}x Force", color = SecondaryGold, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MechSpiderScreen(
    tick: Long,
    engine: NextAiPunchPhysicsEngine,
    selectedWeapon: PunchWeaponType,
    onStrikeSpider: (Float, Float) -> Unit,
    onResetSpider: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BgCard)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("🤖 Mode 2: 6-Leg IK Mech-Spider Takedown", color = TextLight, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(
                    "Active Legs: ${engine.spiderLegs.count { !it.isSevered }}/6 • Core HP: ${engine.spiderCoreHp.toInt()}/${engine.spiderMaxHp.toInt()}",
                    color = AccentCyan,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onResetSpider,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
            ) {
                Text("↻ Respawn Spider", fontSize = 11.sp)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF060A12))
                .border(1.dp, AccentCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedWeapon, tick) {
                        detectTapGestures { offset ->
                            engine.arenaWidth = size.width.toFloat()
                            engine.arenaHeight = size.height.toFloat()
                            onStrikeSpider(offset.x, offset.y)
                        }
                    }
            ) {
                engine.arenaWidth = size.width
                engine.arenaHeight = size.height

                // Draw 6 IK Spider Legs (Hip -> Knee -> Foot)
                engine.spiderLegs.forEach { leg ->
                    val legColor = if (leg.isSevered) Color(0xFF475569) else AccentCyan
                    drawLine(
                        color = legColor,
                        start = Offset(leg.hipX, leg.hipY),
                        end = Offset(leg.kneeX, leg.kneeY),
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = if (leg.isSevered) Color(0xFF334155) else PrimaryRose,
                        start = Offset(leg.kneeX, leg.kneeY),
                        end = Offset(leg.footX, leg.footY),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = SecondaryGold, radius = 10f, center = Offset(leg.kneeX, leg.kneeY))
                }

                // Draw Spider Chassis Core
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = 56f,
                    center = Offset(engine.spiderCoreX, engine.spiderCoreY)
                )
                drawCircle(
                    color = if (engine.spiderCoreHp > 0f) PrimaryRose else AccentGreen,
                    radius = 26f,
                    center = Offset(engine.spiderCoreX, engine.spiderCoreY)
                )

                // Draw Elastic Weapon Strike Line
                drawLine(
                    color = Color(selectedWeapon.colorHex),
                    start = Offset(engine.shoulderPos.x, engine.shoulderPos.y),
                    end = Offset(engine.fistPos.x, engine.fistPos.y),
                    strokeWidth = 18f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color(selectedWeapon.colorHex),
                    radius = 32f,
                    center = Offset(engine.fistPos.x, engine.fistPos.y)
                )
            }
        }
    }
}

@Composable
private fun PuzzleFillScreen(
    tick: Long,
    engine: NextAiPunchPhysicsEngine,
    isHoldingFill: Boolean,
    onToggleFill: (Boolean) -> Unit,
    onResetPuzzle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BgCard)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("🧩 Mode 3: PuzzleFill Energy Conduits (ShapeFiller)", color = TextLight, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(
                    "Gate Angle: ${engine.puzzleGateAngle.toInt()}° (Avoid 160°..200° Red Zone!) • Overloads: ${engine.puzzleOverloadCount}",
                    color = if (engine.puzzleGateAngle in 160f..200f) PrimaryRose else AccentGreen,
                    fontSize = 12.sp
                )
            }
            Button(onClick = onResetPuzzle, colors = ButtonDefaults.buttonColors(containerColor = BgDark)) {
                Text("↻ Reset", fontSize = 11.sp)
            }
        }

        engine.puzzleSegments.forEach { seg ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCard)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(seg.label, color = TextLight, fontWeight = FontWeight.Bold)
                    Text("${(seg.fillProgress * 100).toInt()}%", color = SecondaryGold, fontWeight = FontWeight.ExtraBold)
                }
                LinearProgressIndicator(
                    progress = seg.fillProgress,
                    modifier = Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)),
                    color = AccentCyan,
                    trackColor = Color(0xFF0F172A)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { onToggleFill(!isHoldingFill) },
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isHoldingFill) AccentGreen else PrimaryRose)
            ) {
                Text(
                    if (isHoldingFill) "⚡ INJECTING ENERGY (TAP TO PAUSE)" else "⚡ START ENERGY FILL",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun WeaponsArmoryScreen(
    persisted: PlayerPersistedState,
    selectedWeapon: PunchWeaponType,
    selectedSkin: CharacterSkinType,
    onEquipWeapon: (PunchWeaponType) -> Unit,
    onEquipSkin: (CharacterSkinType) -> Unit,
    onUpdateBubbleTitle: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCard)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("💬 Custom Speech Bubble (NameBubble / TitleSelection)", color = SecondaryGold, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PUNCH ME!", "BOSS TARGET", "CYBER BOT", "NEXTAI VIP").forEach { preset ->
                        Button(
                            onClick = { onUpdateBubbleTitle(preset) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (persisted.customBubbleTitle == preset) PrimaryRose else BgDark
                            )
                        ) {
                            Text(preset, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("🥊 10 Reconstructed Weapons (PunchType Enum)", color = TextLight, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
        items(PunchWeaponType.values().toList()) { w ->
            val renderBmp = rememberSpriteBitmap(w.renderSprite)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCard)
                    .border(1.dp, if (w == selectedWeapon) PrimaryRose else Color.Transparent, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (renderBmp != null) {
                        Image(
                            bitmap = renderBmp,
                            contentDescription = w.displayName,
                            modifier = Modifier.size(56.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column {
                        Text("#${w.id} • ${w.displayName} (${w.code})", color = TextLight, fontWeight = FontWeight.Bold)
                        Text("${w.controllerName} • ${w.forceMultiplier}x Force • ${w.specialEffect}", color = TextMuted, fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = { onEquipWeapon(w) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (w == selectedWeapon) AccentGreen else PrimaryRose
                    )
                ) {
                    Text(if (w == selectedWeapon) "EQUIPPED" else "EQUIP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text("🎭 10 Reconstructed Character Skins (SkinType Enum)", color = TextLight, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
        items(CharacterSkinType.values().toList()) { s ->
            val skinBmp = rememberSpriteBitmap(s.bodySprite)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCard)
                    .border(1.dp, if (s == selectedSkin) SecondaryGold else Color.Transparent, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (skinBmp != null) {
                        Image(
                            bitmap = skinBmp,
                            contentDescription = s.displayName,
                            modifier = Modifier.size(56.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(s.primaryColorHex))
                        )
                    }
                    Column {
                        Text("#${s.id} • ${s.displayName} (${s.code})", color = TextLight, fontWeight = FontWeight.Bold)
                        Text("Unlock Lvl ${s.unlockLevel} • ${s.accessoryDesc}", color = TextMuted, fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = { onEquipSkin(s) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (s == selectedSkin) AccentGreen else SecondaryGold
                    )
                ) {
                    Text(
                        if (s == selectedSkin) "ACTIVE" else "WEAR",
                        color = if (s == selectedSkin) Color.White else Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PaywallAndInspectorScreen(
    persisted: PlayerPersistedState,
    backendStatus: String,
    telemetryLog: List<String>,
    onSimulatePurchase: (String) -> Unit,
    onRefreshBackend: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("🛒 NextAI VIP Store & In-App Purchases (2 SKUs)", color = TextLight, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
        items(NextAiCatalogRepository.iapProducts) { prod ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCard)
                    .border(1.dp, PrimaryRose.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${prod.skuId} ($${prod.priceUsd})", color = SecondaryGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(prod.rewardDescription, color = TextLight, fontSize = 12.sp)
                    Text("Trigger: ${prod.triggerStrategy}", color = TextMuted, fontSize = 11.sp)
                }
                Button(
                    onClick = { onSimulatePurchase(prod.skuId) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
                ) {
                    Text("Buy $${prod.priceUsd}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCard)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔑 Sanitized Test Ad Keys & Backend Status", color = AccentCyan, fontWeight = FontWeight.ExtraBold)
                    Button(onClick = onRefreshBackend, colors = ButtonDefaults.buttonColors(containerColor = BgDark)) {
                        Text("Ping :4680", fontSize = 11.sp)
                    }
                }
                Text("Package: global.nextai.punchgame", color = TextLight, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Text("Backend: $backendStatus", color = AccentGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Text("AdMob App ID: ${AdMediationBridge.ADMOB_TEST_APP_ID}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("Banner Test ID: ${AdMediationBridge.ADMOB_TEST_BANNER_ID}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("Interstitial Test ID: ${AdMediationBridge.ADMOB_TEST_INTERSTITIAL_ID}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("Rewarded Test ID: ${AdMediationBridge.ADMOB_TEST_REWARDED_ID}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF080C14))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("📡 Live Telemetry & Audit Stream", color = SecondaryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                telemetryLog.forEach { line ->
                    Text(line, color = AccentCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

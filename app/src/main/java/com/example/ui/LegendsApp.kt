package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.GameMode
import com.example.ui.components.ResourceHudBar
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.BattlePrepScreen
import com.example.ui.screens.BattleResultScreen
import com.example.ui.screens.CampaignStagesScreen
import com.example.ui.screens.CardDetailScreen
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.DeckBuilderScreen
import com.example.ui.screens.EncyclopediaScreen
import com.example.ui.screens.LiveBattleScreen
import com.example.ui.screens.LoreCodexScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.ProfileAndStatsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.WorkshopsScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.DeepNight
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.SlateSurface
import kotlinx.coroutines.delay

object Routes {
    const val MENU = "menu"
    const val WORLD = "world"
    const val STAGES = "stages"
    const val MODES = "modes"
    const val COLLECTION = "collection"
    const val CARD_DETAIL = "card_detail"
    const val DECK_BUILDER = "deck_builder"
    const val WORKSHOPS = "workshops"
    const val VAULT = "vault"
    const val BATTLE_PREP = "battle_prep"
    const val LIVE_BATTLE = "live_battle"
    const val BATTLE_RESULT = "battle_result"
    const val MISSIONS = "missions"
    const val ACHIEVEMENTS = "achievements"
    const val PROFILE = "profile"
    const val LORE = "lore"
    const val ENCYCLOPEDIA = "encyclopedia"
    const val SETTINGS = "settings"
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val mainTabs = listOf(
    NavTab(Routes.MENU, "الرئيسية", Icons.Filled.Home),
    NavTab(Routes.WORLD, "العالم", Icons.Filled.Map),
    NavTab(Routes.MODES, "الأوضاع", Icons.Filled.Explore),
    NavTab(Routes.COLLECTION, "البطاقات", Icons.Filled.CollectionsBookmark),
    NavTab(Routes.VAULT, "الخزنة", Icons.Filled.CardGiftcard),
)

@Composable
fun LegendsApp(vm: GameViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.MENU

    val profile by vm.profile.collectAsStateWithLifecycle()
    val allCards by vm.allCardsUi.collectAsStateWithLifecycle()
    val ownedCardsMap by vm.ownedCardsMap.collectAsStateWithLifecycle()
    val decks by vm.decks.collectAsStateWithLifecycle()
    val stageProgress by vm.stageProgressMap.collectAsStateWithLifecycle()
    val chests by vm.chests.collectAsStateWithLifecycle()
    val achievements by vm.achievementStates.collectAsStateWithLifecycle()
    val selectedRegionId by vm.selectedRegionId.collectAsStateWithLifecycle()
    val selectedCardId by vm.selectedCardId.collectAsStateWithLifecycle()
    val pendingConfig by vm.pendingBattleConfig.collectAsStateWithLifecycle()
    val battleState by vm.battleState.collectAsStateWithLifecycle()
    val battleResult by vm.battleResult.collectAsStateWithLifecycle()
    val chestOpenResult by vm.chestOpenResult.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val endlessRun by vm.endlessRun.collectAsStateWithLifecycle()
    val survivalStreak by vm.survivalStreak.collectAsStateWithLifecycle()

    val showChrome = currentRoute in setOf(Routes.MENU, Routes.WORLD, Routes.MODES, Routes.COLLECTION, Routes.VAULT)
    val showTopHud = currentRoute in setOf(Routes.WORLD, Routes.MODES, Routes.COLLECTION, Routes.VAULT)

    DisposableEffect(Unit) {
        vm.audio.startMusic(battleMode = false)
        onDispose { vm.audio.stopMusic() }
    }

    // Automatically jump to BattleResultScreen when battle ends
    LaunchedEffect(battleResult) {
        if (battleResult != null && currentRoute == Routes.LIVE_BATTLE) {
            navController.navigate(Routes.BATTLE_RESULT) {
                popUpTo(Routes.LIVE_BATTLE) { inclusive = true }
            }
        }
    }

    // Auto-clear toast messages
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            vm.clearToast()
        }
    }

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (showTopHud) {
                ResourceHudBar(
                    profile = profile,
                    onProfileClick = { navController.navigate(Routes.PROFILE) },
                )
            }
        },
        bottomBar = {
            if (showChrome) {
                NavigationBar(
                    containerColor = DeepNight,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    mainTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.MENU) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    vm.audio.playTap()
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ObsidianVoid,
                                selectedTextColor = RelicGold,
                                indicatorColor = RelicGold,
                                unselectedIconColor = MutedMist,
                                unselectedTextColor = MutedMist,
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Routes.MENU) {
                composable(Routes.MENU) {
                    MainMenuScreen(
                        profile = profile,
                        ownedCount = allCards.count { it.owned },
                        chestCount = chests.size,
                        deckPower = vm.activeDeckPower(),
                        onPlayCampaign = { navController.navigate(Routes.WORLD) },
                        onOpenModes = { navController.navigate(Routes.MODES) },
                        onOpenDeckBuilder = { navController.navigate(Routes.DECK_BUILDER) },
                        onOpenWorkshops = { navController.navigate(Routes.WORKSHOPS) },
                        onOpenMissions = { navController.navigate(Routes.MISSIONS) },
                        onOpenAchievements = { navController.navigate(Routes.ACHIEVEMENTS) },
                        onOpenProfile = { navController.navigate(Routes.PROFILE) },
                        onOpenLore = { navController.navigate(Routes.LORE) },
                        onOpenEncyclopedia = { navController.navigate(Routes.ENCYCLOPEDIA) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenVault = { navController.navigate(Routes.VAULT) },
                    )
                }

                composable(Routes.WORLD) {
                    WorldMapScreen(
                        profile = profile,
                        stageProgress = stageProgress,
                        onSelectRegion = { rId ->
                            vm.selectRegion(rId)
                            navController.navigate(Routes.STAGES)
                        },
                    )
                }

                composable(Routes.STAGES) {
                    CampaignStagesScreen(
                        regionId = selectedRegionId,
                        stageProgress = stageProgress,
                        onBack = { navController.popBackStack() },
                        onSelectStage = { stage ->
                            vm.prepareStageBattle(stage)
                            navController.navigate(Routes.BATTLE_PREP)
                        },
                    )
                }

                composable(Routes.MODES) {
                    ModesScreen(
                        profile = profile,
                        endlessRun = endlessRun,
                        survivalStreak = survivalStreak,
                        dailyChallenges = vm.dailyChallenges,
                        onStartCampaign = { navController.navigate(Routes.WORLD) },
                        onStartEndless = { reset -> vm.prepareEndlessBattle(reset); navController.navigate(Routes.BATTLE_PREP) },
                        onStartSurvival = { reset -> vm.prepareSurvivalBattle(reset); navController.navigate(Routes.BATTLE_PREP) },
                        onStartDaily = { dc -> vm.prepareDailyChallenge(dc); navController.navigate(Routes.BATTLE_PREP) },
                        onStartBossRush = { vm.prepareBossRush(); navController.navigate(Routes.BATTLE_PREP) },
                        onStartTower = { vm.prepareTowerBattle(); navController.navigate(Routes.BATTLE_PREP) },
                        onStartTreasureHunt = { tier -> vm.prepareTreasureHunt(tier); navController.navigate(Routes.BATTLE_PREP) },
                        onStartTraining = { diff, elem -> vm.prepareTrainingBattle(diff, elem); navController.navigate(Routes.BATTLE_PREP) },
                    )
                }

                composable(Routes.BATTLE_PREP) {
                    val cfg = pendingConfig
                    if (cfg != null) {
                        BattlePrepScreen(
                            config = cfg,
                            deckCards = vm.getActiveDeckCards(),
                            deckPower = vm.activeDeckPower(),
                            onBack = { navController.popBackStack() },
                            onEditDeck = { navController.navigate(Routes.DECK_BUILDER) },
                            onEnterBattle = {
                                vm.startPendingBattle()
                                navController.navigate(Routes.LIVE_BATTLE)
                            },
                        )
                    }
                }

                composable(Routes.LIVE_BATTLE) {
                    val bs = battleState
                    if (bs != null) {
                        LiveBattleScreen(
                            state = bs,
                            onSelectCard = vm::selectBattleHandCard,
                            onPlayCardToLane = vm::playSelectedCardToLane,
                            onQuickPlayCard = vm::quickPlayCard,
                            onEndTurn = vm::endBattleTurn,
                            onActivateUltimate = vm::triggerUltimate,
                            onDismissPhaseBanner = vm::dismissPhaseBanner,
                            onRetreat = {
                                vm.retreatFromBattle()
                                navController.popBackStack()
                            },
                        )
                    }
                }

                composable(Routes.BATTLE_RESULT) {
                    val res = battleResult
                    if (res != null) {
                        BattleResultScreen(
                            result = res,
                            onContinue = {
                                when (res.config.mode) {
                                    GameMode.ENDLESS_DUNGEON -> if (res.victory) {
                                        vm.prepareEndlessBattle(false)
                                        navController.navigate(Routes.BATTLE_PREP) { popUpTo(Routes.BATTLE_RESULT) { inclusive = true } }
                                    } else navController.popBackStack(Routes.MODES, false)
                                    GameMode.SURVIVAL_ARENA -> if (res.victory) {
                                        vm.prepareSurvivalBattle(false)
                                        navController.navigate(Routes.BATTLE_PREP) { popUpTo(Routes.BATTLE_RESULT) { inclusive = true } }
                                    } else navController.popBackStack(Routes.MODES, false)
                                    else -> navController.popBackStack()
                                }
                            },
                            onOpenVault = {
                                navController.navigate(Routes.VAULT) {
                                    popUpTo(Routes.MENU) { inclusive = false }
                                }
                            },
                            onRematch = {
                                vm.startPendingBattle()
                                navController.navigate(Routes.LIVE_BATTLE) {
                                    popUpTo(Routes.BATTLE_RESULT) { inclusive = true }
                                }
                            },
                            onPickDungeonBuff = vm::applyDungeonBuff,
                        )
                    }
                }

                composable(Routes.COLLECTION) {
                    CollectionScreen(
                        profile = profile,
                        allCards = allCards,
                        onSelectCard = { id ->
                            vm.selectCard(id)
                            navController.navigate(Routes.CARD_DETAIL)
                        },
                        onOpenDeckBuilder = { navController.navigate(Routes.DECK_BUILDER) },
                        onOpenWorkshops = { navController.navigate(Routes.WORKSHOPS) },
                        onClaimMilestone = vm::claimCollectionMilestone,
                    )
                }

                composable(Routes.CARD_DETAIL) {
                    val card = allCards.firstOrNull { it.definition.id == selectedCardId } ?: allCards.firstOrNull()
                    if (card != null) {
                        CardDetailScreen(
                            card = card,
                            profile = profile,
                            onBack = { navController.popBackStack() },
                            onUpgrade = vm::upgradeCard,
                            onEvolve = vm::evolveCard,
                            onCraft = vm::craftCard,
                            onMergeFragments = vm::mergeFragments,
                        )
                    }
                }

                composable(Routes.DECK_BUILDER) {
                    DeckBuilderScreen(
                        profile = profile,
                        decks = decks,
                        ownedCards = allCards,
                        onBack = { navController.popBackStack() },
                        onSaveDeck = vm::saveDeck,
                        onSetActiveDeck = vm::setActiveDeck,
                    )
                }

                composable(Routes.WORKSHOPS) {
                    WorkshopsScreen(
                        profile = profile,
                        allCards = allCards,
                        onBack = { navController.popBackStack() },
                        onUpgrade = vm::upgradeCard,
                        onEvolve = vm::evolveCard,
                        onSelectCard = { id ->
                            vm.selectCard(id)
                            navController.navigate(Routes.CARD_DETAIL)
                        },
                    )
                }

                composable(Routes.VAULT) {
                    VaultScreen(
                        profile = profile,
                        chests = chests,
                        chestOpenResult = chestOpenResult,
                        repository = vm.repository,
                        onOpenChest = vm::openChest,
                        onClearResult = vm::clearChestResult,
                        onBuyChest = vm::buyChest,
                    )
                }

                composable(Routes.MISSIONS) {
                    MissionsScreen(
                        missions = vm.buildMissions(),
                        onBack = { navController.popBackStack() },
                        onClaim = vm::claimMission,
                    )
                }

                composable(Routes.ACHIEVEMENTS) {
                    AchievementsScreen(
                        profile = profile,
                        ownedCards = ownedCardsMap.values.toList(),
                        achievementStates = achievements,
                        repository = vm.repository,
                        onBack = { navController.popBackStack() },
                        onClaim = vm::claimAchievement,
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileAndStatsScreen(
                        profile = profile,
                        ownedCount = allCards.count { it.owned },
                        onBack = { navController.popBackStack() },
                        onSaveName = { vm.updateSettings(playerName = it) },
                        onSelectTitle = { vm.updateSettings(selectedTitle = it) },
                    )
                }

                composable(Routes.LORE) {
                    LoreCodexScreen(profile = profile, onBack = { navController.popBackStack() })
                }

                composable(Routes.ENCYCLOPEDIA) {
                    EncyclopediaScreen(onBack = { navController.popBackStack() })
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        profile = profile,
                        onBack = { navController.popBackStack() },
                        onToggleMusic = { vm.updateSettings(musicEnabled = it) },
                        onToggleSfx = { vm.updateSettings(sfxEnabled = it) },
                        onMusicVolume = { vm.updateSettings(musicVolume = it) },
                        onSfxVolume = { vm.updateSettings(sfxVolume = it) },
                        onToggleFastCombat = { vm.updateSettings(fastCombat = it) },
                        onResetProgress = vm::resetProgress,
                    )
                }
            }

            // Floating Toast Banner
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp, start = 20.dp, end = 20.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SlateSurface.copy(alpha = 0.96f))
                        .border(1.dp, RelicGold, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = AntiqueParchment,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

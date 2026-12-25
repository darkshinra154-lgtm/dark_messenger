package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.i18n.SupportedLanguages
import com.example.i18n.stringsForLanguage
import com.example.ui.ExtendedViewModel
import com.example.ui.MainViewModel
import com.example.ui.screens.ActiveCallOverlay
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BroadcastListsScreen
import com.example.ui.screens.BusinessHubScreen
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChannelDetailScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.CommunitiesScreen
import com.example.ui.screens.ForwardPickerDialog
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.GroupInfoScreen
import com.example.ui.screens.LinkedDevicesScreen
import com.example.ui.screens.NewChatDialog
import com.example.ui.screens.NotificationsHelpScreen
import com.example.ui.screens.ParentalControlsScreen
import com.example.ui.screens.PinLockDialog
import com.example.ui.screens.PlusHubScreen
import com.example.ui.screens.PrivacySecurityHubScreen
import com.example.ui.screens.ProfileAndAccountScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SimpleMessagesListScreen
import com.example.ui.screens.StorageBackupScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.DigitalChatTheme
import com.example.ui.theme.LocalChatColors

private enum class MainTab { CHATS, UPDATES, CALLS, SETTINGS }

private enum class SubScreen {
    NONE,
    COMMUNITIES,
    BROADCASTS,
    GLOBAL_SEARCH,
    AI_ASSISTANT,
    BUSINESS_HUB,
    PLUS_HUB,
    PARENTAL,
    STORAGE_BACKUP,
    PRIVACY_HUB,
    PROFILE_ACCOUNT,
    NOTIF_HELP,
    LINKED_DEVICES
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DigitalChatApplication
        val sharedText = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        } else ""
        setContent {
            val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(app.container.repository))
            val extVm: ExtendedViewModel = viewModel(
                factory = ExtendedViewModel.Factory(app.container.extendedRepository, app.container.preferences)
            )
            DigitalChatApp(vm, extVm, initialSharedText = sharedText)
        }
    }
}

@Composable
private fun DigitalChatApp(
    vm: MainViewModel,
    extVm: ExtendedViewModel,
    initialSharedText: String = ""
) {
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val syncState by vm.syncState.collectAsStateWithLifecycle()
    val chats by vm.chats.collectAsStateWithLifecycle()
    val statuses by vm.statuses.collectAsStateWithLifecycle()
    val channels by vm.channels.collectAsStateWithLifecycle()
    val calls by vm.calls.collectAsStateWithLifecycle()
    val customLists by vm.customLists.collectAsStateWithLifecycle()
    val starredMessages by vm.starredMessages.collectAsStateWithLifecycle()
    val scheduledMessages by vm.scheduledMessages.collectAsStateWithLifecycle()
    val authUi by vm.authUi.collectAsStateWithLifecycle()
    val activeCall by vm.activeCall.collectAsStateWithLifecycle()
    val lockedUnlocked by vm.lockedUnlockedSession.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    // Phase 2 extended states
    val extPrefs by extVm.extPrefs.collectAsStateWithLifecycle()
    val communities by extVm.communities.collectAsStateWithLifecycle()
    val broadcasts by extVm.broadcasts.collectAsStateWithLifecycle()
    val catalog by extVm.catalog.collectAsStateWithLifecycle()
    val quickReplies by extVm.quickReplies.collectAsStateWithLifecycle()
    val labels by extVm.labels.collectAsStateWithLifecycle()
    val devices by extVm.devices.collectAsStateWithLifecycle()
    val stickers by extVm.stickers.collectAsStateWithLifecycle()
    val aiMessages by extVm.aiMessages.collectAsStateWithLifecycle()
    val securityAlerts by extVm.securityAlerts.collectAsStateWithLifecycle()
    val blockedUsers by extVm.blockedUsers.collectAsStateWithLifecycle()
    val templates by extVm.templates.collectAsStateWithLifecycle()
    val recentSearches by extVm.recentSearches.collectAsStateWithLifecycle()
    val aiBusy by extVm.aiBusy.collectAsStateWithLifecycle()

    val resolvedLang = remember(prefs.languageCode) { SupportedLanguages.resolveCode(prefs.languageCode) }
    val strings = remember(resolvedLang) { stringsForLanguage(resolvedLang) }
    val layoutDir = remember(resolvedLang) { SupportedLanguages.layoutDirection(resolvedLang) }
    val isRtl = remember(resolvedLang) { SupportedLanguages.isRtl(resolvedLang) }
    val darkTheme = when (prefs.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    var activeTab by remember { mutableStateOf(MainTab.CHATS) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    var openChatId by remember { mutableStateOf<String?>(null) }
    var openGroupInfoId by remember { mutableStateOf<String?>(null) }
    var openChannel by remember { mutableStateOf<ChannelEntity?>(null) }
    var showStarredScreen by remember { mutableStateOf(false) }
    var showScheduledScreen by remember { mutableStateOf(false) }
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showCustomListDialog by remember { mutableStateOf(false) }
    var forwardMsg by remember { mutableStateOf<MessageEntity?>(null) }
    var backupPreviewJson by remember { mutableStateOf<String?>(null) }
    var pendingSharedText by remember { mutableStateOf(initialSharedText) }

    val snackbarHost = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            snackbarHost.showSnackbar(toastMsg!!)
            vm.clearToast()
        }
    }

    fun copyToClipboard(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("DigitalChat", text))
        vm.showToast(strings.copiedToast)
    }

    val totalUnread = remember(chats) { chats.filter { !it.isArchived && !it.isLocked }.sumOf { it.unreadCount } }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        DigitalChatTheme(
            darkTheme = darkTheme,
            isRtl = isRtl,
            fontScale = prefs.fontScale,
            bubbleThemeIndex = prefs.bubbleThemeIndex,
            wallpaperIndex = prefs.wallpaperIndex
        ) {
            val chatColors = LocalChatColors.current

            if (!prefs.isLoggedIn) {
                AuthScreen(
                    strings = strings,
                    authUi = authUi,
                    serverUrl = prefs.serverUrl,
                    onLogin = vm::loginWithPassport,
                    onRegister = vm::registerWithPassport,
                    onGoogleContinue = { name, mail ->
                        vm.continueOffline(name, mail, name.lowercase().replace(" ", "_"), "", provider = "google")
                        vm.showToast("Google OAuth ready in server/.env")
                    },
                    onOfflineContinue = { name, mail, user, phone ->
                        vm.continueOffline(name, mail, user, phone, provider = "offline")
                    },
                    onEditServerUrl = vm::saveServerUrl
                )
            } else {
                val activeChat = openChatId?.let { id -> chats.find { it.id == id } }
                val activeGroupInfo = openGroupInfoId?.let { id -> chats.find { it.id == id } }
                val activeChannel = openChannel?.let { c -> channels.find { it.id == c.id } ?: c }

                when {
                    activeGroupInfo != null -> GroupInfoScreen(
                        chat = activeGroupInfo,
                        strings = strings,
                        onBack = { openGroupInfoId = null },
                        onUpdateChat = { tr -> vm.updateChat(activeGroupInfo.id, tr) },
                        onCopyInvite = ::copyToClipboard,
                        onCloneGroup = {
                            vm.createChat("${activeGroupInfo.title} (2)", true, activeGroupInfo.description, activeGroupInfo.memberCount) { newId ->
                                openGroupInfoId = null
                                openChatId = newId
                            }
                        }
                    )
                    activeChat != null -> {
                        val msgs by vm.observeMessages(activeChat.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        val threads by extVm.observeThreads(activeChat.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        ChatDetailScreen(
                            chat = activeChat,
                            messages = msgs,
                            strings = strings,
                            onBack = { openChatId = null },
                            onSendMessage = { body, type, extra, replyId, replyPreview, vo, sched ->
                                vm.sendMessage(activeChat.id, body, type, extra, replyId, replyPreview, vo, sched)
                                if (sched > 0L) vm.showToast(strings.scheduledMessages)
                            },
                            onEditMessage = vm::editMessage,
                            onDeleteMessage = vm::deleteMessage,
                            onToggleReaction = vm::toggleReaction,
                            onToggleStar = vm::toggleStar,
                            onTogglePin = vm::togglePinMessage,
                            onToggleKeep = vm::toggleKeepMessage,
                            onTranslate = vm::translateMessage,
                            onVotePoll = vm::votePoll,
                            onRsvpEvent = vm::rsvpEvent,
                            onOpenViewOnce = vm::markViewOnceOpened,
                            onStartCall = { isVid ->
                                vm.startCall(activeChat.title, activeChat.avatarInitials, activeChat.avatarColorIndex, isVid, activeChat.type == "group")
                            },
                            onOpenGroupInfo = { openGroupInfoId = activeChat.id },
                            onUpdateChat = { tr -> vm.updateChat(activeChat.id, tr) },
                            onClearChat = { keepStarred -> vm.clearChat(activeChat.id, keepStarred) },
                            onForwardRequest = { m -> forwardMsg = m },
                            onCopyText = ::copyToClipboard,
                            quickReplies = quickReplies,
                            stickers = stickers,
                            threads = threads,
                            isRtl = isRtl,
                            onCreateThread = { title, initial -> extVm.createThread(activeChat.id, title, initial) },
                            onToggleStickerFavorite = extVm::toggleStickerFavorite,
                            onCreateSticker = extVm::addSticker,
                            onRequestAiSummarize = extVm::summarizeChat,
                            onRequestSmartReplies = extVm::getSmartReplies,
                            onRequestRewrite = extVm::rewriteDraft,
                            onOpenAiAssistant = { openChatId = null; subScreen = SubScreen.AI_ASSISTANT }
                        )
                    }
                    activeChannel != null -> {
                        val posts by vm.observeChannelPosts(activeChannel.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        ChannelDetailScreen(
                            channel = activeChannel,
                            posts = posts,
                            strings = strings,
                            onBack = { openChannel = null },
                            onToggleFollow = { vm.toggleFollowChannel(activeChannel) },
                            onAddPost = { txt -> vm.addChannelPost(activeChannel, txt) },
                            onReactPost = vm::reactChannelPost
                        )
                    }
                    showStarredScreen -> SimpleMessagesListScreen(strings.starredMessages, starredMessages, strings) { showStarredScreen = false }
                    showScheduledScreen -> SimpleMessagesListScreen(strings.scheduledMessages, scheduledMessages, strings) { showScheduledScreen = false }
                    subScreen == SubScreen.COMMUNITIES -> CommunitiesScreen(
                        communities = communities,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onCreateCommunity = extVm::createCommunity,
                        onCopyInvite = ::copyToClipboard,
                        onOpenAnnouncementChat = { name ->
                            val target = chats.find { it.title.contains(name, true) } ?: chats.firstOrNull { it.type == "group" }
                            if (target != null) {
                                subScreen = SubScreen.NONE
                                openChatId = target.id
                            } else {
                                vm.showToast(name)
                            }
                        }
                    )
                    subScreen == SubScreen.BROADCASTS -> BroadcastListsScreen(
                        broadcasts = broadcasts,
                        chats = chats,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onCreateBroadcast = extVm::createBroadcast,
                        onSendBroadcast = { list, msg, targetIds ->
                            targetIds.forEach { cid -> vm.sendMessage(cid, msg) }
                            extVm.markBroadcastSent(list, msg)
                            vm.showToast(if (isRtl) "تم إرسال الرسالة الجماعية لـ ${targetIds.size} محادثة" else "Broadcast sent to ${targetIds.size} chats")
                        }
                    )
                    subScreen == SubScreen.GLOBAL_SEARCH -> GlobalSearchScreen(
                        chats = chats,
                        channels = channels,
                        catalog = catalog,
                        starredMessages = starredMessages,
                        recentSearches = recentSearches,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onAddRecent = extVm::addRecentSearch,
                        onClearRecents = extVm::clearRecentSearches,
                        onOpenChat = { c -> subScreen = SubScreen.NONE; openChatId = c.id },
                        onOpenChannel = { ch -> subScreen = SubScreen.NONE; openChannel = ch },
                        onOpenBusiness = { subScreen = SubScreen.BUSINESS_HUB }
                    )
                    subScreen == SubScreen.AI_ASSISTANT -> AiAssistantScreen(
                        messages = aiMessages,
                        isBusy = aiBusy,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onSendPrompt = extVm::askGemini,
                        onClearHistory = extVm::clearAiHistory
                    )
                    subScreen == SubScreen.BUSINESS_HUB -> BusinessHubScreen(
                        extPrefs = extPrefs,
                        catalog = catalog,
                        quickReplies = quickReplies,
                        labels = labels,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onUpdatePrefs = extVm::updateExtPrefs,
                        onAddCatalogItem = extVm::addCatalogItem,
                        onUpdateCart = extVm::updateCartQty,
                        onAddQuickReply = extVm::addQuickReply,
                        onAddLabel = extVm::addLabel,
                        onSendOrderSummary = { summary ->
                            chats.firstOrNull()?.let { c ->
                                vm.sendMessage(c.id, summary)
                                subScreen = SubScreen.NONE
                                openChatId = c.id
                            }
                        }
                    )
                    subScreen == SubScreen.PLUS_HUB -> PlusHubScreen(
                        extPrefs = extPrefs,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onUpdatePrefs = extVm::updateExtPrefs
                    )
                    subScreen == SubScreen.PARENTAL -> ParentalControlsScreen(
                        extPrefs = extPrefs,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onUpdatePrefs = extVm::updateExtPrefs
                    )
                    subScreen == SubScreen.STORAGE_BACKUP -> StorageBackupScreen(
                        extPrefs = extPrefs,
                        chatsCount = chats.size,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onUpdatePrefs = extVm::updateExtPrefs,
                        onExportBackup = {
                            vm.exportBackup { json ->
                                backupPreviewJson = json
                                vm.showToast(strings.backupExportedToast)
                            }
                        },
                        onToast = vm::showToast
                    )
                    subScreen == SubScreen.PRIVACY_HUB -> PrivacySecurityHubScreen(
                        privacy = prefs.privacy,
                        extPrefs = extPrefs,
                        blockedUsers = blockedUsers,
                        userHandle = prefs.user.username,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onUpdatePrivacy = vm::updatePrivacy,
                        onUpdateExtPrefs = extVm::updateExtPrefs,
                        onBlockUser = extVm::blockUser,
                        onUnblockUser = extVm::unblockUser,
                        onToast = vm::showToast
                    )
                    subScreen == SubScreen.PROFILE_ACCOUNT -> ProfileAndAccountScreen(
                        user = prefs.user,
                        extPrefs = extPrefs,
                        securityAlerts = securityAlerts,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onSaveProfile = vm::updateProfile,
                        onUpdateExtPrefs = extVm::updateExtPrefs,
                        onCopyText = ::copyToClipboard,
                        onDeleteAccount = { subScreen = SubScreen.NONE; vm.signOut() },
                        onToast = vm::showToast
                    )
                    subScreen == SubScreen.NOTIF_HELP -> NotificationsHelpScreen(
                        extPrefs = extPrefs,
                        templates = templates,
                        serverUrl = prefs.serverUrl,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onUpdatePrefs = extVm::updateExtPrefs,
                        onAddTemplate = extVm::addTemplate,
                        onDeleteTemplate = extVm::deleteTemplate,
                        onToast = vm::showToast
                    )
                    subScreen == SubScreen.LINKED_DEVICES -> LinkedDevicesScreen(
                        devices = devices,
                        isRtl = isRtl,
                        onBack = { subScreen = SubScreen.NONE },
                        onLinkDevice = extVm::linkDevice,
                        onRemoveDevice = extVm::removeDevice,
                        onLogoutAll = extVm::logoutAllDevices
                    )
                    else -> {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            snackbarHost = { SnackbarHost(snackbarHost) },
                            bottomBar = {
                                NavigationBar(containerColor = chatColors.navBarBg, tonalElevation = 2.dp) {
                                    NavigationBarItem(
                                        selected = activeTab == MainTab.CHATS,
                                        onClick = { activeTab = MainTab.CHATS },
                                        icon = {
                                            BadgedBox(badge = {
                                                if (totalUnread > 0) {
                                                    Badge(containerColor = chatColors.primaryAccent, contentColor = chatColors.badgeText) {
                                                        Text(totalUnread.toString())
                                                    }
                                                }
                                            }) {
                                                Icon(
                                                    if (activeTab == MainTab.CHATS) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                                    contentDescription = strings.tabChats
                                                )
                                            }
                                        },
                                        label = { Text(strings.tabChats, fontWeight = if (activeTab == MainTab.CHATS) FontWeight.Bold else FontWeight.Normal) },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = chatColors.chipSelectedBg,
                                            selectedIconColor = chatColors.primaryAccent,
                                            selectedTextColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("nav_tab_chats")
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == MainTab.UPDATES,
                                        onClick = { activeTab = MainTab.UPDATES },
                                        icon = {
                                            Icon(
                                                if (activeTab == MainTab.UPDATES) Icons.Rounded.Explore else Icons.Outlined.Explore,
                                                contentDescription = strings.tabUpdates
                                            )
                                        },
                                        label = { Text(strings.tabUpdates, fontWeight = if (activeTab == MainTab.UPDATES) FontWeight.Bold else FontWeight.Normal) },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = chatColors.chipSelectedBg,
                                            selectedIconColor = chatColors.primaryAccent,
                                            selectedTextColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("nav_tab_updates")
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == MainTab.CALLS,
                                        onClick = { activeTab = MainTab.CALLS },
                                        icon = {
                                            Icon(
                                                if (activeTab == MainTab.CALLS) Icons.Rounded.Call else Icons.Outlined.Call,
                                                contentDescription = strings.tabCalls
                                            )
                                        },
                                        label = { Text(strings.tabCalls, fontWeight = if (activeTab == MainTab.CALLS) FontWeight.Bold else FontWeight.Normal) },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = chatColors.chipSelectedBg,
                                            selectedIconColor = chatColors.primaryAccent,
                                            selectedTextColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("nav_tab_calls")
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == MainTab.SETTINGS,
                                        onClick = { activeTab = MainTab.SETTINGS },
                                        icon = {
                                            Icon(
                                                if (activeTab == MainTab.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                                                contentDescription = strings.tabSettings
                                            )
                                        },
                                        label = { Text(strings.tabSettings, fontWeight = if (activeTab == MainTab.SETTINGS) FontWeight.Bold else FontWeight.Normal) },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = chatColors.chipSelectedBg,
                                            selectedIconColor = chatColors.primaryAccent,
                                            selectedTextColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.testTag("nav_tab_settings")
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                            ) {
                                when (activeTab) {
                                    MainTab.CHATS -> ChatsListScreen(
                                        strings = strings,
                                        chats = chats,
                                        customLists = customLists,
                                        syncState = syncState,
                                        lockedUnlocked = lockedUnlocked,
                                        onOpenChat = { c ->
                                            vm.updateChat(c.id) { it.copy(unreadCount = 0, hasMention = false) }
                                            openChatId = c.id
                                        },
                                        onNewChatClick = { showNewChatDialog = true },
                                        onSyncClick = { vm.triggerSyncNow(); vm.showToast(strings.savedLocallyToast) },
                                        onOpenStarred = { showStarredScreen = true },
                                        onOpenScheduled = { showScheduledScreen = true },
                                        onOpenSettings = { activeTab = MainTab.SETTINGS },
                                        onRequestUnlockLocked = { showPinDialog = true },
                                        onAddCustomList = { showCustomListDialog = true },
                                        onCameraClick = { activeTab = MainTab.UPDATES },
                                        onOpenGlobalSearch = { subScreen = SubScreen.GLOBAL_SEARCH },
                                        onOpenCommunities = { subScreen = SubScreen.COMMUNITIES },
                                        onOpenBroadcasts = { subScreen = SubScreen.BROADCASTS },
                                        onOpenAiAssistant = { subScreen = SubScreen.AI_ASSISTANT },
                                        onOpenBusinessHub = { subScreen = SubScreen.BUSINESS_HUB },
                                        onOpenPlusHub = { subScreen = SubScreen.PLUS_HUB },
                                        onOpenParental = { subScreen = SubScreen.PARENTAL },
                                        isRtl = isRtl
                                    )
                                    MainTab.UPDATES -> UpdatesScreen(
                                        strings = strings,
                                        statuses = statuses,
                                        channels = channels,
                                        onPostStatus = { text, color, isGroup -> vm.postStatus(text, color, isGroup) },
                                        onLikeStatus = vm::toggleStatusLike,
                                        onViewStatus = vm::markStatusViewed,
                                        onToggleFollowChannel = vm::toggleFollowChannel,
                                        onToggleMuteChannel = vm::toggleMuteChannel,
                                        onCreateChannel = vm::createChannel,
                                        onOpenChannel = { ch -> openChannel = ch }
                                    )
                                    MainTab.CALLS -> CallsScreen(
                                        strings = strings,
                                        calls = calls,
                                        onStartCall = vm::startCall,
                                        onCopyLink = ::copyToClipboard,
                                        isRtl = isRtl
                                    )
                                    MainTab.SETTINGS -> SettingsScreen(
                                        strings = strings,
                                        prefs = prefs,
                                        syncState = syncState,
                                        onSaveServerUrl = vm::saveServerUrl,
                                        onSyncNow = vm::triggerSyncNow,
                                        onSetLanguage = vm::setLanguageCode,
                                        onSetThemeMode = vm::setThemeMode,
                                        onSetFontScale = vm::setFontScale,
                                        onSetWallpaper = vm::setWallpaper,
                                        onSetBubbleTheme = vm::setBubbleTheme,
                                        onUpdatePrivacy = vm::updatePrivacy,
                                        onExportBackup = {
                                            vm.exportBackup { json ->
                                                backupPreviewJson = json
                                                vm.showToast(strings.backupExportedToast)
                                            }
                                        },
                                        onOpenStarred = { showStarredScreen = true },
                                        onOpenScheduled = { showScheduledScreen = true },
                                        onSignOut = vm::signOut,
                                        onOpenProfileAccount = { subScreen = SubScreen.PROFILE_ACCOUNT },
                                        onOpenPrivacyHub = { subScreen = SubScreen.PRIVACY_HUB },
                                        onOpenStorageBackup = { subScreen = SubScreen.STORAGE_BACKUP },
                                        onOpenNotifHelp = { subScreen = SubScreen.NOTIF_HELP },
                                        onOpenLinkedDevices = { subScreen = SubScreen.LINKED_DEVICES },
                                        onOpenCommunities = { subScreen = SubScreen.COMMUNITIES },
                                        onOpenBroadcasts = { subScreen = SubScreen.BROADCASTS },
                                        onOpenBusinessHub = { subScreen = SubScreen.BUSINESS_HUB },
                                        onOpenPlusHub = { subScreen = SubScreen.PLUS_HUB },
                                        onOpenParental = { subScreen = SubScreen.PARENTAL },
                                        onOpenAiAssistant = { subScreen = SubScreen.AI_ASSISTANT },
                                        isRtl = isRtl
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Overlays & Dialogs
            activeCall?.let { call ->
                ActiveCallOverlay(call = call, strings = strings, onUpdate = vm::updateActiveCall, onEnd = vm::endActiveCall)
            }

            if (pendingSharedText.isNotBlank() && prefs.isLoggedIn) {
                AlertDialog(
                    onDismissRequest = { pendingSharedText = "" },
                    title = { Text(if (isRtl) "مشاركة إلى ديجيتال شات" else "Share to Digital Chat") },
                    text = { Text(pendingSharedText) },
                    confirmButton = {
                        TextButton(onClick = {
                            chats.firstOrNull()?.let { c ->
                                vm.sendMessage(c.id, pendingSharedText)
                                openChatId = c.id
                            }
                            pendingSharedText = ""
                        }) { Text(strings.send) }
                    },
                    dismissButton = { TextButton(onClick = { pendingSharedText = "" }) { Text(strings.cancel) } }
                )
            }

            if (showNewChatDialog) {
                NewChatDialog(strings, onDismiss = { showNewChatDialog = false }) { title, isGroup, desc ->
                    vm.createChat(title, isGroup, desc) { newId ->
                        showNewChatDialog = false
                        openChatId = newId
                    }
                }
            }

            if (showPinDialog) {
                PinLockDialog(strings, onDismiss = { showPinDialog = false }) {
                    vm.unlockLockedChatsSession()
                    showPinDialog = false
                }
            }

            if (showCustomListDialog) {
                var listName by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showCustomListDialog = false },
                    title = { Text(strings.customList) },
                    text = {
                        OutlinedTextField(value = listName, onValueChange = { listName = it }, label = { Text(strings.displayNameLabel) }, singleLine = true)
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (listName.isNotBlank()) {
                                vm.createCustomList(listName)
                                showCustomListDialog = false
                            }
                        }) { Text(strings.create) }
                    },
                    dismissButton = { TextButton(onClick = { showCustomListDialog = false }) { Text(strings.cancel) } }
                )
            }

            forwardMsg?.let { m ->
                ForwardPickerDialog(chats, strings, onDismiss = { forwardMsg = null }) { targetChat ->
                    vm.sendMessage(targetChat.id, m.body, m.type, m.extraData, isForwarded = true)
                    forwardMsg = null
                    vm.showToast(strings.forward)
                }
            }

            backupPreviewJson?.let { json ->
                AlertDialog(
                    onDismissRequest = { backupPreviewJson = null },
                    title = { Text(strings.exportBackupJson) },
                    text = { Text(json, style = MaterialTheme.typography.labelSmall) },
                    confirmButton = {
                        TextButton(onClick = { copyToClipboard(json); backupPreviewJson = null }) { Text(strings.copy) }
                    },
                    dismissButton = { TextButton(onClick = { backupPreviewJson = null }) { Text(strings.close) } }
                )
            }
        }
    }
}

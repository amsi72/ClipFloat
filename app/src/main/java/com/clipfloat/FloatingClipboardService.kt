package com.clipfloat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.service.quicksettings.TileService
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class FloatingClipboardService : Service(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private lateinit var lifecycleRegistry: LifecycleRegistry
    private lateinit var savedStateRegistryController: SavedStateRegistryController
    private lateinit var windowManager: WindowManager
    private lateinit var clipboardManager: ClipboardManager
    private val store = ViewModelStore()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var overlayView: ComposeView? = null
    private var dismissZoneView: ComposeView? = null
    private lateinit var windowParams: WindowManager.LayoutParams

    private val itemsState = mutableStateOf<List<ClipItem>>(emptyList())
    private val copiedItemIdState = mutableStateOf<String?>(null)
    private val pixCopiedState = mutableStateOf(false)
    private val statusBannerState = mutableStateOf<String?>(null)
    private val minimizedState = mutableStateOf(false)
    private val isMaximizedState = mutableStateOf(false)
    private val isOverDismissZoneState = mutableStateOf(false)
    private val transparencyState = mutableFloatStateOf(0f)

    // Per-note lock state (app opens freely without authentication)
    private val securitySettingsState = mutableStateOf(SecuritySettings())
    private val biometricAvailableState = mutableStateOf(false)
    private val unlockedItemIdsState = mutableStateOf<Set<String>>(emptySet())
    private val pendingUnlockItemIdState = mutableStateOf<String?>(null)
    private val unlockErrorState = mutableStateOf<String?>(null)

    // Integrated simple TXT file editor state
    private val localTxtFilesState = mutableStateOf<List<LocalTxtFile>>(emptyList())
    private val txtFileNameState = mutableStateOf("nota.txt")
    private val txtContentState = mutableStateOf("")
    private val txtExternalUriState = mutableStateOf<Uri?>(null)
    private val txtIsDirtyState = mutableStateOf(false)
    private val txtFeedbackState = mutableStateOf<String?>(null)
    private val txtCopiedState = mutableStateOf(false)

    private val availableUpdateState = mutableStateOf<UpdateInfo?>(null)
    private val checkingUpdateState = mutableStateOf(false)
    private val downloadingUpdateState = mutableStateOf(false)
    private val installingUpdateState = mutableStateOf(false)
    private val downloadProgressState = mutableIntStateOf(0)
    private val updateFeedbackState = mutableStateOf<String?>(null)
    private val autoUpdateEnabledState = mutableStateOf(true)
    private val themeState = mutableStateOf(ClipboardThemeRepository.presets.first().config)
    private val languageState = mutableStateOf(AppLanguage.PT)

    private var isTextInputActive = false
    private var lastSelfCopiedText: String? = null
    private var lastSelfCopiedAtMs = 0L
    private var copyFeedbackJob: Job? = null
    private var pixCopyResetJob: Job? = null
    private var txtCopyResetJob: Job? = null
    private var txtFeedbackResetJob: Job? = null
    private var bannerResetJob: Job? = null
    private var captureJob: Job? = null
    private var overlayVisibilityRestoreJob: Job? = null

    private var savedWidth = 0
    private var savedHeight = 0
    private var preMaximizeX = 0
    private var preMaximizeY = 0
    private var preMaximizeWidth = 0
    private var preMaximizeHeight = 0

    private val primaryClipChangedListener = ClipboardManager.OnPrimaryClipChangedListener {
        readPrimaryClipText()?.let { clipText ->
            val now = System.currentTimeMillis()
            if (clipText == lastSelfCopiedText && (now - lastSelfCopiedAtMs) < 1200L) {
                return@OnPrimaryClipChangedListener
            }
            addItemInternal(text = clipText, pinned = false, locked = false, showCapturedBanner = false)
        }
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
        clipboardManager = getSystemService(ClipboardManager::class.java)
        lifecycleRegistry = LifecycleRegistry(this)
        savedStateRegistryController = SavedStateRegistryController.create(this)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        itemsState.value = ClipboardRepository.loadItems(this)
        localTxtFilesState.value = TxtFileRepository.listLocalFiles(this)
        transparencyState.floatValue = ClipboardThemeRepository.loadTransparency(this)
        themeState.value = ClipboardThemeRepository.loadTheme(this)
        autoUpdateEnabledState.value = UpdateChecker.isAutoCheckEnabled(this)
        languageState.value = AppLocalization.loadLanguage(this)

        securitySettingsState.value = SecurityManager.loadSettings(this)
        biometricAvailableState.value = SecurityManager.isBiometricAvailable(this)
        unlockedItemIdsState.value = emptySet()

        runCatching {
            clipboardManager.addPrimaryClipChangedListener(primaryClipChangedListener)
        }

        createNotificationChannel()
        if (runCatching { startForegroundNotification() }.isFailure) {
            stopSelf()
            return
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        showOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (overlayView == null) {
            showOverlay()
        } else if (minimizedState.value) {
            restoreWindow()
        } else {
            captureClipboardWithTemporaryFocus(showEmptyFeedback = false)
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val view = overlayView ?: return
        if (!::windowParams.isInitialized) return
        if (isMaximizedState.value && !minimizedState.value) {
            windowParams.x = 0
            windowParams.y = 0
            windowParams.width = screenWidth()
            windowParams.height = screenHeight()
        } else {
            windowParams.width = min(windowParams.width, screenWidth())
            windowParams.height = min(windowParams.height, screenHeight())
            clampWindow()
        }
        safeUpdateViewLayout(view)
    }

    override fun onDestroy() {
        runCatching {
            clipboardManager.removePrimaryClipChangedListener(primaryClipChangedListener)
        }
        serviceScope.cancel()
        hideDismissZone()
        overlayView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
            view.disposeComposition()
        }
        overlayView = null
        if (this::lifecycleRegistry.isInitialized) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
        store.clear()
        setRunning(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun showOverlay() {
        if (overlayView != null) return
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        val screenWidth = screenWidth()
        val screenHeight = screenHeight()
        val minWidth = dp(220)
        val minHeight = dp(260)
        val width = min(dp(340), max(minWidth, screenWidth - dp(24)))
        val height = min(dp(480), max(minHeight, screenHeight - dp(80)))

        windowParams = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = max(0, screenWidth - width - dp(12))
            y = max(dp(40), (screenHeight - height) / 3)
            alpha = 1f
            title = "ClipFloat"
            @Suppress("DEPRECATION")
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER
            }
        }

        val view = ComposeView(this).apply {
            isFocusable = true
            isFocusableInTouchMode = true
            setViewTreeLifecycleOwner(this@FloatingClipboardService)
            setViewTreeViewModelStoreOwner(this@FloatingClipboardService)
            setViewTreeSavedStateRegistryOwner(this@FloatingClipboardService)
            setContent {
                ClipFloatTheme {
                    val service = this@FloatingClipboardService
                    val scope = rememberCoroutineScope()
                    val items by itemsState
                    val copiedItemId by copiedItemIdState
                    val pixCopied by pixCopiedState
                    val statusBanner by statusBannerState
                    val minimized by minimizedState
                    val isMaximized by isMaximizedState
                    val transparency by transparencyState
                    val securitySettings by securitySettingsState
                    val biometricAvailable by biometricAvailableState
                    val unlockedItemIds by unlockedItemIdsState
                    val pendingUnlockItemId by pendingUnlockItemIdState
                    val unlockError by unlockErrorState
                    val localTxtFiles by localTxtFilesState
                    val txtFileName by txtFileNameState
                    val txtContent by txtContentState
                    val txtExternalUri by txtExternalUriState
                    val txtIsDirty by txtIsDirtyState
                    val txtFeedback by txtFeedbackState
                    val txtCopied by txtCopiedState
                    val availableUpdate by availableUpdateState
                    val checkingUpdate by checkingUpdateState
                    val downloadingUpdate by downloadingUpdateState
                    val installingUpdate by installingUpdateState
                    val downloadProgress by downloadProgressState
                    val updateFeedback by updateFeedbackState
                    val autoUpdateEnabled by autoUpdateEnabledState
                    val themeConfig by themeState
                    val language by languageState
                    val strings = remember(language) { AppLocalization.strings(language) }

                    LaunchedEffect(autoUpdateEnabled) {
                        if (autoUpdateEnabled && UpdateChecker.shouldAutoCheck(service)) {
                            when (val res = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME, language)) {
                                is UpdateCheckResult.Available -> {
                                    UpdateChecker.markAutoChecked(service)
                                    availableUpdateState.value = res.info
                                }
                                is UpdateCheckResult.UpToDate -> {
                                    UpdateChecker.markAutoChecked(service)
                                }
                                is UpdateCheckResult.Error -> Unit
                            }
                        }
                    }

                    LaunchedEffect(Unit) {
                        SecurityManager.authEvents.collect { event ->
                            overlayVisibilityRestoreJob?.cancel()
                            overlayView?.visibility = View.VISIBLE
                            when (event) {
                                is BiometricAuthEvent.Success -> {
                                    val targetId = pendingUnlockItemIdState.value
                                    if (targetId != null) {
                                        unlockedItemIdsState.value = unlockedItemIdsState.value + targetId
                                    }
                                    pendingUnlockItemIdState.value = null
                                    unlockErrorState.value = null
                                }
                                is BiometricAuthEvent.Cancelled -> {
                                    unlockErrorState.value = null
                                }
                                is BiometricAuthEvent.Error -> {
                                    unlockErrorState.value = event.message
                                }
                            }
                        }
                    }

                    LaunchedEffect(Unit) {
                        TxtFileBridge.events.collect { event ->
                            overlayVisibilityRestoreJob?.cancel()
                            overlayView?.visibility = View.VISIBLE
                            val currentStrings = AppLocalization.strings(languageState.value)
                            when (event) {
                                is TxtFileBridgeEvent.Opened -> {
                                    TxtFileRepository.readExternalUri(service, event.uri).fold(
                                        onSuccess = { doc ->
                                            txtExternalUriState.value = event.uri
                                            txtFileNameState.value = doc.displayName
                                            txtContentState.value = doc.content
                                            txtIsDirtyState.value = false
                                            showTxtFeedback(String.format(currentStrings.txtOpenedFormat, doc.displayName))
                                        },
                                        onFailure = {
                                            showTxtFeedback(currentStrings.txtOpenError)
                                        }
                                    )
                                }
                                is TxtFileBridgeEvent.Created -> {
                                    TxtFileRepository.writeExternalUri(service, event.uri, txtContentState.value).fold(
                                        onSuccess = { savedName ->
                                            txtExternalUriState.value = event.uri
                                            txtFileNameState.value = savedName
                                            txtIsDirtyState.value = false
                                            showTxtFeedback(String.format(currentStrings.txtSavedFormat, savedName))
                                        },
                                        onFailure = {
                                            showTxtFeedback(currentStrings.txtSaveError)
                                        }
                                    )
                                }
                                is TxtFileBridgeEvent.Cancelled -> Unit
                            }
                        }
                    }

                    LaunchedEffect(Unit) {
                        UpdateChecker.installEvents.collect { event ->
                            val currentStrings = AppLocalization.strings(languageState.value)
                            when (event) {
                                is UpdateInstallEvent.PendingUserConfirmation -> {
                                    installingUpdateState.value = false
                                    updateFeedbackState.value = currentStrings.confirmUpdatePrompt
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && !minimizedState.value) {
                                        minimizeWindow()
                                    }
                                }
                                is UpdateInstallEvent.Success -> {
                                    installingUpdateState.value = false
                                    availableUpdateState.value = null
                                    updateFeedbackState.value = currentStrings.updateInstalledSuccess
                                }
                                is UpdateInstallEvent.Cancelled -> {
                                    installingUpdateState.value = false
                                    updateFeedbackState.value = currentStrings.updateInstallCancelled
                                }
                                is UpdateInstallEvent.Error -> {
                                    installingUpdateState.value = false
                                    updateFeedbackState.value = event.message
                                }
                            }
                        }
                    }

                    LaunchedEffect(installingUpdate) {
                        if (installingUpdate) {
                            delay(30_000L)
                            installingUpdateState.value = false
                        }
                    }

                    FloatingClipboardContent(
                        items = items,
                        themeConfig = themeConfig,
                        language = language,
                        transparency = transparency,
                        minimized = minimized,
                        isMaximized = isMaximized,
                        copiedItemId = copiedItemId,
                        pixCopied = pixCopied,
                        statusBanner = statusBanner,
                        securitySettings = securitySettings,
                        biometricAvailable = biometricAvailable,
                        unlockedItemIds = unlockedItemIds,
                        pendingUnlockItemId = pendingUnlockItemId,
                        unlockError = unlockError,
                        localTxtFiles = localTxtFiles,
                        txtFileName = txtFileName,
                        txtContent = txtContent,
                        txtIsExternal = txtExternalUri != null,
                        txtIsDirty = txtIsDirty,
                        txtFeedback = txtFeedback,
                        txtCopied = txtCopied,
                        onCopyItem = ::copyItemToClipboard,
                        onCopyPixKey = ::copyPixKey,
                        onOpenMercadoPago = ::openMercadoPagoLink,
                        onTogglePin = ::togglePinItem,
                        onToggleItemLock = ::toggleItemLock,
                        onAddItem = { text, pinned, locked ->
                            addItemInternal(
                                text = text,
                                pinned = pinned,
                                locked = locked,
                                showCapturedBanner = false
                            )
                        },
                        onEditItem = ::editItem,
                        onDeleteItem = ::deleteItem,
                        onClearUnpinned = ::clearUnpinnedItems,
                        onCaptureClipboard = {
                            captureClipboardWithTemporaryFocus(showEmptyFeedback = true)
                        },
                        onEnableProtection = ::enableProtection,
                        onUpdateBiometricOption = ::updateBiometricOption,
                        onDisableProtection = ::disableProtection,
                        onRequestNoteUnlock = ::requestNoteUnlock,
                        onDismissNoteUnlock = ::dismissNoteUnlock,
                        onUnlockNoteWithPassword = ::unlockNoteWithPassword,
                        onRequestBiometricUnlock = ::requestBiometricUnlock,
                        onRelockRevealedNotes = ::relockRevealedNotes,
                        onClearUnlockError = { unlockErrorState.value = null },
                        onNewTxtFile = ::newTxtFile,
                        onTxtFileNameChange = ::updateTxtFileName,
                        onTxtContentChange = ::updateTxtContent,
                        onSaveTxtFile = ::saveTxtFile,
                        onOpenLocalTxtFile = ::openLocalTxtFile,
                        onDeleteLocalTxtFile = ::deleteLocalTxtFile,
                        onRequestOpenExternalTxt = ::requestOpenExternalTxt,
                        onRequestExportExternalTxt = ::requestExportExternalTxt,
                        onCopyTxtContent = ::copyTxtContent,
                        onTextInputActiveChange = ::setTextInputActive,
                        onDrag = ::moveBy,
                        onBubbleDragStart = ::onBubbleDragStart,
                        onBubbleDragEnd = ::onBubbleDragEnd,
                        onBubbleDragCancel = ::hideDismissZone,
                        onResize = ::resizeBy,
                        onResizeEdge = ::resizeFromEdge,
                        onToggleMaximize = ::toggleMaximize,
                        onMinimize = ::minimizeWindow,
                        onRestore = ::restoreWindow,
                        onClose = { stopSelf() },
                        availableUpdate = availableUpdate,
                        checkingUpdate = checkingUpdate,
                        downloadingUpdate = downloadingUpdate,
                        downloadProgress = downloadProgress,
                        updateFeedback = updateFeedback,
                        autoUpdateEnabled = autoUpdateEnabled,
                        onAutoUpdateEnabledChange = { enabled ->
                            autoUpdateEnabledState.value = enabled
                            UpdateChecker.setAutoCheckEnabled(service, enabled)
                        },
                        onCheckUpdate = {
                            if (!checkingUpdateState.value && !downloadingUpdateState.value && !installingUpdateState.value) {
                                scope.launch {
                                    val currentStrings = AppLocalization.strings(languageState.value)
                                    checkingUpdateState.value = true
                                    updateFeedbackState.value = currentStrings.checkingUpdatesLabel
                                    try {
                                        when (val res = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME, languageState.value)) {
                                            is UpdateCheckResult.Available -> {
                                                availableUpdateState.value = res.info
                                                updateFeedbackState.value = String.format(
                                                    currentStrings.updateAvailableFeedbackFormat,
                                                    res.info.latestVersion
                                                )
                                            }
                                            is UpdateCheckResult.UpToDate -> {
                                                availableUpdateState.value = null
                                                updateFeedbackState.value = String.format(
                                                    currentStrings.upToDateFeedbackFormat,
                                                    BuildConfig.VERSION_NAME
                                                )
                                            }
                                            is UpdateCheckResult.Error -> {
                                                updateFeedbackState.value = res.message
                                            }
                                        }
                                    } finally {
                                        checkingUpdateState.value = false
                                    }
                                }
                            }
                        },
                        onInstallUpdate = { info ->
                            if (!downloadingUpdateState.value && !installingUpdateState.value) {
                                scope.launch {
                                    val currentStrings = AppLocalization.strings(languageState.value)
                                    try {
                                        if (!UpdateChecker.canRequestPackageInstalls(service)) {
                                            UpdateChecker.requestInstallPermission(service)
                                            updateFeedbackState.value = currentStrings.unknownSourcesPermissionRequired
                                            return@launch
                                        }

                                        val cachedApk = UpdateChecker.findCachedValidApk(service, info)
                                        val apkResult = if (cachedApk != null) {
                                            Result.success(cachedApk)
                                        } else {
                                            downloadingUpdateState.value = true
                                            downloadProgressState.intValue = 0
                                            updateFeedbackState.value = String.format(
                                                currentStrings.downloadingFeedbackFormat,
                                                info.latestVersion
                                            )
                                            try {
                                                UpdateChecker.downloadApk(
                                                    context = service,
                                                    info = info,
                                                    onProgress = { pct -> downloadProgressState.intValue = pct }
                                                )
                                            } finally {
                                                downloadingUpdateState.value = false
                                            }
                                        }

                                        apkResult.fold(
                                            onSuccess = { apkFile ->
                                                installingUpdateState.value = true
                                                updateFeedbackState.value = String.format(
                                                    currentStrings.installingUpdateFormat,
                                                    info.latestVersion
                                                )
                                                when (val installRes = UpdateChecker.installApk(service, apkFile, languageState.value)) {
                                                    is ApkInstallResult.Started -> {
                                                        updateFeedbackState.value = String.format(
                                                            currentStrings.installingUpdateFormat,
                                                            info.latestVersion
                                                        )
                                                    }
                                                    is ApkInstallResult.PermissionRequired -> {
                                                        installingUpdateState.value = false
                                                        updateFeedbackState.value = currentStrings.unknownSourcesPermissionRequired
                                                    }
                                                    is ApkInstallResult.Error -> {
                                                        installingUpdateState.value = false
                                                        updateFeedbackState.value = installRes.message
                                                    }
                                                }
                                            },
                                            onFailure = { err ->
                                                installingUpdateState.value = false
                                                updateFeedbackState.value = err.message ?: currentStrings.downloadFailedError
                                            }
                                        )
                                    } finally {
                                        downloadingUpdateState.value = false
                                    }
                                }
                            }
                        },
                        onDismissUpdate = { availableUpdateState.value = null },
                        onOpenGitHub = { openGitHubRepo() },
                        onOpenPrivacyPolicy = { openPrivacyPolicy(languageState.value) },
                        onReportFeedback = { openFeedbackEmail(strings) },
                        onTransparencyChange = ::updateTransparency,
                        onThemeChange = ::updateTheme,
                        onLanguageChange = ::updateLanguage
                    )
                }
            }
        }

        try {
            windowManager.addView(view, windowParams)
        } catch (_: Exception) {
            view.disposeComposition()
            stopSelf()
            return
        }
        overlayView = view
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        setRunning(true)
        captureClipboardWithTemporaryFocus(showEmptyFeedback = false)
    }

    private fun enableProtection(password: String, biometricEnabled: Boolean) {
        val updated = SecurityManager.enableWithPassword(
            context = this,
            password = password,
            biometricEnabled = biometricEnabled
        )
        securitySettingsState.value = updated
        biometricAvailableState.value = SecurityManager.isBiometricAvailable(this)
        unlockErrorState.value = null
        showTransientBanner(AppLocalization.strings(languageState.value).securitySavedFeedback)
    }

    private fun updateBiometricOption(biometricEnabled: Boolean) {
        val updated = SecurityManager.updateBiometricOption(
            context = this,
            biometricEnabled = biometricEnabled
        )
        securitySettingsState.value = updated
        biometricAvailableState.value = SecurityManager.isBiometricAvailable(this)
    }

    private fun disableProtection() {
        val updated = SecurityManager.disableProtection(this)
        securitySettingsState.value = updated
        unlockedItemIdsState.value = emptySet()
        pendingUnlockItemIdState.value = null
        unlockErrorState.value = null
        showTransientBanner(AppLocalization.strings(languageState.value).securityDisabledFeedback)
    }

    private fun requestNoteUnlock(itemId: String) {
        pendingUnlockItemIdState.value = itemId
        unlockErrorState.value = null
    }

    private fun dismissNoteUnlock() {
        pendingUnlockItemIdState.value = null
        unlockErrorState.value = null
    }

    private fun unlockNoteWithPassword(candidate: String) {
        val targetId = pendingUnlockItemIdState.value ?: return
        if (SecurityManager.verifyPassword(this, candidate)) {
            unlockedItemIdsState.value = unlockedItemIdsState.value + targetId
            pendingUnlockItemIdState.value = null
            unlockErrorState.value = null
        } else {
            unlockErrorState.value = AppLocalization.strings(languageState.value).wrongPasswordError
        }
    }

    private fun requestBiometricUnlock() {
        if (!securitySettingsState.value.biometricEnabled) return
        if (pendingUnlockItemIdState.value == null) return
        if (!SecurityManager.isBiometricAvailable(this)) {
            biometricAvailableState.value = false
            unlockErrorState.value = AppLocalization.strings(languageState.value).biometricUnavailable
            return
        }
        unlockErrorState.value = null
        hideOverlayTemporarilyForBridge(timeoutMs = 20_000L)
        val intent = Intent(this, BiometricAuthActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        }
        runCatching {
            startActivity(intent)
        }.onFailure {
            restoreOverlayAfterBridge()
            unlockErrorState.value = AppLocalization.strings(languageState.value).biometricAuthFailed
        }
    }

    private fun relockRevealedNotes() {
        unlockedItemIdsState.value = emptySet()
        pendingUnlockItemIdState.value = null
        unlockErrorState.value = null
    }

    private fun newTxtFile() {
        txtExternalUriState.value = null
        txtFileNameState.value = "nota.txt"
        txtContentState.value = ""
        txtIsDirtyState.value = false
        txtFeedbackState.value = null
    }

    private fun updateTxtFileName(name: String) {
        txtFileNameState.value = name
        txtIsDirtyState.value = true
    }

    private fun updateTxtContent(content: String) {
        txtContentState.value = content
        txtIsDirtyState.value = true
    }

    private fun saveTxtFile() {
        val currentStrings = AppLocalization.strings(languageState.value)
        val externalUri = txtExternalUriState.value
        if (externalUri != null) {
            TxtFileRepository.writeExternalUri(this, externalUri, txtContentState.value).fold(
                onSuccess = { savedName ->
                    txtFileNameState.value = savedName
                    txtIsDirtyState.value = false
                    showTxtFeedback(String.format(currentStrings.txtSavedFormat, savedName))
                },
                onFailure = {
                    showTxtFeedback(currentStrings.txtSaveError)
                }
            )
        } else {
            TxtFileRepository.saveLocalFile(this, txtFileNameState.value, txtContentState.value).fold(
                onSuccess = { saved ->
                    txtFileNameState.value = saved.name
                    txtIsDirtyState.value = false
                    localTxtFilesState.value = TxtFileRepository.listLocalFiles(this)
                    showTxtFeedback(String.format(currentStrings.txtSavedFormat, saved.name))
                },
                onFailure = {
                    showTxtFeedback(currentStrings.txtSaveError)
                }
            )
        }
    }

    private fun openLocalTxtFile(fileName: String) {
        val currentStrings = AppLocalization.strings(languageState.value)
        TxtFileRepository.readLocalFile(this, fileName).fold(
            onSuccess = { content ->
                txtExternalUriState.value = null
                txtFileNameState.value = fileName
                txtContentState.value = content
                txtIsDirtyState.value = false
                showTxtFeedback(String.format(currentStrings.txtOpenedFormat, fileName))
            },
            onFailure = {
                showTxtFeedback(currentStrings.txtOpenError)
            }
        )
    }

    private fun deleteLocalTxtFile(fileName: String) {
        val currentStrings = AppLocalization.strings(languageState.value)
        if (TxtFileRepository.deleteLocalFile(this, fileName)) {
            localTxtFilesState.value = TxtFileRepository.listLocalFiles(this)
            if (txtExternalUriState.value == null && txtFileNameState.value == fileName) {
                newTxtFile()
            }
            showTxtFeedback(String.format(currentStrings.txtDeletedFormat, fileName))
        }
    }

    private fun requestOpenExternalTxt() {
        hideOverlayTemporarilyForBridge(timeoutMs = 60_000L)
        val intent = Intent(this, TxtFileBridgeActivity::class.java).apply {
            action = TxtFileBridgeActivity.ACTION_OPEN_TXT
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        }
        runCatching {
            startActivity(intent)
        }.onFailure {
            restoreOverlayAfterBridge()
            showTxtFeedback(AppLocalization.strings(languageState.value).txtOpenError)
        }
    }

    private fun requestExportExternalTxt() {
        hideOverlayTemporarilyForBridge(timeoutMs = 60_000L)
        val intent = Intent(this, TxtFileBridgeActivity::class.java).apply {
            action = TxtFileBridgeActivity.ACTION_CREATE_TXT
            putExtra(TxtFileBridgeActivity.EXTRA_SUGGESTED_NAME, txtFileNameState.value)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        }
        runCatching {
            startActivity(intent)
        }.onFailure {
            restoreOverlayAfterBridge()
            showTxtFeedback(AppLocalization.strings(languageState.value).txtSaveError)
        }
    }

    private fun copyTxtContent() {
        val text = txtContentState.value
        if (text.isEmpty()) return
        lastSelfCopiedText = text
        lastSelfCopiedAtMs = System.currentTimeMillis()
        val ok = runCatching {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("ClipFloat TXT", text))
        }.isSuccess
        if (ok) {
            txtCopiedState.value = true
            txtCopyResetJob?.cancel()
            txtCopyResetJob = serviceScope.launch {
                delay(1500L)
                txtCopiedState.value = false
            }
        }
    }

    private fun showTxtFeedback(message: String) {
        txtFeedbackState.value = message
        txtFeedbackResetJob?.cancel()
        txtFeedbackResetJob = serviceScope.launch {
            delay(2200L)
            if (txtFeedbackState.value == message) {
                txtFeedbackState.value = null
            }
        }
    }

    private fun hideOverlayTemporarilyForBridge(timeoutMs: Long) {
        setTextInputActive(false)
        overlayView?.visibility = View.INVISIBLE
        overlayVisibilityRestoreJob?.cancel()
        overlayVisibilityRestoreJob = serviceScope.launch {
            delay(timeoutMs)
            overlayView?.visibility = View.VISIBLE
        }
    }

    private fun restoreOverlayAfterBridge() {
        overlayVisibilityRestoreJob?.cancel()
        overlayView?.visibility = View.VISIBLE
    }

    private fun setTextInputActive(active: Boolean) {
        if (isTextInputActive == active) return
        isTextInputActive = active
        applyOverlayFocusFlag(focusable = active)
    }

    private fun applyOverlayFocusFlag(focusable: Boolean) {
        val view = overlayView ?: return
        if (!::windowParams.isInitialized) return
        val newFlags = if (focusable) {
            windowParams.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
        } else {
            windowParams.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        @Suppress("DEPRECATION")
        val newSoftInput = if (focusable) {
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
        } else {
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
        if (newFlags != windowParams.flags || newSoftInput != windowParams.softInputMode) {
            windowParams.flags = newFlags
            windowParams.softInputMode = newSoftInput
            safeUpdateViewLayout(view)
        }
        if (focusable) {
            view.requestFocus()
        }
    }

    private fun captureClipboardWithTemporaryFocus(showEmptyFeedback: Boolean) {
        if (minimizedState.value) return
        val view = overlayView ?: return
        captureJob?.cancel()
        captureJob = serviceScope.launch {
            val neededTemporaryFocus = !isTextInputActive
            if (neededTemporaryFocus) {
                applyOverlayFocusFlag(focusable = true)
            }
            try {
                var waitedMs = 0
                while (!view.hasWindowFocus() && waitedMs < 350) {
                    delay(25L)
                    waitedMs += 25
                }
                val clipText = readPrimaryClipText()
                if (!clipText.isNullOrBlank()) {
                    addItemInternal(
                        text = clipText,
                        pinned = false,
                        locked = false,
                        showCapturedBanner = showEmptyFeedback
                    )
                } else if (showEmptyFeedback) {
                    showTransientBanner(AppLocalization.strings(languageState.value).clipboardEmptyFeedback)
                }
            } finally {
                if (neededTemporaryFocus && !isTextInputActive) {
                    applyOverlayFocusFlag(focusable = false)
                }
            }
        }
    }

    private fun readPrimaryClipText(): String? {
        return runCatching {
            val clip = clipboardManager.primaryClip ?: return null
            if (clip.itemCount <= 0) return null
            val item = clip.getItemAt(0) ?: return null
            item.coerceToText(this)?.toString()?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    private fun addItemInternal(
        text: String,
        pinned: Boolean,
        locked: Boolean,
        showCapturedBanner: Boolean
    ) {
        val updated = ClipboardRepository.addOrPromote(
            current = itemsState.value,
            rawText = text,
            pinned = pinned,
            locked = locked
        )
        itemsState.value = updated
        ClipboardRepository.saveItems(this, updated)
        if (showCapturedBanner) {
            showTransientBanner(AppLocalization.strings(languageState.value).capturedFeedback)
        }
    }

    private fun editItem(id: String, newText: String, pinned: Boolean, locked: Boolean) {
        val updated = ClipboardRepository.updateItem(
            current = itemsState.value,
            id = id,
            newRawText = newText,
            pinned = pinned,
            locked = locked
        )
        itemsState.value = updated
        if (locked) {
            unlockedItemIdsState.value = unlockedItemIdsState.value - id
        }
        ClipboardRepository.saveItems(this, updated)
    }

    private fun togglePinItem(id: String) {
        val updated = ClipboardRepository.togglePin(itemsState.value, id)
        itemsState.value = updated
        ClipboardRepository.saveItems(this, updated)
    }

    private fun toggleItemLock(id: String) {
        val target = itemsState.value.firstOrNull { it.id == id } ?: return
        val updated = ClipboardRepository.toggleLock(itemsState.value, id)
        itemsState.value = updated
        if (!target.locked) {
            unlockedItemIdsState.value = unlockedItemIdsState.value - id
        } else {
            unlockedItemIdsState.value = unlockedItemIdsState.value - id
        }
        ClipboardRepository.saveItems(this, updated)
    }

    private fun deleteItem(id: String) {
        val updated = ClipboardRepository.deleteItem(itemsState.value, id)
        itemsState.value = updated
        unlockedItemIdsState.value = unlockedItemIdsState.value - id
        ClipboardRepository.saveItems(this, updated)
    }

    private fun clearUnpinnedItems() {
        val updated = ClipboardRepository.clearUnpinned(itemsState.value)
        itemsState.value = updated
        val remainingIds = updated.map { it.id }.toSet()
        unlockedItemIdsState.value = unlockedItemIdsState.value.intersect(remainingIds)
        ClipboardRepository.saveItems(this, updated)
    }

    private fun copyItemToClipboard(item: ClipItem) {
        if (securitySettingsState.value.enabled && item.locked && item.id !in unlockedItemIdsState.value) {
            requestNoteUnlock(item.id)
            return
        }
        lastSelfCopiedText = item.text
        lastSelfCopiedAtMs = System.currentTimeMillis()
        val ok = runCatching {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("ClipFloat", item.text))
        }.isSuccess
        if (ok) {
            copiedItemIdState.value = item.id
            copyFeedbackJob?.cancel()
            copyFeedbackJob = serviceScope.launch {
                delay(1400L)
                if (copiedItemIdState.value == item.id) {
                    copiedItemIdState.value = null
                }
            }
        }
    }

    private fun copyPixKey() {
        lastSelfCopiedText = SUPPORT_PIX_KEY
        lastSelfCopiedAtMs = System.currentTimeMillis()
        val ok = runCatching {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("ClipFloat Pix", SUPPORT_PIX_KEY))
        }.isSuccess
        if (ok) {
            pixCopiedState.value = true
            pixCopyResetJob?.cancel()
            pixCopyResetJob = serviceScope.launch {
                delay(2000L)
                pixCopiedState.value = false
            }
        }
    }

    private fun openMercadoPagoLink() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_MERCADO_PAGO_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun showTransientBanner(message: String) {
        statusBannerState.value = message
        bannerResetJob?.cancel()
        bannerResetJob = serviceScope.launch {
            delay(1800L)
            if (statusBannerState.value == message) {
                statusBannerState.value = null
            }
        }
    }

    private fun onBubbleDragStart() {
        if (!minimizedState.value) return
        showDismissZone()
        isOverDismissZoneState.value = isBubbleOverDismissZone()
    }

    private fun onBubbleDragEnd() {
        val shouldClose = minimizedState.value && isOverDismissZoneState.value
        hideDismissZone()
        if (shouldClose) {
            stopSelf()
        }
    }

    private fun showDismissZone() {
        if (dismissZoneView != null) return
        if (!Settings.canDrawOverlays(this)) return

        val dismissParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = dp(36)
            title = "ClipFloatDismiss"
        }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingClipboardService)
            setViewTreeViewModelStoreOwner(this@FloatingClipboardService)
            setViewTreeSavedStateRegistryOwner(this@FloatingClipboardService)
            setContent {
                ClipFloatTheme {
                    val language by languageState
                    val highlighted by isOverDismissZoneState
                    val strings = remember(language) { AppLocalization.strings(language) }
                    BubbleDismissZone(
                        label = strings.close,
                        highlighted = highlighted
                    )
                }
            }
        }

        try {
            windowManager.addView(view, dismissParams)
            dismissZoneView = view
        } catch (_: Exception) {
            view.disposeComposition()
        }
    }

    private fun hideDismissZone() {
        isOverDismissZoneState.value = false
        dismissZoneView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
            view.disposeComposition()
        }
        dismissZoneView = null
    }

    private fun isBubbleOverDismissZone(): Boolean {
        if (!::windowParams.isInitialized) return false
        val bubbleCenterX = windowParams.x + windowParams.width / 2f
        val bubbleCenterY = windowParams.y + windowParams.height / 2f
        val targetCenterX = screenWidth() / 2f
        val horizontalHit = abs(bubbleCenterX - targetCenterX) <= dp(96)
        val verticalHit = bubbleCenterY >= screenHeight() - dp(136)
        return horizontalHit && verticalHit
    }

    private fun moveBy(dx: Float, dy: Float) {
        val view = overlayView ?: return
        if (!::windowParams.isInitialized) return
        val newX = (windowParams.x + dx.roundToInt())
            .coerceIn(0, max(0, screenWidth() - windowParams.width))
        val newY = (windowParams.y + dy.roundToInt())
            .coerceIn(0, max(0, screenHeight() - windowParams.height))
        if (newX != windowParams.x || newY != windowParams.y) {
            windowParams.x = newX
            windowParams.y = newY
            safeUpdateViewLayout(view)
        }
        if (minimizedState.value && dismissZoneView != null) {
            isOverDismissZoneState.value = isBubbleOverDismissZone()
        }
    }

    private fun resizeBy(dx: Float, dy: Float) {
        resizeFromEdge(dx = dx, dy = dy, fromLeft = false, fromTop = false)
    }

    private fun resizeFromEdge(
        dx: Float,
        dy: Float,
        fromLeft: Boolean,
        fromTop: Boolean
    ) {
        val view = overlayView ?: return
        if (!::windowParams.isInitialized) return
        val minWidth = dp(220)
        val minHeight = dp(260)
        val oldWidth = windowParams.width
        val oldHeight = windowParams.height

        val deltaW = if (fromLeft) -dx.roundToInt() else dx.roundToInt()
        val deltaH = if (fromTop) -dy.roundToInt() else dy.roundToInt()

        val newWidth = (oldWidth + deltaW).coerceIn(minWidth, max(minWidth, screenWidth()))
        val newHeight = (oldHeight + deltaH).coerceIn(minHeight, max(minHeight, screenHeight()))

        val appliedW = newWidth - oldWidth
        val appliedH = newHeight - oldHeight

        if (appliedW == 0 && appliedH == 0) return

        windowParams.width = newWidth
        windowParams.height = newHeight

        if (isMaximizedState.value && (newWidth < screenWidth() || newHeight < screenHeight())) {
            isMaximizedState.value = false
        }

        if (fromLeft && appliedW != 0) {
            windowParams.x = (windowParams.x - appliedW)
                .coerceIn(0, max(0, screenWidth() - newWidth))
        }
        if (fromTop && appliedH != 0) {
            windowParams.y = (windowParams.y - appliedH)
                .coerceIn(0, max(0, screenHeight() - newHeight))
        }

        clampWindow()
        safeUpdateViewLayout(view)
    }

    private fun toggleMaximize() {
        val view = overlayView ?: return
        if (!::windowParams.isInitialized || minimizedState.value) return

        if (!isMaximizedState.value) {
            preMaximizeX = windowParams.x
            preMaximizeY = windowParams.y
            preMaximizeWidth = windowParams.width
            preMaximizeHeight = windowParams.height

            isMaximizedState.value = true
            windowParams.x = 0
            windowParams.y = 0
            windowParams.width = screenWidth()
            windowParams.height = screenHeight()
            safeUpdateViewLayout(view)
        } else {
            isMaximizedState.value = false
            val minWidth = dp(220)
            val minHeight = dp(260)
            val fallbackW = min(dp(340), max(minWidth, screenWidth() - dp(24)))
            val fallbackH = min(dp(480), max(minHeight, screenHeight() - dp(80)))

            val restoredW = (if (preMaximizeWidth > 0) preMaximizeWidth else fallbackW)
                .coerceIn(minWidth, max(minWidth, screenWidth()))
            val restoredH = (if (preMaximizeHeight > 0) preMaximizeHeight else fallbackH)
                .coerceIn(minHeight, max(minHeight, screenHeight()))

            windowParams.width = restoredW
            windowParams.height = restoredH
            windowParams.x = preMaximizeX
            windowParams.y = preMaximizeY
            clampWindow()
            safeUpdateViewLayout(view)
        }
    }

    private fun minimizeWindow() {
        if (minimizedState.value) return
        val view = overlayView ?: return
        if (!::windowParams.isInitialized) return
        setTextInputActive(false)
        // Re-lock only individually revealed protected notes; app itself opens freely
        unlockedItemIdsState.value = emptySet()
        pendingUnlockItemIdState.value = null
        unlockErrorState.value = null
        savedWidth = windowParams.width
        savedHeight = windowParams.height
        minimizedState.value = true
        val size = dp(64)
        windowParams.width = size
        windowParams.height = size
        clampWindow()
        safeUpdateViewLayout(view)
    }

    private fun restoreWindow() {
        if (!minimizedState.value) return
        hideDismissZone()
        val view = overlayView ?: return
        if (!::windowParams.isInitialized) return
        minimizedState.value = false
        windowParams.width = max(savedWidth, dp(220))
        windowParams.height = max(savedHeight, dp(260))
        clampWindow()
        safeUpdateViewLayout(view)
        captureClipboardWithTemporaryFocus(showEmptyFeedback = false)
    }

    private fun updateTransparency(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        if (clamped == transparencyState.floatValue) return
        if (clamped != 0f && clamped != 1f && abs(clamped - transparencyState.floatValue) < 0.005f) return
        transparencyState.floatValue = clamped
        if (::windowParams.isInitialized && windowParams.alpha != 1f) {
            windowParams.alpha = 1f
            overlayView?.let { safeUpdateViewLayout(it) }
        }
        ClipboardThemeRepository.saveTransparency(this, clamped)
    }

    private fun updateTheme(config: ClipboardThemeConfig) {
        themeState.value = config
        ClipboardThemeRepository.saveTheme(this, config)
    }

    private fun updateLanguage(language: AppLanguage) {
        if (languageState.value == language) return
        languageState.value = language
        updateFeedbackState.value = null
        AppLocalization.saveLanguage(this, language)
    }

    private fun openGitHubRepo() {
        val repoUrl = "https://github.com/amsi72/ClipFloat"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(repoUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun openPrivacyPolicy(language: AppLanguage) {
        val privacyUrl = AppLocalization.privacyPolicyUrl(language)
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(privacyUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun openFeedbackEmail(strings: AppStrings) {
        val subject = String.format(strings.feedbackEmailSubjectFormat, BuildConfig.VERSION_NAME)
        val mailtoUri = Uri.parse(
            "mailto:clip@111072.xyz?subject=${Uri.encode(subject)}"
        )
        try {
            val sendToIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(sendToIntent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "message/rfc822"
                    putExtra(Intent.EXTRA_EMAIL, arrayOf("clip@111072.xyz"))
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(Intent.createChooser(fallbackIntent, strings.feedbackChooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (_: Exception) {
            }
        }
    }

    private fun safeUpdateViewLayout(view: ComposeView) {
        if (!::windowParams.isInitialized || !view.isAttachedToWindow) return
        try {
            windowManager.updateViewLayout(view, windowParams)
        } catch (_: Exception) {
        }
    }

    private fun clampWindow() {
        windowParams.x = windowParams.x
            .coerceIn(0, max(0, screenWidth() - windowParams.width))
        windowParams.y = windowParams.y
            .coerceIn(0, max(0, screenHeight() - windowParams.height))
    }

    private fun screenWidth(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && ::windowManager.isInitialized) {
            windowManager.currentWindowMetrics.bounds.width().coerceAtLeast(1)
        } else {
            resources.displayMetrics.widthPixels.coerceAtLeast(1)
        }
    }

    private fun screenHeight(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && ::windowManager.isInitialized) {
            windowManager.currentWindowMetrics.bounds.height().coerceAtLeast(1)
        } else {
            resources.displayMetrics.heightPixels.coerceAtLeast(1)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_SECRET
        }
        manager.createNotificationChannel(channel)
    }

    private fun startForegroundNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, FloatingClipboardService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_clipboard_tile)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .addAction(
                R.drawable.ic_clipboard_tile,
                getString(R.string.notification_action_close),
                stopIntent
            )
            .build()
    }

    companion object {
        const val ACTION_STOP = "com.clipfloat.action.STOP"
        const val SUPPORT_PIX_KEY = "a21d6cf3-78a3-4f8c-9244-1500319cc4fa"
        const val SUPPORT_MERCADO_PAGO_URL = "https://link.mercadopago.com.br/calcfloat"
        private const val CHANNEL_ID = "clipfloat_overlay"
        private const val NOTIFICATION_ID = 4208

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            runCatching {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, FloatingClipboardService::class.java)
                )
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, FloatingClipboardService::class.java))
            }
        }

        fun toggle(context: Context) {
            if (_isRunning.value) stop(context) else start(context)
        }
    }

    private fun setRunning(running: Boolean) {
        if (_isRunning.value == running) return
        _isRunning.value = running
        try {
            TileService.requestListeningState(
                this,
                ComponentName(this, ClipboardTileService::class.java)
            )
        } catch (_: Exception) {
        }
    }
}

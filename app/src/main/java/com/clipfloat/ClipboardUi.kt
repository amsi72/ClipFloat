package com.clipfloat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CloseButtonRed = Color(0xFFE53935)
private val CopiedSuccessGreen = Color(0xFF2FB36D)
private val PixActionColor = Color(0xFF00B2D6)
private val MercadoPagoActionColor = Color(0xFF009EE3)

private enum class ActiveOverlayPanel {
    NONE,
    TXT_EDITOR,
    THEME,
    SECURITY,
    SUPPORT,
    ABOUT
}

private data class EditorModalState(
    val editingItemId: String?,
    val initialText: String,
    val initialPinned: Boolean,
    val initialLocked: Boolean
)

private fun contrastContentColor(background: Color): Color {
    return if (background.luminance() > 0.5f) {
        Color(0xFF1B242B)
    } else {
        Color(0xFFF4F6FA)
    }
}

private fun outlineColorFor(textColor: Color): Color {
    return if (textColor.luminance() > 0.5f) {
        Color.Black
    } else {
        Color.White
    }
}

@Composable
fun BubbleDismissZone(
    label: String,
    highlighted: Boolean
) {
    val containerColor = if (highlighted) {
        CloseButtonRed.copy(alpha = 0.94f)
    } else {
        Color(0xFF1E2229).copy(alpha = 0.92f)
    }
    val borderColor = if (highlighted) {
        Color.White.copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.22f)
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        shadowElevation = if (highlighted) 10.dp else 6.dp,
        border = BorderStroke(if (highlighted) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (highlighted) 22.dp else 18.dp,
                vertical = if (highlighted) 12.dp else 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FloatingClipboardContent(
    items: List<ClipItem>,
    themeConfig: ClipboardThemeConfig,
    language: AppLanguage,
    transparency: Float,
    minimized: Boolean,
    isMaximized: Boolean,
    copiedItemId: String?,
    pixCopied: Boolean,
    statusBanner: String?,
    securitySettings: SecuritySettings,
    biometricAvailable: Boolean,
    unlockedItemIds: Set<String>,
    pendingUnlockItemId: String?,
    unlockError: String?,
    localTxtFiles: List<LocalTxtFile>,
    txtFileName: String,
    txtContent: String,
    txtIsExternal: Boolean,
    txtIsDirty: Boolean,
    txtFeedback: String?,
    txtCopied: Boolean,
    onCopyItem: (ClipItem) -> Unit,
    onCopyPixKey: () -> Unit,
    onOpenMercadoPago: () -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleItemLock: (String) -> Unit,
    onAddItem: (text: String, pinned: Boolean, locked: Boolean) -> Unit,
    onEditItem: (id: String, newText: String, pinned: Boolean, locked: Boolean) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearUnpinned: () -> Unit,
    onCaptureClipboard: () -> Unit,
    onEnableProtection: (password: String, biometricEnabled: Boolean) -> Unit,
    onUpdateBiometricOption: (biometricEnabled: Boolean) -> Unit,
    onDisableProtection: () -> Unit,
    onRequestNoteUnlock: (String) -> Unit,
    onDismissNoteUnlock: () -> Unit,
    onUnlockNoteWithPassword: (String) -> Unit,
    onRequestBiometricUnlock: () -> Unit,
    onRelockRevealedNotes: () -> Unit,
    onClearUnlockError: () -> Unit,
    onNewTxtFile: () -> Unit,
    onTxtFileNameChange: (String) -> Unit,
    onTxtContentChange: (String) -> Unit,
    onSaveTxtFile: () -> Unit,
    onOpenLocalTxtFile: (String) -> Unit,
    onDeleteLocalTxtFile: (String) -> Unit,
    onRequestOpenExternalTxt: () -> Unit,
    onRequestExportExternalTxt: () -> Unit,
    onCopyTxtContent: () -> Unit,
    onTextInputActiveChange: (Boolean) -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onBubbleDragStart: () -> Unit,
    onBubbleDragEnd: () -> Unit,
    onBubbleDragCancel: () -> Unit,
    onResize: (dx: Float, dy: Float) -> Unit,
    onResizeEdge: (dx: Float, dy: Float, fromLeft: Boolean, fromTop: Boolean) -> Unit,
    onToggleMaximize: () -> Unit,
    onMinimize: () -> Unit,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    availableUpdate: UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    downloadProgress: Int,
    updateFeedback: String?,
    autoUpdateEnabled: Boolean,
    onAutoUpdateEnabledChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onReportFeedback: () -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onThemeChange: (ClipboardThemeConfig) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val strings = remember(language) { AppLocalization.strings(language) }
    val clampedTransparency = transparency.coerceIn(0f, 1f)
    val windowAlpha = (1f - clampedTransparency).coerceIn(0f, 1f)
    val hasTransparency = clampedTransparency > 0.05f
    val isFullTransparency = clampedTransparency >= 0.85f
    val isDarkBackdrop = isSystemInDarkTheme()
    val fullTransparencyTextColor = if (isDarkBackdrop) Color.White else Color(0xFF111318)
    val effectiveCardText = if (isFullTransparency) fullTransparencyTextColor else themeConfig.cardText
    val effectivePinnedText = if (isFullTransparency) fullTransparencyTextColor else themeConfig.pinnedCardText
    val effectiveActionText = if (isFullTransparency) fullTransparencyTextColor else themeConfig.actionSurfaceText
    val headerAlpha = windowAlpha.coerceAtLeast(0.88f)
    val headerContentColor = contrastContentColor(themeConfig.header)
    val backgroundContentColor = contrastContentColor(themeConfig.background)

    if (minimized) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { onBubbleDragStart() },
                        onDragEnd = { onBubbleDragEnd() },
                        onDragCancel = { onBubbleDragCancel() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    )
                }
                .clickable { onRestore() }
                .border(1.5.dp, themeConfig.accent, CircleShape),
            shape = CircleShape,
            color = themeConfig.background.copy(alpha = windowAlpha.coerceAtLeast(0.25f)),
            shadowElevation = if (windowAlpha > 0.2f) 6.dp else 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.ContentPaste,
                    contentDescription = strings.openClipboard,
                    tint = themeConfig.accent,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        return
    }

    var menuExpanded by remember { mutableStateOf(false) }
    var languageSubmenuOpen by remember { mutableStateOf(false) }
    var activePanel by remember { mutableStateOf(ActiveOverlayPanel.NONE) }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var editorModal by remember { mutableStateOf<EditorModalState?>(null) }
    var clearConfirmVisible by remember { mutableStateOf(false) }
    var pendingProtectItemId by remember { mutableStateOf<String?>(null) }

    val textInputNeeded = (activePanel == ActiveOverlayPanel.NONE &&
        (editorModal != null || searchVisible || pendingUnlockItemId != null)) ||
        activePanel == ActiveOverlayPanel.SECURITY ||
        activePanel == ActiveOverlayPanel.TXT_EDITOR

    LaunchedEffect(textInputNeeded) {
        onTextInputActiveChange(textInputNeeded)
    }

    val filteredItems = remember(items, searchQuery, securitySettings.enabled, unlockedItemIds) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            items
        } else {
            items.filter { item ->
                val isItemMasked = securitySettings.enabled && item.locked && item.id !in unlockedItemIds
                !isItemMasked && item.text.contains(q, ignoreCase = true)
            }
        }
    }
    val pinnedCount = remember(items) { items.count { it.pinned } }
    val unpinnedCount = items.size - pinnedCount

    val surfaceAlpha = if (
        activePanel == ActiveOverlayPanel.NONE &&
        editorModal == null &&
        !clearConfirmVisible &&
        pendingUnlockItemId == null
    ) {
        windowAlpha
    } else {
        0.98f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    1.dp,
                    backgroundContentColor.copy(alpha = if (surfaceAlpha > 0.05f) 0.16f else 0.24f),
                    RoundedCornerShape(18.dp)
                ),
            shape = RoundedCornerShape(18.dp),
            color = themeConfig.background.copy(alpha = surfaceAlpha),
            shadowElevation = if (surfaceAlpha > 0.2f) 8.dp else 0.dp
        ) {
            when (activePanel) {
                ActiveOverlayPanel.NONE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Header arrastável
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(themeConfig.header.copy(alpha = headerAlpha))
                                .padding(horizontal = 4.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        onDrag(dragAmount.x, dragAmount.y)
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    menuExpanded = !menuExpanded
                                    if (!menuExpanded) languageSubmenuOpen = false
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = strings.menuOptions,
                                    tint = headerContentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            CompactOpacitySlider(
                                opacity = windowAlpha,
                                activeColor = themeConfig.accent,
                                inactiveColor = headerContentColor.copy(alpha = 0.35f),
                                onOpacityChange = { newOpacity ->
                                    onTransparencyChange((1f - newOpacity).coerceIn(0f, 1f))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        languageSubmenuOpen = false
                                        onToggleMaximize()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isMaximized) {
                                            Icons.Default.FullscreenExit
                                        } else {
                                            Icons.Default.Fullscreen
                                        },
                                        contentDescription = if (isMaximized) {
                                            strings.restoreWindow
                                        } else {
                                            strings.expandMax
                                        },
                                        tint = headerContentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        languageSubmenuOpen = false
                                        searchVisible = false
                                        editorModal = null
                                        clearConfirmVisible = false
                                        onDismissNoteUnlock()
                                        onMinimize()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = strings.minimize,
                                        tint = headerContentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        languageSubmenuOpen = false
                                        onClose()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = strings.close,
                                        tint = CloseButtonRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Barra de ações do gerenciador (app abre diretamente sem bloqueio)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(themeConfig.actionSurface.copy(alpha = windowAlpha.coerceAtLeast(0.18f)))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                ContrastOutlinedText(
                                    text = String.format(strings.itemsCountFormat, items.size),
                                    color = effectiveActionText,
                                    outlined = hasTransparency,
                                    fontSizeSp = 11.5f,
                                    fontWeight = FontWeight.SemiBold,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (pinnedCount > 0) {
                                    ContrastOutlinedText(
                                        text = String.format(strings.pinnedCountFormat, pinnedCount),
                                        color = if (hasTransparency) effectiveActionText else themeConfig.accent,
                                        outlined = hasTransparency,
                                        fontSizeSp = 10f,
                                        fontWeight = FontWeight.Medium,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                if (securitySettings.enabled && unlockedItemIds.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            menuExpanded = false
                                            onRelockRevealedNotes()
                                        },
                                        modifier = Modifier.size(29.dp)
                                    ) {
                                        ContrastOutlinedIcon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = strings.relockNotesDesc,
                                            tint = themeConfig.accent,
                                            outlined = hasTransparency,
                                            iconSize = 16.dp
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        languageSubmenuOpen = false
                                        activePanel = ActiveOverlayPanel.TXT_EDITOR
                                    },
                                    modifier = Modifier.size(29.dp)
                                ) {
                                    ContrastOutlinedIcon(
                                        imageVector = Icons.Outlined.Description,
                                        contentDescription = strings.openTxtEditorDesc,
                                        tint = effectiveActionText,
                                        outlined = hasTransparency,
                                        iconSize = 17.dp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        onCaptureClipboard()
                                    },
                                    modifier = Modifier.size(29.dp)
                                ) {
                                    ContrastOutlinedIcon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = strings.captureClipboardDesc,
                                        tint = effectiveActionText,
                                        outlined = hasTransparency,
                                        iconSize = 17.dp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        editorModal = EditorModalState(
                                            editingItemId = null,
                                            initialText = "",
                                            initialPinned = false,
                                            initialLocked = false
                                        )
                                    },
                                    modifier = Modifier.size(29.dp)
                                ) {
                                    ContrastOutlinedIcon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = strings.addItemDesc,
                                        tint = themeConfig.accent,
                                        outlined = hasTransparency,
                                        iconSize = 19.dp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        searchVisible = !searchVisible
                                        if (!searchVisible) searchQuery = ""
                                    },
                                    modifier = Modifier.size(29.dp)
                                ) {
                                    ContrastOutlinedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = strings.searchItemsDesc,
                                        tint = if (searchVisible) themeConfig.accent else effectiveActionText,
                                        outlined = hasTransparency,
                                        iconSize = 17.dp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        menuExpanded = false
                                        if (unpinnedCount > 0) {
                                            clearConfirmVisible = true
                                        }
                                    },
                                    enabled = unpinnedCount > 0,
                                    modifier = Modifier.size(29.dp)
                                ) {
                                    ContrastOutlinedIcon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = strings.clearUnpinnedDesc,
                                        tint = if (unpinnedCount > 0) {
                                            effectiveActionText
                                        } else {
                                            effectiveActionText.copy(alpha = 0.35f)
                                        },
                                        outlined = hasTransparency && unpinnedCount > 0,
                                        iconSize = 18.dp
                                    )
                                }
                            }
                        }

                        if (statusBanner != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = themeConfig.accent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, themeConfig.accent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = statusBanner,
                                    color = backgroundContentColor,
                                    fontSize = 11.5f.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (searchVisible) {
                            val searchFocusRequester = remember { FocusRequester() }
                            LaunchedEffect(Unit) {
                                runCatching { searchFocusRequester.requestFocus() }
                            }
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(searchFocusRequester),
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = strings.searchPlaceholder,
                                        fontSize = 12.sp,
                                        color = backgroundContentColor.copy(alpha = 0.6f)
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { searchQuery = "" },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = strings.close,
                                                tint = backgroundContentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                textStyle = TextStyle(
                                    fontSize = 13.sp,
                                    color = backgroundContentColor
                                ),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeConfig.accent,
                                    unfocusedBorderColor = backgroundContentColor.copy(alpha = 0.28f),
                                    focusedContainerColor = themeConfig.card.copy(alpha = 0.85f),
                                    unfocusedContainerColor = themeConfig.card.copy(alpha = 0.72f),
                                    cursorColor = themeConfig.accent
                                )
                            )
                        }

                        // Lista principal de notas/itens
                        if (filteredItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = null,
                                        tint = backgroundContentColor.copy(alpha = 0.45f),
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = if (searchQuery.isNotBlank()) {
                                            strings.emptySearchTitle
                                        } else {
                                            strings.emptyListTitle
                                        },
                                        color = backgroundContentColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                    if (searchQuery.isBlank()) {
                                        Text(
                                            text = strings.emptyListSubtitle,
                                            color = backgroundContentColor.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = onCaptureClipboard,
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = themeConfig.accent,
                                                    contentColor = themeConfig.accentText
                                                )
                                            ) {
                                                Text(
                                                    text = strings.captureNowAction,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    editorModal = EditorModalState(
                                                        editingItemId = null,
                                                        initialText = "",
                                                        initialPinned = false,
                                                        initialLocked = false
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                border = BorderStroke(1.dp, backgroundContentColor.copy(alpha = 0.35f))
                                            ) {
                                                Text(
                                                    text = strings.addManualAction,
                                                    color = backgroundContentColor,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(bottom = 4.dp)
                            ) {
                                items(items = filteredItems, key = { it.id }) { item ->
                                    val isItemMasked = securitySettings.enabled &&
                                        item.locked &&
                                        item.id !in unlockedItemIds
                                    ClipItemCard(
                                        item = item,
                                        isCopied = copiedItemId == item.id,
                                        isMasked = isItemMasked,
                                        protectionEnabled = securitySettings.enabled,
                                        themeConfig = themeConfig,
                                        cardAlpha = windowAlpha,
                                        hasTransparency = hasTransparency,
                                        effectiveTextColor = if (item.pinned) effectivePinnedText else effectiveCardText,
                                        strings = strings,
                                        onCopy = {
                                            if (isItemMasked) {
                                                onRequestNoteUnlock(item.id)
                                            } else {
                                                onCopyItem(item)
                                            }
                                        },
                                        onTogglePin = { onTogglePin(item.id) },
                                        onToggleLock = {
                                            when {
                                                !securitySettings.enabled -> {
                                                    pendingProtectItemId = item.id
                                                    activePanel = ActiveOverlayPanel.SECURITY
                                                }
                                                isItemMasked -> {
                                                    onRequestNoteUnlock(item.id)
                                                }
                                                else -> {
                                                    onToggleItemLock(item.id)
                                                }
                                            }
                                        },
                                        onEdit = {
                                            if (isItemMasked) {
                                                onRequestNoteUnlock(item.id)
                                            } else {
                                                editorModal = EditorModalState(
                                                    editingItemId = item.id,
                                                    initialText = item.text,
                                                    initialPinned = item.pinned,
                                                    initialLocked = item.locked
                                                )
                                            }
                                        },
                                        onDelete = {
                                            if (isItemMasked) {
                                                onRequestNoteUnlock(item.id)
                                            } else {
                                                onDeleteItem(item.id)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                ActiveOverlayPanel.TXT_EDITOR -> {
                    TxtEditorPanel(
                        themeConfig = themeConfig,
                        language = language,
                        localFiles = localTxtFiles,
                        fileName = txtFileName,
                        content = txtContent,
                        isExternal = txtIsExternal,
                        isDirty = txtIsDirty,
                        feedback = txtFeedback,
                        copied = txtCopied,
                        onNewFile = onNewTxtFile,
                        onFileNameChange = onTxtFileNameChange,
                        onContentChange = onTxtContentChange,
                        onSaveFile = onSaveTxtFile,
                        onOpenLocalFile = onOpenLocalTxtFile,
                        onDeleteLocalFile = onDeleteLocalTxtFile,
                        onRequestOpenExternal = onRequestOpenExternalTxt,
                        onRequestExportExternal = onRequestExportExternalTxt,
                        onCopyContent = onCopyTxtContent,
                        onDrag = onDrag,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }

                ActiveOverlayPanel.THEME -> {
                    ThemePanel(
                        currentTheme = themeConfig,
                        language = language,
                        onSelectTheme = onThemeChange,
                        onDrag = onDrag,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }

                ActiveOverlayPanel.SECURITY -> {
                    SecurityPanel(
                        themeConfig = themeConfig,
                        language = language,
                        securitySettings = securitySettings,
                        biometricAvailable = biometricAvailable,
                        onEnableProtection = { password, biometric ->
                            onEnableProtection(password, biometric)
                            val targetId = pendingProtectItemId
                            if (targetId != null) {
                                val targetItem = items.firstOrNull { it.id == targetId }
                                if (targetItem != null && !targetItem.locked) {
                                    onToggleItemLock(targetId)
                                }
                                pendingProtectItemId = null
                            }
                        },
                        onUpdateBiometricOption = onUpdateBiometricOption,
                        onDisableProtection = {
                            pendingProtectItemId = null
                            onDisableProtection()
                        },
                        onDrag = onDrag,
                        onDismiss = {
                            pendingProtectItemId = null
                            activePanel = ActiveOverlayPanel.NONE
                        }
                    )
                }

                ActiveOverlayPanel.SUPPORT -> {
                    SupportPanel(
                        themeConfig = themeConfig,
                        language = language,
                        pixCopied = pixCopied,
                        onCopyPixKey = onCopyPixKey,
                        onOpenMercadoPago = onOpenMercadoPago,
                        onDrag = onDrag,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }

                ActiveOverlayPanel.ABOUT -> {
                    AboutPanel(
                        themeConfig = themeConfig,
                        language = language,
                        availableUpdate = availableUpdate,
                        checkingUpdate = checkingUpdate,
                        downloadingUpdate = downloadingUpdate,
                        downloadProgress = downloadProgress,
                        updateFeedback = updateFeedback,
                        autoUpdateEnabled = autoUpdateEnabled,
                        onAutoUpdateEnabledChange = onAutoUpdateEnabledChange,
                        onCheckUpdate = onCheckUpdate,
                        onInstallUpdate = onInstallUpdate,
                        onDismissUpdate = onDismissUpdate,
                        onOpenGitHub = onOpenGitHub,
                        onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                        onReportFeedback = onReportFeedback,
                        onDrag = onDrag,
                        onDismiss = { activePanel = ActiveOverlayPanel.NONE }
                    )
                }
            }
        }

        // Menu interno renderizado no próprio Box raiz (evita BadTokenException de Popup em Service)
        if (menuExpanded && activePanel == ActiveOverlayPanel.NONE) {
            val menuBgColor = if (themeConfig.background == Color.Black) {
                Color(0xFF101216)
            } else {
                themeConfig.header.copy(alpha = 0.98f)
            }
            val menuTextColor = contrastContentColor(menuBgColor)
            val menuDividerColor = menuTextColor.copy(alpha = 0.16f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        menuExpanded = false
                        languageSubmenuOpen = false
                    }
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 42.dp)
                        .widthIn(min = 184.dp, max = 240.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = menuBgColor,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, menuTextColor.copy(alpha = 0.22f))
                ) {
                    if (!languageSubmenuOpen) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            OverlayMenuOptionRow(
                                icon = Icons.Outlined.Description,
                                label = strings.menuTxtEditor,
                                textColor = menuTextColor,
                                onClick = {
                                    menuExpanded = false
                                    languageSubmenuOpen = false
                                    activePanel = ActiveOverlayPanel.TXT_EDITOR
                                }
                            )
                            HorizontalDivider(color = menuDividerColor)
                            OverlayMenuOptionRow(
                                icon = Icons.Outlined.Palette,
                                label = strings.menuColors,
                                textColor = menuTextColor,
                                onClick = {
                                    menuExpanded = false
                                    languageSubmenuOpen = false
                                    activePanel = ActiveOverlayPanel.THEME
                                }
                            )
                            HorizontalDivider(color = menuDividerColor)
                            OverlayMenuOptionRow(
                                icon = Icons.Outlined.Lock,
                                label = strings.menuSecurity,
                                textColor = menuTextColor,
                                onClick = {
                                    menuExpanded = false
                                    languageSubmenuOpen = false
                                    activePanel = ActiveOverlayPanel.SECURITY
                                }
                            )
                            HorizontalDivider(color = menuDividerColor)
                            OverlayMenuOptionRow(
                                icon = Icons.Outlined.Language,
                                label = strings.menuLanguage,
                                textColor = menuTextColor,
                                onClick = { languageSubmenuOpen = true }
                            )
                            HorizontalDivider(color = menuDividerColor)
                            OverlayMenuOptionRow(
                                icon = Icons.Outlined.FavoriteBorder,
                                label = strings.menuSupport,
                                textColor = menuTextColor,
                                onClick = {
                                    menuExpanded = false
                                    languageSubmenuOpen = false
                                    activePanel = ActiveOverlayPanel.SUPPORT
                                }
                            )
                            HorizontalDivider(color = menuDividerColor)
                            OverlayMenuOptionRow(
                                icon = Icons.Outlined.Info,
                                label = strings.menuAbout,
                                textColor = menuTextColor,
                                onClick = {
                                    menuExpanded = false
                                    languageSubmenuOpen = false
                                    activePanel = ActiveOverlayPanel.ABOUT
                                }
                            )
                        }
                    } else {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { languageSubmenuOpen = false }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = strings.backToClipboard,
                                    tint = menuTextColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.changeLanguageTitle,
                                    color = menuTextColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            HorizontalDivider(color = menuDividerColor)
                            AppLanguage.entries.forEachIndexed { idx, langOption ->
                                val isSelected = langOption == language
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onLanguageChange(langOption)
                                            languageSubmenuOpen = false
                                            menuExpanded = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = langOption.nativeName,
                                        color = if (isSelected) themeConfig.accent else menuTextColor,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = themeConfig.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (idx < AppLanguage.entries.lastIndex) {
                                    HorizontalDivider(color = menuDividerColor)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modal interno de desbloqueio (exibido apenas ao tocar em uma nota marcada com cadeado)
        if (pendingUnlockItemId != null && activePanel == ActiveOverlayPanel.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissNoteUnlock
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { },
                    shape = RoundedCornerShape(16.dp),
                    color = themeConfig.background,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, backgroundContentColor.copy(alpha = 0.22f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = onDismissNoteUnlock,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = strings.close,
                                    tint = CloseButtonRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        LockedNoteUnlockView(
                            themeConfig = themeConfig,
                            strings = strings,
                            biometricEnabled = securitySettings.biometricEnabled && biometricAvailable,
                            unlockError = unlockError,
                            onUnlockWithPassword = onUnlockNoteWithPassword,
                            onRequestBiometricUnlock = onRequestBiometricUnlock,
                            onClearError = onClearUnlockError,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Modal interno de inclusão / edição (renderizado no Box raiz, nunca AlertDialog)
        val currentEditor = editorModal
        if (currentEditor != null && activePanel == ActiveOverlayPanel.NONE) {
            ItemEditorOverlay(
                modal = currentEditor,
                protectionEnabled = securitySettings.enabled,
                themeConfig = themeConfig,
                strings = strings,
                onDismiss = { editorModal = null },
                onSave = { text, pinned, locked ->
                    if (currentEditor.editingItemId == null) {
                        onAddItem(text, pinned, locked)
                    } else {
                        onEditItem(currentEditor.editingItemId, text, pinned, locked)
                    }
                    editorModal = null
                }
            )
        }

        // Confirmação interna para limpar itens não fixados
        if (clearConfirmVisible && activePanel == ActiveOverlayPanel.NONE) {
            ClearUnpinnedConfirmOverlay(
                themeConfig = themeConfig,
                strings = strings,
                onDismiss = { clearConfirmVisible = false },
                onConfirm = {
                    clearConfirmVisible = false
                    onClearUnpinned()
                }
            )
        }

        // Borda inferior dedicada para redimensionamento vertical
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(16.dp)
                .padding(horizontal = 28.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onResizeEdge(0f, dragAmount.y, false, false)
                    }
                }
        )

        // Alça de redimensionamento no canto inferior direito
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(26.dp)
                .height(19.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onResize(dragAmount.x, dragAmount.y)
                    }
                },
            contentAlignment = Alignment.BottomEnd
        ) {
            Canvas(
                modifier = Modifier
                    .padding(end = 6.dp, bottom = 5.dp)
                    .size(10.dp)
            ) {
                val gripColor = backgroundContentColor.copy(alpha = 0.55f)
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.35f, size.height),
                    end = Offset(size.width, size.height * 0.35f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = gripColor,
                    start = Offset(size.width * 0.72f, size.height),
                    end = Offset(size.width, size.height * 0.72f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun TxtEditorPanel(
    themeConfig: ClipboardThemeConfig,
    language: AppLanguage,
    localFiles: List<LocalTxtFile>,
    fileName: String,
    content: String,
    isExternal: Boolean,
    isDirty: Boolean,
    feedback: String?,
    copied: Boolean,
    onNewFile: () -> Unit,
    onFileNameChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSaveFile: () -> Unit,
    onOpenLocalFile: (String) -> Unit,
    onDeleteLocalFile: (String) -> Unit,
    onRequestOpenExternal: () -> Unit,
    onRequestExportExternal: () -> Unit,
    onCopyContent: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = remember(language) { AppLocalization.strings(language) }
    val contentColor = contrastContentColor(themeConfig.background)
    val secondaryColor = contentColor.copy(alpha = 0.72f)
    val actionContentColor = contrastContentColor(themeConfig.actionSurface)
    var filesListVisible by remember { mutableStateOf(false) }

    val lineCount = remember(content) { if (content.isEmpty()) 0 else content.count { it == '\n' } + 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeConfig.background.copy(alpha = 0.96f))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SubpanelHeader(
            title = if (isDirty) "${strings.txtEditorTitle} •" else strings.txtEditorTitle,
            themeConfig = themeConfig,
            closeDescription = strings.backToClipboard,
            onDrag = onDrag,
            onDismiss = onDismiss
        )

        // Barra de ações do editor TXT
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(themeConfig.actionSurface)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = {
                        filesListVisible = false
                        onNewFile()
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = strings.txtNewFileDesc,
                        tint = actionContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { filesListVisible = !filesListVisible },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = strings.txtFilesListDesc,
                        tint = if (filesListVisible) themeConfig.accent else actionContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onSaveFile,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = strings.txtSaveFileDesc,
                        tint = themeConfig.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onRequestExportExternal,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = strings.txtExportFileDesc,
                        tint = actionContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            IconButton(
                onClick = onCopyContent,
                enabled = content.isNotEmpty(),
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = strings.txtCopyAllDesc,
                    tint = when {
                        copied -> CopiedSuccessGreen
                        content.isNotEmpty() -> actionContentColor
                        else -> actionContentColor.copy(alpha = 0.35f)
                    },
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        if (feedback != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = themeConfig.accent.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, themeConfig.accent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = feedback,
                    color = contentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (filesListVisible) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 170.dp),
                shape = RoundedCornerShape(12.dp),
                color = themeConfig.card,
                border = BorderStroke(1.dp, contentColor.copy(alpha = 0.20f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            filesListVisible = false
                            onRequestOpenExternal()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, themeConfig.accent.copy(alpha = 0.7f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = themeConfig.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.txtOpenDeviceAction,
                            color = contentColor,
                            fontSize = 11.5f.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (localFiles.isEmpty()) {
                        Text(
                            text = strings.txtNoSavedFiles,
                            color = secondaryColor,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(items = localFiles, key = { it.name }) { file ->
                                val isActive = !isExternal && file.name == fileName
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isActive) {
                                                themeConfig.accent.copy(alpha = 0.20f)
                                            } else {
                                                themeConfig.background.copy(alpha = 0.55f)
                                            }
                                        )
                                        .clickable {
                                            filesListVisible = false
                                            onOpenLocalFile(file.name)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Description,
                                            contentDescription = null,
                                            tint = if (isActive) themeConfig.accent else secondaryColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = file.name,
                                            color = contentColor,
                                            fontSize = 12.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteLocalFile(file.name) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = strings.deleteItemDesc,
                                            tint = CloseButtonRed.copy(alpha = 0.85f),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nome do arquivo .txt
        if (isExternal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(themeConfig.card)
                    .border(1.dp, themeConfig.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = fileName,
                    color = contentColor,
                    fontSize = 12.5f.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.txtExternalBadge,
                    color = themeConfig.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            OutlinedTextField(
                value = fileName,
                onValueChange = onFileNameChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = strings.txtFileNameLabel,
                        fontSize = 12.sp,
                        color = secondaryColor
                    )
                },
                textStyle = TextStyle(
                    fontSize = 12.5f.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = contentColor
                ),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = themeConfig.accent,
                    unfocusedBorderColor = contentColor.copy(alpha = 0.25f),
                    focusedContainerColor = themeConfig.card,
                    unfocusedContainerColor = themeConfig.card,
                    cursorColor = themeConfig.accent
                )
            )
        }

        // Área principal de edição de texto simples
        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = {
                Text(
                    text = strings.txtContentPlaceholder,
                    fontSize = 12.sp,
                    color = secondaryColor
                )
            },
            textStyle = TextStyle(
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontFamily = FontFamily.Monospace,
                color = contentColor
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themeConfig.accent,
                unfocusedBorderColor = contentColor.copy(alpha = 0.22f),
                focusedContainerColor = themeConfig.card,
                unfocusedContainerColor = themeConfig.card,
                cursorColor = themeConfig.accent
            )
        )

        // Rodapé com contagem de linhas e caracteres
        Text(
            text = String.format(strings.txtStatsFormat, lineCount, content.length),
            color = secondaryColor,
            fontSize = 10.5f.sp,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun SubpanelHeader(
    title: String,
    themeConfig: ClipboardThemeConfig,
    closeDescription: String,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val headerContentColor = contrastContentColor(themeConfig.header)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(themeConfig.header)
            .padding(start = 10.dp, end = 4.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = headerContentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = closeDescription,
                tint = CloseButtonRed,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LockedNoteUnlockView(
    themeConfig: ClipboardThemeConfig,
    strings: AppStrings,
    biometricEnabled: Boolean,
    unlockError: String?,
    onUnlockWithPassword: (String) -> Unit,
    onRequestBiometricUnlock: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordInput by remember { mutableStateOf("") }
    val contentColor = contrastContentColor(themeConfig.background)
    val secondaryColor = contentColor.copy(alpha = 0.75f)
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(biometricEnabled) {
        if (!biometricEnabled) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(themeConfig.accent.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = themeConfig.accent,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = strings.lockedNoteTitle,
            color = contentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = strings.lockedNoteSubtitle,
            color = secondaryColor,
            fontSize = 11.5f.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center
        )

        if (biometricEnabled) {
            Button(
                onClick = onRequestBiometricUnlock,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeConfig.accent,
                    contentColor = themeConfig.accentText
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.unlockWithBiometrics,
                    fontSize = 12.5f.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        OutlinedTextField(
            value = passwordInput,
            onValueChange = {
                passwordInput = it
                if (unlockError != null) onClearError()
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            placeholder = {
                Text(
                    text = strings.unlockPasswordPlaceholder,
                    fontSize = 12.sp,
                    color = secondaryColor
                )
            },
            textStyle = TextStyle(fontSize = 13.sp, color = contentColor),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themeConfig.accent,
                unfocusedBorderColor = contentColor.copy(alpha = 0.28f),
                focusedContainerColor = themeConfig.card,
                unfocusedContainerColor = themeConfig.card,
                cursorColor = themeConfig.accent
            )
        )

        if (unlockError != null) {
            Text(
                text = unlockError,
                color = CloseButtonRed,
                fontSize = 11.5f.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = { onUnlockWithPassword(passwordInput) },
            enabled = passwordInput.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (biometricEnabled) themeConfig.actionSurface else themeConfig.accent,
                contentColor = if (biometricEnabled) themeConfig.actionSurfaceText else themeConfig.accentText
            )
        ) {
            Text(
                text = strings.unlockAction,
                fontSize = 12.5f.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SecurityPanel(
    themeConfig: ClipboardThemeConfig,
    language: AppLanguage,
    securitySettings: SecuritySettings,
    biometricAvailable: Boolean,
    onEnableProtection: (password: String, biometricEnabled: Boolean) -> Unit,
    onUpdateBiometricOption: (biometricEnabled: Boolean) -> Unit,
    onDisableProtection: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = remember(language) { AppLocalization.strings(language) }
    val contentColor = contrastContentColor(themeConfig.background)
    val secondaryColor = contentColor.copy(alpha = 0.76f)
    val cardColor = if (themeConfig.background.luminance() > 0.5f) {
        themeConfig.header.copy(alpha = 0.92f)
    } else {
        Color(0xFF1A1E24).copy(alpha = 0.94f)
    }
    val cardBorderColor = contentColor.copy(alpha = 0.16f)

    var password by remember(securitySettings.enabled) { mutableStateOf("") }
    var confirmPassword by remember(securitySettings.enabled) { mutableStateOf("") }
    var biometricChecked by remember(securitySettings.biometricEnabled, biometricAvailable) {
        mutableStateOf(
            if (securitySettings.enabled) securitySettings.biometricEnabled else biometricAvailable
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeConfig.background.copy(alpha = 0.96f))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubpanelHeader(
            title = strings.securityTitle,
            themeConfig = themeConfig,
            closeDescription = strings.backToClipboard,
            onDrag = onDrag,
            onDismiss = onDismiss
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (securitySettings.enabled) CopiedSuccessGreen else secondaryColor
                                )
                        )
                        Text(
                            text = if (securitySettings.enabled) {
                                strings.securityStatusActive
                            } else {
                                strings.securityStatusInactive
                            },
                            color = contentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = strings.securityDescription,
                        color = secondaryColor,
                        fontSize = 11.5f.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.securityBiometricLabel,
                            color = contentColor,
                            fontSize = 12.5f.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (!biometricAvailable) {
                            Text(
                                text = strings.securityBiometricUnavailableHint,
                                color = secondaryColor,
                                fontSize = 10.5f.sp
                            )
                        }
                    }
                    Switch(
                        checked = biometricChecked && biometricAvailable,
                        enabled = biometricAvailable,
                        onCheckedChange = { checked ->
                            biometricChecked = checked
                            if (securitySettings.enabled) {
                                onUpdateBiometricOption(checked)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = contrastContentColor(themeConfig.accent),
                            checkedTrackColor = themeConfig.accent
                        )
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (securitySettings.enabled) {
                            strings.securityNewPasswordLabel
                        } else {
                            strings.securityPasswordLabel
                        },
                        color = contentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = {
                            Text(
                                text = strings.securityPasswordPlaceholder,
                                fontSize = 12.sp,
                                color = secondaryColor
                            )
                        },
                        textStyle = TextStyle(fontSize = 13.sp, color = contentColor),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeConfig.accent,
                            unfocusedBorderColor = contentColor.copy(alpha = 0.28f),
                            focusedContainerColor = themeConfig.background.copy(alpha = 0.72f),
                            unfocusedContainerColor = themeConfig.background.copy(alpha = 0.72f),
                            cursorColor = themeConfig.accent
                        )
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = {
                            Text(
                                text = strings.securityConfirmPasswordLabel,
                                fontSize = 12.sp,
                                color = secondaryColor
                            )
                        },
                        textStyle = TextStyle(fontSize = 13.sp, color = contentColor),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeConfig.accent,
                            unfocusedBorderColor = contentColor.copy(alpha = 0.28f),
                            focusedContainerColor = themeConfig.background.copy(alpha = 0.72f),
                            unfocusedContainerColor = themeConfig.background.copy(alpha = 0.72f),
                            cursorColor = themeConfig.accent
                        )
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError ?: "",
                            color = CloseButtonRed,
                            fontSize = 11.5f.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            when {
                                password.length < SecurityManager.MIN_PASSWORD_LENGTH -> {
                                    validationError = strings.securityPasswordTooShort
                                }
                                password != confirmPassword -> {
                                    validationError = strings.securityPasswordMismatch
                                }
                                else -> {
                                    onEnableProtection(password, biometricChecked)
                                    password = ""
                                    confirmPassword = ""
                                    validationError = null
                                    onDismiss()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeConfig.accent,
                            contentColor = themeConfig.accentText
                        )
                    ) {
                        Text(
                            text = if (securitySettings.enabled) {
                                strings.securityUpdatePasswordAction
                            } else {
                                strings.securityEnableAction
                            },
                            fontSize = 12.5f.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (securitySettings.enabled) {
                        OutlinedButton(
                            onClick = {
                                onDisableProtection()
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            border = BorderStroke(1.dp, CloseButtonRed.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = strings.securityDisableAction,
                                color = CloseButtonRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipItemCard(
    item: ClipItem,
    isCopied: Boolean,
    isMasked: Boolean,
    protectionEnabled: Boolean,
    themeConfig: ClipboardThemeConfig,
    cardAlpha: Float,
    hasTransparency: Boolean,
    effectiveTextColor: Color,
    strings: AppStrings,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleLock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val baseCardColor = if (item.pinned) themeConfig.pinnedCard else themeConfig.card
    val isMarkedProtected = item.locked && protectionEnabled
    val borderColor = when {
        isCopied -> CopiedSuccessGreen
        item.pinned || isMarkedProtected -> themeConfig.accent.copy(alpha = 0.75f)
        else -> effectiveTextColor.copy(alpha = if (hasTransparency) 0.25f else 0.12f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onCopy),
        shape = RoundedCornerShape(12.dp),
        color = baseCardColor.copy(alpha = cardAlpha),
        border = BorderStroke(if (item.pinned || isCopied || isMarkedProtected) 1.3.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isMasked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = strings.protectedLabel,
                        tint = themeConfig.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "••••••••••  (${strings.protectedHiddenHint})",
                        color = effectiveTextColor.copy(alpha = 0.78f),
                        fontSize = 12.5f.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    text = item.text,
                    color = effectiveTextColor,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    style = if (hasTransparency) {
                        val outline = outlineColorFor(effectiveTextColor)
                        TextStyle(
                            shadow = Shadow(
                                color = outline.copy(alpha = 0.85f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 5f
                            )
                        )
                    } else {
                        TextStyle.Default
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCopied) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CopiedSuccessGreen.copy(alpha = 0.20f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = CopiedSuccessGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = strings.copiedBadge,
                                color = CopiedSuccessGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (item.pinned) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(themeConfig.accent.copy(alpha = 0.22f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = null,
                                tint = themeConfig.accent,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = strings.pinnedLabel,
                                color = themeConfig.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (isMarkedProtected && !isCopied) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(themeConfig.accent.copy(alpha = 0.16f))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = themeConfig.accent,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = strings.protectedLabel,
                                color = themeConfig.accent,
                                fontSize = 9.5f.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleLock,
                        modifier = Modifier.size(26.dp)
                    ) {
                        ContrastOutlinedIcon(
                            imageVector = if (isMarkedProtected) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = if (isMarkedProtected) strings.unprotectItemDesc else strings.protectItemDesc,
                            tint = if (isMarkedProtected) themeConfig.accent else effectiveTextColor.copy(alpha = 0.65f),
                            outlined = hasTransparency,
                            iconSize = 14.dp
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(26.dp)
                    ) {
                        ContrastOutlinedIcon(
                            imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = strings.copiedBadge,
                            tint = if (isCopied) CopiedSuccessGreen else effectiveTextColor.copy(alpha = 0.78f),
                            outlined = hasTransparency,
                            iconSize = 15.dp
                        )
                    }
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.size(26.dp)
                    ) {
                        ContrastOutlinedIcon(
                            imageVector = if (item.pinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (item.pinned) strings.unpinItemDesc else strings.pinItemDesc,
                            tint = if (item.pinned) themeConfig.accent else effectiveTextColor.copy(alpha = 0.78f),
                            outlined = hasTransparency,
                            iconSize = 15.dp
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(26.dp)
                    ) {
                        ContrastOutlinedIcon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = strings.editItemDesc,
                            tint = effectiveTextColor.copy(alpha = 0.78f),
                            outlined = hasTransparency,
                            iconSize = 15.dp
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(26.dp)
                    ) {
                        ContrastOutlinedIcon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = strings.deleteItemDesc,
                            tint = CloseButtonRed.copy(alpha = 0.88f),
                            outlined = hasTransparency,
                            iconSize = 16.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemEditorOverlay(
    modal: EditorModalState,
    protectionEnabled: Boolean,
    themeConfig: ClipboardThemeConfig,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (text: String, pinned: Boolean, locked: Boolean) -> Unit
) {
    var draftText by remember(modal) { mutableStateOf(modal.initialText) }
    var draftPinned by remember(modal) { mutableStateOf(modal.initialPinned) }
    var draftLocked by remember(modal) { mutableStateOf(modal.initialLocked) }
    val focusRequester = remember { FocusRequester() }
    val panelColor = themeConfig.background
    val contentColor = contrastContentColor(panelColor)

    LaunchedEffect(modal) {
        runCatching { focusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { },
            shape = RoundedCornerShape(16.dp),
            color = panelColor,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.22f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (modal.editingItemId == null) {
                            strings.addEditorTitle
                        } else {
                            strings.editEditorTitle
                        },
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancelAction,
                            tint = CloseButtonRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 90.dp, max = 160.dp)
                        .focusRequester(focusRequester),
                    placeholder = {
                        Text(
                            text = strings.editorPlaceholder,
                            fontSize = 12.sp,
                            color = contentColor.copy(alpha = 0.55f)
                        )
                    },
                    textStyle = TextStyle(
                        fontSize = 13.sp,
                        color = contentColor,
                        lineHeight = 18.sp
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeConfig.accent,
                        unfocusedBorderColor = contentColor.copy(alpha = 0.28f),
                        focusedContainerColor = themeConfig.card,
                        unfocusedContainerColor = themeConfig.card,
                        cursorColor = themeConfig.accent
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { draftPinned = !draftPinned }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (draftPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = null,
                            tint = if (draftPinned) themeConfig.accent else contentColor.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.pinOnSaveLabel,
                            color = contentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = draftPinned,
                        onCheckedChange = { draftPinned = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = contrastContentColor(themeConfig.accent),
                            checkedTrackColor = themeConfig.accent
                        )
                    )
                }

                if (protectionEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { draftLocked = !draftLocked }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (draftLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = if (draftLocked) themeConfig.accent else contentColor.copy(alpha = 0.75f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.protectOnSaveLabel,
                                color = contentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Switch(
                            checked = draftLocked,
                            onCheckedChange = { draftLocked = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = contrastContentColor(themeConfig.accent),
                                checkedTrackColor = themeConfig.accent
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = strings.cancelAction,
                            color = contentColor,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(draftText, draftPinned, draftLocked) },
                        enabled = draftText.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeConfig.accent,
                            contentColor = themeConfig.accentText
                        )
                    ) {
                        Text(
                            text = strings.saveAction,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClearUnpinnedConfirmOverlay(
    themeConfig: ClipboardThemeConfig,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val contentColor = contrastContentColor(themeConfig.background)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { },
            shape = RoundedCornerShape(16.dp),
            color = themeConfig.background,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.22f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.clearConfirmTitle,
                    color = contentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.clearConfirmMessage,
                    color = contentColor.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = strings.cancelAction,
                            color = contentColor,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CloseButtonRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = strings.clearConfirmAction,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayMenuOptionRow(
    icon: ImageVector,
    label: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactOpacitySlider(
    opacity: Float,
    activeColor: Color,
    inactiveColor: Color,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = opacity.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = modifier.height(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val isCompact = maxWidth < 56.dp
        val canvasWidth = maxWidth.coerceAtMost(120.dp)

        Canvas(
            modifier = Modifier
                .width(canvasWidth)
                .height(22.dp)
                .pointerInput(isCompact) {
                    detectTapGestures { offset ->
                        if (isCompact) {
                            onOpacityChange(1f)
                        } else {
                            val thumbRadius = 6.dp.toPx()
                            val usable = (size.width - 2f * thumbRadius).coerceAtLeast(1f)
                            val fraction = ((offset.x - thumbRadius) / usable).coerceIn(0f, 1f)
                            onOpacityChange(fraction)
                        }
                    }
                }
                .pointerInput(isCompact) {
                    if (!isCompact) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val thumbRadius = 6.dp.toPx()
                            val usable = (size.width - 2f * thumbRadius).coerceAtLeast(1f)
                            val fraction = ((change.position.x - thumbRadius) / usable).coerceIn(0f, 1f)
                            onOpacityChange(fraction)
                        }
                    }
                }
        ) {
            val thumbRadius = 6.dp.toPx().coerceAtMost(size.width / 2f)
            val centerY = size.height / 2f
            val trackStart = thumbRadius
            val trackEnd = (size.width - thumbRadius).coerceAtLeast(trackStart)
            if (isCompact && trackEnd <= trackStart + 2f) {
                val centerX = size.width / 2f
                drawCircle(color = Color.White, radius = thumbRadius, center = Offset(centerX, centerY))
                drawCircle(
                    color = activeColor,
                    radius = (thumbRadius - 1.5.dp.toPx()).coerceAtLeast(1f),
                    center = Offset(centerX, centerY)
                )
            } else {
                val thumbX = trackStart + (trackEnd - trackStart) * clamped
                val strokeWidth = if (isCompact) 2.6.dp.toPx() else 3.dp.toPx()
                drawLine(
                    color = inactiveColor,
                    start = Offset(trackStart, centerY),
                    end = Offset(trackEnd, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = activeColor,
                    start = Offset(trackStart, centerY),
                    end = Offset(thumbX, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(color = Color.White, radius = thumbRadius, center = Offset(thumbX, centerY))
                drawCircle(
                    color = activeColor,
                    radius = (thumbRadius - 1.6.dp.toPx()).coerceAtLeast(1f),
                    center = Offset(thumbX, centerY)
                )
            }
        }
    }
}

@Composable
private fun ContrastOutlinedText(
    text: String,
    color: Color,
    outlined: Boolean,
    fontSizeSp: Float,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    overflow: TextOverflow = TextOverflow.Clip,
    strokeWidthPx: Float = 3.2f
) {
    val baseStyle = TextStyle(
        fontSize = fontSizeSp.sp,
        fontWeight = fontWeight
    )
    if (!outlined) {
        Text(
            text = text,
            color = color,
            style = baseStyle,
            maxLines = 1,
            overflow = overflow,
            modifier = modifier
        )
    } else {
        val borderColor = outlineColorFor(color)
        Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
            Text(
                text = text,
                color = borderColor.copy(alpha = 0.9f),
                style = baseStyle.copy(
                    drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round),
                    shadow = Shadow(
                        color = borderColor.copy(alpha = 0.8f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 5f
                    )
                ),
                maxLines = 1,
                overflow = overflow
            )
            Text(
                text = text,
                color = color,
                style = baseStyle,
                maxLines = 1,
                overflow = overflow
            )
        }
    }
}

@Composable
private fun ContrastOutlinedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    tint: Color,
    outlined: Boolean,
    iconSize: Dp,
    modifier: Modifier = Modifier
) {
    if (!outlined) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.size(iconSize)
        )
    } else {
        val borderColor = outlineColorFor(tint).copy(alpha = 0.88f)
        Box(
            modifier = modifier.size(iconSize + 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector, null, tint = borderColor, modifier = Modifier.size(iconSize).offset(x = (-1).dp))
            Icon(imageVector, null, tint = borderColor, modifier = Modifier.size(iconSize).offset(x = 1.dp))
            Icon(imageVector, null, tint = borderColor, modifier = Modifier.size(iconSize).offset(y = (-1).dp))
            Icon(imageVector, null, tint = borderColor, modifier = Modifier.size(iconSize).offset(y = 1.dp))
            Icon(imageVector, contentDescription, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun SupportPanel(
    themeConfig: ClipboardThemeConfig,
    language: AppLanguage,
    pixCopied: Boolean,
    onCopyPixKey: () -> Unit,
    onOpenMercadoPago: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = remember(language) { AppLocalization.strings(language) }
    val contentColor = contrastContentColor(themeConfig.background)
    val secondaryTextColor = contentColor.copy(alpha = 0.78f)
    val cardColor = if (themeConfig.background.luminance() > 0.5f) {
        themeConfig.header.copy(alpha = 0.92f)
    } else {
        Color(0xFF1A1E24).copy(alpha = 0.94f)
    }
    val cardBorderColor = contentColor.copy(alpha = 0.16f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeConfig.background.copy(alpha = 0.96f))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubpanelHeader(
            title = strings.supportTitle,
            themeConfig = themeConfig,
            closeDescription = strings.backToClipboard,
            onDrag = onDrag,
            onDismiss = onDismiss
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(contentColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.88f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = strings.supportHeroTitle,
                        color = contentColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.supportIntroText,
                        color = secondaryTextColor,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pix_logo),
                            contentDescription = "Pix",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = strings.supportPixTitle,
                            color = contentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = strings.supportPixKeyLabel,
                        color = secondaryTextColor,
                        fontSize = 11.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(themeConfig.background.copy(alpha = 0.72f))
                            .border(1.dp, cardBorderColor, RoundedCornerShape(10.dp))
                            .clickable(onClick = onCopyPixKey)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = FloatingClipboardService.SUPPORT_PIX_KEY,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (pixCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = strings.supportCopyPixAction,
                            tint = if (pixCopied) PixActionColor else secondaryTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Button(
                        onClick = onCopyPixKey,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PixActionColor,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (pixCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (pixCopied) strings.supportPixCopiedFeedback else strings.supportCopyPixAction,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_mercadopago_logo),
                            contentDescription = "Mercado Pago",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = strings.supportMercadoPagoTitle,
                            color = contentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = strings.supportMercadoPagoDesc,
                        color = secondaryTextColor,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Button(
                        onClick = onOpenMercadoPago,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MercadoPagoActionColor,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.supportMercadoPagoAction,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = strings.supportFooterNote,
                color = secondaryTextColor,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ThemePanel(
    currentTheme: ClipboardThemeConfig,
    language: AppLanguage,
    onSelectTheme: (ClipboardThemeConfig) -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = remember(language) { AppLocalization.strings(language) }
    val contentColor = contrastContentColor(currentTheme.background)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubpanelHeader(
            title = strings.colorsTitle,
            themeConfig = currentTheme,
            closeDescription = strings.backToClipboard,
            onDrag = onDrag,
            onDismiss = onDismiss
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClipboardThemeRepository.presets.forEach { preset ->
                    val config = preset.config
                    val selected = config == currentTheme
                    val presetTextColor = contrastContentColor(config.background)
                    val localizedPresetName = AppLocalization.presetName(preset.id, preset.name, language)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTheme(config) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) config.accent else contentColor.copy(alpha = 0.25f)
                        ),
                        color = config.background
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(config.accent)
                            )
                            Text(
                                text = localizedPresetName,
                                color = presetTextColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            ColorSwatchGroup(
                title = strings.windowBackground,
                colors = ClipboardThemeRepository.backgroundSwatches,
                selectedColor = currentTheme.background,
                labelColor = contentColor,
                onSelect = { selected ->
                    val adjustedHeader = if (selected == Color.Black) {
                        Color.Black
                    } else if (selected.luminance() > 0.5f) {
                        Color(
                            red = (selected.red * 0.94f).coerceIn(0f, 1f),
                            green = (selected.green * 0.94f).coerceIn(0f, 1f),
                            blue = (selected.blue * 0.94f).coerceIn(0f, 1f),
                            alpha = 1f
                        )
                    } else {
                        Color(
                            red = (selected.red * 0.80f).coerceIn(0f, 1f),
                            green = (selected.green * 0.80f).coerceIn(0f, 1f),
                            blue = (selected.blue * 0.80f).coerceIn(0f, 1f),
                            alpha = 1f
                        )
                    }
                    onSelectTheme(
                        currentTheme.copy(
                            background = selected,
                            header = adjustedHeader
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = strings.itemCardLabel,
                colors = ClipboardThemeRepository.cardSwatches,
                selectedColor = currentTheme.card,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            card = selected,
                            cardText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = strings.pinnedCardLabel,
                colors = ClipboardThemeRepository.pinnedCardSwatches,
                selectedColor = currentTheme.pinnedCard,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            pinnedCard = selected,
                            pinnedCardText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = strings.actionButtonsLabel,
                colors = ClipboardThemeRepository.actionSurfaceSwatches,
                selectedColor = currentTheme.actionSurface,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            actionSurface = selected,
                            actionSurfaceText = contrastContentColor(selected)
                        )
                    )
                }
            )

            ColorSwatchGroup(
                title = strings.accentColorLabel,
                colors = ClipboardThemeRepository.accentSwatches,
                selectedColor = currentTheme.accent,
                labelColor = contentColor,
                onSelect = { selected ->
                    onSelectTheme(
                        currentTheme.copy(
                            accent = selected,
                            accentText = contrastContentColor(selected)
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun ColorSwatchGroup(
    title: String,
    colors: List<Color>,
    selectedColor: Color,
    labelColor: Color,
    onSelect: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = labelColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            colors.forEach { swatch ->
                val isSelected = swatch == selectedColor
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) labelColor else labelColor.copy(alpha = 0.28f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(swatch) }
                )
            }
        }
    }
}

@Composable
private fun AboutPanel(
    themeConfig: ClipboardThemeConfig,
    language: AppLanguage,
    availableUpdate: UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    downloadProgress: Int,
    updateFeedback: String?,
    autoUpdateEnabled: Boolean,
    onAutoUpdateEnabledChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (UpdateInfo) -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onReportFeedback: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = remember(language) { AppLocalization.strings(language) }
    val formattedVersion = remember(context, BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME) {
        context.formatAppVersionNameAndCode()
    }
    val contentColor = contrastContentColor(themeConfig.background)
    val secondaryTextColor = contentColor.copy(alpha = 0.78f)

    var historyExpanded by remember { mutableStateOf(false) }
    var loadingHistory by remember { mutableStateOf(false) }
    var changelogEntries by remember(language) {
        mutableStateOf(UpdateChecker.loadCachedVersionHistory(context, language))
    }

    LaunchedEffect(historyExpanded, language) {
        if (historyExpanded) {
            loadingHistory = true
            changelogEntries = UpdateChecker.fetchVersionHistory(context, language)
            loadingHistory = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeConfig.background.copy(alpha = 0.96f))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubpanelHeader(
            title = strings.aboutTitle,
            themeConfig = themeConfig,
            closeDescription = strings.backToClipboard,
            onDrag = onDrag,
            onDismiss = onDismiss
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_about_logo),
                    contentDescription = strings.appLogoDesc,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(92.dp)
                )
                Text(
                    text = "ClipFloat",
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${strings.versionPrefix} $formattedVersion",
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AboutActionRow(
                    label = strings.githubLabel,
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onOpenGitHub,
                    leadingIcon = { tint -> GitHubOutlineIcon(tint = tint) }
                )

                AboutActionRow(
                    label = strings.sendFeedbackLabel,
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onReportFeedback,
                    vector = Icons.Outlined.Email
                )

                AboutActionRow(
                    label = strings.privacyPolicyLabel,
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    onClick = onOpenPrivacyPolicy,
                    vector = Icons.Outlined.Policy
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onAutoUpdateEnabledChange(!autoUpdateEnabled) }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.autoCheckLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoUpdateEnabled,
                        onCheckedChange = onAutoUpdateEnabledChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = contrastContentColor(themeConfig.accent),
                            checkedTrackColor = themeConfig.accent
                        )
                    )
                }

                AboutActionRow(
                    label = when {
                        downloadingUpdate -> String.format(strings.downloadingUpdateFormat, downloadProgress)
                        checkingUpdate -> strings.checkingUpdatesLabel
                        else -> strings.checkUpdateLabel
                    },
                    textColor = contentColor,
                    iconTint = secondaryTextColor,
                    enabled = !checkingUpdate && !downloadingUpdate,
                    onClick = onCheckUpdate,
                    vector = Icons.Outlined.SystemUpdate
                )
            }

            if (availableUpdate != null && !downloadingUpdate) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeConfig.accent.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = String.format(strings.newVersionFormat, availableUpdate.latestVersion),
                        color = contentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.updateAction,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeConfig.accent,
                            modifier = Modifier
                                .clickable { onInstallUpdate(availableUpdate) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        Text(
                            text = strings.ignoreAction,
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            modifier = Modifier
                                .clickable { onDismissUpdate() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (updateFeedback != null) {
                Text(
                    text = updateFeedback,
                    fontSize = 12.sp,
                    color = themeConfig.accent
                )
            }

            HorizontalDivider(color = contentColor.copy(alpha = 0.20f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { historyExpanded = !historyExpanded }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.versionHistoryTitle,
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Icon(
                    imageVector = if (historyExpanded) {
                        Icons.Default.ExpandLess
                    } else {
                        Icons.Default.ExpandMore
                    },
                    contentDescription = strings.versionHistoryTitle,
                    tint = secondaryTextColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (historyExpanded) {
                if (loadingHistory) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = themeConfig.accent
                        )
                        Text(
                            text = strings.loadingVersionHistory,
                            color = secondaryTextColor,
                            fontSize = 11.sp
                        )
                    }
                }
                changelogEntries.forEach { entry ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = entry.version,
                            color = contentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        entry.notes.forEach { note ->
                            Text(
                                text = "• $note",
                                color = secondaryTextColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.amsi72),
                    contentDescription = "Amsi72",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = strings.madeWithLoveForCommunityBy,
                    color = contentColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "AMSI72",
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = contentColor.copy(alpha = 0.55f)
                )
                Text(
                    text = "© 2026 Amsi72.",
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.allRightsReserved,
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AboutActionRow(
    label: String,
    textColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
    vector: ImageVector? = null,
    leadingIcon: (@Composable (Color) -> Unit)? = null
) {
    val effectiveTextColor = if (enabled) textColor else textColor.copy(alpha = 0.45f)
    val effectiveIconTint = if (enabled) iconTint else iconTint.copy(alpha = 0.45f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon(effectiveIconTint)
        } else if (vector != null) {
            Icon(
                imageVector = vector,
                contentDescription = null,
                tint = effectiveIconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = effectiveTextColor
        )
    }
}

@Composable
private fun GitHubOutlineIcon(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        val path = Path().apply {
            moveTo(w * 0.36f, h * 0.86f)
            lineTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.22f, h * 0.75f, w * 0.19f, h * 0.65f, w * 0.19f, h * 0.65f)
            cubicTo(w * 0.16f, h * 0.59f, w * 0.13f, h * 0.57f, w * 0.13f, h * 0.57f)
            moveTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.24f, h * 0.69f, w * 0.20f, h * 0.59f, w * 0.20f, h * 0.48f)
            cubicTo(w * 0.20f, h * 0.41f, w * 0.23f, h * 0.35f, w * 0.27f, h * 0.31f)
            lineTo(w * 0.25f, h * 0.19f)
            lineTo(w * 0.37f, h * 0.24f)
            cubicTo(w * 0.45f, h * 0.22f, w * 0.55f, h * 0.22f, w * 0.63f, h * 0.24f)
            lineTo(w * 0.75f, h * 0.19f)
            lineTo(w * 0.73f, h * 0.31f)
            cubicTo(w * 0.77f, h * 0.35f, w * 0.80f, h * 0.41f, w * 0.80f, h * 0.48f)
            cubicTo(w * 0.80f, h * 0.59f, w * 0.76f, h * 0.69f, w * 0.64f, h * 0.72f)
            lineTo(w * 0.64f, h * 0.86f)
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

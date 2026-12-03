package org.bakasu.bakasu.ui.screen.main

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.system.Os
import android.widget.Toast
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.MenuBook
import androidx.compose.material.icons.twotone.Android
import androidx.compose.material.icons.twotone.Block
import androidx.compose.material.icons.twotone.DeveloperBoard
import androidx.compose.material.icons.twotone.Error
import androidx.compose.material.icons.twotone.Extension
import androidx.compose.material.icons.twotone.FilterList
import androidx.compose.material.icons.twotone.Group
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Memory
import androidx.compose.material.icons.twotone.PowerSettingsNew
import androidx.compose.material.icons.twotone.Security
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.Smartphone
import androidx.compose.material.icons.twotone.Tag
import androidx.compose.material.icons.twotone.TaskAlt
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.twotone.VolunteerActivism
import androidx.compose.material.icons.twotone.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.bakasu.bakasu.BuildConfig
import org.bakasu.bakasu.Natives.KernelPatchImplementation
import org.bakasu.bakasu.R
import org.bakasu.bakasu.R.string as Strings
import org.bakasu.bakasu.domain.model.HomeSystemInfo
import org.bakasu.bakasu.domain.model.KernelStatus
import org.bakasu.bakasu.domain.model.ManagerUpdateChannel
import org.bakasu.bakasu.domain.model.ManagerUpdateInfo
import org.bakasu.bakasu.domain.usecase.EnqueueManagerUpdateUseCase
import org.bakasu.bakasu.magica.MagicaService
import org.bakasu.bakasu.ui.component.KsuIsValid
import org.bakasu.bakasu.ui.component.SwipeableSnackbarHost
import org.bakasu.bakasu.ui.component.WarningCard
import org.bakasu.bakasu.ui.component.rememberConfirmDialog
import org.bakasu.bakasu.ui.component.rememberLoadingDialog
import org.bakasu.bakasu.ui.component.settings.SegmentedColumn
import org.bakasu.bakasu.ui.component.settings.SettingsBaseWidget
import org.bakasu.bakasu.ui.navigation.LocalNavigator
import org.bakasu.bakasu.ui.navigation.Route
import org.bakasu.bakasu.ui.screen.LabelText
import org.bakasu.bakasu.ui.theme.blurSource
import org.bakasu.bakasu.ui.util.LocalBlurState
import org.bakasu.bakasu.ui.util.LocalPermissionRequestInterface
import org.bakasu.bakasu.ui.util.LocalSnackbarHost
import org.bakasu.bakasu.ui.util.adaptiveScaffoldWindowInsets
import org.bakasu.bakasu.ui.util.downloader.downloadManagerUpdate
import org.bakasu.bakasu.ui.viewmodel.HomeUiAction
import org.bakasu.bakasu.ui.viewmodel.HomeUiEvent
import org.bakasu.bakasu.ui.viewmodel.HomeUiState
import org.bakasu.bakasu.ui.viewmodel.HomeViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.menu.WindowIconDropdownMenu
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * @author ShirkNeko
 * @date 2025/9/29.
 */

private val CardSpacing = 10.dp

@Composable
fun HomePage(
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    val viewModel = koinViewModel<HomeViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.dispatch(HomeUiAction.AwaitInitialData)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeUiEvent.Error -> if (event.message.isNotBlank()) {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ReportDrawnWhen { uiState.isInitialDataLoaded }

    val scrollBehavior = MiuixScrollBehavior()
    val scrollState = rememberScrollState()
    val navigator = LocalNavigator.current
    val loadingDialog = rememberLoadingDialog()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopBar(
                uiState = uiState,
                onReboot = { viewModel.dispatch(HomeUiAction.Reboot(it)) },
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = Color.Transparent,
        contentWindowInsets = adaptiveScaffoldWindowInsets(includeBottom = false),
        snackbarHost = {
            SwipeableSnackbarHost(
                modifier = Modifier.padding(bottom = bottomPadding),
                hostState = LocalSnackbarHost.current,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .blurSource()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(scrollState)
                .padding(
                    top = innerPadding.calculateTopPadding() + 2.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            if (uiState.isCoreDataLoaded) {
                HomeNotices(
                    uiState = uiState,
                    onInstall = {
                        if (uiState.systemStatus.isLateLoadMode) return@HomeNotices
                        navigator.push(Route.Install(preselectedKernelUri = null))
                    },
                )

                StatusCard(
                    uiState = uiState,
                    onClickInstall = {
                        if (uiState.systemStatus.isLateLoadMode) return@StatusCard
                        navigator.push(Route.Install(preselectedKernelUri = null))
                    },
                    onClickJailbreak = {
                        loadingDialog.showLoading()
                        context.startService(Intent(context, MagicaService::class.java))
                        // Manager will be force-stopped and restarted by late-load on success.
                        // If that doesn't happen within timeout, jailbreak likely failed.
                        scope.launch(Dispatchers.IO) {
                            delay(30_000.milliseconds)
                            withContext(Dispatchers.Main) {
                                loadingDialog.hide()
                                Toast.makeText(
                                    context,
                                    R.string.jailbreak_timeout,
                                    Toast.LENGTH_LONG,
                                ).show()
                            }
                        }
                    },
                )
            }
            Spacer(modifier = Modifier.height(CardSpacing))
            ManagerUpdateCard(uiState.stableManagerUpdate)
            ManagerUpdateCard(uiState.betaManagerUpdate)
            if (uiState.isBetaManagerUpdateCheckFailed) {
                WarningCard(
                    message = stringResource(Strings.beta_update_check_failed),
                    icon = {
                        Icon(
                            imageVector = Icons.TwoTone.Error,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
                Spacer(modifier = Modifier.height(CardSpacing))
            }

            if (uiState.isExtendedDataLoaded) {
                InfoCard(
                    systemStatus = uiState.systemStatus,
                    systemInfo = uiState.systemInfo,
                    isSimpleMode = uiState.isSimpleMode,
                    showHomeCardIcons = uiState.showHomeCardIcons,
                )
            }

            if (!uiState.isSimpleMode) {
                DonateCard(uiState.showHomeCardIcons)
                LearnMoreCard(uiState.showHomeCardIcons)
            }

            Spacer(Modifier.height(bottomPadding))
        }
    }
}

/** Version, build and environment notices shown above the status card. */
@Composable
private fun HomeNotices(
    uiState: HomeUiState,
    onInstall: () -> Unit,
) {
    val status = uiState.systemStatus
    val notices = buildList {
        if (status.isManager && !status.isFullFeatured) {
            val messageRes = if ((status.kernelUAPIVersion ?: 1) > status.managerUAPIVersion) {
                Strings.require_manager_version
            } else if (status.lkmMode == true) {
                Strings.require_kernel_version
            } else {
                Strings.require_kernel_version_gki
            }
            add(Notice(messageRes, onClick = onInstall))
        }
        if (BuildConfig.DEBUG) add(Notice(Strings.debug_version_notice))
        if (!status.isOfficialSignature) {
            add(Notice(Strings.unofficial_version_notice, stringResource(Strings.app_name)))
        }
        if (BuildConfig.IS_PR_BUILD || status.isPrBuild) add(Notice(Strings.home_pr_build_warning))
        if (status.kernelPatchImplementation == KernelPatchImplementation.OFFICIAL) {
            add(Notice(Strings.conflict_with_apatch))
        }
        if (status.ksuVersion != null && !status.isRootAvailable) add(Notice(Strings.grant_root_failed))
    }

    notices.forEach { notice ->
        WarningCard(
            message = if (notice.args.isEmpty()) stringResource(notice.message) else stringResource(notice.message, *notice.args),
            icon = {
                Icon(
                    imageVector = Icons.TwoTone.Error,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            },
            onClick = notice.onClick,
        )
        Spacer(modifier = Modifier.height(CardSpacing))
    }
}

private class Notice(val message: Int, vararg val args: Any, val onClick: (() -> Unit)? = null)

@Composable
private fun ManagerUpdateCard(update: ManagerUpdateInfo?) {
    val visibilityState = remember { MutableTransitionState(false) }
    var displayedUpdate by remember { mutableStateOf<ManagerUpdateInfo?>(null) }

    LaunchedEffect(update) {
        if (update != null) displayedUpdate = update
        visibilityState.targetState = update != null
    }

    AnimatedVisibility(
        visibleState = visibilityState,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        displayedUpdate?.let { updateInfo ->
            ManagerUpdateCardContent(updateInfo)
        }
    }
}

@Composable
private fun ManagerUpdateCardContent(updateInfo: ManagerUpdateInfo) {
    val context = LocalContext.current
    val permissionRequestInterface = LocalPermissionRequestInterface.current
    val enqueueManagerUpdate = koinInject<EnqueueManagerUpdateUseCase>()
    val channelTitle = stringResource(
        if (updateInfo.channel == ManagerUpdateChannel.STABLE) {
            Strings.manager_update_stable
        } else {
            Strings.manager_update_beta
        },
    )
    val message = if (updateInfo.channel == ManagerUpdateChannel.STABLE) {
        stringResource(Strings.new_version_available, updateInfo.versionCode)
    } else {
        stringResource(Strings.beta_version_available, updateInfo.versionCode)
    }
    val updateText = stringResource(Strings.module_update)
    val details = stringResource(
        Strings.manager_update_details,
        updateInfo.versionName,
        updateInfo.versionCode,
        updateInfo.abi,
    )
    val dialogContent = if (updateInfo.changelog.isBlank()) {
        details
    } else {
        "$details\n\n${updateInfo.changelog}"
    }
    val updateDialog = rememberConfirmDialog(
        onConfirm = {
            downloadManagerUpdate(
                context,
                permissionRequestInterface,
                updateInfo,
                enqueueManagerUpdate,
            )
        },
    )

    WarningCard(
        message = message,
        color = MiuixTheme.colorScheme.dividerLine,
        icon = {
            Icon(
                imageVector = Icons.TwoTone.Info,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = {
            updateDialog.showConfirm(
                title = channelTitle,
                content = dialogContent,
                markdown = updateInfo.changelog.isNotBlank(),
                confirm = updateText,
            )
        },
    )

    Spacer(modifier = Modifier.height(CardSpacing))
}

@Composable
private fun TopBar(
    uiState: HomeUiState,
    onReboot: (String) -> Unit,
    scrollBehavior: ScrollBehavior,
) {
    val navigator = LocalNavigator.current

    GlassTopAppBar(
        title = stringResource(Strings.app_name),
        scrollBehavior = scrollBehavior,
        backdrop = LocalBlurState.current,
        actions = {
            if (!uiState.isCoreDataLoaded) return@GlassTopAppBar

            if (uiState.systemInfo.susfsVersionSupported) {
                GlassIconButton(onClick = { navigator.push(Route.SuSFSConfig) }) {
                    Icon(
                        imageVector = Icons.TwoTone.Tune,
                        contentDescription = stringResource(Strings.susfs_config_setting_title),
                        modifier = Modifier.size(28.dp),
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }

            KsuIsValid(uiState.systemStatus) {
                if (uiState.systemStatus.isRootAvailable) {
                    RebootMenu(onReboot)
                }
            }
        },
    )
}

/**
 * Reboot targets. The menu opens in its own window so it never samples the page backdrop
 * that already contains it.
 */
@Composable
private fun RebootMenu(onReboot: (String) -> Unit) {
    val pm = LocalContext.current.getSystemService(Context.POWER_SERVICE) as PowerManager?
    val methods = buildMap {
        put(Strings.reboot, "")
        put(Strings.reboot_soft, "soft_reboot")
        put(Strings.reboot_recovery, "recovery")
        put(Strings.reboot_bootloader, "bootloader")
        put(Strings.reboot_download, "download")
        put(Strings.reboot_edl, "edl")
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && pm?.isRebootingUserspaceSupported == true) {
            put(Strings.reboot_userspace, "userspace")
        }
    }
    val entry = DropdownEntry(
        items = methods.map { (label, reason) ->
            DropdownItem(text = stringResource(label), onClick = { onReboot(reason) })
        },
    )

    WindowIconDropdownMenu(
        entry = entry,
        backgroundColor = GlassTopAppBarDefaults.buttonFill(),
        cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
        minHeight = GlassTopAppBarDefaults.ButtonSize,
        minWidth = GlassTopAppBarDefaults.ButtonSize,
    ) {
        Icon(
            imageVector = Icons.TwoTone.PowerSettingsNew,
            contentDescription = stringResource(Strings.reboot),
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun StatusCard(
    uiState: HomeUiState,
    onClickInstall: () -> Unit = {},
    onClickJailbreak: () -> Unit = {},
) {
    val systemStatus = uiState.systemStatus
    val onClick = { _: Offset ->
        if (systemStatus.isRootAvailable || systemStatus.kernelVersion.isGKI()) {
            onClickInstall()
        }
    }
    val colors = MiuixTheme.colorScheme

    when {
        systemStatus.ksuVersion != null -> {
            val workingModeText = when {
                systemStatus.isSafeMode -> stringResource(Strings.safe_mode)
                else -> stringResource(Strings.home_working)
            }
            val workingModeSurfaceText = if (systemStatus.lkmMode == true) "LKM" else "Built-in"

            SettingsBaseWidget(
                icon = Icons.TwoTone.TaskAlt,
                iconSize = 18.dp,
                title = workingModeText,
                description = stringResource(
                    Strings.home_short_info,
                    uiState.systemInfo.superuserCount,
                    uiState.systemInfo.moduleCount,
                ),
                containerColor = colors.primaryContainer,
                foreContent = {
                    Spacer(Modifier.width(8.dp))
                    LabelText(label = workingModeSurfaceText, containerColor = colors.primary)

                    if (systemStatus.isLateLoadMode) {
                        Spacer(Modifier.width(6.dp))
                        LabelText(label = stringResource(Strings.jailbreak_mode), containerColor = colors.primary)
                    }

                    if (Os.uname().machine != "aarch64") {
                        Spacer(Modifier.width(6.dp))
                        LabelText(label = Os.uname().machine, containerColor = colors.primary)
                    }
                },
                onClick = onClick,
            )
        }

        systemStatus.kernelVersion.isGKI() -> {
            SettingsBaseWidget(
                icon = Icons.TwoTone.Warning,
                iconSize = 18.dp,
                isError = true,
                containerColor = colors.errorContainer,
                title = stringResource(Strings.home_not_installed),
                description = stringResource(Strings.home_click_to_install),
                onClick = onClick,
                trailingContent = if (systemStatus.isSELinuxPermissive) {
                    {
                        Button(
                            onClick = onClickJailbreak,
                            colors = ButtonDefaults.buttonColors(
                                color = colors.error,
                                contentColor = colors.onError,
                            ),
                        ) {
                            Text(stringResource(Strings.home_jailbreak))
                        }
                    }
                } else {
                    null
                },
            )
        }

        else -> {
            SettingsBaseWidget(
                icon = Icons.TwoTone.Block,
                iconSize = 18.dp,
                containerColor = colors.errorContainer,
                isError = true,
                title = stringResource(Strings.home_unsupported),
                description = stringResource(Strings.home_unsupported_reason),
            )
        }
    }
}

@Composable
fun LearnMoreCard(
    showIcon: Boolean,
) {
    val uriHandler = LocalUriHandler.current
    val url = stringResource(Strings.home_learn_kernelsu_url)

    SegmentedColumn(
        modifier = Modifier.fillMaxWidth(),
        title = stringResource(Strings.learn_more),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        item {
            SettingsBaseWidget(
                icon = Icons.AutoMirrored.TwoTone.MenuBook.takeIf { showIcon },
                iconPlaceholder = false,
                title = stringResource(Strings.home_learn_kernelsu),
                description = stringResource(Strings.home_click_to_learn_kernelsu),
                onClick = { uriHandler.openUri(url) },
            )
        }
    }
}

@Composable
fun DonateCard(
    showIcon: Boolean,
) {
    val uriHandler = LocalUriHandler.current
    SegmentedColumn(
        modifier = Modifier.fillMaxWidth(),
        title = stringResource(Strings.home_support_title),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        item {
            SettingsBaseWidget(
                icon = Icons.TwoTone.VolunteerActivism.takeIf { showIcon },
                iconPlaceholder = false,
                title = stringResource(Strings.home_support_title),
                description = stringResource(Strings.home_support_content),
                onClick = { uriHandler.openUri("https://patreon.com/weishu") },
            )
        }
    }
}

@Composable
private fun InfoCard(
    systemStatus: KernelStatus,
    systemInfo: HomeSystemInfo,
    isSimpleMode: Boolean,
    showHomeCardIcons: Boolean,
) {
    SegmentedColumn(
        title = stringResource(Strings.home_version_info),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        item {
            InfoRow(Icons.TwoTone.Smartphone, showHomeCardIcons, Strings.home_device_model, systemInfo.deviceModel)
        }
        item {
            InfoRow(Icons.TwoTone.DeveloperBoard, showHomeCardIcons, Strings.home_kernel, systemInfo.kernelRelease)
        }
        item(visible = !isSimpleMode) {
            InfoRow(Icons.TwoTone.Android, showHomeCardIcons, Strings.home_android_version, systemInfo.androidVersion)
        }
        item(visible = systemStatus.isManager) {
            InfoRow(Icons.TwoTone.Memory, showHomeCardIcons, Strings.home_kernel_version, systemStatus.ksuFullVersion.orEmpty())
        }
        item {
            InfoRow(
                Icons.TwoTone.Tag,
                showHomeCardIcons,
                Strings.home_manager_version,
                "${systemInfo.managerVersion.first} (${systemInfo.managerVersion.second}/${systemInfo.managerVersion.third})",
            )
        }
        item(visible = !isSimpleMode && systemInfo.susfsEnabled && systemInfo.susfsVersion.isNotEmpty()) {
            InfoRow(Icons.TwoTone.Settings, showHomeCardIcons, Strings.home_susfs_version, systemInfo.susfsVersion)
        }
    }

    SegmentedColumn(
        title = stringResource(Strings.home_status_info),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        item {
            InfoRow(Icons.TwoTone.Security, showHomeCardIcons, Strings.home_selinux_status, systemInfo.selinuxStatus)
        }
        item {
            val seccompDisplay = when (systemInfo.seccompStatus) {
                -1 -> stringResource(Strings.seccomp_status_not_supported)
                0 -> stringResource(Strings.seccomp_status_disabled)
                1 -> stringResource(Strings.seccomp_status_strict)
                2 -> stringResource(Strings.seccomp_status_filter)
                else -> stringResource(Strings.seccomp_status_unknown)
            }
            InfoRow(Icons.TwoTone.FilterList, showHomeCardIcons, Strings.home_seccomp_status, seccompDisplay)
        }
        item(visible = !isSimpleMode && systemInfo.managersList != null) {
            InfoRow(Icons.TwoTone.Group, showHomeCardIcons, Strings.multi_manager_list, formatManagers(systemInfo))
        }
        item(visible = !isSimpleMode && systemStatus.isFullFeatured) {
            InfoRow(Icons.TwoTone.Tune, showHomeCardIcons, Strings.home_hook_type, systemStatus.hookType)
        }
        item(visible = !isSimpleMode && systemInfo.zygiskImplement.isNotEmpty() && systemInfo.zygiskImplement != "None") {
            InfoRow(Icons.TwoTone.Extension, showHomeCardIcons, Strings.home_zygisk_implement, systemInfo.zygiskImplement)
        }
        item(
            visible = !isSimpleMode && systemInfo.metaModuleImplement.isNotEmpty() && systemInfo.metaModuleImplement != "None",
        ) {
            InfoRow(Icons.TwoTone.Extension, showHomeCardIcons, Strings.home_meta_module_implement, systemInfo.metaModuleImplement)
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    showIcon: Boolean,
    title: Int,
    description: String,
) {
    SettingsBaseWidget(
        icon = icon.takeIf { showIcon },
        iconPlaceholder = false,
        title = stringResource(title),
        description = description,
    )
}

/** Lists active managers grouped by signature, e.g. `UID: 1000 (BakaSU) | UID: 1001 (UID: 0)`. */
@Composable
private fun formatManagers(systemInfo: HomeSystemInfo): String {
    val signatureMap = systemInfo.managersList?.managers.orEmpty().groupBy { it.signatureIndex }
    return buildString {
        signatureMap.toSortedMap().forEach { (signatureIndex, managers) ->
            append(managers.joinToString(", ") { "UID: ${it.uid}" })
            append(" (")
            append(
                when {
                    signatureIndex == 0 -> stringResource(Strings.app_name)
                    signatureIndex == 255 -> stringResource(Strings.dynamic_managerature)
                    signatureIndex >= 1 -> stringResource(Strings.signature_index, signatureIndex)
                    else -> stringResource(Strings.unknown_signature)
                },
            )
            append(") | ")
        }
    }.trimEnd(' ', '|').ifEmpty { stringResource(Strings.no_active_manager) }
}

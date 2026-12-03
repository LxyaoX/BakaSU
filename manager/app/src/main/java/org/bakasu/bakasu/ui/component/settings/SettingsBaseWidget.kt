package org.bakasu.bakasu.ui.component.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.bakasu.bakasu.ui.theme.CardConfig
import org.bakasu.bakasu.ui.theme.ThemeConfig
import org.bakasu.bakasu.ui.theme.renderBackgroundBlur
import org.bakasu.bakasu.ui.util.LocalBackgroundBlurProvided
import org.koin.compose.koinInject
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * [Shape] of an item inside a [SegmentedColumn]. Standalone items keep the plain rounded rect.
 */
val LocalSegmentedItemShape = compositionLocalOf<Shape> { RoundedCornerShape(16.dp) }

/**
 * A list entry for settings and cards, built on MIUIX [BasicComponent].
 *
 * @param modifier The [Modifier] to be applied to the widget.
 * @param icon The [ImageVector] displayed at the start of the widget.
 * @param iconColor The color applied to the [icon].
 * @param iconPlaceholder If true, keeps a consistent leading space when [icon] and [leadingContent] are null.
 * @param iconSize The size applied to the [icon].
 * @param title The primary text of the widget.
 * @param titleStyle The [TextStyle] applied to the [title].
 * @param description Optional supporting text displayed below the title.
 * @param descriptionColor The color applied to the [description].
 * @param descriptionStyle The [TextStyle] applied to the [description].
 * @param enabled If false, dims the widget and disables [onClick] and [onLongClick].
 * @param isError If true, colors the [description] with the theme error color.
 * @param selected If true, highlights the widget with the primary container.
 * @param isOnBackground If true, the container follows the card alpha and the custom background blur.
 * @param fillMaxWidth If true, the widget fills the available width.
 * @param onClick Callback with the touch position, invoked when the widget is clicked.
 * @param onLongClick Callback with the touch position, invoked when the widget is long clicked.
 * @param clickHaptic The haptic feedback performed on click. `null` disables it.
 * @param leadingContent Content replacing the [icon] slot.
 * @param foreContent Content displayed inline after the [title].
 * @param descriptionColumnContent Content displayed below the [description].
 * @param containerColor Custom container color. Overrides [selected].
 * @param contentPadding Padding applied inside the widget.
 * @param contentColor Custom color for the text and icon. Overrides the color derived from the container.
 * @param trailingContent Content displayed at the end, e.g. switches or arrows.
 */
@Composable
fun SettingsBaseWidget(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    iconPlaceholder: Boolean = true,
    iconSize: Dp = 24.dp,
    title: String?,
    titleStyle: TextStyle = MiuixTheme.textStyles.headline1,
    description: String? = null,
    descriptionColor: Color? = null,
    descriptionStyle: TextStyle = MiuixTheme.textStyles.body2,
    enabled: Boolean = true,
    isError: Boolean = false,
    selected: Boolean = false,
    isOnBackground: Boolean = true,
    fillMaxWidth: Boolean = true,
    onClick: ((Offset) -> Unit)? = null,
    onLongClick: ((Offset) -> Unit)? = null,
    clickHaptic: HapticFeedbackType? = HapticFeedbackType.ContextClick,
    leadingContent: (@Composable () -> Unit)? = null,
    foreContent: (@Composable RowScope.() -> Unit)? = null,
    descriptionColumnContent: (@Composable ColumnScope.() -> Unit)? = null,
    containerColor: Color? = null,
    contentPadding: PaddingValues = BasicComponentDefaults.InsideMargin,
    contentColor: Color? = null,
    trailingContent: (@Composable BoxScope.(interactionSource: MutableInteractionSource) -> Unit)? = null,
) {
    val themeConfig: ThemeConfig = koinInject()
    val cardConfig: CardConfig = koinInject()
    val hapticFeedback = LocalHapticFeedback.current
    val alpha = if (enabled) 1f else 0.38f
    val backgroundBlurProvided = LocalBackgroundBlurProvided.current
    val interactionSource = remember { MutableInteractionSource() }
    var touchPoint by remember { mutableStateOf(Offset.Zero) }

    val baseShape = LocalSegmentedItemShape.current

    val baseContainerColor = containerColor
        ?: if (selected) MiuixTheme.colorScheme.primaryContainer else MiuixTheme.colorScheme.surfaceContainer
    val finalContainerColor = if (isOnBackground) {
        baseContainerColor.copy(alpha = cardConfig.cardAlpha)
    } else {
        baseContainerColor
    }
    // With a custom background the group renders one continuous blur, so tinted members keep
    // their color and the rest stay transparent over it.
    val backgroundColor = if (isOnBackground && themeConfig.isEnableBlurExp) {
        if (backgroundBlurProvided && (selected || containerColor != null)) finalContainerColor else Color.Transparent
    } else {
        finalContainerColor
    }

    val baseContentColor = contentColor ?: if (selected) {
        MiuixTheme.colorScheme.onPrimaryContainer
    } else {
        containerColor?.contentColorFor() ?: MiuixTheme.colorScheme.onBackground
    }
    val resolvedIconColor = iconColor ?: baseContentColor
    val finalDescriptionColor = when {
        isError -> MiuixTheme.colorScheme.error
        descriptionColor != null -> descriptionColor
        else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
    }

    val startAction: (@Composable () -> Unit)? =
        if (leadingContent == null && icon == null && !iconPlaceholder) {
            null
        } else {
            {
                leadingContent?.invoke()
                if (leadingContent == null && (icon != null || iconPlaceholder)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .alpha(alpha),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                modifier = Modifier.size(iconSize),
                                contentDescription = null,
                                tint = resolvedIconColor,
                            )
                        } else {
                            Spacer(modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }

    val clickable = onClick != null || onLongClick != null
    val clickableModifier = if (clickable) {
        Modifier
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        touchPoint = awaitFirstDown(requireUnconsumed = false).position
                    }
                }
            }
            .combinedClickable(
                enabled = enabled,
                interactionSource = interactionSource,
                onClick = {
                    clickHaptic?.let(hapticFeedback::performHapticFeedback)
                    onClick?.invoke(touchPoint)
                },
                onLongClick = onLongClick?.let { callback ->
                    {
                        clickHaptic?.let(hapticFeedback::performHapticFeedback)
                        callback(touchPoint)
                    }
                },
            )
    } else if (!enabled) {
        Modifier.semantics { disabled() }
    } else {
        Modifier
    }

    BasicComponent(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .clip(baseShape)
            .background(backgroundColor)
            .then(
                if (isOnBackground && themeConfig.isEnableBlurExp && !backgroundBlurProvided) {
                    Modifier.renderBackgroundBlur(finalContainerColor)
                } else {
                    Modifier
                },
            )
            .then(clickableModifier),
        startAction = startAction,
        endActions = trailingContent?.let { trailing ->
            {
                Box(
                    modifier = Modifier.alpha(alpha),
                    contentAlignment = Alignment.Center,
                ) {
                    trailing(interactionSource)
                }
            }
        },
        bottomAction = descriptionColumnContent?.let { { Column(content = it) } },
        insideMargin = contentPadding,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            title?.let {
                Text(
                    text = it,
                    modifier = Modifier.alpha(alpha),
                    color = baseContentColor,
                    style = titleStyle,
                )
            }
            foreContent?.invoke(this)
        }
        description?.let {
            Text(
                text = it,
                modifier = Modifier.alpha(alpha),
                color = finalDescriptionColor,
                style = descriptionStyle,
            )
        }
    }
}

/** Foreground color that stays readable on [background], preferring the matching "on" role. */
@Composable
private fun Color.contentColorFor(): Color {
    val colors = MiuixTheme.colorScheme
    return when (this) {
        colors.primaryContainer -> colors.onPrimaryContainer
        colors.errorContainer -> colors.onErrorContainer
        colors.secondaryContainer -> colors.onSecondaryContainer
        colors.tertiaryContainer -> colors.onTertiaryContainer
        else -> if (luminance() > 0.5f) Color.Black else Color.White
    }
}

package com.piprapay.companionplus.ui.miuix

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.piprapay.companionplus.R
import com.piprapay.companionplus.ui.theme.CardShape
import com.piprapay.companionplus.ui.theme.DialogShape
import com.piprapay.companionplus.ui.theme.LocalMiuixExtras
import com.piprapay.companionplus.ui.theme.MiuixFontFamily
import com.piprapay.companionplus.ui.theme.StadiumShape
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Signal
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.VariableSymbol

/**
 * MIUIX (HyperOS) style component set: flat rounded cards, capsule buttons,
 * large titles, big animated switches, segmented capsules and soft pills.
 * Icons come from the official MIUIX variable symbol pack (MiuixIcons.Symbol).
 */

// ── Icons ──────────────────────────────────────────────────

/**
 * Renders a MIUIX symbol icon (variable-weight MiuixIcons.Symbol) with a tint.
 *
 * Icon rule for the whole app: [filled] = active / highlighted state (heaviest
 * weight); default = normal / inactive state (outline weight).
 */
@Composable
fun MiuixIcon(
    symbol: VariableSymbol,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    filled: Boolean = false,
) {
    Symbol(
        symbol = symbol,
        contentDescription = contentDescription,
        modifier = modifier,
        weight = if (filled) symbol.maxWeight else symbol.defaultWeight,
        tint = tint,
    )
}

/** Rotates an icon continuously while [active] (busy feedback). */
@Composable
private fun Modifier.spin(active: Boolean): Modifier {
    if (!active) return this
    val transition = rememberInfiniteTransition(label = "spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spinAngle",
    )
    return graphicsLayer { rotationZ = angle }
}

/** Three pulsing dots shown after a busy label: "Pairing", "Refreshing", ... */
@Composable
fun AnimatedDots(
    color: Color = LocalContentColor.current,
    modifier: Modifier = Modifier,
    dotSize: Dp = 4.dp,
) {
    val transition = rememberInfiniteTransition(label = "dots")
    Row(
        modifier = modifier.padding(start = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(420, delayMillis = index * 140),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "dotAlpha$index",
            )
            Box(
                Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha)),
            )
        }
    }
}

/** Busy label: text followed by [AnimatedDots]. */
@Composable
fun MiuixLoadingLabel(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    color: Color = LocalContentColor.current,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = style, color = color, maxLines = 1)
        AnimatedDots(color = color)
    }
}

// ── Surfaces ───────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MiuixCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val extras = LocalMiuixExtras.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val clickable = onClick != null || onLongClick != null
    val scale by animateFloatAsState(
        targetValue = if (pressed && clickable) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "cardScale",
    )
    val clickModifier = when {
        onClick != null && onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
            onLongClick = onLongClick,
        )
        onClick != null -> Modifier.clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
        )
        onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = {},
            onLongClick = onLongClick,
        )
        else -> Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(6.dp, CardShape, clip = false, ambientColor = extras.cardShadow, spotColor = extras.cardShadow)
            .clip(CardShape)
            .background(containerColor)
            .then(clickModifier)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun MiuixSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 28.dp, end = 28.dp, top = 18.dp, bottom = 8.dp),
    )
}

@Composable
fun MiuixDivider(modifier: Modifier = Modifier, inset: Dp = 16.dp) {
    HorizontalDivider(
        modifier = modifier.padding(start = inset, end = inset),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
    )
}

/** Row used inside cards: icon + title/subtitle + trailing slot. */
@Composable
fun MiuixRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    icon: VariableSymbol? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            MiuixIcon(icon, null, Modifier.size(22.dp), tint = iconTint)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = titleColor)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

// ── Buttons ────────────────────────────────────────────────

enum class MiuixButtonStyle { Filled, Tonal, Text }

@Composable
fun MiuixButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixButtonStyle = MiuixButtonStyle.Filled,
    destructive: Boolean = false,
    icon: VariableSymbol? = null,
    loading: Boolean = false,
    loadingText: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "buttonScale",
    )
    val container = when {
        destructive && style == MiuixButtonStyle.Filled -> colors.error
        style == MiuixButtonStyle.Filled -> colors.primary
        style == MiuixButtonStyle.Tonal -> colors.surfaceVariant
        else -> Color.Transparent
    }
    val content = when {
        destructive && style == MiuixButtonStyle.Filled -> colors.onError
        style == MiuixButtonStyle.Filled -> colors.onPrimary
        destructive -> colors.error
        style == MiuixButtonStyle.Tonal -> colors.onSurface
        else -> colors.primary
    }
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interaction,
        shape = StadiumShape,
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = when {
                loading -> container
                style == MiuixButtonStyle.Filled -> colors.primary.copy(alpha = 0.32f)
                else -> colors.surfaceVariant
            },
            disabledContentColor = when {
                loading -> content
                style == MiuixButtonStyle.Filled -> colors.onPrimary.copy(alpha = 0.7f)
                else -> colors.onSurfaceVariant
            },
        ),
        elevation = null,
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
            label = "buttonContent",
        ) { isLoading ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = LocalContentColor.current,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    MiuixLoadingLabel(
                        text = loadingText ?: text,
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalContentColor.current,
                    )
                } else {
                    if (icon != null) {
                        MiuixIcon(
                            icon,
                            null,
                            Modifier.size(19.dp),
                            tint = LocalContentColor.current,
                            filled = style == MiuixButtonStyle.Filled,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

/** Round icon-only action button (header sync/refresh, logger copy/clear, field reveal). */
@Composable
fun MiuixIconButton(
    icon: VariableSymbol,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixButtonStyle = MiuixButtonStyle.Tonal,
    tint: Color? = null,
    size: Dp = 42.dp,
    loading: Boolean = false,
    filled: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 700f),
        label = "iconButtonScale",
    )
    val container = when (style) {
        MiuixButtonStyle.Filled -> colors.primary
        MiuixButtonStyle.Tonal -> colors.surface
        MiuixButtonStyle.Text -> Color.Transparent
    }
    val content = when {
        tint != null -> tint
        style == MiuixButtonStyle.Filled -> colors.onPrimary
        style == MiuixButtonStyle.Tonal -> colors.onSurface
        else -> colors.onSurfaceVariant
    }
    val active = enabled || loading
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(if (active) container else container.copy(alpha = 0.5f))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        MiuixIcon(
            symbol = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(size * 0.48f).spin(loading),
            tint = if (active) content else content.copy(alpha = 0.38f),
            filled = filled || style == MiuixButtonStyle.Filled || loading,
        )
    }
}

/** Small capsule chip for secondary actions ("Import", "Retry"); spins + shows dots while [loading]. */
@Composable
fun MiuixChip(
    text: String,
    icon: VariableSymbol,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 650f),
        label = "chipScale",
    )
    val bg by animateColorAsState(
        targetValue = if (loading) colors.primaryContainer else colors.surface,
        animationSpec = tween(180),
        label = "chipBg",
    )
    val fg = if (loading) colors.onPrimaryContainer else colors.onSurface
    val iconTint = if (loading) colors.onPrimaryContainer else colors.primary
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(StadiumShape)
            .background(bg)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixIcon(icon, null, Modifier.size(16.dp).spin(loading), tint = iconTint, filled = loading)
        Spacer(Modifier.width(6.dp))
        if (loading) {
            MiuixLoadingLabel(
                text = loadingText ?: text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
            )
        } else {
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

/** Quiet inline action with no pill background (used for "Upload"). */
@Composable
fun MiuixTextAction(
    text: String,
    icon: VariableSymbol,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 650f),
        label = "textActionScale",
    )
    val tint = if (enabled || loading) colors.primary else colors.primary.copy(alpha = 0.4f)
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(StadiumShape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixIcon(icon, null, Modifier.size(16.dp).spin(loading), tint = tint, filled = loading)
        Spacer(Modifier.width(5.dp))
        if (loading) {
            MiuixLoadingLabel(
                text = loadingText ?: text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
            )
        } else {
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
            )
        }
    }
}

// ── Switch ─────────────────────────────────────────────────

@Composable
fun MiuixSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extras = LocalMiuixExtras.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val trackColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else extras.switchOff,
        animationSpec = tween(180),
        label = "switchTrack",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 31.dp else 27.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 700f),
        label = "switchThumbWidth",
    )
    val offset by animateDpAsState(
        targetValue = if (checked) 53.dp - thumbWidth - 2.5.dp else 2.5.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 650f),
        label = "switchOffset",
    )
    Box(
        modifier = modifier
            .size(width = 53.dp, height = 32.dp)
            .clip(StadiumShape)
            .background(trackColor)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = offset)
                .size(width = thumbWidth, height = 27.dp)
                .shadow(2.dp, StadiumShape)
                .background(extras.switchThumb, StadiumShape)
        )
    }
}

// ── Segmented capsule tabs ────────────────────────────────

@Composable
fun <T> MiuixSegmented(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: (T) -> Boolean = { true },
    icon: ((T) -> VariableSymbol)? = null,
    count: ((T) -> Int)? = null,
) {
    val extras = LocalMiuixExtras.current
    val colors = MaterialTheme.colorScheme
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(StadiumShape)
            .background(extras.segmentTrack)
            .padding(4.dp),
    ) {
        // One shared pill that slides between equal-width slots.
        val slotWidth = if (options.isEmpty()) 0.dp else maxWidth / options.size.toFloat()
        val indicatorOffset by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
            label = "segmentIndicator",
        )
        Box(
            Modifier
                .offset(x = indicatorOffset)
                .width(slotWidth)
                .height(40.dp)
                .shadow(2.dp, StadiumShape)
                .clip(StadiumShape)
                .background(extras.segmentSelected),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                val active = option == selected
                val fg by animateColorAsState(
                    if (active) colors.onSurface else colors.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "segmentFg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(StadiumShape)
                        .clickable(enabled = enabled(option)) { onSelect(option) },
                    contentAlignment = Alignment.Center,
                ) {
                    val itemFg = if (enabled(option)) fg else fg.copy(alpha = 0.4f)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        val symbol = icon?.invoke(option)
                        if (symbol != null) {
                            MiuixIcon(symbol, null, Modifier.size(15.dp), tint = itemFg, filled = false)
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = label(option),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = itemFg,
                            maxLines = 1,
                        )
                        val n = count?.invoke(option) ?: 0
                        if (n > 0) {
                            Spacer(Modifier.width(5.dp))
                            Box(
                                Modifier
                                    .clip(StadiumShape)
                                    .background(itemFg.copy(alpha = 0.15f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = n.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = itemFg,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Headers ────────────────────────────────────────────────

/** Large HyperOS-style screen title with optional short subtitle and trailing action. */
@Composable
fun MiuixLargeHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    loadingSubtitle: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                if (loadingSubtitle) {
                    MiuixLoadingLabel(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** Compact top bar for sub-screens: round back button, centered title, actions. */
@Composable
fun MiuixTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 12.dp),
    ) {
        Box(Modifier.align(Alignment.CenterStart)) {
            MiuixIconButton(
                icon = MiuixIcons.Symbol.ChevronBackward,
                contentDescription = "Back",
                onClick = onBack,
                style = MiuixButtonStyle.Text,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
        )
        if (actions != null) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

// ── Text field ─────────────────────────────────────────────

/** Borderless MIUIX field: soft filled surface, leading symbol, optional trailing slot. */
@Composable
fun MiuixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: VariableSymbol? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isError: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    val iconTint by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            focused && enabled -> colors.primary
            else -> colors.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "fieldIconTint",
    )
    val focusManager = LocalFocusManager.current
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
        enabled = enabled,
        singleLine = singleLine,
        textStyle = TextStyle(
            fontFamily = MiuixFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
        ),
        cursorBrush = SolidColor(colors.primary),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = KeyboardActions(
            onDone = { focusManager.clearFocus() },
            onNext = keyboardActions.onNext,
            onSearch = keyboardActions.onSearch,
            onGo = keyboardActions.onGo,
            onSend = keyboardActions.onSend,
        ),
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isError) colors.error.copy(alpha = 0.08f) else colors.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    MiuixIcon(leadingIcon, null, Modifier.size(20.dp), tint = iconTint)
                    Spacer(Modifier.width(12.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
                if (trailing != null) {
                    Spacer(Modifier.width(8.dp))
                    CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                        trailing()
                    }
                }
            }
        },
    )
}

// ── Status pill ────────────────────────────────────────────

enum class PillTone { Success, Error, Warning, Neutral, Brand }

@Composable
fun MiuixStatusPill(
    text: String,
    tone: PillTone,
    modifier: Modifier = Modifier,
    icon: VariableSymbol? = null,
) {
    val extras = LocalMiuixExtras.current
    val colors = MaterialTheme.colorScheme
    val fg = when (tone) {
        PillTone.Success -> extras.success
        PillTone.Error -> colors.error
        PillTone.Warning -> extras.warning
        PillTone.Brand -> colors.primary
        PillTone.Neutral -> colors.onSurfaceVariant
    }
    Row(
        modifier = modifier
            .clip(StadiumShape)
            .background(fg.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            MiuixIcon(icon, null, Modifier.size(12.dp), tint = fg, filled = true)
        } else {
            Box(Modifier.size(6.dp).background(fg, CircleShape))
        }
        Spacer(Modifier.width(5.dp))
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
            color = fg,
        )
    }
}

// ── Empty state ────────────────────────────────────────────

@Composable
fun MiuixEmptyState(
    icon: VariableSymbol,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MiuixIcon(icon, null, Modifier.size(64.dp), tint = colors.primary)
        Spacer(Modifier.height(18.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ── Dialog ─────────────────────────────────────────────────

@Composable
fun MiuixAlertDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "Cancel",
    destructive: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(extras.sheetScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .padding(horizontal = 28.dp)
                    .fillMaxWidth()
                    .clip(DialogShape)
                    .background(colors.surface)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = colors.onSurface, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(text, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiuixButton(
                        text = dismissText,
                        onClick = onDismiss,
                        style = MiuixButtonStyle.Tonal,
                        modifier = Modifier.weight(1f),
                    )
                    MiuixButton(
                        text = confirmText,
                        onClick = onConfirm,
                        destructive = destructive,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

// ── Snackbar ───────────────────────────────────────────────

@Composable
fun MiuixSnackbarHost(
    hostState: SnackbarHostState,
    tone: State<PillTone>? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    val density = LocalDensity.current
    SnackbarHost(hostState = hostState, modifier = modifier.imePadding()) { data ->
        // MIUIX toast: compact CENTERED surface pill — icon + text + background,
        // no outline, no extra space. This material3's showSnackbar takes a plain
        // String, so the tone rides along via [tone] (callers set it before showing).
        // Swipe it in ANY direction (down/left/right/up) past ~48dp to dismiss;
        // a shorter drag snaps back. Long messages wrap to 2 lines max.
        val t = tone?.value ?: PillTone.Neutral
        val fg = when (t) {
            PillTone.Success -> extras.success
            PillTone.Error -> colors.error
            PillTone.Warning -> extras.warning
            PillTone.Brand -> colors.primary
            PillTone.Neutral -> colors.onSurfaceVariant
        }
        val icon = when (t) {
            PillTone.Success -> MiuixIcons.Symbol.Ok
            PillTone.Error -> MiuixIcons.Symbol.Error1
            PillTone.Warning -> MiuixIcons.Symbol.Signal
            PillTone.Brand -> MiuixIcons.Symbol.Info
            PillTone.Neutral -> MiuixIcons.Symbol.Info
        }
        val swipeThresholdPx = with(density) { 48.dp.toPx() }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val drag = remember { mutableStateOf(Offset.Zero) }
            Snackbar(
                // The WHOLE pill — background included — slides with the finger.
                // Gestures + translation live on the Snackbar itself; on the inner
                // Row only the text slid out of a static background.
                modifier = Modifier
                    .graphicsLayer {
                        translationX = drag.value.x
                        translationY = drag.value.y
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, amount ->
                                change.consume()
                                drag.value += amount
                            },
                            onDragEnd = {
                                val d = drag.value
                                if (abs(d.x) > swipeThresholdPx || abs(d.y) > swipeThresholdPx) {
                                    hostState.currentSnackbarData?.dismiss()
                                }
                                drag.value = Offset.Zero  // snap home; exit anim plays from there
                            },
                            onDragCancel = { drag.value = Offset.Zero },
                        )
                    },
                shape = StadiumShape,
                containerColor = colors.surface,
                contentColor = colors.onSurface,
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiuixIcon(icon, null, Modifier.size(16.dp), tint = fg, filled = true)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ── Bottom navigation ──────────────────────────────────────

data class MiuixNavItem(val label: String, val icon: VariableSymbol)

/** Floating rounded bottom bar: active tab shows icon + label inside a pill that slides between tabs. */
@Composable
fun MiuixNavigationBar(
    items: List<MiuixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    val density = LocalDensity.current
    var itemBounds by remember { mutableStateOf<Map<Int, Rect>>(emptyMap()) }
    val target = itemBounds[selectedIndex]
    val indicatorX by animateIntAsState(
        targetValue = target?.left?.roundToInt() ?: 0,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "navIndicatorX",
    )
    val indicatorWidth by animateIntAsState(
        targetValue = target?.width?.roundToInt() ?: 0,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "navIndicatorWidth",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 4.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .clip(StadiumShape)
                .background(colors.surface)
                .padding(6.dp),
        ) {
            Box {
                Box(
                    Modifier
                        .offset { IntOffset(indicatorX, 0) }
                        .width(with(density) { indicatorWidth.toDp() })
                        .height(46.dp)
                        .shadow(6.dp, StadiumShape, ambientColor = extras.cardShadow, spotColor = extras.cardShadow)
                        .clip(StadiumShape)
                        .background(colors.primaryContainer),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    items.forEachIndexed { index, item ->
                        key(item.label) {
                            val active = selectedIndex == index
                            val tint by animateColorAsState(
                                targetValue = if (active) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                animationSpec = tween(200),
                                label = "navTint",
                            )
                            Row(
                                modifier = Modifier
                                    .onGloballyPositioned { coords ->
                                        val rect = coords.boundsInParent()
                                        val old = itemBounds[index]
                                        if (old == null || old.left != rect.left || old.width != rect.width) {
                                            itemBounds = itemBounds + (index to rect)
                                        }
                                    }
                                    .clip(StadiumShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Tab,
                                    ) { onSelect(index) }
                                    .height(46.dp)
                                    .padding(horizontal = if (active) 16.dp else 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MiuixIcon(
                                    symbol = item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(21.dp),
                                    tint = tint,
                                    filled = false,
                                )
                                if (active) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        item.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = tint,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Brand mark ─────────────────────────────────────────────

/** Rounded-square app mark built from the PipraPay logo SVG. */
@Composable
fun BrandMark(size: Dp = 40.dp, modifier: Modifier = Modifier, container: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, CircleShape, ambientColor = container.copy(alpha = 0.35f), spotColor = container.copy(alpha = 0.35f))
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_mark),
            contentDescription = "PipraPay",
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Brand mark + wordmark + "+" tag, used on the payments header and pair screen. */
@Composable
fun BrandLockup(modifier: Modifier = Modifier, markSize: Dp = 40.dp, titleSize: Int = 20) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BrandMark(size = markSize)
        Spacer(Modifier.width(10.dp))
        Row(verticalAlignment = Alignment.Top) {
            Text(
                "PipraPay",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = titleSize.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                "+",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Full-screen soft brand background blob used on the pair screen. */
@Composable
fun BoxScope.BrandBackdrop() {
    Box(
        Modifier
            .align(Alignment.TopEnd)
            .offset(x = 70.dp, y = (-90).dp)
            .size(260.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
    )
    Box(
        Modifier
            .align(Alignment.TopStart)
            .offset(x = (-80).dp, y = (-40).dp)
            .size(180.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
    )
}

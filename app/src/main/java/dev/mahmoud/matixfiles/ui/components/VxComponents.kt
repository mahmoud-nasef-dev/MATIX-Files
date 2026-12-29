package dev.mahmoud.matixfiles.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mahmoud.matixfiles.R
import dev.mahmoud.matixfiles.data.files.FileOps
import dev.mahmoud.matixfiles.ui.icons.LucideIcons
import dev.mahmoud.matixfiles.ui.theme.*

/** Set by the main scaffold in styles that have a navigation drawer. */
val LocalOpenDrawer = staticCompositionLocalOf<(() -> Unit)?> { null }

/** MATIX Files logo mark. */
@Composable
fun VxLogoMark(size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_matix_logo),
        contentDescription = "MATIX Files",
        modifier = modifier.size(size)
    )
}

/** Floating Liquid Glass top app bar matching the MATIX Files prototype. */
@Composable
fun VxTopAppBar(
    subtitle: String = "Your Files. Your Cloud.",
    onSearch: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val openDrawer = LocalOpenDrawer.current
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = VxSpace.screen, vertical = VxSpace.sm)
            .heightIn(min = 64.dp)
            .then(
                Modifier
                    .shadow(2.dp, shape, ambientColor = Color(0x12000000), spotColor = Color(0x12000000))
                    .background(Color.White.copy(alpha = 0.96f), shape)
                    .border(1.dp, MatixColors.Primary.copy(alpha = 0.08f), shape)
            )
            .padding(horizontal = VxSpace.md, vertical = VxSpace.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (openDrawer != null) {
            IconButton(onClick = openDrawer) {
                Icon(LucideIcons.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        VxLogoMark(size = 40.dp)
        Spacer(Modifier.width(VxSpace.md))
        Column(Modifier.weight(1f)) {
            Text(
                "MATIX Files",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                FileOps.ltr(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onSearch != null) {
            IconButton(onClick = onSearch) {
                Icon(LucideIcons.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        if (onSettings != null) {
            IconButton(onClick = onSettings) {
                Icon(LucideIcons.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** Large screen title with optional subtitle and trailing actions. */
@Composable
fun VxHeader(title: String, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = VxSpace.screen, end = VxSpace.sm, top = VxSpace.lg, bottom = VxSpace.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(FileOps.ltr(title), style = MaterialTheme.typography.headlineSmall)
            subtitle?.let {
                Text(FileOps.ltr(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        actions()
    }
}

@Composable
fun VxSectionLabel(text: String, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth().padding(top = VxSpace.xl, bottom = VxSpace.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            FileOps.ltr(text.uppercase()),
            style = VxOverline,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

/** Liquid Glass surface card with 24dp radius and specular rim. */
@Composable
fun VxCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = VxSpace.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .then(if (LocalVxDark.current) Modifier else Modifier.shadow(elevation = 3.dp, shape = shape, ambientColor = Color(0x181B2A5C), spotColor = Color(0x181B2A5C)))
            .liquidGlassSurface(shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content
    )
}

/** Glossy category/feature badge (140-deg gradient, white icon, 1dp inner top highlight). */
@Composable
fun VxBadge(
    icon: ImageVector,
    lightColor: Color,
    baseColor: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.30f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 8.dp, shape = shape, ambientColor = baseColor.copy(alpha = 0.45f), spotColor = baseColor.copy(alpha = 0.45f))
            .clip(shape)
            .background(brush = Brush.linearGradient(colors = listOf(lightColor, baseColor)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        if (LocalVxDark.current) Color.White.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        Color.Transparent
                    )
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon, contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

/** Rounded glossy icon tile used in lists and shortcuts. */
@Composable
fun VxIconTile(icon: ImageVector, tint: Color = MaterialTheme.colorScheme.primary, size: Dp = 42.dp) {
    val lightStop = lerp(tint, Color.White, 0.38f)
    VxBadge(icon = icon, lightColor = lightStop, baseColor = tint, size = size)
}

/** Standard 64dp list row: glossy icon badge, title, supporting text, trailing slot. */
@Composable
fun VxListRow(
    icon: ImageVector,
    title: String,
    supporting: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = VxSpace.md, vertical = VxSpace.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VxIconTile(icon, tint, size = 42.dp)
        Spacer(Modifier.width(VxSpace.md))
        Column(Modifier.weight(1f)) {
            Text(FileOps.ltr(title), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            supporting?.let {
                Text(
                    FileOps.ltr(it),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(VxSpace.sm)); trailing()
        } else if (onClick != null) {
            Spacer(Modifier.width(VxSpace.sm))
            Icon(LucideIcons.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Hero card; shape, glow and surface follow the UI style identity. */
@Composable
fun VxHeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val style = LocalUiStyle.current
    val shape = RoundedCornerShape(
        when (style) {
            UiStyle.MATIX -> VxRadius.Hero
        }
    )
    val glow = when (style) {
        UiStyle.MATIX -> MatixColors.Primary
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = glow.copy(alpha = 0.45f),
                spotColor = glow.copy(alpha = 0.50f)
            )
            .heroCardSurface(shape)
            .padding(VxSpace.xl),
        content = content
    )
}

/** Solid white button for primary action inside a Hero card. */
@Composable
fun VxHeroSolidButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stacked: Boolean = false
) {
    val shape = RoundedCornerShape(VxRadius.Button)
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = if (stacked) 68.dp else 48.dp),
        shape = shape,
        color = Color.White,
        contentColor = MatixColors.Navy
    ) {
        if (stacked) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                icon?.let { Icon(it, null, Modifier.size(20.dp)); Spacer(Modifier.height(4.dp)) }
                Text(FileOps.ltr(text), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                icon?.let { Icon(it, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
                Text(FileOps.ltr(text), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Translucent glass button for secondary action inside a Hero card. */
@Composable
fun VxHeroGlassButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stacked: Boolean = false
) {
    val style = LocalUiStyle.current
    val fg = heroForeground()
    val shape = RoundedCornerShape(
        when (style) {
            UiStyle.MATIX -> VxRadius.Button
        }
    )
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = if (stacked) 68.dp else 48.dp)
            .border(1.dp, fg.copy(alpha = 0.30f), shape),
        shape = shape,
        color = fg.copy(alpha = 0.14f),
        contentColor = fg
    ) {
        if (stacked) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                icon?.let { Icon(it, null, Modifier.size(20.dp)); Spacer(Modifier.height(4.dp)) }
                Text(FileOps.ltr(text), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                icon?.let { Icon(it, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
                Text(FileOps.ltr(text), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Gradient primary CTA button (52dp height, 16dp radius). */
@Composable
fun VxPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(VxRadius.Button)
    val brush = Brush.linearGradient(
        if (!enabled) listOf(VxColor.Ink3.copy(alpha = 0.4f), VxColor.Ink3.copy(alpha = 0.4f))
        else listOf(Color(0xFF3B82F6), MatixColors.Primary)
    )
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(if (enabled) 10.dp else 0.dp, shape, ambientColor = VxColor.Primary.copy(alpha = 0.45f), spotColor = VxColor.Primary.copy(alpha = 0.45f))
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = VxSpace.xl, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            val fg = Color.White
            icon?.let { Icon(it, null, tint = fg, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
            Text(FileOps.ltr(text), style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp), color = fg, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Floating glass segmented pill switcher with gradientPrimary active thumb. */
@Composable
fun VxSegmentedPill(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(VxRadius.Tile)
    val innerShape = RoundedCornerShape(VxRadius.Button)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = outerShape, elevated = true)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val textColor by animateColorAsState(
                if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "seg_text"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(innerShape)
                    .then(
                        if (selected) Modifier.background(
                            Brush.linearGradient(listOf(Color(0xFF3B82F6), MatixColors.Primary))
                        ) else Modifier
                    )
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                // With 4 options (System/Light/Dark/AMOLED) each segment is
                // narrow, so the label shrinks to keep the full label visible
                // instead of ellipsizing ("AMOL...").
                val compact = options.size >= 4
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 1.dp, vertical = 6.dp)
                ) {
                    Text(
                        FileOps.ltr(label),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = if (compact) 10.5.sp else 13.sp
                        ),
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

enum class VxTone { Neutral, Info, Success, Warning, Danger }

@Composable
fun toneColor(t: VxTone): Color {
    val s = LocalVxStatus.current
    return when (t) {
        VxTone.Info -> s.info
        VxTone.Success -> s.success
        VxTone.Warning -> s.warning
        VxTone.Danger -> s.danger
        VxTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

/** Dot + label status pill, 24dp high, 14% tint. */
@Composable
fun VxStatusPill(label: String, tone: VxTone, modifier: Modifier = Modifier) {
    val c = toneColor(tone)
    Row(
        modifier
            .heightIn(min = 24.dp)
            .clip(CircleShape)
            .background(c.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(c))
        Spacer(Modifier.width(6.dp))
        Text(FileOps.ltr(label), style = MaterialTheme.typography.labelMedium, color = c, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Thick rounded usage bar; turns amber above 75 % and red above 90 %. */
@Composable
fun VxUsageBar(fraction: Float, modifier: Modifier = Modifier, tone: VxTone = VxTone.Info) {
    val f = fraction.coerceIn(0f, 1f)
    val c = when {
        f > 0.9f -> toneColor(VxTone.Danger)
        f > 0.75f -> toneColor(VxTone.Warning)
        else -> toneColor(tone)
    }
    LinearProgressIndicator(
        progress = { f },
        modifier = modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        color = c,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    )
}

/** Empty / error / permission state inside a calm glass card. */
@Composable
fun VxEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    tone: VxTone = VxTone.Info,
    modifier: Modifier = Modifier,
    onAction: (() -> Unit)? = null
) {
    VxCard(modifier = modifier.fillMaxWidth(), padding = VxSpace.xxl) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            VxIconTile(icon, toneColor(tone), 68.dp)
            Spacer(Modifier.height(VxSpace.lg))
            Text(FileOps.ltr(title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(VxSpace.xs))
            Text(
                FileOps.ltr(message),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(VxSpace.xl))
                VxPrimaryButton(text = actionLabel, onClick = onAction, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** Toggle switch. */
@Composable
fun VxSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(checked, onCheckedChange)
}

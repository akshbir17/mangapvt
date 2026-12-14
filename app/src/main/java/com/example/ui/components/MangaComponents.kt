package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ImportanceLevel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalDeimosColors

/**
 * Subtle Japanese manga halftone dot texture background modifier.
 */
fun Modifier.halftonePattern(
    dotColor: Color,
    spacingDp: Dp = 8.dp,
    radiusDp: Dp = 1.dp
): Modifier = drawBehind {
    val step = spacingDp.toPx()
    val radius = radiusDp.toPx()
    if (step <= 0f) return@drawBehind
    var y = step / 2f
    var row = 0
    while (y < size.height) {
        var x = if (row % 2 == 0) step / 2f else step
        while (x < size.width) {
            drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
            x += step
        }
        y += step
        row++
    }
}

/**
 * Diagonal manga screentone hatching accent for high-emphasis monochrome blocks.
 */
fun Modifier.mangaHatchAccent(
    lineColor: Color,
    spacingDp: Dp = 9.dp
): Modifier = drawBehind {
    val step = spacingDp.toPx()
    var x = -size.height
    while (x < size.width + size.height) {
        drawLine(
            color = lineColor,
            start = Offset(x, size.height),
            end = Offset(x + size.height, 0f),
            strokeWidth = 1f
        )
        x += step
    }
}

/**
 * Signature comic-panel card with crisp ink border and hard offset drop shadow.
 */
@Composable
fun MangaPanelCard(
    modifier: Modifier = Modifier,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 1.75.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    withHalftone: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val deimos = LocalDeimosColors.current
    Box(modifier = modifier) {
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .background(deimos.hardShadow)
            )
        }
        val baseModifier = Modifier
            .fillMaxWidth()
            .background(containerColor)
            .then(
                if (withHalftone) Modifier.halftonePattern(deimos.halftoneDot, 9.dp, 1.dp)
                else Modifier
            )
            .border(borderWidth, deimos.inkBorder)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(contentPadding)

        Column(modifier = baseModifier, content = content)
    }
}

/**
 * Editorial section header with manga issue number stamp and horizontal rule.
 */
@Composable
fun MangaSectionHeader(
    title: String,
    issueTag: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val deimos = LocalDeimosColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .background(deimos.invertedSurface)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = issueTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = deimos.onInvertedSurface
                    )
                }
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                trailing()
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(deimos.inkBorder)
        )
    }
}

/**
 * 5-Tier Monochrome Importance Badge (no color — distinguished by symbol, border, inversion, and weight).
 */
@Composable
fun ImportanceBadge(
    level: ImportanceLevel,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val deimos = LocalDeimosColors.current
    val inverted = level == ImportanceLevel.VERY_IMPORTANT || level == ImportanceLevel.ACTION_REQUIRED
    val bg = when (level) {
        ImportanceLevel.VERY_IMPORTANT -> deimos.invertedSurface
        ImportanceLevel.ACTION_REQUIRED -> deimos.invertedSurface
        ImportanceLevel.IMPORTANT -> MaterialTheme.colorScheme.surface
        ImportanceLevel.REFERENCE -> MaterialTheme.colorScheme.surfaceVariant
        ImportanceLevel.IDEA -> MaterialTheme.colorScheme.surface
    }
    val fg = if (inverted) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
    val borderStroke = when (level) {
        ImportanceLevel.VERY_IMPORTANT -> 2.dp
        ImportanceLevel.IMPORTANT -> 1.75.dp
        ImportanceLevel.ACTION_REQUIRED -> 1.5.dp
        ImportanceLevel.REFERENCE -> 1.dp
        ImportanceLevel.IDEA -> 1.25.dp
    }

    Row(
        modifier = modifier
            .background(bg)
            .border(borderStroke, deimos.inkBorder)
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "[${level.badgeSymbol}]",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = fg
        )
        Text(
            text = if (compact) level.shortLabel else level.displayName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

/**
 * Speech-bubble inspired monochrome callout box used for Marked Points.
 */
@Composable
fun MangaSpeechCallout(
    level: ImportanceLevel,
    text: String,
    sourceLabel: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailingActions: (@Composable () -> Unit)? = null
) {
    val deimos = LocalDeimosColors.current
    val isHeavy = level == ImportanceLevel.VERY_IMPORTANT
    val isHatch = level == ImportanceLevel.ACTION_REQUIRED
    val containerBg = if (isHeavy) deimos.invertedSurface else MaterialTheme.colorScheme.surface
    val textColor = if (isHeavy) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerBg)
                .then(
                    if (isHatch) Modifier.mangaHatchAccent(deimos.halftoneDot, 10.dp)
                    else Modifier
                )
                .border(if (isHeavy) 2.5.dp else 1.75.dp, deimos.inkBorder)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ImportanceBadge(level = level)
                    if (trailingActions != null) {
                        trailingActions()
                    }
                }
                Text(
                    text = parseInlineMonochromeMarkdown(text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
                if (!sourceLabel.isNullOrBlank()) {
                    Text(
                        text = "↳ $sourceLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHeavy) deimos.onInvertedSurface.copy(alpha = 0.78f) else deimos.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        // Subtle comic speech-bubble tail
        Canvas(
            modifier = Modifier
                .padding(start = 20.dp)
                .size(width = 18.dp, height = 9.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.35f, size.height)
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = path, color = containerBg)
            drawPath(
                path = path,
                color = deimos.inkBorder,
                style = Stroke(width = 3.5f)
            )
        }
    }
}

@Composable
fun MangaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun MangaOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val deimos = LocalDeimosColors.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(1.5.dp, deimos.inkBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onBackground
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun MangaTagChip(
    label: String,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val deimos = LocalDeimosColors.current
    val bg = if (selected) deimos.invertedSurface else MaterialTheme.colorScheme.surface
    val fg = if (selected) deimos.onInvertedSurface else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 32.dp)
            .background(bg)
            .border(1.25.dp, deimos.inkBorder)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MangaEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val deimos = LocalDeimosColors.current
    val grayscale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 210.dp, height = 148.dp)
                .border(1.75.dp, deimos.inkBorder)
                .clip(RoundedCornerShape(0.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_manga_empty_1797272306166),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                colorFilter = grayscale,
                modifier = Modifier.matchParentSize()
            )
        }
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = deimos.mutedText
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            MangaButton(text = actionLabel, onClick = onAction)
        }
    }
}

/**
 * Lightweight inline renderer for **bold**, *italic*, and `code` spans in monochrome notes.
 */
fun parseInlineMonochromeMarkdown(input: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < input.length) {
            when {
                input.startsWith("**", i) -> {
                    val end = input.indexOf("**", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                            append(input.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(input[i])
                        i++
                    }
                }
                input.startsWith("*", i) -> {
                    val end = input.indexOf("*", i + 1)
                    if (end != -1) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(input.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(input[i])
                        i++
                    }
                }
                input.startsWith("`", i) -> {
                    val end = input.indexOf("`", i + 1)
                    if (end != -1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(input.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(input[i])
                        i++
                    }
                }
                else -> {
                    append(input[i])
                    i++
                }
            }
        }
    }
}

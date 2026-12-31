package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassTokens
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.cos
import kotlin.math.sin

val LocalRootHazeState = compositionLocalOf<HazeState?> { null }

@Composable
fun AmbientGlassBackground(
    animateBlobs: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val driftPhase = if (animateBlobs) {
        val infiniteTransition = rememberInfiniteTransition(label = "ambientMeshDrift")
        val phase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "meshPhase"
        )
        phase
    } else {
        0f
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.meshBase)
    ) {
        val w = size.width
        val h = size.height
        val shiftX = if (animateBlobs) cos(driftPhase) * w * 0.06f else 0f
        val shiftY = if (animateBlobs) sin(driftPhase) * h * 0.04f else 0f

        // Top-right warm cream/violet aura
        val blob1Center = Offset(w * 0.82f + shiftX, h * 0.14f - shiftY)
        val blob1Radius = maxOf(w, h) * 0.56f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tokens.meshBlobOne, Color.Transparent),
                center = blob1Center,
                radius = blob1Radius
            ),
            radius = blob1Radius,
            center = blob1Center
        )

        // Top-left pale sage/turquoise glow
        val blob2Center = Offset(w * 0.16f - shiftX * 0.8f, h * 0.28f + shiftY)
        val blob2Radius = maxOf(w, h) * 0.54f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tokens.meshBlobTwo, Color.Transparent),
                center = blob2Center,
                radius = blob2Radius
            ),
            radius = blob2Radius,
            center = blob2Center
        )

        // Mid-bottom soft sand/navy mist
        val blob3Center = Offset(w * 0.65f - shiftX * 0.6f, h * 0.68f - shiftY * 0.7f)
        val blob3Radius = maxOf(w, h) * 0.62f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tokens.meshBlobThree, Color.Transparent),
                center = blob3Center,
                radius = blob3Radius
            ),
            radius = blob3Radius,
            center = blob3Center
        )

        // Bottom-left luminous turquoise/indigo highlight
        val blob4Center = Offset(w * 0.24f + shiftX * 0.9f, h * 0.86f + shiftY * 0.5f)
        val blob4Radius = maxOf(w, h) * 0.52f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tokens.meshBlobFour, Color.Transparent),
                center = blob4Center,
                radius = blob4Radius
            ),
            radius = blob4Radius,
            center = blob4Center
        )
    }
}

@Composable
fun Modifier.iosGlassSurface(
    hazeState: HazeState? = LocalRootHazeState.current,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    blurRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    borderBrush: Brush? = null
): Modifier {
    val tokens = LocalGlassTokens.current
    val resolvedTint = tintColor ?: tokens.cardTint
    val resolvedBorder = borderBrush ?: Brush.verticalGradient(
        colors = listOf(tokens.borderTop, tokens.borderBottom)
    )
    val clipped = this.clip(shape)
    val blurred = if (hazeState != null) {
        clipped.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = tokens.fallbackBackdrop,
                tint = HazeTint(resolvedTint),
                blurRadius = blurRadius,
                noiseFactor = 0.05f
            )
        )
    } else {
        clipped.background(resolvedTint)
    }
    return blurred
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(tokens.specularTop, tokens.specularBottom, Color.Transparent)
            )
        )
        .border(width = borderWidth, brush = resolvedBorder, shape = shape)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    blurRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    borderBrush: Brush? = null,
    onClick: (() -> Unit)? = null,
    hazeState: HazeState? = LocalRootHazeState.current,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassCardScale"
    )

    val cardModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .iosGlassSurface(
            hazeState = hazeState,
            shape = shape,
            tintColor = tintColor,
            blurRadius = blurRadius,
            borderWidth = borderWidth,
            borderBrush = borderBrush
        )
        .let { base ->
            if (onClick != null) {
                base.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
            } else {
                base
            }
        }

    Box(modifier = cardModifier, content = content)
}

@Composable
fun GlassHeaderCircleButton(
    onClick: () -> Unit,
    testTag: String,
    highlighted: Boolean = false,
    hazeState: HazeState? = LocalRootHazeState.current,
    content: @Composable () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val tint = if (highlighted) tokens.accentTint else tokens.elevatedCardTint
    Box(
        modifier = Modifier
            .size(48.dp)
            .iosGlassSurface(
                hazeState = hazeState,
                shape = CircleShape,
                tintColor = tint,
                blurRadius = 20.dp
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {
            content()
        }
    }
}

@Composable
fun GlassStickyTopBar(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalRootHazeState.current,
    navigationIcon: (@Composable () -> Unit)? = null,
    title: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalGlassTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .let { base ->
                if (hazeState != null) {
                    base.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            backgroundColor = tokens.fallbackBackdrop,
                            tint = HazeTint(tokens.barTint),
                            blurRadius = 28.dp,
                            noiseFactor = 0.05f
                        )
                    )
                } else {
                    base.background(tokens.barTint)
                }
            }
            .background(
                Brush.verticalGradient(
                    listOf(tokens.specularTop.copy(alpha = 0.16f), Color.Transparent)
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (navigationIcon != null) {
                navigationIcon()
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                title()
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = actions
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(tokens.hairlineDivider)
        )
    }
}

@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    hazeState: HazeState? = LocalRootHazeState.current
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        tintColor = tokens.elevatedCardTint,
        blurRadius = 22.dp,
        hazeState = hazeState
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "پاک کردن",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = if (onSearch != null) {
                KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search)
            } else {
                KeyboardOptions.Default
            },
            keyboardActions = if (onSearch != null) {
                KeyboardActions(onSearch = { onSearch() })
            } else {
                KeyboardActions.Default
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassModalBottomSheet(
    onDismissRequest: () -> Unit,
    hazeState: HazeState? = LocalRootHazeState.current,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = if (tokens.isDark) 0.52f else 0.28f),
        tonalElevation = 0.dp,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .iosGlassSurface(
                    hazeState = hazeState,
                    shape = sheetShape,
                    tintColor = tokens.sheetTint,
                    blurRadius = 30.dp,
                    borderWidth = 1.dp,
                    borderBrush = Brush.verticalGradient(
                        colors = listOf(tokens.borderTop, tokens.borderBottom.copy(alpha = 0.05f))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp)
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f))
            )
            content()
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

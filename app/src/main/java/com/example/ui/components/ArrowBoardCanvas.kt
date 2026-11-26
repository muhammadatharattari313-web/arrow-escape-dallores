package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.ArrowEntity
import com.example.model.Direction
import com.example.model.GridPos
import com.example.ui.theme.GridDotColor
import com.example.ui.theme.NavyBoard
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.ExitingArrowState
import com.example.viewmodel.ParticleBurstEvent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class SparkParticle(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float,
    val bornTimeMs: Long,
    val lifetimeMs: Long
)

private data class BoardMetrics(
    val cellSize: Float,
    val originX: Float,
    val originY: Float
) {
    fun centerOf(pos: GridPos): Offset = Offset(
        x = originX + (pos.col + 0.5f) * cellSize,
        y = originY + (pos.row + 0.5f) * cellSize
    )
}

@Composable
fun ArrowBoardCanvas(
    cols: Int,
    rows: Int,
    activeArrows: List<ArrowEntity>,
    exitingArrows: List<ExitingArrowState>,
    hintArrowId: Int?,
    blockedArrowId: Int?,
    blockedTimestampMs: Long,
    burstEvent: ParticleBurstEvent?,
    onArrowTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val particles = remember { mutableStateListOf<SparkParticle>() }
    var frameNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Pinch-to-zoom and pan state (resets automatically when grid dimensions change)
    var zoomScale by remember(cols, rows) { mutableFloatStateOf(1f) }
    var panOffset by remember(cols, rows) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (zoomScale * zoomChange).coerceIn(1f, 3.0f)
        zoomScale = newScale
        if (newScale <= 1.02f) {
            panOffset = Offset.Zero
        } else {
            val maxPanX = (containerSize.width * (newScale - 1f)) / 2f
            val maxPanY = (containerSize.height * (newScale - 1f)) / 2f
            panOffset = Offset(
                x = (panOffset.x + panChange.x).coerceIn(-maxPanX, maxPanX),
                y = (panOffset.y + panChange.y).coerceIn(-maxPanY, maxPanY)
            )
        }
    }

    val hasLiveAnimations = exitingArrows.isNotEmpty() || blockedArrowId != null || particles.isNotEmpty()
    LaunchedEffect(hasLiveAnimations) {
        while (hasLiveAnimations) {
            withFrameNanos {
                val now = System.currentTimeMillis()
                frameNowMs = now
                particles.removeAll { now - it.bornTimeMs > it.lifetimeMs }
            }
        }
    }

    // Spawn 2D spark particles on exit or collision
    LaunchedEffect(burstEvent?.id) {
        val event = burstEvent ?: return@LaunchedEffect
        val now = System.currentTimeMillis()
        frameNowMs = now
        val rng = Random(event.id)
        val count = if (event.isCollision) 12 else 16
        repeat(count) {
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = (if (event.isCollision) 110f else 170f) + rng.nextFloat() * 180f
            particles.add(
                SparkParticle(
                    startX = event.cell.col.toFloat(),
                    startY = event.cell.row.toFloat(),
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    color = event.color.core,
                    radius = 3.5f + rng.nextFloat() * 4.5f,
                    bornTimeMs = now,
                    lifetimeMs = if (event.isCollision) 360L else 460L
                )
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "hint_pulse")
    val hintPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_alpha"
    )

    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(NavyBoard)
            .border(1.5.dp, NavyBorder.copy(alpha = 0.7f), shape)
            .onSizeChanged { containerSize = it }
            .transformable(state = transformState)
            .padding(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = zoomScale,
                    scaleY = zoomScale,
                    translationX = panOffset.x,
                    translationY = panOffset.y
                )
                .testTag("puzzle_board_canvas")
                .pointerInput(activeArrows, cols, rows) {
                    detectTapGestures { tapOffset ->
                        val metrics = computeMetrics(
                            width = size.width.toFloat(),
                            height = size.height.toFloat(),
                            cols = cols,
                            rows = rows
                        )
                        val tappedId = findTappedArrowId(
                            tap = tapOffset,
                            arrows = activeArrows,
                            metrics = metrics
                        )
                        if (tappedId != null) {
                            onArrowTapped(tappedId)
                        }
                    }
                }
        ) {
            val metrics = computeMetrics(size.width, size.height, cols, rows)
            val strokeW = (metrics.cellSize * 0.28f).coerceIn(4.5f, 20f)

            // 1. Subtle 2D grid anchor dots
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val center = metrics.centerOf(GridPos(c, r))
                    drawCircle(
                        color = GridDotColor,
                        radius = (metrics.cellSize * 0.06f).coerceIn(1.2f, 3.8f),
                        center = center
                    )
                }
            }

            // 2. Hint exit-ray dashed guide if active
            if (hintArrowId != null) {
                val hinted = activeArrows.firstOrNull { it.id == hintArrowId }
                if (hinted != null) {
                    val headCenter = metrics.centerOf(hinted.head)
                    val endEdge = when (hinted.direction) {
                        Direction.UP -> Offset(headCenter.x, 0f)
                        Direction.DOWN -> Offset(headCenter.x, size.height)
                        Direction.LEFT -> Offset(0f, headCenter.y)
                        Direction.RIGHT -> Offset(size.width, headCenter.y)
                    }
                    drawLine(
                        color = NeonYellow.copy(alpha = 0.45f * hintPulse),
                        start = headCenter,
                        end = endEdge,
                        strokeWidth = strokeW * 0.45f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 3. Active arrows
            val now = frameNowMs
            for (arrow in activeArrows) {
                val isHinted = arrow.id == hintArrowId
                val isBlocked = arrow.id == blockedArrowId
                val shakeOffset = if (isBlocked) {
                    val elapsed = (now - blockedTimestampMs).coerceIn(0L, 350L)
                    val decay = 1f - (elapsed / 350f)
                    val osc = sin(elapsed * 0.08f) * metrics.cellSize * 0.16f * decay
                    val nudge = sin((elapsed / 350f) * PI.toFloat()) * metrics.cellSize * 0.14f
                    Offset(
                        x = arrow.direction.dx * nudge + (if (arrow.direction.dx == 0) osc else 0f),
                        y = arrow.direction.dy * nudge + (if (arrow.direction.dy == 0) osc else 0f)
                    )
                } else Offset.Zero

                drawNeonArrow(
                    arrow = arrow,
                    metrics = metrics,
                    strokeW = strokeW,
                    offset = shakeOffset,
                    alpha = 1f,
                    overrideColor = if (isBlocked) NeonCoral else null,
                    hintGlowStrength = if (isHinted) hintPulse else 0f
                )
            }

            // 4. Exiting arrows sliding out along their direction vector
            val maxTravel = maxOf(size.width, size.height) * 0.9f
            for (exiting in exitingArrows) {
                val t = ((now - exiting.startTimeMs) / 340f).coerceIn(0f, 1f)
                val eased = t * t * (3f - 2f * t)
                val travelDist = eased * maxTravel
                val slideOffset = Offset(
                    x = exiting.arrow.direction.dx * travelDist,
                    y = exiting.arrow.direction.dy * travelDist
                )
                drawNeonArrow(
                    arrow = exiting.arrow,
                    metrics = metrics,
                    strokeW = strokeW,
                    offset = slideOffset,
                    alpha = (1f - t * 0.85f).coerceIn(0f, 1f),
                    overrideColor = null,
                    hintGlowStrength = 0f
                )
            }

            // 5. 2D spark particles
            for (p in particles) {
                val age = (now - p.bornTimeMs).toFloat()
                val progress = (age / p.lifetimeMs).coerceIn(0f, 1f)
                val baseCenter = metrics.centerOf(GridPos(p.startX.toInt(), p.startY.toInt()))
                val px = baseCenter.x + p.vx * (age / 1000f)
                val py = baseCenter.y + p.vy * (age / 1000f)
                drawCircle(
                    color = p.color.copy(alpha = 1f - progress),
                    radius = p.radius * (1f - progress * 0.5f),
                    center = Offset(px, py)
                )
            }
        }

        if (zoomScale > 1.05f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        zoomScale = 1f
                        panOffset = Offset.Zero
                    },
                shape = RoundedCornerShape(50),
                color = NavyElevated.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, NeonCyan)
            ) {
                Text(
                    text = "Reset Zoom",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawNeonArrow(
    arrow: ArrowEntity,
    metrics: BoardMetrics,
    strokeW: Float,
    offset: Offset,
    alpha: Float,
    overrideColor: Color?,
    hintGlowStrength: Float
) {
    if (arrow.cells.isEmpty()) return
    val coreColor = (overrideColor ?: arrow.color.core).copy(alpha = alpha)
    val glowColor = (overrideColor ?: arrow.color.core).copy(alpha = alpha * 0.28f)

    val points = arrow.cells.map { metrics.centerOf(it) + offset }
    val headCenter = points.last()
    val dir = arrow.direction
    val tipPullback = metrics.cellSize * 0.14f
    val lineEnd = Offset(
        x = headCenter.x - dir.dx * tipPullback,
        y = headCenter.y - dir.dy * tipPullback
    )

    val bodyPath = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size - 1) {
            lineTo(points[i].x, points[i].y)
        }
        if (points.size >= 2) {
            lineTo(lineEnd.x, lineEnd.y)
        }
    }

    if (hintGlowStrength > 0f) {
        drawPath(
            path = bodyPath,
            color = Color.White.copy(alpha = 0.35f * hintGlowStrength),
            style = Stroke(width = strokeW * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    drawPath(
        path = bodyPath,
        color = glowColor,
        style = Stroke(width = strokeW * 1.95f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    drawPath(
        path = bodyPath,
        color = coreColor,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    drawPath(
        path = bodyPath,
        color = Color.White.copy(alpha = alpha * 0.28f),
        style = Stroke(width = strokeW * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val headLen = metrics.cellSize * 0.42f
    val headHalfWidth = strokeW * 1.15f
    val tip = Offset(
        x = headCenter.x + dir.dx * (headLen * 0.55f),
        y = headCenter.y + dir.dy * (headLen * 0.55f)
    )
    val baseCenter = Offset(
        x = headCenter.x - dir.dx * (headLen * 0.45f),
        y = headCenter.y - dir.dy * (headLen * 0.45f)
    )
    val perpX = -dir.dy.toFloat()
    val perpY = dir.dx.toFloat()
    val leftWing = Offset(baseCenter.x + perpX * headHalfWidth, baseCenter.y + perpY * headHalfWidth)
    val rightWing = Offset(baseCenter.x - perpX * headHalfWidth, baseCenter.y - perpY * headHalfWidth)

    val headPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(leftWing.x, leftWing.y)
        lineTo(rightWing.x, rightWing.y)
        close()
    }

    drawPath(path = headPath, color = glowColor, style = Stroke(width = strokeW * 0.8f, join = StrokeJoin.Round))
    drawPath(path = headPath, color = coreColor)
}

private fun computeMetrics(
    width: Float,
    height: Float,
    cols: Int,
    rows: Int
): BoardMetrics {
    val safeCols = cols.coerceAtLeast(1)
    val safeRows = rows.coerceAtLeast(1)
    val padding = 14f
    val availW = (width - padding * 2f).coerceAtLeast(1f)
    val availH = (height - padding * 2f).coerceAtLeast(1f)
    val cellSize = minOf(availW / safeCols, availH / safeRows)
    val boardW = cellSize * safeCols
    val boardH = cellSize * safeRows
    return BoardMetrics(
        cellSize = cellSize,
        originX = (width - boardW) / 2f,
        originY = (height - boardH) / 2f
    )
}

private fun findTappedArrowId(
    tap: Offset,
    arrows: List<ArrowEntity>,
    metrics: BoardMetrics
): Int? {
    val maxHitDist = metrics.cellSize * 0.64f
    var bestId: Int? = null
    var bestDist = Float.MAX_VALUE

    for (arrow in arrows) {
        val pts = arrow.cells.map { metrics.centerOf(it) }
        for (i in pts.indices) {
            val dPoint = hypot(tap.x - pts[i].x, tap.y - pts[i].y)
            if (dPoint < bestDist) {
                bestDist = dPoint
                bestId = arrow.id
            }
            if (i + 1 < pts.size) {
                val dSeg = distanceToSegment(tap, pts[i], pts[i + 1])
                if (dSeg < bestDist) {
                    bestDist = dSeg
                    bestId = arrow.id
                }
            }
        }
    }
    return if (bestDist <= maxHitDist) bestId else null
}

private fun distanceToSegment(p: Offset, a: Offset, b: Offset): Float {
    val abX = b.x - a.x
    val abY = b.y - a.y
    val lenSq = abX * abX + abY * abY
    if (lenSq <= 0.0001f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * abX + (p.y - a.y) * abY) / lenSq).coerceIn(0f, 1f)
    val projX = a.x + t * abX
    val projY = a.y + t * abY
    return hypot(p.x - projX, p.y - projY)
}

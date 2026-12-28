package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineCreamVariant
import com.example.ui.theme.PureCardSurface

/**
 * Renders a deterministic QR-style pass graphic from the pass code using crisp
 * NavyPrimary finder patterns and an Emerald center shield marker.
 */
@Composable
fun QrPassGraphic(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp
) {
    val gridSize = 21
    val matrix = remember(payload) { buildQrMatrix(payload, gridSize) }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(PureCardSurface)
            .border(1.dp, OutlineCreamVariant, RoundedCornerShape(16.dp))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size - 28.dp)
                .semantics { contentDescription = "Gate pass QR code for $payload" }
        ) {
            val cell = this.size.width / gridSize

            fun drawFinder(originX: Int, originY: Int) {
                // Outer 7x7 navy square
                drawRoundRect(
                    color = NavyPrimary,
                    topLeft = Offset(originX * cell, originY * cell),
                    size = Size(7 * cell, 7 * cell),
                    cornerRadius = CornerRadius(cell * 1.1f, cell * 1.1f)
                )
                // Inner 5x5 white cutout
                drawRoundRect(
                    color = PureCardSurface,
                    topLeft = Offset((originX + 1) * cell, (originY + 1) * cell),
                    size = Size(5 * cell, 5 * cell),
                    cornerRadius = CornerRadius(cell * 0.6f, cell * 0.6f)
                )
                // Core 3x3 navy block
                drawRoundRect(
                    color = NavyPrimary,
                    topLeft = Offset((originX + 2) * cell, (originY + 2) * cell),
                    size = Size(3 * cell, 3 * cell),
                    cornerRadius = CornerRadius(cell * 0.45f, cell * 0.45f)
                )
            }

            // Data modules
            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    val inTopLeft = r < 8 && c < 8
                    val inTopRight = r < 8 && c >= gridSize - 8
                    val inBottomLeft = r >= gridSize - 8 && c < 8
                    val inCenter = r in 8..12 && c in 8..12
                    if (inTopLeft || inTopRight || inBottomLeft || inCenter) continue
                    if (matrix[r][c]) {
                        drawRoundRect(
                            color = NavyPrimary,
                            topLeft = Offset(c * cell + cell * 0.08f, r * cell + cell * 0.08f),
                            size = Size(cell * 0.84f, cell * 0.84f),
                            cornerRadius = CornerRadius(cell * 0.2f, cell * 0.2f)
                        )
                    }
                }
            }

            drawFinder(0, 0)
            drawFinder(gridSize - 7, 0)
            drawFinder(0, gridSize - 7)

            // Branded emerald center badge
            drawRoundRect(
                color = PureCardSurface,
                topLeft = Offset(8 * cell, 8 * cell),
                size = Size(5 * cell, 5 * cell),
                cornerRadius = CornerRadius(cell * 1.1f, cell * 1.1f)
            )
            drawRoundRect(
                color = EmeraldSecondary,
                topLeft = Offset(8.6f * cell, 8.6f * cell),
                size = Size(3.8f * cell, 3.8f * cell),
                cornerRadius = CornerRadius(cell * 0.9f, cell * 0.9f)
            )
            drawCircle(
                color = PureCardSurface,
                radius = cell * 0.72f,
                center = Offset(10.5f * cell, 10.5f * cell)
            )
        }
    }
}

private fun buildQrMatrix(seed: String, size: Int): Array<BooleanArray> {
    var hash = 2166136261u
    seed.forEach { ch ->
        hash = (hash xor ch.code.toUInt()) * 16777619u
    }
    var state = if (hash == 0u) 0x9E3779B9u else hash
    return Array(size) { r ->
        BooleanArray(size) { c ->
            // Timing pattern feel on row/col 6
            if (r == 6 || c == 6) {
                (r + c) % 2 == 0
            } else {
                state = state xor (state shl 13)
                state = state xor (state shr 17)
                state = state xor (state shl 5)
                (state and 1u) == 1u
            }
        }
    }
}

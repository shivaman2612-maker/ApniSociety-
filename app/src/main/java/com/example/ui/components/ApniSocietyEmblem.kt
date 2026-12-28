package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.WixMadeforDisplay

/**
 * Custom vector emblem mirroring the Apni Society logo:
 * Deep navy arch portal, saffron pitched rooftop, residential tower,
 * emerald lotus leaves, and saffron center bud.
 */
@Composable
fun ApniSocietyEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Apni Society Emblem" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Rounded outer badge backdrop in deep navy
        drawRoundRect(
            color = NavyPrimary,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
        )

        // Inner warm cream arch
        val archPath = Path().apply {
            moveTo(w * 0.22f, h * 0.80f)
            lineTo(w * 0.22f, h * 0.44f)
            cubicTo(w * 0.22f, h * 0.14f, w * 0.78f, h * 0.14f, w * 0.78f, h * 0.44f)
            lineTo(w * 0.78f, h * 0.80f)
            close()
        }
        drawPath(archPath, color = CreamSurface)

        // Saffron pitched roof
        val roofPath = Path().apply {
            moveTo(w * 0.50f, h * 0.26f)
            lineTo(w * 0.71f, h * 0.43f)
            lineTo(w * 0.29f, h * 0.43f)
            close()
        }
        drawPath(roofPath, color = SaffronWarning)

        // Navy tower body
        drawRect(
            color = NavyPrimary,
            topLeft = Offset(w * 0.36f, h * 0.44f),
            size = Size(w * 0.28f, h * 0.24f)
        )

        // Warm lit cream windows
        val winW = w * 0.065f
        val winH = h * 0.065f
        val winOffsets = listOf(
            Offset(w * 0.405f, h * 0.48f),
            Offset(w * 0.53f, h * 0.48f),
            Offset(w * 0.405f, h * 0.575f),
            Offset(w * 0.53f, h * 0.575f),
        )
        winOffsets.forEach { offset ->
            drawRoundRect(
                color = CreamSurface,
                topLeft = offset,
                size = Size(winW, winH),
                cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
            )
        }

        // Emerald left lotus leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.25f, h * 0.71f)
            cubicTo(w * 0.34f, h * 0.64f, w * 0.44f, h * 0.69f, w * 0.50f, h * 0.77f)
            cubicTo(w * 0.40f, h * 0.81f, w * 0.30f, h * 0.78f, w * 0.25f, h * 0.71f)
            close()
        }
        drawPath(leftLeaf, color = EmeraldSecondary)

        // Emerald right lotus leaf
        val rightLeaf = Path().apply {
            moveTo(w * 0.75f, h * 0.71f)
            cubicTo(w * 0.66f, h * 0.64f, w * 0.56f, h * 0.69f, w * 0.50f, h * 0.77f)
            cubicTo(w * 0.60f, h * 0.81f, w * 0.70f, h * 0.78f, w * 0.75f, h * 0.71f)
            close()
        }
        drawPath(rightLeaf, color = EmeraldSecondary)

        // Center saffron lotus bud
        val bud = Path().apply {
            moveTo(w * 0.50f, h * 0.67f)
            cubicTo(w * 0.545f, h * 0.71f, w * 0.545f, h * 0.76f, w * 0.50f, h * 0.79f)
            cubicTo(w * 0.455f, h * 0.76f, w * 0.455f, h * 0.71f, w * 0.50f, h * 0.67f)
            close()
        }
        drawPath(bud, color = SaffronWarning)
    }
}

@Composable
fun ApniSocietyWordmark(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 36.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ApniSocietyEmblem(size = emblemSize)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = NavyPrimary, fontWeight = FontWeight.Bold)) {
                    append("Apni")
                }
                append(" ")
                withStyle(SpanStyle(color = EmeraldSecondary, fontWeight = FontWeight.Bold)) {
                    append("Society")
                }
            },
            fontFamily = WixMadeforDisplay,
            fontSize = 19.sp,
            letterSpacing = (-0.3).sp
        )
    }
}

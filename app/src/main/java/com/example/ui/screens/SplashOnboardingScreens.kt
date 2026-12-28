package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.LogoCreamBackdrop
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.SocietyTheme
import com.example.ui.theme.WixMadeforDisplay
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.86f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(1750)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LogoCreamBackdrop)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        ) {
            Image(
                painter = painterResource(id = R.drawable.apni_society_logo),
                contentDescription = "Apni Society Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(170.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Aapki Society, Aapka Digital Management.",
                style = MaterialTheme.typography.titleMedium,
                color = NavyPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Smart • Secure • Paperless",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldSecondary,
                letterSpacing = 1.2.sp
            )
        }

        // Bottom subtle brand tricolor bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.width(24.dp).height(4.dp).clip(CircleShape).background(SaffronWarning))
                Box(modifier = Modifier.width(24.dp).height(4.dp).clip(CircleShape).background(NavyPrimary))
                Box(modifier = Modifier.width(24.dp).height(4.dp).clip(CircleShape).background(EmeraldSecondary))
            }
            Text(
                text = "Made for Indian Housing Societies",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
        }
    }
}

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val badge: String,
    val accentBg: Color,
    val kind: Int
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Smart Society\nManagement",
                subtitle = "Run your entire housing society from one unified platform—notices, residents, staff, and amenities effortlessly synced.",
                badge = "01 • DIGITAL COMMITTEE",
                accentBg = NavyContainer,
                kind = 0
            ),
            OnboardingPage(
                title = "Manage Visitors\nand Security",
                subtitle = "Approve deliveries, pre-invite guests with instant QR Gate Passes, and keep your society gate logs 100% digital.",
                badge = "02 • GATE SECURITY",
                accentBg = EmeraldContainer,
                kind = 1
            ),
            OnboardingPage(
                title = "Maintenance Dues\nand Complaints",
                subtitle = "View monthly maintenance dues, see payment status verified by your Society Admin, and track complaints step-by-step.",
                badge = "03 • DUES & HELPDESK",
                accentBg = SaffronContainer,
                kind = 2
            ),
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Top row with emblem and Skip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.apni_society_emblem),
                    contentDescription = "Apni Society",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Text(
                    text = "Apni Society",
                    fontFamily = WixMadeforDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = colors.onBackground
                )
            }
            if (pagerState.currentPage < pages.lastIndex) {
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = if (SocietyTheme.colors.isDark) colors.surfaceContainer else page.accentBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                ) {
                    OnboardingIllustration(kind = page.kind, modifier = Modifier.fillMaxSize().padding(28.dp))
                }
                Spacer(Modifier.height(28.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer
                ) {
                    Text(
                        text = page.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = page.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        // Bottom indicators + action button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(pages.size) { i ->
                    val active = pagerState.currentPage == i
                    val w by animateDpAsState(if (active) 28.dp else 8.dp, label = "dot_w")
                    Box(
                        modifier = Modifier
                            .width(w)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(if (active) NavyPrimary else colors.outlineVariant)
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < pages.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onComplete()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pagerState.currentPage == pages.lastIndex) EmeraldSecondary else NavyPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(
                    text = if (pagerState.currentPage == pages.lastIndex) "Get Started" else "Next",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(6.dp))
                androidx.compose.material3.Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun OnboardingIllustration(kind: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (kind) {
            0 -> {
                // Residential towers + notice card + lotus ground arc
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.14f, h * 0.25f),
                    size = Size(w * 0.26f, h * 0.62f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = NavyPrimary,
                    topLeft = Offset(w * 0.36f, h * 0.10f),
                    size = Size(w * 0.28f, h * 0.77f),
                    cornerRadius = CornerRadius(22f, 22f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.60f, h * 0.34f),
                    size = Size(w * 0.26f, h * 0.53f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                // Roof saffron stripes
                drawRoundRect(color = SaffronWarning, topLeft = Offset(w * 0.36f, h * 0.10f), size = Size(w * 0.28f, h * 0.055f), cornerRadius = CornerRadius(12f, 12f))
                drawRoundRect(color = EmeraldSecondary, topLeft = Offset(w * 0.60f, h * 0.34f), size = Size(w * 0.26f, h * 0.05f), cornerRadius = CornerRadius(10f, 10f))
                // Windows
                for (r in 0..3) {
                    drawRoundRect(color = EmeraldSecondary.copy(alpha = 0.9f), topLeft = Offset(w * 0.42f, h * (0.22f + r * 0.14f)), size = Size(w * 0.06f, h * 0.07f), cornerRadius = CornerRadius(6f, 6f))
                    drawRoundRect(color = Color(0xFFFAF8F3), topLeft = Offset(w * 0.52f, h * (0.22f + r * 0.14f)), size = Size(w * 0.06f, h * 0.07f), cornerRadius = CornerRadius(6f, 6f))
                }
                // Ground arc
                drawLine(color = EmeraldSecondary, start = Offset(w * 0.06f, h * 0.88f), end = Offset(w * 0.94f, h * 0.88f), strokeWidth = 10f, cap = StrokeCap.Round)
            }
            1 -> {
                // Security shield + QR check card
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.06f)
                    lineTo(w * 0.82f, h * 0.22f)
                    lineTo(w * 0.82f, h * 0.54f)
                    cubicTo(w * 0.82f, h * 0.78f, w * 0.64f, h * 0.88f, w * 0.50f, h * 0.94f)
                    cubicTo(w * 0.36f, h * 0.88f, w * 0.18f, h * 0.78f, w * 0.18f, h * 0.54f)
                    lineTo(w * 0.18f, h * 0.22f)
                    close()
                }
                drawPath(shield, color = NavyPrimary)
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.32f, h * 0.28f),
                    size = Size(w * 0.36f, h * 0.36f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                // Mini QR dots
                val cell = w * 0.075f
                val coords = listOf(0 to 0, 2 to 0, 0 to 2, 1 to 1, 2 to 2, 1 to 0, 2 to 1)
                coords.forEach { (cx, cy) ->
                    drawRoundRect(
                        color = if ((cx + cy) % 2 == 0) NavyPrimary else EmeraldSecondary,
                        topLeft = Offset(w * 0.38f + cx * cell * 1.1f, h * 0.34f + cy * cell * 1.1f),
                        size = Size(cell * 0.8f, cell * 0.8f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                // Saffron floating verified badge
                drawCircle(color = SaffronWarning, radius = w * 0.11f, center = Offset(w * 0.76f, h * 0.22f))
                val check = Path().apply {
                    moveTo(w * 0.71f, h * 0.22f)
                    lineTo(w * 0.748f, h * 0.258f)
                    lineTo(w * 0.815f, h * 0.18f)
                }
                drawPath(check, color = Color.White, style = Stroke(width = 9f, cap = StrokeCap.Round))
            }
            else -> {
                // Maintenance chart card + emerald receipt tick
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.08f, h * 0.14f),
                    size = Size(w * 0.84f, h * 0.72f),
                    cornerRadius = CornerRadius(28f, 28f)
                )
                val barHeights = listOf(0.24f, 0.36f, 0.31f, 0.44f, 0.50f)
                barHeights.forEachIndexed { idx, bh ->
                    val bx = w * (0.18f + idx * 0.135f)
                    drawRoundRect(
                        color = when {
                            idx == 4 -> EmeraldSecondary
                            idx == 3 -> SaffronWarning
                            else -> NavyPrimary
                        },
                        topLeft = Offset(bx, h * (0.74f - bh)),
                        size = Size(w * 0.085f, h * bh),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
                drawCircle(color = EmeraldSecondary, radius = w * 0.11f, center = Offset(w * 0.82f, h * 0.16f))
                val tick = Path().apply {
                    moveTo(w * 0.77f, h * 0.16f)
                    lineTo(w * 0.808f, h * 0.198f)
                    lineTo(w * 0.875f, h * 0.12f)
                }
                drawPath(tick, color = Color.White, style = Stroke(width = 9f, cap = StrokeCap.Round))
            }
        }
    }
}

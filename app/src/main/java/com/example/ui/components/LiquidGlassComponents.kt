package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.KalaTab
import com.example.ui.theme.KalaThemeTokens

@Composable
fun LiquidGlassBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val baseGradient = if (isDark) {
        listOf(Color(0xFF0A0D14), Color(0xFF131926), Color(0xFF0E141E))
    } else {
        listOf(Color(0xFFE7ECF5), Color(0xFFF3ECE7), Color(0xFFE5EDF2))
    }
    val orbModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier
            .fillMaxSize()
            .blur(56.dp)
    } else {
        Modifier.fillMaxSize()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(baseGradient)),
    ) {
        Canvas(modifier = orbModifier) {
            val w = size.width
            val h = size.height

            // Top-left warm coral-terracotta atmospheric glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0x6BE06346), Color(0x1EE06346), Color.Transparent)
                    } else {
                        listOf(Color(0x8AF4A28C), Color(0x2BF4A28C), Color.Transparent)
                    },
                    center = Offset(w * 0.14f, h * 0.14f),
                    radius = w * 0.68f,
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.14f, h * 0.14f),
            )

            // Top-right cool iOS pearl / sky refraction orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0x524678C4), Color(0x1A4678C4), Color.Transparent)
                    } else {
                        listOf(Color(0x949EC5F8), Color(0x299EC5F8), Color.Transparent)
                    },
                    center = Offset(w * 0.88f, h * 0.22f),
                    radius = w * 0.62f,
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.88f, h * 0.22f),
            )

            // Mid-lower sage mint orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0x4D3D8C61), Color(0x163D8C61), Color.Transparent)
                    } else {
                        listOf(Color(0x7A9AD2AE), Color(0x229AD2AE), Color.Transparent)
                    },
                    center = Offset(w * 0.24f, h * 0.70f),
                    radius = w * 0.65f,
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.24f, h * 0.70f),
            )

            // Bottom-right amber ochre glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0x47C98632), Color(0x12C98632), Color.Transparent)
                    } else {
                        listOf(Color(0x75F5CD8E), Color(0x20F5CD8E), Color.Transparent)
                    },
                    center = Offset(w * 0.84f, h * 0.86f),
                    radius = w * 0.58f,
                ),
                radius = w * 0.58f,
                center = Offset(w * 0.84f, h * 0.86f),
            )
        }
    }
}

@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape,
    baseColor: Color,
    borderWidthDp: Float = 1.15f,
): Modifier {
    val tokens = KalaThemeTokens.colors
    if (!tokens.isLiquidGlass) return this
    return this
        .clip(shape)
        .background(baseColor, shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    tokens.glassSpecularTop,
                    Color.Transparent,
                    tokens.glassSpecularBottom,
                ),
            ),
            shape = shape,
        )
        .border(
            BorderStroke(
                width = borderWidthDp.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        tokens.glassRimTop,
                        tokens.hairlineBorder,
                        tokens.glassRimBottom,
                    ),
                ),
            ),
            shape = shape,
        )
}

@Composable
fun LiquidGlassFloatingNavBar(
    currentTab: KalaTab,
    onSelectTab: (KalaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val dockShape = RoundedCornerShape(34.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            shape = dockShape,
            color = Color.Transparent,
            shadowElevation = if (tokens.isDark) 14.dp else 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassChrome(
                        shape = dockShape,
                        baseColor = if (tokens.isDark) Color(0xA619202D) else Color(0xB8FFFFFF),
                        borderWidthDp = 1.25f,
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KalaTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) tokens.glassPillActive else Color.Transparent,
                        label = "glassTabPill",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "glassTabContent",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(28.dp))
                            .background(pillColor)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        0.8.dp,
                                        tokens.glassRimTop.copy(alpha = 0.65f),
                                        RoundedCornerShape(28.dp),
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 7.dp, horizontal = 4.dp)
                            .testTag("nav_tab_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidGlassFloatingNavRail(
    currentTab: KalaTab,
    onSelectTab: (KalaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val railShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 12.dp, top = 16.dp, bottom = 16.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxHeight(),
            shape = railShape,
            color = Color.Transparent,
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier
                    .width(84.dp)
                    .fillMaxHeight()
                    .liquidGlassChrome(
                        shape = railShape,
                        baseColor = if (tokens.isDark) Color(0xA619202D) else Color(0xB8FFFFFF),
                        borderWidthDp = 1.25f,
                    )
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                KalaTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) tokens.glassPillActive else Color.Transparent,
                        label = "glassRailPill",
                    )
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("rail_tab_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

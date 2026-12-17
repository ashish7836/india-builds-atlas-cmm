package com.indiabuilds.atlas.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.indiabuilds.atlas.data.AtlasViewModel
import com.indiabuilds.atlas.data.Project

private val TITLES = listOf("Overview", "Explore", "Projects", "Map", "More")

@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, badge: Int, onClick: () -> Unit) {
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.20f) else Color.Transparent,
        tween(260), label = "navBg"
    )
    val fg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(260), label = "navFg"
    )
    Row(
        Modifier.clip(RoundedCornerShape(26.dp)).background(bg).bounceClick(onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgedBox(badge = { if (badge > 0) Badge { Text("$badge") } }) {
            Icon(icon, contentDescription = label, tint = fg)
        }
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(tween(280)) + fadeIn(tween(280)),
            exit = shrinkHorizontally(tween(220)) + fadeOut(tween(160))
        ) {
            Text(
                label, color = fg, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp), maxLines = 1
            )
        }
    }
}

@Composable
private fun FloatingNav(tab: Int, filterCount: Int, onTab: (Int) -> Unit) {
    Box(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            shadowElevation = 12.dp
        ) {
            Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                NavItem("Home", Icons.Default.Home, tab == 0, 0) { onTab(0) }
                NavItem("Explore", Icons.Default.Star, tab == 1, 0) { onTab(1) }
                NavItem("Projects", Icons.AutoMirrored.Filled.List, tab == 2, filterCount) { onTab(2) }
                NavItem("Map", Icons.Default.Place, tab == 3, 0) { onTab(3) }
                NavItem("More", Icons.Default.Info, tab == 4, 0) { onTab(4) }
            }
        }
    }
}

@Composable
fun AtlasApp(vm: AtlasViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    var route by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<Project?>(null) }
    var showFilters by remember { mutableStateOf(false) }
    val bg = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val dk = isDarkTheme()
    val glow = if (dk) 1f else 0.6f

    // soft aurora behind everything
    Box(
        Modifier.fillMaxSize().background(bg).drawBehind {
            drawRect(
                Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.13f * glow), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 0.02f), radius = size.width * 0.9f
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(Color(0xFF6366F1).copy(alpha = 0.14f * glow), Color.Transparent),
                    center = Offset(size.width * 1.0f, size.height * 0.35f), radius = size.width * 0.95f
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(Color(0xFF34D399).copy(alpha = 0.07f * glow), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 1.0f), radius = size.width * 0.9f
                )
            )
        }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(start = 20.dp, end = 14.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(width = 14.dp, height = 3.dp).background(Color(0xFFFF9933), RoundedCornerShape(50)))
                            Box(Modifier.width(3.dp))
                            Box(Modifier.size(width = 14.dp, height = 3.dp).background(Color.White, RoundedCornerShape(50)))
                            Box(Modifier.width(3.dp))
                            Box(Modifier.size(width = 14.dp, height = 3.dp).background(Color(0xFF138808), RoundedCornerShape(50)))
                            Text(
                                "  INDIA BUILDS", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary, letterSpacing = 2.sp
                            )
                        }
                        Crossfade(targetState = tab, animationSpec = tween(220), label = "title") { t ->
                            Text(TITLES[t], style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    if (tab == 2 || tab == 3) {
                        FilterPill(
                            label = if (vm.activeFilterCount > 0) "Filters · ${vm.activeFilterCount}" else "Filters",
                            selected = vm.activeFilterCount > 0,
                            onClick = { showFilters = true }
                        )
                    } else {
                        Text(
                            "As of ${vm.atlas.asOf}", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            bottomBar = { FloatingNav(tab, vm.activeFilterCount) { tab = it } }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        (fadeIn(tween(300)) + slideInVertically(tween(340)) { it / 22 }) togetherWith
                            fadeOut(tween(140))
                    },
                    label = "tabs"
                ) { t ->
                    when (t) {
                        0 -> HomeScreen(
                            vm,
                            onSector = { key -> vm.clearFilters(); vm.toggleSector(key); tab = 2 },
                            onStatus = { st -> vm.clearFilters(); vm.toggleStatus(st); tab = 2 },
                            onTile = { r -> route = r; tab = 1 },
                            onSearch = { tab = 2 },
                            onOpen = { selected = it }
                        )
                        1 -> ExploreScreen(vm, route, onRoute = { route = it }, onOpen = { selected = it })
                        2 -> ProjectsScreen(vm, onOpen = { selected = it })
                        3 -> MapScreen(vm, onOpen = { selected = it })
                        else -> MoreScreen(vm)
                    }
                }
            }
        }
    }

    selected?.let { DetailSheet(vm, it, onOpen = { p -> selected = p }, onDismiss = { selected = null }) }
    if (showFilters) FilterSheet(vm, onDismiss = { showFilters = false })
}

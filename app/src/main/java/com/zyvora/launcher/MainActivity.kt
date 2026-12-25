package com.zyvora.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AppEntry(val label: String, val packageName: String, val icon: Bitmap)

private enum class LauncherTab { HOME, APPS, DEV }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apps = loadApps()
        setContent {
            var query by remember { mutableStateOf("") }
            var tab by remember { mutableStateOf(LauncherTab.HOME) }
            val filtered = apps.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
            val bg = Color(0xFF080D18)
            val white = Color(0xFFF4F6FC)
            val muted = Color(0xFF9BA8BA)
            val blue = Color(0xFF91B9FF)
            val violet = Color(0xFFB6A1FF)
            val mint = Color(0xFF8FE3D0)

            MaterialTheme(colorScheme = darkColorScheme(background = bg, surface = Color(0xFF182235), primary = blue)) {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF18243A), Color(0xFF0B1220), bg))
                    )
                ) {
                    Column(Modifier.fillMaxSize().padding(start = 19.dp, end = 19.dp, top = 17.dp, bottom = 10.dp)) {
                        // One UI-inspired large, calm header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("ZYVORA  /  NEXUS", color = blue, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.2.sp)
                                Text(
                                    when (tab) {
                                        LauncherTab.HOME -> "Good evening."
                                        LauncherTab.APPS -> "Your apps."
                                        LauncherTab.DEV -> "Developer space."
                                    },
                                    color = white, fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp
                                )
                            }
                            Box(
                                Modifier.size(43.dp).clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(Color(0xFF8DBBFF), Color(0xFFB5A0FF))))
                                    .border(1.dp, Color.White.copy(alpha = .55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Z", color = Color(0xFF111827), fontSize = 22.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Spacer(Modifier.height(17.dp))

                        when (tab) {
                            LauncherTab.HOME -> {
                                HomeDashboard(
                                    apps = apps,
                                    query = query,
                                    onQuery = { query = it },
                                    onOpenApps = { tab = LauncherTab.APPS },
                                    onLaunch = { launchApp(it) },
                                    white = white,
                                    muted = muted,
                                    blue = blue,
                                    violet = violet,
                                    mint = mint
                                )
                            }
                            LauncherTab.APPS -> {
                                SearchField(query, { query = it }, white, blue)
                                Spacer(Modifier.height(13.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("APP LIBRARY", color = white, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.weight(1f))
                                    Text("${filtered.size} INSTALLED", color = muted, fontSize = 10.sp, letterSpacing = 1.sp)
                                }
                                Spacer(Modifier.height(10.dp))
                                if (filtered.isEmpty()) {
                                    EmptyState("No matching apps", muted, blue, Modifier.weight(1f))
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Adaptive(minSize = 76.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(bottom = 14.dp, top = 3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(11.dp)
                                    ) {
                                        items(filtered, key = { it.packageName }) { app ->
                                            AppTile(app, blue) { launchApp(app) }
                                        }
                                    }
                                }
                            }
                            LauncherTab.DEV -> {
                                DeveloperDashboard(appCount = apps.size, white = white, muted = muted, blue = blue, violet = violet, mint = mint)
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        FloatingDock(tab = tab, blue = blue, violet = violet, onSelect = { tab = it })
                    }
                }
            }
        }
    }

    private fun launchApp(app: AppEntry) {
        packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
    }

    @Suppress("DEPRECATION")
    private fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL).mapNotNull { info ->
            val activity = info.activityInfo ?: return@mapNotNull null
            val drawable = info.loadIcon(packageManager)
            val bitmap = Bitmap.createBitmap(
                drawable.intrinsicWidth.coerceAtLeast(1),
                drawable.intrinsicHeight.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            AppEntry(info.loadLabel(packageManager).toString(), activity.packageName, bitmap)
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
}

@Composable
private fun HomeDashboard(
    apps: List<AppEntry>,
    query: String,
    onQuery: (String) -> Unit,
    onOpenApps: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    white: Color,
    muted: Color,
    blue: Color,
    violet: Color,
    mint: Color
) {
    Column(Modifier.fillMaxSize()) {
        // iOS Liquid Glass-inspired translucent assistant card
        Column(
            Modifier.fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(29.dp), ambientColor = blue.copy(alpha = .10f))
                .background(
                    Brush.linearGradient(listOf(Color(0xCC354765), Color(0xAA202D45), Color(0x99333A59))),
                    RoundedCornerShape(29.dp)
                )
                .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .42f), blue.copy(alpha = .19f), violet.copy(alpha = .22f))), RoundedCornerShape(29.dp))
                .padding(17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("J.A.R.V.I.S.  •  PERSONAL CORE", color = blue, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Ready when you are.", color = white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("One workspace. Three minds.", color = muted, fontSize = 11.sp)
                }
                Box(
                    Modifier.size(65.dp).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(blue.copy(alpha = .42f), violet.copy(alpha = .12f), Color.Transparent)))
                        .border(1.dp, Color.White.copy(alpha = .34f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Z", color = white, fontSize = 31.sp, fontWeight = FontWeight.Light)
                }
            }
            Spacer(Modifier.height(17.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IdentityPill("DEV", "CODE / BUILD", mint, Modifier.weight(1f))
                IdentityPill("JARVIS", "ASSISTANT", blue, Modifier.weight(1f))
                IdentityPill("HUD", "MARK VII", violet, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(17.dp))
        SearchField(query, onQuery, white, blue)
        Spacer(Modifier.height(17.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Quick launch", color = white, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Your recent-style app shelf", color = muted, fontSize = 10.sp)
            }
            Text("SEE ALL  ↗", color = blue, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenApps).padding(7.dp))
        }
        Spacer(Modifier.height(10.dp))
        if (apps.isEmpty()) {
            EmptyState("No launchable apps found", muted, blue, Modifier.weight(1f))
        } else {
            val quickApps = apps.take(8)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quickApps, key = { it.packageName }) { app -> AppTile(app, blue) { onLaunch(app) } }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit, white: Color, blue: Color) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = .085f))
            .border(1.dp, Color.White.copy(alpha = .17f), RoundedCornerShape(20.dp))
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = blue, fontSize = 21.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) Text("Search apps and tools", color = white.copy(alpha = .43f), fontSize = 13.sp)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = white, fontSize = 13.sp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Text("×", color = white.copy(alpha = .75f), fontSize = 18.sp, modifier = Modifier.clickable { onQuery("") })
        }
    }
}

@Composable
private fun IdentityPill(title: String, subtitle: String, tint: Color, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(15.dp))
            .background(tint.copy(alpha = .11f))
            .border(1.dp, tint.copy(alpha = .27f), RoundedCornerShape(15.dp))
            .padding(horizontal = 9.dp, vertical = 10.dp)
    ) {
        Text(title, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = .5.sp)
        Text(subtitle, color = Color.White.copy(alpha = .70f), fontSize = 7.sp, maxLines = 1)
    }
}

@Composable
private fun AppTile(app: AppEntry, accent: Color, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp))
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = .13f), Color.White.copy(alpha = .055f))))
            .border(1.dp, Color.White.copy(alpha = .15f), RoundedCornerShape(21.dp))
            .clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(49.dp).clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = .075f))
                .border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(bitmap = app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(37.dp))
        }
        Spacer(Modifier.height(7.dp))
        Text(app.label, color = Color(0xFFF1F5FC), fontSize = 9.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DeveloperDashboard(appCount: Int, white: Color, muted: Color, blue: Color, violet: Color, mint: Color) {
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1E3045), Color(0xFF111D2D))))
                .border(1.dp, blue.copy(alpha = .24f), RoundedCornerShape(25.dp)).padding(17.dp)
        ) {
            Text("ZYVORA DEV CONSOLE", color = mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
            Spacer(Modifier.height(9.dp))
            Text("Build. Create. Innovate.", color = white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("A compact workspace for your development flow.", color = muted, fontSize = 11.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DevMetric("LOCAL APPS", appCount.toString(), blue, Modifier.weight(1f))
                DevMetric("RUNTIME", "ANDROID", violet, Modifier.weight(1f))
                DevMetric("CORE", "ZYVORA", mint, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(13.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF090F1B))
                .border(1.dp, Color(0xFF34445D), RoundedCornerShape(22.dp)).padding(15.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("●", color = mint, fontSize = 9.sp)
                Spacer(Modifier.width(7.dp))
                Text("main.kt", color = white, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("KOTLIN  •  COMPOSE", color = muted, fontSize = 8.sp, letterSpacing = .7.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("val ecosystem = ZYVORA(", color = blue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("    interface = \"One UI × Liquid Glass\",", color = Color(0xFFB6A1FF), fontSize = 11.sp)
            Text("    intelligence = \"JARVIS\",", color = Color(0xFFB6A1FF), fontSize = 11.sp)
            Text("    mode = \"Developer\"", color = Color(0xFFB6A1FF), fontSize = 11.sp)
            Text(")", color = blue, fontSize = 12.sp)
        }
        Spacer(Modifier.height(13.dp))
        Text("DESIGNED FOR BUILDERS", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun DevMetric(label: String, value: String, tint: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = .09f)).border(1.dp, tint.copy(alpha = .2f), RoundedCornerShape(14.dp)).padding(10.dp)) {
        Text(label, color = mutedColor(tint), fontSize = 7.sp, letterSpacing = .5.sp)
        Text(value, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

private fun mutedColor(color: Color): Color = color.copy(alpha = .65f)

@Composable
private fun EmptyState(message: String, muted: Color, accent: Color, modifier: Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⌕", color = accent, fontSize = 34.sp)
            Text(message, color = muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun FloatingDock(tab: LauncherTab, blue: Color, violet: Color, onSelect: (LauncherTab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().shadow(17.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xDD27354B), Color(0xCC1C293E), Color(0xDD30314D))))
            .border(1.dp, Color.White.copy(alpha = .20f), RoundedCornerShape(28.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DockItem("⌂", "Home", tab == LauncherTab.HOME, blue, Modifier.weight(1f)) { onSelect(LauncherTab.HOME) }
        DockItem("▦", "Apps", tab == LauncherTab.APPS, blue, Modifier.weight(1f)) { onSelect(LauncherTab.APPS) }
        DockItem("</>", "Dev", tab == LauncherTab.DEV, violet, Modifier.weight(1f)) { onSelect(LauncherTab.DEV) }
    }
}

@Composable
private fun DockItem(icon: String, label: String, selected: Boolean, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) tint.copy(alpha = .19f) else Color.Transparent)
            .clickable(onClick = onClick).padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, color = if (selected) tint else Color.White.copy(alpha = .68f), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(label, color = if (selected) tint else Color.White.copy(alpha = .66f), fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

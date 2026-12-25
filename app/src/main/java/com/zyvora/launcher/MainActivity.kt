package com.zyvora.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class LauncherMode(val title: String) {
    DEVELOPER("DEVELOPER"),
    JARVIS("J.A.R.V.I.S."),
    IRON_MAN("IRON MAN")
}

private data class AppEntry(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("zyvora_launcher", MODE_PRIVATE)
        val installedApps = loadApps()
        setContent {
            var modeName by remember { mutableStateOf(prefs.getString("mode", LauncherMode.JARVIS.name) ?: LauncherMode.JARVIS.name) }
            val mode = LauncherMode.values().firstOrNull { it.name == modeName } ?: LauncherMode.JARVIS
            var query by remember { mutableStateOf("") }
            var showModes by remember { mutableStateOf(false) }
            val filtered = installedApps.filter { it.label.contains(query, ignoreCase = true) }

            val palette = when (mode) {
                LauncherMode.DEVELOPER -> Palette(Color(0xFF07130F), Color(0xFF10251D), Color(0xFF42E69A), Color(0xFFE0F8EC))
                LauncherMode.JARVIS -> Palette(Color(0xFF061522), Color(0xFF0B2B40), Color(0xFF35D8FF), Color(0xFFE4F8FF))
                LauncherMode.IRON_MAN -> Palette(Color(0xFF1B0909), Color(0xFF351313), Color(0xFFFFC247), Color(0xFFFFF1D2))
            }

            MaterialTheme(colorScheme = darkColorScheme(
                background = palette.background,
                surface = palette.surface,
                primary = palette.accent,
                onBackground = palette.text,
                onSurface = palette.text
            )) {
                Surface(Modifier.fillMaxSize(), color = palette.background) {
                    Column(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(listOf(palette.background, palette.surface, palette.background))
                        ).padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("ZYVORA", color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                                Text(mode.title, color = palette.text, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(onClick = { showModes = true }) { Text("CHANGE MODE", color = palette.accent, fontSize = 10.sp) }
                        }

                        Spacer(Modifier.height(20.dp))
                        when (mode) {
                            LauncherMode.DEVELOPER -> DeveloperPanel(palette)
                            LauncherMode.JARVIS -> JarvisPanel(palette)
                            LauncherMode.IRON_MAN -> IronManPanel(palette)
                        }
                        Spacer(Modifier.height(18.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("APPLICATIONS", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Spacer(Modifier.weight(1f))
                            Text("${filtered.size} INSTALLED", color = palette.text.copy(alpha = .55f), fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = palette.text, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().background(palette.surface, RoundedCornerShape(14.dp)).padding(15.dp),
                            decorationBox = { inner ->
                                if (query.isEmpty()) Text("Search apps...", color = palette.text.copy(alpha = .45f), fontSize = 14.sp)
                                inner()
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        if (filtered.isEmpty()) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Text("No applications found", color = palette.text.copy(alpha = .6f))
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 76.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filtered, key = { it.packageName }) { app ->
                                    AppTile(app, palette) {
                                        val launch = packageManager.getLaunchIntentForPackage(app.packageName)
                                        if (launch != null) startActivity(launch)
                                    }
                                }
                            }
                        }
                        Text("BUILD. CREATE. INNOVATE.   •   ZYVORA", color = palette.text.copy(alpha = .38f), fontSize = 9.sp, letterSpacing = 1.5.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
            }

            if (showModes) {
                AlertDialog(
                    onDismissRequest = { showModes = false },
                    containerColor = palette.surface,
                    title = { Text("SELECT INTERFACE", color = palette.text) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherMode.values().forEach { item ->
                                OutlinedButton(
                                    onClick = {
                                        modeName = item.name
                                        prefs.edit().putString("mode", item.name).apply()
                                        showModes = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(item.title, color = palette.accent) }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showModes = false }) { Text("CLOSE") } }
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                AppEntry(info.loadLabel(packageManager).toString(), activity.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}

private data class Palette(val background: Color, val surface: Color, val accent: Color, val text: Color)

@Composable
private fun DeveloperPanel(p: Palette) {
    Column(Modifier.fillMaxWidth().background(p.surface, RoundedCornerShape(20.dp)).padding(18.dp)) {
        Text("> SYSTEM STATUS", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Text("Developer workspace ready_", color = p.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("CODE  •  TERMINAL  •  PROJECTS  •  TOOLS", color = p.accent.copy(alpha = .8f), fontSize = 10.sp)
        Text("A focused home for builders and creators.", color = p.text.copy(alpha = .65f), fontSize = 12.sp)
    }
}

@Composable
private fun JarvisPanel(p: Palette) {
    Column(
        Modifier.fillMaxWidth().background(p.surface, RoundedCornerShape(22.dp)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(76.dp).background(p.accent.copy(alpha = .12f), RoundedCornerShape(50.dp)), contentAlignment = Alignment.Center) {
            Text("J", color = p.accent, fontSize = 42.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(10.dp))
        Text("GOOD DAY. SYSTEMS ONLINE.", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("J.A.R.V.I.S. interface", color = p.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Visual assistant dashboard • voice control can be added in a later release.", color = p.text.copy(alpha = .6f), fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun IronManPanel(p: Palette) {
    Column(Modifier.fillMaxWidth().background(p.surface, RoundedCornerShape(20.dp)).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ARC", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Spacer(Modifier.weight(1f))
            Text("POWER CORE", color = p.text.copy(alpha = .55f), fontSize = 9.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text("SUIT INTERFACE", color = p.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("MARK  •  SYSTEM DASHBOARD", color = p.accent, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudCell("STATUS", "READY", p)
            HudCell("MODE", "HOME", p)
            HudCell("CORE", "ONLINE", p)
        }
    }
}

@Composable
private fun RowScope.HudCell(label: String, value: String, p: Palette) {
    Column(Modifier.weight(1f).background(p.background.copy(alpha = .7f), RoundedCornerShape(10.dp)).padding(10.dp)) {
        Text(label, color = p.text.copy(alpha = .5f), fontSize = 8.sp)
        Text(value, color = p.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AppTile(app: AppEntry, p: Palette, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(p.surface.copy(alpha = .8f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(42.dp).background(p.accent.copy(alpha = .16f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text(app.label.take(1).uppercase(), color = p.accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(7.dp))
        Text(app.label, color = p.text, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

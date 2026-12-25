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
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AppEntry(val label: String, val packageName: String, val icon: Bitmap)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apps = loadApps()
        setContent {
            var query by remember { mutableStateOf("") }
            var clayMode by remember { mutableStateOf(true) }
            val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }
            val bg = Color(0xFF07111D)
            val cyan = Color(0xFF62E8FF)
            val gold = Color(0xFFFFC56B)
            val red = Color(0xFFFF5B61)
            val white = Color(0xFFEAF8FF)
            MaterialTheme(colorScheme = darkColorScheme(background = bg, surface = Color(0xFF142638), primary = cyan)) {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101D32), bg, Color(0xFF090E18))))) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("ZYVORA", color = cyan, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                                Text("UNIFIED INTERFACE", color = white, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(
                                Modifier.background(gold.copy(alpha = .12f), RoundedCornerShape(50.dp))
                                    .border(1.dp, gold.copy(alpha = .42f), RoundedCornerShape(50.dp))
                                    .clickable { clayMode = !clayMode }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(if (clayMode) "CLAY MODE" else "GLASS MODE", color = gold, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        if (clayMode) ClayPanel(Modifier.fillMaxWidth(), RoundedCornerShape(26.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("J.A.R.V.I.S.", color = cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                        Text("Good day, creator.", color = white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                        Text("Your workspace is ready.", color = white.copy(alpha = .62f), fontSize = 11.sp)
                                    }
                                    Box(Modifier.size(76.dp).border(1.dp, cyan.copy(alpha = .65f), CircleShape).background(Brush.radialGradient(listOf(cyan.copy(alpha = .28f), Color.Transparent)), CircleShape), contentAlignment = Alignment.Center) {
                                        Box(Modifier.size(48.dp).border(2.dp, cyan.copy(alpha = .8f), CircleShape), contentAlignment = Alignment.Center) {
                                            Text("Z", color = cyan, fontSize = 28.sp, fontWeight = FontWeight.Light)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusChip("DEV", "CODE / BUILD", cyan, Modifier.weight(1f))
                                    StatusChip("ARC", "CORE READY", gold, Modifier.weight(1f))
                                    StatusChip("HUD", "MARK VII", red, Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(13.dp))
                                Text("SYSTEM DIAGNOSTICS  /  LOCAL DEVICE", color = cyan.copy(alpha = .9f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.height(7.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Metric("WORKSPACE", "ACTIVE", white, Modifier.weight(1f))
                                    Metric("SECURITY", "READY", white, Modifier.weight(1f))
                                    Metric("INTERFACE", "HYBRID", white, Modifier.weight(1f))
                                }
                            }
                        } else {
                            GlassPanel(Modifier.fillMaxWidth(), RoundedCornerShape(26.dp)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("J.A.R.V.I.S.", color = cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Text("Good day, creator.", color = white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Text("Developer tools • AI assistant • Iron Man HUD", color = white.copy(alpha = .65f), fontSize = 11.sp)
                                    Spacer(Modifier.height(13.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatusChip("DEV", "CODE / BUILD", cyan, Modifier.weight(1f))
                                        StatusChip("ARC", "CORE READY", gold, Modifier.weight(1f))
                                        StatusChip("HUD", "MARK VII", red, Modifier.weight(1f))
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Metric("WORKSPACE", "ACTIVE", white, Modifier.weight(1f))
                                        Metric("SECURITY", "READY", white, Modifier.weight(1f))
                                        Metric("INTERFACE", "HYBRID", white, Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(17.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("APPLICATIONS", color = cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Spacer(Modifier.weight(1f))
                            Text("${filtered.size} APPS", color = white.copy(alpha = .55f), fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(9.dp))
                        BasicTextField(
                            value = query, onValueChange = { query = it }, singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().background(Color.White.copy(alpha = .07f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = .14f), RoundedCornerShape(16.dp)).padding(15.dp),
                            decorationBox = { inner ->
                                if (query.isEmpty()) androidx.compose.material3.Text("⌕  Search applications...", color = white.copy(alpha = .45f), fontSize = 14.sp)
                                inner()
                            }
                        )
                        Spacer(Modifier.height(11.dp))
                        if (filtered.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { androidx.compose.material3.Text("No applications found", color = white.copy(alpha = .6f)) }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 78.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filtered, key = { it.packageName }) { app ->
                                    AppTile(app, clayMode) { packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) } }
                                }
                            }
                        }
                        androidx.compose.material3.Text("BUILD. CREATE. INNOVATE.  •  ZYVORA", color = white.copy(alpha = .35f), fontSize = 9.sp, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL).mapNotNull { info ->
            val activity = info.activityInfo ?: return@mapNotNull null
            val drawable = info.loadIcon(packageManager)
            val bitmap = Bitmap.createBitmap(drawable.intrinsicWidth.coerceAtLeast(1), drawable.intrinsicHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            AppEntry(info.loadLabel(packageManager).toString(), activity.packageName, bitmap)
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
}

@Composable
private fun GlassPanel(modifier: Modifier, shape: RoundedCornerShape, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.background(Brush.linearGradient(listOf(Color.White.copy(alpha = .13f), Color(0xFF9EDFFF).copy(alpha = .035f), Color.White.copy(alpha = .055f))), shape)
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .34f), Color(0xFF62E8FF).copy(alpha = .16f), Color.White.copy(alpha = .08f))), shape),
        content = content
    )
}

@Composable
private fun StatusChip(title: String, detail: String, color: Color, modifier: Modifier) {
    Column(modifier.background(color.copy(alpha = .09f), RoundedCornerShape(12.dp)).border(1.dp, color.copy(alpha = .3f), RoundedCornerShape(12.dp)).padding(9.dp)) {
        androidx.compose.material3.Text(title, color = color, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        androidx.compose.material3.Text(detail, color = Color.White.copy(alpha = .72f), fontSize = 8.sp, maxLines = 1)
    }
}

@Composable
private fun Metric(label: String, value: String, color: Color, modifier: Modifier) {
    Column(modifier.background(Color.Black.copy(alpha = .16f), RoundedCornerShape(9.dp)).padding(8.dp)) {
        androidx.compose.material3.Text(label, color = color.copy(alpha = .52f), fontSize = 7.sp, letterSpacing = .7.sp)
        androidx.compose.material3.Text(value, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AppTile(app: AppEntry, clayMode: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .then(if (clayMode) Modifier.shadow(8.dp, RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF29435D), Color(0xFF172A3E))), RoundedCornerShape(22.dp))
                .border(1.dp, Color.White.copy(alpha = .12f), RoundedCornerShape(22.dp))
            else Modifier.background(Brush.linearGradient(listOf(Color.White.copy(alpha = .15f), Color.White.copy(alpha = .045f))), RoundedCornerShape(19.dp))
                .border(1.dp, Color.White.copy(alpha = .19f), RoundedCornerShape(19.dp)))
            .clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(bitmap = app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(43.dp))
        Spacer(Modifier.height(7.dp))
        androidx.compose.material3.Text(app.label, color = Color(0xFFEAF8FF), fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ClayPanel(modifier: Modifier, shape: RoundedCornerShape, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = .45f), spotColor = Color(0xFF8FCFFF).copy(alpha = .12f))
            .background(Brush.linearGradient(listOf(Color(0xFF29435D), Color(0xFF172B40), Color(0xFF20364D))), shape)
            .border(1.dp, Color.White.copy(alpha = .13f), shape),
        content = content
    )
}

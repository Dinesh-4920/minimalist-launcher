package com.example.minimalistfocus

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MinimalistFocusApp() }
    }
}

@Composable
private fun MinimalistFocusApp() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf(loadLaunchableApps(context)) }
    var showUsage by remember { mutableStateOf(false) }
    var usageAccess by remember { mutableStateOf(hasUsageAccess(context)) }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter {
            it.label.contains(query.trim(), ignoreCase = true) ||
                it.packageName.contains(query.trim(), ignoreCase = true)
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            background = Color(0xFFF7F7F4),
            surface = Color(0xFFF7F7F4),
            primary = Color(0xFF242424),
            onBackground = Color(0xFF202020)
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 24.dp)) {
                Spacer(Modifier.height(22.dp))
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light,
                    color = Color(0xFF202020)
                )
                Text(
                    text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()),
                    fontSize = 14.sp,
                    color = Color(0xFF777777)
                )
                Spacer(Modifier.height(28.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("TODAY", fontSize = 11.sp, letterSpacing = 2.sp, color = Color.Gray)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showUsage = !showUsage }) {
                        Text(if (showUsage) "Apps" else "Usage")
                    }
                }
                if (showUsage) {
                    UsageOverview(
                        hasAccess = usageAccess,
                        onGrant = {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }
                    )
                } else {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        decorationBox = { inner ->
                            if (query.isEmpty()) Text("Search apps", color = Color.Gray)
                            inner()
                        }
                    )
                    HorizontalDivider(color = Color(0xFFE4E4DF))
                    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(filtered, key = { it.packageName }) { app ->
                            Text(
                                text = app.label,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { launchApp(context, app.packageName) }
                                    .padding(vertical = 13.dp),
                                fontSize = 17.sp,
                                color = Color(0xFF242424)
                            )
                        }
                    }
                    Text(
                        "${filtered.size} applications",
                        modifier = Modifier.align(Alignment.End).padding(top = 8.dp),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun UsageOverview(hasAccess: Boolean, onGrant: () -> Unit) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val rows = remember(refresh, hasAccess) {
        if (hasAccess) UsageReader(context).todayByApp() else emptyList()
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!hasAccess) {
            Text("Usage access is needed to measure app time.", color = Color.Gray)
            Button(onClick = onGrant) { Text("Grant usage access") }
        } else {
            TextButton(onClick = { refresh++ }) { Text("Refresh usage") }
            if (rows.isEmpty()) Text("No usage data available yet.", color = Color.Gray)
            rows.take(12).forEach { row ->
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(row.appLabel, fontSize = 15.sp)
                        Text(formatDuration(row.totalTimeMs), fontSize = 14.sp, color = Color.Gray)
                    }
                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { (row.totalTimeMs / (60 * 60 * 1000f)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(3.dp),
                        color = Color(0xFF555555),
                        trackColor = Color(0xFFE5E5E0)
                    )
                }
            }
        }
    }
}

private fun loadLaunchableApps(context: Context): List<LaunchableApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .mapNotNull { info ->
            val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
            val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: packageName
            LaunchableApp(label, packageName)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale.getDefault()) }
}

private fun launchApp(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    @Suppress("DEPRECATION")
    val mode = appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        android.os.Process.myUid(),
        context.packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}

private fun formatDuration(ms: Long): String {
    val minutes = ms / 60_000
    val hours = minutes / 60
    val remainder = minutes % 60
    return if (hours > 0) "${hours}h ${remainder}m" else "${remainder}m"
}

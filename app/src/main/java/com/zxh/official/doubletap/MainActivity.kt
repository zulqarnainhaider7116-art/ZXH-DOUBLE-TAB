package com.zxh.official.doubletap

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AppTheme(
    val id: String,
    val name: String,
    val primary: Color,
    val background: Color,
    val ink: Color,
    val muted: Color,
    val tint: Color,
    val accent: Color
)

private val AppThemes = listOf(
    AppTheme("ocean", "Ocean", Color(0xFF4778D8), Color(0xFFF3F7FF), Color(0xFF20304F), Color(0xFF75829A), Color(0xFFEAF1FF), Color(0xFF6FA0F5)),
    AppTheme("mint", "Mint", Color(0xFF269B78), Color(0xFFF1FAF6), Color(0xFF183C35), Color(0xFF718B82), Color(0xFFE2F5EC), Color(0xFF70C9A8)),
    AppTheme("lavender", "Lavender", Color(0xFF8067C8), Color(0xFFF7F4FF), Color(0xFF30264D), Color(0xFF857B9B), Color(0xFFEFEAFF), Color(0xFFAA96E8)),
    AppTheme("peach", "Peach", Color(0xFFD87555), Color(0xFFFFF6F1), Color(0xFF4A3028), Color(0xFF9A7D72), Color(0xFFFFEDE4), Color(0xFFF0A181)),
    AppTheme("classic", "Classic", Color(0xFF526477), Color(0xFFF6F8FA), Color(0xFF263746), Color(0xFF7A8995), Color(0xFFEAF0F4), Color(0xFF9AAEBC))
)

class MainActivity : ComponentActivity() {
    private val adminState = mutableStateOf(false)
    private fun adminComponent() = ComponentName(this, LockAdminReceiver::class.java)
    private fun isAdminEnabled(): Boolean {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isAdminActive(adminComponent())
    }
    private val adminRequest = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        adminState.value = isAdminEnabled()
    }
    private fun requestAdmin() {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent())
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "This permission lets ZXH Double Tap lock your screen after a double tap. It does not read your screen or collect data.")
        }
        adminRequest.launch(intent)
    }
    private fun lockNow() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (dpm.isAdminActive(adminComponent())) dpm.lockNow() else requestAdmin()
    }
    private fun openPhoneSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adminState.value = isAdminEnabled()
        val prefs = getSharedPreferences("zxh_double_tap_settings", Context.MODE_PRIVATE)
        val savedTheme = prefs.getString("theme_id", "ocean") ?: "ocean"
        setContent {
            var selectedTheme by remember {
                mutableStateOf(AppThemes.firstOrNull { it.id == savedTheme } ?: AppThemes.first())
            }
            val theme = selectedTheme
            MaterialTheme(colorScheme = lightColorScheme(
                primary = theme.primary,
                background = theme.background,
                surface = Color.White,
                onPrimary = Color.White,
                onBackground = theme.ink,
                onSurface = theme.ink
            )) {
                Surface(Modifier.fillMaxSize(), color = theme.background) {
                    HomeScreen(
                        adminEnabled = adminState.value,
                        theme = theme,
                        onThemeSelected = {
                            selectedTheme = it
                            prefs.edit().putString("theme_id", it.id).apply()
                        },
                        onRequestAdmin = ::requestAdmin,
                        onLock = {
                            lockNow()
                            adminState.value = isAdminEnabled()
                        },
                        onWakeSettings = ::openPhoneSettings
                    )
                }
            }
        }
    }
    override fun onResume() {
        super.onResume()
        adminState.value = isAdminEnabled()
    }
}

@Composable
private fun HomeScreen(
    adminEnabled: Boolean,
    theme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onRequestAdmin: () -> Unit,
    onLock: () -> Unit,
    onWakeSettings: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(theme.background).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(
                Brush.linearGradient(listOf(theme.accent, theme.primary)), RoundedCornerShape(16.dp)
            ), contentAlignment = Alignment.Center) {
                Text("ZXH", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ZXH-OFFICIAL", color = theme.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Text("Double Tap", color = theme.ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.weight(1f))
            Surface(color = Color(0xFFE6F5EC), shape = RoundedCornerShape(50)) {
                Text("FREE · NO ADS", Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = Color(0xFF23824C), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("A simpler way to power down.", fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold, color = theme.ink)
            Text("Two quick taps. Less power-button use.", color = theme.muted, fontSize = 13.sp)
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CHOOSE YOUR LOOK", color = theme.muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                Spacer(Modifier.weight(1f))
                Text(theme.name, color = theme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(end = 2.dp)) {
                items(AppThemes, key = { it.id }) { option ->
                    val selected = option.id == theme.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) Color.White else theme.background,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp,
                            if (selected) theme.primary else theme.muted.copy(alpha = 0.22f)),
                        modifier = Modifier.clickable { onThemeSelected(option) }
                    ) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(Modifier.size(17.dp).background(option.primary, CircleShape),
                                contentAlignment = Alignment.Center) {
                                if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                            Text(option.name, color = theme.ink, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp), color = Color.White,
            border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.13f)), shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth().height(205.dp).pointerInput(adminEnabled) {
                detectTapGestures(onDoubleTap = { onLock() })
            }
        ) {
            Column(Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Box(Modifier.size(64.dp).background(theme.tint, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Lock, null, tint = theme.primary, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.height(11.dp))
                Text("DOUBLE-TAP TO LOCK", color = theme.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (adminEnabled) "Tap this card twice to lock your screen"
                    else "Enable screen-lock permission, then tap twice",
                    color = theme.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(if (adminEnabled) "LOCK READY" else "SETUP REQUIRED",
                    color = if (adminEnabled) Color(0xFF23824C) else theme.primary,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            }
        }
        if (!adminEnabled) {
            Button(onClick = onRequestAdmin, modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(17.dp)) {
                Text("Enable screen-lock permission", fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedButton(onClick = onLock, modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.35f))) {
                Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Lock screen now", fontWeight = FontWeight.Bold)
            }
        }
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White,
            border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth().clickable { onWakeSettings() }) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).background(Color(0xFFEAF7F2), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.TouchApp, null, tint = Color(0xFF27956B))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Double-Tap to Wake", color = theme.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Open XOS settings for the built-in gesture.", color = theme.muted, fontSize = 11.sp)
                }
                Icon(Icons.Rounded.Settings, "Open settings", tint = theme.primary)
            }
        }
        Text("Wake gestures are controlled by your phone's XOS firmware. This app opens Settings; it cannot change system gestures itself.",
            color = theme.muted, fontSize = 10.sp, lineHeight = 14.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp))
        Spacer(Modifier.weight(1f))
        Text("BRAND ALWAYS ZXH-OFFICIAL", color = theme.muted.copy(alpha = 0.8f), fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center)
    }
}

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

private val Ink = Color(0xFF20304F)
private val Blue = Color(0xFF4778D8)
private val Pale = Color(0xFFF3F7FF)
private val Muted = Color(0xFF75829A)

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
        setContent {
            val enabled = adminState.value
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Blue, background = Pale, surface = Color.White,
                onPrimary = Color.White, onBackground = Ink, onSurface = Ink
            )) {
                Surface(Modifier.fillMaxSize(), color = Pale) {
                    HomeScreen(enabled, ::requestAdmin, {
                        lockNow()
                        adminState.value = isAdminEnabled()
                    }, ::openPhoneSettings)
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
    onRequestAdmin: () -> Unit,
    onLock: () -> Unit,
    onWakeSettings: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Pale).padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(
                Brush.linearGradient(listOf(Color(0xFF6FA0F5), Blue)), RoundedCornerShape(16.dp)
            ), contentAlignment = Alignment.Center) {
                Text("ZXH", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ZXH OFFICIAL", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Double Tap", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.weight(1f))
            Surface(color = Color(0xFFE6F5EC), shape = RoundedCornerShape(50)) {
                Text("FREE  ·  NO ADS", Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    color = Color(0xFF23824C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("A simpler way to power down.", fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Two quick taps. Less power-button use.", color = Muted, fontSize = 14.sp)
        }
        Surface(
            shape = RoundedCornerShape(28.dp), color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2EAF7)), shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth().height(220.dp).pointerInput(adminEnabled) {
                detectTapGestures(onDoubleTap = { onLock() })
            }
        ) {
            Column(Modifier.fillMaxSize().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Box(Modifier.size(70.dp).background(Color(0xFFEAF1FF), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Lock, null, tint = Blue, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("DOUBLE-TAP TO LOCK", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (adminEnabled) "Tap this card twice to lock your screen"
                    else "Enable screen-lock permission, then tap twice",
                    color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(if (adminEnabled) "LOCK READY" else "SETUP REQUIRED",
                    color = if (adminEnabled) Color(0xFF23824C) else Blue,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            }
        }
        if (!adminEnabled) {
            Button(onClick = onRequestAdmin, modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(17.dp)) {
                Text("Enable screen-lock permission", fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedButton(onClick = onLock, modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Color(0xFFB8CBEF))) {
                Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Lock screen now", fontWeight = FontWeight.Bold)
            }
        }
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2EAF7)),
            modifier = Modifier.fillMaxWidth().clickable { onWakeSettings() }) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).background(Color(0xFFEAF7F2), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.TouchApp, null, tint = Color(0xFF27956B))
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Double-Tap to Wake", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Enable the built-in XOS gesture in phone settings.", color = Muted, fontSize = 11.sp)
                }
                Icon(Icons.Rounded.Settings, "Open settings", tint = Blue)
            }
        }
        Text("Wake gestures are controlled by your phone's XOS firmware. This app opens Settings; it cannot secretly change system gestures.",
            color = Muted, fontSize = 10.sp, lineHeight = 15.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp))
        Spacer(Modifier.weight(1f))
        Text("BRAND ALWAYS ZXH-OFFICIAL", color = Color(0xFF9AA6BA), fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center)
    }
}

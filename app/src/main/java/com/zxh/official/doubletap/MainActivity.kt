package com.zxh.official.doubletap

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AppTheme(val id: String, val name: String, val primary: Color, val bg: Color, val ink: Color, val muted: Color, val soft: Color, val second: Color)
private val themes = listOf(
    AppTheme("sky","Sky Blue",Color(0xFF4778D8),Color(0xFFF1F6FF),Color(0xFF20304F),Color(0xFF75829A),Color(0xFFE3EDFF),Color(0xFF91B4F4)),
    AppTheme("mint","Mint Breeze",Color(0xFF269B78),Color(0xFFF0FAF5),Color(0xFF183C35),Color(0xFF718B82),Color(0xFFDDF4E9),Color(0xFF8BD5B8)),
    AppTheme("lilac","Soft Lilac",Color(0xFF8067C8),Color(0xFFF7F4FF),Color(0xFF30264D),Color(0xFF857B9B),Color(0xFFECE5FF),Color(0xFFB9A8EE)),
    AppTheme("peach","Peach Cloud",Color(0xFFD87555),Color(0xFFFFF6F1),Color(0xFF4A3028),Color(0xFF9A7D72),Color(0xFFFFE8DD),Color(0xFFF2AD91)),
    AppTheme("sage","Sage",Color(0xFF63866B),Color(0xFFF3F8F1),Color(0xFF2C4030),Color(0xFF7D8F7D),Color(0xFFE5F0E2),Color(0xFFA9C6A4)),
    AppTheme("pearl","Pearl",Color(0xFF526477),Color(0xFFF5F7F9),Color(0xFF263746),Color(0xFF7A8995),Color(0xFFE7EDF2),Color(0xFFA9BAC8))
)

class MainActivity : ComponentActivity() {
    private val adminState = mutableStateOf(false)
    private val accessibilityState = mutableStateOf(false)
    private fun adminComponent() = ComponentName(this, LockAdminReceiver::class.java)
    private fun adminEnabled(): Boolean = (getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager).isAdminActive(adminComponent())
    private fun accessibilityEnabled(): Boolean {
        val manager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName && it.resolveInfo.serviceInfo.name == GlobalDoubleTapService::class.java.name }
    }
    private val adminRequest = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { adminState.value = adminEnabled() }
    private fun requestAdmin() {
        adminRequest.launch(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent())
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Allows ZXH Double Tap to lock the screen when the double-tap gesture is detected.")
        })
    }
    private fun openAccessibility() { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adminState.value = adminEnabled()
        accessibilityState.value = accessibilityEnabled()
        val prefs = getSharedPreferences("zxh_double_tap_settings", Context.MODE_PRIVATE)
        val initial = prefs.getString("theme_id","sky") ?: "sky"
        setContent {
            var chosen by remember { mutableStateOf(themes.firstOrNull { it.id == initial } ?: themes.first()) }
            MaterialTheme(colorScheme = lightColorScheme(primary=chosen.primary, background=chosen.bg, surface=Color.White, onBackground=chosen.ink, onSurface=chosen.ink)) {
                Home(chosen, adminState.value, accessibilityState.value,
                    onTheme = { chosen=it; prefs.edit().putString("theme_id",it.id).apply() },
                    onAdmin=requestAdmin, onAccessibility=openAccessibility,
                    onManualLock={
                        if (adminEnabled()) (getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager).lockNow()
                        else requestAdmin()
                    })
            }
        }
    }
    override fun onResume() {
        super.onResume()
        adminState.value = adminEnabled()
        accessibilityState.value = accessibilityEnabled()
    }
}

@Composable
private fun Home(t: AppTheme, admin: Boolean, accessibility: Boolean, onTheme:(AppTheme)->Unit, onAdmin:()->Unit, onAccessibility:()->Unit, onManualLock:()->Unit) {
    Column(Modifier.fillMaxSize().background(t.bg).verticalScroll(rememberScrollState()).padding(horizontal=20.dp, vertical=18.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(50.dp).shadow(8.dp,RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(t.second,t.primary)),RoundedCornerShape(17.dp)), contentAlignment=Alignment.Center) {
                Text("ZXH",color=Color.White,fontWeight=FontWeight.Black,fontSize=15.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("ZXH-OFFICIAL",color=t.muted,fontSize=10.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.5.sp)
                Text("Double Tap",color=t.ink,fontSize=24.sp,fontWeight=FontWeight.ExtraBold)
            }
            Surface(color=Color(0xFFE4F5EA),shape=CircleShape) { Text("FREE  •  NO ADS",Modifier.padding(horizontal=11.dp,vertical=7.dp),color=Color(0xFF26764B),fontSize=9.sp,fontWeight=FontWeight.ExtraBold) }
        }
        Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text("Lock your phone with\na simple double tap.",fontSize=26.sp,lineHeight=31.sp,fontWeight=FontWeight.Bold,color=t.ink)
            Text("Less button pressing. More convenience.",fontSize=13.sp,color=t.muted)
        }
        Surface(color=Color.White,shape=RoundedCornerShape(27.dp),border=BorderStroke(1.dp,t.primary.copy(alpha=.10f)),shadowElevation=7.dp,modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.padding(17.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(t.soft,RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) { Icon(Icons.Rounded.TouchApp,null,tint=t.primary,modifier=Modifier.size(24.dp)) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) { Text("Double-tap on clickable controls",fontWeight=FontWeight.Bold,fontSize=15.sp,color=t.ink); Text("Blank areas and screen-off wake are not supported",fontSize=10.sp,color=t.muted) }
                    StatusPill(if(accessibility && admin) "READY" else "SETUP", accessibility && admin, t)
                }
                HorizontalDivider(color=t.bg)
                PermissionLine("Accessibility service","Detects double-tap click gestures",accessibility,t,onAccessibility)
                PermissionLine("Device administrator","Allows the phone to lock securely",admin,t,onAdmin)
                Text("This service only receives click events from interactive controls. It cannot detect taps anywhere on the display or wake a screen that is already off.",fontSize=10.sp,color=t.muted)
            }
        }
        Surface(color=t.primary,shape=RoundedCornerShape(25.dp),shadowElevation=5.dp,modifier=Modifier.fillMaxWidth().clickable { onManualLock() }) {
            Row(Modifier.padding(horizontal=18.dp,vertical=16.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).background(Color.White.copy(alpha=.18f),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center) { Icon(Icons.Rounded.Lock,null,tint=Color.White) }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) { Text("Lock screen now",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold); Text("Test your screen-lock permission",color=Color.White.copy(alpha=.82f),fontSize=11.sp) }
                Text("›",color=Color.White,fontSize=30.sp)
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Rounded.Palette,null,tint=t.primary,modifier=Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text("YOUR STYLE",color=t.ink,fontSize=13.sp,fontWeight=FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                Text(t.name,color=t.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
            }
            LazyRow(horizontalArrangement=Arrangement.spacedBy(11.dp),contentPadding=PaddingValues(vertical=3.dp)) {
                items(themes,key={it.id}) { item ->
                    val active=item.id==t.id
                    Column(Modifier.width(91.dp).shadow(if(active)5.dp else 1.dp,RoundedCornerShape(18.dp)).background(Color.White,RoundedCornerShape(18.dp)).clickable { onTheme(item) }.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.fillMaxWidth().height(42.dp).background(item.bg,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
                            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) { Box(Modifier.size(18.dp).background(item.primary,CircleShape)); Box(Modifier.size(18.dp).background(item.second,CircleShape)) }
                            if(active) Box(Modifier.align(Alignment.TopEnd).size(18.dp).background(item.primary,CircleShape),contentAlignment=Alignment.Center) { Icon(Icons.Rounded.Check,null,tint=Color.White,modifier=Modifier.size(12.dp)) }
                        }
                        Text(item.name,color=t.ink,fontSize=10.sp,fontWeight=if(active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }
        Surface(color=Color.White.copy(alpha=.78f),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
            Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security,null,tint=t.primary,modifier=Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("No ads • No analytics • No internet permission",fontSize=10.sp,color=t.muted,fontWeight=FontWeight.SemiBold)
            }
        }
        Text("BRAND ALWAYS  ZXH-OFFICIAL",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=t.muted,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
    }
}

@Composable
private fun PermissionLine(title:String, subtitle:String, enabled:Boolean, t:AppTheme, action:()->Unit) {
    Row(verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).background(if(enabled) Color(0xFFE6F5EC) else t.soft,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
            Icon(if(title.startsWith("Accessibility")) Icons.Rounded.Fingerprint else Icons.Rounded.Lock,null,tint=if(enabled) Color(0xFF278451) else t.primary,modifier=Modifier.size(19.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
            Text(title,color=t.ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
            Text(subtitle,color=t.muted,fontSize=10.sp)
        }
        Surface(color=if(enabled) Color(0xFFE6F5EC) else t.soft,shape=RoundedCornerShape(10.dp),modifier=Modifier.clickable { if(!enabled) action() }) {
            Text(if(enabled) "Allowed" else "Enable",Modifier.padding(horizontal=11.dp,vertical=8.dp),color=if(enabled) Color(0xFF278451) else t.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
    }
}
@Composable
private fun StatusPill(label:String, ready:Boolean, t:AppTheme) {
    Surface(color=if(ready) Color(0xFFE6F5EC) else t.soft,shape=CircleShape) {
        Text(label,Modifier.padding(horizontal=10.dp,vertical=6.dp),color=if(ready) Color(0xFF278451) else t.primary,fontSize=9.sp,fontWeight=FontWeight.ExtraBold)
    }
}

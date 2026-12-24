package com.glori.ai

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glori.ai.service.GloriOverlayService
import com.glori.ai.ui.GloriHolographicOrb

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Agar app crash hone wala ho, toh exact error screen par dikhao
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            runOnUiThread {
                Toast.makeText(
                    applicationContext,
                    "CRASH: ${throwable.javaClass.simpleName}: ${throwable.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        try {
            setContent {
                var statusText by remember { mutableStateOf("Ready") }

                GloriControlScreen(
                    statusText = statusText,
                    onLaunchOrb = {
                        statusText = launchFloatingOrb()
                    },
                    onStopOrb = {
                        try {
                            stopService(Intent(this, GloriOverlayService::class.java))
                            statusText = "Orb stopped"
                        } catch (e: Exception) {
                            statusText = "Stop error: ${e.message}"
                        }
                    },
                    onOpenAccessibility = {
                        try {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        } catch (e: Exception) {
                            statusText = "Settings error: ${e.message}"
                        }
                    }
                )
            }
        } catch (e: Exception) {
            Toast.makeText(this, "UI Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun launchFloatingOrb(): String {
        return try {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
                "Please turn ON 'Appear on top' and tap again"
            } else {
                val serviceIntent = Intent(this, GloriOverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }
                "Orb Activated! Press Home button"
            }
        } catch (e: Exception) {
            "Error: ${e.javaClass.simpleName} - ${e.message}"
        }
    }
}

@Composable
fun GloriControlScreen(
    statusText: String,
    onLaunchOrb: () -> Unit,
    onStopOrb: () -> Unit,
    onOpenAccessibility: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040711))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "GLORI 2.5D CORE",
            color = Color(0xFF00F5FF),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = statusText,
            color = Color(0xFF90E0EF),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        GloriHolographicOrb(sizeDp = 180)

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onLaunchOrb,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("ACTIVATE FLOATING ORB", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onOpenAccessibility,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("ENABLE MOBILE CONTROL (ACCESSIBILITY)", color = Color(0xFF90E0EF))
        }

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(onClick = onStopOrb) {
            Text("STOP / SLEEP ORB", color = Color(0xFFFF6B6B))
        }
    }
}

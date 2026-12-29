package az.cyberzone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF071321)
private val Panel = Color(0xFF10243A)
private val Cyan = Color(0xFF20C8F2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Navy,
                surface = Panel,
                primary = Cyan
            )) {
                CyberZoneHome()
            }
        }
    }
}

@Composable
private fun CyberZoneHome() {
    var question by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("CYBERZONE", color = Cyan, fontSize = 25.sp)
                    Text("Öyrən. Kəşf et. Təhlükəsiz inkişaf et.", color = Color.LightGray)
                }
                Text("AZ", color = Cyan)
            }

            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(Panel, RoundedCornerShape(22.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("CyberZone AI", color = Color.White, fontSize = 23.sp)
                Text(
                    "Bütün fənlər, Python, proqramlaşdırma və kibertəhlükəsizlik üzrə ağıllı köməkçin.",
                    color = Color(0xFFB8C8D8)
                )
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Sualını bura yaz...") },
                    minLines = 3
                )
                Button(
                    onClick = { /* Chat API integration is the next implementation step. */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan)
                ) {
                    Text("CyberZone AI ilə başla", color = Navy)
                }
                Text("AI bağlantısı növbəti mərhələdə qoşulacaq.", color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

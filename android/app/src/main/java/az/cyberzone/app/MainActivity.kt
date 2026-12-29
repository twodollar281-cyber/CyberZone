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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Navy = Color(0xFF071321)
private val Panel = Color(0xFF10243A)
private val Cyan = Color(0xFF20C8F2)

// Set CYBERZONE_API_URL in Gradle properties or local.properties for a deployed HTTPS backend.
private const val API_URL = BuildConfig.CYBERZONE_API_URL

data class ChatLine(val role: String, val content: String)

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
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("AI serverinin ünvanını konfiqurasiya et.") }
    val conversation = remember { mutableStateListOf<ChatLine>() }

    fun send(scope: CoroutineScope) {
        val prompt = question.trim()
        if (prompt.isEmpty() || busy) return
        if (API_URL.isBlank() || API_URL.contains("YOUR_BACKEND")) {
            status = "Backend ünvanı hələ təyin edilməyib. README-dəki quraşdırma təlimatına bax."
            return
        }
        question = ""
        conversation.add(ChatLine("user", prompt))
        busy = true
        status = "CyberZone AI cavab hazırlayır..."
        scope.launch {
            try {
                val answer = withContext(Dispatchers.IO) {
                    requestAnswer(prompt, conversation.dropLast(1).takeLast(12))
                }
                conversation.add(ChatLine("assistant", answer))
                status = "Cavab hazırdır"
            } catch (error: Exception) {
                status = error.message ?: "Serverə qoşulmaq mümkün olmadı."
            } finally {
                busy = false
            }
        }
    }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("CYBERZONE", color = Cyan, fontSize = 25.sp)
                    Text("Öyrən. Kəşf et. Təhlükəsiz inkişaf et.", color = Color.LightGray)
                }
                Text("AZ", color = Cyan)
            }
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(Panel, RoundedCornerShape(20.dp)).padding(16.dp)
            ) {
                Text("CyberZone AI", color = Color.White, fontSize = 22.sp)
                Text("Bütün fənlər • Python • Kibertəhlükəsizlik", color = Color(0xFFB8C8D8))
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (conversation.isEmpty()) {
                    item {
                        Text(
                            "Salam! Mən CyberZone AI-yam. Tapşırığını yaz, sənə həm cavabı, həm də addım-addım izahı verim.",
                            color = Color(0xFFB8C8D8),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                items(conversation) { line ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(if (line.role == "user") Color(0xFF12364A) else Panel, RoundedCornerShape(14.dp))
                            .padding(13.dp)
                    ) {
                        Text(if (line.role == "user") "SƏN" else "CYBERZONE AI", color = Cyan, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(line.content, color = Color.White)
                    }
                }
            }
            Text(status, color = Color.LightGray, fontSize = 12.sp)
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Sualını bura yaz...") },
                minLines = 2,
                maxLines = 5
            )
            Button(
                onClick = { send(scope) },
                enabled = !busy && question.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan)
            ) {
                Text(if (busy) "Gözlə..." else "Göndər", color = Navy)
            }
        }
    }
}

private fun requestAnswer(prompt: String, previous: List<ChatLine>): String {
    val connection = (URL("${API_URL.trimEnd('/')}/api/chat").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15000
        readTimeout = 65000
        doOutput = true
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
    }
    try {
        val history = JSONArray()
        previous.forEach { history.put(JSONObject().put("role", it.role).put("content", it.content)) }
        val body = JSONObject()
            .put("message", prompt)
            .put("mode", "both")
            .put("history", history)
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val responseText = stream.bufferedReader().use { it.readText() }
        val json = JSONObject(responseText)
        if (code !in 200..299) {
            throw IllegalStateException(json.optString("detail", "Server xətası: HTTP $code"))
        }
        return json.getString("answer")
    } finally {
        connection.disconnect()
    }
}

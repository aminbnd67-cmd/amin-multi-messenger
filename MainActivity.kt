package com.amin.multimessenger

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF070B14)
private val Panel = Color(0xFF111B2C)
private val Blue = Color(0xFF168BFF)
private val Cyan = Color(0xFF55D5FF)
private val Muted = Color(0xFF91A6C4)

class MainActivity : ComponentActivity() {
    private var selectedFile by mutableStateOf<Uri?>(null)
    private var selectedFileName by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7, 11, 20)
        window.navigationBarColor = android.graphics.Color.rgb(7, 11, 20)
        setContent { AminApp() }
    }

    @Composable
    private fun AminApp() {
        var phone by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        val platforms = listOf("واتساپ", "تلگرام", "بله", "روبیکا", "ایتا", "سروش")
        val checked = remember { mutableStateListOf(*platforms.toTypedArray()) }

        val filePicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                selectedFile = uri
                selectedFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "فایل انتخاب‌شده"
                try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                catch (_: Exception) { }
            }
        }

        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = Blue, secondary = Cyan, background = Bg,
                surface = Panel, onBackground = Color.White, onSurface = Color.White
            )
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(58.dp).background(
                                Brush.linearGradient(listOf(Color(0xFF173B70), Color(0xFF07111F))),
                                RoundedCornerShape(18.dp)
                            ).border(1.dp, Blue, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", fontSize = 39.sp, fontWeight = FontWeight.Black,
                                color = Cyan)
                        }
                        Spacer(Modifier.width(13.dp))
                        Column {
                            Text("AMIN", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
                                color = Color.White, letterSpacing = 2.sp)
                            Text("MULTI MESSENGER", fontSize = 11.sp, color = Cyan,
                                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        }
                    }
                    Text("یک پیام، چند پیام‌رسان", color = Muted, fontSize = 14.sp)
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Label("شماره مخاطب")
                            OutlinedTextField(
                                value = phone, onValueChange = { phone = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("مثلاً 09123456789", color = Muted) },
                                singleLine = true,
                                shape = RoundedCornerShape(13.dp),
                                colors = fieldColors()
                            )
                            Label("متن پیام")
                            OutlinedTextField(
                                value = message, onValueChange = { message = it },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                                placeholder = { Text("پیام خود را بنویسید...", color = Muted) },
                                shape = RoundedCornerShape(13.dp),
                                colors = fieldColors()
                            )
                            OutlinedButton(
                                onClick = { filePicker.launch(arrayOf("*/*")) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp)
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (selectedFile == null) "انتخاب عکس، ویدئو یا داکیومنت" else selectedFileName,
                                    maxLines = 1)
                            }
                            if (selectedFile != null) {
                                TextButton(onClick = { selectedFile = null; selectedFileName = "" }) {
                                    Text("حذف فایل پیوست", color = Color(0xFFFF8B8B))
                                }
                            }
                        }
                    }
                    Text("انتخاب پیام‌رسان‌ها", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            platforms.chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { name ->
                                        val isOn = checked.contains(name)
                                        Row(
                                            modifier = Modifier.weight(1f).padding(vertical = 5.dp)
                                                .border(1.dp, if (isOn) Blue else Color(0xFF33435C), RoundedCornerShape(12.dp))
                                                .background(if (isOn) Color(0xFF10294A) else Color(0xFF0B1321), RoundedCornerShape(12.dp))
                                                .clickable { if (isOn) checked.remove(name) else checked.add(name) }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null,
                                                tint = if (isOn) Cyan else Muted, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(7.dp))
                                            Text(name, color = Color.White, fontSize = 13.sp)
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { shareContent(message, selectedFile) },
                        enabled = message.isNotBlank() || selectedFile != null,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(9.dp))
                        Text("ادامه و انتخاب برنامه برای ارسال", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "پس از انتخاب، فهرست اشتراک‌گذاری اندروید باز می‌شود. پیام‌رسان مقصد را خودت انتخاب می‌کنی و ارسال نهایی را داخل همان برنامه تأیید می‌کنی.",
                        color = Muted, fontSize = 12.sp, lineHeight = 19.sp
                    )
                    Text("نسخه آزمایشی ۱٫۰", color = Color(0xFF536985), fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }

    private fun shareContent(text: String, uri: Uri?) {
        val intent = if (uri != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = contentResolver.getType(uri) ?: "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                if (text.isNotBlank()) putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                clipData = android.content.ClipData.newUri(contentResolver, "attachment", uri)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
        }
        startActivity(Intent.createChooser(intent, "ارسال با کدام برنامه؟"))
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = Color(0xFFDCE9FA), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Blue, unfocusedBorderColor = Color(0xFF34445D),
    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    cursorColor = Cyan, focusedContainerColor = Color(0xFF0A1220),
    unfocusedContainerColor = Color(0xFF0A1220)
)

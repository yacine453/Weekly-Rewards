package com.yacine.weeklyrewards

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray

data class RewardAccount(val id: Long, val name: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WeeklyRewardsApp() }
    }
}

@Composable
fun WeeklyRewardsApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("weekly_rewards", 0) }
    var accounts by remember {
        mutableStateOf(loadAccounts(prefs.getString("accounts", "[]") ?: "[]"))
    }
    var newName by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }

    fun persist(list: List<RewardAccount>) {
        accounts = list
        val json = JSONArray()
        list.forEach {
            json.put(org.json.JSONObject().put("id", it.id).put("name", it.name))
        }
        prefs.edit().putString("accounts", json.toString()).apply()
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF60A5FA),
            secondary = androidx.compose.ui.graphics.Color(0xFF34D399),
            background = androidx.compose.ui.graphics.Color(0xFF0B1220),
            surface = androidx.compose.ui.graphics.Color(0xFF172235)
        )
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Weekly Rewards", fontWeight = FontWeight.Bold)
                            Text("إدارة حسابات Google Play Points", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة حساب")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("الجوائز الأسبوعية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "أضف أسماء حساباتك هنا. يمكنك فتح صفحة Google Play Points الرسمية لمراجعة الجائزة ورصيد النقاط.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/points"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("فتح Google Play Points") }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("حساباتي", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("${accounts.size} حساب", style = MaterialTheme.typography.labelMedium)
                }

                if (accounts.isEmpty()) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Text(
                            "لا توجد حسابات بعد. اضغط + لإضافة اسم حساب.",
                            modifier = Modifier.padding(18.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(accounts, key = { it.id }) { account ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Row(
                                    Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(account.name, fontWeight = FontWeight.SemiBold)
                                        Text("افتح صفحة Play Points للتحقق يدوياً", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { persist(accounts.filterNot { it.id == account.id }) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف الحساب")
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    "تنبيه أمني: لا تلصق Cookies أو رموز جلسة Google داخل التطبيق. هذه البيانات تمنح وصولاً إلى حسابك.",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false; newName = "" },
                title = { Text("إضافة حساب") },
                text = {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("اسم الحساب") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val clean = newName.trim()
                        if (clean.isNotEmpty()) persist(accounts + RewardAccount(System.currentTimeMillis(), clean))
                        newName = ""
                        showAdd = false
                    }) { Text("حفظ") }
                },
                dismissButton = {
                    TextButton(onClick = { showAdd = false; newName = "" }) { Text("إلغاء") }
                }
            )
        }
    }
}

private fun loadAccounts(raw: String): List<RewardAccount> = try {
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        val item = arr.getJSONObject(i)
        RewardAccount(item.getLong("id"), item.getString("name"))
    }
} catch (_: Exception) {
    emptyList()
}

package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NiveriTheme
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.launch

data class MatchItem(val id: Int, val home: String, val away: String, val score: String, val minute: String, val league: String)
data class NewsItem(val id: Int, val title: String, val source: String, val time: String, val isGlobal: Boolean)
data class PlayerCareer(val name: String, val position: String, val nationality: String, val clubs: List<String>, val honours: String, val bio: String)

val SAMPLE_MATCHES = listOf(
    MatchItem(1, "Galatasaray", "Fenerbahçe", "2 - 1", "88\'", "Süper Lig"),
    MatchItem(2, "Real Madrid", "Manchester City", "3 - 3", "MS", "UEFA Şampiyonlar Ligi"),
    MatchItem(3, "Arsenal", "Bayern Münih", "2 - 2", "MS", "UEFA Şampiyonlar Ligi"),
    MatchItem(4, "Inter", "AC Milan", "1 - 0", "75\'", "Serie A")
)

val SAMPLE_NEWS = listOf(
    NewsItem(1, "Süper Lig'de nefes kesen derbi mücadelesi!", "Vole Spor", "10 dk önce", false),
    NewsItem(2, "Kylian Mbappe's masterclass secures dramatic Champions League win", "Global Football News", "25 dk önce", true),
    NewsItem(3, "Premier League title race heats up after stunning weekend results", "BBC Sport", "1 saat önce", true),
    NewsItem(4, "Milli takım kampından son gelişmeler ve aday kadro", "Futbol Ajansı", "2 saat önce", false)
)

val PLAYER_CAREERS = listOf(
    PlayerCareer("Arda Güler", "Ofansif Orta Saha", "Türkiye", listOf("Gençlerbirliği", "Fenerbahçe", "Real Madrid"), "La Liga, Süper Kupa, Şampiyonlar Ligi", "Türk futbolunun gururu, sol ayağıyla büyüleyen genç yetenek."),
    PlayerCareer("Lionel Messi", "Forvet / Kanat", "Arjantin", listOf("Barcelona", "PSG", "Inter Miami"), "10x La Liga, 4x UCL, 8x Ballon d'Or, Dünya Kupası", "Futbol tarihinin en çok Ballon d'Or kazanan efsanevi oyuncusu."),
    PlayerCareer("Cristiano Ronaldo", "Forvet", "Portekiz", listOf("Sporting CP", "Manchester United", "Real Madrid", "Juventus", "Al-Nassr"), "5x UCL, 5x Ballon d'Or, Euro 2016", "Şampiyonlar Ligi'nin kralı ve gol makinesi.")
)

@Composable
fun VoleApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var userCoins by remember { mutableStateOf(250) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("Misafir Kullanıcı") }

    NiveriTheme {
        Scaffold(
            topBar = {
                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6))), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Rounded.SportsSoccer, contentDescription = null, tint = Color.White)
                            }
                            Column {
                                Text(text = "Vole v3.0", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                Text(text = "Futbolcu Kariyerleri & AI Analiz", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF1E293B)
                        ) {
                            Text(
                                text = "🪙 $userCoins Coin",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0F172A)) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.SportsSoccer, contentDescription = null) },
                        label = { Text("Maçlar & AI") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.Article, contentDescription = null) },
                        label = { Text("Haberler") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.Language, contentDescription = null) },
                        label = { Text("Kariyerler") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        label = { Text("Web & Profil") }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8FAFC))
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> MatchesAndAiTab(userCoins = userCoins, onDeductCoins = { userCoins -= 100 })
                    1 -> NewsTab()
                    2 -> PlayerCareersTab()
                    3 -> WebAndProfileTab(isLoggedIn = isLoggedIn, userName = userName, onLogin = { isLoggedIn = true; userName = "Ahmet Yılmaz" }, onLogout = { isLoggedIn = false; userName = "Misafir Kullanıcı" })
                }
            }
        }
    }
}

@Composable
fun MatchesAndAiTab(userCoins: Int, onDeductCoins: () -> Unit) {
    val scope = rememberCoroutineScope()
    var aiResult by remember { mutableStateOf<String?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1B4B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8))
                        Text(text = "Yapay Zeka Maç Analizi (Ücretli)", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(text = "Gemini 4-Hydrogen destekli profesyonel taktik analiz ve maç simülasyonu. (Ücret: 100 Vole Coin)", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                    
                    Button(
                        onClick = {
                            if (userCoins >= 100) {
                                onDeductCoins()
                                isAnalyzing = true
                                scope.launch {
                                    try {
                                        val model = Firebase.ai.generativeModel(
                                            modelName = "gemini-4-hydrogen",
                                            generationConfig = generationConfig {
                                                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                                            }
                                        )
                                        val response = model.generateContent("Futbol analisti olarak Galatasaray - Fenerbahçe derbisi için taktiksel bir analiz, xG beklentisi ve maç skoru tahmini yap.")
                                        aiResult = response.text ?: "Analiz üretilemedi."
                                    } catch (e: Exception) {
                                        aiResult = "AI Analiz Hatası: ${e.localizedMessage}"
                                    } finally {
                                        isAnalyzing = false
                                    }
                                }
                            } else {
                                aiResult = "Yetersiz Coin! 100 Vole Coin gerekiyor."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = if (isAnalyzing) "Yapay Zeka Analiz Yapıyor..." else "Yapay Zeka Analizi Başlat (100 Coin)", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                    }

                    if (aiResult != null) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF2E2A5E),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiResult.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(text = "Güncel Maçlar & Skorlar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        }

        items(SAMPLE_MATCHES) { match ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = match.league, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFFEF2F2)) {
                            Text(text = match.minute, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = match.home, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1F5F9)) {
                            Text(text = match.score, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color(0xFF0F172A))
                        }
                        Text(text = match.away, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
            }
        }
    }
}

@Composable
fun NewsTab() {
    var channelFilter by remember { mutableStateOf("Tümü") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tümü", "Süper Lig", "Dünya Geneli").forEach { ch ->
                    FilterChip(
                        selected = channelFilter == ch,
                        onClick = { channelFilter = ch },
                        label = { Text(ch) }
                    )
                }
            }
        }

        val filteredNews = SAMPLE_NEWS.filter { news ->
            when (channelFilter) {
                "Süper Lig" -> !news.isGlobal
                "Dünya Geneli" -> news.isGlobal
                else -> true
            }
        }

        items(filteredNews) { news ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = news.source, style = MaterialTheme.typography.labelSmall, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                        Text(text = news.time, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    }
                    Text(text = news.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
            }
        }
    }
}

@Composable
fun PlayerCareersTab() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlayer by remember { mutableStateOf<PlayerCareer?>(null) }

    val filteredPlayers = PLAYER_CAREERS.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.clubs.any { c -> c.contains(searchQuery, ignoreCase = true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(text = "Futbolcu Arma & Kariyer Arama", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Futbolcu adı yaz (örn. Arda, Messi, Ronaldo)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filteredPlayers) { player ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPlayer = player }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = player.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text(text = player.nationality, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    }
                    Text(text = "Mevki: ${player.position}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF0284C7))
                    Text(text = "Kulüpler: ${player.clubs.joinToString(" → ")}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155))
                    Text(text = "Başarılar: ${player.honours}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                }
            }
        }

        if (selectedPlayer != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF0F9FF),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "Seçilen Futbolcu Kariyeri: ${selectedPlayer?.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                        Text(text = selectedPlayer?.bio.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Color(0xFF1E293B))
                    }
                }
            }
        }
    }
}

@Composable
fun WebAndProfileTab(isLoggedIn: Boolean, userName: String, onLogin: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(Color(0xFFE2E8F0), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Rounded.Person, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(40.dp))
        }
        Text(text = userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(text = "Vole v3.0 (Sürüm 3)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))

        if (!isLoggedIn) {
            Button(
                onClick = onLogin,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Google ile Giriş Yap")
            }
        } else {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Çıkış Yap")
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Vole Web Sitesi & Portal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Text(text = "https://vole-spor.web.app", style = MaterialTheme.typography.bodySmall, color = Color(0xFF0284C7))
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vole-spor.web.app"))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Web Sitesini Tarayıcıda Aç")
                }
            }
        }
    }
}

package com.elitepath.academy

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import androidx.core.content.FileProvider
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.delay
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Charcoal = Color(0xFF070B10)
private val Panel = Color(0xFF121F25)
private val Emerald = Color(0xFF00B77A)
private val Gold = Color(0xFFFFC857)
private val SoftWhite = Color(0xFFFFFFFF)
private val Muted = Color(0xFFB8C5CE)
private val NeonMint = Color(0xFF42F5B3)
private val DeepPanel = Color(0xFF0C171C)
private val TourGold = Color(0xFFFFD779)

private enum class AcademyScreen(val title: String) {
    HOME("الرئيسية"),
    PROFILE("ملف اللاعب"),
    PLAN("برنامج اليوم"),
    COACH("المدرب التكتيكي"),
    MATCH("محاكي المباريات"),
    POSITIONS("مدرسة المراكز"),
    IQ("Football IQ"),
    SKILLS("تحديات المهارات"),
    EVALUATION("التقييم والتطور"),
    LIBRARY("مكتبة التعلم"),
    MANAGER("المدير الفني الشخصي"),
    REPORTS("التقارير الاحترافية"),
    PITCH("الملعب التكتيكي"),
    GOALS("الأهداف والإنجازات"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Charcoal,
                    surface = Panel,
                    primary = Emerald,
                    secondary = Gold,
                    tertiary = NeonMint,
                    onBackground = SoftWhite,
                    onSurface = SoftWhite
                )
            ) {
                ElitePathApp(getSharedPreferences("elite_path", Context.MODE_PRIVATE))
            }
        }
    }
}

@Composable
private fun ElitePathApp(prefs: android.content.SharedPreferences) {
    var showOpening by rememberSaveable { mutableStateOf(true) }
    var showWelcomeTour by rememberSaveable { mutableStateOf(false) }
    var tourStep by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(1500)
        showOpening = false
    }
    var screenName by rememberSaveable { mutableStateOf(AcademyScreen.HOME.name) }
    var guideReopenToken by rememberSaveable { mutableIntStateOf(0) }
    val screen = AcademyScreen.valueOf(screenName)
    var playerName by rememberSaveable { mutableStateOf(prefs.getString("player_name", "") ?: "") }
    var playerPosition by rememberSaveable { mutableStateOf(prefs.getString("player_position", "وسط مركزي") ?: "وسط مركزي") }
    var secondaryPositions by rememberSaveable { mutableStateOf(prefs.getString("secondary_positions", "") ?: "") }
    var preferredFoot by rememberSaveable { mutableStateOf(prefs.getString("preferred_foot", "اليمنى") ?: "اليمنى") }
    var playerGoal by rememberSaveable { mutableStateOf(prefs.getString("player_goal", "تحسين اتخاذ القرار") ?: "تحسين اتخاذ القرار") }
    var completedChallenges by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_challenges", 0)) }
    var profileSaved by rememberSaveable { mutableStateOf(false) }
    var completedWarmup by rememberSaveable { mutableStateOf(prefs.getBoolean("task_warmup", false)) }
    var completedTactics by rememberSaveable { mutableStateOf(prefs.getBoolean("task_tactics", false)) }
    var completedReview by rememberSaveable { mutableStateOf(prefs.getBoolean("task_review", false)) }

    if (showOpening) {
        OpeningScreen()
        return
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        Column(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF07110F), Charcoal, Color(0xFF05080C)))
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF132720), Color(0xFF0D171B), Color(0xFF17170F))),
                        RoundedCornerShape(22.dp)
                    ).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(painter = painterResource(R.drawable.elite_path_crest), contentDescription = "ELITE PATH crest", modifier = Modifier.height(54.dp), contentScale = ContentScale.Fit)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ELITE PATH", color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("PERFORMANCE ACADEMY", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                        Text(screen.title, color = Muted, fontSize = 10.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("● SYSTEM ONLINE", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp)
                    if (screen != AcademyScreen.HOME) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { guideReopenToken += 1 }) {
                                Text("دليل ⚽", color = NeonMint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { screenName = AcademyScreen.HOME.name }) {
                                Text("الرئيسية ↗", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text("PLAYER HUB", color = Muted, fontSize = 8.sp, letterSpacing = 0.8.sp)
                    }
                }
            }

            Box(Modifier.weight(1f)) {
            when (screen) {
                AcademyScreen.HOME -> HomeScreen(playerName, playerPosition, listOf(completedWarmup, completedTactics, completedReview).count { it }, completedChallenges) { screenName = it.name }
                AcademyScreen.PROFILE -> ProfileScreen(
                    playerName, { playerName = it; profileSaved = false },
                    playerPosition, { playerPosition = it; profileSaved = false },
                    secondaryPositions, { secondaryPositions = it; profileSaved = false },
                    preferredFoot, { preferredFoot = it; profileSaved = false },
                    profileSaved
                ) {
                    prefs.edit().putString("player_name", playerName)
                        .putString("player_position", playerPosition)
                        .putString("secondary_positions", secondaryPositions)
                        .putString("preferred_foot", preferredFoot).apply()
                    profileSaved = true
                }
                AcademyScreen.PLAN -> PlanScreen(
                    completedWarmup, { completedWarmup = it; prefs.edit().putBoolean("task_warmup", it).apply() },
                    completedTactics, { completedTactics = it; prefs.edit().putBoolean("task_tactics", it).apply() },
                    completedReview, { completedReview = it; prefs.edit().putBoolean("task_review", it).apply() }
                )
                AcademyScreen.COACH -> CoachScreen()
                AcademyScreen.MATCH -> MatchScreen(prefs)
                AcademyScreen.POSITIONS -> PositionsScreen()
                AcademyScreen.IQ -> FootballIqScreen()
                AcademyScreen.SKILLS -> SkillsScreen { completedChallenges += 1; prefs.edit().putInt("completed_challenges", completedChallenges).apply() }
                AcademyScreen.EVALUATION -> EvaluationScreen(prefs)
                AcademyScreen.LIBRARY -> LibraryScreen()
                AcademyScreen.MANAGER -> ManagerScreen(prefs, playerGoal, playerPosition)
                AcademyScreen.REPORTS -> ReportsScreen(prefs, playerName, playerPosition, secondaryPositions, preferredFoot, completedChallenges)
                AcademyScreen.PITCH -> PitchScreen()
                AcademyScreen.GOALS -> GoalsScreen(playerGoal, { playerGoal = it; prefs.edit().putString("player_goal", it).apply() }, completedChallenges)
            }
                AcademyGuideBubble(screen, prefs, guideReopenToken)
            }
            SystemNavigationBar(screen) { screenName = it.name }
        }
        if (showWelcomeTour) {
            val tourTitles = listOf("مرحبًا بك في ELITE PATH", "ابدأ بملف اللاعب", "تعلّم ثم طبّق", "تابع تطورك")
            val tourBodies = listOf(
                "دي أكاديميتك الرقمية لتطوير فهمك لكرة القدم وقراراتك داخل الملعب. الجولة دي هتعرّفك على أهم الأقسام.",
                "من ملف اللاعب سجّل مركزك الأساسي ومراكزك الإضافية والقدم المفضلة عشان تبقى بياناتك جاهزة.",
                "مكتبة التعلم بتجمع بين شرح الفكرة وموقف عملي واختبار. اختار الإجابة وشوف التفسير.",
                "من برنامج اليوم والتقييم والتقارير تابع المهام والتقدم واحفظ بياناتك على جهازك."
            )
            AlertDialog(
                onDismissRequest = { showWelcomeTour = false; prefs.edit().putBoolean("welcome_tour_done", true).apply() },
                containerColor = Color(0xFF101D22),
                titleContentColor = TourGold,
                textContentColor = SoftWhite,
                title = { Text(tourTitles[tourStep], fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("⚽", fontSize = 34.sp, color = Gold)
                        Text(tourBodies[tourStep], lineHeight = 24.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(tourTitles.size) { index ->
                                Box(Modifier.weight(1f).height(4.dp).background(if (index <= tourStep) Gold else Color(0xFF34434A), RoundedCornerShape(8.dp)))
                            }
                        }
                        Text("خطوة ${tourStep + 1} من ${tourTitles.size}", color = NeonMint, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (tourStep < tourTitles.lastIndex) tourStep++ else {
                            showWelcomeTour = false
                            prefs.edit().putBoolean("welcome_tour_done", true).apply()
                        }
                    }) { Text(if (tourStep == tourTitles.lastIndex) "ابدأ رحلتك" else "التالي", color = TourGold, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showWelcomeTour = false
                        prefs.edit().putBoolean("welcome_tour_done", true).apply()
                    }) { Text("تخطي الجولة", color = Muted) }
                }
            )
        }
    }
}

@Composable
private fun SystemNavigationBar(current: AcademyScreen, onNavigate: (AcademyScreen) -> Unit) {
    val items = listOf(
        Triple(AcademyScreen.HOME, "⌂", "الرئيسية"),
        Triple(AcademyScreen.PLAN, "◷", "التدريب"),
        Triple(AcademyScreen.PITCH, "⌖", "الملعب"),
        Triple(AcademyScreen.REPORTS, "▥", "الأداء"),
        Triple(AcademyScreen.PROFILE, "◉", "ملفي")
    )
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 7.dp)
            .shadow(18.dp, RoundedCornerShape(25.dp), ambientColor = NeonMint.copy(alpha = 0.16f), spotColor = Gold.copy(alpha = 0.12f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF09131B)),
        shape = RoundedCornerShape(25.dp),
        border = BorderStroke(1.dp, Color(0xFF34504D).copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (destination, glyph, label) ->
                val selected = current == destination
                Column(
                    modifier = Modifier.weight(1f).clickable { onNavigate(destination) }
                        .background(
                            if (selected) Brush.verticalGradient(listOf(Color(0xFF31564A), Color(0xFF172C2B)))
                            else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
                            RoundedCornerShape(18.dp)
                        )
                        .border(if (selected) BorderStroke(1.dp, Gold.copy(alpha = 0.38f)) else BorderStroke(1.dp, Color.Transparent), RoundedCornerShape(18.dp))
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        Modifier.size(31.dp)
                            .background(if (selected) Color(0xFF10231F) else Color.Transparent, RoundedCornerShape(11.dp))
                            .then(if (selected) Modifier.border(1.dp, NeonMint.copy(alpha = 0.28f), RoundedCornerShape(11.dp)) else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(glyph, color = if (selected) Gold else Muted, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    }
                    Text(label, color = if (selected) NeonMint else Muted, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Black else FontWeight.Medium)
                    if (selected) Box(Modifier.width(17.dp).height(2.dp).background(Brush.horizontalGradient(listOf(NeonMint, Gold)), RoundedCornerShape(3.dp)))
                }
            }
        }
    }
}
@Composable
private fun OpeningScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF03070A)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.43f)
                drawCircle(Emerald.copy(alpha = 0.14f), size.minDimension * 0.49f, center)
                drawCircle(Gold.copy(alpha = 0.34f), size.minDimension * 0.39f, center, style = Stroke(width = 2.5.dp.toPx()))
                drawCircle(NeonMint.copy(alpha = 0.25f), size.minDimension * 0.34f, center, style = Stroke(width = 1.5.dp.toPx()))
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.elite_path_crest),
                    contentDescription = "ELITE PATH official crest",
                    modifier = Modifier.fillMaxWidth().height(330.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(14.dp))
                Text("أكاديمية تطوير اللاعب", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("طوّر فهمك. حسّن قرارك. اصنع طريقك.", color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(30.dp))
                LinearProgressIndicator(Modifier.fillMaxWidth(0.42f).height(3.dp), color = Gold, trackColor = Panel)
                Spacer(Modifier.height(12.dp))
                Text("PLAYER DEVELOPMENT", color = NeonMint.copy(alpha = 0.95f), fontSize = 9.sp, letterSpacing = 2.2.sp)
            }
        }
    }
}

@Composable
private fun HomeScreen(name: String, position: String, completedTasks: Int, challenges: Int, open: (AcademyScreen) -> Unit) {
    val modules = listOf(
        Triple("ملف اللاعب", "بياناتك ومراكزك", "👤") to AcademyScreen.PROFILE,
        Triple("المدير الفني", "خطة تطوير شخصية", "🎯") to AcademyScreen.MANAGER,
        Triple("محاكي المباريات", "قرارات ومواقف واقعية", "⚽") to AcademyScreen.MATCH,
        Triple("المدرب التكتيكي", "حلّل الموقف واختر الحل", "🧠") to AcademyScreen.COACH,
        Triple("الملعب التكتيكي", "تحركات ومساحات وتمرير", "📍") to AcademyScreen.PITCH,
        Triple("مدرسة المراكز", "تعلّم أدوار كل مركز", "🏅") to AcademyScreen.POSITIONS,
        Triple("مكتبة التعلم", "نظرية + تطبيق + اختبار", "📚") to AcademyScreen.LIBRARY,
        Triple("Football IQ", "اختبر قراءتك للملعب", "⚡") to AcademyScreen.IQ,
        Triple("التقييم والتطور", "قِس نقاط القوة والتحسين", "📊") to AcademyScreen.EVALUATION,
        Triple("برنامج اليوم", "مهامك وخطتك اليومية", "🗓") to AcademyScreen.PLAN,
        Triple("تحديات المهارات", "تطبيق عملي وتسجيل الإنجاز", "🏃") to AcademyScreen.SKILLS,
        Triple("التقارير الاحترافية", "ملف أداء قابل للمشاركة", "📈") to AcademyScreen.REPORTS,
        Triple("الأهداف والإنجازات", "تابع تقدمك وأهدافك", "🏆") to AcademyScreen.GOALS
    )
    val progress = completedTasks / 3f
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF071B1B)),
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier.fillMaxWidth().height(260.dp).shadow(24.dp, RoundedCornerShape(30.dp), ambientColor = NeonMint.copy(alpha = 0.30f), spotColor = Gold.copy(alpha = 0.24f)),
            border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.48f))
        ) {
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF123C34), Color(0xFF0A2028), Color(0xFF080E19))))) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(NeonMint.copy(alpha = 0.10f), w * 0.48f, Offset(w * 0.92f, h * 0.08f))
                    drawCircle(Gold.copy(alpha = 0.20f), w * 0.34f, Offset(w * 0.92f, h * 0.08f), style = Stroke(width = 2.dp.toPx()))
                    drawCircle(NeonMint.copy(alpha = 0.24f), w * 0.24f, Offset(w * 0.92f, h * 0.08f), style = Stroke(width = 1.dp.toPx()))
                    val left = w * 0.62f
                    val top = h * 0.12f
                    val right = w * 1.02f
                    val bottom = h * 0.92f
                    drawRoundRect(Color.White.copy(alpha = 0.12f), Offset(left, top), androidx.compose.ui.geometry.Size(right-left, bottom-top), CornerRadius(12.dp.toPx()), style = Stroke(width = 1.dp.toPx()))
                    drawLine(Color.White.copy(alpha = 0.12f), Offset((left+right)/2f, top), Offset((left+right)/2f, bottom), 1.dp.toPx())
                    drawCircle(Color.White.copy(alpha = 0.12f), (bottom-top)*0.16f, Offset((left+right)/2f, (top+bottom)/2f), style = Stroke(width = 1.dp.toPx()))
                    for (i in 0..4) drawLine(NeonMint.copy(alpha = 0.08f), Offset(0f, h*(0.18f+i*0.18f)), Offset(w, h*(0.18f+i*0.18f)), 1.dp.toPx())
                }
                Column(Modifier.fillMaxSize().padding(19.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ELITE PATH  /  PERFORMANCE ACADEMY", color = Gold, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                            Text("BEYOND FOOTBALL", color = NeonMint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        }
                        Box(Modifier.background(Color(0xFF173A34).copy(alpha = 0.88f), RoundedCornerShape(30.dp)).border(BorderStroke(1.dp, NeonMint.copy(alpha = 0.48f)), RoundedCornerShape(30.dp)).padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Text("● SYSTEM LIVE", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Column(Modifier.fillMaxWidth(0.78f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(if (name.isBlank()) "ابدأ رحلتك نحو مستوى أعلى" else "أهلاً بعودتك، $name", color = SoftWhite, fontSize = 25.sp, fontWeight = FontWeight.Black, lineHeight = 33.sp)
                        Text("مركزك: $position", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("طوّر رؤيتك، قرارك، وتنفيذك داخل الملعب.", color = Muted, fontSize = 11.sp, lineHeight = 18.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { open(AcademyScreen.MATCH) }, colors = ButtonDefaults.buttonColors(containerColor = Gold), shape = RoundedCornerShape(13.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)) { Text("ابدأ تحدي المباراة  ›", color = Charcoal, fontWeight = FontWeight.Black, fontSize = 11.sp) }
                            Button(onClick = { open(AcademyScreen.PLAN) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF203D3A)), shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.45f))) { Text("خطة اليوم", color = SoftWhite, fontSize = 11.sp) }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PLAYER DEVELOPMENT SYSTEM", color = Muted, fontSize = 7.sp, letterSpacing = 1.2.sp)
                        Text("EP  /  001", color = Gold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101C26)), shape = RoundedCornerShape(23.dp), modifier = Modifier.fillMaxWidth().shadow(15.dp, RoundedCornerShape(23.dp), ambientColor = Emerald.copy(alpha = 0.22f)), border = BorderStroke(1.dp, Gold.copy(alpha = 0.28f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("مؤشر الالتزام اليومي", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("تقدّمك في مهام برنامج اليوم", color = Muted, fontSize = 10.sp)
                    }
                    Text("$completedTasks / 3", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().height(8.dp), color = Gold, trackColor = Color(0xFF34414B))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (completedTasks == 3) "اكتملت مهام اليوم — أحسنت!" else "خطوة صغيرة كل يوم تصنع فرقًا", color = if (completedTasks == 3) Gold else Muted, fontSize = 10.sp)
                    Text("${(progress * 100).toInt()}%", color = NeonMint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
            MiniStat(challenges.toString(), "تحديات مكتملة", Modifier.weight(1f))
            MiniStat("14", "مسارًا تدريبيًا", Modifier.weight(1f))
            MiniStat("4", "خطوات للتطور", Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("مراكز الأكاديمية", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Black)
                Text("اختر مسارك وادخل إلى التجربة المتخصصة", color = Muted, fontSize = 10.sp)
            }
            Text("14 DIVISIONS", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
        modules.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { (item, destination) -> AppTile(item.third, item.first, item.second, Modifier.weight(1f)) { open(destination) } }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101F2B)), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().shadow(13.dp, RoundedCornerShape(22.dp), ambientColor = NeonMint.copy(alpha = 0.18f)), border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.30f))) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("منهج الأكاديمية", color = Gold, fontWeight = FontWeight.Black, fontSize = 15.sp)
                Text("افهم الفكرة، شاهدها وهي تحدث، طبّق القرار، ثم راجع تطورك. المعرفة هنا مرتبطة دائمًا بصورة عملية من الملعب.", color = SoftWhite, fontSize = 12.sp, lineHeight = 22.sp)
                Text("UNDERSTAND  •  VISUALIZE  •  EXECUTE  •  EVOLVE", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
        }
        Text("ELITE PATH  •  BUILD YOUR GAME", color = Muted, fontSize = 9.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), textAlign = TextAlign.Center, letterSpacing = 1.3.sp)
    }
}
@Composable
private fun MiniStat(value:String,label:String,modifier:Modifier=Modifier) {
    Card(modifier=modifier.shadow(9.dp, RoundedCornerShape(14.dp), ambientColor=Emerald.copy(alpha = 0.22f), spotColor = Gold.copy(alpha = 0.12f)), colors=CardDefaults.cardColors(containerColor=DeepPanel),shape=RoundedCornerShape(14.dp), border=BorderStroke(1.dp, Gold.copy(alpha = 0.28f))) {
        Column(Modifier.fillMaxWidth().padding(vertical=12.dp,horizontal=7.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Text(value,color=Gold,fontSize=17.sp,fontWeight=FontWeight.Black); Text(label,color=Muted,fontSize=10.sp,textAlign=TextAlign.Center)
        }
    }
}
@Composable
private fun AppTile(icon:String,title:String,description:String,modifier:Modifier=Modifier,onClick:()->Unit) {
    val view = LocalView.current
    val motion = rememberInfiniteTransition(label = "tile-motion-$title")
    val pulse by motion.animateFloat(initialValue = 0.72f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(1500), repeatMode = RepeatMode.Reverse), label = "tile-pulse")
    val accent = when (title) {
        "المدير الفني" -> Color(0xFF58B8FF)
        "محاكي المباريات" -> Color(0xFFFF8A52)
        "المدرب التكتيكي" -> Color(0xFFB69CFF)
        "الملعب التكتيكي", "المعمل البصري" -> Color(0xFF42E0C0)
        "مدرسة المراكز" -> Color(0xFFFFC857)
        "مكتبة التعلم" -> Color(0xFF70A8FF)
        "Football IQ" -> Color(0xFFFF6F91)
        "التقييم والتطور", "التقارير الاحترافية" -> Color(0xFF83D68A)
        "برنامج اليوم", "تحديات المهارات" -> Color(0xFFFFB45C)
        else -> Color(0xFF8BC8D8)
    }
    val shape = RoundedCornerShape(22.dp)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101923)),
        shape = shape,
        modifier = modifier.height(164.dp)
            .shadow(16.dp, shape, ambientColor = accent.copy(alpha = 0.32f), spotColor = accent.copy(alpha = 0.18f))
            .clickable { view.playSoundEffect(android.view.SoundEffectConstants.CLICK); onClick() },
        border = BorderStroke(1.dp, accent.copy(alpha = 0.58f))
    ) {
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(accent.copy(alpha = 0.19f), Color(0xFF101923), Color(0xFF091119)))
        )) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension * 0.43f
                val center = Offset(size.width * 0.88f, size.height * 0.12f)
                drawCircle(accent.copy(alpha = 0.08f * pulse), radius, center)
                drawCircle(accent.copy(alpha = 0.16f * pulse), radius * 0.72f, center, style = Stroke(width = 1.2.dp.toPx()))
                drawCircle(accent.copy(alpha = 0.22f), radius * 0.48f, center, style = Stroke(width = 1.dp.toPx()))
            }
            Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier.shadow(10.dp, RoundedCornerShape(15.dp), ambientColor = accent.copy(alpha = 0.42f))
                            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.32f), Color(0xFF14232D))), RoundedCornerShape(15.dp))
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(icon, fontSize = 25.sp) }
                    Text("EP  /  FIELD", color = accent.copy(alpha = 0.9f), fontSize = 7.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(title, color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Text(description, color = Muted, fontSize = 10.sp, lineHeight = 15.sp, maxLines = 2)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("افتح المسار", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("↗", color = accent, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun Page(title: String, subtitle: String, content: @Composable () -> Unit) {
    val accent = when (title) {
        "ملف اللاعب" -> Color(0xFF61B9FF)
        "برنامج اليوم" -> Color(0xFFFFB45C)
        "المدرب التكتيكي", "المدير الفني الشخصي" -> Color(0xFFB69CFF)
        "محاكي المباريات" -> Color(0xFFFF875E)
        "مدرسة المراكز" -> Color(0xFFFFD166)
        "Football IQ" -> Color(0xFFFF6F91)
        "التحديات", "تحديات المهارات" -> Color(0xFFFF9D6C)
        "التقييم والتطور", "التقارير الاحترافية" -> Color(0xFF83D68A)
        "مكتبة التعلم" -> Color(0xFF70A8FF)
        "الملعب التكتيكي", "المعمل البصري" -> Color(0xFF42E0C0)
        "الأهداف والإنجازات" -> Color(0xFFFFD166)
        else -> NeonMint
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1921)),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.fillMaxWidth().height(154.dp).shadow(17.dp, RoundedCornerShape(25.dp), ambientColor = accent.copy(alpha = 0.25f), spotColor = Gold.copy(alpha = 0.12f)),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        ) {
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(accent.copy(alpha = 0.22f), Color(0xFF101E29), Color(0xFF080F17))))) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width * 0.91f, size.height * 0.10f)
                    drawCircle(accent.copy(alpha = 0.10f), size.minDimension * 0.63f, c)
                    drawCircle(accent.copy(alpha = 0.28f), size.minDimension * 0.46f, c, style = Stroke(width = 1.5.dp.toPx()))
                    drawCircle(Gold.copy(alpha = 0.18f), size.minDimension * 0.32f, c, style = Stroke(width = 1.dp.toPx()))
                    drawLine(accent.copy(alpha = 0.12f), Offset(0f, size.height * 0.78f), Offset(size.width, size.height * 0.78f), 1.dp.toPx())
                    drawLine(accent.copy(alpha = 0.10f), Offset(size.width * 0.68f, 0f), Offset(size.width * 0.68f, size.height), 1.dp.toPx())
                }
                Column(Modifier.fillMaxSize().padding(17.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("ELITE PATH  /  SPECIALIST DIVISION", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("● ACTIVE", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.fillMaxWidth(0.82f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(title, color = SoftWhite, fontSize = 23.sp, fontWeight = FontWeight.Black, lineHeight = 29.sp)
                        Text(subtitle, color = Muted, fontSize = 11.sp, lineHeight = 17.sp, maxLines = 2)
                    }
                    Text("TRAIN  •  ANALYZE  •  IMPROVE", color = accent.copy(alpha = 0.92f), fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(Brush.horizontalGradient(listOf(accent, Gold.copy(alpha = 0.65f), Color.Transparent))))
        AnimatedDivisionVisual(title, accent)
        content()
        Spacer(Modifier.height(18.dp))
    }
}
@Composable
private fun AnimatedDivisionVisual(title: String, accent: Color) {
    val transition = rememberInfiniteTransition(label = "division-visual-$title")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800), repeatMode = RepeatMode.Reverse),
        label = "division-player-motion"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950), repeatMode = RepeatMode.Reverse),
        label = "division-zone-pulse"
    )
    Card(
        modifier = Modifier.fillMaxWidth().height(112.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = accent.copy(alpha = 0.16f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1820)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.10f), Color(0xFF0B1720), Color(0xFF101A28))))) {
            Canvas(Modifier.fillMaxSize().padding(9.dp)) {
                val w = size.width
                val h = size.height
                val line = Color.White.copy(alpha = 0.22f)
                drawRoundRect(line, style = Stroke(width = 1.dp.toPx()), cornerRadius = CornerRadius(10.dp.toPx()))
                drawLine(line, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), 1.dp.toPx())
                drawCircle(line, h * 0.22f, Offset(w * 0.5f, h * 0.5f), style = Stroke(width = 1.dp.toPx()))
                drawRect(line.copy(alpha = 0.65f), Offset(0f, h * 0.25f), Size(w * 0.12f, h * 0.5f), style = Stroke(width = 1.dp.toPx()))
                drawRect(line.copy(alpha = 0.65f), Offset(w * 0.88f, h * 0.25f), Size(w * 0.12f, h * 0.5f), style = Stroke(width = 1.dp.toPx()))
                val start = Offset(w * 0.22f, h * 0.64f)
                val runner = Offset(w * (0.34f + phase * 0.40f), h * (0.62f - phase * 0.34f))
                val zone = Offset(w * 0.78f, h * 0.30f)
                drawCircle(accent.copy(alpha = 0.10f * pulse), h * 0.35f, zone)
                drawCircle(accent.copy(alpha = 0.75f), h * 0.24f, zone, style = Stroke(width = 1.8.dp.toPx()))
                val route = androidx.compose.ui.graphics.Path().apply {
                    moveTo(start.x, start.y)
                    cubicTo(start.x + w * 0.12f, start.y - h * 0.45f, runner.x - w * 0.10f, runner.y + h * 0.12f, runner.x, runner.y)
                }
                drawPath(route, accent.copy(alpha = 0.9f), style = Stroke(width = 2.4.dp.toPx()))
                listOf(Offset(w * 0.40f, h * 0.30f), Offset(w * 0.61f, h * 0.72f), Offset(w * 0.79f, h * 0.62f)).forEach {
                    drawCircle(Color(0xFFFF7184), 5.dp.toPx(), it)
                }
                drawCircle(accent.copy(alpha = 0.18f), 13.dp.toPx(), runner)
                drawCircle(accent, 6.dp.toPx(), runner)
                drawCircle(Color.White, 3.5.dp.toPx(), Offset(start.x + (runner.x - start.x) * phase, start.y + (runner.y - start.y) * phase))
            }
            Column(Modifier.align(Alignment.CenterStart).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("VISUAL TRAINING / LIVE MOTION", color = accent, fontSize = 7.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp)
                Text("شاهد الحركة وهي بتتكوّن", color = SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("نموذج بصري متحرك للقسم", color = Muted, fontSize = 8.sp)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    val accent = when {
        title.contains("قرار") || title.contains("تكتيك") || title.contains("المشهد") -> Color(0xFF62BFFF)
        title.contains("إنجاز") || title.contains("تقييم") || title.contains("متوسط") -> Color(0xFF83D68A)
        title.contains("هدف") || title.contains("أولوية") -> Color(0xFFFFB45C)
        title.contains("ملف") || title.contains("لاعب") -> Color(0xFFB69CFF)
        else -> NeonMint
    }
    val shape = RoundedCornerShape(21.dp)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101C26)),
        shape = shape,
        modifier = Modifier.fillMaxWidth().shadow(13.dp, shape, ambientColor = accent.copy(alpha = 0.18f), spotColor = Gold.copy(alpha = 0.09f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
    ) {
        Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.10f), Color(0xFF101C26), Color(0xFF0B141D))))) {
            Canvas(Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.96f, size.height * 0.08f)
                drawCircle(accent.copy(alpha = 0.07f), size.minDimension * 0.54f, center)
                drawCircle(accent.copy(alpha = 0.15f), size.minDimension * 0.36f, center, style = Stroke(width = 1.dp.toPx()))
                drawCircle(Gold.copy(alpha = 0.10f), size.minDimension * 0.23f, center, style = Stroke(width = 1.dp.toPx()))
            }
            Row(Modifier.fillMaxWidth()) {
                Box(Modifier.width(4.dp).height(1.dp).background(accent))
                Column(Modifier.weight(1f).padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(title, color = accent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(body, color = SoftWhite, lineHeight = 22.sp, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    name: String, onName: (String) -> Unit,
    position: String, onPosition: (String) -> Unit,
    secondaryPositions: String, onSecondaryPositions: (String) -> Unit,
    preferredFoot: String, onPreferredFoot: (String) -> Unit,
    saved: Boolean, onSave: () -> Unit
) {
    val available = listOf("حارس مرمى", "قلب دفاع أيمن", "قلب دفاع أيسر", "ظهير أيمن", "ظهير أيسر", "وسط دفاعي", "وسط مركزي", "وسط أيمن", "وسط أيسر", "وسط هجومي", "جناح أيمن", "جناح أيسر", "مهاجم")
    val selected = secondaryPositions.split("|").filter { it.isNotBlank() }.toSet()
    Page("ملف اللاعب", "اختر مركزك الأساسي وأي مراكز إضافية، بما فيها مراكز اليمين والشمال.") {
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("اسم اللاعب") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("المركز الأساسي", color = Gold, fontWeight = FontWeight.Bold)
        available.forEach { role ->
            Button(onClick = { onPosition(role) }, modifier = Modifier.fillMaxWidth().shadow(7.dp, RoundedCornerShape(13.dp), ambientColor = Emerald.copy(alpha = 0.24f), spotColor = Gold.copy(alpha = 0.12f)), elevation = ButtonDefaults.buttonElevation(defaultElevation = 7.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (position == role) Emerald else Color(0xFF17352F))) {
                Text(role, color = SoftWhite)
            }
        }
        Text("المراكز الثانوية — يمكنك اختيار أكثر من مركز", color = Gold, fontWeight = FontWeight.Bold)
        available.filter { it != position }.forEach { role ->
            val active = selected.contains(role)
            Button(onClick = {
                val updated = if (active) selected - role else selected + role
                onSecondaryPositions(updated.joinToString("|"))
            }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (active) Emerald else Color(0xFF17352F))) {
                Text((if (active) "✓ " else "") + role, color = SoftWhite)
            }
        }
        Text("القدم المفضلة", color = Gold, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("اليمنى", "اليسرى", "كلتاهما").forEach { foot ->
                Button(onClick = { onPreferredFoot(foot) }, elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (preferredFoot == foot) Emerald else Panel)) {
                    Text(foot, color = SoftWhite)
                }
            }
        }
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("حفظ بياناتي") }
        if (saved) Text("تم حفظ بيانات اللاعب على الجهاز.", color = Gold, fontWeight = FontWeight.Bold)
        InfoCard("ملف مرن", "يمكنك تعديل مركزك الأساسي والمراكز الثانوية والقدم المفضلة في أي وقت.")
    }
}

@Composable
private fun PlanScreen(
    warmup: Boolean, onWarmup: (Boolean) -> Unit,
    tactics: Boolean, onTactics: (Boolean) -> Unit,
    review: Boolean, onReview: (Boolean) -> Unit
) {
    val done = listOf(warmup, tactics, review).count { it }
    Page("برنامج اليوم", "خطة خفيفة قابلة للتعديل. لا تضاعف التدريب لتعويض يوم فاتك.") {
        InfoCard("إنجاز اليوم", "$done من 3 مهام مكتملة")
        TaskRow("إحماء وحركة خفيفة", "10 دقائق — دون إجهاد", warmup, onWarmup)
        TaskRow("تعلم تكتيكي", "15 دقيقة — شاهد موقفًا وحاول تفسيره", tactics, onTactics)
        TaskRow("مراجعة وتسجيل", "5 دقائق — اكتب شيئًا تعلمته اليوم", review, onReview)
        InfoCard("تذكير", "الراحة والنوم والدراسة جزء من خطة اللاعب، وليست عائقًا أمام التطور.")
    }
}

@Composable
private fun TaskRow(title: String, detail: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = DeepPanel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().shadow(9.dp, RoundedCornerShape(14.dp), ambientColor = Emerald.copy(alpha = 0.20f)), border = BorderStroke(1.dp, Emerald.copy(alpha = 0.30f))) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = onChecked)
            Column(Modifier.weight(1f)) {
                Text(title, color = Gold, fontWeight = FontWeight.Bold)
                Text(detail, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CoachScreen() {
    var topic by rememberSaveable { mutableStateOf("التمركز") }
    val advice = when (topic) {
        "التمركز" -> "قبل وصول الكرة، افحص ما حولك وحدد مساحة آمنة للاستلام. تحرك بزاوية تسمح لك برؤية الملعب والخصم والمرمى."
        "الضغط" -> "لا تندفع وحدك. اقترب بزاوية تغلق مسار التمرير، ووجّه حامل الكرة نحو الطرف مع الحفاظ على المسافة مع زملائك."
        else -> "بعد فقد الكرة، قيّم قربك من الكرة ومكان زملائك. إما تضغط فورًا إذا كان ذلك آمنًا، أو تعود لتغلق المساحة أمام المرمى."
    }
    Page("المدرب التكتيكي", "اختر موضوعًا لتحصل على توجيه تدريبي أولي يعمل دون إنترنت.") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("التمركز", "الضغط", "التحول").forEach { item ->
                Button(onClick = { topic = item }, elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (topic == item) Emerald else Color(0xFF17352F))) {
                    Text(item, color = SoftWhite)
                }
            }
        }
        InfoCard("توجيه المدرب: $topic", advice)
        InfoCard("قاعدة مهمة", "ارفع رأسك قبل الاستلام، افحص كتفك، ثم اختر القرار بناءً على المساحة والضغط وخيارات زملائك.")
        Text("هذه نسخة تدريبية أولية بإرشادات ثابتة، وليست اتصالًا مباشرًا بذكاء اصطناعي بعد.", color = Muted, fontSize = 11.sp)
    }
}

private data class MatchScenario(val title:String,val phase:String,val situation:String,val options:List<String>,val bestChoice:Int,val explanation:String)
@Composable
private fun PitchBoard(stage:Int) {
    Canvas(Modifier.fillMaxWidth().height(230.dp)) {
        val w=size.width; val h=size.height; val line=Color(0xFFB8D8C8).copy(alpha=.82f)
        drawRoundRect(Color(0xFF0B513B),cornerRadius=CornerRadius(22f))
        drawRoundRect(line,topLeft=Offset(9f,9f),size=androidx.compose.ui.geometry.Size(w-18f,h-18f),cornerRadius=CornerRadius(14f),style=Stroke(2f))
        drawLine(line,Offset(w/2f,9f),Offset(w/2f,h-9f),2f); drawCircle(line,h*.16f,Offset(w/2f,h/2f),style=Stroke(2f))
        drawRoundRect(line,topLeft=Offset(9f,h*.27f),size=androidx.compose.ui.geometry.Size(w*.16f,h*.46f),style=Stroke(2f))
        drawRoundRect(line,topLeft=Offset(w*.84f,h*.27f),size=androidx.compose.ui.geometry.Size(w*.15f-9f,h*.46f),style=Stroke(2f))
        val blue=Color(0xFFB8D9FF); val white=Color(0xFFF7F7F0)
        val home=listOf(Offset(.12f,.25f),Offset(.12f,.50f),Offset(.12f,.75f),Offset(.30f,.20f),Offset(.30f,.40f),Offset(.30f,.60f),Offset(.30f,.80f),Offset(.49f,.35f),Offset(.49f,.65f),Offset(.70f,.42f),Offset(.70f,.58f))
        val away=listOf(Offset(.88f,.25f),Offset(.88f,.50f),Offset(.88f,.75f),Offset(.70f,.20f),Offset(.70f,.40f),Offset(.70f,.60f),Offset(.70f,.80f),Offset(.52f,.35f),Offset(.52f,.65f),Offset(.34f,.42f),Offset(.34f,.58f))
        home.forEach{p->drawCircle(blue,7.5f,Offset(p.x*w,p.y*h))}; away.forEach{p->drawCircle(white,7.5f,Offset(p.x*w,p.y*h))}
        val ball=when(stage%6){0->Offset(.49f*w,.35f*h);1->Offset(.70f*w,.42f*h);2->Offset(.30f*w,.60f*h);3->Offset(.52f*w,.65f*h);4->Offset(.70f*w,.58f*h);else->Offset(.49f*w,.65f*h)}
        val target=when(stage%3){0->Offset(.70f*w,.42f*h);1->Offset(.88f*w,.5f*h);else->Offset(.30f*w,.4f*h)}
        drawLine(Gold.copy(alpha=.9f),ball,target,3f,pathEffect=androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(9f,7f)))
        drawCircle(Gold,5.5f,ball); drawCircle(Gold.copy(alpha=.55f),13f,target,style=Stroke(2f))
    }
}
@Composable
private fun MatchScreen(prefs: android.content.SharedPreferences) {
    val scenarios=listOf(
        MatchScenario("الخروج تحت الضغط","بناء اللعب","أنت لاعب وسط وتستلم أمام ضغط لاعبين. زميلك فتح زاوية خلف خط الضغط، والظهير متاح على الطرف.",listOf("أفحص كتفي وأمرر للاعب الحر لكسر خط الضغط","أحتفظ بالكرة وأنتظر حتى يقترب الخصم","ألعب كرة طويلة عشوائية دون رؤية الملعب"),0,"المسح البصري قبل الاستلام ثم التمرير للاعب الحر يكسر ضغط الخصم ويحافظ على التحكم في إيقاع اللعب."),
        MatchScenario("هجمة مرتدة","التحول الهجومي","استعدت الكرة، والجناح لديه مساحة أمامه بينما يتحرك مهاجم في العمق. لاعب الارتكاز قريب لتأمين الهجمة.",listOf("أندفع بالكرة وحدي إلى منطقة مزدحمة","أستغل المساحة بتمريرة أمام الجناح مع دعم خلف الكرة","أعيد الكرة للخلف دائمًا رغم وجود فرصة واضحة"),1,"التحول السريع مفيد عندما تكون المساحة واضحة، مع بقاء دعم وتأمين خلف الهجمة."),
        MatchScenario("حماية التقدم","التنظيم الدفاعي","فريقك متقدم بهدف. الخصم يهاجم بعدد كبير، والكرة على الطرف البعيد عنك. المساحة أمام قلبي الدفاع بدأت تتسع.",listOf("أتقدم للهجوم وأترك المساحة خلفي","أندفع نحو حامل الكرة وأترك لاعبًا حرًا في العمق","أحافظ على تماسك الخطوط وأغلق العمق قبل مطاردة الكرة"),2,"الأولوية لتقليل المساحات بين الخطوط وحماية العمق، ثم الضغط الجماعي عند ظهور فرصة مناسبة."),
        MatchScenario("اختيار لحظة الضغط","الضغط الجماعي","الخصم يمرر إلى ظهيره قرب الخط الجانبي. زميلك يغلق التمرير للداخل، وأنت قريب للمساندة.",listOf("أجري مباشرة نحوه دون زاوية أو تنسيق","أضغط بزاوية تحجب التمرير للداخل وأجبره ناحية الخط","أتراجع تمامًا وأترك له وقتًا ومساحة"),1,"الضغط الفعال يبدأ بإغلاق خيار. زاوية الاقتراب والتنسيق مع الزميل يحولان الخط الجانبي إلى مدافع إضافي."),
        MatchScenario("الدفاع عن المنطقة","الدفاع المنظم","الكرة على الطرف والخصم يستعد لإرسال عرضية. أنت مدافع، ومهاجم يتحرك خلف كتفك بينما زميلك يغطي القائم القريب.",listOf("أتابع الكرة فقط وأفقد رؤية المهاجم","أترك المنطقة وأطارد حامل الكرة بعيدًا عن التغطية","أراقب الكرة والمهاجم والمساحة خلفي وأحافظ على موقعي بينه وبين المرمى"),2,"المدافع يحتاج رؤية الكرة والخصم معًا وضبط موقعه لحماية المساحة الخطرة والتواصل مع زميله."),
        MatchScenario("خلق التفوق العددي","الهجوم المنظم","أنت جناح والظهير المنافس يراقبك. زميلك الظهير يتقدم من الخلف ولاعب الوسط يقترب لتكوين مثلث تمرير.",listOf("أقف ثابتًا بجانب الخط وأغلق المساحة على زميلي","أحاول مراوغة مدافعين دون دعم أو قراءة للموقف","أغيّر موقعي لفتح ممر للظهير أو أستلم بين الخطوط حسب رد فعل الخصم"),2,"تغيير الموقع والتنسيق مع الظهير ولاعب الوسط يصنع خيارات متعددة ويجبر الدفاع على اتخاذ قرار.")
    )
    var index by rememberSaveable{mutableIntStateOf(0)}; var choice by rememberSaveable{mutableIntStateOf(-1)}
    var score by rememberSaveable{mutableIntStateOf(0)}; var finished by rememberSaveable{mutableStateOf(false)}
    var matchesPlayed by rememberSaveable { mutableIntStateOf(prefs.getInt("matches_played", 0)) }
    var bestScore by rememberSaveable { mutableIntStateOf(prefs.getInt("match_best_score", 0)) }
    val scenario=scenarios[index]
    Page("محاكي المباريات","مواقف تكتيكية متتابعة: اقرأ المشهد، راقب الملعب، اختر قرارك، ثم شاهد تحليل المدرب.") {
        if(finished) {
            val summary=if(score>=5)"قراءة ممتازة للمواقف." else if(score>=3)"أداء جيد. راجع تفسير المواقف التي أخطأت فيها." else "ابدأ بمراجعة المسح البصري والمساحة والدعم."
            InfoCard("انتهت المباراة التدريبية","نتيجتك: $score من ${scenarios.size}\n$summary\n\nعدد المحاكاة المكتملة: $matchesPlayed\nأفضل نتيجة: $bestScore من ${scenarios.size}")
            MiniStat("$score/${scenarios.size}","قرارات مناسبة")
            Button(onClick={index=0;choice=-1;score=0;finished=false},modifier=Modifier.fillMaxWidth().shadow(7.dp,RoundedCornerShape(13.dp),ambientColor=Emerald.copy(alpha=0.24f),spotColor=Gold.copy(alpha=0.12f)),elevation=ButtonDefaults.buttonElevation(defaultElevation=7.dp,pressedElevation=1.dp),colors=ButtonDefaults.buttonColors(containerColor=Gold)){Text("إعادة المباراة التدريبية",color=Charcoal,fontWeight=FontWeight.Bold)}
        } else {
            Row(horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) {
                Text("الموقف ${index+1} من ${scenarios.size}",color=Gold,fontWeight=FontWeight.Bold); Text("النقاط: $score",color=SoftWhite,fontSize=12.sp)
            }
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                scenarios.indices.forEach{i->Card(modifier=Modifier.weight(1f).height(5.dp),colors=CardDefaults.cardColors(containerColor=if(i<=index)Gold else Panel),shape=RoundedCornerShape(8.dp)){}}
            }
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF17231F)),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text(scenario.phase.uppercase(),color=Gold,fontSize=10.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
                    Text(scenario.title,color=SoftWhite,fontSize=20.sp,fontWeight=FontWeight.Bold)
                    Text(scenario.situation,color=Color(0xFFD8E0DB),fontSize=13.sp,lineHeight=21.sp)
                }
            }
            PitchBoard(index); Text("اختر قرارك داخل الملعب",color=SoftWhite,fontWeight=FontWeight.Bold,fontSize=16.sp)
            scenario.options.forEachIndexed{i,option->
                Button(onClick={if(choice==-1)choice=i},modifier=Modifier.fillMaxWidth(),enabled=choice==-1,
                    elevation=ButtonDefaults.buttonElevation(defaultElevation=5.dp,pressedElevation=1.dp),colors=ButtonDefaults.buttonColors(containerColor=if(choice==i){if(i==scenario.bestChoice)Emerald else Color(0xFF8A4B36)}else Panel,disabledContainerColor=if(choice==i){if(i==scenario.bestChoice)Emerald else Color(0xFF8A4B36)}else Panel,disabledContentColor=SoftWhite),
                    shape=RoundedCornerShape(13.dp)){Text("${i+1}.  $option",color=SoftWhite,lineHeight=19.sp)}
            }
            if(choice>=0) {
                val correct=choice==scenario.bestChoice
                val feedback=scenario.explanation+if(correct)"\n\nأحسنت. هذا الاختيار يوازن بين المخاطرة والفائدة." else "\n\nالاختيار الأنسب: ${scenario.options[scenario.bestChoice]}"
                InfoCard(if(correct)"قرار مناسب ✓" else "راجع القرار",feedback)
                Button(onClick={if(correct)score+=1;if(index==scenarios.lastIndex){finished=true;matchesPlayed+=1;bestScore=maxOf(bestScore,score+(if(correct)1 else 0));prefs.edit().putInt("matches_played",matchesPlayed).putInt("match_best_score",bestScore).apply()} else{index+=1;choice=-1}},modifier=Modifier.fillMaxWidth(),elevation=ButtonDefaults.buttonElevation(defaultElevation=5.dp,pressedElevation=1.dp),colors=ButtonDefaults.buttonColors(containerColor=Gold),shape=RoundedCornerShape(13.dp)) {
                    Text(if(index==scenarios.lastIndex)"إنهاء المباراة وعرض النتيجة" else "الموقف التالي  →",color=Charcoal,fontWeight=FontWeight.Bold)
                }
            }
            Text("لا توجد حركة صحيحة بمعزل عن السياق؛ راعِ المساحة والضغط ودعم الزملاء وتوازن الفريق.",color=Muted,fontSize=11.sp,lineHeight=17.sp)
        }
    }
}

private data class PositionLesson(
    val code: String,
    val name: String,
    val line: String,
    val summary: String,
    val roles: List<String>,
    val skills: List<String>,
    val skillCue: String
)

private val allPositionLessons = listOf(
    PositionLesson("GK", "حارس المرمى", "حراسة المرمى", "يحمي المرمى، ينظم خط الدفاع، يقرأ التمريرات خلف الخط، ويبدأ بناء اللعب بقرار آمن.",
        listOf("حارس خط المرمى", "الحارس الليبرو", "حارس صانع اللعب"), listOf("وضعية الاستعداد والتصدي", "التحرك الجانبي وغلق الزاوية", "التمرير بالقدم تحت الضغط"), "ابدأ بوضعية متوازنة، راقب الكرة والقدم الداعمة للمسدد، وتحرك بخطوات قصيرة لغلق زاوية التسديد."),
    PositionLesson("CB", "قلب الدفاع", "الدفاع", "يحمي العمق، يراقب المهاجمين، ينسق التغطية مع شريكه، ويختار توقيت التقدم أو التراجع.",
        listOf("قلب دفاع المواجهة", "قلب الدفاع المغطي", "قلب الدفاع الممرر"), listOf("الدفاع واحد ضد واحد", "التغطية خلف الشريك", "التمرير القطري وكسر الخط"), "حافظ على مسافة تسمح لك برؤية الكرة والمهاجم معًا، ولا تندفع قبل تأمين المساحة خلفك."),
    PositionLesson("RB", "الظهير الأيمن", "الدفاع والطرف", "يحمي الطرف الأيمن، يساند الجناح، ويختار توقيت التقدم مع وجود تغطية خلفه.",
        listOf("الظهير المتداخل", "الظهير الجناح", "الظهير العكسي"), listOf("الدفاع ضد الجناح", "التداخل خلف الجناح", "العرضية والتمرير للخلف"), "راقب كتفك قبل استلام الكرة، ثم اختر بين التقدم على الخط أو الدخول للعمق بحسب مساحة الجناح."),
    PositionLesson("LB", "الظهير الأيسر", "الدفاع والطرف", "يحمي الطرف الأيسر، يوازن تقدم الظهير المقابل، ويدعم بناء اللعب والعرض الهجومي.",
        listOf("الظهير المتداخل", "الظهير الجناح", "الظهير العكسي"), listOf("الدفاع ضد الجناح", "التداخل خلف الجناح", "العرضية والتمرير للخلف"), "تحرك بزاوية تمنع الخصم من الوصول للعمق، واختر توقيت الزيادة الهجومية بعد تأمين التغطية."),
    PositionLesson("CDM", "الوسط الدفاعي (رقم 6)", "الوسط", "يحمي المساحة أمام قلبي الدفاع، يقطع خطوط التمرير، ويستلم من الخلف لبدء الهجمة.",
        listOf("الارتكاز الثابت", "قاطع الكرات", "الريجيستا صانع اللعب المتأخر"), listOf("اعتراض خط التمرير", "الاستلام بجسم مفتوح", "التمرير العمودي وكسر الضغط"), "امسح الملعب قبل الاستلام، افتح جسمك، وضع نفسك خلف الكرة لتمنع التمريرة إلى قلب الملعب."),
    PositionLesson("CM", "الوسط المحوري (رقم 8)", "الوسط", "يربط الدفاع بالهجوم، يدعم حامل الكرة، ويتحرك بين الصندوقين حسب مرحلة اللعب.",
        listOf("بوكس تو بوكس", "الوسط المنظم", "الميتسالا لاعب نصف المساحة"), listOf("الدوران تحت الضغط", "التمرير بلمسة والتحرك", "الانطلاق للصندوق"), "لا تقف على خط واحد مع زميلك؛ غيّر زاوية الاستلام ثم تحرك بعد التمرير لفتح خيار جديد."),
    PositionLesson("CAM", "الوسط الهجومي (رقم 10)", "الوسط والهجوم", "يستلم بين خطوط المنافس، يصنع الفرص، يربط الوسط بالمهاجمين، ويختار توقيت الاختراق.",
        listOf("صانع اللعب الحر", "رقم 10 المتقدم", "مهاجم الظل"), listOf("الاستلام بين الخطوط", "التمرير البيني", "الدوران والتسديد"), "تحرك بعيدًا عن ظل لاعب الارتكاز، استقبل بجسم مفتوح، ثم اختر التمريرة أو الدوران حسب ضغط المدافع."),
    PositionLesson("RW", "الجناح الأيمن", "الهجوم والطرف", "يوفر العرض، يواجه الظهير، يدخل للعمق أو يثبت على الخط، ويتعاون مع الظهير والمهاجم.",
        listOf("جناح الخط", "الجناح العكسي", "صانع اللعب من الطرف"), listOf("المراوغة واحد ضد واحد", "الخداع وتغيير الاتجاه", "القطع للداخل والتسديد"), "غيّر السرعة والاتجاه بعد جذب المدافع، وراقب حركة المهاجم قبل اختيار الاختراق أو التمرير للخلف."),
    PositionLesson("LW", "الجناح الأيسر", "الهجوم والطرف", "يهاجم المساحة خلف الظهير، يخلق مواقف واحد ضد واحد، ويوازن بين العرض والدخول للعمق.",
        listOf("جناح الخط", "الجناح العكسي", "صانع اللعب من الطرف"), listOf("المراوغة واحد ضد واحد", "الخداع وتغيير الاتجاه", "القطع للداخل والتمرير العرضي"), "ثبت المدافع بحركة أولى، ثم غيّر الاتجاه بسرعة مع إبقاء الكرة قريبة ورفع الرأس لرؤية زملائك."),
    PositionLesson("ST", "المهاجم الصريح", "الهجوم", "يهدد العمق، ينسق الضغط، يربط اللعب عند الحاجة، ويختار توقيت التحرك والإنهاء.",
        listOf("المهاجم رقم 9", "المهاجم الوهمي", "مهاجم الصندوق", "المهاجم الضاغط", "المهاجم الثاني"), listOf("التحرك خلف خط الدفاع", "الإنهاء من لمسة", "حماية الكرة واللعب بظهر المرمى"), "غيّر توقيت انطلاقك بدل الوقوف بجوار المدافع، وابدأ الحركة على كتفه الأعمى ثم أنهِ الهجمة بهدوء.")
)

@Composable
private fun PositionsScreen() {
    var selectedCode by rememberSaveable { mutableStateOf("CM") }
    var selectedRole by rememberSaveable { mutableStateOf("الوسط المنظم") }
    var selectedSkill by rememberSaveable { mutableStateOf("الدوران تحت الضغط") }
    val lesson = allPositionLessons.first { it.code == selectedCode }
    LaunchedEffect(selectedCode) {
        selectedRole = lesson.roles.first()
        selectedSkill = lesson.skills.first()
    }
    Page("أكاديمية المراكز العشرة", "اختَر أي مركز من حراسة المرمى حتى رأس الحربة، وشاهد تمركز اللاعب وحركته ومهاراته بهيئة لاعب بشري متحرك.") {
        Text("اختر مركز اللاعب", color = Gold, fontWeight = FontWeight.Black)
        allPositionLessons.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { item ->
                    Button(onClick = { selectedCode = item.code }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (selectedCode == item.code) Emerald else Color(0xFF17352F))) {
                        Text(item.name, color = SoftWhite, fontSize = 11.sp)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        InfoCard("${lesson.code} • ${lesson.name}", lesson.summary)
        Text("أدوار المركز", color = Gold, fontWeight = FontWeight.Bold)
        lesson.roles.forEach { item ->
            Button(onClick = { selectedRole = item }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (selectedRole == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        InfoCard("الدور المختار: $selectedRole", "شاهد اللاعب وهو يتحرك داخل الملعب، ثم لاحظ علاقته بالكرة والزملاء والمساحة.")
        HumanPlayerPitch(lesson.code, selectedSkill)
        Text("مهارات هذا المركز", color = Gold, fontWeight = FontWeight.Bold)
        lesson.skills.forEach { skill ->
            Button(onClick = { selectedSkill = skill }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (selectedSkill == skill) Emerald else Color(0xFF17352F))) {
                Text(skill, color = SoftWhite)
            }
        }
        InfoCard("تطبيق مرئي: $selectedSkill", lesson.skillCue)
        InfoCard("مؤشر المشاهدة", "أعد النظر إلى حركة اللاعب: أين بدأ؟ ما المساحة التي استهدفها؟ وكيف حافظ على التوازن مع زملائه؟")
    }
}

@Composable
private fun HumanPlayerPitch(positionCode: String, skill: String) {
    val transition = rememberInfiniteTransition(label = "human-player-motion")
    val phase by transition.animateFloat(initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200), repeatMode = RepeatMode.Reverse), label = "human-run-cycle")
    val kit = if (positionCode in listOf("GK", "CB", "RB", "LB", "CDM")) Color(0xFFFFD477) else Color(0xFF5AF2B5)
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2A25)), shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, kit.copy(alpha = .45f)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("HUMAN PLAYER MOTION", color = kit, fontSize = 9.sp, fontWeight = FontWeight.Black)
                Text("LIVE • LOOP", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Canvas(Modifier.fillMaxWidth().height(205.dp)) {
                val w = size.width
                val h = size.height
                val white = Color.White.copy(alpha = .55f)
                drawRoundRect(Color(0xFF126044), cornerRadius = CornerRadius(12.dp.toPx()))
                drawRoundRect(white, style = Stroke(1.5.dp.toPx()), cornerRadius = CornerRadius(12.dp.toPx()))
                drawLine(white, Offset(w / 2f, 0f), Offset(w / 2f, h), 1.2.dp.toPx())
                drawCircle(white, w * .12f, Offset(w / 2f, h / 2f), style = Stroke(1.2.dp.toPx()))
                drawRect(white, Offset(0f, h * .28f), Size(w * .15f, h * .44f), style = Stroke(1.2.dp.toPx()))
                drawRect(white, Offset(w * .85f, h * .28f), Size(w * .15f, h * .44f), style = Stroke(1.2.dp.toPx()))
                val scale = (w / 360f).coerceIn(.75f, 1.25f)
                fun human(p: Offset, jersey: Color, alpha: Float = 1f) {
                    val skin = Color(0xFFB97854).copy(alpha = alpha)
                    val dark = Color(0xFF17212A).copy(alpha = alpha)
                    drawCircle(skin, 5.2f * scale, Offset(p.x, p.y - 15f * scale))
                    drawCircle(Color(0xFF241B18).copy(alpha = alpha), 5.2f * scale, Offset(p.x, p.y - 17f * scale))
                    drawRoundRect(jersey.copy(alpha = alpha), Offset(p.x - 6f * scale, p.y - 9f * scale),
                        Size(12f * scale, 15f * scale), CornerRadius(4f * scale))
                    drawLine(skin, Offset(p.x - 5f * scale, p.y - 7f * scale), Offset(p.x - 10f * scale, p.y + 3f * scale), 3f * scale)
                    drawLine(skin, Offset(p.x + 5f * scale, p.y - 7f * scale), Offset(p.x + 10f * scale, p.y + 3f * scale), 3f * scale)
                    drawLine(dark, Offset(p.x - 3f * scale, p.y + 5f * scale), Offset(p.x - 5f * scale, p.y + 17f * scale), 3.5f * scale)
                    drawLine(dark, Offset(p.x + 3f * scale, p.y + 5f * scale), Offset(p.x + 5f * scale, p.y + 17f * scale), 3.5f * scale)
                    drawLine(Color.Black.copy(alpha = alpha), Offset(p.x - 5f * scale, p.y + 17f * scale), Offset(p.x - 10f * scale, p.y + 18f * scale), 3f * scale)
                    drawLine(Color.Black.copy(alpha = alpha), Offset(p.x + 5f * scale, p.y + 17f * scale), Offset(p.x + 10f * scale, p.y + 18f * scale), 3f * scale)
                }
                val home = Offset(w * (.38f + phase * .24f), h * (.53f - phase * .16f))
                val teammate = Offset(w * .62f, h * .34f)
                val opponent = Offset(w * .72f, h * .58f)
                human(teammate, Color(0xFF5AF2B5), .95f)
                human(opponent, Color(0xFFFF7184), .95f)
                human(Offset(w * .28f, h * .68f), Color(0xFFFFD477), .65f)
                human(home, kit, 1f)
                val ball = Offset(home.x + 15f * scale, home.y + 15f * scale)
                drawCircle(Color.White, 4.5f * scale, ball)
                drawCircle(Color(0xFF101820), 4.5f * scale, ball, style = Stroke(1.dp.toPx()))
                drawLine(Color(0xFFFFD477), Offset(home.x, home.y - 22f * scale), Offset(w * .73f, h * .28f), 2.dp.toPx())
            }
            Text("اللاعب البشري المتحرك يوضح: $skill", color = SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("حرّك اختيار المهارة أو الدور لمشاهدة التمثيل المرتبط بالمركز.", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun FootballIqScreen() {
    val questions = listOf(
        "ما أفضل عادة تساعدك على اتخاذ قرار أسرع قبل استلام الكرة؟" to listOf("أفحص الملعب قبل الاستلام", "أستلم ثم أبدأ التفكير", "أمرر دائمًا للأمام"),
        "عندما يغلق الخصم العمق، ما الخيار المنطقي؟" to listOf("أبحث عن زاوية تمرير آمنة", "أصر على التمرير العمودي", "أتوقف عن الحركة"),
        "بعد فقد الكرة، ما الذي تقيمه أولًا؟" to listOf("المسافة والدعم والمساحة", "الكرة فقط", "أندفع وحدي"),
        "كيف تساعد زميلك حامل الكرة؟" to listOf("أفتح زاوية تمرير أو أسحب المراقب", "أقف خلف مدافع", "أقترب دون توفير زاوية"),
        "متى يكون الضغط الفردي مناسبًا؟" to listOf("عندما يوجد دعم وتغطية ومسافة مناسبة", "في كل الحالات", "عندما أترك خلفي مساحة خطرة")
    )
    var index by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    Page("Football IQ", "اختبار من خمسة أسئلة لقراءة الملعب واتخاذ القرار.") {
        InfoCard("السؤال ${index + 1} من ${questions.size}", questions[index].first)
        questions[index].second.forEachIndexed { i, option ->
            Button(onClick = { answer = i }, modifier = Modifier.fillMaxWidth(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (answer == i) Emerald else Panel)) { Text(option, color = SoftWhite) }
        }
        if (answer >= 0) InfoCard("التفسير",
            if (answer == 0) "صحيح. اجمع المعلومات عن الكرة والمساحة والخصم والزملاء قبل القرار."
            else "راجع الموقف: القرار الأفضل يتغير حسب الضغط والمساحة والدعم، وليس قاعدة ثابتة.")
        Button(onClick = {
            if (answer == 0) score += 1
            if (index < questions.lastIndex) { index += 1; answer = -1 }
            else { index = 0; answer = -1 }
        }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
            Text(if (index == questions.lastIndex) "إنهاء وإعادة الاختبار" else "السؤال التالي")
        }
        Text("الإجابات الصحيحة المسجلة: $score", color = Gold, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SkillsScreen(onComplete: () -> Unit) {
    var selectedCode by rememberSaveable { mutableStateOf("ST") }
    var selectedSkill by rememberSaveable { mutableStateOf("التحرك خلف خط الدفاع") }
    var started by rememberSaveable { mutableStateOf(false) }
    val lesson = allPositionLessons.first { it.code == selectedCode }
    LaunchedEffect(selectedCode) {
        selectedSkill = lesson.skills.first()
        started = false
    }
    Page("أكاديمية المهارات حسب المركز", "كل مركز له مهاراته الفنية والتكتيكية. اختر مركزك وشاهد لاعبًا بشريًا متحركًا يوضح الفكرة.") {
        allPositionLessons.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { item ->
                    Button(onClick = { selectedCode = item.code }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (selectedCode == item.code) Emerald else Color(0xFF17352F))) {
                        Text(item.name, color = SoftWhite, fontSize = 10.sp)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        InfoCard("المركز: ${lesson.name}", "اختر مهارة واحدة وراقب الحركة قبل التطبيق العملي.")
        lesson.skills.forEach { skill ->
            Button(onClick = { selectedSkill = skill; started = false }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (selectedSkill == skill) Emerald else Panel)) {
                Text(skill, color = SoftWhite)
            }
        }
        HumanPlayerPitch(lesson.code, selectedSkill)
        InfoCard("مفتاح تنفيذ $selectedSkill", lesson.skillCue)
        Button(onClick = { if (!started) started = true else { onComplete(); started = false } },
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
            Text(if (started) "تسجيل إكمال التحدي" else "ابدأ التحدي")
        }
        if (started) Text("شاهد الحركة أولًا، ثم نفذها بهدوء في مساحة آمنة مناسبة، وبعدها سجّل إكمال التحدي.", color = Gold, lineHeight = 22.sp)
    }
}

@Composable
private fun EvaluationScreen(prefs: android.content.SharedPreferences) {
    var passing by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_passing", 5f)) }
    var awareness by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_awareness", 5f)) }
    var defending by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_defending", 5f)) }
    var control by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_control", 5f)) }
    val average = (passing + awareness + defending + control) / 4f
    Page("التقييم والتطور", "قيّم نفسك بصدق من 1 إلى 10. هذا تقييم ذاتي أولي وليس حكمًا نهائيًا على مستواك.") {
        RatingSlider("التمرير", passing) { passing = it }
        RatingSlider("الوعي والمسح البصري", awareness) { awareness = it }
        RatingSlider("الدفاع والتمركز", defending) { defending = it }
        RatingSlider("التحكم واللمسة الأولى", control) { control = it }
        InfoCard("متوسط التقييم", String.format("%.1f / 10", (passing + awareness + defending + control) / 4f))
        Button(onClick = {
            prefs.edit().putFloat("rating_passing", passing).putFloat("rating_awareness", awareness)
                .putFloat("rating_defending", defending).putFloat("rating_control", control).apply()
        }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
            Text("حفظ التقييم")
        }
        InfoCard("خطوة التطوير", if (average < 5f) "اختر مهارة واحدة وركز على أساسياتها بهدوء." else "حافظ على نقاط قوتك، واختر جانبًا واحدًا لتحسينه في التدريب القادم.")
    }
}

@Composable
private fun RatingSlider(label: String, value: Float, onValue: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = SoftWhite, fontWeight = FontWeight.Bold)
            Text(value.toInt().toString() + "/10", color = Gold)
        }
        Slider(value = value, onValueChange = onValue, valueRange = 1f..10f, steps = 8)
    }
}

@Composable
private fun LibraryScreen() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    val lessons = listOf(
        Triple("المسح البصري", "افحص كتفك قبل وصول الكرة، وحدد مكان الخصم والزميل والمساحة. افتح جسمك لتسهيل القرار التالي.", "أنت تستلم والخصم يقترب من ظهرك. ما التصرف الأفضل؟"),
        Triple("اللمسة الأولى", "وجّه اللمسة الأولى إلى المساحة التي تريد اللعب فيها، بعيدًا عن ضغط الخصم قدر الإمكان.", "تصل إليك الكرة والخصم يغلق جهة واحدة. أين توجه لمستك؟"),
        Triple("التغطية الدفاعية", "راقب الكرة والمساحة خلف زميلك، وحافظ على زاوية تسمح لك بالتدخل أو قطع التمريرة.", "زميلك خرج لمواجهة حامل الكرة. ما مسؤوليتك؟"),
        Triple("التحول بعد فقد الكرة", "قيّم قربك من الكرة ودعم زملائك: ضغط منظم إذا كان مناسبًا أو عودة لحماية المساحة.", "فقد فريقك الكرة وأنت قريب من حاملها. ماذا تفعل؟"),
        Triple("التحرك بدون كرة", "غيّر زاوية تحركك لفتح خط تمرير أو سحب مراقب، مع تجنب التزاحم مع زملائك.", "زميلك يملك الكرة ولا يوجد خط تمرير واضح. كيف تساعده؟")
    )
    val options = listOf(
        listOf("أفحص كتفي وأحدد الخيار قبل الاستلام", "أنتظر وصول الكرة ثم أبدأ النظر", "أستلم وظهري للملعب"),
        listOf("أوجهها بعيدًا عن الضغط نحو المساحة", "أوقفها في مكاني دائمًا", "أدفعها نحو الخصم"),
        listOf("أغطي المساحة خلفه وأراقب الكرة", "أترك مكاني وأطارد الكرة", "أراقب الكرة فقط"),
        listOf("أقيّم إمكانية الضغط أو أعود لحماية المساحة", "أندفع وحدي دون دعم", "أتوقف عن الحركة"),
        listOf("أفتح زاوية تمرير أو أسحب المراقب", "أقف خلف مدافع", "أقترب من زميل يحمل الكرة دون زاوية")
    )
    Page("مكتبة التعلم", "كل موضوع يربط الشرح النظري بمشهد تطبيقي واختبار مع تفسير فوري.") {
        lessons.forEachIndexed { i, item ->
            Button(onClick = { selected = i; answer = -1 }, modifier = Modifier.fillMaxWidth(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected == i) Emerald else Color(0xFF17352F))) {
                Text(item.first, color = SoftWhite)
            }
        }
        InfoCard("1. الشرح النظري: ${lessons[selected].first}", lessons[selected].second)
        InfoCard("2. المشهد التطبيقي", lessons[selected].third)
        InfoCard("3. اختر قرارك", "فكر في الكرة والمساحة والخصم والزملاء قبل اختيار الإجابة.")
        options[selected].forEachIndexed { i, option ->
            Button(onClick = { answer = i }, modifier = Modifier.fillMaxWidth(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (answer == i) Emerald else Panel)) {
                Text(option, color = SoftWhite)
            }
        }
        if (answer >= 0) InfoCard("4. التقييم والتفسير",
            if (answer == 0) "إجابة مناسبة. طبّق المبدأ في التدريب وراقب كيف يؤثر على خيارك التالي."
            else "راجع الفكرة النظرية: اجمع معلومات عن المساحة والضغط والدعم، ثم اختر القرار الذي يحافظ على توازن اللعب.")
    }
}

@Composable
private fun ManagerScreen(prefs: android.content.SharedPreferences, goal: String, position: String) {
    var focus by rememberSaveable { mutableStateOf(prefs.getString("manager_focus", goal) ?: goal) }
    var sessions by rememberSaveable { mutableIntStateOf(prefs.getInt("manager_sessions", 3)) }
    var saved by rememberSaveable { mutableStateOf(false) }
    Page("المدير الفني الشخصي", "مساعد تخطيط تدريبي أولي يعمل داخل التطبيق. راعِ الراحة والدراسة، ولا تنفذ تدريبًا يسبب ألمًا أو إجهادًا.") {
        InfoCard("ملف اللاعب", "المركز الأساسي: $position\nهدفك الحالي: $goal\nاختر محورًا تدريبيًا مناسبًا لهذا الأسبوع.")
        Text("محور التطوير", color = Gold, fontWeight = FontWeight.Bold)
        listOf("التمرير واتخاذ القرار", "الوعي والمسح البصري", "التمركز الدفاعي", "التحكم واللمسة الأولى", "التحرك بدون كرة").forEach { item ->
            Button(onClick = { focus = item; saved = false }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = if (focus == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        Text("عدد الجلسات الخفيفة المقترحة أسبوعيًا: $sessions", color = SoftWhite, fontWeight = FontWeight.Bold)
        Slider(value = sessions.toFloat(), onValueChange = { sessions = it.toInt().coerceIn(1, 5); saved = false }, valueRange = 1f..5f, steps = 3)
        InfoCard("خطة مقترحة", "• جلستان قصيرتان للتدريب على $focus\n• جلسة مشاهدة وتحليل موقف\n• مراجعة ما تعلمته وتسجيل ملاحظة\n• اترك وقتًا كافيًا للراحة والاستشفاء")
        Button(onClick = {
            prefs.edit().putString("manager_focus", focus).putInt("manager_sessions", sessions).apply()
            saved = true
        }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("حفظ واعتماد خطة الأسبوع") }
        if (saved) Text("تم حفظ خطة الأسبوع على جهازك.", color = Gold)
        Text("تنبيه: هذه توصيات تدريبية عامة وليست تحليلًا آليًا لأدائك أو بديلًا عن مدربك.", color = Muted, fontSize = 11.sp)
    }
}


@Composable
private fun ReportsScreen(
    prefs: android.content.SharedPreferences, name: String, position: String,
    secondary: String, foot: String, challenges: Int
) {
    val context = LocalContext.current
    var passing by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_passing", 5f)) }
    var awareness by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_awareness", 5f)) }
    var defending by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_defending", 5f)) }
    var control by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_control", 5f)) }
    val average = (passing + awareness + defending + control) / 4f
    val report = "ELITE PATH | تقرير اللاعب\nالاسم: ${name.ifBlank { "غير مسجل" }}\nالمركز الأساسي: $position\nالمراكز الثانوية: ${secondary.replace("|", "، ").ifBlank { "غير محددة" }}\nالقدم المفضلة: $foot\nالتمرير: ${passing.toInt()}/10\nالوعي بالملعب: ${awareness.toInt()}/10\nالدفاع والتمركز: ${defending.toInt()}/10\nالتحكم: ${control.toInt()}/10\nالمتوسط: ${String.format("%.1f", average)}/10\nالتحديات المكتملة: $challenges"
    Page("التقارير الاحترافية", "ملف أداء موحد مبني على بيانات اللاعب والتقييمات المحفوظة.") {
        InfoCard("بيانات اللاعب", "الاسم: ${name.ifBlank { "غير مسجل" }}\nالمركز: $position\nالقدم: $foot\nالتحديات المكتملة: $challenges")
        RatingSlider("التمرير", passing) { passing = it }
        RatingSlider("الوعي بالملعب", awareness) { awareness = it }
        RatingSlider("الدفاع والتمركز", defending) { defending = it }
        RatingSlider("التحكم", control) { control = it }
        InfoCard("المتوسط العام", String.format("%.1f / 10", average))
        InfoCard("أولوية التطوير", when {
            passing <= awareness && passing <= defending && passing <= control -> "التمرير واتخاذ القرار"
            awareness <= defending && awareness <= control -> "الوعي والمسح البصري"
            defending <= control -> "الدفاع والتمركز"
            else -> "التحكم واللمسة الأولى"
        })
        Button(onClick = {
            prefs.edit().putFloat("rating_passing", passing).putFloat("rating_awareness", awareness)
                .putFloat("rating_defending", defending).putFloat("rating_control", control).apply()
        }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("حفظ التقييمات") }
        Button(onClick = {
            val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, report)
            context.startActivity(Intent.createChooser(intent, "مشاركة تقرير ELITE PATH"))
        }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Panel)) { Text("مشاركة التقرير النصي", color = Gold) }
        Button(onClick = {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val paint = Paint().apply { textSize = 15f; color = android.graphics.Color.BLACK; isAntiAlias = true }
            var y = 60f
            report.lines().forEach { line ->
                if (y < 800f) { page.canvas.drawText(line.take(85), 40f, y, paint); y += 30f }
            }
            pdf.finishPage(page)
            val file = File(context.getExternalFilesDir(null), "ELITE-PATH-Player-Report.pdf")
            FileOutputStream(file).use { pdf.writeTo(it) }
            pdf.close()
            val uri = FileProvider.getUriForFile(context, context.packageName + ".provider", file)
            val send = Intent(Intent.ACTION_SEND).setType("application/pdf")
                .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(Intent.createChooser(send, "حفظ أو مشاركة تقرير PDF"))
        }, modifier = Modifier.fillMaxWidth(), elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("إنشاء PDF ومشاركته") }
        Text("التقييمات ذاتية وليست قياسات أداء آلية أو تقرير كشف رسمي.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun PitchScreen() {
    var selected by rememberSaveable { mutableStateOf("حامل الكرة") }
    var target by rememberSaveable { mutableStateOf("المساحة بين الخطوط") }
    var action by rememberSaveable { mutableStateOf("تحرك لفتح زاوية تمرير") }
    val players = listOf("حامل الكرة", "زميل داعم", "جناح", "لاعب ارتكاز", "قلب دفاع")
    val targets = listOf("المساحة بين الخطوط", "الطرف الأيمن", "الطرف الأيسر", "المساحة خلف الدفاع", "المساحة خلف الكرة")
    val actions = listOf("تحرك لفتح زاوية تمرير", "تحرك لسحب المدافع", "غطِّ المساحة خلف زميلك", "تقدم لاستلام الكرة")
    Page("الملعب التكتيكي", "ابنِ تصورك للموقف: اختر اللاعب والمساحة والحركة، وشاهدها على مخطط الملعب.") {
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1D25)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().shadow(17.dp, RoundedCornerShape(24.dp), ambientColor = NeonMint.copy(alpha = .16f)), border = BorderStroke(1.dp, NeonMint.copy(alpha = .32f))) {
            Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("LIVE TACTICAL BOARD", color = NeonMint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                    Text("2D FIELD MODEL", color = Gold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                TacticalPlanBoard(selected, target, action)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    PitchLegendItem(Color(0xFF5AF2B5), "فريقك")
                    PitchLegendItem(Color(0xFFFF7184), "منافس")
                    PitchLegendItem(Color(0xFFFFD477), "مسار الحركة")
                }
            }
        }
        Text("01  /  اختر اللاعب", color = Gold, fontWeight = FontWeight.Black, fontSize = 14.sp)
        players.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { item ->
                    Button(onClick = { selected = item }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected == item) Color(0xFF1D6654) else Color(0xFF15242E)), border = BorderStroke(1.dp, if (selected == item) NeonMint.copy(alpha = .55f) else Color(0xFF34434A))) {
                        Text(item, color = SoftWhite, fontSize = 11.sp)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text("02  /  حدد المساحة", color = Gold, fontWeight = FontWeight.Black, fontSize = 14.sp)
        targets.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { item ->
                    Button(onClick = { target = item }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = if (target == item) Color(0xFF244D69) else Color(0xFF15242E)), border = BorderStroke(1.dp, if (target == item) Color(0xFF62BFFF) else Color(0xFF34434A))) {
                        Text(item, color = SoftWhite, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text("03  /  اختر الحركة", color = Gold, fontWeight = FontWeight.Black, fontSize = 14.sp)
        actions.forEach { item ->
            Button(onClick = { action = item }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = if (action == item) Color(0xFF5B4725) else Color(0xFF15242E)), border = BorderStroke(1.dp, if (action == item) Gold.copy(alpha = .55f) else Color(0xFF34434A))) {
                Text(item, color = SoftWhite, fontSize = 11.sp)
            }
        }
        InfoCard("قراءة الموقف", "$selected: $action نحو $target. راقب هل الحركة تفتح خط تمرير أو تخلق تفوقًا، وهل تترك مساحة تحتاج إلى تغطية.")
        InfoCard("مبدأ تكتيكي", "الحركة الجيدة لا تُقاس بالركض فقط؛ قيمتها في توقيتها، والزاوية التي تصنعها، وتأثيرها على توازن الفريق.")
    }
}

@Composable
private fun TacticalPlanBoard(selected: String, target: String, action: String) {
    val accent = Color(0xFF5AF2B5)
    val targetX = when (target) {
        "الطرف الأيمن" -> .82f
        "الطرف الأيسر" -> .18f
        "المساحة خلف الدفاع" -> .72f
        "المساحة خلف الكرة" -> .32f
        else -> .57f
    }
    val targetY = when (target) {
        "المساحة خلف الدفاع" -> .22f
        "المساحة خلف الكرة" -> .76f
        "الطرف الأيمن" -> .52f
        "الطرف الأيسر" -> .48f
        else -> .43f
    }
    val playerX = when (selected) {
        "جناح" -> .72f
        "لاعب ارتكاز" -> .43f
        "قلب دفاع" -> .24f
        "زميل داعم" -> .57f
        else -> .49f
    }
    Box(Modifier.fillMaxWidth().height(218.dp).clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(Color(0xFF0C6248), Color(0xFF0B493F), Color(0xFF07342F))))) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height
            val line = Color.White.copy(alpha = .62f)
            drawRoundRect(line, style = Stroke(width = 1.5.dp.toPx()), cornerRadius = CornerRadius(10.dp.toPx()))
            drawLine(line, Offset(w/2f, 0f), Offset(w/2f, h), 1.2.dp.toPx())
            drawCircle(line, h*.17f, Offset(w/2f,h/2f), style = Stroke(width = 1.2.dp.toPx()))
            drawRect(line, Offset(0f,h*.27f), androidx.compose.ui.geometry.Size(w*.16f,h*.46f), style = Stroke(width = 1.2.dp.toPx()))
            drawRect(line, Offset(w*.84f,h*.27f), androidx.compose.ui.geometry.Size(w*.16f,h*.46f), style = Stroke(width = 1.2.dp.toPx()))
            val start = Offset(w*playerX,h*.57f)
            val end = Offset(w*targetX,h*targetY)
            drawCircle(Color(0xFFFFD477).copy(alpha=.13f), 24.dp.toPx(), end)
            drawCircle(Color(0xFFFFD477), 12.dp.toPx(), end, style=Stroke(width=2.dp.toPx()))
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(start.x,start.y)
                cubicTo(start.x+w*.12f,start.y-h*.24f,end.x-w*.12f,end.y+h*.16f,end.x,end.y)
            }
            drawPath(path, Color(0xFFFFD477), style=Stroke(width=3.dp.toPx(), pathEffect=androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f,7f))))
            listOf(Offset(w*.23f,h*.34f),Offset(w*.32f,h*.70f),Offset(w*.68f,h*.30f),Offset(w*.77f,h*.69f)).forEach { drawCircle(accent,8.dp.toPx(),it) }
            listOf(Offset(w*.41f,h*.25f),Offset(w*.59f,h*.74f),Offset(w*.81f,h*.48f)).forEach { drawCircle(Color(0xFFFF7184),8.dp.toPx(),it) }
            drawCircle(accent.copy(alpha=.20f),21.dp.toPx(),start)
            drawCircle(accent,10.dp.toPx(),start)
        }
        Text("PLAYER  /  $selected", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
        Text("TARGET ZONE", color = Gold, fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.BottomEnd).padding(11.dp))
    }
}

@Composable
private fun PitchLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(7.dp).background(color, RoundedCornerShape(50)))
        Text(label, color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun GoalsScreen(goal: String, onGoal: (String) -> Unit, challenges: Int) {
    Page("الأهداف والإنجازات", "حدد هدفًا واضحًا وراقب ما أنجزته داخل الأكاديمية.") {
        OutlinedTextField(value = goal, onValueChange = onGoal, label = { Text("هدفك التطويري الحالي") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        InfoCard("التحديات المكتملة", "$challenges تحديًا")
        InfoCard("طريقة صياغة هدف جيد", "اجعل الهدف محددًا ويمكن ملاحظته، مثل: فحص الكتف قبل الاستلام، أو تحسين دقة التمرير القصير.")
        InfoCard("قاعدة الاستمرارية", "اختر هدفًا واحدًا في كل مرة، وراجع تقدمك أسبوعيًا، مع إعطاء الراحة حقها.")
    }
}

@Composable
private fun AcademyGuideBubble(section: AcademyScreen, prefs: android.content.SharedPreferences, reopenToken: Int) {
    var visible by rememberSaveable(section.name) { mutableStateOf(false) }
    var lastHandledReopenToken by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(section.name, reopenToken) {
        val key = "section_guide_seen_${section.name}"
        if (reopenToken > lastHandledReopenToken) {
            visible = section != AcademyScreen.HOME
            lastHandledReopenToken = reopenToken
        } else if (section != AcademyScreen.HOME && !prefs.getBoolean(key, false)) {
            visible = true
            prefs.edit().putBoolean(key, true).apply()
        } else {
            visible = false
        }
    }
    val guide = when (section) {
        AcademyScreen.HOME -> "من هنا تبدأ رحلتك. اختر أي مسار لتطوير مهاراتك وفهمك التكتيكي."
        AcademyScreen.PROFILE -> "سجّل مركزك الأساسي والمراكز الإضافية والقدم المفضلة."
        AcademyScreen.PLAN -> "تابع مهامك اليومية وعلّم على المهمة بعد تنفيذها."
        AcademyScreen.COACH -> "شاهد الموقف التكتيكي، ثم راجع الفكرة والحل."
        AcademyScreen.MATCH -> "تدرّب على قراءة سيناريوهات المباراة واتخاذ القرار."
        AcademyScreen.POSITIONS -> "اكتشف مسؤوليات المراكز وأدوارها في مراحل اللعب."
        AcademyScreen.IQ -> "راقب المساحات والضغط والتمركز لفهم الموقف."
        AcademyScreen.SKILLS -> "راجع تحديات المهارات وتابع إنجازاتك."
        AcademyScreen.EVALUATION -> "راجع مؤشرات تقييمك وحدد جوانب التطوير."
        AcademyScreen.LIBRARY -> "ابدأ بقراءة الفكرة، ثم طبّقها على مواقف اللعب وراجع التفسير."
        AcademyScreen.MANAGER -> "نظّم هدفك ومسار تطويرك وأولوياتك."
        AcademyScreen.REPORTS -> "راجع بياناتك وتقاريرك القابلة للمشاركة."
        AcademyScreen.PITCH -> "شاهد المساحات وخطوط التمرير والتحركات."
        AcademyScreen.GOALS -> "حدد هدفًا واضحًا وتابع إنجازاتك."
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn(tween(220)) + androidx.compose.animation.slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(320)),
        exit = androidx.compose.animation.fadeOut(tween(160))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF193D3A), Color(0xFF101C2A))), RoundedCornerShape(18.dp))
                .clickable { visible = false }
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("دليل القسم  /  ${section.title}", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                Text(guide, color = SoftWhite, fontSize = 11.sp, lineHeight = 17.sp)
                Text("يمكنك فتح الدليل مرة أخرى من زر «دليل القسم» أعلى الشاشة.", color = NeonMint, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Text("⚽", color = Gold, fontSize = 26.sp)
        }
    }
}
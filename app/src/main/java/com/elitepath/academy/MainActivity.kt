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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Charcoal = Color(0xFF101216)
private val Panel = Color(0xFF222831)
private val Emerald = Color(0xFF087F5B)
private val Gold = Color(0xFFD6AD55)
private val SoftWhite = Color(0xFFFFFFFF)
private val Muted = Color(0xFFAAB2BD)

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
    GOALS("الأهداف والإنجازات")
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
    var screenName by rememberSaveable { mutableStateOf(AcademyScreen.HOME.name) }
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

    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("ELITE PATH", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("أكاديمية تطوير اللاعب", color = Muted, fontSize = 11.sp)
                }
                if (screen != AcademyScreen.HOME) {
                    Button(
                        onClick = { screenName = AcademyScreen.HOME.name },
                        colors = ButtonDefaults.buttonColors(containerColor = Panel)
                    ) { Text("الرئيسية", color = Gold) }
                }
            }

            when (screen) {
                AcademyScreen.HOME -> HomeScreen(playerName, playerPosition) { screenName = it.name }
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
                AcademyScreen.MATCH -> MatchScreen()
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
        }
    }
}

@Composable
private fun HomeScreen(name: String, position: String, open: (AcademyScreen) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(if (name.isBlank()) "أهلاً بك في طريق التطور" else "أهلاً يا $name", color = SoftWhite, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("مركزك الحالي: $position", color = Muted, fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("مسارك يبدأ بخطوة", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(7.dp))
                Text("تعلّم، اتخذ قرارات أفضل، قيّم أداءك، وسجّل تطورك باستمرار. اختر قسمًا للبدء.", color = SoftWhite, lineHeight = 23.sp)
            }
        }
        Text("أقسام الأكاديمية", color = SoftWhite, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        AppCard("ملف اللاعب", "بياناتك ومركزك وأهدافك", "افتح الملف") { open(AcademyScreen.PROFILE) }
        AppCard("برنامج اليوم", "مهام متوازنة تراعي الدراسة والراحة", "ابدأ خطة اليوم") { open(AcademyScreen.PLAN) }
        AppCard("المدرب التكتيكي", "افهم المواقف واختر القرار الأنسب", "افتح المدرب") { open(AcademyScreen.COACH) }
        AppCard("محاكي المباريات", "اتخذ قرارات داخل مواقف من الملعب", "ابدأ المحاكاة") { open(AcademyScreen.MATCH) }
        AppCard("مدرسة المراكز", "تعلّم مسؤوليات الوسط والدفاع والهجوم", "اكتشف المراكز") { open(AcademyScreen.POSITIONS) }
        AppCard("Football IQ", "اختبر قراءتك للملعب وسرعة القرار", "ابدأ الاختبار") { open(AcademyScreen.IQ) }
        AppCard("تحديات المهارات", "تحديات فنية قصيرة مع هدف واضح", "شاهد التحديات") { open(AcademyScreen.SKILLS) }
        AppCard("التقييم والتطور", "قيّم جوانب لعبك وحدد ما تحتاج تطويره", "قيّم مستواك") { open(AcademyScreen.EVALUATION) }
        AppCard("مكتبة التعلم", "دروس مختصرة في التكتيك والمراكز والمهارات", "افتح المكتبة") { open(AcademyScreen.LIBRARY) }
        AppCard("المدير الفني الشخصي", "خطة أسبوعية وأهداف ومتابعة التطور", "افتح المدير الفني") { open(AcademyScreen.MANAGER) }
        AppCard("التقارير الاحترافية", "ملخص الأداء ومؤشرات التطور وتصدير PDF", "اعرض تقريري") { open(AcademyScreen.REPORTS) }
        AppCard("الملعب التكتيكي", "خطط للحركة والتمركز ومسارات التمرير", "افتح الملعب") { open(AcademyScreen.PITCH) }
        AppCard("الأهداف والإنجازات", "تابع هدفك وعدد التحديات المكتملة", "تابع التقدم") { open(AcademyScreen.GOALS) }
        Text("ELITE PATH — تعلّم • طبّق • قيّم • تطوّر", color = Muted, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun AppCard(title: String, description: String, action: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(description, color = Color(0xFFD0D8D2), fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(8.dp))
                Text(action, color = Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text("‹", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Page(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
        content()
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text(body, color = SoftWhite, lineHeight = 23.sp, fontSize = 14.sp)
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
            Button(onClick = { onPosition(role) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (position == role) Emerald else Panel)) {
                Text(role, color = SoftWhite)
            }
        }
        Text("المراكز الثانوية — يمكنك اختيار أكثر من مركز", color = Gold, fontWeight = FontWeight.Bold)
        available.filter { it != position }.forEach { role ->
            val active = selected.contains(role)
            Button(onClick = {
                val updated = if (active) selected - role else selected + role
                onSecondaryPositions(updated.joinToString("|"))
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (active) Emerald else Panel)) {
                Text((if (active) "✓ " else "") + role, color = SoftWhite)
            }
        }
        Text("القدم المفضلة", color = Gold, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("اليمنى", "اليسرى", "كلتاهما").forEach { foot ->
                Button(onClick = { onPreferredFoot(foot) }, colors = ButtonDefaults.buttonColors(containerColor = if (preferredFoot == foot) Emerald else Panel)) {
                    Text(foot, color = SoftWhite)
                }
            }
        }
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("حفظ بياناتي") }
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
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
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
                Button(onClick = { topic = item }, colors = ButtonDefaults.buttonColors(containerColor = if (topic == item) Emerald else Panel)) {
                    Text(item, color = SoftWhite)
                }
            }
        }
        InfoCard("توجيه المدرب: $topic", advice)
        InfoCard("قاعدة مهمة", "ارفع رأسك قبل الاستلام، افحص كتفك، ثم اختر القرار بناءً على المساحة والضغط وخيارات زملائك.")
        Text("هذه نسخة تدريبية أولية بإرشادات ثابتة، وليست اتصالًا مباشرًا بذكاء اصطناعي بعد.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun MatchScreen() {
    val scenes = listOf(
        Triple("بناء اللعب", "تستلم الكرة في الوسط والخصم يضغط من الأمام. زميل بين الخطوط وآخر متاح خلفك.", listOf("أفحص الملعب وأمرر للزميل الحر", "أحتفظ بالكرة رغم إغلاق المساحة", "أعيد اللعب للخلف إذا كان الأمام مغلقًا")),
        Triple("التحول الهجومي", "استعدت الكرة وهناك مساحة على الطرف وزميل يتحرك في العمق.", listOf("أستغل المساحة إذا كان المسار واضحًا", "أمرر عشوائيًا للأمام", "أؤخر اللعب وأبحث عن دعم")),
        Triple("حماية التقدم", "فريقك متقدم والخصم يرفع الضغط ويترك مساحات خلفه.", listOf("أحافظ على الاستحواذ والتوازن", "أرسل كل اللاعبين للأمام", "أترك المساحة أمام الدفاع"))
    )
    var index by rememberSaveable { mutableIntStateOf(0) }
    var choice by rememberSaveable { mutableStateOf("") }
    val scene = scenes[index]
    val good = choice.startsWith("أفحص") || choice.startsWith("أعيد") || choice.startsWith("أستغل") || choice.startsWith("أؤخر") || choice.startsWith("أحافظ")
    Page("محاكي المباريات", "ثلاثة مواقف لاتخاذ القرار. اقرأ السياق قبل اختيار الحل.") {
        InfoCard("الموقف ${index + 1}: ${scene.first}", scene.second)
        scene.third.forEach { option ->
            Button(onClick = { choice = option }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (choice == option) Emerald else Panel)) { Text(option, color = SoftWhite) }
        }
        if (choice.isNotBlank()) InfoCard(if (good) "تحليل القرار" else "راجع القرار",
            if (good) "اختيار معقول بشرط فحص الملعب والتأكد من وجود دعم وزاوية آمنة. راقب توازن الفريق بعد التنفيذ."
            else "قد يزيد هذا الاختيار المخاطرة أو يترك مساحة للخصم. قارن بين الخيارات حسب الضغط والمساحة والدعم.")
        Button(onClick = { index = (index + 1) % scenes.size; choice = "" }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text(if (index == scenes.lastIndex) "إعادة المحاكاة" else "الموقف التالي") }
    }
}

@Composable
private fun PositionsScreen() {
    val roles = listOf("حارس مرمى", "قلب دفاع أيمن", "قلب دفاع أيسر", "ظهير أيمن", "ظهير أيسر", "وسط دفاعي", "وسط مركزي", "وسط أيمن", "وسط أيسر", "وسط هجومي", "جناح أيمن", "جناح أيسر", "مهاجم")
    var role by rememberSaveable { mutableStateOf("وسط مركزي") }
    var answer by rememberSaveable { mutableStateOf("") }
    val details = when {
        role.contains("حارس") -> "اختيار الموقع، التواصل مع خط الدفاع، قراءة التمريرات خلف الدفاع، وبناء اللعب بقرار آمن."
        role.contains("قلب دفاع") -> "حماية العمق، متابعة تحركات المهاجمين، التغطية المتبادلة، وضبط توقيت التقدم."
        role.contains("ظهير") -> "حماية الطرف، مساندة الجناح، اختيار توقيت التقدم، والتأكد من وجود تغطية خلفك."
        role.contains("وسط") -> "المسح البصري، فتح زوايا التمرير، ربط الخطوط، والتحكم في المساحة والإيقاع."
        role.contains("جناح") -> "توفير العرض أو الدخول للعمق، قراءة المساحة خلف الظهير، وتنسيق التحرك مع الظهير والمهاجم."
        else -> "التحرك على خط الدفاع، ربط اللعب، خلق مساحة للزملاء، واختيار توقيت الضغط والتحرك داخل المنطقة."
    }
    Page("مدرسة المراكز", "منهج متعدد المراكز يشمل الجهتين اليمنى واليسرى، مع شرح ومسؤولية وتطبيق لكل دور.") {
        roles.forEach { item ->
            Button(onClick = { role = item; answer = "" }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (role == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        InfoCard("1. المسؤوليات النظرية: $role", details)
        InfoCard("2. الموقف التطبيقي", "الكرة في الجهة المقابلة، والخصم يستعد للتحرك. ما أول ما يجب أن تراقبه؟")
        listOf("الكرة والمساحة خلفي ومواقع الزملاء", "الكرة فقط", "الاندفاع دون تنسيق").forEach { option ->
            Button(onClick = { answer = option }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (answer == option) Emerald else Panel)) {
                Text(option, color = SoftWhite)
            }
        }
        if (answer.isNotBlank()) InfoCard("3. تقييم التطبيق",
            if (answer.startsWith("الكرة والمساحة")) "إجابة مناسبة: التمركز الجيد يجمع بين مراقبة الكرة والمساحة والزملاء."
            else "راجع مبدأ التغطية: لا تتابع الكرة وحدها ولا تترك موقعك دون تنسيق.")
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
                colors = ButtonDefaults.buttonColors(containerColor = if (answer == i) Emerald else Panel)) { Text(option, color = SoftWhite) }
        }
        if (answer >= 0) InfoCard("التفسير",
            if (answer == 0) "صحيح. اجمع المعلومات عن الكرة والمساحة والخصم والزملاء قبل القرار."
            else "راجع الموقف: القرار الأفضل يتغير حسب الضغط والمساحة والدعم، وليس قاعدة ثابتة.")
        Button(onClick = {
            if (answer == 0) score += 1
            if (index < questions.lastIndex) { index += 1; answer = -1 }
            else { index = 0; answer = -1 }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
            Text(if (index == questions.lastIndex) "إنهاء وإعادة الاختبار" else "السؤال التالي")
        }
        Text("الإجابات الصحيحة المسجلة: $score", color = Gold, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SkillsScreen(onComplete: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf("التمرير") }
    var started by rememberSaveable { mutableStateOf(false) }
    val detail = when (selected) {
        "التحكم" -> "تدرّب على استقبال الكرة بباطن القدم ثم توجيه اللمسة الأولى إلى مساحة آمنة. ابدأ ببطء وركز على جودة اللمسة."
        "المراوغة" -> "استخدم تغيّر السرعة والاتجاه مع إبقاء الكرة قريبة. تدرب في مساحة آمنة وخالية من العوائق."
        else -> "مرر إلى هدف ثابت من مسافات قصيرة، وركز على وضع القدم الثابتة ودقة التوجيه قبل زيادة المسافة."
    }
    Page("تحديات المهارات", "اختر تحديًا فنيًا مناسبًا لمساحتك ومستواك.") {
        listOf("التمرير", "التحكم", "المراوغة").forEach { item ->
            Button(onClick = { selected = item; started = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (selected == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        InfoCard("تحدي $selected", detail)
        Button(onClick = { if (!started) { started = true } else { onComplete(); started = false } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
            Text(if (started) "تسجيل إكمال التحدي" else "ابدأ التحدي")
        }
        if (started) Text("بعد المحاولة، سجّل الإكمال ثم راجع: ما الذي نجح؟ وما الذي يحتاج إلى تحسين؟", color = Gold, lineHeight = 22.sp)
    }
}

@Composable
private fun EvaluationScreen(prefs: android.content.SharedPreferences) {
    var passing by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_passing", 5f)) }
    var awareness by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_awareness", 5f)) }
    var defending by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_defending", 5f)) }
    var control by rememberSaveable { mutableFloatStateOf(prefs.getFloat("rating_control", 5f)) }
    val average = (passing + awareness + defending) / 3f
    Page("التقييم والتطور", "قيّم نفسك بصدق من 1 إلى 10. هذا تقييم ذاتي أولي وليس حكمًا نهائيًا على مستواك.") {
        RatingSlider("التمرير", passing) { passing = it }
        RatingSlider("الوعي والمسح البصري", awareness) { awareness = it }
        RatingSlider("الدفاع والتمركز", defending) { defending = it }
        RatingSlider("التحكم واللمسة الأولى", control) { control = it }
        InfoCard("متوسط التقييم", String.format("%.1f / 10", (passing + awareness + defending + control) / 4f))
        Button(onClick = {
            prefs.edit().putFloat("rating_passing", passing).putFloat("rating_awareness", awareness)
                .putFloat("rating_defending", defending).putFloat("rating_control", control).apply()
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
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
                colors = ButtonDefaults.buttonColors(containerColor = if (selected == i) Emerald else Panel)) {
                Text(item.first, color = SoftWhite)
            }
        }
        InfoCard("1. الشرح النظري: ${lessons[selected].first}", lessons[selected].second)
        InfoCard("2. المشهد التطبيقي", lessons[selected].third)
        InfoCard("3. اختر قرارك", "فكر في الكرة والمساحة والخصم والزملاء قبل اختيار الإجابة.")
        options[selected].forEachIndexed { i, option ->
            Button(onClick = { answer = i }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (answer == i) Emerald else Panel)) {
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
            Button(onClick = { focus = item; saved = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (focus == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        Text("عدد الجلسات الخفيفة المقترحة أسبوعيًا: $sessions", color = SoftWhite, fontWeight = FontWeight.Bold)
        Slider(value = sessions.toFloat(), onValueChange = { sessions = it.toInt().coerceIn(1, 5); saved = false }, valueRange = 1f..5f, steps = 3)
        InfoCard("خطة مقترحة", "• جلستان قصيرتان للتدريب على $focus\n• جلسة مشاهدة وتحليل موقف\n• مراجعة ما تعلمته وتسجيل ملاحظة\n• اترك وقتًا كافيًا للراحة والاستشفاء")
        Button(onClick = {
            prefs.edit().putString("manager_focus", focus).putInt("manager_sessions", sessions).apply()
            saved = true
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("حفظ واعتماد خطة الأسبوع") }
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
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("حفظ التقييمات") }
        Button(onClick = {
            val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, report)
            context.startActivity(Intent.createChooser(intent, "مشاركة تقرير ELITE PATH"))
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Panel)) { Text("مشاركة التقرير النصي", color = Gold) }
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
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("إنشاء PDF ومشاركته") }
        Text("التقييمات ذاتية وليست قياسات أداء آلية أو تقرير كشف رسمي.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun PitchScreen() {
    var selected by rememberSaveable { mutableStateOf("حامل الكرة") }
    var target by rememberSaveable { mutableStateOf("المساحة بين الخطوط") }
    var action by rememberSaveable { mutableStateOf("تحرك لفتح زاوية تمرير") }
    Page("الملعب التكتيكي", "مخطط تفاعلي مبسط للتفكير في المساحات والتحركات.") {
        InfoCard("شكل الملعب", "مرمى الخصم ↑\n\nالثلث الهجومي\n──────────────\nالثلث الأوسط\n──────────────\nالثلث الدفاعي\n\nمرماك ↓")
        Text("اختر اللاعب", color = Gold, fontWeight = FontWeight.Bold)
        listOf("حامل الكرة", "زميل داعم", "جناح", "لاعب ارتكاز", "قلب دفاع").forEach { item ->
            Button(onClick = { selected = item }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (selected == item) Emerald else Panel)) { Text(item, color = SoftWhite) }
        }
        Text("المساحة المستهدفة", color = Gold, fontWeight = FontWeight.Bold)
        listOf("المساحة بين الخطوط", "الطرف الأيمن", "الطرف الأيسر", "المساحة خلف الدفاع", "المساحة خلف الكرة").forEach { item ->
            Button(onClick = { target = item }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (target == item) Emerald else Panel)) { Text(item, color = SoftWhite) }
        }
        Text("نوع الحركة", color = Gold, fontWeight = FontWeight.Bold)
        listOf("تحرك لفتح زاوية تمرير", "تحرك لسحب المدافع", "غطِّ المساحة خلف زميلك", "تقدم لاستلام الكرة").forEach { item ->
            Button(onClick = { action = item }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (action == item) Emerald else Panel)) { Text(item, color = SoftWhite) }
        }
        InfoCard("نتيجة التخطيط", "$selected: $action نحو $target. اسأل نفسك: هل الحركة تفتح خيارًا للفريق أم تترك مساحة خطرة خلفك؟")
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

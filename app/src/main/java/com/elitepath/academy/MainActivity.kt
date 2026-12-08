package com.elitepath.academy

import android.content.Context
import android.os.Bundle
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
    REPORTS("التقارير الاحترافية")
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
                AcademyScreen.SKILLS -> SkillsScreen()
                AcademyScreen.EVALUATION -> EvaluationScreen()
                AcademyScreen.LIBRARY -> LibraryScreen()
                AcademyScreen.MANAGER -> ManagerScreen()
                AcademyScreen.REPORTS -> ReportsScreen()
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
        AppCard("التقارير الاحترافية", "ملخص الأداء ومؤشرات التطور", "اعرض تقريري") { open(AcademyScreen.REPORTS) }
        Text("نسخة أولية تفاعلية — الوظائف ستتوسع تدريجيًا.", color = Muted, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), textAlign = TextAlign.Center)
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
    var choice by rememberSaveable { mutableStateOf("") }
    val feedback = when (choice) {
        "تمرير للأمام" -> "اختيار جيد إذا كان زميلك حرًا وخط التمرير واضحًا. افحص وجود لاعب خلف خط الضغط قبل التنفيذ."
        "الاحتفاظ بالكرة" -> "مناسب إذا لم توجد زاوية تمرير آمنة. استخدم جسمك لحماية الكرة وابحث عن دعم قريب."
        "تمرير للخلف" -> "قرار آمن لإعادة بناء اللعب إذا كانت المساحة الأمامية مغلقة. تحرك بعد التمرير لفتح زاوية جديدة."
        else -> "اختر قرارك، ثم اقرأ سبب نجاحه أو مخاطره."
    }
    Page("محاكي المباريات", "الموقف الأول: تستلم الكرة في وسط الملعب وخصم يقترب من الأمام. زميل يتحرك بين الخطوط وآخر متاح خلفك.") {
        InfoCard("المشهد", "أمامك مساحة محدودة. القرار الجيد يعتمد على المسح البصري قبل الاستلام، واتجاه جسمك، ومكان الزملاء.")
        listOf("تمرير للأمام", "الاحتفاظ بالكرة", "تمرير للخلف").forEach { option ->
            Button(onClick = { choice = option }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (choice == option) Emerald else Panel)) {
                Text(option, color = SoftWhite)
            }
        }
        InfoCard("تحليل القرار", feedback)
        Button(onClick = { choice = "" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Panel)) { Text("إعادة الموقف", color = Gold) }
    }
}

@Composable
private fun PositionsScreen() {
    var role by rememberSaveable { mutableStateOf("لاعب الوسط") }
    val details = when (role) {
        "المدافع" -> "حافظ على المسافة بينك وبين زميلك، راقب كتفك باستمرار، واحمِ العمق قبل الاندفاع نحو الكرة. التوقيت والتغطية أهم من الالتحام العشوائي."
        "الجناح" -> "وسّع الملعب عند الحاجة، وهاجم المساحة خلف الظهير، وقرر هل تدخل للعمق أم تحافظ على العرض حسب مكان الكرة وزملائك."
        "المهاجم" -> "تحرك على كتف آخر مدافع، غيّر اتجاهك لإرباك الرقابة، واربط اللعب عندما لا تكون المساحة خلف الدفاع متاحة."
        else -> "استقبل بين الخطوط عندما تكون المساحة متاحة، افتح جسمك قبل الاستلام، ووازن بين التقدم وتغطية المساحة خلفك."
    }
    Page("مدرسة المراكز", "اختر مركزًا لتتعلم مسؤولياته الأساسية.") {
        listOf("لاعب الوسط", "المدافع", "الجناح", "المهاجم").forEach { item ->
            Button(onClick = { role = item }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (role == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        InfoCard("دور $role", details)
    }
}

@Composable
private fun FootballIqScreen() {
    var answer by rememberSaveable { mutableStateOf("") }
    val feedback = when (answer) {
        "أفحص الملعب قبل الاستلام" -> "صحيح. المسح البصري المبكر يساعدك على معرفة خياراتك قبل وصول الكرة."
        "أستلم ثم أبدأ التفكير" -> "هذا يؤخر القرار ويمنح الخصم وقتًا للضغط. حاول أن تفحص كتفك قبل وصول الكرة."
        "أمرر دائمًا للأمام" -> "ليس دائمًا. القرار الأفضل هو الأنسب للموقف، وقد يكون التمرير للخلف هو الاختيار الصحيح."
        else -> "اختر إجابة لعرض التفسير."
    }
    Page("Football IQ", "اختبار قراءة الملعب — السؤال الأول.") {
        InfoCard("السؤال", "ما أفضل عادة تساعدك على اتخاذ قرار أسرع قبل استلام الكرة؟")
        listOf("أفحص الملعب قبل الاستلام", "أستلم ثم أبدأ التفكير", "أمرر دائمًا للأمام").forEach { option ->
            Button(onClick = { answer = option }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (answer == option) Emerald else Panel)) {
                Text(option, color = SoftWhite)
            }
        }
        InfoCard("النتيجة والتفسير", feedback)
        Button(onClick = { answer = "" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Panel)) { Text("إعادة السؤال", color = Gold) }
    }
}

@Composable
private fun SkillsScreen() {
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
        Button(onClick = { started = !started }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
            Text(if (started) "تم إنهاء التحدي" else "ابدأ التحدي")
        }
        if (started) Text("سجّل ملاحظتك بعد الانتهاء: ما الذي نجح؟ وما الذي يحتاج إلى تحسين؟", color = Gold, lineHeight = 22.sp)
    }
}

@Composable
private fun EvaluationScreen() {
    var passing by rememberSaveable { mutableFloatStateOf(5f) }
    var awareness by rememberSaveable { mutableFloatStateOf(5f) }
    var defending by rememberSaveable { mutableFloatStateOf(5f) }
    val average = (passing + awareness + defending) / 3f
    Page("التقييم والتطور", "قيّم نفسك بصدق من 1 إلى 10. هذا تقييم ذاتي أولي وليس حكمًا نهائيًا على مستواك.") {
        RatingSlider("التمرير", passing) { passing = it }
        RatingSlider("الوعي والمسح البصري", awareness) { awareness = it }
        RatingSlider("الدفاع والتمركز", defending) { defending = it }
        InfoCard("متوسط التقييم", String.format("%.1f / 10", average))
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
    Page("مكتبة التعلم", "دروس قصيرة يمكنك مراجعتها دون اتصال بالإنترنت.") {
        InfoCard("المسح البصري", "افحص كتفك قبل وصول الكرة. حاول معرفة مكان الخصم والزميل والمساحة، ثم استقبل بجسم مفتوح قدر الإمكان.")
        InfoCard("اللمسة الأولى", "اجعل اللمسة الأولى تخدم الخطوة التالية: بعيدًا عن الضغط أو باتجاه المساحة التي تريد اللعب فيها.")
        InfoCard("التغطية الدفاعية", "لا تراقب الكرة وحدها. راقب المساحة خلف زميلك، وحافظ على زاوية تسمح لك بالتدخل أو قطع التمريرة.")
        InfoCard("التحول بعد فقد الكرة", "اتخذ قرارًا سريعًا: ضغط قريب ومنظم إذا كانت الظروف مناسبة، أو عودة لإغلاق العمق إذا كان الضغط غير آمن.")
    }
}


@Composable
private fun ManagerScreen() {
    var focus by rememberSaveable { mutableStateOf("التمرير واتخاذ القرار") }
    var sessions by rememberSaveable { mutableStateOf(3) }
    var saved by rememberSaveable { mutableStateOf(false) }
    Page("المدير الفني الشخصي", "مساعد تخطيط تدريبي أولي يعمل داخل التطبيق. راعِ الراحة والدراسة، ولا تنفذ تدريبًا يسبب ألمًا أو إجهادًا.") {
        InfoCard("هدف الأسبوع", "تحسين جانب واحد قابل للقياس بدل محاولة تطوير كل شيء في وقت واحد.")
        Text("محور التطوير", color = Gold, fontWeight = FontWeight.Bold)
        listOf("التمرير واتخاذ القرار", "الوعي والمسح البصري", "التمركز الدفاعي", "التحكم واللمسة الأولى", "التحرك بدون كرة").forEach { item ->
            Button(onClick = { focus = item; saved = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (focus == item) Emerald else Panel)) {
                Text(item, color = SoftWhite)
            }
        }
        Text("عدد الجلسات الخفيفة المقترحة أسبوعيًا: $sessions", color = SoftWhite, fontWeight = FontWeight.Bold)
        Slider(value = sessions.toFloat(), onValueChange = { sessions = it.toInt().coerceIn(1, 5); saved = false }, valueRange = 1f..5f, steps = 3)
        InfoCard("خطة مقترحة", "• جلستان قصيرتان للتدريب على $focus\n• جلسة مشاهدة وتحليل موقف\n• مراجعة ما تعلمته وتسجيل ملاحظة\n• اترك وقتًا كافيًا للراحة والاستشفاء")
        Button(onClick = { saved = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("اعتماد خطة الأسبوع") }
        if (saved) Text("تم اعتماد الخطة داخل هذه الجلسة. اربطها بسجل اللاعب عند تفعيل التخزين الشامل.", color = Gold)
        Text("تنبيه: هذه توصيات تدريبية عامة وليست تحليلًا آليًا لأدائك أو بديلًا عن مدربك.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ReportsScreen() {
    var passing by rememberSaveable { mutableFloatStateOf(6f) }
    var awareness by rememberSaveable { mutableFloatStateOf(6f) }
    var defending by rememberSaveable { mutableFloatStateOf(6f) }
    val average = (passing + awareness + defending) / 3f
    Page("التقارير الاحترافية", "أنشئ ملخصًا ذاتيًا أوليًا لمؤشراتك. الأرقام التي تدخلها هنا تقديراتك وليست قياسات ميدانية.") {
        RatingSlider("التمرير", passing) { passing = it }
        RatingSlider("الوعي بالملعب", awareness) { awareness = it }
        RatingSlider("الدفاع والتمركز", defending) { defending = it }
        InfoCard("متوسط المؤشرات", String.format("%.1f / 10", average))
        InfoCard("ملخص التقرير", "التمرير: ${passing.toInt()}/10\nالوعي بالملعب: ${awareness.toInt()}/10\nالدفاع والتمركز: ${defending.toInt()}/10\nالمتوسط: ${String.format("%.1f", average)}/10")
        InfoCard("اقتراح التطوير", if (passing <= awareness && passing <= defending) "اجعل التمرير محور مراجعتك القادمة." else if (awareness <= defending) "ركز على المسح البصري وقراءة الملعب." else "راجع التمركز الدفاعي والتغطية.")
        Text("هذا إصدار أولي داخل التطبيق؛ تصدير PDF والمقارنة الزمنية يحتاجان ربط سجل بيانات دائم وإضافة مولّد ملفات.", color = Muted, fontSize = 11.sp)
    }
}

package com.elitepath.academy

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Night = Color(0xFF07130F)
private val Panel = Color(0xFF10231B)
private val Gold = Color(0xFFD7B45A)
private val Mint = Color(0xFF8FC9A7)
private val Ink = Color(0xFFF4F1E8)
private val Muted = Color(0xFFB5C4B8)

class ElitePathNewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("elite_path_new", Context.MODE_PRIVATE)
        setContent { MaterialTheme(colorScheme = darkColorScheme(
            background = Night, surface = Panel, primary = Mint, secondary = Gold,
            onBackground = Ink, onSurface = Ink
        )) { ElitePathNewApp(prefs) } }
    }
}

private enum class MainTab(val label: String) {
    SETTINGS("الإعدادات"), FITNESS("التمارين البدنية"), SKILLS("المهارات")
}

private data class Lesson(
    val title: String,
    val category: String,
    val goal: String,
    val cue: String,
    val videoKey: String
)

private val fitnessLessons = listOf(
    Lesson("انطلاقات قصيرة", "السرعة والتسارع", "تحسين أول خطوات الانطلاق", "ابدأ بإحماء جيد، ثم انطلق لمسافة قصيرة مع راحة كافية بين المحاولات.", "sprint_acceleration"),
    Lesson("تغيير الاتجاه", "الرشاقة", "التحكم في التباطؤ ثم تغيير المسار", "ابدأ بسرعة مريحة وركّز على الاتزان وثبات الركبة.", "change_direction"),
    Lesson("قفز وهبوط متزن", "القفز والارتقاء", "تطوير التنسيق والهبوط الآمن", "استخدم ارتفاعًا منخفضًا واهبط بهدوء مع ثني الركبتين.", "jump_landing"),
    Lesson("جري التحمل", "الاستمينا", "رفع القدرة على الاستمرار في اللعب", "زد المدة تدريجيًا وحافظ على وتيرة تسمح بالتنفس المنتظم.", "endurance_run"),
    Lesson("قوة الرجلين بوزن الجسم", "القوة الوظيفية", "دعم الجري والتوازن والالتحام", "نفّذ سكوات واندفاعًا بمدى مريح وجودة حركة قبل زيادة التكرار.", "leg_strength"),
    Lesson("ثبات الجذع", "الجذع والتوازن", "تحسين التحكم بالجسم", "تنفس بصورة طبيعية وحافظ على وضعية مستقرة دون ألم.", "core_stability"),
    Lesson("توازن رجل واحدة", "التوازن", "دعم التحكم والهبوط وتغيير الاتجاه", "ابدأ قرب حائط للدعم، ثم زد صعوبة التمرين تدريجيًا.", "single_leg_balance"),
    Lesson("مرونة الكاحل والورك", "الحركة والتعافي", "تحسين مدى الحركة المريح", "تحرك بسلاسة وتجنب الضغط أو الوصول إلى الألم.", "mobility_ankle_hip"),
    Lesson("تقوية خلفية الفخذ", "الوقاية والقوة", "دعم عضلات خلف الفخذ", "ابدأ بنسخ سهلة وتدرج تحت إشراف مدرب عند إدخال مقاومة.", "hamstring_control"),
    Lesson("تحمل متقطع مناسب", "الاستمينا", "التعود على تبديل فترات الحركة والراحة", "اجعل الفترات قصيرة ومعتدلة في البداية مع تعافٍ كافٍ.", "interval_fitness")
)

private val skillLessons = listOf(
    Lesson("التحكم بالكرة Ball Control", "التحكم والاستلام", "إبقاء الكرة قريبة وتحت السيطرة", "استخدم باطن القدم ووجهها وخارجها مع رفع الرأس بين اللمسات.", "ball_control"),
    Lesson("اللمسة الأولى First Touch", "التحكم والاستلام", "تهيئة الكرة للحركة التالية", "وجّه اللمسة إلى المساحة الآمنة بدل إيقاف الكرة تحت القدم.", "first_touch"),
    Lesson("استلام الكرة مع المسح البصري", "الرؤية والوعي", "معرفة ما حولك قبل وصول الكرة", "انظر حولك قبل الاستلام ثم استقبل بجسم مفتوح.", "scanning_receive"),
    Lesson("التمرير من لمسة واحدة", "التمرير", "سرعة تداول الكرة", "اضبط زاوية الجسم والقدم الداعمة ومرر إلى قدم الزميل المناسبة.", "one_touch_pass"),
    Lesson("التمرير القصير والطويل", "التمرير", "تغيير مسافة واتجاه اللعب", "وازن بين دقة التمرير وقوة الكرة حسب المسافة.", "short_long_pass"),
    Lesson("التمرير البيني", "التمرير وصناعة اللعب", "إيصال الكرة خلف خط المنافس", "راقب توقيت انطلاق الزميل والمساحة خلف المدافعين.", "through_pass"),
    Lesson("Double Touch", "المراوغة", "تغيير اتجاه الكرة بسرعة", "نفذ اللمستين بتوازن وبسرعة تناسب مستواك.", "double_touch"),
    Lesson("Step Over", "المراوغة", "خداع المنافس وتغيير اتجاه الانطلاق", "اجعل حركة الجسم مقنعة ثم اخرج بالكرة إلى المساحة.", "step_over"),
    Lesson("Body Feint", "المراوغة", "خداع المنافس بحركة الجسم", "استخدم الكتف والحوض ثم انطلق في الاتجاه المعاكس.", "body_feint"),
    Lesson("Elastico", "المراوغة", "تغيير اتجاه الكرة بلمستين سريعتين", "ابدأ ببطء حتى تتقن التوقيت والسيطرة.", "elastico"),
    Lesson("التسديد بباطن القدم", "التسديد والإنهاء", "زيادة دقة التصويب", "ثبت القدم الداعمة بجانب الكرة ووجّه جسمك نحو الهدف.", "inside_shot"),
    Lesson("التسديد بوجه القدم", "التسديد والإنهاء", "تنفيذ تسديدات قوية عند الحاجة", "ركز على التوازن والتقنية ولا تطارد القوة على حساب الدقة.", "laces_shot"),
    Lesson("الإنهاء أمام المرمى", "التسديد والإنهاء", "اختيار لمسة أو تسديدة مناسبة", "ارفع رأسك سريعًا واختر زاوية مناسبة قبل التسديد.", "finishing"),
    Lesson("العرضيات للظهير والجناح", "مهارات الأطراف", "إرسال الكرة إلى مناطق الخطورة", "ارفع رأسك قبل العرضية واختر ارتفاعها حسب تحرك الزملاء.", "crossing"),
    Lesson("التاكلينج الآمن", "الدفاع", "استخلاص الكرة مع التحكم", "تدرّب أولًا على التوقيت والتمركز دون اندفاع أو احتكاك قوي.", "tackling"),
    Lesson("اعتراض التمريرات", "الدفاع والوعي", "قراءة خط التمرير وقطعه", "راقب جسم الممرر وتحرك إلى خط الكرة دون فقدان التوازن.", "interception"),
    Lesson("التغطية والتمركز الدفاعي", "الدفاع والوعي", "حماية المساحة ومساندة الزميل", "حافظ على رؤية الكرة والمنافس والمساحة خلفك.", "defensive_cover"),
    Lesson("التحرك دون كرة", "الوعي الهجومي", "خلق زاوية تمرير ومساحة", "غيّر سرعتك واتجاهك بعد التمرير ولا تقف في خط واحد.", "off_ball_movement"),
    Lesson("حماية الكرة تحت الضغط", "التحكم والاستلام", "الاحتفاظ بالكرة واستخدام الجسم", "ضع جسمك بين المنافس والكرة وابقَ متزنًا.", "shielding"),
    Lesson("مهارات حارس المرمى: التمركز والتصدي", "حراسة المرمى", "الاستعداد والتعامل مع التسديدات", "ابدأ بتدريبات مناسبة للمستوى وتحت إشراف مدرب حراس.", "goalkeeper_position_save")
)

@Composable
private fun ElitePathNewApp(prefs: android.content.SharedPreferences) {
    var selected by remember { mutableStateOf(MainTab.FITNESS) }
    var query by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf<Lesson?>(null) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    val context = LocalContext.current
    val bg = if (dark) Night else Color(0xFFF0F4EF)
    val fg = if (dark) Ink else Color(0xFF14251C)
    val panel = if (dark) Panel else Color.White

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(bg, if (dark) Color(0xFF0C2118) else Color(0xFFE2ECE4))))) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("ELITE PATH", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("FOOTBALL DEVELOPMENT", color = fg.copy(alpha = .7f), fontSize = 10.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MainTab.values().forEach { tab ->
                    val active = selected == tab
                    Surface(
                        color = if (active) Gold else panel,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).clickable { selected = tab; chosen = null; query = "" }
                    ) {
                        Text(tab.label, color = if (active) Color(0xFF172019) else fg, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 14.dp, horizontal = 5.dp))
                    }
                }
            }
        }
        when (selected) {
            MainTab.SETTINGS -> SettingsScreen(prefs, dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() }, fg, panel)
            MainTab.FITNESS -> LessonListScreen("التطوير البدني للاعب كرة القدم", fitnessLessons, query, { query = it }, { chosen = it }, chosen, fg, panel)
            MainTab.SKILLS -> LessonListScreen("المهارات الفنية والتكتيكية", skillLessons, query, { query = it }, { chosen = it }, chosen, fg, panel)
        }
    }
}

@Composable
private fun SettingsScreen(
    prefs: android.content.SharedPreferences,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    fg: Color,
    panel: Color
) {
    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var height by remember { mutableStateOf(prefs.getString("height", "") ?: "") }
    var weight by remember { mutableStateOf(prefs.getString("weight", "") ?: "") }
    var foot by remember { mutableStateOf(prefs.getString("foot", "اليمنى") ?: "اليمنى") }
    var duration by remember { mutableStateOf(prefs.getString("duration", "3 أشهر") ?: "3 أشهر") }
    var language by remember { mutableStateOf(prefs.getString("language", "العربية") ?: "العربية") }
    val positions = listOf("حارس مرمى","قلب دفاع","ظهير أيمن","ظهير أيسر","ارتكاز 6","وسط 8","وسط هجومي 10","جناح أيمن","جناح أيسر","مهاجم")
    val savedPositions = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("positions", setOf("ارتكاز 6","ظهير")) ?: emptySet()) } }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())) {
        Text("ملف اللاعب والإعدادات", color = fg, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("بياناتك تساعد على تنظيم تجربة التدريب، ولا تحدد قيمتك كلاعب.", color = fg.copy(alpha = .7f), fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(name, { name = it; prefs.edit().putString("name", it).apply() }, label = { Text("الاسم") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(height, { height = it; prefs.edit().putString("height", it).apply() }, label = { Text("الطول (سم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            OutlinedTextField(weight, { weight = it; prefs.edit().putString("weight", it).apply() }, label = { Text("الوزن (كجم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Text("المراكز (يمكن اختيار أكثر من مركز)", color = fg, fontWeight = FontWeight.Bold)
        positions.forEach { position ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = position in savedPositions, onCheckedChange = {
                    if (it) savedPositions.add(position) else savedPositions.remove(position)
                    prefs.edit().putStringSet("positions", savedPositions.toSet()).apply()
                })
                Text(position, color = fg, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("القدم المفضلة", color = fg, fontWeight = FontWeight.Bold)
        Row { listOf("اليمنى","اليسرى","كلتاهما").forEach { value ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(foot == value, onClick = { foot = value; prefs.edit().putString("foot", value).apply() })
                Text(value, color = fg, fontSize = 12.sp)
            }
        } }
        Text("مدة البرنامج", color = fg, fontWeight = FontWeight.Bold)
        listOf("شهران","3 أشهر","5 أشهر","6 أشهر","سنة","سنة ونصف","مخصصة").forEach { value ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(duration == value, onClick = { duration = value; prefs.edit().putString("duration", value).apply() })
                Text(value, color = fg, fontSize = 13.sp)
            }
        }
        Text("اللغة", color = fg, fontWeight = FontWeight.Bold)
        listOf("العربية 🇪🇬","English 🇬🇧","Español 🇪🇸","Français 🇫🇷","中文 🇨🇳","日本語 🇯🇵").forEach { value ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(language == value, onClick = { language = value; prefs.edit().putString("language", value).apply() })
                Text(value, color = fg, fontSize = 13.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("الوضع الداكن", color = fg, modifier = Modifier.weight(1f))
            Switch(dark, onCheckedChange = onDark)
        }
        Surface(color = panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Text("ملاحظة صحية: الطول والوزن بيانات متابعة فقط. لا يمكن الحكم على الوزن المناسب أو اقتراح زيادته أو خفضه اعتمادًا على مركز اللعب وحده، خصوصًا أثناء النمو. عند وجود قلق صحي، ناقش القياسات مع ولي أمرك ومختص صحي.", color = fg, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
        }
    }
}

@Composable
private fun LessonListScreen(
    heading: String,
    lessons: List<Lesson>,
    query: String,
    onQuery: (String) -> Unit,
    onSelect: (Lesson) -> Unit,
    selected: Lesson?,
    fg: Color,
    panel: Color
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Text(heading, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("اختر المجال ثم افتح التمرين أو المهارة لمشاهدة محتواها.", color = fg.copy(alpha = .65f), fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(query, onQuery, modifier = Modifier.fillMaxWidth(), label = { Text("ابحث عن تمرين أو مهارة") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        if (selected == null) {
            LazyColumn(contentPadding = PaddingValues(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(lessons.filter { it.title.contains(query, true) || it.category.contains(query, true) || it.goal.contains(query, true) }) { lesson ->
                    Surface(color = panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onSelect(lesson) }) {
                        Column(Modifier.padding(14.dp)) {
                            Text(lesson.category.uppercase(), color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(lesson.title, color = fg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(lesson.goal, color = fg.copy(alpha = .7f), fontSize = 12.sp)
                            Text("فتح الشرح المرئي  →", color = Mint, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        } else {
            LessonDetail(selected, fg, panel, onBack = { onSelectClearPlaceholder(onSelect) })
        }
    }
}

private fun onSelectClearPlaceholder(onSelect: (Lesson) -> Unit) { /* handled by screen state below */ }

@Composable
private fun LessonDetail(lesson: Lesson, fg: Color, panel: Color, onBack: () -> Unit) {
    val context = LocalContext.current
    val rawId = remember(lesson.videoKey) { context.resources.getIdentifier(lesson.videoKey, "raw", context.packageName) }
    Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState())) {
        Text("← رجوع", color = Mint, modifier = Modifier.clickable { onBack() }.padding(vertical = 10.dp))
        Text(lesson.title, color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(lesson.category, color = Gold, fontSize = 12.sp)
        Surface(color = panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            if (rawId != 0) {
                AndroidView(factory = { ctx -> VideoView(ctx).apply {
                    setVideoURI(Uri.parse("android.resource://${ctx.packageName}/$rawId"))
                    setOnPreparedListener { it.isLooping = false }
                } }, modifier = Modifier.fillMaxWidth().height(220.dp))
            } else {
                Column(Modifier.padding(18.dp)) {
                    Text("الفيديو الحقيقي لهذا العنصر لم يُضمّن بعد.", color = fg, fontWeight = FontWeight.Bold)
                    Text("لن يتم استبداله برابط أو برسوم متحركة. سيظهر هنا بعد إضافة ملف الفيديو المحلي المرخّص.", color = fg.copy(alpha = .7f), fontSize = 12.sp)
                }
            }
        }
        Text("الفائدة الكروية", color = Gold, fontWeight = FontWeight.Bold)
        Text(lesson.goal, color = fg)
        Spacer(Modifier.height(10.dp))
        Text("طريقة الأداء", color = Gold, fontWeight = FontWeight.Bold)
        Text(lesson.cue, color = fg)
        Spacer(Modifier.height(20.dp))
    }
}

package com.elitepath.academy

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val EPBlack = Color(0xFF05090D)
private val EPPanel = Color(0xFF101B22)
private val EPGold = Color(0xFFFFC857)
private val EPGreen = Color(0xFF20D99A)
private val EPText = Color(0xFFF4F7F8)
private val EPMuted = Color(0xFF9EADB5)

class ElitePathRefreshActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("elite_path", Context.MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = EPBlack, surface = EPPanel, primary = EPGreen,
                secondary = EPGold, onBackground = EPText, onSurface = EPText
            )) { ElitePathRefreshApp(prefs) }
        }
    }
}

private enum class EPSection(val title: String) {
    HOME("الرئيسية"), TRAINING("القوة البدنية"), SKILLS("مهارات المراكز"),
    POSITIONS("المراكز"), SETTINGS("اللغة والإعدادات")
}

private data class EPExercise(val name: String, val area: String, val rounds: String, val cue: String)
private data class EPSkill(val name: String, val purpose: String, val cue: String)

private val EPExercises = listOf(
    EPExercise("إحماء ديناميكي", "تهيئة الجسم", "4–5 دقائق", "ابدأ بحركة خفيفة ومتدرجة، وتوقف إذا شعرت بألم أو دوخة."),
    EPExercise("Squat بوزن الجسم", "الرجلان", "2 × 8 تكرارات مريحة", "القدمان ثابتتان والركبتان في اتجاه أصابع القدم."),
    EPExercise("Reverse Lunge", "الرجلان والتوازن", "2 × 6 لكل جانب", "خطوة للخلف بمدى مريح مع ثبات الجذع."),
    EPExercise("Glute Bridge", "الحوض والخلفية", "2 × 10", "ارفع الحوض بهدوء دون المبالغة في تقويس الظهر."),
    EPExercise("Calf Raise", "السمانة", "2 × 12", "ارفع الكعبين ببطء مع الاستناد إلى حائط عند الحاجة."),
    EPExercise("Bird Dog", "الجذع والثبات", "2 × 6 لكل جانب", "مد الذراع والرجل المتعاكسين مع بقاء الظهر ثابتًا."),
    EPExercise("Dead Bug", "عضلات الجذع", "2 × 8 بالتبادل", "حافظ على حركة بطيئة وتحكم في أسفل الظهر."),
    EPExercise("Incline Push-up", "الجزء العلوي", "2 × 6–10", "استخدم حائطًا أو سطحًا ثابتًا مرتفعًا لتسهيل الحركة."),
    EPExercise("Scapular Push-up", "الكتف وثبات لوح الكتف", "2 × 8", "حافظ على الذراعين مستقيمتين وحرك لوحي الكتف بتحكم."),
    EPExercise("اتزان رجل واحدة", "التوازن والكاحل", "2 × 20 ثانية لكل جانب", "قف قرب حائط، وابدأ بمدة قصيرة على أرض ثابتة."),
    EPExercise("تهدئة وتمدد لطيف", "الاستشفاء", "3–4 دقائق", "تنفس بهدوء وتحرك دون شد مؤلم.")
)

private val EPPositionNames = listOf("حارس المرمى", "قلب الدفاع", "الظهير", "وسط الملعب", "الجناح", "المهاجم")
private val EPSkillsByPosition = mapOf(
    "حارس المرمى" to listOf(
        EPSkill("وضع الاستعداد", "الجاهزية قبل التسديدة", "اثنِ الركبتين قليلًا وابقَ متوازنًا على مقدمة القدم."),
        EPSkill("التحرك الجانبي", "تغطية زاوية التسديد", "خطوات جانبية قصيرة مع الحفاظ على مواجهة الكرة."),
        EPSkill("الإمساك بالكرة", "تأمين التسديدات المباشرة", "اجمع اليدين خلف الكرة وامتص سرعتها."),
        EPSkill("الارتماء الأرضي", "التعامل مع الكرات القريبة", "تعلم السقوط الآمن تدريجيًا تحت إشراف مدرب."),
        EPSkill("التقاط العرضيات", "السيطرة على الكرات الهوائية", "اقرأ مسار الكرة واطلب المساحة بوضوح."),
        EPSkill("اللعب بالقدم", "بناء اللعب من الخلف", "افتح جسمك قبل الاستلام واختر تمريرة آمنة."),
        EPSkill("التمرير القصير", "بدء الهجمة", "وجّه اللمسة الأولى بعيدًا عن ضغط المنافس."),
        EPSkill("التواصل الدفاعي", "تنظيم خط الدفاع", "استخدم تعليمات قصيرة وواضحة وفي توقيتها."),
        EPSkill("تضييق الزاوية", "تقليل مساحة التسديد", "تقدم بقدر مناسب مع المحافظة على التوازن."),
        EPSkill("العودة للتمركز", "الاستعداد للمحاولة التالية", "بعد التصدي ارجع إلى وضع الاستعداد بسرعة متزنة.")
    ),
    "قلب الدفاع" to listOf(
        EPSkill("المسح البصري", "قراءة الخطر قبل وصول الكرة", "افحص كتفك وتابع المهاجم والكرة باستمرار."),
        EPSkill("التمركز بين الكرة والمرمى", "حماية العمق", "حافظ على موقع يسمح لك برؤية الكرة والمنافس."),
        EPSkill("الدفاع المواجه", "تأخير المهاجم", "ابقَ متوازنًا ولا تندفع قبل وضوح اللمسة."),
        EPSkill("اعتراض خط التمرير", "قطع التمريرة", "اقرأ اتجاه جسم الممرر وتحرك إلى خط الكرة."),
        EPSkill("التغطية خلف الظهير", "حماية المساحة", "تحرك قطريًا عندما يتقدم زميلك."),
        EPSkill("الارتقاء والتوقيت", "التعامل مع الكرات الهوائية", "راقب مسار الكرة واختر توقيت القفز دون التحام متهور."),
        EPSkill("التمرير القطري", "تغيير جهة اللعب", "ارفع رأسك وحدد زميلًا حرًا قبل التمرير."),
        EPSkill("التمرير العمودي", "كسر خط الضغط", "مرر عبر المساحة عندما يكون خط التمرير آمنًا."),
        EPSkill("الاستلام المفتوح", "الخروج من الضغط", "استقبل بجسم جانبي لتظهر لك خيارات أكثر."),
        EPSkill("تنظيم الخط", "الحفاظ على المسافات", "تحرك مع زملائك كوحدة واحدة وبإشارات واضحة.")
    ),
    "الظهير" to listOf(
        EPSkill("الدفاع واحد ضد واحد", "إبطاء الجناح", "وجّه المنافس إلى الطرف وابقَ على مسافة آمنة."),
        EPSkill("التداخل Overlap", "خلق زيادة عددية", "انطلق خارج زميلك عندما تكون المساحة مناسبة."),
        EPSkill("التحرك Underlap", "دخول نصف المساحة", "تحرك للداخل لدعم التمرير أو سحب المدافع."),
        EPSkill("العرضية الأرضية", "صناعة فرصة", "ارفع رأسك واختر تمريرة للخلف بدل إرسال عشوائي."),
        EPSkill("العرضية المرتفعة", "إيصال الكرة للصندوق", "وازن جسمك وحدد هدفًا قبل التنفيذ."),
        EPSkill("الاستلام على الخط", "تجاوز ضغط الطرف", "افتح جسمك واستقبل بلمسة نحو المساحة."),
        EPSkill("العودة الدفاعية", "استعادة الموقع", "اختر مسارًا مباشرًا نحو العمق أولًا."),
        EPSkill("الضغط الموجّه", "إجبار الخصم على قرار", "اضغط مع وجود تغطية خلفك."),
        EPSkill("التمرير للداخل", "ربط اللعب بالوسط", "ابحث عن لاعب الوسط خلف خط الضغط."),
        EPSkill("التبديل مع الجناح", "تدوير المراكز", "اتفق على الإشارة والتوقيت قبل تبادل المواقع.")
    ),
    "وسط الملعب" to listOf(
        EPSkill("المسح قبل الاستلام", "معرفة الخيارات مسبقًا", "انظر حولك قبل وصول الكرة."),
        EPSkill("الاستلام بنصف لفة", "التقدم للأمام", "افتح الورك والكتف نحو الملعب."),
        EPSkill("التمرير من لمسة", "زيادة سرعة اللعب", "حدد الخيار قبل وصول الكرة."),
        EPSkill("التمرير البيني", "اختراق الخطوط", "مرر في توقيت تحرك زميلك للمساحة."),
        EPSkill("تغيير اتجاه اللعب", "نقل الضغط", "استخدم تمريرة آمنة للجهة البعيدة."),
        EPSkill("الحماية بالجسم", "الاحتفاظ بالكرة", "ضع جسمك بين المنافس والكرة دون دفع."),
        EPSkill("الدوران تحت الضغط", "الخروج من الرقابة", "استخدم لمسة أولى قصيرة ودورانًا متزنًا."),
        EPSkill("التحرك لزاوية دعم", "توفير خيار تمرير", "ابتعد عن ظل المنافس وافتح زاوية واضحة."),
        EPSkill("الضغط العكسي", "استعادة الكرة بعد فقدها", "تحرك سريعًا نحو حامل الكرة مع دعم زملائك."),
        EPSkill("التغطية والتحول", "حماية المساحة", "وازن بين دعم الهجوم وتأمين العمق.")
    ),
    "الجناح" to listOf(
        EPSkill("المراوغة واحد ضد واحد", "تجاوز المدافع", "غيّر السرعة والاتجاه بعد جذب المدافع."),
        EPSkill("Step-over", "خداع اتجاه المدافع", "نفّذ الحركة بتوازن ثم انطلق في المساحة."),
        EPSkill("Body Feint", "خداع بالجسم", "أظهر اتجاهًا ثم انقل الكرة للجهة الأخرى."),
        EPSkill("قص الكرة للداخل", "فتح زاوية التسديد أو التمرير", "استخدم اللمسة الأولى نحو الداخل مع رفع الرأس."),
        EPSkill("الانطلاق على الخط", "استغلال المساحة الخارجية", "ادفع الكرة لمسافة مناسبة ثم زد سرعتك."),
        EPSkill("التوقف والانطلاق", "كسر توقيت المدافع", "خفف السرعة ثم انطلق عندما يفقد المنافس توازنه."),
        EPSkill("العرضية المبكرة", "استغلال تحرك المهاجم", "ارفع رأسك قبل إرسال الكرة."),
        EPSkill("التمرير للخلف Cut-back", "خلق فرصة من الطرف", "وصل إلى خط مناسب ثم مرر للخلف نحو زميل قادم."),
        EPSkill("التحرك للعمق", "مهاجمة المساحة خلف الدفاع", "ابدأ من الطرف وغيّر توقيت الانطلاق."),
        EPSkill("اللعب مع الظهير", "صناعة تفوق 2 ضد 1", "استخدم تمريرة قصيرة ثم تحرك لاستلامها.")
    ),
    "المهاجم" to listOf(
        EPSkill("التحرك على كتف المدافع", "الانفصال عن الرقابة", "ابقَ في مجال رؤية المدافع وتحرك مع توقيت التمريرة."),
        EPSkill("التحرك القطري", "استقبال خلف الخط", "ابدأ من العمق ثم انطلق إلى القناة."),
        EPSkill("اللمسة الأولى للتسديد", "تهيئة الكرة", "وجّه الكرة إلى مساحة التسديد بدل إيقافها تحتك."),
        EPSkill("إنهاء بباطن القدم", "الدقة في التسديد", "وازن جسمك ووجّه القدم نحو الهدف."),
        EPSkill("التسديد بوجه القدم", "تسديد قوي متزن", "ثبت قدم الارتكاز واتبع الكرة بحركة طبيعية."),
        EPSkill("اللعب كمحطة", "ربط الوسط بالهجوم", "استقبل ومرر لزميل قادم ثم تحرك للمساحة."),
        EPSkill("الخداع قبل الاستلام", "خلق نصف متر", "تحرك بعيدًا عن المدافع ثم غيّر اتجاهك."),
        EPSkill("الضغط على قلب الدفاع", "توجيه بناء اللعب", "ابدأ الضغط بزاوية تغلق خيار التمرير."),
        EPSkill("إنهاء العرضيات", "استغلال الكرات الجانبية", "هاجم المساحة المناسبة وتابع مسار الكرة."),
        EPSkill("التحرك للقائم القريب والبعيد", "تنويع التمركز", "غيّر نقطة الوصول وفق مكان الكرة وزميلك.")
    )
)


private fun epLocalized(ar: String, lang: String): String {
    val translations = mapOf(
        "الرئيسية" to listOf("Home", "Accueil", "Inicio", "Startseite", "Início"),
        "القوة البدنية" to listOf("Strength", "Condition physique", "Fuerza", "Kraft", "Força"),
        "مهارات المراكز" to listOf("Position Skills", "Compétences par poste", "Habilidades por posición", "Positionsskills", "Habilidades por posição"),
        "المراكز" to listOf("Positions", "Postes", "Posiciones", "Positionen", "Posições"),
        "اللغة والإعدادات" to listOf("Language & Settings", "Langue et paramètres", "Idioma y ajustes", "Sprache & Einstellungen", "Idioma e definições")
    )
    val index = when(lang) { "en" -> 0; "fr" -> 1; "es" -> 2; "de" -> 3; "pt" -> 4; else -> -1 }
    return if(index < 0) ar else translations[ar]?.get(index) ?: ar
}

private fun epSectionGuide(section: EPSection): String = when(section) {
    EPSection.HOME -> "من هنا تصل إلى مسارات التطوير، ومهارات المراكز، والقوة البدنية، وباقي أدوات الأكاديمية."
    EPSection.TRAINING -> "اختر تمرينًا من القائمة لتظهر طريقة الحركة والجرعة المقترحة. الرسوم متحركة توضيحية وليست بديلًا عن مشاهدة مدرب يؤدي الحركة بشكل صحيح."
    EPSection.SKILLS -> "اختر مركزك ثم مهارة محددة لقراءة هدفها وطريقة تنفيذها. زر الفيديو يفتح نتائج بحث تعليمية على يوتيوب."
    EPSection.POSITIONS -> "استكشف مسؤوليات كل مركز، ثم انتقل إلى مكتبة المهارات للحصول على تدريبات مرتبطة به."
    EPSection.SETTINGS -> "يمكنك اختيار لغة الواجهة. بعض المحتوى التعليمي التفصيلي ما زال متاحًا بالعربية فقط في هذا الإصدار."
}

private data class EPLanguage(val flag: String, val name: String, val code: String)
private val EPLanguages = listOf(
    EPLanguage("🇪🇬", "العربية", "ar"), EPLanguage("🇬🇧", "English", "en"),
    EPLanguage("🇫🇷", "Français", "fr"), EPLanguage("🇪🇸", "Español", "es"),
    EPLanguage("🇩🇪", "Deutsch", "de"), EPLanguage("🇵🇹", "Português", "pt")
)

@Composable
private fun ElitePathRefreshApp(prefs: android.content.SharedPreferences) {
    val rootView = LocalView.current
    var splash by rememberSaveable { mutableStateOf(true) }
    var selected by rememberSaveable { mutableStateOf(EPSection.HOME.name) }
    var language by rememberSaveable { mutableStateOf(prefs.getString("ep_language", "ar") ?: "ar") }
    var showSectionIntro by rememberSaveable { mutableStateOf(false) }
    var manualIntro by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(2300); splash = false }
    if (splash) { EPOpening(); return }
    val section = EPSection.valueOf(selected)
    LaunchedEffect(section) {
        val key = "ep_intro_${section.name}"
        if (!prefs.getBoolean(key, false)) {
            showSectionIntro = true
            prefs.edit().putBoolean(key, true).apply()
        }
    }
    Surface(Modifier.fillMaxSize(), color = EPBlack) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF07110F), EPBlack)))) {
            Row(Modifier.fillMaxWidth().padding(14.dp).clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF17352D), EPPanel, Color(0xFF211D11))))
                .padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.Image(painterResource(R.drawable.elite_path_crest), null, Modifier.size(48.dp), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text("ELITE PATH", color = EPGold, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                        Text("PERFORMANCE ACADEMY", color = EPGreen, fontSize = 8.sp, letterSpacing = 1.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(epLocalized(section.title, language), color = EPText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { manualIntro = true }) { Text("؟", color = EPGold, fontWeight = FontWeight.Black) }
                }
            }
            Box(Modifier.weight(1f)) {
                when (section) {
                    EPSection.HOME -> EPHome { selected = it.name }
                    EPSection.TRAINING -> EPTraining()
                    EPSection.SKILLS -> EPSkills()
                    EPSection.POSITIONS -> EPPositions()
                    EPSection.SETTINGS -> EPLanguageScreen(language) {
                        language = it; prefs.edit().putString("ep_language", it).apply()
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp)
                .clip(RoundedCornerShape(20.dp)).background(Color(0xFF0D171E))
                .border(1.dp, Color(0xFF29443E), RoundedCornerShape(20.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(EPSection.HOME, EPSection.TRAINING, EPSection.SKILLS, EPSection.POSITIONS, EPSection.SETTINGS).forEach { item ->
                    val active = section == item
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
                        .background(if (active) Color(0xFF1B4438) else Color.Transparent)
                        .clickable { rootView.playSoundEffect(android.view.SoundEffectConstants.CLICK); selected = item.name }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(when(item) { EPSection.HOME -> "⌂"; EPSection.TRAINING -> "✦"; EPSection.SKILLS -> "⚡"; EPSection.POSITIONS -> "◎"; else -> "⚙" },
                            color = if(active) EPGold else EPMuted, fontSize = 17.sp)
                        Text(epLocalized(item.title, language), color = if(active) EPGreen else EPMuted, fontSize = 8.sp, fontWeight = if(active) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        if (showSectionIntro || manualIntro) {
            AlertDialog(
                onDismissRequest = { showSectionIntro = false; manualIntro = false },
                containerColor = Color(0xFF101D22),
                titleContentColor = EPGold,
                textContentColor = EPText,
                title = { Text(epLocalized(section.title, language), fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ELITE PATH • QUICK GUIDE", color = EPGreen, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        Text(epSectionGuide(section), fontSize = 13.sp, lineHeight = 21.sp)
                        Text("يمكنك فتح هذا الدليل من علامة ؟ أعلى الشاشة في أي وقت.", color = EPMuted, fontSize = 10.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSectionIntro = false; manualIntro = false }) {
                        Text("فهمت، ابدأ", color = EPGold, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun EPOpening() {
    val transition = rememberInfiniteTransition(label = "opening")
    val pulse by transition.animateFloat(0.88f, 1.06f, infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val sweep by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(4200), RepeatMode.Restart), label = "sweep")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF020609), Color(0xFF0C211C), Color(0xFF03070A)))), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width/2, size.height*.43f)
            drawCircle(EPGreen.copy(alpha=.12f), size.minDimension*.48f, c)
            drawCircle(EPGold.copy(alpha=.32f), size.minDimension*.39f, c, style=Stroke(2.dp.toPx()))
            drawArc(Brush.sweepGradient(listOf(EPGreen, EPGold, EPBlack, EPGreen)), sweep, 105f, false,
                topLeft=Offset(c.x-size.minDimension*.43f,c.y-size.minDimension*.43f),
                size=androidx.compose.ui.geometry.Size(size.minDimension*.86f,size.minDimension*.86f),
                style=Stroke(3.dp.toPx()))
        }
        Column(horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center, modifier=Modifier.fillMaxWidth().padding(28.dp)) {
            androidx.compose.foundation.Image(painterResource(R.drawable.elite_path_crest), "ELITE PATH", Modifier.fillMaxWidth(.78f).height(280.dp).padding(8.dp), contentScale=ContentScale.Fit)
            Text("ELITE PATH", color=EPGold, fontSize=25.sp, fontWeight=FontWeight.Black, letterSpacing=3.sp)
            Text("PERFORMANCE ACADEMY", color=EPGreen, fontSize=10.sp, letterSpacing=2.sp)
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth(.58f).height(4.dp).clip(CircleShape).background(Color(0xFF243A35))) {
                Box(Modifier.fillMaxWidth(pulse.coerceIn(.1f,1f)).height(4.dp).background(Brush.horizontalGradient(listOf(EPGreen, EPGold))))
            }
            Spacer(Modifier.height(12.dp))
            Text("نجهّز ملعبك للتطور", color=EPMuted, fontSize=11.sp)
        }
    }
}

@Composable
private fun EPHome(navigate: (EPSection)->Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Box(Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF173C31), Color(0xFF101B24), Color(0xFF342A16))))) {
            Canvas(Modifier.fillMaxSize()) {
                val center=Offset(size.width*.78f,size.height*.48f)
                drawCircle(EPGold.copy(alpha=.12f),size.minDimension*.55f,center)
                drawCircle(EPGreen.copy(alpha=.4f),size.minDimension*.39f,center,style=Stroke(2.dp.toPx()))
                drawLine(Color.White.copy(alpha=.22f),Offset(size.width*.57f,0f),Offset(size.width*.57f,size.height),1.dp.toPx())
            }
            Column(Modifier.align(Alignment.CenterStart).padding(20.dp)) {
                Text("PLAYER DEVELOPMENT HUB", color=EPGreen, fontSize=9.sp, fontWeight=FontWeight.Black, letterSpacing=1.2.sp)
                Text("طوّر لعبك\nبالتدريب والتطبيق", color=EPText, fontSize=24.sp, fontWeight=FontWeight.Black, lineHeight=31.sp)
                Text("خطوات واضحة. حركة مرئية. تطور متوازن.", color=EPMuted, fontSize=10.sp)
            }
        }
        Text("مسارات الأكاديمية", color=EPGold, fontSize=16.sp, fontWeight=FontWeight.Black)
        EPFeatureCard("القوة البدنية", "برنامج جسم كامل برسوم حركة متحركة وتعليمات آمنة.", "✦", EPGreen) { navigate(EPSection.TRAINING) }
        EPFeatureCard("مهارات كل مركز", "10 مهارات لكل مركز مع روابط لقطات فيديو توضيحية.", "⚡", EPGold) { navigate(EPSection.SKILLS) }
        EPFeatureCard("مدرسة المراكز", "افهم دور كل مركز ومسؤولياته في الملعب.", "◎", Color(0xFF69B9FF)) { navigate(EPSection.POSITIONS) }
        EPFeatureCard("باقي أدوات الأكاديمية", "ادخل إلى المحاكي والملعب التكتيكي والتقارير وباقي أقسام النسخة السابقة.", "⚽", EPGold) {
            context.startActivity(Intent(context, MainActivity::class.java))
        }
        EPFeatureCard("اللغة والإعدادات", "اختيار اللغة وحفظ تفضيلات التطبيق.", "⚙", EPGreen) { navigate(EPSection.SETTINGS) }
        Text("التدريب البدني عام ومناسب للتدرج؛ اختَر المستوى المريح واستعن بمدرب عند تعلم حركة جديدة.", color=EPMuted, fontSize=10.sp, lineHeight=16.sp)
    }
}

@Composable
private fun EPFeatureCard(title:String, description:String, symbol:String, accent:Color, onClick:()->Unit) {
    val view = LocalView.current
    Card(Modifier.fillMaxWidth().clickable { view.playSoundEffect(android.view.SoundEffectConstants.CLICK); onClick() }, shape=RoundedCornerShape(20.dp),
        colors=CardDefaults.cardColors(containerColor=EPPanel), border=androidx.compose.foundation.BorderStroke(1.dp,accent.copy(alpha=.28f))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha=.13f)), contentAlignment=Alignment.Center) {
                Text(symbol,color=accent,fontSize=23.sp,fontWeight=FontWeight.Black)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text(title,color=EPText,fontWeight=FontWeight.Bold,fontSize=14.sp)
                Text(description,color=EPMuted,fontSize=10.sp,lineHeight=16.sp)
            }
            Text("←",color=EPGold,fontSize=20.sp)
        }
    }
}

@Composable
private fun EPTraining() {
    var group by rememberSaveable { mutableStateOf("الكل") }
    var chosen by rememberSaveable { mutableIntStateOf(0) }
    val groups = listOf("الكل","الرجلان","الجذع والثبات","الجزء العلوي","التوازن","تهيئة الجسم","الاستشفاء")
    val filtered = EPExercises.withIndex().filter { group=="الكل" || it.value.area.contains(group) || (group=="الجذع والثبات" && it.value.area.contains("الجذع")) }
    val selected = EPExercises[chosen.coerceIn(0,EPExercises.lastIndex)]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("برنامج القوة البدنية",color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
        Text("تمارين وزن الجسم والتوازن والتهيئة. ابدأ بهدوء، وخذ راحة كافية بين الجولات.",color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
        EPExerciseMotion(selected.name)
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            groups.take(4).forEach { g -> EPChip(g,group==g) { group=g } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            groups.drop(4).forEach { g -> EPChip(g,group==g) { group=g } }
        }
        Text("التمرين المختار: ${selected.name}",color=EPText,fontWeight=FontWeight.Bold,fontSize=14.sp)
        Text(selected.cue,color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
        Text("الجرعة المقترحة: ${selected.rounds}",color=EPGreen,fontWeight=FontWeight.Bold,fontSize=11.sp)
        filtered.forEach { indexed ->
            val i=indexed.index; val ex=indexed.value
            Card(Modifier.fillMaxWidth().clickable { chosen=i }, colors=CardDefaults.cardColors(containerColor=if(chosen==i) Color(0xFF18392F) else EPPanel),
                border=androidx.compose.foundation.BorderStroke(1.dp,if(chosen==i) EPGreen.copy(alpha=.65f) else Color(0xFF25363D)), shape=RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
                    Text(if(chosen==i) "●" else "○",color=if(chosen==i) EPGreen else EPMuted)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) { Text(ex.name,color=EPText,fontWeight=FontWeight.Bold,fontSize=12.sp); Text(ex.area,color=EPMuted,fontSize=9.sp) }
                    Text(ex.rounds,color=EPGold,fontSize=9.sp)
                }
            }
        }
        Text("السلامة أولًا: لا تتمرن خلال الألم أو المرض، ولا تختبر أقصى أوزان. أوقف التمرين وأخبر شخصًا بالغًا/مدربًا إذا شعرت بدوخة أو ألم غير معتاد.",color=EPMuted,fontSize=10.sp,lineHeight=16.sp)
    }
}

@Composable
private fun EPExerciseMotion(name:String) {
    val transition=rememberInfiniteTransition(label="exercise-demo")
    val phase by transition.animateFloat(0f,1f,infiniteRepeatable(tween(1500),RepeatMode.Reverse),label="phase")
    Card(Modifier.fillMaxWidth().height(206.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF0A151B)),shape=RoundedCornerShape(22.dp),
        border=androidx.compose.foundation.BorderStroke(1.dp,EPGreen.copy(alpha=.32f))) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                val floor=size.height*.82f
                drawLine(Color(0xFF38534B),Offset(size.width*.1f,floor),Offset(size.width*.9f,floor),2.dp.toPx())
                val x=size.width*.5f
                val n=name.lowercase()
                val unit=size.minDimension
                val line=6.dp.toPx()
                val bob=phase*10.dp.toPx()
                val floorPose=n.contains("push") || n.contains("bird") || n.contains("dead")
                val head=if(floorPose) Offset(x-unit*.18f,size.height*.43f) else Offset(x,size.height*.22f+bob)
                val shoulder=if(floorPose) Offset(x-unit*.03f,size.height*.49f) else Offset(x,size.height*.39f+bob)
                val hip=if(floorPose) Offset(x+unit*.18f,size.height*.54f) else Offset(x,size.height*.61f+bob)
                drawCircle(EPGold,unit*.045f,head)
                drawLine(EPGreen,shoulder,hip,line)
                drawCircle(EPGreen.copy(alpha=.14f),unit*.34f,Offset(x,size.height*.5f),style=Stroke(2.dp.toPx()))
                when {
                    n.contains("squat") -> {
                        val knee=floor-unit*(.10f+.13f*phase)
                        drawLine(EPText,hip,Offset(x-unit*.15f,knee),line)
                        drawLine(EPText,Offset(x-unit*.15f,knee),Offset(x-unit*.18f,floor),line)
                        drawLine(EPText,hip,Offset(x+unit*.15f,knee),line)
                        drawLine(EPText,Offset(x+unit*.15f,knee),Offset(x+unit*.18f,floor),line)
                        drawLine(EPText,shoulder,Offset(x-unit*.22f,size.height*.48f),line)
                        drawLine(EPText,shoulder,Offset(x+unit*.22f,size.height*.48f),line)
                    }
                    n.contains("lunge") -> {
                        drawLine(EPText,hip,Offset(x-unit*.18f,floor-unit*.12f),line)
                        drawLine(EPText,Offset(x-unit*.18f,floor-unit*.12f),Offset(x-unit*.24f,floor),line)
                        drawLine(EPText,hip,Offset(x+unit*.18f,floor-unit*.22f),line)
                        drawLine(EPText,Offset(x+unit*.18f,floor-unit*.22f),Offset(x+unit*.28f,floor),line)
                        drawLine(EPText,shoulder,Offset(x-unit*.22f,size.height*.5f),line)
                        drawLine(EPText,shoulder,Offset(x+unit*.22f,size.height*.5f),line)
                    }
                    n.contains("bridge") -> {
                        val lift=phase*unit*.12f
                        drawLine(EPText,hip,Offset(x-unit*.15f,floor-unit*.12f-lift),line)
                        drawLine(EPText,Offset(x-unit*.15f,floor-unit*.12f-lift),Offset(x-unit*.24f,floor),line)
                        drawLine(EPText,hip,Offset(x+unit*.15f,floor-unit*.12f-lift),line)
                        drawLine(EPText,Offset(x+unit*.15f,floor-unit*.12f-lift),Offset(x+unit*.24f,floor),line)
                    }
                    n.contains("bird") -> {
                        drawLine(EPText,shoulder,Offset(x-unit*.27f,size.height*.5f),line)
                        drawLine(EPText,hip,Offset(x+unit*.32f,size.height*.53f),line)
                        drawLine(EPText,hip,Offset(x-unit*.23f,size.height*.67f),line)
                    }
                    n.contains("dead") -> {
                        drawLine(EPText,shoulder,Offset(x-unit*.18f,size.height*.38f),line)
                        drawLine(EPText,shoulder,Offset(x+unit*.18f,size.height*.38f),line)
                        drawLine(EPText,hip,Offset(x-unit*.10f,size.height*.70f),line)
                        drawLine(EPText,hip,Offset(x+unit*.10f,size.height*.70f),line)
                    }
                    n.contains("push") -> {
                        drawLine(EPText,shoulder,Offset(x-unit*.13f,size.height*.67f),line)
                        drawLine(EPText,Offset(x-unit*.13f,size.height*.67f),Offset(x-unit*.25f,floor),line)
                        drawLine(EPText,shoulder,Offset(x+unit*.13f,size.height*.67f),line)
                        drawLine(EPText,Offset(x+unit*.13f,size.height*.67f),Offset(x+unit*.25f,floor),line)
                        drawLine(EPText,hip,Offset(x+unit*.36f,size.height*.56f),line)
                    }
                    n.contains("اتزان") -> {
                        drawLine(EPText,shoulder,Offset(x-unit*.20f,size.height*.48f),line)
                        drawLine(EPText,shoulder,Offset(x+unit*.20f,size.height*.48f),line)
                        drawLine(EPText,hip,Offset(x-unit*.18f,floor),line)
                        drawLine(EPText,hip,Offset(x+unit*.22f,floor-unit*.23f*phase),line)
                    }
                    else -> {
                        val heel=floor-unit*.09f*phase
                        drawLine(EPText,shoulder,Offset(x-unit*.22f,size.height*.5f-bob),line)
                        drawLine(EPText,shoulder,Offset(x+unit*.22f,size.height*.5f+bob),line)
                        drawLine(EPText,hip,Offset(x-unit*.14f,heel),line)
                        drawLine(EPText,hip,Offset(x+unit*.14f,heel),line)
                    }
                }
            }
            Column(Modifier.align(Alignment.BottomCenter).padding(bottom=9.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Text("ANIMATED MOVEMENT GUIDE",color=EPGreen,fontSize=8.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                Text(name,color=EPText,fontWeight=FontWeight.Bold,fontSize=12.sp)
            }
        }
    }
}

@Composable
private fun EPChip(label:String,active:Boolean,onClick:()->Unit) {
    Text(label,Modifier.clip(RoundedCornerShape(30.dp)).background(if(active) Color(0xFF1D5544) else EPPanel)
        .border(1.dp,if(active) EPGreen else Color(0xFF2B3B42),RoundedCornerShape(30.dp))
        .clickable(onClick=onClick).padding(horizontal=10.dp,vertical=8.dp),
        color=if(active) EPText else EPMuted,fontSize=9.sp,fontWeight=if(active) FontWeight.Bold else FontWeight.Normal)
}

@Composable
private fun EPSkills() {
    val context= LocalContext.current
    var position by rememberSaveable { mutableStateOf(EPPositionNames[0]) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val skills=EPSkillsByPosition[position] ?: emptyList()
    val skill=skills[selected.coerceIn(0,skills.lastIndex)]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
        Text("مكتبة المهارات حسب المركز",color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
        Text("اختر مركزك؛ ستجد 10 مهارات عملية وروابط بحث عن لقطات فيديو تعليمية لكل مهارة.",color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
        EPPositionNames.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                row.forEach { p -> EPChip(p,p==position) { position=p; selected=0 } }
            }
        }
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color(0xFF0D1D23)),shape=RoundedCornerShape(20.dp),
            border=androidx.compose.foundation.BorderStroke(1.dp,EPGold.copy(alpha=.3f))) {
            Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Text("SKILL ${selected+1} / 10",color=EPGreen,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                Text(skill.name,color=EPText,fontSize=17.sp,fontWeight=FontWeight.Black)
                Text(skill.purpose,color=EPGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Text(skill.cue,color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
                Button(onClick={
                    val query=Uri.encode("football ${position} ${skill.name} coaching drill tutorial")
                    context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results?search_query=$query")))
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF1C5C48))) {
                    Text("شاهد لقطات فيديو للمهارة ↗",color=EPText,fontWeight=FontWeight.Bold)
                }
            }
        }
        skills.forEachIndexed { index,item ->
            Card(Modifier.fillMaxWidth().clickable { selected=index },colors=CardDefaults.cardColors(containerColor=if(selected==index) Color(0xFF17372F) else EPPanel),
                border=androidx.compose.foundation.BorderStroke(1.dp,if(selected==index) EPGreen.copy(alpha=.5f) else Color(0xFF25363D)),shape=RoundedCornerShape(15.dp)) {
                Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("${index+1}".padStart(2,'0'),color=EPGold,fontSize=13.sp,fontWeight=FontWeight.Black)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(item.name,color=EPText,fontWeight=FontWeight.Bold,fontSize=12.sp); Text(item.purpose,color=EPMuted,fontSize=9.sp) }
                    Text("›",color=EPGreen,fontSize=20.sp)
                }
            }
        }
    }
}

@Composable
private fun EPPositions() {
    var selected by rememberSaveable { mutableStateOf(EPPositionNames[0]) }
    val descriptions=mapOf(
        "حارس المرمى" to "حماية المرمى، تنظيم خط الدفاع، بدء اللعب، والتواصل مع زملائك.",
        "قلب الدفاع" to "حماية العمق، قراءة التمريرات، التغطية، وبناء اللعب من الخلف.",
        "الظهير" to "حماية الطرف، دعم الجناح، التداخل، والعودة لتأمين المساحة.",
        "وسط الملعب" to "ربط الخطوط، المسح البصري، التحكم في الإيقاع، والتغطية.",
        "الجناح" to "توسيع الملعب، المواجهات الفردية، صناعة الفرص، والتحرك للعمق.",
        "المهاجم" to "تثبيت المدافعين، التحرك خلف الخط، الربط، وإنهاء الفرص."
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("مدرسة المراكز",color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
        EPPositionNames.forEach { p -> EPChip(p,p==selected) { selected=p } }
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=EPPanel),shape=RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(selected,color=EPGold,fontSize=18.sp,fontWeight=FontWeight.Black)
                Text(descriptions[selected] ?: "",color=EPText,fontSize=13.sp,lineHeight=22.sp)
                Text("افتح تبويب «مهارات المراكز» لمشاهدة قائمة المهارات العشر والبحث عن فيديو توضيحي لكل واحدة.",color=EPGreen,fontSize=10.sp,lineHeight=17.sp)
            }
        }
    }
}

@Composable
private fun EPLanguageScreen(current:String,onSelect:(String)->Unit) {
    val view = LocalView.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("اللغة والإعدادات",color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
        Text("اختر لغة الواجهة المفضلة. يتم حفظ اختيارك على الجهاز.",color=EPMuted,fontSize=11.sp)
        EPLanguages.forEach { lang ->
            Card(Modifier.fillMaxWidth().clickable { view.playSoundEffect(android.view.SoundEffectConstants.CLICK); onSelect(lang.code) },colors=CardDefaults.cardColors(containerColor=if(current==lang.code) Color(0xFF173B30) else EPPanel),
                border=androidx.compose.foundation.BorderStroke(1.dp,if(current==lang.code) EPGreen else Color(0xFF25363D)),shape=RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(lang.flag,fontSize=23.sp); Spacer(Modifier.width(12.dp))
                    Text(lang.name,color=EPText,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                    Text(if(current==lang.code) "✓" else "○",color=EPGreen,fontSize=18.sp)
                }
            }
        }
        Text("ملاحظة: هذا الإصدار يحفظ اختيار اللغة؛ ترجمة جميع الشاشات والمحتوى تحتاج استكمال ملفات الترجمة لكل لغة.",color=EPMuted,fontSize=10.sp,lineHeight=16.sp)
    }
}

package com.elitepath.academy

// ELITE PATH 2.4.0 — full academy interface refinement

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.input.pointer.pointerInput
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

private var EPBlack by mutableStateOf(Color(0xFF05090D))
private var EPPanel by mutableStateOf(Color(0xFF101B22))
private val EPGold = Color(0xFFFFC857)
private val EPGreen = Color(0xFF20D99A)
private var EPText by mutableStateOf(Color(0xFFF4F7F8))
private var EPMuted by mutableStateOf(Color(0xFF9EADB5))

private fun applyEPTheme(mode: String, systemDark: Boolean) {
    val dark = when (mode) { "light" -> false; "dark" -> true; else -> systemDark }
    EPBlack = if (dark) Color(0xFF05090D) else Color(0xFFF0F4F1)
    EPPanel = if (dark) Color(0xFF101B22) else Color(0xFFFFFFFF)
    EPText = if (dark) Color(0xFFF4F7F8) else Color(0xFF14231E)
    EPMuted = if (dark) Color(0xFF9EADB5) else Color(0xFF53665E)
}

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
    HOME("الرئيسية"), HEALTH("النظام الصحي"), PROFILE("ملفي الشخصي"), TRAINING("القوة البدنية"), SKILLS("مهارات المراكز"),
    POSITIONS("المراكز"), TACTICAL("المعمل التكتيكي"), MANAGER("الإدارة والتقارير"), SETTINGS("الإعدادات")
}

private data class EPExercise(
    val name: String,
    val group: String,
    val target: String,
    val dose: String,
    val rest: String,
    val equipment: String,
    val cue: String,
    val demoUrl: String
)

private val EPTrainingGroups = listOf("الصدر","الظهر","الأكتاف","البايسبس","الترايسبس","الساعد والقبضة","الرجلان","الأرداف والخلفية","البطن والجذع","السمانة والتحمل")

private val EPExercises = listOf(
    EPExercise("ضغط الصدر Push-Up","الصدر","الصدر مع الكتف الأمامي والترايسبس","2 × 6–10 تكرارات","60–90 ثانية","وزن الجسم","حافظ على الجسم في خط واحد، وانزل بمدى مريح دون هبوط أسفل الظهر.","https://m.youtube.com/results?search_query=push+up+exercise+demonstration"),
    EPExercise("ضغط مائل Incline Push-Up","الصدر","الصدر والكتف الأمامي","2 × 8–12 تكرارًا","60 ثانية","حائط أو سطح ثابت","ضع اليدين على سطح ثابت، واجعل الجسم مستقيمًا وتحكم في النزول.","https://m.youtube.com/results?search_query=incline+push+up+exercise+demonstration"),
    EPExercise("ضغط دمبل Dumbbell Bench Press","الصدر","الصدر والترايسبس","1–2 × 8–10 تكرارات","90 ثانية","دمبل خفيف ومقعد","يُؤدى فقط بإشراف مدرب وبمقاومة خفيفة مناسبة؛ لا تختبر أقصى وزن.","https://m.youtube.com/results?search_query=dumbbell+bench+press+exercise+demonstration"),
    EPExercise("فلاي الصدر Pec Deck","الصدر","عضلات الصدر","1–2 × 10 تكرارات","60–90 ثانية","جهاز النادي","اضبط الجهاز على مقاسك وحرّك الذراعين ببطء دون شد الكتف للخلف.","https://m.youtube.com/results?search_query=pec+deck+exercise+demonstration"),
    EPExercise("فتح الكابل Cable Crossover","الصدر","الصدر","1–2 × 10 تكرارات","60–90 ثانية","جهاز كابل","اختر مقاومة خفيفة، وثبّت الجذع ولا تسمح للكابل بسحب الذراع فجأة.","https://m.youtube.com/results?search_query=cable+crossover+exercise+demonstration"),

    EPExercise("سحب علوي Lat Pulldown","الظهر","العضلات الظهرية العريضة","1–2 × 8–10 تكرارات","90 ثانية","جهاز سحب علوي","اسحب أمام الجسم إلى أعلى الصدر دون إرجاع الجذع للخلف بعنف.","https://m.youtube.com/results?search_query=lat+pulldown+exercise+demonstration"),
    EPExercise("عقلة Pull-Up","الظهر","الظهر والبايسبس","1–2 × تكرارات مريحة","90 ثانية","عقلة ثابتة ومساعدة عند الحاجة","استخدم مساعدة مناسبة إذا لزم الأمر، وتجنب التأرجح أو القفز للوصول للبار.","https://m.youtube.com/results?search_query=pull+up+exercise+demonstration"),
    EPExercise("تجديف دمبل بذراع واحدة","الظهر","الظهر والعضلات المحيطة بلوح الكتف","1–2 × 8 لكل جانب","60–90 ثانية","دمبل خفيف ومقعد ثابت","اسند اليد الأخرى، وحافظ على الظهر محايدًا واسحب بتحكم.","https://m.youtube.com/results?search_query=one+arm+dumbbell+row+exercise+demonstration"),
    EPExercise("تجديف جالس Seated Cable Row","الظهر","منتصف الظهر والعضلات الظهرية","1–2 × 10 تكرارات","60–90 ثانية","جهاز كابل","اجلس باستقامة واسحب نحو الجذع دون هز الجسم أو تقويس الظهر.","https://m.youtube.com/results?search_query=seated+cable+row+exercise+demonstration"),
    EPExercise("تجديف وزن الجسم Inverted Row","الظهر","منتصف الظهر والبايسبس","1–2 × 6–8 تكرارات","90 ثانية","عارضة ثابتة منخفضة بإشراف","تأكد من ثبات العارضة، واجعل الجسم مستقيمًا واسحب الصدر نحوها.","https://m.youtube.com/results?search_query=inverted+row+exercise+demonstration"),

    EPExercise("سحب الوجه Face Pull","الأكتاف","الكتف الخلفي وأعلى الظهر","1–2 × 10 تكرارات","60 ثانية","كابل وحبل","اسحب الحبل باتجاه الوجه مع تحكم، دون رفع الكتفين نحو الأذنين.","https://m.youtube.com/results?search_query=face+pull+exercise+demonstration"),
    EPExercise("ضغط كتف دمبل جالس","الأكتاف","الكتف الأمامي والجانبي","1–2 × 8 تكرارات","90 ثانية","دمبل خفيف ومقعد","استخدم مقاومة خفيفة ومدى مريح، ولا تقوس أسفل الظهر.","https://m.youtube.com/results?search_query=dumbbell+shoulder+press+exercise+demonstration"),
    EPExercise("رفرفة جانبية Lateral Raise","الأكتاف","الكتف الجانبي","1–2 × 10 تكرارات","60 ثانية","دمبل خفيف جدًا","ارفع الذراعين حتى مستوى مريح فقط، دون تأرجح أو رفع الكتفين.","https://m.youtube.com/results?search_query=dumbbell+lateral+raise+exercise+demonstration"),
    EPExercise("ضغط كتف مائل Pike Push-Up","الأكتاف","الكتف والذراعان","1–2 × 5–8 تكرارات","90 ثانية","وزن الجسم","ابدأ بمدى صغير، وحافظ على الرقبة محايدة، واستبدله بالضغط المائل إذا كان صعبًا.","https://m.youtube.com/results?search_query=pike+push+up+exercise+demonstration"),
    EPExercise("فلاي كتف خلفي Reverse Pec Deck","الأكتاف","الكتف الخلفي","1–2 × 10 تكرارات","60 ثانية","جهاز النادي","اضبط المقعد والمقابض، وافتح الذراعين دون دفع مفصل الكتف إلى نهاية المدى.","https://m.youtube.com/results?search_query=reverse+pec+deck+exercise+demonstration"),

    EPExercise("ثني بايسبس Dumbbell Curl","البايسبس","العضلة ذات الرأسين","1–2 × 8–10 تكرارات","60 ثانية","دمبل خفيف","ثبت المرفقين بجانب الجسم وتجنب تحريك الجذع للمساعدة.","https://m.youtube.com/results?search_query=dumbbell+biceps+curl+exercise+demonstration"),
    EPExercise("هامر كيرل Hammer Curl","البايسبس","البايسبس والساعد","1–2 × 8–10 تكرارات","60 ثانية","دمبل خفيف","اجعل راحة اليدين متقابلتين وارفع الوزن ببطء دون تأرجح.","https://m.youtube.com/results?search_query=hammer+curl+exercise+demonstration"),
    EPExercise("ثني كابل Cable Curl","البايسبس","العضلة ذات الرأسين","1–2 × 10 تكرارات","60 ثانية","كابل بمقاومة خفيفة","حافظ على المرفقين ثابتين، ولا تستخدم مقاومة تجبرك على الميل للخلف.","https://m.youtube.com/results?search_query=cable+biceps+curl+exercise+demonstration"),
    EPExercise("هامر بالحبل Rope Hammer Curl","البايسبس","البايسبس والساعد","1–2 × 10 تكرارات","60 ثانية","كابل وحبل","حرك الساعدين فقط مع ثبات الجذع والكتفين.","https://m.youtube.com/results?search_query=rope+hammer+curl+exercise+demonstration"),
    EPExercise("عقلة قبضة معكوسة Chin-Up","البايسبس","البايسبس والظهر","1–2 × تكرارات مساعدة","90 ثانية","عقلة ثابتة ومساعدة","استخدم رباط مساعدة أو جهازًا مناسبًا، ولا تحاول تكرارات قصوى.","https://m.youtube.com/results?search_query=chin+up+exercise+demonstration"),

    EPExercise("دفع ترايسبس Triceps Pushdown","الترايسبس","العضلة ثلاثية الرؤوس","1–2 × 10 تكرارات","60 ثانية","كابل وحبل","ثبت المرفقين بجانب الجسم وحرّك الساعدين فقط.","https://m.youtube.com/results?search_query=triceps+pushdown+exercise+demonstration"),
    EPExercise("مد ترايسبس Overhead Extension","الترايسبس","العضلة ثلاثية الرؤوس","1–2 × 8–10 تكرارات","60 ثانية","دمبل خفيف","استخدم مقاومة خفيفة، وثبّت الجذع وتجنب تقويس الظهر.","https://m.youtube.com/results?search_query=overhead+triceps+extension+exercise+demonstration"),
    EPExercise("مد ترايسبس بالكابل","الترايسبس","العضلة ثلاثية الرؤوس","1–2 × 10 تكرارات","60 ثانية","كابل وحبل","نفّذ الحركة بتحكم مع إبقاء المرفقين ثابتين.","https://m.youtube.com/results?search_query=overhead+cable+triceps+extension+exercise+demonstration"),
    EPExercise("ضغط ضيق Diamond Push-Up","الترايسبس","الترايسبس والصدر","1–2 × 5–8 تكرارات","90 ثانية","وزن الجسم","ابدأ على الركبتين أو على سطح مرتفع إذا لزم، ولا تجبر الرسغين على وضع مؤلم.","https://m.youtube.com/results?search_query=diamond+push+up+exercise+demonstration"),
    EPExercise("ديبس على مقعد Bench Dip","الترايسبس","الترايسبس","1 × 6 تكرارات مريحة","90 ثانية","مقعد ثابت","حركة اختيارية فقط بمدى قصير وتحت إشراف؛ أوقفها إذا ظهر ضغط في الكتف.","https://m.youtube.com/results?search_query=bench+dip+exercise+demonstration"),

    EPExercise("سكوات وزن الجسم","الرجلان","الفخذان والأرداف","2 × 8–10 تكرارات","60–90 ثانية","وزن الجسم","اجعل القدمين ثابتتين والركبتين في اتجاه أصابع القدم، وانزل بمدى مريح.","https://m.youtube.com/results?search_query=bodyweight+squat+exercise+demonstration"),
    EPExercise("اندفاع أمامي Lunge","الرجلان","الفخذان والأرداف","1–2 × 6 لكل جانب","60–90 ثانية","وزن الجسم","خطوة مريحة مع ثبات الجذع، ويمكن الاستناد إلى حائط للتوازن.","https://m.youtube.com/results?search_query=lunge+exercise+demonstration"),
    EPExercise("صعود صندوق Step-Up","الرجلان","الفخذان والأرداف","1–2 × 6 لكل جانب","60 ثانية","درجة منخفضة وثابتة","استخدم درجة منخفضة غير زلقة، واصعد وانزل ببطء.","https://m.youtube.com/results?search_query=step+up+exercise+demonstration"),
    EPExercise("جلوس الحائط Wall Sit","الرجلان","عضلات الفخذ الأمامية","2 × 15–20 ثانية","60 ثانية","حائط","لا تنزل أكثر من المدى المريح، وحافظ على الركبتين في اتجاه القدمين.","https://m.youtube.com/results?search_query=wall+sit+exercise+demonstration"),
    EPExercise("اندفاع خلفي Reverse Lunge","الرجلان","الفخذان والأرداف","1–2 × 6 لكل جانب","60–90 ثانية","وزن الجسم","ارجع خطوة للخلف مع تحكم، واستخدم دعمًا خفيفًا إذا احتجت للتوازن.","https://m.youtube.com/results?search_query=reverse+lunge+exercise+demonstration"),

    EPExercise("جسر الحوض Glute Bridge","الأرداف والخلفية","الأرداف وأوتار الركبة","2 × 10 تكرارات","60 ثانية","وزن الجسم","ارفع الحوض دون المبالغة في تقويس أسفل الظهر.","https://m.youtube.com/results?search_query=glute+bridge+exercise+demonstration"),
    EPExercise("جسر رجل واحدة","الأرداف والخلفية","الأرداف وثبات الحوض","1–2 × 6 لكل جانب","60 ثانية","وزن الجسم","ابدأ بالجسر العادي أولًا، ولا تستخدم النسخة الأحادية إلا إذا كانت الحركة مستقرة.","https://m.youtube.com/results?search_query=single+leg+glute+bridge+exercise+demonstration"),
    EPExercise("ركلة خلفية Donkey Kick","الأرداف والخلفية","عضلات الأرداف","1–2 × 8 لكل جانب","60 ثانية","وزن الجسم","حافظ على الظهر ثابتًا ولا ترفع الرجل أعلى من مدى الحوض المريح.","https://m.youtube.com/results?search_query=donkey+kick+exercise+demonstration"),
    EPExercise("فتح الورك جانبًا","الأرداف والخلفية","عضلات جانب الورك","1–2 × 10 لكل جانب","60 ثانية","وزن الجسم","ابقَ على جانبك وارفع الرجل ببطء دون تدوير الحوض للخلف.","https://m.youtube.com/results?search_query=side+lying+hip+abduction+exercise+demonstration"),
    EPExercise("ثني خلفية الفخذ Seated Leg Curl","الأرداف والخلفية","أوتار الركبة","1–2 × 10 تكرارات","60–90 ثانية","جهاز النادي","اضبط الجهاز على مقاسك واستخدم مقاومة خفيفة تحت إشراف مدرب.","https://m.youtube.com/results?search_query=seated+leg+curl+exercise+demonstration"),

    EPExercise("بلانك Plank","البطن والجذع","عضلات الجذع العميقة","2 × 15–20 ثانية","45–60 ثانية","وزن الجسم","حافظ على الجسم في خط واحد وتنفس طبيعيًا؛ لا تحبس النفس.","https://m.youtube.com/results?search_query=plank+exercise+demonstration"),
    EPExercise("بلانك جانبي Side Plank","البطن والجذع","عضلات الجانبين وثبات الحوض","1–2 × 10–15 ثانية لكل جانب","45–60 ثانية","وزن الجسم","يمكن ثني الركبتين لتسهيل الحركة، وحافظ على الرأس والجذع بمحاذاة واحدة.","https://m.youtube.com/results?search_query=side+plank+exercise+demonstration"),
    EPExercise("كرنش Crunch","البطن والجذع","عضلات البطن الأمامية","1–2 × 8–10 تكرارات","45–60 ثانية","وزن الجسم","ارفع الكتفين قليلًا دون سحب الرقبة باليدين.","https://m.youtube.com/results?search_query=crunch+exercise+demonstration"),
    EPExercise("ديد باج Dead Bug","البطن والجذع","ثبات الجذع","1–2 × 6 لكل جانب","45–60 ثانية","وزن الجسم","حرّك الذراع والرجل المتعاكسين ببطء مع ثبات أسفل الظهر.","https://m.youtube.com/results?search_query=dead+bug+exercise+demonstration"),
    EPExercise("بيرد دوج Bird Dog","البطن والجذع","الجذع وأسفل الظهر","1–2 × 6 لكل جانب","45–60 ثانية","وزن الجسم","مد الذراع والرجل المتعاكسين دون تدوير الحوض أو تقويس الظهر.","https://m.youtube.com/results?search_query=bird+dog+exercise+demonstration"),

    EPExercise("رفع الكعب Standing Calf Raise","السمانة والتحمل","عضلات السمانة","2 × 10–12 تكرارًا","45–60 ثانية","وزن الجسم وحائط للتوازن","ارفع الكعبين ببطء وانزل بتحكم مع الاستناد عند الحاجة.","https://m.youtube.com/results?search_query=standing+calf+raise+exercise+demonstration"),
    EPExercise("رفع كعب رجل واحدة","السمانة والتحمل","عضلات السمانة والتوازن","1–2 × 6 لكل جانب","60 ثانية","حائط للتوازن","ابدأ بالقدمين معًا ثم جرّب رجلًا واحدة فقط إذا كان التوازن جيدًا.","https://m.youtube.com/results?search_query=single+leg+calf+raise+exercise+demonstration"),
    EPExercise("رفع السمانة جالسًا","السمانة والتحمل","عضلات السمانة","1–2 × 10 تكرارات","45–60 ثانية","جهاز سمانة أو وزن خفيف بإشراف","حافظ على حركة الكاحل كاملة دون ارتداد سريع.","https://m.youtube.com/results?search_query=seated+calf+raise+exercise+demonstration"),
    EPExercise("فتح وغلق Jumping Jacks","السمانة والتحمل","السمانة واللياقة العامة","2 × 15–20 ثانية","45–60 ثانية","وزن الجسم","نفّذ بإيقاع خفيف وعلى سطح غير زلق، واستبدله بالمشي إذا كان القفز غير مريح.","https://m.youtube.com/results?search_query=jumping+jack+exercise+demonstration"),
    EPExercise("رفع الركبتين High Knees","السمانة والتحمل","السمانة ومثنيات الورك","2 × 15 ثانية","45–60 ثانية","وزن الجسم","ابدأ ببطء كالمشي في المكان، ثم زد الإيقاع قليلًا دون إجهاد.","https://m.youtube.com/results?search_query=high+knees+exercise+demonstration"),
    EPExercise("ضغط على الحائط","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","ادفع الحائط ببطء مع إبقاء الجسم مستقيمًا.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط على سطح مرتفع","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","طاولة ثابتة مرتفعة","اختر سطحًا ثابتًا وقلل الميل حسب الراحة.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%B9%D9%84%D9%89%20%D8%B3%D8%B7%D8%AD%20%D9%85%D8%B1%D8%AA%D9%81%D8%B9%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط على الركبتين","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حافظ على خط مستقيم من الركبتين إلى الرأس.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%AA%D9%8A%D9%86%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط واسع مريح","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ضع اليدين أوسع قليلًا من الكتفين دون شد المفاصل.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%88%D8%A7%D8%B3%D8%B9%20%D9%85%D8%B1%D9%8A%D8%AD%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط ضيق مريح","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","قرّب اليدين بدرجة مريحة وحافظ على المرفقين قريبين.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%B6%D9%8A%D9%82%20%D9%85%D8%B1%D9%8A%D8%AD%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط بإيقاع بطيء","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","تحكم في النزول والصعود دون حبس النفس.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%A8%D8%A5%D9%8A%D9%82%D8%A7%D8%B9%20%D8%A8%D8%B7%D9%8A%D8%A1%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط مع توقف قصير","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","توقف لحظة في منتصف الحركة دون إجهاد.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%B9%20%D8%AA%D9%88%D9%82%D9%81%20%D9%82%D8%B5%D9%8A%D8%B1%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط مائل على مقعد","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مقعد ثابت","تأكد من ثبات المقعد قبل بدء الحركة.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%A7%D8%A6%D9%84%20%D8%B9%D9%84%D9%89%20%D9%85%D9%82%D8%B9%D8%AF%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط متبادل على الحائط","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","بدّل موضع اليدين تدريجيًا مع ثبات الجذع.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%AA%D8%A8%D8%A7%D8%AF%D9%84%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط نطاق قصير","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","استخدم مدى صغيرًا مريحًا ثم زد المدى تدريجيًا.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%86%D8%B7%D8%A7%D9%82%20%D9%82%D8%B5%D9%8A%D8%B1%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط بقبضة محايدة","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مقابض ثابتة اختيارية","استخدم مقابض مستقرة فقط إذا كانت متاحة وآمنة.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%A8%D9%82%D8%A8%D8%B6%D8%A9%20%D9%85%D8%AD%D8%A7%D9%8A%D8%AF%D8%A9%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط مع رفع يد على سطح مرتفع","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","سطح ثابت","حافظ على توازن الجذع وبدّل الجانب دون استعجال.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%B9%20%D8%B1%D9%81%D8%B9%20%D9%8A%D8%AF%20%D8%B9%D9%84%D9%89%20%D8%B3%D8%B7%D8%AD%20%D9%85%D8%B1%D8%AA%D9%81%D8%B9%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط متدرج","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ابدأ بنسخة الحائط ثم انتقل للمستوى المناسب.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%AA%D8%AF%D8%B1%D8%AC%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضغط إيقاعي خفيف","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","نفّذ تكرارات قليلة بإيقاع منتظم ومريح.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%A5%D9%8A%D9%82%D8%A7%D8%B9%D9%8A%20%D8%AE%D9%81%D9%8A%D9%81%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("ضم الكفين isometric","الصدر","الصدر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","من دون أدوات","اضغط راحتي اليدين معًا برفق ثم استرخِ.","https://www.youtube.com/results?search_query=%D8%B6%D9%85%20%D8%A7%D9%84%D9%83%D9%81%D9%8A%D9%86%20isometric%20%D8%A7%D9%84%D8%B5%D8%AF%D8%B1%20exercise%20demonstration"),
    EPExercise("سحب لوح الكتف واقفًا","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","اسحب لوحي الكتف للخلف بلطف دون رفع الكتفين.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%84%D9%88%D8%AD%20%D8%A7%D9%84%D9%83%D8%AA%D9%81%20%D9%88%D8%A7%D9%82%D9%81%D9%8B%D8%A7%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("سحب مطاط جالس","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","ثبّت الشريط جيدًا واسحب بتحكم.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%AC%D8%A7%D9%84%D8%B3%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("سحب مطاط واقف","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","حافظ على الجذع ثابتًا وتجنب الميل للخلف.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%88%D8%A7%D9%82%D9%81%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("تجديف مطاط بذراعين","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","اسحب باتجاه أسفل الأضلاع مع ثبات الرسغين.","https://www.youtube.com/results?search_query=%D8%AA%D8%AC%D8%AF%D9%8A%D9%81%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A8%D8%B0%D8%B1%D8%A7%D8%B9%D9%8A%D9%86%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("سحب مطاط عالي","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","استخدم مقاومة خفيفة واسحب إلى مستوى مريح.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%B9%D8%A7%D9%84%D9%8A%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("تجديف منشفة ثابتة","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","منشفة ونقطة تثبيت آمنة","لا تستخدم الباب أو نقطة تثبيت غير مضمونة.","https://www.youtube.com/results?search_query=%D8%AA%D8%AC%D8%AF%D9%8A%D9%81%20%D9%85%D9%86%D8%B4%D9%81%D8%A9%20%D8%AB%D8%A7%D8%A8%D8%AA%D8%A9%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("رفع الذراعين Y","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ارفع الذراعين بمدى صغير مع إبقاء الرقبة مرتاحة.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%D9%8A%D9%86%20Y%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("رفع الذراعين T","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","افتح الذراعين جانبيًا دون تقويس أسفل الظهر.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%D9%8A%D9%86%20T%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("رفع الذراعين W","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","اثنِ المرفقين واسحب لوحي الكتف بلطف.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%D9%8A%D9%86%20W%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("بيرد دوج للظهر","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","مد الطرفين المتعاكسين مع ثبات الحوض.","https://www.youtube.com/results?search_query=%D8%A8%D9%8A%D8%B1%D8%AF%20%D8%AF%D9%88%D8%AC%20%D9%84%D9%84%D8%B8%D9%87%D8%B1%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("سوبرمان قصير المدى","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ارفع الذراعين أو الساقين قليلًا فقط إذا كان مريحًا.","https://www.youtube.com/results?search_query=%D8%B3%D9%88%D8%A8%D8%B1%D9%85%D8%A7%D9%86%20%D9%82%D8%B5%D9%8A%D8%B1%20%D8%A7%D9%84%D9%85%D8%AF%D9%89%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("مفصلة الورك التعليمية","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","تدرّب على دفع الورك للخلف مع ظهر محايد.","https://www.youtube.com/results?search_query=%D9%85%D9%81%D8%B5%D9%84%D8%A9%20%D8%A7%D9%84%D9%88%D8%B1%D9%83%20%D8%A7%D9%84%D8%AA%D8%B9%D9%84%D9%8A%D9%85%D9%8A%D8%A9%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("سحب مطاط بذراع واحدة","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","ثبّت الجذع وبدّل الذراعين.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A8%D8%B0%D8%B1%D8%A7%D8%B9%20%D9%88%D8%A7%D8%AD%D8%AF%D8%A9%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("تجديف جالس خفيف","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","لا تسمح للمقاومة بسحب الكتفين للأمام فجأة.","https://www.youtube.com/results?search_query=%D8%AA%D8%AC%D8%AF%D9%8A%D9%81%20%D8%AC%D8%A7%D9%84%D8%B3%20%D8%AE%D9%81%D9%8A%D9%81%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("ضم لوحي الكتف على الحائط","الظهر","الظهر","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","حافظ على الرأس والظهر في وضع مريح.","https://www.youtube.com/results?search_query=%D8%B6%D9%85%20%D9%84%D9%88%D8%AD%D9%8A%20%D8%A7%D9%84%D9%83%D8%AA%D9%81%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20exercise%20demonstration"),
    EPExercise("دوائر الكتف","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرّك الكتفين في دوائر صغيرة ومريحة.","https://www.youtube.com/results?search_query=%D8%AF%D9%88%D8%A7%D8%A6%D8%B1%20%D8%A7%D9%84%D9%83%D8%AA%D9%81%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("رفع الذراع للأمام دون وزن","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ارفع حتى مستوى مريح دون تأرجح.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%20%D9%84%D9%84%D8%A3%D9%85%D8%A7%D9%85%20%D8%AF%D9%88%D9%86%20%D9%88%D8%B2%D9%86%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("رفع الذراع للجانب دون وزن","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حافظ على ثني بسيط للمرفق.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%20%D9%84%D9%84%D8%AC%D8%A7%D9%86%D8%A8%20%D8%AF%D9%88%D9%86%20%D9%88%D8%B2%D9%86%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("دوران خارجي بالمطاط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","ثبّت المرفق بجانب الجسم ولف الساعد للخارج.","https://www.youtube.com/results?search_query=%D8%AF%D9%88%D8%B1%D8%A7%D9%86%20%D8%AE%D8%A7%D8%B1%D8%AC%D9%8A%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("دوران داخلي بالمطاط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","استخدم مقاومة خفيفة ومدى غير مؤلم.","https://www.youtube.com/results?search_query=%D8%AF%D9%88%D8%B1%D8%A7%D9%86%20%D8%AF%D8%A7%D8%AE%D9%84%D9%8A%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("سحب مطاط للوجه خفيف","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","اسحب باتجاه الوجه مع إبقاء الكتفين منخفضين.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%84%D9%84%D9%88%D8%AC%D9%87%20%D8%AE%D9%81%D9%8A%D9%81%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("انزلاق الذراع على الحائط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","حرك الذراعين للأعلى ضمن مدى مريح.","https://www.youtube.com/results?search_query=%D8%A7%D9%86%D8%B2%D9%84%D8%A7%D9%82%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("ضغط كتف على الحائط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","ادفع الحائط برفق دون تقويس الظهر.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%83%D8%AA%D9%81%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("رفع Y على الحائط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","ارفع الذراعين بشكل Y دون إجبار الكتف.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20Y%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("رفع T على الحائط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","افتح الذراعين جانبيًا مع ثبات الجذع.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20T%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("سحب مطاط منخفض","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","اسحب للخلف مع ضم لوحي الكتف.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%85%D9%86%D8%AE%D9%81%D8%B6%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("رفع أمامي بزجاجة خفيفة","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","زجاجة ماء خفيفة","اختر وزنًا بسيطًا جدًا وتوقف عند أي انزعاج.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A3%D9%85%D8%A7%D9%85%D9%8A%20%D8%A8%D8%B2%D8%AC%D8%A7%D8%AC%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("رفع جانبي بزجاجة خفيفة","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","زجاجة ماء خفيفة","لا ترفع أعلى من مستوى الكتف.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%20%D8%A8%D8%B2%D8%AC%D8%A7%D8%AC%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("حركة ملاك الثلج على الحائط","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","حافظ على مدى حركة طبيعي دون ضغط.","https://www.youtube.com/results?search_query=%D8%AD%D8%B1%D9%83%D8%A9%20%D9%85%D9%84%D8%A7%D9%83%20%D8%A7%D9%84%D8%AB%D9%84%D8%AC%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("تثبيت كتف isometric","الأكتاف","الأكتاف","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","اضغط اليد على الحائط برفق لثوانٍ قليلة.","https://www.youtube.com/results?search_query=%D8%AA%D8%AB%D8%A8%D9%8A%D8%AA%20%D9%83%D8%AA%D9%81%20isometric%20%D8%A7%D9%84%D8%A3%D9%83%D8%AA%D8%A7%D9%81%20exercise%20demonstration"),
    EPExercise("ثني كوع دون وزن","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","اثنِ وافرد الكوع ببطء مع ثبات العضد.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%83%D9%88%D8%B9%20%D8%AF%D9%88%D9%86%20%D9%88%D8%B2%D9%86%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مطاط جالس","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","ثبت الشريط تحت القدمين بأمان.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%AC%D8%A7%D9%84%D8%B3%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مطاط واقف","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","حافظ على المرفقين قرب الجذع.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%88%D8%A7%D9%82%D9%81%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مطاط بذراع واحدة","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","بدّل الذراعين دون تدوير الجذع.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A8%D8%B0%D8%B1%D8%A7%D8%B9%20%D9%88%D8%A7%D8%AD%D8%AF%D8%A9%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني قبضة محايدة","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","زجاجتان خفيفتان","اجعل راحتي اليدين متقابلتين.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%82%D8%A8%D8%B6%D8%A9%20%D9%85%D8%AD%D8%A7%D9%8A%D8%AF%D8%A9%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني بطيء eccentric","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","دمبل خفيف جدًا","استخدم وزنًا خفيفًا وتحكم في العودة.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%A8%D8%B7%D9%8A%D8%A1%20eccentric%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني ثابت isometric","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","اثبت في منتصف المدى دون حبس النفس.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%AB%D8%A7%D8%A8%D8%AA%20isometric%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني جالس بالتبادل","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","دمبل خفيف جدًا","اجلس بثبات وتجنب التأرجح.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%AC%D8%A7%D9%84%D8%B3%20%D8%A8%D8%A7%D9%84%D8%AA%D8%A8%D8%A7%D8%AF%D9%84%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مطرقة بالتبادل","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","دمبل خفيف جدًا","حافظ على الرسغ مستقيمًا.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B7%D8%B1%D9%82%D8%A9%20%D8%A8%D8%A7%D9%84%D8%AA%D8%A8%D8%A7%D8%AF%D9%84%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني قبضة عكسية خفيف","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","قلل المقاومة إذا شعرت بشد في الرسغ.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%82%D8%A8%D8%B6%D8%A9%20%D8%B9%D9%83%D8%B3%D9%8A%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مع إسناد الظهر","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مقعد ثابت","اجلس بوضع مريح ولا تستخدم وزنًا ثقيلًا.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B9%20%D8%A5%D8%B3%D9%86%D8%A7%D8%AF%20%D8%A7%D9%84%D8%B8%D9%87%D8%B1%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني قصير المدى","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","تحرك ضمن مدى مريح فقط.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%82%D8%B5%D9%8A%D8%B1%20%D8%A7%D9%84%D9%85%D8%AF%D9%89%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مطاط من أسفل","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","تأكد من عدم انزلاق الشريط.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%85%D9%86%20%D8%A3%D8%B3%D9%81%D9%84%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ثني مطاط من جانب","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","حافظ على المرفق قريبًا من الجسم.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%85%D9%86%20%D8%AC%D8%A7%D9%86%D8%A8%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("قبضة منشفة ثابتة","البايسبس","البايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","منشفة","اعصر المنشفة برفق ثم أرخِ اليد.","https://www.youtube.com/results?search_query=%D9%82%D8%A8%D8%B6%D8%A9%20%D9%85%D9%86%D8%B4%D9%81%D8%A9%20%D8%AB%D8%A7%D8%A8%D8%AA%D8%A9%20%D8%A7%D9%84%D8%A8%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد الكوع على الحائط","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","حرك الساعد ببطء مع ثبات العضد.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%A7%D9%84%D9%83%D9%88%D8%B9%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد مطاط للأسفل","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","ثبت المرفق بجانب الجسم.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D9%85%D8%B7%D8%A7%D8%B7%20%D9%84%D9%84%D8%A3%D8%B3%D9%81%D9%84%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد مطاط بذراع واحدة","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","نفّذ الحركة بمدى مريح وبدّل الجانب.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A8%D8%B0%D8%B1%D8%A7%D8%B9%20%D9%88%D8%A7%D8%AD%D8%AF%D8%A9%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ضغط حائط ضيق","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","ضع اليدين بعرض مريح وادفع دون ألم.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%B6%D9%8A%D9%82%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ضغط مائل بقبضة قريبة","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","سطح ثابت مرتفع","استخدم سطحًا ثابتًا ولا تقترب من الفشل العضلي.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%A7%D8%A6%D9%84%20%D8%A8%D9%82%D8%A8%D8%B6%D8%A9%20%D9%82%D8%B1%D9%8A%D8%A8%D8%A9%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد خلفي دون وزن","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","انحنِ قليلًا مع ظهر محايد ومد الساعد.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%AE%D9%84%D9%81%D9%8A%20%D8%AF%D9%88%D9%86%20%D9%88%D8%B2%D9%86%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد خلفي بزجاجة خفيفة","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","زجاجة ماء خفيفة","اختر مقاومة خفيفة جدًا.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%AE%D9%84%D9%81%D9%8A%20%D8%A8%D8%B2%D8%AC%D8%A7%D8%AC%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد فوق الرأس بالمطاط","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","تأكد من ثبات الشريط وراحة الكتف.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D9%81%D9%88%D9%82%20%D8%A7%D9%84%D8%B1%D8%A3%D8%B3%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد ثابت isometric","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","اثبت لفترة قصيرة مع التنفس الطبيعي.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%AB%D8%A7%D8%A8%D8%AA%20isometric%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ضغط كف إلى كف","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","من دون أدوات","اضغط الكفين برفق أمام الصدر.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%83%D9%81%20%D8%A5%D9%84%D9%89%20%D9%83%D9%81%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد كوع بالتبادل","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","بدّل الذراعين مع تحكم.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D9%83%D9%88%D8%B9%20%D8%A8%D8%A7%D9%84%D8%AA%D8%A8%D8%A7%D8%AF%D9%84%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("ضغط مائل على الحائط","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","حافظ على خط الجسم أثناء الدفع.","https://www.youtube.com/results?search_query=%D8%B6%D8%BA%D8%B7%20%D9%85%D8%A7%D8%A6%D9%84%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد مطاط جالس","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","اجلس باستقامة وثبّت العضد.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%AC%D8%A7%D9%84%D8%B3%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("مد مطاط بقبضة محايدة","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","لا تثنِ الرسغ أثناء الحركة.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A8%D9%82%D8%A8%D8%B6%D8%A9%20%D9%85%D8%AD%D8%A7%D9%8A%D8%AF%D8%A9%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("فتح الذراع ثم المد","الترايسبس","الترايسبس","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرك الكوع ببطء دون رفع الكتف.","https://www.youtube.com/results?search_query=%D9%81%D8%AA%D8%AD%20%D8%A7%D9%84%D8%B0%D8%B1%D8%A7%D8%B9%20%D8%AB%D9%85%20%D8%A7%D9%84%D9%85%D8%AF%20%D8%A7%D9%84%D8%AA%D8%B1%D8%A7%D9%8A%D8%B3%D8%A8%D8%B3%20exercise%20demonstration"),
    EPExercise("جلوس ووقوف من كرسي","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","كرسي ثابت","اجلس وانهض بتحكم مع توجيه الركبتين للأمام.","https://www.youtube.com/results?search_query=%D8%AC%D9%84%D9%88%D8%B3%20%D9%88%D9%88%D9%82%D9%88%D9%81%20%D9%85%D9%86%20%D9%83%D8%B1%D8%B3%D9%8A%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("سكوات إلى كرسي","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","كرسي ثابت","المس المقعد بخفة ثم قف دون اندفاع.","https://www.youtube.com/results?search_query=%D8%B3%D9%83%D9%88%D8%A7%D8%AA%20%D8%A5%D9%84%D9%89%20%D9%83%D8%B1%D8%B3%D9%8A%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("اندفاع ثابت قصير","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","استخدم مدى قصيرًا ودعمًا للتوازن عند الحاجة.","https://www.youtube.com/results?search_query=%D8%A7%D9%86%D8%AF%D9%81%D8%A7%D8%B9%20%D8%AB%D8%A7%D8%A8%D8%AA%20%D9%82%D8%B5%D9%8A%D8%B1%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("اندفاع جانبي صغير","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","تحرك جانبًا بمدى مريح مع ثبات القدم.","https://www.youtube.com/results?search_query=%D8%A7%D9%86%D8%AF%D9%81%D8%A7%D8%B9%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%20%D8%B5%D8%BA%D9%8A%D8%B1%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("صعود درجة منخفضة","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","درجة ثابتة","استخدم درجة منخفضة غير زلقة.","https://www.youtube.com/results?search_query=%D8%B5%D8%B9%D9%88%D8%AF%20%D8%AF%D8%B1%D8%AC%D8%A9%20%D9%85%D9%86%D8%AE%D9%81%D8%B6%D8%A9%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("نزول متحكم من درجة","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","درجة منخفضة","انزل ببطء مع الاستناد عند الحاجة.","https://www.youtube.com/results?search_query=%D9%86%D8%B2%D9%88%D9%84%20%D9%85%D8%AA%D8%AD%D9%83%D9%85%20%D9%85%D9%86%20%D8%AF%D8%B1%D8%AC%D8%A9%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("رفع الركبة واقفًا","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط للتوازن","ارفع ركبة واحدة ثم بدّل دون ميل الجذع.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%A9%20%D9%88%D8%A7%D9%82%D9%81%D9%8B%D8%A7%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("مد الركبة جالسًا","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","كرسي ثابت","افرد الركبة ببطء دون إضافة وزن.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%A9%20%D8%AC%D8%A7%D9%84%D8%B3%D9%8B%D8%A7%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("ثني الركبة واقفًا","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط للتوازن","اثنِ الركبة للخلف ضمن مدى مريح.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%A9%20%D9%88%D8%A7%D9%82%D9%81%D9%8B%D8%A7%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("سكوات واسع خفيف","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","اجعل الركبتين باتجاه أصابع القدم.","https://www.youtube.com/results?search_query=%D8%B3%D9%83%D9%88%D8%A7%D8%AA%20%D9%88%D8%A7%D8%B3%D8%B9%20%D8%AE%D9%81%D9%8A%D9%81%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("سكوات جزئي","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","استخدم مدى قصيرًا مع تحكم.","https://www.youtube.com/results?search_query=%D8%B3%D9%83%D9%88%D8%A7%D8%AA%20%D8%AC%D8%B2%D8%A6%D9%8A%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("خطوات جانبية","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","خطوات صغيرة مع ثبات الركبتين.","https://www.youtube.com/results?search_query=%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%D8%A9%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("مشي الكعبين","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","امشِ خطوات قصيرة مع رفع مقدمة القدم.","https://www.youtube.com/results?search_query=%D9%85%D8%B4%D9%8A%20%D8%A7%D9%84%D9%83%D8%B9%D8%A8%D9%8A%D9%86%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("مشي أطراف الأصابع","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","تحرك ببطء قرب حائط للتوازن.","https://www.youtube.com/results?search_query=%D9%85%D8%B4%D9%8A%20%D8%A3%D8%B7%D8%B1%D8%A7%D9%81%20%D8%A7%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("توازن رجل واحدة","الرجلان","الرجلان","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط قريب","اثبت قرب دعم ثابت ولا تغلق عينيك.","https://www.youtube.com/results?search_query=%D8%AA%D9%88%D8%A7%D8%B2%D9%86%20%D8%B1%D8%AC%D9%84%20%D9%88%D8%A7%D8%AD%D8%AF%D8%A9%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%D8%A7%D9%86%20exercise%20demonstration"),
    EPExercise("مفصلة الورك بالعصا","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","عصا خفيفة","حافظ على ثلاث نقاط تماس وتعلم دفع الورك للخلف.","https://www.youtube.com/results?search_query=%D9%85%D9%81%D8%B5%D9%84%D8%A9%20%D8%A7%D9%84%D9%88%D8%B1%D9%83%20%D8%A8%D8%A7%D9%84%D8%B9%D8%B5%D8%A7%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("جسر الحوض مع توقف","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","توقف لحظة بالأعلى دون تقويس الظهر.","https://www.youtube.com/results?search_query=%D8%AC%D8%B3%D8%B1%20%D8%A7%D9%84%D8%AD%D9%88%D8%B6%20%D9%85%D8%B9%20%D8%AA%D9%88%D9%82%D9%81%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("فتح الورك واقفًا","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط للتوازن","حرّك الرجل للخارج دون تدوير الحوض.","https://www.youtube.com/results?search_query=%D9%81%D8%AA%D8%AD%20%D8%A7%D9%84%D9%88%D8%B1%D9%83%20%D9%88%D8%A7%D9%82%D9%81%D9%8B%D8%A7%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("مد الورك للخلف","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط للتوازن","مد الرجل للخلف بمدى صغير مع ثبات الجذع.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%A7%D9%84%D9%88%D8%B1%D9%83%20%D9%84%D9%84%D8%AE%D9%84%D9%81%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("قوقعة المحار Clamshell","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ابقَ القدمين متلامستين وافتح الركبة العليا.","https://www.youtube.com/results?search_query=%D9%82%D9%88%D9%82%D8%B9%D8%A9%20%D8%A7%D9%84%D9%85%D8%AD%D8%A7%D8%B1%20Clamshell%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("جسر الحوض مع ضغط الركبتين","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وسادة صغيرة","اضغط الوسادة برفق أثناء رفع الحوض.","https://www.youtube.com/results?search_query=%D8%AC%D8%B3%D8%B1%20%D8%A7%D9%84%D8%AD%D9%88%D8%B6%20%D9%85%D8%B9%20%D8%B6%D8%BA%D8%B7%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%AA%D9%8A%D9%86%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("جسر الحوض مع إبعاد الركبتين","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط خفيف اختياري","حافظ على الركبتين بمحاذاة القدمين.","https://www.youtube.com/results?search_query=%D8%AC%D8%B3%D8%B1%20%D8%A7%D9%84%D8%AD%D9%88%D8%B6%20%D9%85%D8%B9%20%D8%A5%D8%A8%D8%B9%D8%A7%D8%AF%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%AA%D9%8A%D9%86%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("سحب كعب على الأرض","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","منشفة وأرضية مناسبة","اسحب الكعب ببطء دون إجهاد.","https://www.youtube.com/results?search_query=%D8%B3%D8%AD%D8%A8%20%D9%83%D8%B9%D8%A8%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%A3%D8%B1%D8%B6%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("ثني خلفية الفخذ واقفًا","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط للتوازن","اثنِ الركبة ببطء مع ثبات الفخذ.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20%D8%A7%D9%84%D9%81%D8%AE%D8%B0%20%D9%88%D8%A7%D9%82%D9%81%D9%8B%D8%A7%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("ركلة خلفية قصيرة","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","لا تقوس أسفل الظهر عند مد الرجل.","https://www.youtube.com/results?search_query=%D8%B1%D9%83%D9%84%D8%A9%20%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20%D9%82%D8%B5%D9%8A%D8%B1%D8%A9%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("رفع رجل جانبي مستلقٍ","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حافظ على الحوض ثابتًا.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%B1%D8%AC%D9%84%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%20%D9%85%D8%B3%D8%AA%D9%84%D9%82%D9%8D%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("جسر قصير المدى","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ارفع الحوض قليلًا إذا كان المدى الكامل غير مريح.","https://www.youtube.com/results?search_query=%D8%AC%D8%B3%D8%B1%20%D9%82%D8%B5%D9%8A%D8%B1%20%D8%A7%D9%84%D9%85%D8%AF%D9%89%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("مفصلة الورك إلى الحائط","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","ادفع الورك للخلف حتى يلامس الحائط بلطف.","https://www.youtube.com/results?search_query=%D9%85%D9%81%D8%B5%D9%84%D8%A9%20%D8%A7%D9%84%D9%88%D8%B1%D9%83%20%D8%A5%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("خطوة خلفية خفيفة","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ارجع خطوة قصيرة مع ثبات التوازن.","https://www.youtube.com/results?search_query=%D8%AE%D8%B7%D9%88%D8%A9%20%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("توازن مع مد الرجل للخلف","الأرداف والخلفية","الأرداف والخلفية","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط قريب","حافظ على الجذع مستقرًا ومد الرجل قليلًا.","https://www.youtube.com/results?search_query=%D8%AA%D9%88%D8%A7%D8%B2%D9%86%20%D9%85%D8%B9%20%D9%85%D8%AF%20%D8%A7%D9%84%D8%B1%D8%AC%D9%84%20%D9%84%D9%84%D8%AE%D9%84%D9%81%20%D8%A7%D9%84%D8%A3%D8%B1%D8%AF%D8%A7%D9%81%20%D9%88%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20exercise%20demonstration"),
    EPExercise("تنفس بطني مع شد لطيف","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","تنفس طبيعيًا مع شد خفيف للجذع دون حبس النفس.","https://www.youtube.com/results?search_query=%D8%AA%D9%86%D9%81%D8%B3%20%D8%A8%D8%B7%D9%86%D9%8A%20%D9%85%D8%B9%20%D8%B4%D8%AF%20%D9%84%D8%B7%D9%8A%D9%81%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("بلانك على الحائط","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","اجعل الجسم خطًا مستقيمًا وابدأ بوقت قصير.","https://www.youtube.com/results?search_query=%D8%A8%D9%84%D8%A7%D9%86%D9%83%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("بلانك مرتفع","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","سطح ثابت","ضع اليدين على سطح ثابت لتقليل الصعوبة.","https://www.youtube.com/results?search_query=%D8%A8%D9%84%D8%A7%D9%86%D9%83%20%D9%85%D8%B1%D8%AA%D9%81%D8%B9%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("بلانك على الركبتين","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حافظ على الجذع مستقيمًا دون هبوط الحوض.","https://www.youtube.com/results?search_query=%D8%A8%D9%84%D8%A7%D9%86%D9%83%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%AA%D9%8A%D9%86%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("ديد باج بذراعين","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرك الذراعين فقط مع ثبات الجذع.","https://www.youtube.com/results?search_query=%D8%AF%D9%8A%D8%AF%20%D8%A8%D8%A7%D8%AC%20%D8%A8%D8%B0%D8%B1%D8%A7%D8%B9%D9%8A%D9%86%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("ديد باج بالساقين","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرك ساقًا واحدة في كل مرة ضمن مدى مريح.","https://www.youtube.com/results?search_query=%D8%AF%D9%8A%D8%AF%20%D8%A8%D8%A7%D8%AC%20%D8%A8%D8%A7%D9%84%D8%B3%D8%A7%D9%82%D9%8A%D9%86%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("بيرد دوج بذراع واحدة","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","مد ذراعًا واحدة دون تدوير الجذع.","https://www.youtube.com/results?search_query=%D8%A8%D9%8A%D8%B1%D8%AF%20%D8%AF%D9%88%D8%AC%20%D8%A8%D8%B0%D8%B1%D8%A7%D8%B9%20%D9%88%D8%A7%D8%AD%D8%AF%D8%A9%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("بيرد دوج برجل واحدة","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","مد رجلًا واحدة مع ثبات الحوض.","https://www.youtube.com/results?search_query=%D8%A8%D9%8A%D8%B1%D8%AF%20%D8%AF%D9%88%D8%AC%20%D8%A8%D8%B1%D8%AC%D9%84%20%D9%88%D8%A7%D8%AD%D8%AF%D8%A9%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("بلانك جانبي على الركبة","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","استخدم الركبة السفلية للدعم.","https://www.youtube.com/results?search_query=%D8%A8%D9%84%D8%A7%D9%86%D9%83%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%A9%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("لمس الكعبين","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرك الجذع جانبيًا بمدى صغير دون شد الرقبة.","https://www.youtube.com/results?search_query=%D9%84%D9%85%D8%B3%20%D8%A7%D9%84%D9%83%D8%B9%D8%A8%D9%8A%D9%86%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("رفع ركبة جالسًا","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","كرسي ثابت","ارفع ركبة ثم الأخرى مع الجلوس باستقامة.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%B1%D9%83%D8%A8%D8%A9%20%D8%AC%D8%A7%D9%84%D8%B3%D9%8B%D8%A7%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("مسيرة الجسر","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حافظ على الحوض ثابتًا وبدّل رفع القدمين.","https://www.youtube.com/results?search_query=%D9%85%D8%B3%D9%8A%D8%B1%D8%A9%20%D8%A7%D9%84%D8%AC%D8%B3%D8%B1%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("مقاومة دوران بالمطاط","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","قاوم الدوران بمدى صغير مع ثبات القدمين.","https://www.youtube.com/results?search_query=%D9%85%D9%82%D8%A7%D9%88%D9%85%D8%A9%20%D8%AF%D9%88%D8%B1%D8%A7%D9%86%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("تثبيت الجذع واقفًا","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","شد الجذع برفق مع استمرار التنفس.","https://www.youtube.com/results?search_query=%D8%AA%D8%AB%D8%A8%D9%8A%D8%AA%20%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20%D9%88%D8%A7%D9%82%D9%81%D9%8B%D8%A7%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("انزلاق كعب مستلقٍ","البطن والجذع","البطن والجذع","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرّك الكعب للأمام والخلف مع ثبات الحوض.","https://www.youtube.com/results?search_query=%D8%A7%D9%86%D8%B2%D9%84%D8%A7%D9%82%20%D9%83%D8%B9%D8%A8%20%D9%85%D8%B3%D8%AA%D9%84%D9%82%D9%8D%20%D8%A7%D9%84%D8%A8%D8%B7%D9%86%20%D9%88%D8%A7%D9%84%D8%AC%D8%B0%D8%B9%20exercise%20demonstration"),
    EPExercise("رفع كعب على الحائط","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط","استند بخفة وارفع الكعبين ببطء.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D9%83%D8%B9%D8%A8%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("رفع مقدمة القدم","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط للتوازن","ارفع أصابع القدم مع بقاء الكعبين على الأرض.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D9%85%D9%82%D8%AF%D9%85%D8%A9%20%D8%A7%D9%84%D9%82%D8%AF%D9%85%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("مشي جانبي خفيف","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","خطوات جانبية قصيرة دون سرعة عالية.","https://www.youtube.com/results?search_query=%D9%85%D8%B4%D9%8A%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%20%D8%AE%D9%81%D9%8A%D9%81%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("مشي في المكان","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","ابدأ بإيقاع مريح وتوقف عند التعب.","https://www.youtube.com/results?search_query=%D9%85%D8%B4%D9%8A%20%D9%81%D9%8A%20%D8%A7%D9%84%D9%85%D9%83%D8%A7%D9%86%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("خطوات أمامية وخلفية","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","تحرك بخطوات صغيرة ومنتظمة.","https://www.youtube.com/results?search_query=%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%20%D8%A3%D9%85%D8%A7%D9%85%D9%8A%D8%A9%20%D9%88%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("رفع كعب جالس","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","كرسي ثابت","ارفع الكعبين ببطء مع ثبات مقدمة القدم.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D9%83%D8%B9%D8%A8%20%D8%AC%D8%A7%D9%84%D8%B3%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("ثبات على أطراف الأصابع","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط قريب","اثبت لثوانٍ قليلة مع دعم التوازن.","https://www.youtube.com/results?search_query=%D8%AB%D8%A8%D8%A7%D8%AA%20%D8%B9%D9%84%D9%89%20%D8%A3%D8%B7%D8%B1%D8%A7%D9%81%20%D8%A7%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("تحريك الكاحل دوائر","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","حرك الكاحل في دوائر بطيئة.","https://www.youtube.com/results?search_query=%D8%AA%D8%AD%D8%B1%D9%8A%D9%83%20%D8%A7%D9%84%D9%83%D8%A7%D8%AD%D9%84%20%D8%AF%D9%88%D8%A7%D8%A6%D8%B1%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("ثني الكاحل بالمطاط","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","حرك القدم دون شد زائد.","https://www.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%A7%D9%84%D9%83%D8%A7%D8%AD%D9%84%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("مد الكاحل بالمطاط","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","شريط مقاومة خفيف","ادفع مقدمة القدم بعيدًا بتحكم.","https://www.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%A7%D9%84%D9%83%D8%A7%D8%AD%D9%84%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("مشي خفيف متدرج","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","ابدأ بمدة قصيرة وزد فقط حسب الراحة.","https://www.youtube.com/results?search_query=%D9%85%D8%B4%D9%8A%20%D8%AE%D9%81%D9%8A%D9%81%20%D9%85%D8%AA%D8%AF%D8%B1%D8%AC%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("خطوات جانبية فوق خط","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","خط أرضي","تجاوز خطًا على الأرض دون قفز.","https://www.youtube.com/results?search_query=%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%20%D8%AC%D8%A7%D9%86%D8%A8%D9%8A%D8%A9%20%D9%81%D9%88%D9%82%20%D8%AE%D8%B7%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("رفع الركبة بالتبادل ببطء","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","وزن الجسم","امشِ في المكان مع رفع بسيط للركبة.","https://www.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%B1%D9%83%D8%A8%D8%A9%20%D8%A8%D8%A7%D9%84%D8%AA%D8%A8%D8%A7%D8%AF%D9%84%20%D8%A8%D8%A8%D8%B7%D8%A1%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("توازن الكاحل","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","حائط قريب","اثبت على قدمين ثم جرّب نقل الوزن بلطف.","https://www.youtube.com/results?search_query=%D8%AA%D9%88%D8%A7%D8%B2%D9%86%20%D8%A7%D9%84%D9%83%D8%A7%D8%AD%D9%84%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("حركة قدم سريعة منخفضة","السمانة والتحمل","السمانة والتحمل","اختيار واحد: 1–2 × 6–10 حسب الراحة","60–90 ثانية","مساحة آمنة","خطوات قصيرة دون قفز أو إجهاد.","https://www.youtube.com/results?search_query=%D8%AD%D8%B1%D9%83%D8%A9%20%D9%82%D8%AF%D9%85%20%D8%B3%D8%B1%D9%8A%D8%B9%D8%A9%20%D9%85%D9%86%D8%AE%D9%81%D8%B6%D8%A9%20%D8%A7%D9%84%D8%B3%D9%85%D8%A7%D9%86%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%AD%D9%85%D9%84%20exercise%20demonstration"),
    EPExercise("ثني الرسغ للأعلى","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","اسند الساعد وحرك الرسغ للأعلى بمدى مريح.","https://m.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%A7%D9%84%D8%B1%D8%B3%D8%BA%20%D9%84%D9%84%D8%A3%D8%B9%D9%84%D9%89%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("ثني الرسغ للأسفل","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","اسند الساعد وحرك الرسغ للأسفل دون ألم.","https://m.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%A7%D9%84%D8%B1%D8%B3%D8%BA%20%D9%84%D9%84%D8%A3%D8%B3%D9%81%D9%84%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("دوائر الرسغ","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","حرّك الرسغ في دوائر صغيرة وبطيئة.","https://m.youtube.com/results?search_query=%D8%AF%D9%88%D8%A7%D8%A6%D8%B1%20%D8%A7%D9%84%D8%B1%D8%B3%D8%BA%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("تدوير الساعد للداخل","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","زجاجة خفيفة جدًا","اثبت المرفق ولف الساعد ببطء.","https://m.youtube.com/results?search_query=%D8%AA%D8%AF%D9%88%D9%8A%D8%B1%20%D8%A7%D9%84%D8%B3%D8%A7%D8%B9%D8%AF%20%D9%84%D9%84%D8%AF%D8%A7%D8%AE%D9%84%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("تدوير الساعد للخارج","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","زجاجة خفيفة جدًا","حافظ على المرفق ثابتًا ومدى مريح.","https://m.youtube.com/results?search_query=%D8%AA%D8%AF%D9%88%D9%8A%D8%B1%20%D8%A7%D9%84%D8%B3%D8%A7%D8%B9%D8%AF%20%D9%84%D9%84%D8%AE%D8%A7%D8%B1%D8%AC%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("عصر كرة إسفنجية","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","كرة لينة","اضغط الكرة برفق ثم أرخِ الأصابع.","https://m.youtube.com/results?search_query=%D8%B9%D8%B5%D8%B1%20%D9%83%D8%B1%D8%A9%20%D8%A5%D8%B3%D9%81%D9%86%D8%AC%D9%8A%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("عصر منشفة","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","منشفة","اعصر المنشفة بلطف دون شد زائد.","https://m.youtube.com/results?search_query=%D8%B9%D8%B5%D8%B1%20%D9%85%D9%86%D8%B4%D9%81%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("فتح الأصابع بالمطاط","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","شريط مطاط خفيف","افتح الأصابع ببطء ثم أعدها بتحكم.","https://m.youtube.com/results?search_query=%D9%81%D8%AA%D8%AD%20%D8%A7%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20%D8%A8%D8%A7%D9%84%D9%85%D8%B7%D8%A7%D8%B7%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("مد الأصابع دون مقاومة","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","افتح الأصابع وأرخها بإيقاع منتظم.","https://m.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%A7%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20%D8%AF%D9%88%D9%86%20%D9%85%D9%82%D8%A7%D9%88%D9%85%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("ثبات قبضة خفيف","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","كرة لينة","اثبت على ضغط خفيف لثوانٍ مع التنفس الطبيعي.","https://m.youtube.com/results?search_query=%D8%AB%D8%A8%D8%A7%D8%AA%20%D9%82%D8%A8%D8%B6%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("ثني الرسغ بزجاجة خفيفة","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","زجاجة ماء خفيفة","اسند الساعد على سطح ثابت ولا تستخدم وزنًا ثقيلًا.","https://m.youtube.com/results?search_query=%D8%AB%D9%86%D9%8A%20%D8%A7%D9%84%D8%B1%D8%B3%D8%BA%20%D8%A8%D8%B2%D8%AC%D8%A7%D8%AC%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("مد الرسغ بزجاجة خفيفة","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","زجاجة ماء خفيفة","استخدم مقاومة بسيطة جدًا وتحكم في العودة.","https://m.youtube.com/results?search_query=%D9%85%D8%AF%20%D8%A7%D9%84%D8%B1%D8%B3%D8%BA%20%D8%A8%D8%B2%D8%AC%D8%A7%D8%AC%D8%A9%20%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("قبضة منشفة بالتبادل","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","منشفة","اعصر ثم أرخِ كل يد بالتبادل.","https://m.youtube.com/results?search_query=%D9%82%D8%A8%D8%B6%D8%A9%20%D9%85%D9%86%D8%B4%D9%81%D8%A9%20%D8%A8%D8%A7%D9%84%D8%AA%D8%A8%D8%A7%D8%AF%D9%84%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("لمس الإبهام للأصابع","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","المس كل إصبع بالإبهام ببطء.","https://m.youtube.com/results?search_query=%D9%84%D9%85%D8%B3%20%D8%A7%D9%84%D8%A5%D8%A8%D9%87%D8%A7%D9%85%20%D9%84%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("رفع الأصابع على الحائط","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","حائط","ضع راحة اليد على الحائط وارفع الأصابع بالتتابع.","https://m.youtube.com/results?search_query=%D8%B1%D9%81%D8%B9%20%D8%A7%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D8%AD%D8%A7%D8%A6%D8%B7%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("دوران المطرقة الخفيفة","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","أداة خفيفة قصيرة","أمسك أداة خفيفة من المنتصف ولفها ضمن مدى صغير.","https://m.youtube.com/results?search_query=%D8%AF%D9%88%D8%B1%D8%A7%D9%86%20%D8%A7%D9%84%D9%85%D8%B7%D8%B1%D9%82%D8%A9%20%D8%A7%D9%84%D8%AE%D9%81%D9%8A%D9%81%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("ثبات الرسغ المحايد","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","حافظ على الرسغ مستقيمًا أثناء قبضة خفيفة.","https://m.youtube.com/results?search_query=%D8%AB%D8%A8%D8%A7%D8%AA%20%D8%A7%D9%84%D8%B1%D8%B3%D8%BA%20%D8%A7%D9%84%D9%85%D8%AD%D8%A7%D9%8A%D8%AF%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("إطالة الساعد الأمامية","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","مد الذراع واسحب الأصابع برفق حتى تشعر بتمدد خفيف.","https://m.youtube.com/results?search_query=%D8%A5%D8%B7%D8%A7%D9%84%D8%A9%20%D8%A7%D9%84%D8%B3%D8%A7%D8%B9%D8%AF%20%D8%A7%D9%84%D8%A3%D9%85%D8%A7%D9%85%D9%8A%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("إطالة الساعد الخلفية","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","وزن الجسم","اثنِ الرسغ برفق مع استقامة المرفق دون ألم.","https://m.youtube.com/results?search_query=%D8%A5%D8%B7%D8%A7%D9%84%D8%A9%20%D8%A7%D9%84%D8%B3%D8%A7%D8%B9%D8%AF%20%D8%A7%D9%84%D8%AE%D9%84%D9%81%D9%8A%D8%A9%20forearm%20wrist%20grip%20exercise%20demonstration"),
    EPExercise("نقل الكرة بين الأصابع","الساعد والقبضة","عضلات الساعد والرسغ والقبضة","اختيار واحد: 1–2 × 6–10 حسب الراحة","45–60 ثانية","كرة صغيرة لينة","مرر الكرة بين الأصابع ببطء لتحسين التحكم.","https://m.youtube.com/results?search_query=%D9%86%D9%82%D9%84%20%D8%A7%D9%84%D9%83%D8%B1%D8%A9%20%D8%A8%D9%8A%D9%86%20%D8%A7%D9%84%D8%A3%D8%B5%D8%A7%D8%A8%D8%B9%20forearm%20wrist%20grip%20exercise%20demonstration")
)

private data class EPSkill(val name: String, val purpose: String, val cue: String)

private val EPPositionNames = listOf("حارس المرمى", "قلب الدفاع", "الظهير", "الارتكاز الدفاعي", "وسط الملعب", "وسط محوري", "وسط هجومي", "الجناح", "المهاجم")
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
        EPSkill("العودة للتمركز", "الاستعداد للمحاولة التالية", "بعد التصدي ارجع إلى وضع الاستعداد بسرعة متزنة."),
        EPSkill("خطوة الضبط قبل التسديد", "تجهيز التوازن قبل الحركة", "خطوات قصيرة ومتزنة مع إبقاء العين على الكرة."),
        EPSkill("التصدي بالقدم", "إغلاق التسديدات القريبة", "استخدمها فقط عندما تكون المسافة قصيرة ولا تسمح بوضع اليدين."),
        EPSkill("توجيه الكرة بعيدًا عن العمق", "تقليل فرصة المتابعة", "وجّه التصدي إلى مساحة جانبية آمنة بدل إعادة الكرة للمنتصف."),
        EPSkill("التمرير الطويل بالقدم", "تجاوز خط الضغط", "ارفع الرأس وحدد زميلًا ومساحة قبل تنفيذ التمريرة."),
        EPSkill("التمرير بباطن القدم", "بناء اللعب القصير", "افتح الجسم نحو الجهة المقصودة وثبّت قدم الارتكاز."),
        EPSkill("التحرك مع الكرة العرضية", "اختيار نقطة الالتقاط", "راقب مسار الكرة والزحام وتواصل مع المدافعين."),
        EPSkill("التعامل مع الكرة المرتدة", "الاستعداد للمحاولة الثانية", "بعد التصدي استعد بسرعة مع الحفاظ على التوازن."),
        EPSkill("الخروج من المرمى", "حماية المساحة خلف الدفاع", "اتخذ القرار مبكرًا ولا تندفع إذا لم تكن أولًا للكرة."),
        EPSkill("التمركز أمام التسديد", "تقليل زاوية المرمى", "عدّل موقعك وفق مكان الكرة والمسافة إلى المهاجم."),
        EPSkill("توزيع اللعب تحت الضغط", "اختيار الحل الآمن", "استخدم تمريرة قصيرة آمنة إذا كان الخيار الطويل غير واضح."),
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
        EPSkill("تنظيم الخط", "الحفاظ على المسافات", "تحرك مع زملائك كوحدة واحدة وبإشارات واضحة."),
        EPSkill("التحرك مع خط التسلل", "تنظيم عمق الخط الخلفي", "راقب الكرة وآخر مدافع وتحرك كوحدة مع زملائك."),
        EPSkill("توجيه المهاجم للطرف", "إبعاد الخطر عن العمق", "حافظ على مسافة مناسبة وأغلق الطريق المباشر للمرمى."),
        EPSkill("اعتراض التمريرة الأرضية", "قطع مسار الكرة", "راقب جسم الممرر وتحرك إلى المسار دون اندفاع."),
        EPSkill("استلام تحت الضغط", "الاحتفاظ بخيار التمرير", "افحص كتفك قبل وصول الكرة وافتح جسمك."),
        EPSkill("التمرير إلى الارتكاز", "تجاوز أول خط ضغط", "مرر عندما يكون زميلك ظاهرًا وخط التمرير آمنًا."),
        EPSkill("تغيير جهة اللعب الطويل", "استغلال المساحة البعيدة", "ارفع الرأس وحدد مساحة وزميلًا قبل التمرير."),
        EPSkill("التغطية خلف الشريك", "حماية العمق", "اترك مسافة تسمح لك بالتدخل إذا تم تجاوز زميلك."),
        EPSkill("التحرك لمساندة الظهير", "إغلاق الطرف", "تحرك قطريًا مع متابعة لاعب الوسط المنافس."),
        EPSkill("إبعاد الكرة بالرأس", "إبعاد الخطر بأمان", "استخدم توقيتًا مناسبًا وتجنب الالتحام غير الآمن."),
        EPSkill("بدء الهجمة بعد الاسترجاع", "الانتقال الهادئ للهجوم", "أول نظرة للأمام ثم اختر تمريرة واضحة."),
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
        EPSkill("التبديل مع الجناح", "تدوير المراكز", "اتفق على الإشارة والتوقيت قبل تبادل المواقع."),
        EPSkill("استلام على القدم البعيدة", "الخروج من ضغط الخط", "وجّه جسمك للملعب واستقبل بالقدم الأبعد عن المنافس."),
        EPSkill("التمرير من لمسة للداخل", "تسريع تدوير اللعب", "حدد لاعب الوسط قبل الاستلام ومرر بوزن مناسب."),
        EPSkill("التداخل مع الجناح", "خلق مساحة على الطرف", "ابدأ التحرك عندما يثبت الجناح المدافع بالكرة."),
        EPSkill("التحرك للعمق", "دعم لاعب الوسط", "ادخل للمساحة الداخلية فقط مع وجود تغطية خلفك."),
        EPSkill("إغلاق زاوية العرضية", "منع الإرسال السهل", "اقترب بتوازن وابقَ بين المنافس والمرمى."),
        EPSkill("تغطية القائم البعيد", "حماية المنطقة العكسية", "راقب الجناح القادم ولا تتابع الكرة وحدها."),
        EPSkill("التمرير القطري للأمام", "تجاوز ضغط الطرف", "ابحث عن لاعب بين الخطوط قبل تنفيذ التمريرة."),
        EPSkill("التمرير للخلف من خط النهاية", "صناعة فرصة منظمة", "ارفع رأسك وحدد زميلًا قادمًا قبل التمرير."),
        EPSkill("الاستلام ثم تغيير الاتجاه", "كسر ضغط المنافس", "استخدم لمسة أولى نحو المساحة المتاحة."),
        EPSkill("التحول السريع للدفاع", "استعادة التمركز", "بعد فقد الكرة تحرك نحو العمق أولًا ثم الطرف."),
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
        EPSkill("التغطية والتحول", "حماية المساحة", "وازن بين دعم الهجوم وتأمين العمق."),
        EPSkill("المسح البصري مرتين", "تحديث المعلومات قبل الاستلام", "انظر حولك قبل وصول الكرة ومرة أخرى أثناء تحركها."),
        EPSkill("الاستلام بالقدم البعيدة", "فتح زاوية اللعب", "اجعل جسمك جانبيًا لتظهر لك خيارات أكثر."),
        EPSkill("التمرير القصير المتدرج", "الحفاظ على الإيقاع", "اضبط قوة التمريرة على مسافة الزميل وسرعته."),
        EPSkill("التمرير القطري بين الخطوط", "تجاوز ضغط الوسط", "ابحث عن نافذة تمرير واضحة ولا تمرر عبر لاعب منافس."),
        EPSkill("التمرير الطويل لتغيير الجهة", "نقل اللعب للمساحة", "ثبت قدم الارتكاز ووجّه الكرة نحو زميل واضح."),
        EPSkill("الحماية بالدوران", "الخروج من ضغط الظهر", "استخدم الجسم لحجب المنافس دون دفع أو مسك."),
        EPSkill("التحرك بعد التمرير", "صناعة زاوية جديدة", "لا تتوقف بعد التمرير؛ تحرك لمكان يمكن استقبال الكرة فيه."),
        EPSkill("التمركز خلف خط الضغط", "توفير خيار أمامي", "تحرك خارج ظل المنافس لتكون مرئيًا للممرر."),
        EPSkill("التحكم بإيقاع اللعب", "اختيار سرعة الهجمة", "استخدم التمرير الآمن عندما لا تتوفر فرصة تقدم واضحة."),
        EPSkill("التغطية أمام قلبي الدفاع", "حماية المساحة المركزية", "ابقَ على مسافة تسمح لك بقطع التمريرة ومساندة زملائك."),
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
        EPSkill("اللعب مع الظهير", "صناعة تفوق 2 ضد 1", "استخدم تمريرة قصيرة ثم تحرك لاستلامها."),
        EPSkill("اللمسة الأولى على الخط", "الانطلاق في المساحة الخارجية", "وجّه الكرة أمامك مع إبقاء الرأس مرفوعًا."),
        EPSkill("اللمسة الأولى للداخل", "فتح مسار التمرير أو التسديد", "استقبل نحو المساحة الداخلية إذا كانت خالية."),
        EPSkill("تغيير السرعة", "كسب خطوة على المدافع", "بدّل الإيقاع بعد الخداع بدل الاعتماد على السرعة فقط."),
        EPSkill("سحب الكرة للخلف", "خلق مساحة للقرار", "استخدمها عندما يغلق المدافع طريق التقدم."),
        EPSkill("مراوغة بلمستين", "تجاوز المنافس ببساطة", "غيّر اتجاه الكرة ثم انطلق في المساحة المتاحة."),
        EPSkill("تمرير وانطلاق", "تجاوز الرقابة بالتعاون", "مرر لزميل قريب وتحرك فورًا لاستلام الكرة."),
        EPSkill("العرضية المبكرة", "استغلال تحرك المهاجم", "ارفع الرأس قبل إرسال الكرة واختر منطقة مناسبة."),
        EPSkill("التمرير الأرضي للخلف", "خلق فرصة من الطرف", "مرر إلى مساحة أمام لاعب قادم بدل تمريرة عشوائية."),
        EPSkill("التحرك خلف الظهير", "استقبال تمريرة بينية", "غيّر توقيت الانطلاق وابقَ منتبهًا لخط الدفاع."),
        EPSkill("الضغط بزاوية", "توجيه بناء الخصم", "اقترب من حامل الكرة بما يغلق خيار التمرير الداخلي."),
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
        EPSkill("التحرك للقائم القريب والبعيد", "تنويع التمركز", "غيّر نقطة الوصول وفق مكان الكرة وزميلك."),
        EPSkill("التحرك عكس اتجاه المدافع", "خلق مساحة للاستلام", "ابتعد خطوة ثم غيّر الاتجاه عند تحرك زميلك للتمرير."),
        EPSkill("الاستلام تحت الرقابة", "ربط اللعب بالوسط", "استخدم الجسم لحماية الكرة ومرر للخيار الأقرب."),
        EPSkill("اللمسة الأولى بعيدًا عن المدافع", "تهيئة الهجمة التالية", "وجّه الكرة إلى المساحة الآمنة قبل وصول المنافس."),
        EPSkill("التمرير الحائطي", "التقدم مع زميل", "مرر ثم تحرك إلى مساحة تسمح بإعادة الكرة."),
        EPSkill("التحرك للقائم القريب", "الوصول إلى العرضية", "ابدأ الحركة بتوقيت مناسب وراقب مسار الكرة."),
        EPSkill("التحرك للقائم البعيد", "استغلال المساحة الخلفية", "ابتعد عن ازدحام المدافعين ثم تحرك نحو المساحة المفتوحة."),
        EPSkill("التمويه قبل الاستلام", "إرباك مراقبة المدافع", "غيّر سرعتك واتجاهك دون دفع أو احتكاك غير ضروري."),
        EPSkill("الضغط على حامل الكرة", "بدء الضغط الجماعي", "اضغط بزاوية تجعل التمرير إلى جهة محددة أصعب."),
        EPSkill("الاستلام بين قلبَي الدفاع", "الظهور في مساحة ضيقة", "تحرك باستمرار وافحص موقع المدافعين قبل طلب الكرة."),
        EPSkill("التمرير للخلف من العمق", "إشراك لاعب الوسط", "ثبّت المدافع ثم مرر لزميل قادم من الخلف."),
    ),
    "الارتكاز الدفاعي" to listOf(
        EPSkill("المسح خلف الكتف", "معرفة الضغط القادم", "افحص الجهتين قبل استلام الكرة."),
        EPSkill("التمركز أمام قلبي الدفاع", "حماية العمق", "ابقَ بين الكرة والمنطقة المركزية الخطرة."),
        EPSkill("الاستلام تحت ضغط الظهر", "الخروج بلمسة آمنة", "استقبل بالقدم البعيدة واستخدم الجسم لحجب المنافس."),
        EPSkill("التمرير من لمسة", "تسريع بناء اللعب", "حدد خيارًا آمنًا قبل وصول الكرة."),
        EPSkill("التمرير القطري", "تجاوز خط الضغط الأول", "مرر إلى زميل ظاهر في المساحة."),
        EPSkill("قطع مسار التمرير", "استعادة الكرة", "اقرأ جسم الممرر وتحرك إلى المسار دون اندفاع."),
        EPSkill("الهبوط بين قلبي الدفاع", "تكوين خط بناء ثلاثي", "تحرك إلى المساحة عند ضغط الخصم مع تنسيق زملائك."),
        EPSkill("التغطية خلف الظهير", "حماية الطرف والعمق", "تحرك قطريًا عندما يتقدم الظهير."),
        EPSkill("تغيير جهة اللعب", "نقل الضغط", "ارفع الرأس واختر الجهة البعيدة الآمنة."),
        EPSkill("الحماية بالدوران", "الاحتفاظ بالكرة", "استخدم الجسم دون دفع أو مسك."),
        EPSkill("التمرير العمودي", "كسر خط وسط الخصم", "ابحث عن زميل بين الخطوط قبل التمرير."),
        EPSkill("التغطية بعد فقد الكرة", "منع المرتدة", "تحرك نحو العمق واغلق المسار المباشر."),
        EPSkill("المساندة خلف لاعب الوسط", "توفير خيار رجوع", "حافظ على زاوية تمرير واضحة."),
        EPSkill("التحرك خارج ظل المهاجم", "إتاحة مسار التمرير", "غيّر موقعك قليلًا لتكون مرئيًا للممرر."),
        EPSkill("استلام نصف لفة", "التقدم بالكرة", "افتح الورك قبل اللمسة الأولى."),
        EPSkill("التمرير الآمن تحت الضغط", "الحفاظ على الاستحواذ", "اختر أقرب حل واضح بدل المخاطرة."),
        EPSkill("الضغط العكسي", "إبطاء هجمة الخصم", "اضغط مع وجود تغطية من زميل."),
        EPSkill("تنظيم المسافات", "ربط الخطوط", "اضبط موقعك حسب مكان الكرة."),
        EPSkill("التحول من الدفاع للهجوم", "بدء الهجمة", "ارفع الرأس بعد الاسترجاع وحدد التمريرة الأولى."),
        EPSkill("التوجيه الصوتي", "تنظيم زملائك", "استخدم تعليمات قصيرة وواضحة.")
    ),
    "وسط محوري" to listOf(
        EPSkill("التحرك بين الخطوط", "توفير خيار تمرير", "تحرك إلى مساحة لا يحجبها لاعب منافس."),
        EPSkill("المسح البصري المتكرر", "قراءة المحيط", "انظر حولك قبل الاستلام وأثناء تحرك الكرة."),
        EPSkill("الاستلام نصف لفة", "التقدم باللعب", "افتح الجسم نحو المساحة الأمامية."),
        EPSkill("التمرير العمودي", "تقدم الفريق", "اختر زميلًا بين الخطوط عندما يكون المسار واضحًا."),
        EPSkill("التمرير القطري", "تبديل اتجاه الهجمة", "استخدم وزن تمريرة مناسبًا."),
        EPSkill("اللعب من لمسة", "رفع سرعة اللعب", "اتخذ القرار قبل الاستلام."),
        EPSkill("المساندة أسفل الكرة", "تأمين الاستحواذ", "ابقَ خلف حامل الكرة بزاوية تمرير."),
        EPSkill("التحرك بعد التمرير", "صناعة خيار جديد", "تحرك فورًا إلى مساحة استقبال أخرى."),
        EPSkill("الضغط بعد الفقد", "استعادة الكرة جماعيًا", "اقترب من الكرة مع المحافظة على توازن الفريق."),
        EPSkill("التغطية خلف الظهير", "تأمين التحول", "راقب المساحة التي يتركها زميلك."),
        EPSkill("الانطلاق المتأخر للصندوق", "الوصول في توقيت مناسب", "راقب حامل الكرة ثم تحرك إلى المساحة المفتوحة."),
        EPSkill("التمرير الحائطي", "تجاوز لاعب منافس", "مرر وتحرك لإعادة الاستلام."),
        EPSkill("التبديل مع لاعب الارتكاز", "تغيير أدوار الوسط", "تواصل قبل تبادل المواقع."),
        EPSkill("الاستلام تحت ضغط جانبي", "حماية الكرة", "استخدم القدم البعيدة ولمسة قصيرة."),
        EPSkill("تغيير إيقاع اللعب", "اختيار سرعة الهجمة", "هدئ اللعب عندما لا تتوفر مساحة."),
        EPSkill("التحرك لنصف المساحة", "فتح قناة تمرير", "ابتعد عن خط مراقبة المنافس."),
        EPSkill("التمرير إلى الطرف", "توسيع الملعب", "مرر إلى زميل لديه مساحة للتقدم."),
        EPSkill("تغطية المساحة المركزية", "منع التمرير العمودي", "راقب الكرة واللاعب القادم من الخلف."),
        EPSkill("الاستلام والتمرير للخلف", "إعادة تدوير اللعب", "استخدم الخيار الآمن عندما يغلق العمق."),
        EPSkill("التحول السريع", "ربط الدفاع بالهجوم", "تحرك إلى مساحة دعم بعد الاسترجاع.")
    ),
    "وسط هجومي" to listOf(
        EPSkill("الاستلام بين الخطوط", "استقبال الكرة في المساحة الأمامية", "افحص كتفك وافتح جسمك قبل الاستلام."),
        EPSkill("التمرير البيني", "صناعة فرصة للمهاجم", "مرر مع توقيت انطلاق زميلك."),
        EPSkill("التمريرة الحاسمة للخلف", "خلق فرصة من العمق", "ارفع الرأس وحدد زميلًا قادمًا."),
        EPSkill("الدوران تحت الضغط", "مواجهة المرمى", "استخدم لمسة أولى قصيرة مع توازن الجسم."),
        EPSkill("اللعب من لمسة", "سرعة تدوير الهجمة", "حدد زميلك قبل وصول الكرة."),
        EPSkill("التمرير الحائطي", "اختراق المساحة", "مرر ثم تحرك لاستلام الكرة مجددًا."),
        EPSkill("التحرك لنصف المساحة", "استغلال الفراغ بين الطرف والعمق", "توقيت الحركة مع تحرك الجناح."),
        EPSkill("التسديد من حافة المنطقة", "اختيار فرصة مناسبة", "وازن جسمك ولا تسدد إذا كان المسار مغلقًا."),
        EPSkill("سحب لاعب الوسط المنافس", "خلق مساحة لزميل", "تحرك بعيدًا عن المساحة التي يحتاجها زميلك."),
        EPSkill("التمرير القطري للجناح", "تغيير جهة الهجوم", "ارفع الرأس وحدد مسارًا خاليًا."),
        EPSkill("الاستلام على القدم البعيدة", "التقدم نحو المرمى", "استقبل بجسم جانبي."),
        EPSkill("الضغط على لاعب الارتكاز", "تعطيل بناء الخصم", "ابدأ الضغط بزاوية تغلق التمرير المركزي."),
        EPSkill("التحرك خلف لاعب الوسط", "استقبال بين الخطوط", "غيّر السرعة وابقَ في مجال رؤية الممرر."),
        EPSkill("التمرير الثالث", "تسريع اللعب الجماعي", "استخدم زميلًا ثالثًا لفتح المساحة."),
        EPSkill("التمرير القصير للمهاجم", "ربط الهجوم", "مرر إلى قدم المهاجم ثم تحرك حوله."),
        EPSkill("التحرك بعد التمرير", "استمرار صناعة اللعب", "لا تبقَ ثابتًا بعد تمرير الكرة."),
        EPSkill("التبديل مع الجناح", "تغيير شكل الهجوم", "نسق الحركة مع زميلك لتجنب ازدحام المساحة."),
        EPSkill("الحماية عند الاستلام", "الاحتفاظ بالكرة", "ضع الجسم بين المنافس والكرة دون مخالفة."),
        EPSkill("التمرير العكسي", "استغلال المساحة خلف المدافع", "راقب تحرك المهاجم قبل التمرير."),
        EPSkill("اختيار توقيت التسديد أو التمرير", "قرار الثلث الأخير", "قيّم موقع الحارس والمدافعين والزملاء.")
    )
)

private fun epLocalized(ar: String, lang: String): String {
    val translations = mapOf(
        "الرئيسية" to listOf("Home", "Accueil", "Inicio", "Startseite", "Início"),
        "النظام الصحي" to listOf("Wellness", "Bien-être", "Bienestar", "Wohlbefinden", "Bem-estar"),
        "ملفي الشخصي" to listOf("My Profile", "Mon profil", "Mi perfil", "Mein Profil", "Meu perfil"),
        "الإعدادات" to listOf("Settings", "Paramètres", "Ajustes", "Einstellungen", "Definições"),
        "القوة البدنية" to listOf("Strength", "Condition physique", "Fuerza", "Kraft", "Força"),
        "مهارات المراكز" to listOf("Position Skills", "Compétences par poste", "Habilidades por posición", "Positionsskills", "Habilidades por posição"),
        "المراكز" to listOf("Positions", "Postes", "Posiciones", "Positionen", "Posições"),
        "اللغة والإعدادات" to listOf("Language & Settings", "Langue et paramètres", "Idioma y ajustes", "Sprache & Einstellungen", "Idioma e definições"),
        "باقي أدوات الأكاديمية" to listOf("Academy Tools", "Outils de l’académie", "Herramientas", "Akademie-Tools", "Ferramentas"),
        "المعمل التكتيكي" to listOf("Tactical Lab", "Laboratoire tactique", "Laboratorio táctico", "Taktiklabor", "Laboratório tático"),
        "ملعب الخطط" to listOf("Tactical Pitch", "Terrain tactique", "Campo táctico", "Taktikfeld", "Campo tático"),
        "التشكيل" to listOf("Formation", "Formation", "Formación", "Formation", "Formação"),
        "أسلوب اللعب" to listOf("Playing Style", "Style de jeu", "Estilo de juego", "Spielstil", "Estilo de jogo"),
        "ضغط عالٍ" to listOf("High Press", "Pressing haut", "Presión alta", "Hohes Pressing", "Pressão alta"),
        "استحواذ" to listOf("Possession", "Possession", "Posesión", "Ballbesitz", "Posse"),
        "مرتدات" to listOf("Counterattacks", "Contres", "Contraataques", "Konter", "Contra-ataques"),
        "دفاع متوازن" to listOf("Balanced Defense", "Défense équilibrée", "Defensa equilibrada", "Ausgewogene Abwehr", "Defesa equilibrada"),
        "كتلة دفاعية منخفضة" to listOf("Low Block", "Bloc bas", "Bloque bajo", "Tiefer Block", "Bloco baixo"),
        "تحول هجومي سريع" to listOf("Fast Transition", "Transition rapide", "Transición rápida", "Schneller Umschaltmoment", "Transição rápida"),
        "موقف المباراة: " to listOf("Match Scenario: ", "Situation de match : ", "Escenario: ", "Spielsituation: ", "Cenário: "),
        "قرارك في هذا الموقف" to listOf("Your Decision", "Votre décision", "Tu decisión", "Deine Entscheidung", "Sua decisão"),
        "تمرير سريع" to listOf("Quick Pass", "Passe rapide", "Pase rápido", "Schneller Pass", "Passe rápido"),
        "تغيير جهة اللعب" to listOf("Switch Play", "Renverser le jeu", "Cambiar el juego", "Seite verlagern", "Virar o jogo"),
        "تمريرة بينية" to listOf("Through Ball", "Passe en profondeur", "Pase filtrado", "Steilpass", "Passe em profundidade"),
        "احتفاظ بالكرة" to listOf("Keep Possession", "Conserver le ballon", "Conservar el balón", "Ball halten", "Manter a posse"),
        "تراجع وتغطية" to listOf("Drop and Cover", "Reculer et couvrir", "Replegar y cubrir", "Zurückfallen und absichern", "Recuar e cobrir"),
        "مراجعة فيديو الحركة بالذكاء الاصطناعي" to listOf("AI Movement Video Review", "Analyse vidéo du mouvement par IA", "Revisión de movimiento con IA", "KI-Bewegungsvideoanalyse", "Revisão de movimento por IA"),
        "اختيار فيديو من الجهاز" to listOf("Choose a video", "Choisir une vidéo", "Elegir un vídeo", "Video auswählen", "Escolher vídeo"),
        "تقرير تحليل الحركة" to listOf("Movement Analysis Report", "Rapport d’analyse du mouvement", "Informe de análisis del movimiento", "Bewegungsanalysebericht", "Relatório de análise do movimento"),
        "نظامك الصحي" to listOf("Your Wellness", "Votre bien-être", "Tu bienestar", "Dein Wohlbefinden", "Seu bem-estar"),
        "متابعة شرب المياه" to listOf("Water Tracker", "Suivi de l’eau", "Registro de agua", "Wasser-Tracker", "Registo de água"),
        "أكواب مسجلة اليوم" to listOf("Cups logged today", "Verres enregistrés aujourd’hui", "Vasos registrados hoy", "Heute erfasste Gläser", "Copos registados hoje"),
        "هدف التذكير" to listOf("Daily reminder goal", "Objectif quotidien", "Meta diaria", "Tagesziel", "Meta diária"),
        "روتين كرة القدم واللياقة" to listOf("Football & Fitness Routine", "Routine football et forme", "Rutina de fútbol y forma física", "Fußball- und Fitnessroutine", "Rotina de futebol e condição física"),
        "التغذية المتوازنة" to listOf("Balanced Nutrition", "Alimentation équilibrée", "Nutrición equilibrada", "Ausgewogene Ernährung", "Nutrição equilibrada"),
        "ملفي الشخصي" to listOf("My Profile", "Mon profil", "Mi perfil", "Mein Profil", "Meu perfil"),
        "الاسم" to listOf("Name", "Nom", "Nombre", "Name", "Nome"),
        "مركز اللعب" to listOf("Playing Position", "Poste", "Posición", "Spielposition", "Posição"),
        "القدم المفضلة" to listOf("Preferred Foot", "Pied préféré", "Pie preferido", "Bevorzugter Fuß", "Pé preferido"),
        "حفظ التعديلات" to listOf("Save Changes", "Enregistrer", "Guardar cambios", "Änderungen speichern", "Guardar alterações"),
        "ابحث عن فيديو تعليمي للمهارة ↗" to listOf("Find a skill tutorial ↗", "Rechercher un tutoriel ↗", "Buscar tutorial ↗", "Tutorial suchen ↗", "Pesquisar tutorial ↗"),
        "مكتبة المهارات حسب المركز" to listOf("Skills by Position", "Compétences par poste", "Habilidades por posición", "Fähigkeiten nach Position", "Habilidades por posição"),
        "مدرسة المراكز" to listOf("Position Academy", "École des postes", "Escuela de posiciones", "Positionsschule", "Escola de posições"),
        "تم" to listOf("Done", "Terminé", "Hecho", "Fertig", "Concluído"),
        "حارس المرمى" to listOf("Goalkeeper", "Gardien", "Portero", "Torwart", "Guarda-redes"),
        "قلب الدفاع" to listOf("Center Back", "Défenseur central", "Defensa central", "Innenverteidiger", "Defesa central"),
        "الظهير" to listOf("Full Back", "Latéral", "Lateral", "Außenverteidiger", "Lateral"),
        "وسط الملعب" to listOf("Midfielder", "Milieu", "Centrocampista", "Mittelfeldspieler", "Médio"),
        "الجناح" to listOf("Winger", "Ailier", "Extremo", "Flügelspieler", "Extremo"),
        "المهاجم" to listOf("Striker", "Attaquant", "Delantero", "Stürmer", "Avançado"),
        "الصدر" to listOf("Chest", "Pectoraux", "Pecho", "Brust", "Peito"),
        "الظهر" to listOf("Back", "Dos", "Espalda", "Rücken", "Costas"),
        "الأكتاف" to listOf("Shoulders", "Épaules", "Hombros", "Schultern", "Ombros"),
        "البايسبس" to listOf("Biceps", "Biceps", "Bíceps", "Bizeps", "Bíceps"),
        "الترايسبس" to listOf("Triceps", "Triceps", "Tríceps", "Trizeps", "Tríceps"),
        "الرجلان" to listOf("Legs", "Jambes", "Piernas", "Beine", "Pernas"),
        "الأرداف والخلفية" to listOf("Glutes & Hamstrings", "Fessiers et ischio-jambiers", "Glúteos e isquiotibiales", "Gesäß & hintere Oberschenkel", "Glúteos e posteriores"),
        "البطن والجذع" to listOf("Core", "Abdominaux et tronc", "Abdomen y core", "Bauch und Rumpf", "Abdómen e core"),
        "السمانة والتحمل" to listOf("Calves & Endurance", "Mollets et endurance", "Gemelos y resistencia", "Waden und Ausdauer", "Gémeos e resistência"),
        "اليمنى" to listOf("Right", "Droite", "Derecha", "Rechts", "Direita"),
        "اليسرى" to listOf("Left", "Gauche", "Izquierda", "Links", "Esquerda"),
        "كلتاهما" to listOf("Both", "Les deux", "Ambos", "Beide", "Ambos")
    )
    val index = when(lang) { "en" -> 0; "fr" -> 1; "es" -> 2; "de" -> 3; "pt" -> 4; else -> -1 }
    return if(index < 0) ar else translations[ar]?.get(index) ?: ar
}

private fun epSectionGuide(section: EPSection): String = when(section) {
    EPSection.HOME -> "من هنا تصل إلى النظام الصحي، وملفك الشخصي، ومسارات التطوير، وباقي أدوات الأكاديمية."
    EPSection.HEALTH -> "تابع عاداتك اليومية وشرب المياه، واستكشف إرشادات عامة للتغذية والتدريب المتوازن."
    EPSection.PROFILE -> "عدّل بيانات ملفك الرياضي واحفظها على جهازك. يمكنك ترك البيانات الاختيارية فارغة."
    EPSection.TRAINING -> "اختر تمرينًا من القائمة لتظهر طريقة الحركة والجرعة المقترحة. الرسوم متحركة توضيحية وليست بديلًا عن مشاهدة مدرب يؤدي الحركة بشكل صحيح."
    EPSection.SKILLS -> "اختر مركزك ثم مهارة محددة لقراءة هدفها وطريقة تنفيذها."
    EPSection.POSITIONS -> "استكشف مسؤوليات كل مركز، ثم انتقل إلى مكتبة المهارات للحصول على تدريبات مرتبطة به."
    EPSection.TACTICAL -> "حرّك اللاعبين على الملعب، وجرّب شكل الفريق ومسارات التمرير والتحولات. المحاكاة تعليمية وليست تحليلًا آليًا لمباراة حقيقية."
    EPSection.MANAGER -> "سجّل جلساتك وراجع تقرير تطورك الفني والبدني والتكتيكي بمرور الوقت."
    EPSection.SETTINGS -> "خصص مظهر الأكاديمية، وأدر تذكيرات التدريب والإشعارات."
}

@Composable
private fun ElitePathRefreshApp(prefs: android.content.SharedPreferences) {
    val rootView = LocalView.current
    var splash by rememberSaveable { mutableStateOf(true) }
    var selected by rememberSaveable { mutableStateOf(EPSection.HOME.name) }
    var language by rememberSaveable { mutableStateOf("ar") }
    var soundsEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("ep_sounds", true)) }
    var themeMode by rememberSaveable { mutableStateOf(prefs.getString("ep_theme_mode", "system") ?: "system") }
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    SideEffect { applyEPTheme(themeMode, systemDark) }
    var manualIntro by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(2300); splash = false }
    if (splash) { EPOpening(); return }
    val section = EPSection.valueOf(selected)
    Surface(Modifier.fillMaxSize(), color = EPBlack) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF07110F), EPBlack)))) {
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)
                    .shadow(18.dp, RoundedCornerShape(25.dp), ambientColor = EPGreen.copy(alpha = .16f), spotColor = EPGold.copy(alpha = .12f))
                    .clip(RoundedCornerShape(25.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF173B31), Color(0xFF0B171D), Color(0xFF211B10))))
                    .border(1.dp, EPGold.copy(alpha = .28f), RoundedCornerShape(25.dp))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(70.dp).clip(RoundedCornerShape(19.dp))
                            .background(Brush.radialGradient(listOf(Color(0xFF244F40), Color(0xFF0A1519))))
                            .border(1.dp, EPGreen.copy(alpha = .45f), RoundedCornerShape(17.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            painterResource(R.drawable.elite_path_crest), null,
                            Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ELITE PATH", color = EPGold, fontWeight = FontWeight.Black, letterSpacing = 2.sp, fontSize = 16.sp)
                        Text("PERFORMANCE  /  PLAYER SYSTEM", color = EPGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                        Text(epLocalized(section.title, language), color = EPText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        Modifier.size(42.dp).clip(CircleShape)
                            .background(Color(0xFF142A27))
                            .border(1.dp, EPGold.copy(alpha = .55f), CircleShape)
                            .clickable { manualIntro = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("?", color = EPGold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Box(Modifier.weight(1f)) {
                EPAtmosphereBackground()
                AnimatedContent(targetState = section, transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(170)) }, label = "section-transition") { activeSection ->
                    when (activeSection) {
                        EPSection.HOME -> EPHome(prefs, language) { selected = it.name }
                        EPSection.HEALTH -> EPHealth(prefs, language)
                        EPSection.PROFILE -> EPProfile(prefs, language)
                        EPSection.TRAINING -> EPFootballConditioning(language)
                        EPSection.SKILLS -> EPFootballSkills(language)
                        EPSection.POSITIONS -> EPPositions(language)
                        EPSection.TACTICAL -> EPTacticalLab(prefs, language)
                        EPSection.MANAGER -> EPManagerReports(prefs, language)
                        EPSection.SETTINGS -> EPSettings(prefs, themeMode, soundsEnabled,
                            onThemeChange = { themeMode = it; prefs.edit().putString("ep_theme_mode", it).apply() },
                            onSoundsChange = { soundsEnabled = it; prefs.edit().putBoolean("ep_sounds", it).apply() })
                                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp)
                    .clip(RoundedCornerShape(20.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF0B171B), Color(0xFF142820), Color(0xFF211B10))))
                    .border(1.dp, EPGold.copy(alpha = .25f), RoundedCornerShape(20.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(EPSection.HOME, EPSection.HEALTH, EPSection.TRAINING, EPSection.SKILLS, EPSection.TACTICAL).forEach { item ->
                    val active = section == item
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
                            .background(if (active) Brush.linearGradient(listOf(Color(0xFF1D6048), Color(0xFF5A421C))) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                            .border(if (active) 1.dp else 0.dp, if (active) EPGold.copy(alpha = .55f) else Color.Transparent, RoundedCornerShape(15.dp))
                            .clickable { if (soundsEnabled) rootView.playSoundEffect(android.view.SoundEffectConstants.CLICK); selected = item.name }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            when(item) { EPSection.HOME -> "⌂"; EPSection.HEALTH -> "◇"; EPSection.TRAINING -> "✦"; EPSection.SKILLS -> "◎"; else -> "▦" },
                            color = if(active) EPGold else EPMuted, fontSize = 17.sp
                        )
                        Text(epLocalized(item.title, language), color = if(active) EPGreen else EPMuted, fontSize = 8.sp, fontWeight = if(active) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
                    }
                }
                var moreExpanded by rememberSaveable { mutableStateOf(false) }
                Box(Modifier.weight(.82f)) {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                            .background(if (section in listOf(EPSection.POSITIONS, EPSection.PROFILE, EPSection.MANAGER, EPSection.SETTINGS)) Color(0xFF1B4438) else Color.Transparent)
                            .clickable { moreExpanded = true }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("•••", color = EPGold, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text(epLocalized("المزيد", language), color = EPMuted, fontSize = 8.sp)
                    }
                    DropdownMenu(expanded = moreExpanded, onDismissRequest = { moreExpanded = false }) {
                        listOf(EPSection.POSITIONS, EPSection.PROFILE, EPSection.MANAGER, EPSection.SETTINGS).forEach { item ->
                            DropdownMenuItem(
                                text = { Text(epLocalized(item.title, language), color = if (section == item) EPGreen else EPText) },
                                onClick = { moreExpanded = false; selected = item.name }
                            )
                        }
                    }
                }
            }
        }
        if (manualIntro) {
            AlertDialog(
                onDismissRequest = { manualIntro = false },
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
                    TextButton(onClick = { manualIntro = false }) {
                        Text("فهمت، ابدأ", color = EPGold, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun EPAtmosphereBackground() {
    val motion = rememberInfiniteTransition(label = "academy-atmosphere")
    val glow by motion.animateFloat(
        initialValue = .10f, targetValue = .24f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ambient-glow"
    )
    val sweep by motion.animateFloat(
        initialValue = -.15f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(7200, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ambient-sweep"
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF06110E), Color(0xFF07141A), Color(0xFF020608))))
        drawCircle(EPGreen.copy(alpha = glow), w * .62f, Offset(w * .82f, h * .22f))
        drawCircle(EPGold.copy(alpha = .055f + glow * .22f), w * .36f, Offset(w * .12f, h * .66f))
        val beam = Color.White.copy(alpha = .045f)
        drawLine(beam, Offset(w * .04f, 0f), Offset(w * .42f, h * .72f), w * .11f, androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(beam, Offset(w * .96f, 0f), Offset(w * .58f, h * .72f), w * .11f, androidx.compose.ui.graphics.StrokeCap.Round)
        val pitch = Path().apply {
            moveTo(w * .08f, h * .80f)
            lineTo(w * .92f, h * .80f)
            lineTo(w * 1.18f, h * 1.08f)
            lineTo(w * -.18f, h * 1.08f)
            close()
        }
        drawPath(pitch, Brush.verticalGradient(listOf(Color(0xFF0E3528).copy(alpha = .34f), Color(0xFF061711).copy(alpha = .10f))))
        val line = Color(0xFFB7E6D1).copy(alpha = .14f)
        drawLine(line, Offset(w * .08f, h * .80f), Offset(w * .92f, h * .80f), 1.dp.toPx())
        drawLine(line, Offset(w * .50f, h * .80f), Offset(w * .50f, h * 1.08f), 1.dp.toPx())
        drawCircle(line, w * .11f, Offset(w * .50f, h * .94f), style = Stroke(1.dp.toPx()))
        drawLine(EPGold.copy(alpha = .12f), Offset(w * sweep, h * .12f), Offset(w * (sweep - .20f), h * .72f), 2.dp.toPx())
    }
}

@Composable
private fun EPOpening() {
    val t=rememberInfiniteTransition(label="cinematic-opening")
    val pulse by t.animateFloat(.16f,.34f,infiniteRepeatable(tween(1700,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="stadium-pulse")
    val sweep by t.animateFloat(0f,1f,infiniteRepeatable(tween(4200,easing=FastOutSlowInEasing),RepeatMode.Restart),label="stadium-sweep")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF020609),Color(0xFF071B18),Color(0xFF030609))))) {
        Canvas(Modifier.fillMaxSize()) {
            val w=size.width; val h=size.height
            drawRect(Brush.verticalGradient(listOf(Color(0xFF071A17),Color(0xFF08141A),Color(0xFF020609))))
            drawCircle(EPGreen.copy(alpha=pulse),w*.46f,Offset(w*.5f,h*.42f))
            drawCircle(EPGold.copy(alpha=.12f),w*.34f,Offset(w*.5f,h*.42f),style=Stroke(2.dp.toPx()))
            val l=Offset(w*.12f,h*.18f); val r=Offset(w*.88f,h*.18f)
            drawLine(Color.White.copy(alpha=.07f),l,Offset(w*.43f,h*.72f),w*.22f,androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(Color.White.copy(alpha=.07f),r,Offset(w*.57f,h*.72f),w*.22f,androidx.compose.ui.graphics.StrokeCap.Round)
            listOf(l,r).forEach { p -> for(i in -2..2) drawCircle(Color.White.copy(alpha=.7f),2.dp.toPx(),Offset(p.x+i*8.dp.toPx(),p.y)) }
            val pitch=Path().apply { moveTo(w*.08f,h*.61f); lineTo(w*.92f,h*.61f); lineTo(w*1.18f,h*1.02f); lineTo(w*-.18f,h*1.02f); close() }
            drawPath(pitch,Brush.verticalGradient(listOf(Color(0xFF123E30),Color(0xFF061A16))))
            val line=Color.White.copy(alpha=.36f)
            drawLine(line,Offset(w*.08f,h*.61f),Offset(w*.92f,h*.61f),1.4.dp.toPx())
            drawLine(line,Offset(w*.5f,h*.61f),Offset(w*.5f,h*1.02f),1.dp.toPx())
            drawCircle(line,w*.105f,Offset(w*.5f,h*.80f),style=Stroke(1.dp.toPx()))
            drawRect(line,Offset(w*.30f,h*.61f),androidx.compose.ui.geometry.Size(w*.40f,h*.14f),style=Stroke(1.dp.toPx()))
            drawLine(EPGold.copy(alpha=.32f),Offset(w*(.16f+sweep*.18f),h*.73f),Offset(w*(.44f+sweep*.18f),h*.89f),2.dp.toPx())
            val ball=Offset(w*(.28f+sweep*.36f),h*(.86f-sweep*.05f))
            drawCircle(Color.White,7.dp.toPx(),ball); drawCircle(EPBlack,7.dp.toPx(),ball,style=Stroke(1.dp.toPx()))
        }
        Column(Modifier.fillMaxSize().padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(174.dp).background(Brush.radialGradient(listOf(EPGold.copy(alpha = pulse), EPGreen.copy(alpha = pulse * .45f), Color.Transparent))), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Image(painterResource(R.drawable.elite_path_crest),"ELITE PATH crest",Modifier.size(160.dp),contentScale=ContentScale.Crop)
            }
            Spacer(Modifier.height(22.dp))
            Text("ELITE PATH",color=EPGold,fontSize=34.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp)
            Text("THE PLAYER DEVELOPMENT SYSTEM",color=EPGreen,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.8.sp)
            Spacer(Modifier.height(22.dp))
            Box(Modifier.fillMaxWidth(.62f).height(3.dp).clip(CircleShape).background(Color(0xFF263B36))) {
                Box(Modifier.fillMaxWidth((.35f+sweep*.65f).coerceIn(.1f,1f)).height(3.dp).background(Brush.horizontalGradient(listOf(EPGreen,EPGold))))
            }
            Spacer(Modifier.height(12.dp))
            Text("YOUR NEXT LEVEL STARTS HERE",color=EPText,fontSize=11.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
            Spacer(Modifier.weight(1f))
            Text("TRAIN • READ THE GAME • PERFORM",color=EPMuted,fontSize=8.sp,letterSpacing=1.4.sp)
        }
    }
}

@Composable
private fun EPHome(prefs: android.content.SharedPreferences, language: String, navigate: (EPSection)->Unit) {
    val today = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
    val waterCups = if ((prefs.getString("ep_water_day", "") ?: "") == today) prefs.getInt("ep_water_cups", 0) else 0
    val waterGoal = prefs.getInt("ep_water_goal", 6).coerceIn(1, 12)
    val heroTransition = rememberInfiniteTransition(label = "elite-home-hero")
    val heroGlow by heroTransition.animateFloat(
        initialValue = .16f, targetValue = .31f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero-glow"
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cinematic stadium-and-pitch hero artwork.
        Box(
            Modifier.fillMaxWidth().height(326.dp).clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF173C31), Color(0xFF0B1720), Color(0xFF332816))))
                .border(1.2.dp, EPGold.copy(alpha = .48f), RoundedCornerShape(30.dp))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w=size.width; val h=size.height; val cx=w*.79f
                drawRect(Brush.verticalGradient(listOf(Color(0xFF102B26),Color(0xFF08141B),Color(0xFF070B10))))
                drawCircle(EPGreen.copy(alpha=heroGlow),w*.44f,Offset(cx,h*.42f))
                drawCircle(EPGold.copy(alpha=.16f),w*.34f,Offset(cx,h*.42f),style=Stroke(2.dp.toPx()))
                drawCircle(EPGreen.copy(alpha=.22f),w*.25f,Offset(cx,h*.42f),style=Stroke(1.dp.toPx()))
                for(i in 0..8) drawLine(Color.White.copy(alpha=.045f),Offset(w*(.52f+i*.06f),0f),Offset(w*(.52f+i*.06f),h*.74f),1.dp.toPx())
                val pitch=Path().apply { moveTo(w*.48f,h*.54f); lineTo(w*1.02f,h*.54f); lineTo(w*1.18f,h*1.04f); lineTo(w*.38f,h*1.04f); close() }
                drawPath(pitch,Brush.verticalGradient(listOf(Color(0xFF1B654A),Color(0xFF0A2B22))))
                val line=Color.White.copy(alpha=.42f)
                drawLine(line,Offset(w*.48f,h*.54f),Offset(w*1.02f,h*.54f),1.4.dp.toPx())
                drawLine(line,Offset(w*.75f,h*.54f),Offset(w*.78f,h*1.02f),1.dp.toPx())
                drawCircle(line,w*.11f,Offset(w*.76f,h*.79f),style=Stroke(1.2.dp.toPx()))
                drawRect(line,Offset(w*.61f,h*.54f),androidx.compose.ui.geometry.Size(w*.29f,h*.15f),style=Stroke(1.dp.toPx()))
                drawLine(EPGold.copy(alpha=.5f),Offset(w*.59f,h*.64f),Offset(w*.91f,h*.87f),2.dp.toPx())
                val ball=Offset(w*.91f,h*.84f)
                drawCircle(Color(0xFFF3F1E8),w*.035f,ball); drawCircle(EPBlack,w*.035f,ball,style=Stroke(1.dp.toPx()))
                drawCircle(EPGold.copy(alpha=.26f),w*.065f,ball,style=Stroke(2.dp.toPx()))
                drawLine(Color.White.copy(alpha=.13f),Offset(w*.55f,h*.16f),Offset(w*.91f,h*.55f),w*.07f,androidx.compose.ui.graphics.StrokeCap.Round)
            }
            Column(
                Modifier.align(Alignment.CenterStart).fillMaxWidth(.61f).padding(start = 18.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ELITE PATH  /  PLAYER DEVELOPMENT", color = EPGreen, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                Text(
                    epLocalized("طوّر لعبك\nخطوة بخطوة", language),
                    color = EPText, fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Black
                )
                Text(epLocalized("تدريب كروي، مهارات حسب المركز، ومحاكاة تكتيكية بملعب تفاعلي.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
                Button(
                    onClick = { navigate(EPSection.TACTICAL) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B654B)),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(epLocalized("ابدأ من الملعب التكتيكي  ↗", language), color = EPText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(13.dp).clip(RoundedCornerShape(50))
                    .background(Color(0x99050D10)).border(1.dp, EPGold.copy(alpha = .45f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("ELITE PERFORMANCE", color = EPGold, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }

        // The home page is now a health/performance dashboard, not a duplicate menu.
        Card(
            Modifier.fillMaxWidth().clickable { navigate(EPSection.HEALTH) },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C201B)),
            shape = RoundedCornerShape(25.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, EPGreen.copy(alpha = .38f))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("DAILY WELLNESS SYSTEM", color = EPGreen, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                        Text(epLocalized("لوحة النظام الصحي", language), color = EPText, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFF225D47), Color(0xFF142A27)))).border(1.dp, EPGold.copy(alpha = .4f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Text("✦", color = EPGold, fontSize = 22.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(epLocalized("متابعة المياه اليوم", language), color = EPMuted, fontSize = 10.sp)
                        Text("$waterCups / $waterGoal", color = EPGold, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        Text(epLocalized("أكواب مسجلة — عدّل هدف التذكير من النظام الصحي", language), color = EPMuted, fontSize = 9.sp)
                    }
                    Canvas(Modifier.size(76.dp)) {
                        val stroke = 8.dp.toPx()
                        drawArc(Color(0xFF29453D), -90f, 360f, false, style = Stroke(stroke))
                        drawArc(Brush.sweepGradient(listOf(EPGreen, EPGold, EPGreen)), -90f,
                            360f * (waterCups.toFloat() / waterGoal).coerceIn(0f, 1f), false,
                            style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                        drawCircle(EPGreen.copy(alpha = .12f), size.minDimension * .30f)
                    }
                }
                LinearProgressIndicator(
                    progress = { (waterCups.toFloat() / waterGoal).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = EPGreen, trackColor = Color(0xFF263A35)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("◇", epLocalized("تغذية", language), epLocalized("وجبات متنوعة", language)) to Color(0xFF225B46),
                        Triple("✦", epLocalized("حركة", language), epLocalized("تدرّج آمن", language)) to Color(0xFF263D56),
                        Triple("◉", epLocalized("تعافٍ", language), epLocalized("راحة ونوم", language)) to Color(0xFF4A3821)
                    ).forEach { (item, tone) ->
                        Column(
                            Modifier.weight(1f).height(82.dp).clip(RoundedCornerShape(17.dp))
                                .background(Brush.linearGradient(listOf(tone, Color(0xFF101A20))))
                                .border(1.dp, tone.copy(alpha = .65f), RoundedCornerShape(17.dp)).padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.first, color = EPGold, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(item.second, color = EPText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(item.third, color = EPMuted, fontSize = 8.sp)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(epLocalized("افتح التفاصيل والخطة الأسبوعية", language), color = EPMuted, fontSize = 10.sp)
                    Text("←", color = EPGold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Text(
            epLocalized("التوازن أهم من الضغط على نفسك: وزّع التدريب والراحة، وتناول وجبات متنوعة، واشرب حسب العطش والظروف.", language),
            color = EPMuted, fontSize = 10.sp, lineHeight = 17.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}


@Composable
private fun EPTacticalLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, color = EPMuted, fontSize = 9.sp)
    }
}

@Composable
private fun EPTacticalSearchVisual(title: String) {
    val motion = rememberInfiniteTransition(label = "tactical-search-motion")
    val phase by motion.animateFloat(0f,1f,infiniteRepeatable(tween(2300,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="ball-path")
    val mode = when {
        title.contains("حارس") -> 0
        title.contains("الدفاع") -> 1
        title.contains("حماية") -> 2
        title.contains("المسح") -> 3
        title.contains("التمرير") -> 4
        else -> 5
    }
    Canvas(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(15.dp))) {
        val w=size.width; val h=size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF176044),Color(0xFF0B342A))))
        val line=Color.White.copy(alpha=.48f)
        drawRoundRect(line,Offset(7.dp.toPx(),7.dp.toPx()),androidx.compose.ui.geometry.Size(w-14.dp.toPx(),h-14.dp.toPx()),cornerRadius=androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),style=Stroke(1.2.dp.toPx()))
        drawLine(line,Offset(w/2,7.dp.toPx()),Offset(w/2,h-7.dp.toPx()),1.dp.toPx())
        drawCircle(line,h*.19f,Offset(w/2,h/2),style=Stroke(1.dp.toPx()))
        val home = when(mode) {
            0 -> listOf(Offset(.50f,.86f),Offset(.24f,.68f),Offset(.42f,.65f),Offset(.63f,.65f),Offset(.82f,.68f),Offset(.73f,.43f))
            1 -> listOf(Offset(.22f,.68f),Offset(.42f,.62f),Offset(.60f,.57f),Offset(.78f,.43f),Offset(.52f,.82f))
            2 -> listOf(Offset(.30f,.58f),Offset(.48f,.58f),Offset(.66f,.58f),Offset(.48f,.80f),Offset(.78f,.35f))
            3 -> listOf(Offset(.18f,.76f),Offset(.38f,.65f),Offset(.53f,.50f),Offset(.73f,.36f),Offset(.86f,.64f))
            4 -> listOf(Offset(.18f,.72f),Offset(.37f,.60f),Offset(.54f,.48f),Offset(.73f,.37f),Offset(.86f,.25f))
            else -> listOf(Offset(.18f,.72f),Offset(.34f,.58f),Offset(.49f,.68f),Offset(.66f,.48f),Offset(.82f,.34f))
        }
        val away = when(mode) {
            0 -> listOf(Offset(.24f,.30f),Offset(.43f,.34f),Offset(.63f,.30f),Offset(.82f,.28f))
            1 -> listOf(Offset(.35f,.28f),Offset(.56f,.22f),Offset(.78f,.27f),Offset(.90f,.48f))
            2 -> listOf(Offset(.42f,.52f),Offset(.54f,.46f),Offset(.58f,.68f),Offset(.77f,.55f))
            3 -> listOf(Offset(.25f,.30f),Offset(.48f,.26f),Offset(.67f,.24f),Offset(.80f,.51f))
            4 -> listOf(Offset(.30f,.32f),Offset(.50f,.28f),Offset(.68f,.24f),Offset(.82f,.42f))
            else -> listOf(Offset(.25f,.28f),Offset(.44f,.36f),Offset(.60f,.25f),Offset(.76f,.62f))
        }
        home.forEach { p ->
            val center=Offset(p.x*w,p.y*h)
            drawCircle(Color(0xFF08271E),12.dp.toPx(),center)
            drawCircle(Color(0xFF35D6A0),9.dp.toPx(),center)
            drawCircle(Color.White.copy(alpha=.82f),2.dp.toPx(),center)
        }
        away.forEach { p ->
            val center=Offset(p.x*w,p.y*h)
            drawCircle(Color(0xFF4B1826),12.dp.toPx(),center)
            drawCircle(Color(0xFFFF7184),9.dp.toPx(),center)
        }
        val route = when(mode) {
            0 -> listOf(home[0],home[1],home[5])
            1 -> listOf(away[3],home[3],home[1])
            2 -> listOf(home[1],home[1],home[2])
            3 -> listOf(home[0],home[2],home[4])
            4 -> listOf(home[1],home[3],home[4])
            else -> listOf(home[1],home[2],home[3])
        }
        for(i in 0..1) {
            val a=Offset(route[i].x*w,route[i].y*h)
            val b=Offset(route[i+1].x*w,route[i+1].y*h)
            drawLine(EPGold.copy(alpha=.72f),a,b,2.dp.toPx(),pathEffect=androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(),5.dp.toPx())))
        }
        if(mode==2) {
            val carrier=Offset(home[1].x*w,home[1].y*h)
            drawCircle(EPGold.copy(alpha=.18f),24.dp.toPx(),carrier,style=Stroke(2.dp.toPx()))
            drawCircle(EPGold.copy(alpha=.10f),31.dp.toPx(),carrier)
        }
        val segment=if(phase<.5f) 0 else 1
        val local=if(phase<.5f) phase*2 else (phase-.5f)*2
        val a=Offset(route[segment].x*w,route[segment].y*h)
        val b=Offset(route[segment+1].x*w,route[segment+1].y*h)
        val ball=Offset(a.x+(b.x-a.x)*local,a.y+(b.y-a.y)*local)
        drawCircle(Color.White,5.dp.toPx(),ball)
        drawCircle(Color(0xFF101619),5.dp.toPx(),ball,style=Stroke(1.dp.toPx()))
    }
}

@Composable
internal fun EPTacticalLab(prefs: android.content.SharedPreferences, language: String) {
    val styles = listOf("استحواذ", "ضغط عالٍ", "مرتدات", "دفاع متوازن")
    val roles = listOf("حارس المرمى", "ظهير أيمن", "قلب دفاع أيمن", "قلب دفاع أيسر", "ظهير أيسر", "ارتكاز", "وسط", "وسط هجومي", "جناح أيمن", "مهاجم", "جناح أيسر")
    val defaultPositions = listOf(
        Offset(.50f,.91f), Offset(.18f,.76f), Offset(.39f,.79f), Offset(.61f,.79f), Offset(.82f,.76f),
        Offset(.38f,.61f), Offset(.62f,.60f), Offset(.50f,.43f), Offset(.18f,.29f), Offset(.50f,.20f), Offset(.82f,.29f)
    )
    var style by rememberSaveable { mutableStateOf(prefs.getString("ep_tactical_style", "استحواذ") ?: "استحواذ") }
    var selectedPlayer by rememberSaveable { mutableIntStateOf(6) }
    var tacticalQuery by rememberSaveable { mutableStateOf("") }
    var tacticalReview by rememberSaveable { mutableStateOf(prefs.getString("ep_tactical_review", "") ?: "") }
    var savedNotice by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val own = Color(0xFF35D6A0)
    val enemy = Color(0xFFFF7184)
    val pass = Color(0xFFFFD166)
    val positionsKey = "ep_tactical_free_positions"
    val playerPositions = remember {
        mutableStateListOf<Offset>().apply {
            val saved = prefs.getString(positionsKey, null)
            val restored = saved?.split(";")?.mapNotNull { pair ->
                val parts = pair.split(",")
                if (parts.size != 2) null else runCatching {
                    Offset(parts[0].toFloat().coerceIn(.06f,.94f), parts[1].toFloat().coerceIn(.08f,.94f))
                }.getOrNull()
            }.orEmpty()
            addAll(if (restored.size == 11) restored else defaultPositions)
        }
    }
    fun persistPositions() {
        prefs.edit().putString(positionsKey, playerPositions.joinToString(";") { "${it.x},${it.y}" }).apply()
        savedNotice = true
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text("TACTICAL CONTROL ROOM", color = EPGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Text(epLocalized("الملعب التكتيكي", language), color = EPText, fontSize = 23.sp, fontWeight = FontWeight.Black)
        Text(
            epLocalized("رتّب فريقك بنفسك. اسحب أي لاعب بإصبعك إلى المكان الذي تريده؛ لا توجد تشكيلات مفروضة أو أزرار تحريك محدودة.", language),
            color = EPMuted, fontSize = 11.sp, lineHeight = 18.sp
        )
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B3027)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, own.copy(alpha = .58f))
        ) {
            Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("LIVE TACTICAL BOARD", color = own, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text(epLocalized("اسحب اللاعبين مباشرة على الملعب", language), color = EPText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("11 / 11", color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                Canvas(
                    Modifier.fillMaxWidth().height(430.dp).clip(RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            var draggingPlayerIndex = -1
                            detectDragGestures(
                                onDragStart = { touch ->
                                    val nearest = playerPositions.indices.minByOrNull { index ->
                                        val p = playerPositions[index]
                                        val dx = touch.x - p.x * size.width
                                        val dy = touch.y - p.y * size.height
                                        dx * dx + dy * dy
                                    }
                                    draggingPlayerIndex = -1
                                    if (nearest != null) {
                                        val p = playerPositions[nearest]
                                        val dx = touch.x - p.x * size.width
                                        val dy = touch.y - p.y * size.height
                                        if (dx * dx + dy * dy <= 48.dp.toPx() * 48.dp.toPx()) {
                                            draggingPlayerIndex = nearest
                                            selectedPlayer = nearest
                                        }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (draggingPlayerIndex >= 0 && size.width > 0 && size.height > 0) {
                                        val old = playerPositions[draggingPlayerIndex]
                                        playerPositions[draggingPlayerIndex] = Offset(
                                            (old.x + dragAmount.x / size.width).coerceIn(.06f,.94f),
                                            (old.y + dragAmount.y / size.height).coerceIn(.08f,.94f)
                                        )
                                        prefs.edit().putString(positionsKey, playerPositions.joinToString(";") { "${it.x},${it.y}" }).apply()
                                        savedNotice = false
                                    }
                                },
                                onDragEnd = { draggingPlayerIndex = -1 },
                                onDragCancel = { draggingPlayerIndex = -1 }
                            )
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF176044), Color(0xFF0D4938), Color(0xFF123D32))))
                    for (i in 0..9) {
                        val y = h * i / 10f
                        drawLine(Color.White.copy(alpha = .035f), Offset(0f,y), Offset(w,y), 1.dp.toPx())
                    }
                    val line = Color.White.copy(alpha = .72f)
                    drawRoundRect(line, Offset(8.dp.toPx(),8.dp.toPx()), androidx.compose.ui.geometry.Size(w-16.dp.toPx(),h-16.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()), style = Stroke(1.7.dp.toPx()))
                    drawLine(line, Offset(8.dp.toPx(),h/2), Offset(w-8.dp.toPx(),h/2), 1.5.dp.toPx())
                    drawCircle(line, h*.105f, Offset(w/2,h/2), style = Stroke(1.5.dp.toPx()))
                    drawRect(line, Offset(w*.25f,8.dp.toPx()), androidx.compose.ui.geometry.Size(w*.5f,h*.13f), style = Stroke(1.5.dp.toPx()))
                    drawRect(line, Offset(w*.25f,h*.87f), androidx.compose.ui.geometry.Size(w*.5f,h*.13f), style = Stroke(1.5.dp.toPx()))
                    val foes = listOf(.50f to .08f,.18f to .22f,.39f to .20f,.61f to .20f,.82f to .22f,.25f to .39f,.50f to .38f,.75f to .39f,.18f to .62f,.50f to .64f,.82f to .62f)
                    foes.forEach { p ->
                        val center = Offset(p.first*w,p.second*h)
                        drawCircle(Color(0xFF541F32), 12.dp.toPx(), center)
                        drawCircle(enemy, 10.dp.toPx(), center)
                        drawCircle(Color.White.copy(alpha=.8f), 10.dp.toPx(), center, style=Stroke(1.dp.toPx()))
                    }
                    playerPositions.forEachIndexed { index, p ->
                        val center = Offset(p.x*w,p.y*h)
                        if (index == selectedPlayer) {
                            drawCircle(EPGold.copy(alpha=.22f), 23.dp.toPx(), center)
                            drawCircle(EPGold, 19.dp.toPx(), center, style=Stroke(2.dp.toPx()))
                        }
                        drawCircle(Color(0xFF07523E), 15.dp.toPx(), center + Offset(0f,2.dp.toPx()))
                        drawCircle(own, 13.dp.toPx(), center)
                        drawCircle(Color.White.copy(alpha=.95f), 13.dp.toPx(), center, style=Stroke(1.2.dp.toPx()))
                    }
                    val selected = playerPositions[selectedPlayer]
                    drawLine(
                        pass, Offset(selected.x*w,selected.y*h), Offset(w*.5f,h*.5f), 2.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(),6.dp.toPx()))
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    EPTacticalLegendItem(own, "فريقك")
                    EPTacticalLegendItem(enemy, "الخصم")
                    EPTacticalLegendItem(EPGold, "اللاعب المحدد")
                }
                Text(
                    epLocalized("المحدد الآن: ", language) + "${selectedPlayer+1} — ${epLocalized(roles[selectedPlayer], language)}",
                    color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
                Text(epLocalized("المس اللاعب واسحبه إلى أي نقطة داخل الملعب. يتم حفظ موضعه تلقائيًا على جهازك.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedButton(onClick = { selectedPlayer = (selectedPlayer - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f)) {
                        Text(epLocalized("اللاعب السابق", language), fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = { selectedPlayer = (selectedPlayer + 1).coerceAtMost(10) }, modifier = Modifier.weight(1f)) {
                        Text(epLocalized("اللاعب التالي", language), fontSize = 10.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedButton(
                        onClick = {
                            playerPositions.clear()
                            playerPositions.addAll(defaultPositions)
                            prefs.edit().remove(positionsKey).apply()
                            selectedPlayer = 6
                            savedNotice = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(epLocalized("إعادة الترتيب الافتراضي", language), fontSize = 9.sp) }
                    Button(onClick = { persistPositions() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C684E))) {
                        Text(epLocalized("حفظ ترتيب فريقي", language), fontSize = 10.sp)
                    }
                }
                Button(
                    onClick = {
                        var closePairs = 0
                        for (i in playerPositions.indices) for (j in i + 1 until playerPositions.size) {
                            val dx = playerPositions[i].x - playerPositions[j].x
                            val dy = playerPositions[i].y - playerPositions[j].y
                            if (kotlin.math.sqrt(dx*dx + dy*dy) < .085f) closePairs++
                        }
                        val horizontalSpread = playerPositions.maxOf { it.x } - playerPositions.minOf { it.x }
                        tacticalReview = when {
                            closePairs >= 4 -> "هناك تجمعات قريبة بين عدة لاعبين. وسّع المسافات واصنع زوايا تمرير أوضح."
                            horizontalSpread < .52f -> "الفريق ضيق عرضيًا. جرّب توسيع موقعي الجناحين مع إبقاء تغطية الظهيرين."
                            else -> "التوزيع يمنح عرضًا جيدًا. راجع المسافات بين الخطوط واترك دائمًا خيار تمرير قريبًا لحامل الكرة."
                        }
                        prefs.edit().putString("ep_tactical_review", tacticalReview).apply()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF244B3D))
                ) { Text("مراجعة توزيع فريقي", color = EPText, fontWeight = FontWeight.Bold) }
                if (tacticalReview.isNotBlank()) {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1D23)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EPGold.copy(alpha=.25f)), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tacticalReview, color = EPText, fontSize = 10.sp, lineHeight = 17.sp)
                            OutlinedButton(onClick = {
                                if (tacticalReview.contains("ضيق")) {
                                    playerPositions[1] = Offset(.16f,.76f)
                                    playerPositions[4] = Offset(.84f,.76f)
                                    playerPositions[8] = Offset(.10f,.32f)
                                    playerPositions[10] = Offset(.90f,.32f)
                                } else {
                                    playerPositions[5] = Offset(.34f,.61f)
                                    playerPositions[6] = Offset(.66f,.60f)
                                    playerPositions[7] = Offset(.50f,.42f)
                                }
                                persistPositions()
                                tacticalReview = "تم تطبيق تعديل مبدئي. راجع مواقع اللاعبين يدويًا ثم احفظ تشكيلتك."
                                prefs.edit().putString("ep_tactical_review", tacticalReview).apply()
                            }, modifier = Modifier.fillMaxWidth()) {
                                Text("طبّق التعديل المقترح على الملعب", color = EPGold, fontSize = 10.sp)
                            }
                        }
                    }
                }
                if (savedNotice) Text(epLocalized("تم حفظ ترتيب اللاعبين على هذا الجهاز.", language), color = own, fontSize = 10.sp)
            }
        }
        Text(epLocalized("أسلوب اللعب", language), color = EPGold, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            styles.forEach { item ->
                FilterChip(selected = style == item, onClick = { style = item; prefs.edit().putString("ep_tactical_style", item).apply() }, label = { Text(epLocalized(item, language)) })
            }
        }
        Text("TACTICAL SCENARIO SEARCH", color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
        Text("ابحث عن الموقف الذي تريد تعلّمه", color = EPText, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Text("اكتب مثلًا: كيف أحافظ على الكرة عند الاستلام؟ أو كيف يدافع الظهير واحد ضد واحد؟", color = EPMuted, fontSize = 10.sp, lineHeight = 17.sp)
        OutlinedTextField(
            value = tacticalQuery,
            onValueChange = { tacticalQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("اكتب الموقف أو المهارة التكتيكية…", color = EPMuted) },
            leadingIcon = { Text("⌕", color = EPGold, fontSize = 22.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EPGreen,
                unfocusedBorderColor = Color(0xFF365148),
                focusedTextColor = EPText,
                unfocusedTextColor = EPText,
                cursorColor = EPGold
            )
        )
        val normalizedQuery = tacticalQuery.trim().lowercase()
        val lessonTitle = when {
            normalizedQuery.contains("حارس") || normalizedQuery.contains("مرمى") -> "الخروج بالكرة كحارس مرمى"
            normalizedQuery.contains("مدافع") || normalizedQuery.contains("ظهير") || normalizedQuery.contains("واحد ضد واحد") -> "الدفاع المواجه وإغلاق المسار"
            normalizedQuery.contains("وسط") || normalizedQuery.contains("ارتكاز") -> "الاستلام وحماية الكرة كلاعب وسط"
            normalizedQuery.contains("حافظ") || normalizedQuery.contains("حماية") || normalizedQuery.contains("استلام") || normalizedQuery.contains("كرة") -> "حماية الكرة قبل وأثناء الاستلام"
            normalizedQuery.contains("مسح") -> "المسح البصري والاستلام المفتوح"
            normalizedQuery.contains("تمرير") || normalizedQuery.contains("باص") -> "التمرير تحت الضغط"
            normalizedQuery.contains("ضغط") -> "الخروج من الضغط وصناعة زاوية دعم"
            else -> "المبدأ التكتيكي: اقرأ المساحة قبل القرار"
        }
        val lessonSteps = when {
            lessonTitle.contains("حارس") -> listOf("افحص مواقع زملائك قبل وصول الكرة.", "افتح جسمك نحو الجهة التي تريد اللعب إليها.", "اختر تمريرة قصيرة آمنة إذا كان الخصم يغلق المسار الطويل.")
            lessonTitle.contains("الدفاع") -> listOf("اقترب بخطوات متزنة ولا تندفع.", "وجّه المهاجم بعيدًا عن العمق.", "انتظر اللمسة الثقيلة وتأكد من وجود تغطية خلفك.")
            lessonTitle.contains("كلاعب وسط") -> listOf("افحص كتفك قبل وصول الكرة لتعرف مكان المنافس.", "استقبل بجسم جانبي وبالقدم البعيدة عن الضغط.", "احمِ الكرة بجسمك دون دفع، ثم استدر إلى المساحة أو مرر للخيار الآمن.")
            lessonTitle.contains("حماية") -> listOf("امسح كتفك قبل الاستلام لتعرف مكان الضغط.", "استقبل بالقدم البعيدة واجعل جسمك بين المنافس والكرة.", "استخدم لمسة قصيرة إلى المساحة أو مرر للخيار الآمن.")
            lessonTitle.contains("المسح") -> listOf("انظر حولك قبل وصول الكرة ومرة أخرى أثناء تحركها.", "استقبل بجسم جانبي لتظهر لك خيارات أمامية وخلفية.", "اتخذ القرار قبل اللمسة الأولى متى أمكن.")
            lessonTitle.contains("التمرير") -> listOf("افحص المساحة وخط التمرير قبل الاستلام.", "ثبّت قدم الارتكاز ووجّه جسمك نحو الهدف.", "اختر وزن تمريرة يناسب سرعة زميلك والمسافة.")
            else -> listOf("ارفع رأسك وحدد موقع الكرة والزملاء والمنافسين.", "ابحث عن مساحة حرة خارج ظل ضغط الخصم.", "اختر أبسط حل يحافظ على استحواذ فريقك.")
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1D23)),
            shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, EPGreen.copy(alpha=.38f))) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ANIMATED TACTICAL BREAKDOWN", color = EPGreen, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("VISUAL", color = EPGold, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
                Text(lessonTitle, color = EPText, fontSize = 16.sp, fontWeight = FontWeight.Black)
                EPTacticalSearchVisual(lessonTitle)
                lessonSteps.forEachIndexed { index, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(Color(0xFF1C5C48)), contentAlignment = Alignment.Center) {
                            Text("${index+1}", color = EPGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                        Text(step, color = EPText, fontSize = 10.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
                    }
                }
                Button(
                    onClick = {
                        val search = Uri.encode("football coaching ${tacticalQuery.ifBlank { lessonTitle }} tactical animation tutorial")
                        context.startActivity(Intent(context, ExerciseDemoActivity::class.java)
                            .putExtra("exercise_title", lessonTitle)
                            .putExtra("exercise_url", "https://www.youtube.com/results?search_query=$search"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C5C48)),
                    shape = RoundedCornerShape(13.dp)
                ) { Text("شاهد فيديوهات شرح للموقف ↗", color = EPText, fontWeight = FontWeight.Bold) }
                Text("المشهد المتحرك داخل التطبيق رسم تكتيكي توضيحي، والفيديوهات تُعرض من نتائج YouTube؛ لا يُنشأ فيديو ذكاء اصطناعي مخصص تلقائيًا من دون خدمة توليد خارجية.", color = EPMuted, fontSize = 9.sp, lineHeight = 15.sp)
            }
        }
        Divider(color = Color(0xFF29443E))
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
private fun EPTraining(language: String) {
    val context = LocalContext.current
    var group by rememberSaveable { mutableStateOf(EPTrainingGroups.first()) }
    var chosenName by rememberSaveable { mutableStateOf(EPExercises.first().name) }
    var exerciseSearch by rememberSaveable { mutableStateOf("") }
    val exercises = EPExercises.filter { it.group == group && (exerciseSearch.isBlank() || it.name.contains(exerciseSearch, ignoreCase = true)) }
    LaunchedEffect(group, exerciseSearch) { chosenName = exercises.firstOrNull()?.name.orEmpty() }
    val selected = exercises.firstOrNull { it.name == chosenName } ?: exercises.firstOrNull()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(epLocalized("مكتبة القوة والحركة", language), color=EPGold, fontSize=21.sp, fontWeight=FontWeight.Black)
        Text(epLocalized("اختار مجموعة عضلية، ثم تمرينًا محددًا. 20 خيارًا لكل مجموعة عضلية؛ ابحث عن الحركة وافتح فيديو توضيحيًا من داخل التطبيق.", language), color=EPMuted, fontSize=11.sp, lineHeight=18.sp)
        Card(Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=Color(0xFF0D211C)), shape=RoundedCornerShape(20.dp),
            border=androidx.compose.foundation.BorderStroke(1.dp,EPGreen.copy(alpha=.35f))) {
            Column(Modifier.padding(14.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Text("200 EXERCISE OPTIONS", color=EPGold, fontSize=9.sp, fontWeight=FontWeight.Black, letterSpacing=1.4.sp)
                Text(epLocalized("10 مجموعات عضلية • 20 تمرينًا لكل مجموعة", language), color=EPText, fontSize=15.sp, fontWeight=FontWeight.Bold)
                Text(epLocalized("تختلف طريقة عرض الحركة حسب المصدر؛ روابط الفيديو التعليمية تحتاج اتصالًا بالإنترنت.", language), color=EPMuted, fontSize=10.sp, lineHeight=16.sp)
            }
        }
        EPTrainingGroups.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                row.forEach { item -> Box(Modifier.weight(1f)) { EPChip(item,group==item) { group=item } } }
                if(row.size<3) repeat(3-row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        OutlinedTextField(
            value = exerciseSearch,
            onValueChange = { exerciseSearch = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("ابحث عن تمرين داخل هذه المجموعة…", color = EPMuted) },
            leadingIcon = { Text("⌕", color = EPGold, fontSize = 21.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EPGreen, unfocusedBorderColor = Color(0xFF365148), focusedTextColor = EPText, unfocusedTextColor = EPText)
        )
        Text("تمارين ${group}", color=EPGold, fontSize=16.sp, fontWeight=FontWeight.Black)
        exercises.forEach { ex ->
            Card(Modifier.fillMaxWidth().clickable { chosenName=ex.name },
                colors=CardDefaults.cardColors(containerColor=if(chosenName==ex.name) Color(0xFF17372F) else EPPanel),
                border=androidx.compose.foundation.BorderStroke(1.dp,if(chosenName==ex.name) EPGreen.copy(alpha=.65f) else Color(0xFF25363D)),
                shape=RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text(ex.name, color=EPText, fontWeight=FontWeight.Bold, fontSize=12.sp)
                        Text(ex.target, color=EPMuted, fontSize=9.sp)
                        Text(ex.dose, color=EPGold, fontSize=10.sp, fontWeight=FontWeight.Bold)
                    }
                    Text(if(chosenName==ex.name) "●" else "○", color=EPGreen, fontSize=16.sp)
                }
            }
        }
        if(selected != null) {
            Card(Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=Color(0xFF0D1D23)),
                shape=RoundedCornerShape(22.dp), border=androidx.compose.foundation.BorderStroke(1.dp,EPGold.copy(alpha=.32f))) {
                Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text("EXERCISE DETAILS", color=EPGreen, fontSize=9.sp, fontWeight=FontWeight.Black, letterSpacing=1.2.sp)
                    Text(selected.name, color=EPText, fontSize=18.sp, fontWeight=FontWeight.Black)
                    Text("العضلات المستهدفة: ${selected.target}", color=EPGold, fontSize=11.sp, fontWeight=FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        EPInfoPill("الجرعة",selected.dose,Modifier.weight(1f))
                        EPInfoPill("الراحة",selected.rest,Modifier.weight(1f))
                    }
                    Text("الأدوات: ${selected.equipment}", color=EPMuted, fontSize=10.sp)
                    Text("طريقة الأداء: ${selected.cue}", color=EPText, fontSize=11.sp, lineHeight=19.sp)
                    Button(onClick={
                        context.startActivity(Intent(context,ExerciseDemoActivity::class.java)
                            .putExtra("exercise_title",selected.name)
                            .putExtra("exercise_url",selected.demoUrl))
                    }, modifier=Modifier.fillMaxWidth(), colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF1C5C48)),
                        shape=RoundedCornerShape(14.dp)) {
                        Text(epLocalized("شاهد فيديو توضيحي ↗", language), color=EPText, fontWeight=FontWeight.Black)
                    }
                    Text(epLocalized("يفتح نتائج فيديو تعليمية مرتبطة بالتمرين داخل التطبيق، ويحتاج اتصال إنترنت.", language), color=EPMuted, fontSize=9.sp, lineHeight=15.sp)
                }
            }
        }
        Card(Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=Color(0xFF211B12)), shape=RoundedCornerShape(16.dp)) {
            Text(epLocalized("مهم: التمارين في كل مجموعة مكتبة اختيارات، وليست حصة مطلوب تنفيذها كلها. ابدأ بحركات قليلة ومريحة، وتعلّم الأداء مع مدرب أو شخص بالغ مؤهل. لا تستخدم أوزانًا ثقيلة أو تحاول الوصول لأقصى حمل، وتوقف إذا ظهر ألم أو دوخة.", language),
                Modifier.padding(13.dp), color=Color(0xFFFFE1A3), fontSize=10.sp, lineHeight=17.sp)
        }
    }
}

@Composable
private fun EPInfoPill(label:String,value:String,modifier:Modifier=Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF17272B)).padding(10.dp), verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Text(label,color=EPGreen,fontSize=9.sp,fontWeight=FontWeight.Bold)
        Text(value,color=EPText,fontSize=10.sp,fontWeight=FontWeight.Bold)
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
private fun EPSkills(language: String) {
    val context= LocalContext.current
    var position by rememberSaveable { mutableStateOf(EPPositionNames[0]) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val skills=EPSkillsByPosition[position] ?: emptyList()
    val skill=skills[selected.coerceIn(0,skills.lastIndex)]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
        Text(epLocalized("مكتبة المهارات حسب المركز", language),color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
        Text(epLocalized("اختر مركزك؛ ستجد 20 مهارة عملية وروابط فيديو تعليمية لكل مهارة.", language),color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
        EPPositionNames.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                row.forEach { p -> EPChip(epLocalized(p, language),p==position) { position=p; selected=0 } }
            }
        }
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color(0xFF0D1D23)),shape=RoundedCornerShape(20.dp),
            border=androidx.compose.foundation.BorderStroke(1.dp,EPGold.copy(alpha=.3f))) {
            Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Text("SKILL ${selected+1} / 20",color=EPGreen,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                Text(skill.name,color=EPText,fontSize=17.sp,fontWeight=FontWeight.Black)
                Text(skill.purpose,color=EPGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Text(skill.cue,color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
                Button(onClick={
                    val query=Uri.encode("football ${position} ${skill.name} coaching drill tutorial")
                    context.startActivity(Intent(context, ExerciseDemoActivity::class.java).putExtra("exercise_title", skill.name).putExtra("exercise_url", "https://m.youtube.com/results?search_query=$query"))
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF1C5C48))) {
                    Text(epLocalized("ابحث عن فيديو تعليمي للمهارة ↗", language),color=EPText,fontWeight=FontWeight.Bold)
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
private fun EPPositions(language: String) {
    var selected by rememberSaveable { mutableStateOf(EPPositionNames[0]) }
    val profiles = mapOf(
        "حارس المرمى" to listOf(
            "الدور الأساسي" to "حماية المرمى ومنع التسديدات، مع تنظيم المدافعين والتواصل معهم.",
            "في الحالة الدفاعية" to "اختيار زاوية الوقوف، قراءة التسديدة، التعامل مع العرضيات، وتغطية المساحة خلف خط الدفاع.",
            "في بناء اللعب" to "استلام الكرة بهدوء، اختيار تمريرة آمنة، وتغيير جهة اللعب عندما يكون الخيار واضحًا.",
            "أهم الصفات" to "سرعة رد الفعل، التركيز، التوقيت، التواصل، والقرار الهادئ."
        ),
        "قلب الدفاع" to listOf(
            "الدور الأساسي" to "حماية المنطقة أمام المرمى، قيادة خط الدفاع، ومنع المهاجم من استلام الكرة بأريحية.",
            "في الحالة الدفاعية" to "تغطية العمق، قراءة التمريرات البينية، مراقبة تحركات المهاجم، والتعامل الآمن مع الكرات الهوائية.",
            "في بناء اللعب" to "التمرير القصير والقطري، الاستلام بجسم مفتوح، وتجاوز خط الضغط عندما تكون المساحة آمنة.",
            "أهم الصفات" to "التمركز، التوقع، التواصل، الهدوء، والقدرة على اتخاذ قرار سريع."
        ),
        "الظهير" to listOf(
            "الدور الأساسي" to "حماية الطرف ومساندة الجناح، مع توفير عرض هجومي دون ترك المساحة خلفه.",
            "في الحالة الدفاعية" to "الدفاع واحد ضد واحد، إغلاق خط العرضية، العودة للعمق، وتغطية قلب الدفاع عند الحاجة.",
            "في الحالة الهجومية" to "التداخل الخارجي والداخلي، العرضيات الأرضية، التمرير للخلف، ودعم الخروج بالكرة.",
            "أهم الصفات" to "التحمل الحركي، التوقيت، السرعة في التحول، والوعي بالمساحة."
        ),
        "وسط الملعب" to listOf(
            "الدور الأساسي" to "ربط الدفاع بالهجوم، التحكم في إيقاع اللعب، وتوفير زوايا تمرير مستمرة.",
            "في الحالة الدفاعية" to "غلق مسارات التمرير، التغطية أمام الدفاع، الضغط العكسي، ومساندة زملاء الوسط.",
            "في الحالة الهجومية" to "المسح البصري قبل الاستلام، اللعب من لمسة، التمرير العمودي، وتغيير اتجاه اللعب.",
            "أهم الصفات" to "الرؤية، التوازن، التحكم، دقة التمرير، والقدرة على قراءة اللعب."
        ),
        "الجناح" to listOf(
            "الدور الأساسي" to "توسيع الملعب، مواجهة الظهير، وخلق فرص للمهاجمين ولاعبي الوسط.",
            "في الحالة الهجومية" to "المراوغة واحد ضد واحد، الانطلاق على الخط أو للعمق، العرضية، والتمرير للخلف.",
            "في الحالة الدفاعية" to "مساندة الظهير، إغلاق خط التمرير للطرف، والضغط بزاوية تمنع التمرير السهل.",
            "أهم الصفات" to "التحكم بالكرة، تغيير السرعة، اتخاذ القرار، والتحرك دون كرة."
        ),
        "المهاجم" to listOf(
            "الدور الأساسي" to "تهديد المرمى، خلق المساحات، وربط اللعب مع زملائه في الثلث الهجومي.",
            "في التحرك" to "الانطلاق على كتف المدافع، التحرك القطري، تغيير الاتجاه، والهروب من الرقابة.",
            "في إنهاء الهجمة" to "اللمسة الأولى، التسديد المتزن، التعامل مع العرضيات، والاختيار بين التسديد والتمرير.",
            "أهم الصفات" to "التوقيت، الهدوء، التحرك الذكي، التعاون، والإنهاء الدقيق."
        ),
        "الارتكاز الدفاعي" to listOf(
            "الدور الأساسي" to "حماية المساحة أمام الدفاع وربط الخروج بالكرة.",
            "في الحالة الدفاعية" to "قراءة خطوط التمرير، التغطية، وإبطاء التحولات.",
            "في بناء اللعب" to "الاستلام المفتوح والتمرير الآمن وتغيير جهة اللعب.",
            "أهم الصفات" to "المسح البصري، التمركز، الهدوء، والتواصل."
        ),
        "وسط محوري" to listOf(
            "الدور الأساسي" to "الربط بين الخطوط ودعم الهجوم والدفاع.",
            "في الحالة الدفاعية" to "الضغط والتغطية واستعادة التوازن بعد فقد الكرة.",
            "في الحالة الهجومية" to "التحرك بعد التمرير وصناعة زوايا دعم والانطلاق المتأخر.",
            "أهم الصفات" to "التحمل الحركي، الرؤية، التوقيت، ودقة التمرير."
        ),
        "وسط هجومي" to listOf(
            "الدور الأساسي" to "صناعة الفرص وربط الوسط بالثلث الهجومي.",
            "في الحالة الهجومية" to "الاستلام بين الخطوط والتمرير البيني واختيار التسديد أو التمرير.",
            "في الحالة الدفاعية" to "توجيه الضغط وإغلاق المسار المركزي.",
            "أهم الصفات" to "الرؤية، الإبداع، سرعة القرار، والتحرك دون كرة."
        )
    )
    val skills = EPSkillsByPosition[selected] ?: emptyList()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(epLocalized("مدرسة المراكز", language),color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
        Text(epLocalized("اختار مركزك لعرض دوره الهجومي والدفاعي ومسؤولياته داخل الملعب.", language),color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
        EPPositionNames.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                row.forEach { p -> Box(Modifier.weight(1f)) { EPChip(epLocalized(p, language),p==selected) { selected=p } } }
            }
        }
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color(0xFF0D1D23)),shape=RoundedCornerShape(20.dp),
            border=androidx.compose.foundation.BorderStroke(1.dp,EPGold.copy(alpha=.3f))) {
            Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("POSITION PROFILE",color=EPGreen,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
                Text(selected,color=EPGold,fontSize=20.sp,fontWeight=FontWeight.Black)
                profiles[selected].orEmpty().forEach { (heading,body) ->
                    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text(heading,color=EPGreen,fontSize=11.sp,fontWeight=FontWeight.Bold)
                        Text(body,color=EPText,fontSize=11.sp,lineHeight=18.sp)
                    }
                }
                Text("عدد المهارات المتاحة لهذا المركز: ${skills.size}",color=EPGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Text(epLocalized("افتح «مهارات المراكز» لاختيار أي مهارة من العشرين، وقراءة هدفها وطريقة تنفيذها.", language),color=EPMuted,fontSize=10.sp,lineHeight=17.sp)
            }
        }
    }
}


@Composable
private fun EPProfile(prefs: android.content.SharedPreferences, language: String) {
    var name by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_name", prefs.getString("player_name", "") ?: "") ?: "") }
    var age by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_age", "") ?: "") }
    var height by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_height", "") ?: "") }
    var weight by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_weight", "") ?: "") }
    var position by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_position", prefs.getString("player_position", "وسط الملعب") ?: "وسط الملعب") ?: "وسط الملعب") }
    var secondaryPositionsText by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_secondary_positions", "") ?: "") }
    var foot by rememberSaveable { mutableStateOf(prefs.getString("ep_profile_foot", prefs.getString("preferred_foot", "اليمنى") ?: "اليمنى") ?: "اليمنى") }
    var saved by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(epLocalized("ملفي الشخصي", language), color = EPGold, fontSize = 21.sp, fontWeight = FontWeight.Black)
                Text(epLocalized("PLAYER PROFILE • بياناتك الرياضية", language), color = EPGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Text("✎", color = EPGold, fontSize = 25.sp)
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it; saved = false }, label = { Text(epLocalized("الاسم", language)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = age, onValueChange = { age = it.filter(Char::isDigit).take(2); saved = false }, label = { Text(epLocalized("العمر (اختياري)", language)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = height, onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' }.take(5); saved = false }, label = { Text(epLocalized("الطول سم (اختياري)", language)) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = weight, onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' }.take(5); saved = false }, label = { Text(epLocalized("الوزن كجم (اختياري)", language)) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Text("المركز الأساسي", color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                EPPositionNames.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { item -> Box(Modifier.weight(1f)) { EPChip(item, position == item) { position = item; secondaryPositionsText = secondaryPositionsText.split("|").filter { it.isNotBlank() && it != item }.joinToString("|"); saved = false } } }
                    }
                }
                Text("مراكز إضافية (يمكن اختيار أكثر من مركز)", color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                EPPositionNames.filter { it != position }.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { item ->
                            val selectedSecondary = secondaryPositionsText.split("|").contains(item)
                            Box(Modifier.weight(1f)) {
                                EPChip(item, selectedSecondary) {
                                    val selectedSet = secondaryPositionsText.split("|").filter { it.isNotBlank() }.toMutableSet()
                                    if (selectedSecondary) selectedSet.remove(item) else selectedSet.add(item)
                                    secondaryPositionsText = selectedSet.joinToString("|")
                                    saved = false
                                }
                            }
                        }
                    }
                }
                Text(epLocalized("القدم المفضلة", language), color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("اليمنى", "اليسرى", "كلتاهما").forEach { item -> EPChip(item, foot == item) { foot = item; saved = false } }
                }
                Button(onClick = {
                    prefs.edit().putString("ep_profile_name", name.trim())
                        .putString("ep_profile_age", age).putString("ep_profile_height", height)
                        .putString("ep_profile_weight", weight).putString("ep_profile_position", position.trim())
                        .putString("ep_profile_secondary_positions", secondaryPositionsText)
                        .putString("ep_profile_foot", foot)
                        .putString("player_name", name.trim()).putString("player_position", position.trim())
                        .putString("preferred_foot", foot).apply()
                    saved = true
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C5C48))) {
                    Text(epLocalized("حفظ التعديلات", language), color = EPText, fontWeight = FontWeight.Bold)
                }
                if (saved) Text(epLocalized("تم حفظ بيانات الملف على هذا الجهاز.", language), color = EPGreen, fontSize = 11.sp)
            }
        }
        Text(epLocalized("البيانات الاختيارية ليست مطلوبة لاستخدام التطبيق. لا نستخدم الطول أو الوزن لتحديد شكل جسم أو هدف لإنقاص الوزن، ويمكنك تركهما فارغين.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 17.sp)
        Text(epLocalized("لماذا لا نطلب النوع؟", language), color = EPGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(epLocalized("الإرشادات العامة هنا لا تحتاج إلى هذا البيان؛ لذلك لا نجمعه دون حاجة.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun EPHealthGeometryMetric(
    title: String,
    value: String,
    detail: String,
    accent: Color,
    shapeKind: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101C22)),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .32f))
    ) {
        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Canvas(Modifier.size(42.dp)) {
                val center = Offset(size.width/2, size.height/2)
                val radius = size.minDimension*.38f
                when(shapeKind % 3) {
                    0 -> drawCircle(Brush.sweepGradient(listOf(accent, EPGold, accent)), radius, center)
                    1 -> {
                        val path = Path().apply {
                            moveTo(center.x, center.y-radius)
                            lineTo(center.x+radius, center.y)
                            lineTo(center.x, center.y+radius)
                            lineTo(center.x-radius, center.y)
                            close()
                        }
                        drawPath(path, Brush.linearGradient(listOf(accent, EPGold)))
                    }
                    else -> {
                        val path = Path()
                        for(i in 0..5) {
                            val angle = Math.PI/3*i-Math.PI/2
                            val point=Offset(center.x+(kotlin.math.cos(angle)*radius).toFloat(),center.y+(kotlin.math.sin(angle)*radius).toFloat())
                            if(i==0) path.moveTo(point.x,point.y) else path.lineTo(point.x,point.y)
                        }
                        path.close()
                        drawPath(path, Brush.linearGradient(listOf(accent, EPGold)))
                    }
                }
                drawCircle(Color.White.copy(alpha=.7f), 2.2.dp.toPx(), center)
            }
            Text(title, color = EPMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = EPText, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(detail, color = accent, fontSize = 8.sp, lineHeight = 12.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onMinus, modifier = Modifier.weight(1f), contentPadding = PaddingValues(0.dp)) { Text("−", color = EPGold) }
                Button(onClick = onPlus, modifier = Modifier.weight(1f), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C5C48))) { Text("+", color = EPText) }
            }
        }
    }
}

@Composable
private fun EPHealth(prefs: android.content.SharedPreferences, language: String) {
    val dayKey = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
    var waterDay by rememberSaveable { mutableStateOf(prefs.getString("ep_water_day", "") ?: "") }
    var cups by rememberSaveable { mutableIntStateOf(if (waterDay == dayKey) prefs.getInt("ep_water_cups", 0) else 0) }
    var goal by rememberSaveable { mutableIntStateOf(prefs.getInt("ep_water_goal", 6).coerceIn(1, 12)) }
    var sleepHours by rememberSaveable { mutableIntStateOf(prefs.getInt("ep_sleep_hours", 8).coerceIn(0, 14)) }
    var energyLevel by rememberSaveable { mutableIntStateOf(prefs.getInt("ep_energy_level", 3).coerceIn(1, 5)) }
    var recoveryLevel by rememberSaveable { mutableIntStateOf(prefs.getInt("ep_recovery_level", 3).coerceIn(1, 5)) }
    LaunchedEffect(dayKey) {
        if (waterDay != dayKey) {
            waterDay = dayKey
            cups = 0
            prefs.edit().putString("ep_water_day", dayKey).putInt("ep_water_cups", 0).apply()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Column {
            Text(epLocalized("نظامك الصحي", language), color = EPGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(epLocalized("عادات يومية تساعدك على التدريب والتعافي بشكل متوازن.", language), color = EPMuted, fontSize = 11.sp)
        }
        Text("PLAYER WELLNESS MATRIX", color = EPGreen, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
        Text("مؤشراتك اليومية", color = EPGold, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.weight(1f)) {
                EPHealthGeometryMetric("النوم", "$sleepHours ساعة", "سجّل مدة نومك", Color(0xFF8B9CFF), 0,
                    { sleepHours=(sleepHours-1).coerceAtLeast(0); prefs.edit().putInt("ep_sleep_hours",sleepHours).apply() },
                    { sleepHours=(sleepHours+1).coerceAtMost(14); prefs.edit().putInt("ep_sleep_hours",sleepHours).apply() })
            }
            Box(Modifier.weight(1f)) {
                EPHealthGeometryMetric("طاقة اليوم", "$energyLevel / 5", "تقييمك الشخصي", Color(0xFFFFC857), 1,
                    { energyLevel=(energyLevel-1).coerceAtLeast(1); prefs.edit().putInt("ep_energy_level",energyLevel).apply() },
                    { energyLevel=(energyLevel+1).coerceAtMost(5); prefs.edit().putInt("ep_energy_level",energyLevel).apply() })
            }
            Box(Modifier.weight(1f)) {
                EPHealthGeometryMetric("التعافي", "$recoveryLevel / 5", "كيف تشعر اليوم؟", Color(0xFF35D6A0), 2,
                    { recoveryLevel=(recoveryLevel-1).coerceAtLeast(1); prefs.edit().putInt("ep_recovery_level",recoveryLevel).apply() },
                    { recoveryLevel=(recoveryLevel+1).coerceAtMost(5); prefs.edit().putInt("ep_recovery_level",recoveryLevel).apply() })
            }
        }
        Text("هذه مؤشرات متابعة ذاتية وليست قياسات طبية أو درجات أداء؛ استخدمها لملاحظة احتياجات الراحة فقط.", color = EPMuted, fontSize = 9.sp, lineHeight = 15.sp)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF0D211C)), shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, EPGreen.copy(alpha = .35f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(epLocalized("متابعة شرب المياه", language), color = EPGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text(epLocalized("سجّل أكوابك التقريبية خلال اليوم. الكوب هنا وحدة متابعة تختار حجمها، وليس وصفة طبية أو هدفًا إلزاميًا.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("$cups", color = EPGreen, fontSize = 34.sp, fontWeight = FontWeight.Black)
                        Text(epLocalized("أكواب مسجلة اليوم", language), color = EPMuted, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(epLocalized("هدف التذكير", language), color = EPMuted, fontSize = 9.sp)
                        Text("$goal أكواب", color = EPGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                LinearProgressIndicator(progress = { (cups.toFloat() / goal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = EPGreen, trackColor = Color(0xFF263A35))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { cups = (cups - 1).coerceAtLeast(0); prefs.edit().putInt("ep_water_cups", cups).apply() }, modifier = Modifier.weight(1f)) { Text(epLocalized("− كوب", language)) }
                    Button(onClick = { cups += 1; prefs.edit().putInt("ep_water_cups", cups).apply() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C5C48))) { Text(epLocalized("+ كوب", language)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(epLocalized("تعديل هدف التذكير:", language), color = EPMuted, fontSize = 10.sp)
                    TextButton(onClick = { goal = (goal - 1).coerceAtLeast(1); prefs.edit().putInt("ep_water_goal", goal).apply() }) { Text("−", color = EPGold) }
                    Text("$goal", color = EPText, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { goal = (goal + 1).coerceAtMost(12); prefs.edit().putInt("ep_water_goal", goal).apply() }) { Text("+", color = EPGold) }
                }
            }
        }
        Text(epLocalized("روتين كرة القدم واللياقة", language), color = EPGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Text(epLocalized("نموذج أسبوع مرن؛ بدّل الأيام حسب المدرسة والتمرين والنوم، ولا تجمع كل الوحدات في يوم واحد.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
        val week = listOf(
            "اليوم 1" to "مهارات بالكرة + إحماء وتهدئة.",
            "اليوم 2" to "لياقة عامة خفيفة وتوازن وحركة تحت إشراف.",
            "اليوم 3" to "راحة أو مشي مريح ولعب خفيف.",
            "اليوم 4" to "تمرير واستلام وتحرك بدون كرة.",
            "اليوم 5" to "لعب جماعي أو تدريب مركزك.",
            "اليوم 6" to "نشاط ممتع خفيف أو مرونة مريحة.",
            "اليوم 7" to "راحة وتعافٍ ونوم كافٍ."
        )
        week.forEach { (day, activity) ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(day, color = EPGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.width(62.dp))
                    Text(activity, color = EPText, fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
        }
        Text(epLocalized("التغذية المتوازنة", language), color = EPGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(epLocalized("• تناول وجبات منتظمة ومتنوعة، ولا تتخطَّ الوجبات من أجل التدريب.", language), color = EPText, fontSize = 11.sp, lineHeight = 17.sp)
                Text(epLocalized("• اجمع بين مصدر نشويات، وبروتين، وخضراوات أو فاكهة، ودهون مفيدة.", language), color = EPText, fontSize = 11.sp, lineHeight = 17.sp)
                Text(epLocalized("• قبل اللعب اختر وجبة مألوفة ومريحة، وبعده تناول وجبة أو وجبة خفيفة متوازنة.", language), color = EPText, fontSize = 11.sp, lineHeight = 17.sp)
                Text(epLocalized("• لا تحتاج إلى مكملات أو حمية خاصة لمجرد ممارسة كرة القدم.", language), color = EPText, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
        Text(epLocalized("ملاحظات مهمة", language), color = EPGold, fontSize = 14.sp, fontWeight = FontWeight.Black)
        Text(epLocalized("احتياجات المياه تختلف حسب الجو والتعرّق والنشاط والحالة الصحية؛ اشرب بانتظام واستجب للعطش ولا تجبر نفسك على كمية كبيرة. هذه إرشادات عامة وليست خطة طبية أو غذائية شخصية. ابدأ التدريب تدريجيًا، وتوقف عند الألم أو الدوخة، واستعن بمدرب مؤهل أو ولي أمر عند تنظيم التمرين.", language), color = EPMuted, fontSize = 10.sp, lineHeight = 17.sp)
    }
}



@Composable
private fun EPSettings(
    prefs: android.content.SharedPreferences,
    themeMode: String,
    soundsEnabled: Boolean,
    onThemeChange: (String) -> Unit,
    onSoundsChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var remindersEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("ep_training_reminders", false)) }
    var reminderHour by rememberSaveable { mutableIntStateOf(prefs.getInt("ep_reminder_hour", 18)) }
    val notificationPermission = if (android.os.Build.VERSION.SDK_INT >= 33)
        android.Manifest.permission.POST_NOTIFICATIONS else null
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            EPReminderScheduler.schedule(context, reminderHour)
            remindersEnabled = true
            prefs.edit().putBoolean("ep_training_reminders", true).apply()
        } else {
            remindersEnabled = false
            prefs.edit().putBoolean("ep_training_reminders", false).apply()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ACADEMY CONTROL", color = EPGreen, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
        Text("الإعدادات والتخصيص", color = EPGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, EPGold.copy(alpha=.28f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("مظهر الأكاديمية", color = EPText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("اختر طريقة عرض الواجهة مع الحفاظ على الهوية الذهبية والخضراء.", color = EPMuted, fontSize = 11.sp)
                listOf("system" to "حسب نظام الهاتف", "dark" to "داكن", "light" to "فاتح").forEach { (value, label) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onThemeChange(value) }.background(if(themeMode==value) Color(0xFF1B4438) else Color.Transparent).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = themeMode==value, onClick = { onThemeChange(value) }, colors = RadioButtonDefaults.colors(selectedColor = EPGold, unselectedColor = EPMuted))
                        Text(label, color = EPText, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        if(themeMode==value) Text("✓", color = EPGreen, fontWeight = FontWeight.Black)
                    }
                }
                Text("وضع توفير الطاقة: عند اختيار «حسب نظام الهاتف» تتبع الواجهة الوضع الداكن أو الفاتح الذي يحدده الجهاز.", color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
            }
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, EPGreen.copy(alpha=.28f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("الإشعارات والتذكيرات", color = EPText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("تذكير التدريب اليومي", color = EPText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("إشعار محلي على الجهاز في الموعد الذي تختاره.", color = EPMuted, fontSize = 10.sp)
                    }
                    Switch(checked = remindersEnabled, onCheckedChange = { enabled ->
                        if (enabled) {
                            if (notificationPermission != null && androidx.core.content.ContextCompat.checkSelfPermission(context, notificationPermission) != android.content.pm.PackageManager.PERMISSION_GRANTED) permissionLauncher.launch(notificationPermission)
                            else { EPReminderScheduler.schedule(context, reminderHour); remindersEnabled = true; prefs.edit().putBoolean("ep_training_reminders", true).apply() }
                        } else {
                            EPReminderScheduler.cancel(context); remindersEnabled = false; prefs.edit().putBoolean("ep_training_reminders", false).apply()
                        }
                    }, colors = SwitchDefaults.colors(checkedThumbColor = EPGold, checkedTrackColor = EPGreen))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("موعد التذكير", color = EPMuted, fontSize = 11.sp)
                    TextButton(onClick = { reminderHour = (reminderHour - 1).coerceAtLeast(7); prefs.edit().putInt("ep_reminder_hour", reminderHour).apply(); if(remindersEnabled) EPReminderScheduler.schedule(context, reminderHour) }) { Text("−", color = EPGold) }
                    Text(String.format(java.util.Locale.getDefault(), "%02d:00", reminderHour), color = EPText, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    TextButton(onClick = { reminderHour = (reminderHour + 1).coerceAtMost(22); prefs.edit().putInt("ep_reminder_hour", reminderHour).apply(); if(remindersEnabled) EPReminderScheduler.schedule(context, reminderHour) }) { Text("+", color = EPGold) }
                }
                Text("التذكير اختياري ويمكن إيقافه في أي وقت. لا يفرض جدولًا تدريبيًا يوميًا.", color = EPMuted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("أصوات الواجهة", color = EPText, fontSize = 13.sp, fontWeight = FontWeight.Bold); Text("صوت بسيط عند الضغط على الخانات.", color = EPMuted, fontSize = 10.sp) }
                Switch(checked = soundsEnabled, onCheckedChange = onSoundsChange, colors = SwitchDefaults.colors(checkedThumbColor = EPGold, checkedTrackColor = EPGreen))
            }
        }
        Text("ELITE PATH • تفضيلاتك محفوظة محليًا على هذا الجهاز.", color = EPMuted, fontSize = 10.sp)
    }
}



private data class EPConditioningDrill(val title:String,val category:String,val purpose:String,val dose:String,val recovery:String,val coaching:String)
private val epConditioningDrills = listOf(
 EPConditioningDrill("إحماء ديناميكي","الإحماء والحركة","تهيئة المفاصل والعضلات قبل اللعب","6–8 دقائق","بدون سباق أو إجهاد","ابدأ بالمشي ثم حركات ديناميكية مريحة للكاحل والورك والكتف. لا تستخدم الإطالات الارتدادية."),
 EPConditioningDrill("انطلاقات قصيرة متحكم بها","السرعة والتسارع","تحسين بداية الحركة والتدرج في السرعة","4–6 انطلاقات قصيرة","راحة مشي كاملة بين المحاولات","ابدأ بسرعة متوسطة وعلى أرض آمنة، وارفع السرعة تدريجيًا فقط مع بقاء الحركة متزنة."),
 EPConditioningDrill("تغيير اتجاه مخطط","الرشاقة وتغيير الاتجاه","التحكم في التباطؤ ثم تغيير المسار","4–6 جولات قصيرة","استرح حتى يعود التنفس لطبيعته","استخدم علامات أرضية واضحة ومسافات مريحة. ركّز على ثبات الركبة واتزان الجذع، لا على أقصى سرعة."),
 EPConditioningDrill("قفزات هبوط هادئ","القوة الوظيفية والقدرة","التدرب على الهبوط المتزن","2 مجموعات صغيرة","راحة كافية بين المجموعات","قفزات منخفضة فقط وعلى سطح غير زلق، واهبط بهدوء مع ثني مريح للركبتين. أوقف التمرين عند الألم."),
 EPConditioningDrill("سكوات وزن الجسم","القوة الوظيفية والقدرة","تقوية نمط الجلوس والوقوف المستخدم في اللعب","2 × 8 تكرارات مريحة","60–90 ثانية","حافظ على القدمين ثابتتين والركبتين باتجاه أصابع القدم. لا تضف أوزانًا ثقيلة أو تختبر أقصى حمل."),
 EPConditioningDrill("توازن رجل واحدة","التوازن وثبات الجذع","تحسين التحكم في الجسم على قدم واحدة","2 × 20 ثانية لكل جانب","30–45 ثانية","قف قرب حائط للاستناد عند الحاجة، وحافظ على الحوض والجذع ثابتين."),
 EPConditioningDrill("بلانك معدل","التوازن وثبات الجذع","تنمية ثبات الجذع دون إجهاد زائد","2 × 15–25 ثانية","45–60 ثانية","يمكن أداء النسخة على الركبتين. تنفس بصورة طبيعية وتوقف إذا فقدت وضعية الجسم."),
 EPConditioningDrill("جري سهل متواصل","التحمل والاستشفاء","بناء قاعدة هوائية تدريجية","8–15 دقيقة بوتيرة تسمح بالكلام","مشي هادئ بعدها","اجعل الشدة سهلة ومريحة، وزد المدة تدريجيًا عبر الأسابيع لا السرعة والمسافة معًا."),
 EPConditioningDrill("حركة الكاحل والورك","المرونة والحركة","الحفاظ على مدى حركة مريح للمفاصل","4–6 دقائق","حركة هادئة","تحرك ضمن مدى مريح دون دفع المفصل بالقوة أو الوصول إلى الألم."),
 EPConditioningDrill("مشي وتهدئة","الاستشفاء والتهدئة","خفض شدة النشاط تدريجيًا","5 دقائق","تنفس طبيعي","اختم المشي بهدوء واشرب الماء حسب العطش والظروف.")
)
@Composable
private fun EPFootballConditioning(language:String) {
 val categories=listOf("الكل","الإحماء والحركة","السرعة والتسارع","الرشاقة وتغيير الاتجاه","القوة الوظيفية والقدرة","التوازن وثبات الجذع","التحمل والاستشفاء","المرونة والحركة")
 var category by rememberSaveable { mutableStateOf("الكل") }
 var chosen by rememberSaveable { mutableStateOf("إحماء ديناميكي") }
 val items=epConditioningDrills.filter { category=="الكل" || it.category==category }
 val active=items.firstOrNull { it.title==chosen } ?: items.firstOrNull()
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text("التطوير البدني للاعب كرة القدم",color=EPGold,fontSize=21.sp,fontWeight=FontWeight.Black)
  Text("لياقة مرتبطة بالملعب: حركة، سرعة، رشاقة، قوة وظيفية، توازن وتحمل. هذه مكتبة تأسيسية وليست برنامج أحمال قصوى.",color=EPMuted,fontSize=12.sp,lineHeight=19.sp)
  Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF10251F)),shape=RoundedCornerShape(18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,EPGreen.copy(alpha=.35f))) {
   Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
    Text("FOOTBALL PERFORMANCE",color=EPGold,fontSize=10.sp,fontWeight=FontWeight.Black,letterSpacing=1.3.sp)
    Text("افصل بين المهارة بالكرة واللياقة البدنية",color=EPText,fontSize=15.sp,fontWeight=FontWeight.Bold)
    Text("اختر فئة لعرض التدريبات المناسبة. ابدأ تدريجيًا، وخصص أيام راحة، ولا تتمرن عبر الألم أو الإرهاق.",color=EPMuted,fontSize=11.sp,lineHeight=18.sp)
   }
  }
  categories.chunked(2).forEach { row -> Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
   row.forEach { c -> Box(Modifier.weight(1f)) { EPChip(c,c==category){category=c;chosen=epConditioningDrills.firstOrNull{c=="الكل"||it.category==c}?.title.orEmpty()} } }
  } }
  items.forEach { drill ->
   Card(Modifier.fillMaxWidth().clickable { chosen=drill.title },colors=CardDefaults.cardColors(containerColor=if(chosen==drill.title) Color(0xFF17382D) else EPPanel),shape=RoundedCornerShape(16.dp),border=androidx.compose.foundation.BorderStroke(1.dp,if(chosen==drill.title) EPGold.copy(alpha=.6f) else EPGreen.copy(alpha=.18f))) {
    Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
     Text(drill.title,color=EPText,fontWeight=FontWeight.Bold,fontSize=14.sp)
     Text(drill.category,color=EPGreen,fontSize=10.sp)
     if(chosen==drill.title){Text(drill.purpose,color=EPGold,fontSize=11.sp);Text("الجرعة: ${drill.dose}  •  الراحة: ${drill.recovery}",color=EPText,fontSize=11.sp);Text(drill.coaching,color=EPMuted,fontSize=11.sp,lineHeight=18.sp)}
    }
   }
  }
 }
}
private data class EPFootballSkill(val name:String,val category:String,val positions:String,val focus:String,val practice:String)
private val epFootballSkills=listOf(
 EPFootballSkill("التمرير القصير","التمرير","كل المراكز","دقة التمرير واللعب تحت الضغط","تمرّن مع زميل على تمريرتين بالقدمين ثم تحرك لزاوية تمرير جديدة."),
 EPFootballSkill("التمرير الطويل","التمرير","الظهير، الوسط، الارتكاز","تغيير جهة اللعب وتجاوز الضغط","ابدأ بمسافة قصيرة ودقة مريحة، ثم زد المسافة تدريجيًا."),
 EPFootballSkill("اللمسة الأولى","الاستلام والتحكم","كل المراكز","تهيئة الكرة بعيدًا عن ضغط المنافس","استلم من زوايا مختلفة ووجّه اللمسة إلى مساحة آمنة قبل التمريرة التالية."),
 EPFootballSkill("التحكم بالكرة","الاستلام والتحكم","كل المراكز","الحفاظ على الكرة أثناء الحركة","استخدم لمسات قصيرة بالقدمين مع رفع النظر دوريًا."),
 EPFootballSkill("المراوغة وتغيير الاتجاه","المراوغة","الأجنحة، الوسط، الظهير","تجاوز المنافس مع حماية الكرة","ضع علامات واسعة وغيّر الاتجاه بتحكم، ثم أضف مدافعًا سلبيًا عند توفر مدرب."),
 EPFootballSkill("التسديد","التسديد","المهاجم، الوسط، الأجنحة","التوازن والتصويب الدقيق","ابدأ بتسديدات أرضية خفيفة نحو هدف واسع، مع تثبيت القدم الداعمة."),
 EPFootballSkill("العرضيات","التمرير","الظهير، الجناح","إرسال الكرة إلى منطقة مناسبة","تدرّب على رفع الكرة من الثبات ثم الحركة، مع التركيز على الدقة لا القوة."),
 EPFootballSkill("التمركز الدفاعي","الدفاع والتمركز","قلب الدفاع، الظهير، الارتكاز","حماية المساحة وتوجيه المهاجم","حافظ على مسافة مناسبة بينك وبين المنافس وراقب الكرة والمساحة خلفك."),
 EPFootballSkill("الاعتراض وقطع خطوط التمرير","الدفاع والتمركز","الارتكاز، الدفاع","قراءة مسار التمرير","تدرّب على التحرك الجانبي وإغلاق زاوية التمرير دون اندفاع أو تدخل خطر."),
 EPFootballSkill("المسح البصري قبل الاستلام","الوعي والتحرك","الوسط، الارتكاز، كل المراكز","معرفة الخيارات قبل وصول الكرة","انظر حولك قبل استلام التمريرة وحدد خيارين آمنين على الأقل."),
 EPFootballSkill("التحرك بدون كرة","الوعي والتحرك","كل المراكز","خلق زاوية تمرير ومساحة","بعد التمرير تحرك إلى مساحة جديدة واظهر لزميلك بدل الوقوف."),
 EPFootballSkill("الضربات الرأسية الآمنة","الهوائيات","الدفاع، المهاجم","التوقيت والتمركز الهوائي","تعلم الأساسيات مع مدرب مؤهل فقط؛ لا تكرر ضربات الرأس ولا تتدرب عليها منفردًا.")
)
@Composable
private fun EPFootballSkillVisual(skill: EPFootballSkill) {
    val motion = rememberInfiniteTransition(label = "skill-visual-${skill.name}")
    val phase by motion.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "skill-ball-motion"
    )
    val mode = when {
        skill.name.contains("تمرير قصير") -> 0
        skill.name.contains("طويل") || skill.name.contains("عرضيات") -> 1
        skill.name.contains("لمسة") || skill.name.contains("استلام") -> 2
        skill.name.contains("مراوغة") -> 3
        skill.name.contains("تسديد") -> 4
        skill.name.contains("دفاع") || skill.name.contains("اعتراض") -> 5
        skill.name.contains("مسح") -> 6
        skill.name.contains("تحرك") -> 7
        else -> 8
    }
    Canvas(Modifier.fillMaxWidth().height(174.dp).clip(RoundedCornerShape(16.dp))) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF176044), Color(0xFF082B22))))
        val line = Color.White.copy(alpha = .42f)
        drawRoundRect(line, Offset(7.dp.toPx(), 7.dp.toPx()), androidx.compose.ui.geometry.Size(w - 14.dp.toPx(), h - 14.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(9.dp.toPx()), style = Stroke(1.dp.toPx()))
        drawLine(line, Offset(w / 2, 7.dp.toPx()), Offset(w / 2, h - 7.dp.toPx()), 1.dp.toPx())
        drawCircle(line, h * .15f, Offset(w / 2, h / 2), style = Stroke(1.dp.toPx()))
        val green = Color(0xFF35D6A0)
        val red = Color(0xFFFF7184)
        val gold = Color(0xFFFFD166)
        val home: List<Offset>
        val away: List<Offset>
        val route: List<Offset>
        when (mode) {
            0 -> {
                home = listOf(Offset(.22f,.60f), Offset(.48f,.48f), Offset(.76f,.62f))
                away = listOf(Offset(.40f,.25f), Offset(.68f,.28f))
                route = listOf(home[0], home[1], home[2])
            }
            1 -> {
                home = listOf(Offset(.12f,.72f), Offset(.40f,.55f), Offset(.68f,.38f), Offset(.88f,.22f))
                away = listOf(Offset(.38f,.28f), Offset(.63f,.22f))
                route = listOf(home[0], home[1], home[2], home[3])
            }
            2 -> {
                home = listOf(Offset(.26f,.55f), Offset(.52f,.48f), Offset(.78f,.52f))
                away = listOf(Offset(.50f,.24f), Offset(.73f,.27f))
                route = listOf(home[0], home[1], home[2])
            }
            3 -> {
                home = listOf(Offset(.18f,.70f), Offset(.50f,.48f), Offset(.82f,.70f))
                away = listOf(Offset(.35f,.32f), Offset(.65f,.30f), Offset(.50f,.72f))
                route = listOf(home[0], Offset(.36f,.53f), Offset(.58f,.38f), home[2])
            }
            4 -> {
                home = listOf(Offset(.18f,.72f), Offset(.48f,.58f), Offset(.70f,.38f))
                away = listOf(Offset(.55f,.25f), Offset(.78f,.23f))
                route = listOf(home[0], home[1], Offset(.88f,.12f))
            }
            5 -> {
                home = listOf(Offset(.18f,.58f), Offset(.38f,.68f), Offset(.60f,.61f))
                away = listOf(Offset(.78f,.43f), Offset(.90f,.52f), Offset(.70f,.23f))
                route = listOf(away[0], Offset(.62f,.49f), home[2])
            }
            6 -> {
                home = listOf(Offset(.20f,.68f), Offset(.50f,.52f), Offset(.80f,.68f))
                away = listOf(Offset(.34f,.28f), Offset(.66f,.28f))
                route = listOf(home[1], Offset(.36f,.34f), Offset(.64f,.34f))
            }
            7 -> {
                home = listOf(Offset(.16f,.68f), Offset(.42f,.54f), Offset(.60f,.48f), Offset(.84f,.30f))
                away = listOf(Offset(.32f,.27f), Offset(.60f,.25f))
                route = listOf(home[1], Offset(.53f,.30f), home[3])
            }
            else -> {
                home = listOf(Offset(.20f,.65f), Offset(.45f,.50f), Offset(.72f,.34f))
                away = listOf(Offset(.42f,.24f), Offset(.66f,.22f))
                route = listOf(home[0], home[1], home[2])
            }
        }
        for (i in 0 until route.size - 1) {
            drawLine(gold.copy(alpha = .9f), Offset(route[i].x*w, route[i].y*h), Offset(route[i+1].x*w, route[i+1].y*h), 2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 4.dp.toPx())))
        }
        home.forEach { p ->
            val c = Offset(p.x*w, p.y*h)
            drawCircle(Color(0xFF06271E), 12.dp.toPx(), c)
            drawCircle(green, 9.dp.toPx(), c)
            drawCircle(Color.White.copy(alpha = .85f), 2.dp.toPx(), c)
        }
        away.forEach { p ->
            val c = Offset(p.x*w, p.y*h)
            drawCircle(Color(0xFF421A25), 12.dp.toPx(), c)
            drawCircle(red, 9.dp.toPx(), c)
        }
        val seg = (phase * (route.size - 1)).toInt().coerceIn(0, route.size - 2)
        val local = (phase * (route.size - 1) - seg).coerceIn(0f, 1f)
        val a = route[seg]
        val b = route[seg + 1]
        val ball = Offset((a.x + (b.x-a.x)*local)*w, (a.y + (b.y-a.y)*local)*h)
        drawCircle(Color.White, 6.dp.toPx(), ball)
        drawCircle(Color(0xFF111820), 6.dp.toPx(), ball, style = Stroke(1.dp.toPx()))
        if (mode == 6) {
            drawCircle(gold.copy(alpha = .7f), 22.dp.toPx(), Offset(home[1].x*w, home[1].y*h), style = Stroke(2.dp.toPx()))
            drawLine(gold.copy(alpha = .55f), Offset(home[1].x*w, home[1].y*h), Offset(.25f*w,.18f*h), 1.5.dp.toPx())
            drawLine(gold.copy(alpha = .55f), Offset(home[1].x*w, home[1].y*h), Offset(.76f*w,.18f*h), 1.5.dp.toPx())
        }
    }
}

@Composable
private fun EPManagerReports(prefs: android.content.SharedPreferences, language: String) {
    val dimensions = listOf(
        "التمرير" to "ep_eval_passing",
        "الاستلام والتحكم" to "ep_eval_control",
        "الدفاع والتمركز" to "ep_eval_defending",
        "الوعي التكتيكي" to "ep_eval_tactics",
        "التحرك بدون كرة" to "ep_eval_movement",
        "اللياقة والتعافي" to "ep_eval_fitness"
    )
    val values = remember {
        mutableStateListOf<Float>().apply {
            dimensions.forEach { (_, key) -> add(prefs.getInt(key, 5).coerceIn(1, 10).toFloat()) }
        }
    }
    var sessionTitle by rememberSaveable { mutableStateOf(prefs.getString("ep_manager_last_session", "") ?: "") }
    var sessionNotes by rememberSaveable { mutableStateOf(prefs.getString("ep_manager_notes", "") ?: "") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val average = values.average().toFloat()
    val date = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("إدارة اللاعب والتقارير", color = EPGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text("PLAYER DEVELOPMENT • سجل الأداء ومراجعة التقدم", color = EPGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF10251F)), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, EPGold.copy(alpha=.35f))) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("تقرير الأداء الحالي", color = EPGold, fontSize = 11.sp, fontWeight = FontWeight.Black)
                Text(String.format(java.util.Locale.US, "%.1f / 10", average), color = EPText, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text("متوسط تقديري لمراجعتك الذاتية، وليس حكمًا احترافيًا أو تشخيصًا لقدرتك.", color = EPMuted, fontSize = 10.sp, lineHeight = 16.sp)
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color(0xFF263B36))) {
                    Box(Modifier.fillMaxWidth((average / 10f).coerceIn(0f,1f)).fillMaxHeight().background(Brush.horizontalGradient(listOf(EPGreen, EPGold))))
                }
            }
        }
        Text("مراجعة الجوانب الفنية", color = EPGold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        dimensions.forEachIndexed { index, item ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = EPPanel), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.first, color = EPText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(values[index].toInt().toString() + "/10", color = EPGold, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                    Slider(value = values[index], onValueChange = { values[index] = it; saved = false }, valueRange = 1f..10f, steps = 8, colors = SliderDefaults.colors(thumbColor = EPGold, activeTrackColor = EPGreen))
                }
            }
        }
        Text("سجل آخر جلسة تدريب", color = EPGold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = sessionTitle, onValueChange = { sessionTitle = it; saved = false }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("نوع الجلسة أو هدفها") })
        OutlinedTextField(value = sessionNotes, onValueChange = { sessionNotes = it; saved = false }, modifier = Modifier.fillMaxWidth(), minLines = 3, label = { Text("ملاحظاتك: ما الذي تحسن؟ وما الذي يحتاج مراجعة؟") })
        Button(onClick = {
            val edit = prefs.edit()
            dimensions.forEachIndexed { index, item -> edit.putInt(item.second, values[index].toInt()) }
            edit.putString("ep_manager_last_session", sessionTitle.trim())
            edit.putString("ep_manager_notes", sessionNotes.trim())
            edit.putString("ep_manager_report_date", date)
            edit.apply()
            saved = true
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C5C48))) {
            Text("حفظ التقرير على الجهاز", color = EPText, fontWeight = FontWeight.Bold)
        }
        if (saved) Text("تم حفظ تقريرك بتاريخ $date", color = EPGreen, fontSize = 11.sp)
        val previousDate = prefs.getString("ep_manager_report_date", "") ?: ""
        if (!saved && previousDate.isNotBlank()) Text("آخر تقرير محفوظ: $previousDate", color = EPMuted, fontSize = 10.sp)
        Text("استخدم التقييم لملاحظة التغير مع الوقت، واطلب ملاحظات مدربك عند توفره. لا تقارن درجاتك بلاعبين آخرين ولا تجعل الرقم هدفًا بحد ذاته.", color = EPMuted, fontSize = 10.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun EPFootballSkills(language:String) {
 val categories=listOf("الكل","التمرير","الاستلام والتحكم","المراوغة","التسديد","الدفاع والتمركز","الوعي والتحرك","الهوائيات")
 var category by rememberSaveable { mutableStateOf("الكل") }
 var selected by rememberSaveable { mutableStateOf("التمرير القصير") }
 val skills=epFootballSkills.filter{category=="الكل"||it.category==category}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
  Text("مكتبة المهارات الكروية",color=EPGold,fontSize=21.sp,fontWeight=FontWeight.Black)
  Text("مهارات بالكرة وبدونها، منفصلة عن تدريبات اللياقة البدنية. اختر نوع المهارة ثم افتح التدريب.",color=EPMuted,fontSize=12.sp,lineHeight=18.sp)
  categories.chunked(2).forEach { row -> Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) { row.forEach{c->Box(Modifier.weight(1f)){EPChip(c,c==category){category=c;selected=epFootballSkills.firstOrNull{c=="الكل"||it.category==c}?.name.orEmpty()}}} } }
  skills.forEach { skill ->
   Card(Modifier.fillMaxWidth().clickable{selected=skill.name},colors=CardDefaults.cardColors(containerColor=if(selected==skill.name) Color(0xFF17382D) else EPPanel),shape=RoundedCornerShape(16.dp),border=androidx.compose.foundation.BorderStroke(1.dp,if(selected==skill.name) EPGold.copy(alpha=.55f) else EPGreen.copy(alpha=.18f))) {
    Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
     Text(skill.name,color=EPText,fontWeight=FontWeight.Bold,fontSize=14.sp)
     Text(skill.category+" • "+skill.positions,color=EPGreen,fontSize=10.sp)
     if(selected==skill.name){ EPFootballSkillVisual(skill); Text(skill.focus,color=EPGold,fontSize=11.sp);Text(skill.practice,color=EPMuted,fontSize=11.sp,lineHeight=18.sp) }
    }
   }
  }
 }
}

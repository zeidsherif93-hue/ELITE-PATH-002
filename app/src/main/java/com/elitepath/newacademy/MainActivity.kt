package com.elitepath.newacademy
import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import android.net.Uri
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource


private fun tr(value:String, language:String):String = value

private val Gold=Color(0xFFD6AE52); private val Deep=Color(0xFF041711); private val Green=Color(0xFF103B2D); private val Cream=Color(0xFFF2E8D0)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App()}}}
data class Lesson(val name:String,val detail:String,val key:String)
data class Category(val name:String,val lessons:List<Lesson>)
private val physical=listOf(
 Category("السرعة والانطلاق",listOf(Lesson("السرعة القصوى","تحسين ميكانيكية الجري والسرعة تدريجياً","sprint_speed"),Lesson("التسارع","خطوات الانطلاق والتحكم في أول أمتار","acceleration"),Lesson("سرعة رد الفعل","الاستجابة لإشارة بصرية أو صوتية","reaction_speed"),Lesson("ميكانيكية العدو","تنسيق حركة الذراعين والجذع أثناء الجري","sprint_mechanics"),Lesson("تسارع أول خطوة","انطلاق تدريجي بخطوات متزنة","first_step_acceleration"),Lesson("سرعة التباطؤ","التحكم في خفض السرعة قبل تغيير الاتجاه","speed_braking"))),
 Category("التحمل واللياقة",listOf(Lesson("التحمل الهوائي","بناء القدرة على الاستمرار بوتيرة مناسبة","aerobic_endurance"),Lesson("التحمل المتقطع","التبديل المنظم بين فترات الحركة والراحة","interval_endurance"),Lesson("الاستشفاء النشط","حركة خفيفة بعد المجهود","active_recovery"),Lesson("التحمل الهوائي المتدرج","رفع مدة النشاط بشكل تدريجي ومريح","graded_aerobic"),Lesson("الجهد المتقطع بالكرة","فترات لعب قصيرة تتخللها راحة كافية","ball_interval"),Lesson("العودة للهدوء","تنظيم التنفس والحركة بعد المجهود","cooldown_breathing"))),
 Category("قوة الرجلين",listOf(Lesson("قوة الفخذين","تقوية وظيفية بحركة متحكم بها","thigh_strength"),Lesson("عضلات الساق والكاحل","دعم الثبات والتحكم في الخطوة","calf_ankle"),Lesson("قوة الورك","دعم الحركة الجانبية وثبات الحوض","hip_strength"))),
 Category("القوة الوظيفية",listOf(Lesson("ثبات الجذع","التحكم في وضع الجسم أثناء الحركة","core_stability"),Lesson("قوة الجزء العلوي","دعم التوازن والثبات في الالتحامات الآمنة","upper_body"),Lesson("القوة أحادية الطرف","توازن وتحكم كل رجل على حدة","single_leg_strength"),Lesson("القرفصاء بوزن الجسم","تعلم نمط الحركة والتحكم دون أوزان خارجية","bodyweight_squat"),Lesson("اندفاع أمامي متزن","خطوة أمامية مع اتزان ومحاذاة المفاصل","forward_lunge"),Lesson("رفع السمانة","دعم عضلات الساق والكاحل بحركة متحكم بها","calf_raise"),Lesson("جسر الورك","تنشيط عضلات الورك والخلفية","glute_bridge"))),
 Category("الرشاقة وتغيير الاتجاه",listOf(Lesson("تغيير الاتجاه","خفض مركز الثقل والتحكم قبل تغيير المسار","change_direction"),Lesson("التحرك الجانبي","خطوات جانبية متزنة","lateral_movement"),Lesson("التوقف وإعادة الانطلاق","التحكم في التباطؤ ثم التسارع","deceleration"))),
 Category("التوازن والثبات",listOf(Lesson("التوازن الديناميكي","الثبات أثناء الحركة وتغيير الاتجاه","dynamic_balance"),Lesson("ثبات الكاحل والركبة","محاذاة المفاصل والتحكم الحركي","joint_stability"),Lesson("توازن الرجل الواحدة","تثبيت الجسم مع الحفاظ على التنفس","single_leg_balance"),Lesson("اتزان الهبوط","استقبال وزن الجسم بثبات بعد قفزة بسيطة","landing_balance"))),
 Category("القفز والهبوط",listOf(Lesson("تقنية الارتقاء","قفزات تدريجية مع تحكم جيد","jumping"),Lesson("الهبوط الآمن","الهبوط الهادئ مع ثني الركبتين","landing_control"),Lesson("الوثب الخفيف","قفزات منخفضة مع فترات راحة مناسبة","low_level_hops"))),
 Category("المرونة والحركة",listOf(Lesson("حركة مفصل الورك","تحسين مدى الحركة المريح","hip_mobility"),Lesson("حركة الكاحل","مدى حركة الكاحل أثناء الجري","ankle_mobility"),Lesson("مرونة ديناميكية","حركات إحماء متدرجة قبل النشاط","dynamic_mobility"),Lesson("حركة العمود الصدري","تحسين دوران الجزء العلوي براحة","thoracic_mobility"),Lesson("حركة أوتار الفخذ","مدى حركة مريح دون دفع أو ألم","hamstring_mobility"))),
 Category("التوافق العصبي العضلي",listOf(Lesson("توافق القدمين","تنسيق حركة القدمين مع النظر","foot_coordination"),Lesson("التوافق البصري الحركي","ربط متابعة الكرة بحركة الجسم","visual_motor"),Lesson("خطوات إيقاعية","تغيير نمط الخطوات بإيقاع متحكم به","rhythm_steps"),Lesson("توافق الكرة والقدم","تبادل لمسات بسيطة بالقدمين مع النظر للأمام","ball_foot_coordination"))),
 Category("عضلات الوقاية والدعم",listOf(Lesson("التحكم حول الركبة","تمارين اتزان وتحكم دون أحمال مبالغ فيها","knee_control"),Lesson("دعم أوتار الفخذ","تقوية تدريجية مناسبة للعمر","hamstring_support"),Lesson("تثبيت الحوض","تحكم الجذع والحوض أثناء الحركة","pelvic_stability"),Lesson("اتزان عضلات الجذع","ثبات الجذع أثناء حركة الأطراف","trunk_control"),Lesson("دعم عضلات الفخذ الخلفية","تقوية تدريجية تحت إشراف مناسب","posterior_chain_support"))),
 Category("الاستعداد والتعافي",listOf(Lesson("الإحماء قبل التدريب","رفع النشاط تدريجياً قبل المجهود","warmup"),Lesson("التهدئة بعد التدريب","خفض المجهود تدريجياً بعد الانتهاء","cooldown"),Lesson("الراحة والنوم","أهمية التعافي والنوم المنتظم","recovery_sleep"))),
 Category("القوة الخاصة بكرة القدم",listOf(Lesson("القوة أثناء الجري","تنسيق حركة الذراعين والرجلين","running_mechanics"),Lesson("الثبات أثناء تغيير المسار","التحكم في الجسم خلال التحولات","football_stability")))
)
private val skills=listOf(
 Category("التحكم بالكرة واللمسة الأولى",listOf(Lesson("Ball Control","التحكم القريب وحماية الكرة","ball_control"),Lesson("First Touch","استقبال الكرة الأرضية والهوائية بمساحة مناسبة","first_touch"),Lesson("الاستلام بالقدمين","تجهيز الكرة بالقدم اليمنى واليسرى","two_foot_reception"),Lesson("Turns","الدوران بالكرة وتغيير اتجاه اللعب","turns"),Lesson("الاستلام تحت الضغط","اختيار اللمسة والمساحة قبل وصول الكرة","receiving_pressure"),Lesson("الاستلام بالجسم المفتوح","توجيه الجسم نحو مساحة اللعب قبل وصول الكرة","open_body_receive"),Lesson("حماية الكرة","استخدام وضع الجسم لحماية الكرة دون مخالفة","shielding"),Lesson("القدم الأضعف","تطوير التحكم والتمرير بالقدم الأخرى تدريجياً","weak_foot"))),
 Category("المراوغة والخداع",listOf(Lesson("Double Touch","لمستان متتاليتان لتغيير المسار","double_touch"),Lesson("Step Over","خداع بالقدم والجسم","step_over"),Lesson("Body Feint","الخداع بحركة الجسم","body_feint"),Lesson("Elastico","تغيير اتجاه الكرة بلمستين","elastico"),Lesson("المراوغة القريبة","حماية الكرة في المساحات الضيقة","close_dribbling"),Lesson("تغيير الإيقاع","التبديل بين البطء والانطلاق","change_of_pace"),Lesson("مراوغة واحد ضد واحد","اختيار الخداع والمساحة والتوقيت","attacking_1v1"),Lesson("الخروج من الضغط","استخدام اللمسة والدوران للخروج من الزحام","escape_pressure"))),
 Category("التمرير والرؤية",listOf(Lesson("التمرير القصير","دقة التمرير بباطن القدم","short_passing"),Lesson("التمرير الطويل","تغيير جهة اللعب بتمرير متزن","long_passing"),Lesson("التمرير من لمسة واحدة","سرعة تدوير الكرة","one_touch"),Lesson("التمرير البيني","تمرير الكرة للمساحة خلف الدفاع","through_ball"),Lesson("التمرير تحت الضغط","الاختيار والتمرير في المساحات الضيقة","pressure_passing"),Lesson("Scanning","مسح الملعب قبل الاستلام","scanning"),Lesson("تغيير جهة اللعب","نقل اللعب إلى المساحة الأوسع","switch_play"),Lesson("التمرير القطري","كسر خط الضغط بتمريرة قطرية","diagonal_pass"),Lesson("التمرير في العمق","إيصال الكرة بين الخطوط بوزن مناسب","vertical_pass"))),
 Category("العرضيات واللعب الطرفي",listOf(Lesson("العرضية من الحركة","رفع الكرة من الطرف مع النظر داخل المنطقة","crossing"),Lesson("العرضية المبكرة","إرسال الكرة قبل الوصول لخط النهاية","early_cross"),Lesson("التداخل Overlap","توقيت الجري خلف زميلك على الطرف","overlap"),Lesson("التحرك للداخل Underlap","الدخول للمساحة الداخلية بتوقيت مناسب","underlap"),Lesson("العرضية الأرضية","تمرير الكرة للخلف من الطرف","cutback_cross"))),
 Category("التسديد والإنهاء",listOf(Lesson("دقة التسديد","توجيه الكرة نحو مساحة محددة","finishing_accuracy"),Lesson("قوة التسديد","توازن الجسم والتكنيك دون مبالغة","shot_power"),Lesson("الإنهاء من زوايا مختلفة","اختيار نوع اللمسة حسب زاوية اللعب","finishing_angles"),Lesson("التسديد من لمسة","تجهيز الجسم والتسديد بسرعة","one_touch_shot"),Lesson("التسديد بالقدم الأضعف","توجيه الجسم والقدم الداعمة","weak_foot_shot"),Lesson("التسديد بالرأس","توقيت الحركة والتوجيه الآمن","headed_finish"),Lesson("الكرات المرتدة","متابعة الكرة الثانية داخل المنطقة","rebound_finish"),Lesson("الركلات الثابتة","أساسيات الدقة والاختيار في الركلات الثابتة","set_pieces"))),
 Category("الدفاع والتمركز",listOf(Lesson("1 ضد 1 دفاعياً","توجيه المنافس وحماية المساحة","defending_1v1"),Lesson("الاعتراض","قراءة خط التمرير والتحرك إليه","interceptions"),Lesson("التغطية والتمركز","حماية المساحة خلف الزميل","defensive_positioning"),Lesson("الضغط المنظم","اختيار توقيت الضغط مع الفريق","pressing"),Lesson("التحول الدفاعي","العودة السريعة إلى شكل الفريق","defensive_transition"),Lesson("التدخل المنضبط","اختيار توقيت افتكاك الكرة بأمان","tackling_control"),Lesson("الرقابة الفردية","متابعة المنافس مع الحفاظ على الرؤية","man_marking"),Lesson("تتبع العداء","متابعة تحركات الخصم خلف خط الدفاع","tracking_runs"),Lesson("الضغط العكسي","رد فعل جماعي منظم بعد فقدان الكرة","counter_press"))),
 Category("مهارات المراكز",listOf(Lesson("قلب الدفاع","المراقبة والتمركز وبداية بناء اللعب","center_back"),Lesson("الظهير الأيمن والأيسر","الدفاع الطرفي والتقدم والعرضيات","fullback"),Lesson("الارتكاز #6","حماية العمق والربط بين الخطوط","number_six"),Lesson("الوسط #8","التحرك بين الصندوقين ودعم اللعب","number_eight"),Lesson("صانع اللعب #10","استلام بين الخطوط وصناعة الفرص","number_ten"),Lesson("الجناحان","العزل واحد ضد واحد والتحرك للعمق","wingers"),Lesson("رأس الحربة","التحرك داخل المنطقة والإنهاء","striker"),Lesson("حارس المرمى","التمركز والتعامل مع الكرة والتوزيع","goalkeeper"),Lesson("التصدي للكرات الأرضية","التمركز والتعامل الآمن مع التسديدات المنخفضة","low_saves"),Lesson("التصدي للكرات العالية","تقدير المسار والتوقيت والإمساك الآمن","high_saves"),Lesson("التعامل مع العرضيات","قرار الخروج أو البقاء في المرمى","claim_crosses"),Lesson("توزيع الكرة","التمرير والرمي لبدء الهجمة","keeper_distribution"))),
 Category("اللعب الهوائي",listOf(Lesson("توقيت القفز","قراءة مسار الكرة واختيار التوقيت","aerial_timing"),Lesson("استقبال الكرة العالية","تقدير المسار والاستقبال الآمن","aerial_control"))),
 Category("اللعب الجماعي والانتقالات",listOf(Lesson("بناء اللعب","توفير زوايا تمرير ودعم حامل الكرة","build_up"),Lesson("التحول الهجومي","استغلال المساحة بعد استعادة الكرة","attacking_transition"),Lesson("التحرك دون كرة","خلق زوايا ومساحات للزملاء","off_ball_movement"),Lesson("شكل الفريق","الحفاظ على المسافات بين الخطوط","team_shape"),Lesson("التواصل داخل الملعب","إشارات ومعلومات قصيرة وواضحة","communication")))
)
@Composable fun App(){
 var splash by remember{mutableStateOf(true)}
 var screen by remember{mutableStateOf("home")}; var tab by remember{mutableStateOf("physical")}; var category by remember{mutableStateOf<Category?>(null)}; var lesson by remember{mutableStateOf<Lesson?>(null)}
 val context=LocalContext.current
 val view=LocalView.current
 val prefs=remember{context.getSharedPreferences("elite_path_settings",android.content.Context.MODE_PRIVATE)}
 var dark by remember{mutableStateOf(prefs.getBoolean("dark",true))}
 var sound by remember{mutableStateOf(prefs.getBoolean("sound",true))}
 val playClick:()->Unit={if(sound)view.playSoundEffect(android.view.SoundEffectConstants.CLICK)}
 var name by remember{mutableStateOf(prefs.getString("name","")?: "")}
 var age by remember{mutableStateOf(prefs.getString("age","")?: "")}
 var height by remember{mutableStateOf(prefs.getString("height","")?: "")}
 var weight by remember{mutableStateOf(prefs.getString("weight","")?: "")}
 var positions by remember{mutableStateOf(prefs.getStringSet("positions", emptySet())?.toSet()?: emptySet())}
 var foot by remember{mutableStateOf(prefs.getString("foot","اليمنى")?: "اليمنى")}
 var duration by remember{mutableStateOf(prefs.getString("duration","5 أشهر")?: "5 أشهر")}
 val language = "العربية 🇪🇬"
 var customDuration by remember{mutableStateOf(prefs.getString("customDuration","")?: "")}
 var savedMessage by remember{mutableStateOf(false)}
 var helperTitle by remember{mutableStateOf("ELITE PATH")}
 var helperMessage by remember{mutableStateOf<String?>(null)}
 val bg=if(dark)Deep else Color(0xFFF4F0E6); val fg=if(dark)Cream else Color(0xFF10251C); val card=if(dark)Green else Color.White
 MaterialTheme(colorScheme=if(dark) darkColorScheme(primary=Gold,background=bg,surface=card) else lightColorScheme(primary=Green,background=bg,surface=card)){
 if(splash){CinematicSplash{ splash=false }} else Scaffold(containerColor=bg,topBar={if(screen!="home") Row(Modifier.fillMaxWidth().background(Deep).padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text("‹",color=Gold,fontSize=30.sp,modifier=Modifier.clickable{playClick();when(screen){"detail"->screen="lessons";"lessons"->{screen="categories";category=null};else->screen="home"}});Spacer(Modifier.width(16.dp));Text(when(screen){"profile"->tr("ملف اللاعب",language);"settings"->tr("الإعدادات",language);"detail"->tr(lesson?.name?:"التفاصيل",language);else->if(tab=="physical")tr("التمارين البدنية",language) else tr("المهارات الكروية",language)},color=fg,fontWeight=FontWeight.Bold,fontSize=20.sp)} }){
 when(screen){
 "home"->Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(if(dark)Color(0xFF03120D) else Color(0xFFF7F0E1),if(dark)Color(0xFF123D2D) else Color(0xFFE8DDC4),bg))).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
 Text("ELITE PATH",color=Gold,fontSize=32.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp);Text("FOOTBALL PERFORMANCE ACADEMY",color=fg.copy(alpha=.7f),fontSize=10.sp,letterSpacing=2.sp);Spacer(Modifier.height(12.dp));Text(tr("طوّر أداءك. اصنع مستواك.",language),color=fg,fontSize=23.sp,fontWeight=FontWeight.Bold)
 Tile("01",tr("التمارين البدنية",language),"سرعة • قوة وظيفية • تحمل • رشاقة",card,fg){playClick();tab="physical";screen="categories";if(!prefs.getBoolean("seen_physical_helper",false)){helperTitle=tr("التمارين البدنية",language);helperMessage=tr("أهلاً بك في قسم التمارين البدنية. ستجد تدريبات مصنفة، افتح أي تمرين لمشاهدة شرحه المرئي ومقطع التدريب الخاص به.",language);prefs.edit().putBoolean("seen_physical_helper",true).apply()}}
 Tile("02",tr("المهارات الكروية",language),"تحكم • مراوغة • تمرير • دفاع • إنهاء",card,fg){playClick();tab="skills";screen="categories";if(!prefs.getBoolean("seen_skills_helper",false)){helperTitle=tr("المهارات الكروية",language);helperMessage=tr("أهلاً بك في قسم المهارات الكروية. اختر المهارة أو المركز، ثم افتح الدرس لمشاهدة الشرح المرئي والمقطع المرتبط به.",language);prefs.edit().putBoolean("seen_skills_helper",true).apply()}}
 Tile("03",tr("الإعدادات",language),"اللغة • المظهر • ملف اللاعب",card,fg){playClick();screen="settings";if(!prefs.getBoolean("seen_settings_helper",false)){helperTitle=tr("الإعدادات",language);helperMessage=tr("أهلاً بك في الإعدادات. من هنا تغيّر المظهر والصوت وتصل إلى ملف اللاعب وخطة التدريب.",language);prefs.edit().putBoolean("seen_settings_helper",true).apply()}}

 }
 "categories"->{val data=if(tab=="physical")physical else skills; LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){items(data){c->Card(onClick={playClick();category=c;screen="lessons"},colors=CardDefaults.cardColors(containerColor=card)){Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text(tr(c.name,language),color=fg,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Icon(Icons.Filled.ChevronRight,null,tint=Gold)}}}}}
 "lessons"->{val c=category; if(c!=null)LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Text(tr(c.name,language),color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold)};items(c.lessons){l->Card(onClick={playClick();lesson=l;screen="detail"},colors=CardDefaults.cardColors(containerColor=card)){Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(l.name,color=fg,fontWeight=FontWeight.Bold);Text(l.detail,color=fg.copy(alpha=.65f),fontSize=12.sp)};Icon(Icons.Filled.PlayCircle,null,tint=Gold)}}}}}
 "detail"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text(tr(lesson?.name?:"",language),color=Gold,fontSize=24.sp,fontWeight=FontWeight.Bold);Text(tr(lesson?.detail?:"",language),color=fg);LocalLessonVideo(lesson?.key?:"");Text("إرشاد مختصر",color=Gold,fontWeight=FontWeight.Bold);Text(tr("ابدأ بإحماء مناسب، وتدرّب تدريجياً، وتوقف عند الألم، واهتم بالراحة والتعافي.",language),color=fg)}
 "profile"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Text(tr("بيانات اللاعب",language),color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold);Field(tr("الاسم",language),name,{name=it});Field(tr("العمر بالسنوات",language),age,{age=it},KeyboardType.Number)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Box(Modifier.weight(1f)){Field(tr("الطول (سم)",language),height,{height=it},KeyboardType.Number)};Box(Modifier.weight(1f)){Field(tr("الوزن (كجم)",language),weight,{weight=it},KeyboardType.Decimal)}}
 Text(tr("المراكز (اختيارات متعددة)",language),color=fg,fontWeight=FontWeight.Bold);listOf("حارس مرمى","قلب دفاع","ظهير أيمن","ظهير أيسر","ارتكاز #6","وسط #8","صانع لعب #10","جناح أيمن","جناح أيسر","مهاجم").forEach{p->FilterChip(selected=p in positions,onClick={playClick();positions=if(p in positions)positions-p else positions+p},label={Text(tr(p,language))})}
 Text(tr("القدم المفضلة",language),color=fg);Row{listOf("اليمنى","اليسرى","كلتاهما").forEach{FilterChip(selected=foot==it,onClick={playClick();foot=it},label={Text(tr(it,language))})}}
 Text(tr("مدة الخطة",language),color=fg);listOf("شهران","3 أشهر","5 أشهر","6 أشهر","سنة","سنة ونصف","مدة مخصصة").forEach{FilterChip(selected=duration==it,onClick={playClick();duration=it},label={Text(it)})}
 Card(colors=CardDefaults.cardColors(containerColor=card)){Column(Modifier.padding(14.dp)){Text(tr("تقييم الطول والوزن",language),color=Gold,fontWeight=FontWeight.Bold);Text("يجب تفسير القياسات حسب العمر ومسار النمو، وليس المركز وحده. لا يحدد التطبيق هدفاً لزيادة أو خفض الوزن أو زيادة الطول. تقييم النمو الدقيق يحتاج مختصاً ومخططات نمو مناسبة.",color=fg,fontSize=12.sp)}}
 Button(onClick={
 playClick()
 prefs.edit().putString("name",name).putString("age",age).putString("height",height).putString("weight",weight).putStringSet("positions",positions).putString("foot",foot).putString("duration",duration).putString("customDuration",customDuration).apply()
 savedMessage=true
},modifier=Modifier.fillMaxWidth()){Text(tr("حفظ الملف",language))}
 if(savedMessage) Text(tr("تم حفظ بيانات اللاعب على هذا الجهاز.",language),color=Gold,fontWeight=FontWeight.Bold)
 if(duration=="مدة مخصصة") Field(tr("عدد الأشهر",language),customDuration,{customDuration=it},KeyboardType.Number)
 }
 "settings"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text(tr("المظهر",language),color=Gold,fontSize=21.sp,fontWeight=FontWeight.Bold);Row(verticalAlignment=Alignment.CenterVertically){Text(tr("الوضع الداكن",language),color=fg,modifier=Modifier.weight(1f));Switch(dark,{playClick();dark=it;prefs.edit().putBoolean("dark",it).apply()})};Row(verticalAlignment=Alignment.CenterVertically){Text(tr("الأصوات داخل التطبيق",language),color=fg,modifier=Modifier.weight(1f));Switch(sound,{playClick();sound=it;prefs.edit().putBoolean("sound",it).apply()})};Button(onClick={playClick();screen="profile"},modifier=Modifier.fillMaxWidth()){Text(tr("ملف اللاعب وإعدادات التدريب",language))};Text(tr("إصدار التطبيق 1.0.0",language),color=fg.copy(alpha=.7f));Text(tr("تُحفظ الإعدادات وبيانات اللاعب على هذا الجهاز.",language),color=fg.copy(alpha=.65f),fontSize=12.sp)}
 }
 if(helperMessage!=null) AlertDialog(
  onDismissRequest={helperMessage=null},
  icon={Icon(Icons.Filled.SportsSoccer,null,tint=Gold,modifier=Modifier.size(30.dp))},
  title={Text(helperTitle,color=Gold,fontWeight=FontWeight.Bold)},
  text={Text(helperMessage ?: "",color=fg)},
  confirmButton={TextButton(onClick={helperMessage=null}){Text(tr("حسنًا",language),color=Gold)}},
  containerColor=card
 )
 }
 }
}
 
@Composable fun CinematicSplash(onFinished:()->Unit){
 var visible by remember{mutableStateOf(false)}
 LaunchedEffect(Unit){visible=true;delay(2400);onFinished()}
 val alpha by animateFloatAsState(if(visible)1f else 0f,animationSpec=tween(1100),label="splashFade")
 Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF020A08),Color(0xFF063526),Color(0xFF020A08)))),contentAlignment=Alignment.Center){
  Box(Modifier.fillMaxSize().padding(horizontal=26.dp, vertical=20.dp).border(1.dp,Gold.copy(alpha=.35f),RoundedCornerShape(22.dp)))
  Column(Modifier.fillMaxWidth().padding(30.dp).alpha(alpha),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
   Text("ELITE PATH",color=Gold,fontSize=34.sp,fontWeight=FontWeight.Black,letterSpacing=4.sp)
   Spacer(Modifier.height(8.dp))
   Text("أكاديمية تطوير أداء كرة القدم",color=Cream.copy(alpha=.78f),fontSize=12.sp,letterSpacing=1.sp)
   Spacer(Modifier.height(34.dp))
   Box(Modifier.fillMaxWidth(.78f).height(180.dp).border(1.dp,Gold.copy(alpha=.55f),RoundedCornerShape(topStart=90.dp,topEnd=90.dp)).background(Brush.verticalGradient(listOf(Color(0xFF174C38),Color(0xFF071A13))),RoundedCornerShape(topStart=90.dp,topEnd=90.dp)),contentAlignment=Alignment.Center){
    Image(painter=painterResource(id=R.drawable.ic_elite_logo),contentDescription="ELITE PATH",modifier=Modifier.size(112.dp))
   }
   Spacer(Modifier.height(28.dp))
   Text("طوّر مستواك.. واصنع طريقك",color=Cream,fontSize=14.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
   Spacer(Modifier.height(8.dp))
   Text("تدرّب بهدف",color=Gold.copy(alpha=.85f),fontSize=12.sp,letterSpacing=2.sp)
  }
 }
}

@Composable fun LocalLessonVideo(videoKey:String){
 val context=LocalContext.current
 var localFile by remember(videoKey){mutableStateOf<File?>(null)}
 LaunchedEffect(videoKey){
  localFile=try{
   val file=File(context.cacheDir,"elitepath_$videoKey.mp4")
   if(!file.exists() || file.length()==0L) context.assets.open("videos/$videoKey.mp4").use{input->file.outputStream().use{output->input.copyTo(output)}}
   if(file.exists() && file.length()>0L) file else null
  }catch(_:Exception){null}
 }
 val file=localFile
 if(file!=null){
  val player=remember(file){ExoPlayer.Builder(context).build().apply{setMediaItem(MediaItem.fromUri(Uri.fromFile(file)));prepare()}}
  DisposableEffect(player){onDispose{player.release()}}
  AndroidView(factory={ctx->PlayerView(ctx).apply{this.player=player;useController=true}},modifier=Modifier.fillMaxWidth().height(230.dp),update={it.player=player})
 }else{
  Card(colors=CardDefaults.cardColors(containerColor=Green)){Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Filled.VideoLibrary,null,tint=Gold,modifier=Modifier.size(44.dp));Text("المقطع المحلي لهذا الدرس غير متوفر في الحزمة الحالية",color=Cream,fontWeight=FontWeight.Bold);Text("المشغل جاهز لتشغيل ملف MP4 أصلي مرخّص من assets/videos باسم رمز الدرس، دون إنترنت أو روابط خارجية.",color=Cream.copy(alpha=.75f))}}
 }
}
@Composable fun Tile(n:String,t:String,d:String,c:Color,fg:Color,click:()->Unit){Card(onClick=click,modifier=Modifier.fillMaxWidth().height(112.dp).animateContentSize(),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=c),border=BorderStroke(1.dp,Gold.copy(alpha=.4f))){Row(Modifier.fillMaxSize().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text(n,color=Gold,fontWeight=FontWeight.Bold);Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(t,color=fg,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(d,color=fg.copy(alpha=.65f),fontSize=11.sp)};Icon(Icons.Filled.SportsSoccer,null,tint=Gold,modifier=Modifier.size(30.dp))}}}
@Composable fun Field(label:String,value:String,onChange:(String)->Unit,type:KeyboardType=KeyboardType.Text){OutlinedTextField(value,onChange,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=type))}

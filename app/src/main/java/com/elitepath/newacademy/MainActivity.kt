package com.elitepath.newacademy
import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold=Color(0xFFD6AE52); private val Deep=Color(0xFF041711); private val Green=Color(0xFF103B2D); private val Cream=Color(0xFFF2E8D0)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App()}}}
data class Lesson(val name:String,val detail:String,val key:String)
data class Category(val name:String,val lessons:List<Lesson>)
private val physical=listOf(
 Category("السرعة والانطلاق",listOf(Lesson("السرعة القصوى","تحسين ميكانيكية الجري والسرعة تدريجياً","sprint_speed"),Lesson("التسارع","خطوات الانطلاق والتحكم في أول أمتار","acceleration"),Lesson("سرعة رد الفعل","الاستجابة لإشارة بصرية أو صوتية","reaction_speed"))),
 Category("التحمل واللياقة",listOf(Lesson("التحمل الهوائي","بناء القدرة على الاستمرار بوتيرة مناسبة","aerobic_endurance"),Lesson("التحمل المتقطع","التبديل المنظم بين فترات الحركة والراحة","interval_endurance"),Lesson("الاستشفاء النشط","حركة خفيفة بعد المجهود","active_recovery"))),
 Category("قوة الرجلين",listOf(Lesson("قوة الفخذين","تقوية وظيفية بحركة متحكم بها","thigh_strength"),Lesson("عضلات الساق والكاحل","دعم الثبات والتحكم في الخطوة","calf_ankle"),Lesson("قوة الورك","دعم الحركة الجانبية وثبات الحوض","hip_strength"))),
 Category("القوة الوظيفية",listOf(Lesson("ثبات الجذع","التحكم في وضع الجسم أثناء الحركة","core_stability"),Lesson("قوة الجزء العلوي","دعم التوازن والثبات في الالتحامات الآمنة","upper_body"),Lesson("القوة أحادية الطرف","توازن وتحكم كل رجل على حدة","single_leg_strength"))),
 Category("الرشاقة وتغيير الاتجاه",listOf(Lesson("تغيير الاتجاه","خفض مركز الثقل والتحكم قبل تغيير المسار","change_direction"),Lesson("التحرك الجانبي","خطوات جانبية متزنة","lateral_movement"),Lesson("التوقف وإعادة الانطلاق","التحكم في التباطؤ ثم التسارع","deceleration"))),
 Category("التوازن والثبات",listOf(Lesson("التوازن الديناميكي","الثبات أثناء الحركة وتغيير الاتجاه","dynamic_balance"),Lesson("ثبات الكاحل والركبة","محاذاة المفاصل والتحكم الحركي","joint_stability"))),
 Category("القفز والهبوط",listOf(Lesson("تقنية الارتقاء","قفزات تدريجية مع تحكم جيد","jumping"),Lesson("الهبوط الآمن","الهبوط الهادئ مع ثني الركبتين","landing_control"))),
 Category("المرونة والحركة",listOf(Lesson("حركة مفصل الورك","تحسين مدى الحركة المريح","hip_mobility"),Lesson("حركة الكاحل","مدى حركة الكاحل أثناء الجري","ankle_mobility"),Lesson("مرونة ديناميكية","حركات إحماء متدرجة قبل النشاط","dynamic_mobility"))),
 Category("التوافق العصبي العضلي",listOf(Lesson("توافق القدمين","تنسيق حركة القدمين مع النظر","foot_coordination"),Lesson("التوافق البصري الحركي","ربط متابعة الكرة بحركة الجسم","visual_motor"))),
 Category("عضلات الوقاية والدعم",listOf(Lesson("التحكم حول الركبة","تمارين اتزان وتحكم دون أحمال مبالغ فيها","knee_control"),Lesson("دعم أوتار الفخذ","تقوية تدريجية مناسبة للعمر","hamstring_support"),Lesson("تثبيت الحوض","تحكم الجذع والحوض أثناء الحركة","pelvic_stability"))),
 Category("الاستعداد والتعافي",listOf(Lesson("الإحماء قبل التدريب","رفع النشاط تدريجياً قبل المجهود","warmup"),Lesson("التهدئة بعد التدريب","خفض المجهود تدريجياً بعد الانتهاء","cooldown"),Lesson("الراحة والنوم","أهمية التعافي والنوم المنتظم","recovery_sleep"))),
 Category("القوة الخاصة بكرة القدم",listOf(Lesson("القوة أثناء الجري","تنسيق حركة الذراعين والرجلين","running_mechanics"),Lesson("الثبات أثناء تغيير المسار","التحكم في الجسم خلال التحولات","football_stability")))
)
private val skills=listOf(
 Category("التحكم بالكرة واللمسة الأولى",listOf(Lesson("Ball Control","التحكم القريب وحماية الكرة","ball_control"),Lesson("First Touch","استقبال الكرة الأرضية والهوائية بمساحة مناسبة","first_touch"),Lesson("الاستلام بالقدمين","تجهيز الكرة بالقدم اليمنى واليسرى","two_foot_reception"),Lesson("Turns","الدوران بالكرة وتغيير اتجاه اللعب","turns"),Lesson("الاستلام تحت الضغط","اختيار اللمسة والمساحة قبل وصول الكرة","receiving_pressure"))),
 Category("المراوغة والخداع",listOf(Lesson("Double Touch","لمستان متتاليتان لتغيير المسار","double_touch"),Lesson("Step Over","خداع بالقدم والجسم","step_over"),Lesson("Body Feint","الخداع بحركة الجسم","body_feint"),Lesson("Elastico","تغيير اتجاه الكرة بلمستين","elastico"),Lesson("المراوغة القريبة","حماية الكرة في المساحات الضيقة","close_dribbling"),Lesson("تغيير الإيقاع","التبديل بين البطء والانطلاق","change_of_pace"))),
 Category("التمرير والرؤية",listOf(Lesson("التمرير القصير","دقة التمرير بباطن القدم","short_passing"),Lesson("التمرير الطويل","تغيير جهة اللعب بتمرير متزن","long_passing"),Lesson("التمرير من لمسة واحدة","سرعة تدوير الكرة","one_touch"),Lesson("التمرير البيني","تمرير الكرة للمساحة خلف الدفاع","through_ball"),Lesson("التمرير تحت الضغط","الاختيار والتمرير في المساحات الضيقة","pressure_passing"),Lesson("Scanning","مسح الملعب قبل الاستلام","scanning"),Lesson("تغيير جهة اللعب","نقل اللعب إلى المساحة الأوسع","switch_play"))),
 Category("العرضيات واللعب الطرفي",listOf(Lesson("العرضية من الحركة","رفع الكرة من الطرف مع النظر داخل المنطقة","crossing"),Lesson("العرضية المبكرة","إرسال الكرة قبل الوصول لخط النهاية","early_cross"),Lesson("التداخل Overlap","توقيت الجري خلف زميلك على الطرف","overlap"),Lesson("التحرك للداخل Underlap","الدخول للمساحة الداخلية بتوقيت مناسب","underlap"))),
 Category("التسديد والإنهاء",listOf(Lesson("دقة التسديد","توجيه الكرة نحو مساحة محددة","finishing_accuracy"),Lesson("قوة التسديد","توازن الجسم والتكنيك دون مبالغة","shot_power"),Lesson("الإنهاء من زوايا مختلفة","اختيار نوع اللمسة حسب زاوية اللعب","finishing_angles"),Lesson("التسديد من لمسة","تجهيز الجسم والتسديد بسرعة","one_touch_shot"))),
 Category("الدفاع والتمركز",listOf(Lesson("1 ضد 1 دفاعياً","توجيه المنافس وحماية المساحة","defending_1v1"),Lesson("الاعتراض","قراءة خط التمرير والتحرك إليه","interceptions"),Lesson("التغطية والتمركز","حماية المساحة خلف الزميل","defensive_positioning"),Lesson("الضغط المنظم","اختيار توقيت الضغط مع الفريق","pressing"),Lesson("التحول الدفاعي","العودة السريعة إلى شكل الفريق","defensive_transition"),Lesson("التدخل المنضبط","اختيار توقيت افتكاك الكرة بأمان","tackling_control"))),
 Category("مهارات المراكز",listOf(Lesson("قلب الدفاع","المراقبة والتمركز وبداية بناء اللعب","center_back"),Lesson("الظهير الأيمن والأيسر","الدفاع الطرفي والتقدم والعرضيات","fullback"),Lesson("الارتكاز #6","حماية العمق والربط بين الخطوط","number_six"),Lesson("الوسط #8","التحرك بين الصندوقين ودعم اللعب","number_eight"),Lesson("صانع اللعب #10","استلام بين الخطوط وصناعة الفرص","number_ten"),Lesson("الجناحان","العزل واحد ضد واحد والتحرك للعمق","wingers"),Lesson("رأس الحربة","التحرك داخل المنطقة والإنهاء","striker"),Lesson("حارس المرمى","التمركز والتعامل مع الكرة والتوزيع","goalkeeper"))),
 Category("اللعب الهوائي",listOf(Lesson("توقيت القفز","قراءة مسار الكرة واختيار التوقيت","aerial_timing"),Lesson("استقبال الكرة العالية","تقدير المسار والاستقبال الآمن","aerial_control"))),
 Category("اللعب الجماعي والانتقالات",listOf(Lesson("بناء اللعب","توفير زوايا تمرير ودعم حامل الكرة","build_up"),Lesson("التحول الهجومي","استغلال المساحة بعد استعادة الكرة","attacking_transition"),Lesson("التحرك دون كرة","خلق زوايا ومساحات للزملاء","off_ball_movement"),Lesson("شكل الفريق","الحفاظ على المسافات بين الخطوط","team_shape"),Lesson("التواصل داخل الملعب","إشارات ومعلومات قصيرة وواضحة","communication")))
)
@Composable fun App(){
 var screen by remember{mutableStateOf("home")}; var tab by remember{mutableStateOf("physical")}; var category by remember{mutableStateOf<Category?>(null)}; var lesson by remember{mutableStateOf<Lesson?>(null)}
 val context=LocalContext.current
 val view=LocalView.current
 val playClick:()->Unit={if(sound)view.playSoundEffect(android.view.SoundEffectConstants.CLICK)}
 val prefs=remember{context.getSharedPreferences("elite_path_settings",android.content.Context.MODE_PRIVATE)}
 var dark by remember{mutableStateOf(prefs.getBoolean("dark",true))}
 var sound by remember{mutableStateOf(prefs.getBoolean("sound",true))}
 var name by remember{mutableStateOf(prefs.getString("name","")?: "")}
 var age by remember{mutableStateOf(prefs.getString("age","")?: "")}
 var height by remember{mutableStateOf(prefs.getString("height","")?: "")}
 var weight by remember{mutableStateOf(prefs.getString("weight","")?: "")}
 var positions by remember{mutableStateOf(prefs.getStringSet("positions", emptySet())?.toSet()?: emptySet())}
 var foot by remember{mutableStateOf(prefs.getString("foot","اليمنى")?: "اليمنى")}
 var duration by remember{mutableStateOf(prefs.getString("duration","5 أشهر")?: "5 أشهر")}
 var language by remember{mutableStateOf(prefs.getString("language","العربية 🇪🇬")?: "العربية 🇪🇬")}
 var customDuration by remember{mutableStateOf(prefs.getString("customDuration","")?: "")}
 var savedMessage by remember{mutableStateOf(false)}
 val bg=if(dark)Deep else Color(0xFFF4F0E6); val fg=if(dark)Cream else Color(0xFF10251C); val card=if(dark)Green else Color.White
 MaterialTheme(colorScheme=if(dark) darkColorScheme(primary=Gold,background=bg,surface=card) else lightColorScheme(primary=Green,background=bg,surface=card)){
 Scaffold(containerColor=bg,topBar={if(screen!="home") Row(Modifier.fillMaxWidth().background(Deep).padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text("‹",color=Gold,fontSize=30.sp,modifier=Modifier.clickable{playClick();when(screen){"detail"->screen="lessons";"lessons"->{screen="categories";category=null};else->screen="home"}});Spacer(Modifier.width(16.dp));Text(when(screen){"profile"->"ملف اللاعب";"settings"->"الإعدادات";"detail"->lesson?.name?:"التفاصيل";else->if(tab=="physical")"التمارين البدنية" else "المهارات الكروية"},color=fg,fontWeight=FontWeight.Bold,fontSize=20.sp)} }){
 when(screen){
 "home"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
 Text("ELITE PATH",color=Gold,fontSize=32.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp);Text("FOOTBALL PERFORMANCE ACADEMY",color=fg.copy(alpha=.7f),fontSize=10.sp,letterSpacing=2.sp);Spacer(Modifier.height(12.dp));Text("طوّر أداءك. اصنع مستواك.",color=fg,fontSize=23.sp,fontWeight=FontWeight.Bold)
 Tile("01","التمارين البدنية","سرعة • قوة وظيفية • تحمل • رشاقة",card,fg){playClick();tab="physical";screen="categories"}
 Tile("02","المهارات الكروية","تحكم • مراوغة • تمرير • دفاع • إنهاء",card,fg){playClick();tab="skills";screen="categories"}
 Tile("03","الإعدادات","اللغة • المظهر • ملف اللاعب",card,fg){playClick();screen="settings"}

 }
 "categories"->{val data=if(tab=="physical")physical else skills; LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){items(data){c->Card(onClick={playClick();category=c;screen="lessons"},colors=CardDefaults.cardColors(containerColor=card)){Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text(c.name,color=fg,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Icon(Icons.Filled.ChevronRight,null,tint=Gold)}}}}}
 "lessons"->{val c=category; if(c!=null)LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Text(c.name,color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold)};items(c.lessons){l->Card(onClick={playClick();lesson=l;screen="detail"},colors=CardDefaults.cardColors(containerColor=card)){Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(l.name,color=fg,fontWeight=FontWeight.Bold);Text(l.detail,color=fg.copy(alpha=.65f),fontSize=12.sp)};Icon(Icons.Filled.PlayCircle,null,tint=Gold)}}}}}
 "detail"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text(lesson?.name?:"",color=Gold,fontSize=24.sp,fontWeight=FontWeight.Bold);Text(lesson?.detail?:"",color=fg);Card(colors=CardDefaults.cardColors(containerColor=Green)){Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Filled.VideoLibrary,null,tint=Gold,modifier=Modifier.size(44.dp));Text("فيديو التدريب المحلي غير مضاف بعد",color=Cream,fontWeight=FontWeight.Bold);Text("سيُعرض الفيديو الحقيقي هنا بعد إضافة ملفه المصرح به داخل التطبيق. لا يوجد رابط خارجي أو رسوم متحركة بديلة.",color=Cream.copy(alpha=.75f))}};Text("إرشاد مختصر",color=Gold,fontWeight=FontWeight.Bold);Text("ابدأ بإحماء مناسب، وتدرّب تدريجياً، وتوقف عند الألم، واهتم بالراحة والتعافي.",color=fg)}
 "profile"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Text("بيانات اللاعب",color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold);Field("الاسم",name,{name=it});Field("العمر بالسنوات",age,{age=it},KeyboardType.Number)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Box(Modifier.weight(1f)){Field("الطول (سم)",height,{height=it},KeyboardType.Number)};Box(Modifier.weight(1f)){Field("الوزن (كجم)",weight,{weight=it},KeyboardType.Decimal)}}
 Text("المراكز (اختيارات متعددة)",color=fg,fontWeight=FontWeight.Bold);listOf("حارس مرمى","قلب دفاع","ظهير أيمن","ظهير أيسر","ارتكاز #6","وسط #8","صانع لعب #10","جناح أيمن","جناح أيسر","مهاجم").forEach{p->FilterChip(selected=p in positions,onClick={playClick();positions=if(p in positions)positions-p else positions+p},label={Text(p)})}
 Text("القدم المفضلة",color=fg);Row{listOf("اليمنى","اليسرى","كلتاهما").forEach{FilterChip(selected=foot==it,onClick={playClick();foot=it},label={Text(it)})}}
 Text("مدة الخطة",color=fg);listOf("شهران","3 أشهر","5 أشهر","6 أشهر","سنة","سنة ونصف","مدة مخصصة").forEach{FilterChip(selected=duration==it,onClick={playClick();duration=it},label={Text(it)})}
 Card(colors=CardDefaults.cardColors(containerColor=card)){Column(Modifier.padding(14.dp)){Text("تقييم الطول والوزن",color=Gold,fontWeight=FontWeight.Bold);Text("يجب تفسير القياسات حسب العمر ومسار النمو، وليس المركز وحده. لا يحدد التطبيق هدفاً لزيادة أو خفض الوزن أو زيادة الطول. تقييم النمو الدقيق يحتاج مختصاً ومخططات نمو مناسبة.",color=fg,fontSize=12.sp)}}
 Button(onClick={
 playClick()
 prefs.edit().putString("name",name).putString("age",age).putString("height",height).putString("weight",weight).putStringSet("positions",positions).putString("foot",foot).putString("duration",duration).putString("customDuration",customDuration).apply()
 savedMessage=true
},modifier=Modifier.fillMaxWidth()){Text("حفظ الملف")}
 if(savedMessage) Text("تم حفظ بيانات اللاعب على هذا الجهاز.",color=Gold,fontWeight=FontWeight.Bold)
 if(duration=="مدة مخصصة") Field("عدد الأشهر",customDuration,{customDuration=it},KeyboardType.Number)
 }
 "settings"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text("المظهر",color=Gold,fontSize=21.sp,fontWeight=FontWeight.Bold);Row(verticalAlignment=Alignment.CenterVertically){Text("الوضع الداكن",color=fg,modifier=Modifier.weight(1f));Switch(dark,{playClick();dark=it;prefs.edit().putBoolean("dark",it).apply()})};Row(verticalAlignment=Alignment.CenterVertically){Text("الأصوات داخل التطبيق",color=fg,modifier=Modifier.weight(1f));Switch(sound,{playClick();sound=it;prefs.edit().putBoolean("sound",it).apply()})};Button(onClick={playClick();screen="profile"},modifier=Modifier.fillMaxWidth()){Text("ملف اللاعب وإعدادات التدريب")};Text("اللغة",color=Gold,fontWeight=FontWeight.Bold);listOf("العربية 🇪🇬","English 🇬🇧","Español 🇪🇸","Français 🇫🇷","中文 🇨🇳","日本語 🇯🇵").forEach{FilterChip(selected=language==it,onClick={playClick();language=it;prefs.edit().putString("language",it).apply()},label={Text(it)})};Text("إصدار التطبيق 1.0.0",color=fg.copy(alpha=.7f));Text("تُحفظ الإعدادات وبيانات اللاعب على هذا الجهاز.",color=fg.copy(alpha=.65f),fontSize=12.sp)}
 }
 }
 }
}
@Composable fun Tile(n:String,t:String,d:String,c:Color,fg:Color,click:()->Unit){Card(onClick=click,modifier=Modifier.fillMaxWidth().height(112.dp),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=c),border=BorderStroke(1.dp,Gold.copy(alpha=.4f))){Row(Modifier.fillMaxSize().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text(n,color=Gold,fontWeight=FontWeight.Bold);Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(t,color=fg,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(d,color=fg.copy(alpha=.65f),fontSize=11.sp)};Icon(Icons.Filled.SportsSoccer,null,tint=Gold,modifier=Modifier.size(30.dp))}}}
@Composable fun Field(label:String,value:String,onChange:(String)->Unit,type:KeyboardType=KeyboardType.Text){OutlinedTextField(value,onChange,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=type))}

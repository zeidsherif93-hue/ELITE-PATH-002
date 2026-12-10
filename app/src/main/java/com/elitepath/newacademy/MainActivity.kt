package com.elitepath.newacademy
import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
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
 Category("السرعة والانطلاق",listOf(Lesson("السرعة القصوى","تطوير سرعة الجري","sprint_speed"),Lesson("التسارع","تحسين الانطلاق","acceleration"))),
 Category("التحمل واللياقة",listOf(Lesson("التحمل الهوائي","الاستمرار في الأداء","aerobic_endurance"),Lesson("التحمل المتقطع","تكرار المجهود","interval_endurance"))),
 Category("القوة الوظيفية",listOf(Lesson("قوة الرجلين","قوة تخدم الحركة في الملعب","leg_strength"),Lesson("ثبات الجذع","الاتزان والتحكم","core_stability"))),
 Category("الرشاقة والتوازن",listOf(Lesson("تغيير الاتجاه","التحكم في التحول","change_direction"),Lesson("التوازن","الثبات أثناء اللعب","balance"))),
 Category("القفز والمرونة",listOf(Lesson("الارتقاء","تدريب القفز تدريجياً","jumping"),Lesson("الحركة والمرونة","مدى حركة مريح وآمن","mobility")))
)
private val skills=listOf(
 Category("التحكم بالكرة واللمسة الأولى",listOf(Lesson("Ball Control","التحكم القريب وحماية الكرة","ball_control"),Lesson("First Touch","استقبال الأرضية والهوائية","first_touch"),Lesson("Turns","الدوران بالكرة","turns"))),
 Category("المراوغة والخداع",listOf(Lesson("Double Touch","لمستان لتجاوز المنافس","double_touch"),Lesson("Step Over","خداع بالقدم والجسم","step_over"),Lesson("Body Feint","الخداع بحركة الجسم","body_feint"),Lesson("Elastico","تغيير اتجاه الكرة","elastico"))),
 Category("التمرير والرؤية",listOf(Lesson("التمرير القصير والطويل","دقة التمرير","passing"),Lesson("التمرير تحت الضغط","الاختيار في المساحات الضيقة","pressure_passing"),Lesson("Scanning","مسح الملعب قبل الاستلام","scanning"))),
 Category("التسديد والإنهاء",listOf(Lesson("دقة التسديد","توجيه الكرة","finishing_accuracy"),Lesson("قوة التسديد","التوازن والتكنيك","shot_power"))),
 Category("الدفاع والتمركز",listOf(Lesson("1 ضد 1 دفاعياً","حماية المساحة","defending_1v1"),Lesson("الاعتراض","قراءة خط التمرير","interceptions"),Lesson("التغطية والتمركز","حماية الزملاء","defensive_positioning"))),
 Category("مهارات المراكز",listOf(Lesson("مهارات الظهير","الدفاع الطرفي والعرضيات","fullback"),Lesson("الارتكاز #6","الربط وحماية العمق","number_six"),Lesson("الوسط #8 و#10","الربط وصناعة اللعب","midfield"),Lesson("الأجنحة والمهاجم","التحرك والإنهاء","attacking"),Lesson("حارس المرمى","التمركز والتوزيع","goalkeeper")))
)
@Composable fun App(){
 var screen by remember{mutableStateOf("home")}; var tab by remember{mutableStateOf("physical")}; var category by remember{mutableStateOf<Category?>(null)}; var lesson by remember{mutableStateOf<Lesson?>(null)}
 val context=LocalContext.current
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
 Scaffold(containerColor=bg,topBar={if(screen!="home") Row(Modifier.fillMaxWidth().background(Deep).padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text("‹",color=Gold,fontSize=30.sp,modifier=Modifier.clickable{when(screen){"detail"->screen="lessons";"lessons"->{screen="categories";category=null};else->screen="home"}});Spacer(Modifier.width(16.dp));Text(when(screen){"profile"->"ملف اللاعب";"settings"->"الإعدادات";"detail"->lesson?.name?:"التفاصيل";else->if(tab=="physical")"التمارين البدنية" else "المهارات الكروية"},color=fg,fontWeight=FontWeight.Bold,fontSize=20.sp)} }){
 when(screen){
 "home"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
 Text("ELITE PATH",color=Gold,fontSize=32.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp);Text("FOOTBALL PERFORMANCE ACADEMY",color=fg.copy(alpha=.7f),fontSize=10.sp,letterSpacing=2.sp);Spacer(Modifier.height(12.dp));Text("طوّر أداءك. اصنع مستواك.",color=fg,fontSize=23.sp,fontWeight=FontWeight.Bold)
 Tile("01","التمارين البدنية","سرعة • قوة وظيفية • تحمل • رشاقة",card,fg){tab="physical";screen="categories"}
 Tile("02","المهارات الكروية","تحكم • مراوغة • تمرير • دفاع • إنهاء",card,fg){tab="skills";screen="categories"}
 Tile("03","الإعدادات","اللغة • المظهر • ملف اللاعب",card,fg){screen="settings"}

 }
 "categories"->{val data=if(tab=="physical")physical else skills; LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){items(data){c->Card(onClick={category=c;screen="lessons"},colors=CardDefaults.cardColors(containerColor=card)){Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text(c.name,color=fg,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Icon(Icons.Filled.ChevronRight,null,tint=Gold)}}}}}
 "lessons"->{val c=category; if(c!=null)LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Text(c.name,color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold)};items(c.lessons){l->Card(onClick={lesson=l;screen="detail"},colors=CardDefaults.cardColors(containerColor=card)){Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(l.name,color=fg,fontWeight=FontWeight.Bold);Text(l.detail,color=fg.copy(alpha=.65f),fontSize=12.sp)};Icon(Icons.Filled.PlayCircle,null,tint=Gold)}}}}}
 "detail"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text(lesson?.name?:"",color=Gold,fontSize=24.sp,fontWeight=FontWeight.Bold);Text(lesson?.detail?:"",color=fg);Card(colors=CardDefaults.cardColors(containerColor=Green)){Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Filled.VideoLibrary,null,tint=Gold,modifier=Modifier.size(44.dp));Text("فيديو التدريب المحلي غير مضاف بعد",color=Cream,fontWeight=FontWeight.Bold);Text("سيُعرض الفيديو الحقيقي هنا بعد إضافة ملفه المصرح به داخل التطبيق. لا يوجد رابط خارجي أو رسوم متحركة بديلة.",color=Cream.copy(alpha=.75f))}};Text("إرشاد مختصر",color=Gold,fontWeight=FontWeight.Bold);Text("ابدأ بإحماء مناسب، وتدرّب تدريجياً، وتوقف عند الألم، واهتم بالراحة والتعافي.",color=fg)}
 "profile"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Text("بيانات اللاعب",color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold);Field("الاسم",name,{name=it});Field("العمر بالسنوات",age,{age=it},KeyboardType.Number)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Box(Modifier.weight(1f)){Field("الطول (سم)",height,{height=it},KeyboardType.Number)};Box(Modifier.weight(1f)){Field("الوزن (كجم)",weight,{weight=it},KeyboardType.Decimal)}}
 Text("المراكز (اختيارات متعددة)",color=fg,fontWeight=FontWeight.Bold);listOf("حارس مرمى","قلب دفاع","ظهير أيمن","ظهير أيسر","ارتكاز #6","وسط #8","صانع لعب #10","جناح أيمن","جناح أيسر","مهاجم").forEach{p->FilterChip(selected=p in positions,onClick={positions=if(p in positions)positions-p else positions+p},label={Text(p)})}
 Text("القدم المفضلة",color=fg);Row{listOf("اليمنى","اليسرى","كلتاهما").forEach{FilterChip(selected=foot==it,onClick={foot=it},label={Text(it)})}}
 Text("مدة الخطة",color=fg);listOf("شهران","3 أشهر","5 أشهر","6 أشهر","سنة","سنة ونصف","مدة مخصصة").forEach{FilterChip(selected=duration==it,onClick={duration=it},label={Text(it)})}
 Card(colors=CardDefaults.cardColors(containerColor=card)){Column(Modifier.padding(14.dp)){Text("تقييم الطول والوزن",color=Gold,fontWeight=FontWeight.Bold);Text("يجب تفسير القياسات حسب العمر ومسار النمو، وليس المركز وحده. لا يحدد التطبيق هدفاً لزيادة أو خفض الوزن أو زيادة الطول. تقييم النمو الدقيق يحتاج مختصاً ومخططات نمو مناسبة.",color=fg,fontSize=12.sp)}}
 Button(onClick={
 prefs.edit().putString("name",name).putString("age",age).putString("height",height).putString("weight",weight).putStringSet("positions",positions).putString("foot",foot).putString("duration",duration).putString("customDuration",customDuration).apply()
 savedMessage=true
},modifier=Modifier.fillMaxWidth()){Text("حفظ الملف")}
 if(savedMessage) Text("تم حفظ بيانات اللاعب على هذا الجهاز.",color=Gold,fontWeight=FontWeight.Bold)
 if(duration=="مدة مخصصة") Field("عدد الأشهر",customDuration,{customDuration=it},KeyboardType.Number)
 }
 "settings"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text("المظهر",color=Gold,fontSize=21.sp,fontWeight=FontWeight.Bold);Row(verticalAlignment=Alignment.CenterVertically){Text("الوضع الداكن",color=fg,modifier=Modifier.weight(1f));Switch(dark,{dark=it;prefs.edit().putBoolean("dark",it).apply()})};Row(verticalAlignment=Alignment.CenterVertically){Text("الأصوات داخل التطبيق",color=fg,modifier=Modifier.weight(1f));Switch(sound,{sound=it;prefs.edit().putBoolean("sound",it).apply()})};Button(onClick={screen="profile"},modifier=Modifier.fillMaxWidth()){Text("ملف اللاعب وإعدادات التدريب")};Text("اللغة",color=Gold,fontWeight=FontWeight.Bold);listOf("العربية 🇪🇬","English 🇬🇧","Español 🇪🇸","Français 🇫🇷","中文 🇨🇳","日本語 🇯🇵").forEach{FilterChip(selected=language==it,onClick={language=it;prefs.edit().putString("language",it).apply()},label={Text(it)})};Text("إصدار التطبيق 1.0.0",color=fg.copy(alpha=.7f));Text("تُحفظ الإعدادات وبيانات اللاعب على هذا الجهاز.",color=fg.copy(alpha=.65f),fontSize=12.sp)}
 }
 }
 }
}
@Composable fun Tile(n:String,t:String,d:String,c:Color,fg:Color,click:()->Unit){Card(onClick=click,modifier=Modifier.fillMaxWidth().height(112.dp),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=c),border=BorderStroke(1.dp,Gold.copy(alpha=.4f))){Row(Modifier.fillMaxSize().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text(n,color=Gold,fontWeight=FontWeight.Bold);Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(t,color=fg,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(d,color=fg.copy(alpha=.65f),fontSize=11.sp)};Icon(Icons.Filled.SportsSoccer,null,tint=Gold,modifier=Modifier.size(30.dp))}}}
@Composable fun Field(label:String,value:String,onChange:(String)->Unit,type:KeyboardType=KeyboardType.Text){OutlinedTextField(value,onChange,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=type))}

package com.elitepath.newacademy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val AcademyGold = Color(0xFFD6AE52)
private val AcademyGreen = Color(0xFF103B2D)
private val AcademyCream = Color(0xFFF2E8D0)

@Composable
fun TacticalCoachScreen(positions: Set<String>, onOpenSimulator: () -> Unit) {
    var phase by remember { mutableStateOf("الدفاع المنظم") }
    var opponent by remember { mutableStateOf("خصم يضغط من العمق") }
    val advice = when (phase) {
        "الدفاع المنظم" -> listOf("حافظ على مسافة مناسبة بين خط الوسط والدفاع.", "وجّه حامل الكرة إلى الطرف بدل فتح العمق.", "لا تخرج من خطك قبل وجود تغطية خلفك.")
        "بناء اللعب" -> listOf("اصنع مثلث تمرير حول حامل الكرة.", "لاعب الارتكاز يتحرك لاستقبال الكرة بزاوية مفتوحة.", "انقل اللعب للطرف البعيد عندما يتكدس الضغط.")
        "التحول الهجومي" -> listOf("أول تمريرة للأمام إذا كان المسار آمناً.", "تحرك بدون كرة لفتح ممر تمرير.", "احتفظ بلاعب يؤمن التوازن خلف الهجمة.")
        else -> listOf("اضغط فور فقد الكرة إذا كانت المسافة قصيرة.", "أغلق التمريرة الداخلية أولاً.", "إذا تم تجاوز الضغط، ارجع سريعاً إلى شكل دفاعي متماسك.")
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("مركز القيادة التكتيكية", color = AcademyGold, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text("اختر موقف المباراة لتحصل على توجيه تكتيكي عملي.", color = AcademyCream.copy(alpha=.8f))
        listOf("الدفاع المنظم", "بناء اللعب", "التحول الهجومي", "الضغط بعد فقد الكرة").forEach { item ->
            FilterChip(selected = phase == item, onClick = { phase = item }, label = { Text(item) })
        }
        OutlinedTextField(value=opponent, onValueChange={opponent=it}, label={Text("وصف الخصم")}, modifier=Modifier.fillMaxWidth())
        Card(colors=CardDefaults.cardColors(containerColor=AcademyGreen), shape=RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("قراءة الموقف", color=AcademyGold, fontWeight=FontWeight.Bold)
                Text(opponent, color=AcademyCream)
                advice.forEachIndexed { i, tip ->
                    Row(verticalAlignment=Alignment.Top) {
                        Text("${i+1}.", color=AcademyGold, fontWeight=FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(tip, color=AcademyCream)
                    }
                }
                Text("مراكزك المحددة: " + if (positions.isEmpty()) "لم تحدد مراكز بعد" else positions.joinToString(" • "), color=AcademyCream.copy(alpha=.7f), fontSize=12.sp)
            }
        }
        Button(onClick=onOpenSimulator, modifier=Modifier.fillMaxWidth()) { Icon(Icons.Filled.SportsSoccer, null); Spacer(Modifier.width(8.dp)); Text("طبّق الخطة في محاكي الملعب") }
    }
}

@Composable
fun MatchSimulatorScreen() {
    val players = remember {
        mutableStateListOf(
            PlayerDot("GK", .50f, .88f, true), PlayerDot("RB", .80f, .70f, true),
            PlayerDot("CB", .60f, .76f, true), PlayerDot("CB", .40f, .76f, true),
            PlayerDot("LB", .20f, .70f, true), PlayerDot("6", .50f, .59f, true),
            PlayerDot("8", .68f, .48f, true), PlayerDot("10", .42f, .42f, true),
            PlayerDot("RW", .82f, .25f, true), PlayerDot("ST", .50f, .20f, true),
            PlayerDot("LW", .18f, .25f, true), PlayerDot("OPP", .50f, .08f, false)
        )
    }
    var selected by remember { mutableIntStateOf(5) }
    var instruction by remember { mutableStateOf("اسحب اللاعبين لتغيير أماكنهم وبناء شكل فريقك.") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("محاكي الخطط والمباريات", color=AcademyGold, fontSize=23.sp, fontWeight=FontWeight.Black)
        Text("ملعب تفاعلي: اضغط لاعباً لتحديده ثم اسحبه إلى المكان المناسب.", color=AcademyCream.copy(alpha=.8f), fontSize=13.sp)
        BoxWithConstraints(Modifier.fillMaxWidth().height(490.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF17623E)).border(2.dp, AcademyGold.copy(alpha=.7f), RoundedCornerShape(18.dp))) {
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()
            Canvas(Modifier.fillMaxSize()) {
                val white = Color.White.copy(alpha=.75f)
                drawRect(white, topLeft=Offset(size.width*.04f,size.height*.025f), size=androidx.compose.ui.geometry.Size(size.width*.92f,size.height*.95f), style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                drawLine(white, Offset(0f,size.height*.5f), Offset(size.width,size.height*.5f), 2.dp.toPx())
                drawCircle(white, size.minDimension*.12f, center=Offset(size.width*.5f,size.height*.5f), style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                drawRect(white, Offset(size.width*.28f,size.height*.025f), androidx.compose.ui.geometry.Size(size.width*.44f,size.height*.16f), style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                drawRect(white, Offset(size.width*.28f,size.height*.815f), androidx.compose.ui.geometry.Size(size.width*.44f,size.height*.16f), style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            }
            players.forEachIndexed { index, player ->
                Box(Modifier.offset { IntOffset((player.x*w-24.dp.toPx()).roundToInt(), (player.y*h-24.dp.toPx()).roundToInt()) }
                    .size(48.dp).clip(CircleShape)
                    .background(if(player.home) (if(selected==index) AcademyGold else Color(0xFF123B83)) else Color(0xFF9D3434))
                    .border(if(selected==index) 3.dp else 1.dp, Color.White, CircleShape)
                    .pointerInput(index) {
                        detectDragGestures(onDragStart={ selected=index }) { change, drag ->
                            change.consume()
                            val nx=(players[index].x + drag.x/w).coerceIn(.06f,.94f)
                            val ny=(players[index].y + drag.y/h).coerceIn(.04f,.96f)
                            players[index]=players[index].copy(x=nx,y=ny)
                        }
                    }.clickable { selected=index },
                    contentAlignment=Alignment.Center) {
                    Text(player.label, color=Color.White, fontSize=11.sp, fontWeight=FontWeight.Bold)
                }
            }
        }
        Text(instruction, color=AcademyCream, fontSize=13.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={ players[ selected ]=players[selected].copy(x=.5f,y=.5f); instruction="تم نقل اللاعب المحدد إلى منتصف الملعب." }, modifier=Modifier.weight(1f)) { Text("إلى المنتصف") }
            OutlinedButton(onClick={ players.indices.forEach { i -> val p=players[i]; if(p.home) players[i]=p.copy(x=when(p.label){"GK"->.5f;"RB"->.8f;"CB"->if(i==2).6f else .4f;"LB"->.2f;"6"->.5f;"8"->.68f;"10"->.42f;"RW"->.82f;"LW"->.18f;else->.5f},y=when(p.label){"GK"->.88f;"RB","CB","LB"->.72f;"6"->.59f;"8"->.48f;"10"->.42f;"RW","LW"->.25f;else->.2f}) } }; instruction="تمت استعادة التشكيل الأساسي." }, modifier=Modifier.weight(1f)) { Text("إعادة التشكيل") }
        }
        Text("اللاعب المحدد: ${players[selected].label}", color=AcademyGold, fontWeight=FontWeight.Bold)
    }
}

private data class PlayerDot(val label:String,val x:Float,val y:Float,val home:Boolean)

@Composable
fun PlayerEvaluationScreen() {
    var passing by remember { mutableFloatStateOf(3f) }
    var defending by remember { mutableFloatStateOf(3f) }
    var movement by remember { mutableFloatStateOf(3f) }
    var stamina by remember { mutableFloatStateOf(3f) }
    val average=(passing+defending+movement+stamina)/4f
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Text("التقييم الفني للاعب", color=AcademyGold, fontSize=24.sp, fontWeight=FontWeight.Black)
        Text("قيّم أداءك بعد التدريب أو المباراة. النتيجة مؤشر متابعة ذاتي وليست حكماً نهائياً على مستواك.", color=AcademyCream.copy(alpha=.8f), fontSize=13.sp)
        EvaluationSlider("التمرير والرؤية",passing,{passing=it})
        EvaluationSlider("الدفاع وقطع الكرات",defending,{defending=it})
        EvaluationSlider("التمركز والتحرك",movement,{movement=it})
        EvaluationSlider("التحمل وإدارة المجهود",stamina,{stamina=it})
        Card(colors=CardDefaults.cardColors(containerColor=AcademyGreen)) {
            Column(Modifier.padding(18.dp)) {
                Text("مؤشر التقييم الحالي", color=AcademyGold, fontWeight=FontWeight.Bold)
                Text("${(average*20).roundToInt()} / 100", color=AcademyCream, fontSize=32.sp, fontWeight=FontWeight.Black)
                Text(when { average>=4 -> "حافظ على الاستمرارية وركز على التفاصيل."; average>=3 -> "اختر جانباً واحداً للتطوير في الحصة القادمة."; else -> "ابدأ بهدف تدريبي صغير وواضح ثم أعد التقييم." }, color=AcademyCream)
            }
        }
    }
}

@Composable
private fun EvaluationSlider(label:String,value:Float,onChange:(Float)->Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Row { Text(label,color=AcademyCream,modifier=Modifier.weight(1f)); Text("${value.roundToInt()}/5",color=AcademyGold,fontWeight=FontWeight.Bold) }
        Slider(value=value,onValueChange=onChange,valueRange=1f..5f,steps=3)
    }
}

@Composable
fun AcademyReportsScreen() {
    var sessions by remember { mutableIntStateOf(1) }
    var focus by remember { mutableStateOf("التمرير تحت الضغط") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("إدارة اللاعب والتقارير", color=AcademyGold, fontSize=24.sp, fontWeight=FontWeight.Black)
        Card(colors=CardDefaults.cardColors(containerColor=AcademyGreen)) {
            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("متابعة الخطة", color=AcademyGold, fontWeight=FontWeight.Bold)
                Text("الحصص التي سجلتها هذا الأسبوع", color=AcademyCream)
                Row(verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick={sessions=(sessions-1).coerceAtLeast(0)}) { Icon(Icons.Filled.Remove,null,tint=AcademyCream) }
                    Text("$sessions",color=AcademyCream,fontSize=26.sp,fontWeight=FontWeight.Bold)
                    IconButton(onClick={sessions=(sessions+1).coerceAtMost(14)}) { Icon(Icons.Filled.Add,null,tint=AcademyCream) }
                }
            }
        }
        Text("هدف التطوير الحالي",color=AcademyGold,fontWeight=FontWeight.Bold)
        listOf("التمرير تحت الضغط","المسح البصري قبل استلام الكرة","التحرك بعد التمرير","التغطية الدفاعية").forEach { item ->
            FilterChip(selected=focus==item,onClick={focus=item},label={Text(item)})
        }
        Card(colors=CardDefaults.cardColors(containerColor=AcademyGreen)) {
            Column(Modifier.padding(16.dp)) {
                Text("ملخص الأسبوع",color=AcademyGold,fontWeight=FontWeight.Bold)
                Text("• الحصص المسجلة: $sessions\n• محور التركيز: $focus\n• الخطوة القادمة: راجع مقطعاً تعليمياً وطبّق المهارة في تدريب قصير.",color=AcademyCream)
            }
        }
        Text("سجّل التقدم بانتظام للحصول على مقارنة مفيدة بين الأسابيع.",color=AcademyCream.copy(alpha=.7f),fontSize=12.sp)
    }
}

@Composable
fun FootballVideoLibraryScreen() {
    val topics=listOf("التمرير والاستلام","التحرك بدون كرة","الدفاع والتمركز","المراوغة والخداع","الإنهاء والتسديد","حراسة المرمى","اللياقة والحركة")
    var selected by remember { mutableStateOf(topics.first()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("مكتبة التعلم المرئي",color=AcademyGold,fontSize=24.sp,fontWeight=FontWeight.Black)
        Text("اختر محوراً لعرض الدروس المرتبطة به من مكتبة الأكاديمية.",color=AcademyCream.copy(alpha=.8f))
        topics.forEach { FilterChip(selected=selected==it,onClick={selected=it},label={Text(it)}) }
        Card(colors=CardDefaults.cardColors(containerColor=AcademyGreen)) {
            Column(Modifier.padding(16.dp)) {
                Icon(Icons.Filled.VideoLibrary,null,tint=AcademyGold,modifier=Modifier.size(34.dp))
                Text(selected,color=AcademyCream,fontWeight=FontWeight.Bold,fontSize=18.sp)
                Text("افتح قسم المهارات أو التمارين من الصفحة الرئيسية لاختيار الدرس وتشغيل الفيديو المحلي المتاح دون إنترنت.",color=AcademyCream.copy(alpha=.8f))
            }
        }
    }
}

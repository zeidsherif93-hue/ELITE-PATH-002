package com.elitepath.academy

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LabBg = Color(0xFF07111B)
private val LabPanel = Color(0xFF112332)
private val LabMint = Color(0xFF4AF0B0)
private val LabGold = Color(0xFFFFD36A)
private val LabBlue = Color(0xFF55B9FF)
private val LabText = Color(0xFFF4F8FB)
private val LabMuted = Color(0xFFB4C5D2)

@Composable
internal fun VisualAcademyScreen() {
    var lesson by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var reveal by rememberSaveable { mutableStateOf(false) }
    val topics = listOf("المسح البصري والاستلام", "التحرك لفتح زاوية تمرير", "التغطية خلف زميلك", "التحول بعد فقد الكرة")
    val descriptions = listOf(
        "قبل وصول الكرة: اجمع المعلومات حول كتفك، حدّد الضغط والمساحة، ثم استقبل بجسم مفتوح.",
        "تحرك خارج ظل المنافس لتصنع خط تمرير واضحًا، ولا تقف على نفس خط المدافع.",
        "عندما يخرج زميلك للضغط، تحرك لتأمين المساحة خلفه وراقب الكرة والعدّاء.",
        "بعد فقد الكرة، قيّم قربك ودعم زملائك: ضغط منظم عند توافره أو عودة لحماية العمق."
    )
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(LabBg, Color(0xFF0A1824), Color(0xFF071018))))
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ELITE PATH  /  VISUAL PERFORMANCE LAB", color = LabMint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
            Text("اتفرّج على الفكرة وهي بتحصل", color = LabText, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("كل درس يجمع الفهم النظري مع عرض بصري متحرك وتطبيق اختياري.", color = LabMuted, fontSize = 12.sp, lineHeight = 20.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = LabPanel), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("TACTICAL ANIMATION", color = LabMint, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text("LIVE SCENE  •  2D", color = LabGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                AnimatedTacticalPitch(lesson)
                Text(topics[lesson], color = LabText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(descriptions[lesson], color = LabMuted, fontSize = 12.sp, lineHeight = 20.sp)
            }
        }
        Text("اختار المشهد التدريبي", color = LabGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        topics.forEachIndexed { index, title ->
            Button(
                onClick = { lesson = index; reveal = false },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (lesson == index) Color(0xFF1B5948) else LabPanel)
            ) { Text("${index + 1}  •  $title", color = LabText, textAlign = TextAlign.Center) }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF13202B)), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("طبّق اللي شفته — اختياري", color = LabGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("اختار طريقة التطبيق اللي تناسبك. مش لازم تحل أسئلة عشان تكمل الدرس.", color = LabMuted, fontSize = 11.sp, lineHeight = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { mode = 0; reveal = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (mode == 0) LabMint else LabPanel)) {
                        Text("تحدي بصري", color = if (mode == 0) LabBg else LabText, fontSize = 11.sp)
                    }
                    Button(onClick = { mode = 1; reveal = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (mode == 1) LabGold else LabPanel)) {
                        Text("سؤال قصير", color = if (mode == 1) LabBg else LabText, fontSize = 11.sp)
                    }
                }
                if (mode == 0) {
                    Text("شاهد حركة اللاعبين في الملعب، ثم حاول تتوقع أين تظهر مساحة التمرير أو التغطية.", color = LabText, fontSize = 12.sp, lineHeight = 20.sp)
                    Button(onClick = { reveal = !reveal }, colors = ButtonDefaults.buttonColors(containerColor = LabBlue)) {
                        Text(if (reveal) "إخفاء التفسير" else "اعرض الفكرة الأساسية", color = LabBg)
                    }
                    if (reveal) Text("راقب اللاعب المتحرك بالنسبة للكرة وخط المنافس. الهدف هو صناعة زاوية آمنة مع الحفاظ على توازن الفريق.", color = LabMint, fontSize = 12.sp, lineHeight = 20.sp)
                } else {
                    Text("ما أهم شيء تراقبه في هذا الموقف؟", color = LabText, fontSize = 12.sp)
                    Button(onClick = { reveal = true }, colors = ButtonDefaults.buttonColors(containerColor = LabGold)) {
                        Text(if (reveal) "الإجابة: الكرة والمساحة والخصم ودعم الزملاء" else "إظهار الإجابة والتفسير", color = LabBg, fontSize = 11.sp)
                    }
                    if (reveal) Text("الفكرة ليست حفظ حركة واحدة؛ اقرأ الموقف كله ثم اختَر التصرف الذي يخدم الفريق.", color = LabMint, fontSize = 12.sp)
                }
            }
        }
        Text("ملاحظة: الحركة هنا نموذج تكتيكي توضيحي داخل التطبيق، وليست فيديو مباراة حقيقية أو تحليلًا آليًا للاعب.", color = LabMuted, fontSize = 10.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun AnimatedTacticalPitch(lesson: Int) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "pitch-motion")
    val phase by transition.animateFloat(initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2600), repeatMode = RepeatMode.Reverse), label = "player-run")
    val pulse by transition.animateFloat(initialValue = 0.55f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse), label = "space-pulse")
    Canvas(Modifier.fillMaxWidth().height(220.dp).background(Color(0xFF0C493B), RoundedCornerShape(18.dp)).padding(8.dp)) {
        val w = size.width
        val h = size.height
        val white = Color.White.copy(alpha = 0.72f)
        drawRoundRect(color = white, style = Stroke(width = 2.dp.toPx()))
        drawLine(white, Offset(w / 2f, 0f), Offset(w / 2f, h), 1.4.dp.toPx())
        drawCircle(white, w * 0.12f, Offset(w / 2f, h / 2f), style = Stroke(width = 1.4.dp.toPx()))
        drawRect(white, Offset(0f, h * 0.28f), androidx.compose.ui.geometry.Size(w * 0.16f, h * 0.44f), style = Stroke(width = 1.2.dp.toPx()))
        drawRect(white, Offset(w * 0.84f, h * 0.28f), androidx.compose.ui.geometry.Size(w * 0.16f, h * 0.44f), style = Stroke(width = 1.2.dp.toPx()))
        val start = Offset(w * 0.34f, h * 0.55f)
        val moving = when (lesson) {
            0 -> Offset(w * (0.48f + phase * 0.13f), h * (0.50f - phase * 0.12f))
            1 -> Offset(w * (0.38f + phase * 0.30f), h * (0.68f - phase * 0.27f))
            2 -> Offset(w * (0.28f + phase * 0.12f), h * (0.38f + phase * 0.12f))
            else -> Offset(w * (0.42f + phase * 0.22f), h * (0.56f - phase * 0.08f))
        }
        val target = when (lesson) {
            2 -> Offset(w * 0.25f, h * 0.28f)
            3 -> Offset(w * 0.66f, h * 0.43f)
            else -> Offset(w * 0.73f, h * 0.35f)
        }
        drawCircle(Color(0xFFFFD166).copy(alpha = 0.12f * pulse), w * 0.12f, target)
        drawCircle(Color(0xFFFFD166).copy(alpha = 0.8f), w * 0.12f, target, style = Stroke(width = 2.dp.toPx()))
        val route = Path().apply { moveTo(start.x, start.y); cubicTo(start.x + w * 0.12f, start.y - h * 0.25f, moving.x - w * 0.12f, moving.y + h * 0.15f, moving.x, moving.y) }
        drawPath(route, LabGold, style = Stroke(width = 3.dp.toPx()))
        drawCircle(LabMint, 10.dp.toPx(), start)
        drawCircle(LabMint, 10.dp.toPx(), moving)
        drawCircle(LabBlue, 10.dp.toPx(), Offset(w * 0.68f, h * 0.25f))
        drawCircle(LabBlue, 10.dp.toPx(), Offset(w * 0.57f, h * 0.72f))
        drawCircle(Color(0xFFFF6B6B), 10.dp.toPx(), Offset(w * 0.53f, h * 0.40f))
        drawCircle(Color(0xFFFF6B6B), 10.dp.toPx(), Offset(w * 0.78f, h * 0.62f))
        drawCircle(Color.White, 5.dp.toPx(), Offset(w * (0.36f + phase * 0.30f), h * (0.54f - phase * 0.13f)))
    }
}

@Composable
internal fun AcademyGuideBubble(sectionTitle: String) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (expanded) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xF0192C3A)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ELITE GUIDE  •  ${sectionTitle}", color = LabGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Text("القسم ده معمول عشان تتعلم بعينك: شوف الفكرة، تابع حركة اللاعبين، وبعدها جرّب تطبيقها.", color = LabText, fontSize = 11.sp, lineHeight = 17.sp)
                    }
                }
            }
            Button(
                onClick = { expanded = !expanded },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = LabMint),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 17.dp, vertical = 9.dp)
            ) { Text(if (expanded) "⚽" else "⚽  دليل الأكاديمية", color = LabBg, fontWeight = FontWeight.Black) }
        }
    }
}

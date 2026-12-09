package com.elitepath.academy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LabBg = Color(0xFF050B12)
private val LabPanel = Color(0xFF101E2B)
private val LabPanel2 = Color(0xFF152838)
private val LabMint = Color(0xFF5AF2B5)
private val LabGold = Color(0xFFFFD477)
private val LabBlue = Color(0xFF62BFFF)
private val LabText = Color(0xFFF4F8FC)
private val LabMuted = Color(0xFFAABBC9)
private val LabRed = Color(0xFFFF7184)

@Composable
internal fun VisualAcademyScreen() {
    var lesson by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var reveal by rememberSaveable { mutableStateOf(false) }
    var guideOpen by rememberSaveable { mutableStateOf(false) }
    val topics = listOf("المسح البصري والاستلام", "التحرك لفتح زاوية تمرير", "التغطية خلف زميلك", "التحول بعد فقد الكرة")
    val descriptions = listOf(
        "قبل وصول الكرة: اجمع المعلومات حول كتفك، حدّد الضغط والمساحة، ثم استقبل بجسم مفتوح.",
        "تحرك خارج ظل المنافس لتصنع خط تمرير واضحًا، ولا تقف على نفس خط المدافع.",
        "عندما يخرج زميلك للضغط، تحرك لتأمين المساحة خلفه وراقب الكرة والعدّاء.",
        "بعد فقد الكرة، قيّم قربك ودعم زملائك: ضغط منظم عند توافره أو عودة لحماية العمق."
    )
    val progress by animateFloatAsState(targetValue = (lesson + 1) / 4f, animationSpec = tween(500), label = "lesson-progress")

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF071522), LabBg, Color(0xFF03070C))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("ELITE PATH  /  PERFORMANCE INTELLIGENCE", color = LabMint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                Text("المعمل التكتيكي البصري", color = LabText, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            Box(Modifier.size(44.dp).shadow(12.dp, CircleShape, ambientColor = LabMint.copy(alpha = .5f)).background(Brush.radialGradient(listOf(Color(0xFF286B60), Color(0xFF102A34))), CircleShape).border(1.dp, LabMint.copy(alpha = .7f), CircleShape), contentAlignment = Alignment.Center) {
                Text("EP", color = LabGold, fontSize = 13.sp, fontWeight = FontWeight.Black)
            }
        }

        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF173D3A), Color(0xFF102B38), Color(0xFF17233A)))).border(1.dp, LabMint.copy(alpha = .35f), RoundedCornerShape(28.dp))) {
            Canvas(Modifier.matchParentSize()) {
                val glow = Offset(size.width * .92f, size.height * .12f)
                drawCircle(LabMint.copy(alpha = .12f), size.minDimension * .52f, glow)
                drawCircle(LabGold.copy(alpha = .07f), size.minDimension * .36f, Offset(size.width * .04f, size.height * .9f))
            }
            Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("THE NEXT LEVEL STARTS WITH HOW YOU SEE THE GAME", color = LabGold, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = .8.sp)
                Text("مش بس تعرف المعلومة…\nشوفها وهي بتحصل.", color = LabText, fontSize = 25.sp, fontWeight = FontWeight.Black, lineHeight = 32.sp)
                Text("تدريب بصري على قراءة الملعب، التحرك، التغطية واتخاذ القرار.", color = LabMuted, fontSize = 12.sp, lineHeight = 20.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusChip("4 مشاهد تكتيكية", LabMint)
                    StatusChip("حركة مباشرة", LabGold)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricPanel("04", "سيناريوهات", "TACTICAL", Modifier.weight(1f), LabMint)
            MetricPanel("2D", "محاكاة مرئية", "LIVE MOTION", Modifier.weight(1f), LabBlue)
            MetricPanel("01", "درس نشط", "LEARNING", Modifier.weight(1f), LabGold)
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("TACTICAL SCENE / 0${lesson + 1}", color = LabMint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("محاكاة الملعب", color = LabText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("ANIMATED MODEL", color = LabGold, fontSize = 8.sp, fontWeight = FontWeight.Black)
            }
            Card(colors = CardDefaults.cardColors(containerColor = LabPanel), shape = RoundedCornerShape(25.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LabMint.copy(alpha = .32f)), modifier = Modifier.fillMaxWidth().shadow(18.dp, RoundedCornerShape(25.dp), ambientColor = LabMint.copy(alpha = .16f), spotColor = LabBlue.copy(alpha = .12f))) {
                Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnimatedTacticalPitch(lesson)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("PLAYER MOVEMENT", color = LabMint, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = .9.sp)
                        Text("LIVE • LOOP", color = LabGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = LabMint, trackColor = Color(0xFF293C4A))
                    Text(topics[lesson], color = LabText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(descriptions[lesson], color = LabMuted, fontSize = 12.sp, lineHeight = 20.sp)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("اختر الموقف اللي عايز تتدرب عليه", color = LabText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            topics.forEachIndexed { index, title ->
                SceneSelector(index, title, lesson == index) { lesson = index; reveal = false }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = LabPanel2), shape = RoundedCornerShape(23.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LabGold.copy(alpha = .22f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("من المشاهدة إلى التطبيق", color = LabGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text("اختار طريقة التطبيق المناسبة لك. الأسئلة اختيارية ومش شرط عشان تكمل.", color = LabMuted, fontSize = 11.sp, lineHeight = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModeButton("تحدي بصري", mode == 0, LabMint, Modifier.weight(1f)) { mode = 0; reveal = false }
                    ModeButton("سؤال قصير", mode == 1, LabGold, Modifier.weight(1f)) { mode = 1; reveal = false }
                }
                if (mode == 0) {
                    Text("راقب حركة زميلك وخط المنافس. فين المساحة الآمنة اللي تقدر تستلم فيها؟", color = LabText, fontSize = 12.sp, lineHeight = 20.sp)
                    Button(onClick = { reveal = !reveal }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E5B50))) {
                        Text(if (reveal) "إخفاء التحليل" else "اكشف التحليل التكتيكي", color = LabText, fontWeight = FontWeight.Bold)
                    }
                    AnimatedVisibility(visible = reveal, enter = fadeIn(tween(250)), exit = fadeOut(tween(180))) {
                        Text("التحليل: ابحث عن زاوية تمرير خارج ظل المنافس، واستقبل بجسم مفتوح مع استمرار المسح البصري.", color = LabMint, fontSize = 12.sp, lineHeight = 20.sp)
                    }
                } else {
                    Text("قبل استلام الكرة، إيه أهم حاجة تعملها؟", color = LabText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Button(onClick = { reveal = !reveal }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A5424))) {
                        Text(if (reveal) "الإجابة: امسح الملعب وحدد الضغط والمساحة" else "إظهار الإجابة والتفسير", color = LabText, fontWeight = FontWeight.Bold)
                    }
                    AnimatedVisibility(visible = reveal, enter = fadeIn(tween(250)), exit = fadeOut(tween(180))) {
                        Text("المعلومة المهمة: القرار الجيد يبدأ قبل وصول الكرة، مش بعد ما تستلمها.", color = LabGold, fontSize = 12.sp, lineHeight = 20.sp)
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF0D1B27)).clickable { guideOpen = !guideOpen }.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("ELITE GUIDE", color = LabGold, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text(if (guideOpen) "ابدأ بملاحظة الكرة، ثم زملائك، ثم المنافسين والمساحة. أعد المشهد ولاحظ كيف يتغير القرار." else "افتح دليل الأكاديمية لفهم طريقة استخدام المعمل.", color = LabMuted, fontSize = 11.sp, lineHeight = 18.sp)
            }
            Text(if (guideOpen) "−" else "+", color = LabMint, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Text("نموذج تكتيكي توضيحي متحرك داخل التطبيق؛ لا يمثل فيديو مباراة حقيقية أو تحليلًا آليًا للاعب.", color = LabMuted, fontSize = 9.sp, lineHeight = 16.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
    }
}

@Composable
private fun StatusChip(label: String, accent: Color) {
    Row(Modifier.clip(CircleShape).background(accent.copy(alpha = .12f)).border(1.dp, accent.copy(alpha = .45f), CircleShape).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(5.dp).background(accent, CircleShape))
        Text(label, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetricPanel(value: String, label: String, tag: String, modifier: Modifier, accent: Color) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Brush.verticalGradient(listOf(accent.copy(alpha = .14f), LabPanel))).border(1.dp, accent.copy(alpha = .28f), RoundedCornerShape(17.dp)).padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = LabText, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(tag, color = LabMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SceneSelector(index: Int, title: String, selected: Boolean, onClick: () -> Unit) {
    val accent = if (selected) LabMint else LabMuted
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(if (selected) Color(0xFF12382F) else LabPanel).border(1.dp, accent.copy(alpha = if (selected) .55f else .13f), RoundedCornerShape(15.dp)).clickable { onClick() }.padding(horizontal = 13.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
        Box(Modifier.size(30.dp).background(accent.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) {
            Text("0${index + 1}", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
        Text(title, color = if (selected) LabText else LabMuted, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(if (selected) "●" else "›", color = accent, fontSize = 13.sp)
    }
}

@Composable
private fun ModeButton(label: String, selected: Boolean, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected) accent.copy(alpha = .22f) else Color(0xFF0B1721))) {
        Text(label, color = if (selected) accent else LabMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AnimatedTacticalPitch(lesson: Int) {
    val transition = rememberInfiniteTransition(label = "elite-pitch")
    val phase by transition.animateFloat(initialValue = 0f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(2600), repeatMode = RepeatMode.Reverse), label = "player-run")
    val pulse by transition.animateFloat(initialValue = .45f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(950), repeatMode = RepeatMode.Reverse), label = "space-pulse")
    Box(Modifier.fillMaxWidth().aspectRatio(1.48f).clip(RoundedCornerShape(19.dp)).background(Brush.linearGradient(listOf(Color(0xFF0B5948), Color(0xFF0C3B39), Color(0xFF092C35))))) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height
            val line = Color.White.copy(alpha = .58f)
            drawRoundRect(line, style = Stroke(width = 1.5.dp.toPx()))
            drawLine(line, Offset(w / 2f, 0f), Offset(w / 2f, h), 1.2.dp.toPx())
            drawCircle(line, w * .115f, Offset(w / 2f, h / 2f), style = Stroke(width = 1.2.dp.toPx()))
            drawRect(line, Offset(0f, h * .27f), Size(w * .16f, h * .46f), style = Stroke(width = 1.1.dp.toPx()))
            drawRect(line, Offset(w * .84f, h * .27f), Size(w * .16f, h * .46f), style = Stroke(width = 1.1.dp.toPx()))
            drawRect(line.copy(alpha = .4f), Offset(0f, h * .39f), Size(w * .055f, h * .22f), style = Stroke(width = 1.dp.toPx()))
            drawRect(line.copy(alpha = .4f), Offset(w * .945f, h * .39f), Size(w * .055f, h * .22f), style = Stroke(width = 1.dp.toPx()))
            val avatarScale = (w / 360f).coerceIn(.72f, 1.15f)
            fun humanPlayer(p: Offset, shirt: Color, opacity: Float = 1f) {
                val skin = Color(0xFFB97854).copy(alpha = opacity)
                val shorts = Color(0xFF17212A).copy(alpha = opacity)
                drawCircle(skin, 5.2f * avatarScale, Offset(p.x, p.y - 15f * avatarScale))
                drawCircle(Color(0xFF241B18).copy(alpha = opacity), 5.2f * avatarScale, Offset(p.x, p.y - 17f * avatarScale))
                drawRoundRect(shirt.copy(alpha = opacity), Offset(p.x - 6f * avatarScale, p.y - 9f * avatarScale),
                    Size(12f * avatarScale, 15f * avatarScale), CornerRadius(4f * avatarScale))
                drawLine(skin, Offset(p.x - 5f * avatarScale, p.y - 7f * avatarScale), Offset(p.x - 10f * avatarScale, p.y + 3f * avatarScale), 3f * avatarScale)
                drawLine(skin, Offset(p.x + 5f * avatarScale, p.y - 7f * avatarScale), Offset(p.x + 10f * avatarScale, p.y + 3f * avatarScale), 3f * avatarScale)
                drawLine(shorts, Offset(p.x - 3f * avatarScale, p.y + 5f * avatarScale), Offset(p.x - 5f * avatarScale, p.y + 17f * avatarScale), 3.5f * avatarScale)
                drawLine(shorts, Offset(p.x + 3f * avatarScale, p.y + 5f * avatarScale), Offset(p.x + 5f * avatarScale, p.y + 17f * avatarScale), 3.5f * avatarScale)
                drawLine(Color.Black.copy(alpha = opacity), Offset(p.x - 5f * avatarScale, p.y + 17f * avatarScale), Offset(p.x - 10f * avatarScale, p.y + 18f * avatarScale), 3f * avatarScale)
                drawLine(Color.Black.copy(alpha = opacity), Offset(p.x + 5f * avatarScale, p.y + 17f * avatarScale), Offset(p.x + 10f * avatarScale, p.y + 18f * avatarScale), 3f * avatarScale)
            }
            val start = Offset(w * .31f, h * .56f)
            val moving = when (lesson) {
                0 -> Offset(w * (.46f + phase * .14f), h * (.52f - phase * .13f))
                1 -> Offset(w * (.34f + phase * .34f), h * (.70f - phase * .31f))
                2 -> Offset(w * (.28f + phase * .14f), h * (.34f + phase * .16f))
                else -> Offset(w * (.42f + phase * .25f), h * (.57f - phase * .13f))
            }
            val target = when (lesson) {
                2 -> Offset(w * .25f, h * .27f)
                3 -> Offset(w * .69f, h * .43f)
                else -> Offset(w * .75f, h * .33f)
            }
            drawCircle(LabGold.copy(alpha = .11f * pulse), w * .105f, target)
            drawCircle(LabGold.copy(alpha = .9f), w * .105f, target, style = Stroke(width = 2.dp.toPx()))
            val route = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(start.x + w * .12f, start.y - h * .27f, moving.x - w * .13f, moving.y + h * .13f, moving.x, moving.y)
            }
            drawPath(route, LabGold.copy(alpha = .95f), style = Stroke(width = 2.6.dp.toPx()))
            drawLine(LabBlue.copy(alpha = .75f), Offset(w * .68f, h * .24f), target, 1.5.dp.toPx())
            humanPlayer(Offset(w * .68f, h * .24f), LabBlue, .95f)
            humanPlayer(Offset(w * .57f, h * .74f), LabBlue, .95f)
            humanPlayer(Offset(w * .53f, h * .39f), LabRed, .95f)
            humanPlayer(Offset(w * .79f, h * .63f), LabRed, .95f)
            drawCircle(LabMint.copy(alpha = .14f), 20.dp.toPx(), start)
            humanPlayer(start, LabMint, .38f)
            drawCircle(LabMint.copy(alpha = .18f), 22.dp.toPx(), moving)
            humanPlayer(moving, LabMint, 1f)
            drawCircle(Color.White, 4.dp.toPx(), Offset(w * (.35f + phase * .29f), h * (.55f - phase * .13f)))
        }
        Row(Modifier.align(Alignment.TopStart).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PitchLegendDot(LabMint, "فريقك")
            PitchLegendDot(LabRed, "منافس")
        }
        Text("TACTICAL VIEW", color = Color.White.copy(alpha = .7f), fontSize = 7.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp))
    }
}

@Composable
private fun PitchLegendDot(color: Color, label: String) {
    Row(Modifier.clip(CircleShape).background(Color(0xAA07141A)).padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(5.dp).background(color, CircleShape))
        Text(label, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

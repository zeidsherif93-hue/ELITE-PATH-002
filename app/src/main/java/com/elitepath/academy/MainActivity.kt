package com.elitepath.academy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Charcoal = Color(0xFF101512)
private val Panel = Color(0xFF1B2420)
private val Emerald = Color(0xFF18A66A)
private val Gold = Color(0xFFD7B56D)
private val SoftWhite = Color(0xFFF3F5F2)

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
                AcademyHome()
            }
        }
    }
}

@Composable
private fun AcademyHome() {
    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("ELITE PATH", color = Gold, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Spacer(Modifier.height(8.dp))
                Text("أكاديميتك لتطوير مستواك الكروي", color = SoftWhite,
                    fontSize = 25.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start)
                Spacer(Modifier.height(6.dp))
                Text("تطوير حقيقي • فهم تكتيكي • تقييم مستمر",
                    color = Color(0xFFB7C2BB), fontSize = 13.sp)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("مسارك يبدأ من هنا", color = Gold,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("خطة تتكيف مع وقتك ودراستك، وتساعدك تتابع تطورك خطوة بخطوة.",
                            color = SoftWhite, fontSize = 15.sp, lineHeight = 24.sp)
                    }
                }
            }
            item {
                Text("أقسام الأكاديمية", color = SoftWhite, fontSize = 19.sp,
                    fontWeight = FontWeight.Bold)
            }
            item { FeatureCard("المدرب التكتيكي", "افهم المواقف واتعلم تختار القرار الأفضل.") }
            item { FeatureCard("محاكي المباريات", "سيناريوهات كروية تفاعلية لاتخاذ القرار.") }
            item { FeatureCard("مدرسة المراكز", "تعلم أدوار وتحركات المراكز المختلفة.") }
            item { FeatureCard("Football IQ", "طور الرؤية والمسح البصري وقراءة الملعب.") }
            item { FeatureCard("التحديات المهارية", "تدريبات للتحكم والتمرير والمراوغة والتسديد.") }
            item { FeatureCard("التقييم والتقدم", "تابع نقاط القوة ومجالات التطوير بمرور الوقت.") }
            item { FeatureCard("ملف اللاعب", "اجمع بياناتك وأهدافك وملاحظاتك التدريبية.") }
            item { FeatureCard("مكتبة التعلم", "محتوى تعليمي عن المهارات والخطط والتكتيك.") }
            item {
                Text("نسخة تأسيسية قيد التطوير — الوظائف الكاملة ستضاف على مراحل.",
                    color = Color(0xFF9AA79F), fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 20.dp))
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Gold, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(description, color = Color(0xFFD0D8D2),
                    fontSize = 13.sp, lineHeight = 20.sp)
            }
            Text("›", color = Emerald, fontSize = 30.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

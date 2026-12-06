package com.example.ui.screens.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.engine.CodeBreakerEngine
import com.example.domain.engine.PersianNumberFormatter
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun InteractiveTutorialDialog(
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onCompleted: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var practiceSelectedAnswer by remember { mutableIntStateOf(-1) }
    val demoSecret = "4279"
    val demoGuess = "4715"
    val demoEval = remember { CodeBreakerEngine.evaluateGuess(demoSecret, demoGuess) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = NavySurface,
            border = BorderStroke(1.5.dp, CyanGlow.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Step Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (idx == step) 28.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (idx == step) CyanGlow else NavyCardBorder)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedContent(targetState = step, label = "tutorialStep") { currentStep ->
                    when (currentStep) {
                        0 -> TutorialStepRule(usePersianDigits = usePersianDigits)
                        1 -> TutorialStepExample(
                            secret = demoSecret,
                            guess = demoGuess,
                            exact = demoEval.exactMatches,
                            misplaced = demoEval.misplacedMatches,
                            usePersianDigits = usePersianDigits
                        )
                        else -> TutorialStepPractice(
                            usePersianDigits = usePersianDigits,
                            selectedIndex = practiceSelectedAnswer,
                            onSelect = { practiceSelectedAnswer = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            if (step > 0) step-- else onDismiss()
                        }
                    ) {
                        Text(
                            text = if (step > 0) "قبلی" else "رد کردن",
                            color = TextSecondary
                        )
                    }

                    GlowingPrimaryButton(
                        text = when {
                            step < 2 -> "ادامه"
                            else -> "شروع کشف رمز!"
                        },
                        enabled = step < 2 || practiceSelectedAnswer == 1,
                        onClick = {
                            if (step < 2) {
                                step++
                            } else {
                                onCompleted()
                            }
                        },
                        modifier = Modifier
                            .width(175.dp)
                            .testTag("tutorial_next_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialStepRule(usePersianDigits: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(CyanContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = CyanGlow,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "هدف بازی رمزگشا",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "در هر مرحله یک رمز مخفی ۴ رقمی از اعداد ۰ تا ۹ ساخته می‌شود. تمام ۴ رقم رمز با هم متفاوت هستند (تکراری نداریم).",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                "4279".forEach { d ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NavySurfaceElevated)
                            .border(1.5.dp, CyanGlow.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PersianNumberFormatter.formatDigit(d, usePersianDigits),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanGlow
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "مثال: رمز ۴۲۷۹ دارای چهار رقم کاملاً متفاوت است.",
            style = MaterialTheme.typography.bodyMedium,
            color = CyanGlow
        )
    }
}

@Composable
private fun TutorialStepExample(
    secret: String,
    guess: String,
    exact: Int,
    misplaced: Int,
    usePersianDigits: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(PurpleContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = PurpleGlow,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "راهنمای رنگ‌ها بعد از هر حدس",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "فرض کنید رمز مخفی ${PersianNumberFormatter.formatDigits(secret, usePersianDigits)} باشد و شما عدد ${PersianNumberFormatter.formatDigits(guess, usePersianDigits)} را حدس بزنید:",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                guess.forEachIndexed { i, d ->
                    val bg = when (i) {
                        0 -> EmeraldContainer
                        1 -> com.example.ui.theme.YellowContainer
                        else -> NavySurfaceElevated
                    }
                    val border = when (i) {
                        0 -> EmeraldSuccess
                        1 -> com.example.ui.theme.YellowMatch
                        else -> NavyCardBorder
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .border(1.5.dp, border, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PersianNumberFormatter.formatDigit(d, usePersianDigits),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (i) {
                                0 -> EmeraldSuccess
                                1 -> com.example.ui.theme.YellowMatch
                                else -> TextPrimary
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavySurfaceElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "• سبز (${PersianNumberFormatter.formatNumber(exact, usePersianDigits)} به‌جا): رقم ۴ دقیقاً در جایگاه درست است.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldSuccess
                )
                Text(
                    text = "• زرد (${PersianNumberFormatter.formatNumber(misplaced, usePersianDigits)} نابه‌جا): رقم ۷ در رمز وجود دارد اما جایش سوم است، نه دوم!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.example.ui.theme.YellowMatch
                )
            }
        }
    }
}

@Composable
private fun TutorialStepPractice(
    usePersianDigits: Boolean,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val options = listOf(
        "۲ به‌جا و ۰ نابه‌جا",
        "۱ به‌جا و ۱ نابه‌جا",
        "۰ به‌جا و ۲ نابه‌جا"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(EmeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = EmeraldSuccess,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "آزمون سریع یادگیری",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "اگر رمز مخفی ${PersianNumberFormatter.formatDigits("1853", usePersianDigits)} و حدس شما ${PersianNumberFormatter.formatDigits("1390", usePersianDigits)} باشد، نتیجه چیست؟",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEachIndexed { idx, label ->
                val isSelected = selectedIndex == idx
                val isCorrect = idx == 1
                val bg: Color
                val border: Color
                when {
                    isSelected && isCorrect -> {
                        bg = EmeraldContainer
                        border = EmeraldSuccess
                    }
                    isSelected && !isCorrect -> {
                        bg = Color(0xFF421218)
                        border = Color(0xFFEF4444)
                    }
                    else -> {
                        bg = NavySurfaceElevated
                        border = NavyCardBorder
                    }
                }
                Button(
                    onClick = { onSelect(idx) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tutorial_option_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = bg,
                        contentColor = TextPrimary
                    ),
                    border = BorderStroke(1.2.dp, border)
                ) {
                    if (isSelected && isCorrect) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = PersianNumberFormatter.formatDigits(label, usePersianDigits),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = when (selectedIndex) {
                1 -> "آفرین! ۱ در جای خودش است و ۳ در جایگاه اشتباه."
                0, 2 -> "دوباره دقت کن! رقم ۱ هم‌مکان و رقم ۳ غیرهم‌مکان است."
                else -> "گزینه درست را انتخاب کنید تا بازی باز شود."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (selectedIndex == 1) EmeraldSuccess else TextMuted
        )
    }
}

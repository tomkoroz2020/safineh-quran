package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.AppThemeStyle
import com.example.core.model.DifficultyLevel
import com.example.core.model.Gender

@Composable
fun OnboardingScreen(
    isAddingSecondaryProfile: Boolean = false,
    onBack: (() -> Unit)? = null,
    onCreateProfile: (name: String, gender: Gender, theme: AppThemeStyle, difficulty: DifficultyLevel) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf(Gender.GIRL) }
    var nameError by remember { mutableStateOf(false) }

    val initialTheme = if (selectedGender == Gender.GIRL) AppThemeStyle.ROSE_AURORA else AppThemeStyle.COSMIC_TEAL

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF070E26), Color(0xFF142152), Color(0xFF0A1438))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_robot_noori),
                contentDescription = "همراه فضایی",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color(0xFFFFD166), CircleShape)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF19285A))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "سلام قهرمان قرآنی! 🚀",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFFD166),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "به سفینه نور خوش اومدی!",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF4CC9F0),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "من دوست فضایی تو هستم! قراره با هم به سیاره‌های شگفت‌انگیز قرآن سفر کنیم و کلی چیزهای قشنگ یاد بگیریم.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "اول بهم بگو اسمت چیه؟",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD166),
                        textAlign = TextAlign.Center
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("اسمت چیه قهرمان؟") },
                placeholder = { Text("نام خودت را بنویس...") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("لطفاً اسمت را بنویس تا سفینه آماده پرواز شود!") }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GenderAvatarCard(
                    title = "دختر",
                    imageRes = R.drawable.img_girl_explorer,
                    selected = selectedGender == Gender.GIRL,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_girl_card"),
                    onClick = { selectedGender = Gender.GIRL }
                )
                GenderAvatarCard(
                    title = "پسر",
                    imageRes = R.drawable.img_boy_explorer,
                    selected = selectedGender == Gender.BOY,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_boy_card"),
                    onClick = { selectedGender = Gender.BOY }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isAddingSecondaryProfile && onBack != null) {
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B3B73)),
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                    ) {
                        Text("بازگشت")
                    }
                }
                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            nameError = true
                        } else {
                            onCreateProfile(
                                name.trim(),
                                selectedGender,
                                initialTheme,
                                DifficultyLevel.AGE_6_9
                            )
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(initialTheme.primaryHex),
                        contentColor = Color(0xFF061024)
                    ),
                    modifier = Modifier
                        .weight(2f)
                        .height(58.dp)
                        .testTag("start_adventure_button")
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("شروع ماجراجویی فضایی!", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun GenderAvatarCard(
    title: String,
    imageRes: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = if (selected) Color(0xFFFFD166) else Color.White.copy(alpha = 0.22f)
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(if (selected) 3.dp else 1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFF243A7A) else Color(0xFF15224A)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(126.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "انتخاب شده",
                        tint = Color(0xFFFFD166),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(28.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

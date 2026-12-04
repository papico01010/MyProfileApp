package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ProfileDatabase
import com.example.data.ProfileRepository
import com.example.ui.ProfileUiState
import com.example.ui.ProfileViewModel
import com.example.ui.theme.AeroAquaGlow
import com.example.ui.theme.AeroAzurePrimary
import com.example.ui.theme.AeroBrightAqua
import com.example.ui.theme.AeroBrightCyan
import com.example.ui.theme.AeroCoralEnd
import com.example.ui.theme.AeroCoralStart
import com.example.ui.theme.AeroDeepBlue
import com.example.ui.theme.AeroIceWhite
import com.example.ui.theme.AeroLimeEnd
import com.example.ui.theme.AeroLimeGlow
import com.example.ui.theme.AeroLimeStart
import com.example.ui.theme.AeroSkyMid
import com.example.ui.theme.AeroSkyTop
import com.example.ui.theme.AeroTealSecondary
import com.example.ui.theme.AeroTextDark
import com.example.ui.theme.AeroTextMuted
import com.example.ui.theme.AeroVioletEnd
import com.example.ui.theme.AeroVioletStart
import com.example.ui.theme.MyApplicationTheme

// 1. 앱의 시작점인 MainActivity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        // Room Database -> DAO -> Repository 준비
        val database = ProfileDatabase.getInstance(applicationContext)
        val repository = ProfileRepository(database.profileDao())

        setContent {
            MyApplicationTheme {
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(repository)
                )
                val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    SelfIntroScreen(
                        uiState = uiState,
                        onSaveProfile = { name, department, interests, dream ->
                            profileViewModel.saveProfile(name, department, interests, dream)
                        },
                        onDeleteProfile = {
                            profileViewModel.deleteProfile()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// 2. Frutiger Aero 스타일 자기소개 메인 화면
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelfIntroScreen(
    uiState: ProfileUiState = ProfileUiState(),
    onSaveProfile: (name: String, department: String, interests: String, dream: String) -> Unit = { _, _, _, _ -> },
    onDeleteProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // 각 버튼 메시지 및 프로필 수정 다이얼로그 표시 상태
    var showGreeting by remember { mutableStateOf(false) }
    var showDream by remember { mutableStateOf(false) }
    var showHobby by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 밝은 하늘·아쿠아·라임 그라데이션 + 은은한 블러 + 물방울 버블 배경
        AeroBackgroundDecorations()

        Box(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 반투명 유리(글래스) 프로필 카드
                AeroGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 상단 유리 배지 + DB 저장 상태 배지
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color.White)
                            ) {
                                Text(
                                    text = stringResource(R.string.greeting_badge),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AeroDeepBlue,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (uiState.isSavedInDatabase) {
                                    AeroLimeGlow.copy(alpha = 0.45f)
                                } else {
                                    Color.White.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.testTag("profile_status_badge")
                            ) {
                                Text(
                                    text = stringResource(
                                        if (uiState.isSavedInDatabase) {
                                            R.string.status_saved_badge
                                        } else {
                                            R.string.status_default_badge
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AeroTextDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 첨부 이미지를 원형으로 자른 프로필 사진 + 유리광택 테두리
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(134.dp)
                                .shadow(
                                    elevation = 14.dp,
                                    shape = CircleShape,
                                    ambientColor = AeroAzurePrimary.copy(alpha = 0.4f),
                                    spotColor = AeroAzurePrimary.copy(alpha = 0.4f)
                                )
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color.White, AeroSkyTop, AeroAquaGlow)
                                    ),
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_profile_roblox_aero),
                                contentDescription = stringResource(R.string.profile_avatar_desc),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 이름 (Room DB에 저장된 이름 또는 기본값 "강민서")
                        Text(
                            text = uiState.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = AeroTextDark,
                            modifier = Modifier.testTag("name_text")
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.75f), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(18.dp))

                        // 학과 (Room DB에 저장된 학과 또는 기본값 "컴퓨터공학과")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .shadow(4.dp, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(AeroBrightCyan, AeroAzurePrimary)
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = stringResource(R.string.label_department),
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.label_department),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AeroTextMuted
                                )
                                Text(
                                    text = uiState.department,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AeroTextDark,
                                    modifier = Modifier.testTag("department_text")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 관심 분야 (Room DB에 저장된 관심 분야 또는 기본값 "인공지능, 앱 개발")
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.label_interests),
                                style = MaterialTheme.typography.labelMedium,
                                color = AeroTextMuted
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                uiState.interestList.forEachIndexed { index, interest ->
                                    val (chipIcon, chipTint) = when (index % 3) {
                                        0 -> Icons.Rounded.AutoAwesome to AeroAzurePrimary
                                        1 -> Icons.Rounded.PhoneAndroid to AeroLimeEnd
                                        else -> Icons.Rounded.Star to AeroTealSecondary
                                    }
                                    AeroInterestChip(
                                        icon = chipIcon,
                                        label = interest,
                                        tint = chipTint
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. 기존 글로시 젤 버튼 3개 ('인사하기', '나의 꿈', '나의 취미')
                AeroGelButton(
                    text = stringResource(R.string.button_greet),
                    icon = Icons.Rounded.WavingHand,
                    topColor = AeroBrightCyan,
                    bottomColor = AeroDeepBlue,
                    glowColor = AeroAzurePrimary,
                    onClick = { showGreeting = true },
                    modifier = Modifier.testTag("greet_button")
                )

                AeroGelButton(
                    text = stringResource(R.string.button_dream),
                    icon = Icons.Rounded.RocketLaunch,
                    topColor = AeroLimeStart,
                    bottomColor = AeroLimeEnd,
                    glowColor = AeroLimeEnd,
                    onClick = { showDream = true },
                    modifier = Modifier.testTag("dream_button")
                )

                AeroGelButton(
                    text = stringResource(R.string.button_hobby),
                    icon = Icons.Rounded.Palette,
                    topColor = AeroBrightAqua,
                    bottomColor = AeroTealSecondary,
                    glowColor = AeroTealSecondary,
                    onClick = { showHobby = true },
                    modifier = Modifier.testTag("hobby_button")
                )

                // 4. Room DB 연동 버튼 ('프로필 수정', '프로필 삭제')
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AeroGelButton(
                        text = stringResource(R.string.button_edit_profile),
                        icon = Icons.Rounded.Edit,
                        topColor = AeroVioletStart,
                        bottomColor = AeroVioletEnd,
                        glowColor = AeroVioletEnd,
                        onClick = { showEditDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_profile_button")
                    )

                    AeroGelButton(
                        text = stringResource(R.string.button_delete_profile),
                        icon = Icons.Rounded.DeleteOutline,
                        topColor = AeroCoralStart,
                        bottomColor = AeroCoralEnd,
                        glowColor = AeroCoralEnd,
                        onClick = { onDeleteProfile() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("delete_profile_button")
                    )
                }

                // 5. 각 버튼 클릭 시 나타나는 반투명 유리 메시지 카드
                AnimatedVisibility(
                    visible = showGreeting,
                    enter = fadeIn() + slideInVertically { it / 3 }
                ) {
                    AeroMessageCard(
                        icon = Icons.Rounded.Celebration,
                        title = stringResource(R.string.greeting_message),
                        message = stringResource(R.string.greeting_sub_message),
                        accentColor = AeroAzurePrimary,
                        isPrimaryHeadline = true,
                        cardTestTag = "greeting_message_card",
                        textTestTag = "greeting_message"
                    )
                }

                AnimatedVisibility(
                    visible = showDream,
                    enter = fadeIn() + slideInVertically { it / 3 }
                ) {
                    AeroMessageCard(
                        icon = Icons.Rounded.RocketLaunch,
                        title = stringResource(R.string.dream_title),
                        message = uiState.dream,
                        accentColor = AeroLimeEnd,
                        isPrimaryHeadline = false,
                        cardTestTag = "dream_message_card",
                        textTestTag = "dream_message"
                    )
                }

                AnimatedVisibility(
                    visible = showHobby,
                    enter = fadeIn() + slideInVertically { it / 3 }
                ) {
                    AeroMessageCard(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.hobby_title),
                        message = stringResource(R.string.hobby_message),
                        accentColor = AeroTealSecondary,
                        isPrimaryHeadline = false,
                        cardTestTag = "hobby_message_card",
                        textTestTag = "hobby_message"
                    )
                }
            }
        }
    }

    // 6. '프로필 수정' 버튼을 누르면 나타나는 유리 스타일 입력 다이얼로그
    if (showEditDialog) {
        AeroEditProfileDialog(
            initialState = uiState,
            onDismiss = { showEditDialog = false },
            onSave = { name, department, interests, dream ->
                onSaveProfile(name, department, interests, dream)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun AeroEditProfileDialog(
    initialState: ProfileUiState,
    onDismiss: () -> Unit,
    onSave: (name: String, department: String, interests: String, dream: String) -> Unit
) {
    var nameInput by remember(initialState) { mutableStateOf(initialState.name) }
    var departmentInput by remember(initialState) { mutableStateOf(initialState.department) }
    var interestsInput by remember(initialState) { mutableStateOf(initialState.interests) }
    var dreamInput by remember(initialState) { mutableStateOf(initialState.dream) }
    var showValidationError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        AeroGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.edit_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroTextDark
                )
                Text(
                    text = stringResource(R.string.edit_dialog_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = AeroTextMuted
                )

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.85f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.70f),
                    focusedBorderColor = AeroAzurePrimary,
                    unfocusedBorderColor = Color.White,
                    focusedTextColor = AeroTextDark,
                    unfocusedTextColor = AeroTextDark,
                    focusedLabelColor = AeroAzurePrimary,
                    unfocusedLabelColor = AeroTextMuted
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.field_name_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_name_input")
                )

                OutlinedTextField(
                    value = departmentInput,
                    onValueChange = {
                        departmentInput = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.field_department_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_department_input")
                )

                OutlinedTextField(
                    value = interestsInput,
                    onValueChange = {
                        interestsInput = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.field_interests_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_interests_input")
                )

                OutlinedTextField(
                    value = dreamInput,
                    onValueChange = {
                        dreamInput = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.field_dream_label)) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_dream_input")
                )

                if (showValidationError) {
                    Text(
                        text = stringResource(R.string.validation_required_fields),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AeroCoralEnd
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.2.dp, Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onDismiss)
                            .testTag("cancel_edit_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.button_cancel),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AeroTextMuted
                            )
                        }
                    }

                    AeroGelButton(
                        text = stringResource(R.string.button_save),
                        icon = Icons.Rounded.Save,
                        topColor = AeroBrightCyan,
                        bottomColor = AeroDeepBlue,
                        glowColor = AeroAzurePrimary,
                        onClick = {
                            if (
                                nameInput.isBlank() ||
                                departmentInput.isBlank() ||
                                interestsInput.isBlank() ||
                                dreamInput.isBlank()
                            ) {
                                showValidationError = true
                            } else {
                                onSave(nameInput, departmentInput, interestsInput, dreamInput)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_profile_button")
                    )
                }
            }
        }
    }
}

// 밝은 하늘색·아쿠아·라임 그라데이션과 은은한 블러·물방울 버블 배경
@Composable
fun AeroBackgroundDecorations() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AeroSkyTop,
                        AeroSkyMid.copy(alpha = 0.55f),
                        AeroIceWhite,
                        AeroAquaGlow.copy(alpha = 0.45f),
                        AeroLimeGlow.copy(alpha = 0.38f)
                    )
                )
            )
    ) {
        // 뒤쪽 빛망울에만 블러를 적용해 앞쪽 글씨는 또렷하게 유지
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .offset(x = (-60).dp, y = 40.dp)
                    .background(AeroAquaGlow.copy(alpha = 0.55f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 70.dp, y = 140.dp)
                    .background(Color.White.copy(alpha = 0.65f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-50).dp, y = 60.dp)
                    .background(AeroLimeGlow.copy(alpha = 0.45f), CircleShape)
            )
        }

        // 물방울과 비눗방울 같은 투명 버블 장식
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bubbles = listOf(
                Triple(Offset(size.width * 0.16f, size.height * 0.12f), 42.dp.toPx(), 0.42f),
                Triple(Offset(size.width * 0.85f, size.height * 0.10f), 28.dp.toPx(), 0.48f),
                Triple(Offset(size.width * 0.88f, size.height * 0.36f), 54.dp.toPx(), 0.34f),
                Triple(Offset(size.width * 0.10f, size.height * 0.62f), 34.dp.toPx(), 0.38f),
                Triple(Offset(size.width * 0.82f, size.height * 0.80f), 64.dp.toPx(), 0.32f),
                Triple(Offset(size.width * 0.24f, size.height * 0.88f), 24.dp.toPx(), 0.45f)
            )

            bubbles.forEach { (center, radius, alpha) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = alpha),
                            AeroSkyTop.copy(alpha = alpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                        radius = radius * 1.2f
                    ),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.88f),
                    radius = radius * 0.22f,
                    center = Offset(center.x - radius * 0.38f, center.y - radius * 0.38f)
                )
            }
        }
    }
}

// 반투명 유리(글래스) 카드 Composable
@Composable
fun AeroGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = AeroAzurePrimary.copy(alpha = 0.25f),
                spotColor = AeroAzurePrimary.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.86f),
                        Color.White.copy(alpha = 0.66f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.96f),
                        Color.White.copy(alpha = 0.55f)
                    )
                ),
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    )
                )
        )
        content()
    }
}

// 위에서 아래로 빛이 반사되는 광택 젤 버튼
@Composable
fun AeroGelButton(
    text: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    glowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.45f),
                spotColor = glowColor.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor)
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.48f)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.68f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 관심 분야용 반투명 유리 칩
@Composable
fun AeroInterestChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 3.dp,
            shape = RoundedCornerShape(50),
            ambientColor = tint.copy(alpha = 0.25f),
            spotColor = tint.copy(alpha = 0.25f)
        ),
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.78f),
        border = BorderStroke(1.2.dp, Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = AeroTextDark
            )
        }
    }
}

// 버튼을 눌렀을 때 나타나는 유리 메시지 카드
@Composable
fun AeroMessageCard(
    icon: ImageVector,
    title: String,
    message: String,
    accentColor: Color,
    isPrimaryHeadline: Boolean,
    cardTestTag: String,
    textTestTag: String
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.28f),
                spotColor = accentColor.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.84f),
                        accentColor.copy(alpha = 0.16f)
                    )
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.92f), shape)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = if (isPrimaryHeadline) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.labelLarge
                    },
                    fontWeight = FontWeight.Bold,
                    color = if (isPrimaryHeadline) AeroTextDark else accentColor,
                    modifier = if (isPrimaryHeadline) Modifier.testTag(textTestTag) else Modifier
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = if (isPrimaryHeadline) {
                        MaterialTheme.typography.bodyMedium
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = if (isPrimaryHeadline) FontWeight.Medium else FontWeight.Bold,
                    color = if (isPrimaryHeadline) AeroTextMuted else AeroTextDark,
                    modifier = if (!isPrimaryHeadline) Modifier.testTag(textTestTag) else Modifier
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelfIntroScreenPreview() {
    MyApplicationTheme {
        SelfIntroScreen()
    }
}

package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ProfileDatabase
import com.example.data.ProfileRepository
import com.example.ui.ProfileViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: ProfileDatabase
    private lateinit var repository: ProfileRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ProfileDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ProfileRepository(database.profileDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("자기소개", appName)
    }

    @Test
    fun `save edit and delete profile updates UI and Room database`() {
        val viewModel = ProfileViewModel(repository)

        composeTestRule.setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
            MyApplicationTheme {
                SelfIntroScreen(
                    uiState = uiState,
                    onSaveProfile = { name, dept, interests, dream ->
                        viewModel.saveProfile(name, dept, interests, dream)
                    },
                    onDeleteProfile = {
                        viewModel.deleteProfile()
                    }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("강민서").assertIsDisplayed()
        composeTestRule.onNodeWithText("컴퓨터공학과").assertIsDisplayed()

        // 1. 기존 버튼 확인
        composeTestRule.onNodeWithTag("greet_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("반갑습니다!").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dream_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("공기업 전산직을 목표로 하고 있습니다").assertIsDisplayed()

        composeTestRule.onNodeWithTag("hobby_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("저의 취미는 그림 그리기 입니다").assertIsDisplayed()

        // 2. 프로필 수정 및 Room 저장 확인
        composeTestRule.onNodeWithTag("edit_profile_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("edit_name_input").performTextReplacement("김하늘")
        composeTestRule.onNodeWithTag("edit_department_input").performTextReplacement("소프트웨어학과")
        composeTestRule.onNodeWithTag("edit_interests_input").performTextReplacement("백엔드, 클라우드")
        composeTestRule.onNodeWithTag("edit_dream_input").performTextReplacement("클라우드 아키텍트가 되고 싶습니다")
        composeTestRule.onNodeWithTag("save_profile_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("김하늘").assertIsDisplayed()
        composeTestRule.onNodeWithText("소프트웨어학과").assertIsDisplayed()
        composeTestRule.onNodeWithText("백엔드").assertIsDisplayed()
        composeTestRule.onNodeWithText("클라우드").assertIsDisplayed()
        composeTestRule.onNodeWithText("클라우드 아키텍트가 되고 싶습니다").assertIsDisplayed()

        runBlocking {
            val saved = repository.savedProfile.first()
            assertEquals("김하늘", saved?.name)
        }

        // 3. 프로필 삭제 후 기본 화면 초기화 확인
        composeTestRule.onNodeWithTag("delete_profile_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("강민서").assertIsDisplayed()
        composeTestRule.onNodeWithText("컴퓨터공학과").assertIsDisplayed()

        runBlocking {
            val afterDelete = repository.savedProfile.first()
            assertNull(afterDelete)
        }
    }
}

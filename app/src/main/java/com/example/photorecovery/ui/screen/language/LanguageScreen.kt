package com.example.photorecovery.ui.screen.language

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.R
import com.example.photorecovery.ui.component.BaseFilledButon
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.ui.theme.titleColor
import com.example.photorecovery.ui.viewmodel.LanguageViewModel
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper


@Composable
fun LanguageScreen(
    navController: NavController,
    languageViewModel: LanguageViewModel = hiltViewModel()
) {

    var selectedLanguageCode by remember { mutableStateOf("en") }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = bgColor
                )
                .padding(10.dp)
        ) {
            HeaderLanguage(
                modifier = Modifier
                    .fillMaxWidth()
                    .staticStatusBarPadding(),
                selectedLanguageCode = null,
                onSaveLanguage = {
                    languageViewModel.changeLanguage(selectedLanguageCode)
                    navController.navigate(Screen.Onboarding.route)
                },
                first = false,
                onBackClick = {
                    navController.popBackStack()
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                items(languages) { language ->
                    val isSelected = language.code == selectedLanguageCode
                    LanguageItem(
                        language = language,
                        isSelected = isSelected,
                        onClick = {
                            selectedLanguageCode = language.code
                        },
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .padding(horizontal = 10.dp)

                    )
                }
            }
        }
    }
}

@Composable
fun HeaderLanguage(
    modifier: Modifier,
    selectedLanguageCode: String?,
    onSaveLanguage: () -> Unit,
    first: Boolean = false,
    onBackClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        if(first){
            Image(
                painter = painterResource(id = R.drawable.back),
                contentDescription = "logo",
                modifier = Modifier
                    .size(16.dp)
                    .clickable{
                        onBackClick?.invoke()
                    }
                    .align(Alignment.CenterStart)
            )
        }


        Text(
            text = stringResource(R.string.select_language),
            color = Color.White,
            fontFamily = fontInterBoldHelper(),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Center)
        )

        BaseFilledButon(
            modifier = Modifier
                .align(Alignment.CenterEnd),
            text = R.string.save,
            radius = 1000,
            onClick = {
                onSaveLanguage()
            },
            textColor = titleColor,
        )
    }
}



data class Language(
    val flag: Int,
    val country: Int,
    val language: Int,
    val code: String
)

val languages = listOf(
    Language(
        flag = R.drawable.usa,
        country = R.string.united_states,
        language = R.string.english,
        code = "en"
    ),
    Language(
        flag = R.drawable.vietnam,
        country = R.string.vietnam,
        language = R.string.vietnamese,
        code = "vi"
    ),
    Language(
        flag = R.drawable.france,
        country = R.string.france,
        language = R.string.french,
        code = "fr"
    ),
    Language(
        flag = R.drawable.germany,
        country = R.string.germany,
        language = R.string.german,
        code = "de"
    ),
    Language(
        flag = R.drawable.spain,
        country = R.string.spain,
        language = R.string.spanish,
        code = "es"
    ),
    Language(
        flag = R.drawable.italy,
        country = R.string.italy,
        language = R.string.italian,
        code = "it"
    ),
    Language(
        flag = R.drawable.portugal,
        country = R.string.portugal,
        language = R.string.portuguese,
        code = "pt"
    ),
    Language(
        flag = R.drawable.russia,
        country = R.string.russia,
        language = R.string.russian,
        code = "ru"
    ),
    Language(
        flag = R.drawable.japan,
        country = R.string.japan,
        language = R.string.japanese,
        code = "ja"
    ),
    Language(
        flag = R.drawable.korea,
        country = R.string.south_korea,
        language = R.string.korean,
        code = "ko"
    ),
    Language(
        flag = R.drawable.china,
        country = R.string.china,
        language = R.string.chinese,
        code = "zh"
    ),
    Language(
        flag = R.drawable.india,
        country = R.string.india,
        language = R.string.hindi,
        code = "hi"
    ),
    Language(
        flag = R.drawable.world,
        country = R.string.thailand,
        language = R.string.thai,
        code = "th"
    ),
    Language(
        flag = R.drawable.indonesia,
        country = R.string.indonesia,
        language = R.string.indonesian,
        code = "in"
    ),
    Language(
        flag = R.drawable.turkey,
        country = R.string.turkey,
        language = R.string.turkish,
        code = "tr"
    ),
    Language(
        flag = R.drawable.saudi,
        country = R.string.saudi_arabia,
        language = R.string.arabic,
        code = "ar"
    ),
    Language(
        flag = R.drawable.croatia,
        country = R.string.croatia,
        language = R.string.croatian,
        code = "hr"
    )
)
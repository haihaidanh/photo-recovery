package com.example.photorecovery.ui.screen.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.R
import com.example.photorecovery.ui.component.Header
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper

@Composable
fun SettingScreen(
    navController: NavController,
){

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = bgColor
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        ) {
            Header(
                modifier = Modifier
                    .fillMaxWidth()
                    .staticStatusBarPadding(),
                title = R.string.setting_title,
                onBackClick = {
                    navController.popBackStack()
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.general),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontInterBoldHelper(),
                    color = Color.White,
                    modifier = Modifier
                        .padding(start = 16.dp, top = 16.dp)
                )

                SettingItem(
                    title = stringResource(R.string.select_language),
                    icon = R.drawable.language_icon,
                    onClick = {
                        navController.navigate(Screen.Language.route)
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.document),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontInterBoldHelper(),
                    color = Color.White,
                    modifier = Modifier
                        .padding(start = 16.dp, top = 16.dp)
                )

                SettingItem(
                    title = stringResource(R.string.term_of_service),
                    icon = R.drawable.document,
                    onClick = {
                        //context.openUrlSafe("https://tvd-global-limited.vercel.app/terms-of-service")
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                SettingItem(
                    title = stringResource(R.string.policy),
                    icon = R.drawable.security,
                    onClick = {
                        //context.openUrlSafe("https://tvd-global-limited.vercel.app/privacy-policy-for-finger-spinner")
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                SettingItem(
                    title = stringResource(R.string.rate),
                    icon = R.drawable.rating,
                    onClick = {
                        //context.openAppRating()
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                SettingItem(
                    title = stringResource(R.string.share_app),
                    icon = R.drawable.share_icon,
                    onClick = {
                        //context.shareApp()
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
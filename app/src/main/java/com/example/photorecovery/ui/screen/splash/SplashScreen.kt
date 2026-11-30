package com.example.photorecovery.ui.screen.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.R
import com.example.photorecovery.data.local.datastore.AppPreferences
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.ui.viewmodel.SplashViewModel
import com.example.photorecovery.utils.AppUtils.fontInterMediumHelper
import com.example.photorecovery.utils.AppUtils.fontInterSemiBoldHelper
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    splashViewModel: SplashViewModel = hiltViewModel()
) {

    val startDestination by splashViewModel.startDestination.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = bgColor
            )
    ){

        Image(
            painter = painterResource(id = R.drawable.splash_effect),
            contentDescription = "logo",
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            LaunchedEffect(Unit) {
                delay(1800)
                navController.navigate(startDestination ?: Screen.Language.route)
            }

            Image(
                painter = painterResource(id = R.drawable.thumbnail),
                contentDescription = "logo",
                modifier = Modifier
                    .size(120.dp)
                    .clip(
                        RoundedCornerShape(16.dp)
                    )
            )

            Text(
                text = stringResource(R.string.app_name),
                color = Color(0xFFDAE2FD),
                fontSize = 24.sp,
                fontFamily = fontInterSemiBoldHelper()
            )

            Text(
                text = stringResource(R.string.splash_desc),
                color = Color(0xFF4EDEA3),
                fontSize = 14.sp,
                fontFamily = fontInterMediumHelper()
            )
        }
    }
}
package com.example.photorecovery.ui.screen.requestpermission

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.room.util.TableInfo
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.R
import com.example.photorecovery.ui.component.BaseFilledButon
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.ui.viewmodel.SplashViewModel
import com.example.photorecovery.utils.AppUtils.fontInterSemiBoldHelper

@Composable
fun RequestPermissionScreen(
    navController: NavController,
    splashViewModel: SplashViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            splashViewModel.setFirstLaunchCompleted()
            navController.navigate(Screen.Home.route)
        } else Toast.makeText(
            context,
            R.string.request_permision_content,
            Toast.LENGTH_SHORT
        )
            .show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = bgColor
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.permission_request_image),
            contentDescription = "logo",
            modifier = Modifier
                .fillMaxWidth()
                .staticStatusBarPadding()
        )

        Text(
            text = stringResource(R.string.permission_request_title),
            color = Color(0xFFDAE2FD),
            fontSize = 24.sp,
            fontFamily = fontInterSemiBoldHelper()
        )

        Text(
            text = stringResource(R.string.permission_request_desc),
            color = Color(0xFF4EDEA3),
            fontSize = 14.sp,
            fontFamily = fontInterSemiBoldHelper()
        )

        BaseFilledButon(
            modifier = Modifier
                .fillMaxWidth(),
            text = R.string.request_btn,
            radius = 12,
            onClick = {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            },
            textSize = 24
        )
    }
}
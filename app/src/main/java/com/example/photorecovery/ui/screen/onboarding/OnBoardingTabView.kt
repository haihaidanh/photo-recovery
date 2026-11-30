package com.example.photorecovery.ui.screen.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.photorecovery.utils.AppUtils.fontInterMediumHelper
import com.example.photorecovery.utils.AppUtils.fontInterSemiBoldHelper

@Composable
fun OnBoardingTabView(
    image: Int,
    modifier: Modifier,
    title: Int,
    desc: Int
){
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = "OnBoarding Image",
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(16.dp)
                )
                .align(Alignment.Center),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier
                .align( Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(id = title),
                color = Color(0xFFDAE2FD),
                fontSize = 24.sp,
                fontFamily = fontInterSemiBoldHelper(),
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(id = desc),
                color = Color(0xFF4EDEA3),
                fontSize = 14.sp,
                fontFamily = fontInterMediumHelper(),
                textAlign = TextAlign.Center
            )
        }
    }
}
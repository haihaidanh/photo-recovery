package com.example.photorecovery.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.photorecovery.R
import com.example.photorecovery.ui.theme.titleColor
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper
import com.example.photorecovery.utils.AppUtils.fontInterMediumHelper

@Composable
fun Header(
    modifier: Modifier,
    title: Int,
    onBackClick: () -> Unit
) {
    Box(
        modifier = modifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.back),
            contentDescription = "logo",
            modifier = Modifier
                .size(16.dp)
                .clickable {
                    onBackClick()
                }
                .align(Alignment.CenterStart)
        )

        Text(
            modifier = Modifier
                .align(Alignment.Center),
            text = stringResource(id = title),
            color = titleColor,
            fontSize = 16.sp,
            fontFamily = fontInterBoldHelper(),
            textAlign = Center
        )

    }
}
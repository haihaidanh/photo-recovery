package com.example.photorecovery.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.photorecovery.R
import com.example.photorecovery.utils.AppUtils.fontInterMediumHelper


@Composable
fun BaseFilledButon(
    modifier: Modifier,
    text: Int,
    radius: Int,
    color: Color = Color(0xFF4EDEA3),
    textColor: Color = Color.White,
    onClick: () -> Unit,
    icon: Int? = null,
    textSize: Int = 14
) {
    Box(
        modifier = modifier
            .clip(
                RoundedCornerShape(radius.dp)
            )
            .clickable {
                onClick()
            }
            .background(
                color = color,
                shape = RoundedCornerShape(radius.dp)
            )
            .padding(vertical = 8.dp, horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon?.let {
                Image(
                    painter = painterResource(R.drawable.khien),
                    contentDescription = "logo",
                    modifier = Modifier
                        .size(18.dp)
                )
            }

            Text(
                text = stringResource(id = text),
                color = textColor,
                fontSize = textSize.sp,
                modifier = Modifier,
                fontFamily = fontInterMediumHelper()
            )
        }
    }
}

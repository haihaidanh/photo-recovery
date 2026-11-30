package com.example.photorecovery.ui.screen.setting


import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.photorecovery.ui.theme.baseColor
import com.example.photorecovery.utils.AppUtils.fontInterSemiBoldHelper

@Composable
fun SettingItem(
    title: String,
    icon: Int,
    onClick: () -> Unit = {},
    modifier: Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = Color(0xFF171F33),
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    color = Color(0xFF222A3D),
                )
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center)
                    .size(18.dp),
                tint = baseColor
            )
        }

        Text(
            text = title,
            color = Color.White,
            fontFamily = fontInterSemiBoldHelper(),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
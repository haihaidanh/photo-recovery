package com.example.photorecovery.ui.screen.language

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.photorecovery.ui.theme.contentColor
import com.example.photorecovery.ui.theme.titleColor
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper

@Composable
fun LanguageItem(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {

    val languageItemBgColor = if (isSelected) Color(0xFF25A475) else Color(0xFF171F33)
    val radioColor = if (isSelected) Color(0xFF4EDEA3) else Color(0xFF2D3449)


    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(languageItemBgColor)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = language.flag,
            contentDescription = stringResource(language.country),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .padding(end = 16.dp)
                .size(35.dp)
                .clip(CircleShape)
                .background(Color.Gray)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(language.country),
                color = titleColor,
                fontSize = 18.sp,
                fontFamily = fontInterBoldHelper(),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(language.language),
                color = contentColor,
                fontFamily = fontInterBoldHelper(),
                fontSize = 14.sp
            )
        }

        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = radioColor,
                unselectedColor = radioColor.copy(alpha = 0.6f)
            )
        )
    }
}
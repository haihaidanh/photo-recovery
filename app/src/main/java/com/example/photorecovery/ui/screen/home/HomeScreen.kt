package com.example.photorecovery.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.photorecovery.R
import com.example.photorecovery.data.model.ScanMode
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.ui.theme.contentColor
import com.example.photorecovery.ui.theme.titleColor
import com.example.photorecovery.ui.viewmodel.HomeViewModel
import com.example.photorecovery.utils.AppUtils.bytesToGB
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper
import com.example.photorecovery.utils.AppUtils.fontInterMediumHelper

@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel
) {

    val storageInfo by homeViewModel.storageInfo.collectAsState()
    val openScan = { mode: ScanMode -> navController.navigate("scan/${mode.name}") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = bgColor
            )
    ) {
        Column(
            modifier = Modifier
                .staticStatusBarPadding()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 24.sp,
                    color = Color(0xFFDAE2FD),
                    fontFamily = fontInterBoldHelper(),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                )

                Image(
                    painter = painterResource(id = R.drawable.setting_icon),
                    contentDescription = "logo",
                    modifier = Modifier
                        .clip(
                            CircleShape
                        )
                        .clickable {
                            navController.navigate("setting")
                        }
                        .size(24.dp)
                        .align(Alignment.CenterEnd)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF171F33),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.device_space),
                        fontSize = 16.sp,
                        color = Color(0xFFBBCABF),
                        fontFamily = fontInterMediumHelper(),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                    )
                    storageInfo?.let {
                        Text(
                            text = stringResource(
                                R.string.device_space_value,
                                bytesToGB(it.used), bytesToGB(it.total)
                            ),
                            fontSize = 16.sp,
                            color = Color(0xFFBBCABF),
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                        )
                    }

                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(
                            color = Color(0xFF86948A),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .background(
                                color = Color(0xFF4EDEA3),
                            )
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(itemList) { item ->
                        SpaceItem(
                            color = item.color,
                            title = item.title,
                            space = item.space.toInt(),
                            modifier = Modifier
                                .weight(1f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically

            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            openScan(ScanMode.IMAGE)
                        }
                        .background(
                            color = Color(0xFF171F33),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.5f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.photo_home_item),
                            contentDescription = "logo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center)

                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.5f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.photos_recovery),
                            fontSize = 14.sp,
                            color = titleColor,
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                        )

                        Text(
                            text = stringResource(R.string.jpg_png),
                            fontSize = 14.sp,
                            color = contentColor,
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFF4EDEA3),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.photos_scan),
                                fontSize = 14.sp,
                                color = Color(0xFF171F33),
                                fontFamily = fontInterMediumHelper(),
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                            )

                            Icon(
                                painter = painterResource(id = R.drawable.forward),
                                contentDescription = "logo",
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(13.dp),
                                tint = Color(0xFF171F33)

                            )
                        }
                    }

                }

                Column(
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)

                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                openScan(ScanMode.VIDEO)
                            }
                            .background(
                                color = Color(0xFF171F33),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)

                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    color = Color(0xFF131B2E),
                                    shape = RoundedCornerShape(12.dp)
                                )

                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.video_icon_home),
                                contentDescription = "logo",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxSize()
                                    .padding(10.dp)

                            )
                        }

                        Text(
                            text = stringResource(R.string.videos_recovery),
                            fontSize = 14.sp,
                            color = titleColor,
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                                .padding(top = 6.dp)
                        )

                        Text(
                            text = stringResource(R.string.mp4_mov),
                            fontSize = 14.sp,
                            color = contentColor,
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                                .padding(top = 6.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFF222A3D),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.videos_scan),
                                fontSize = 12.sp,
                                color = titleColor,
                                fontFamily = fontInterMediumHelper(),
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.forward),
                                contentDescription = "logo",
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(11.dp)

                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                openScan(ScanMode.FILE)
                            }
                            .background(
                                color = Color(0xFF171F33),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)

                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    color = Color(0xFF131B2E),
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.file_icon_home),
                                contentDescription = "logo",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxSize()
                                    .padding(10.dp)

                            )
                        }

                        Text(
                            text = stringResource(R.string.files_recovery),
                            fontSize = 14.sp,
                            color = titleColor,
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                                .padding(top = 6.dp)
                        )

                        Text(
                            text = stringResource(R.string.pdf_docx_xls),
                            fontSize = 14.sp,
                            color = contentColor,
                            fontFamily = fontInterMediumHelper(),
                            modifier = Modifier
                                .padding(top = 6.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFF222A3D),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.files_scan),
                                fontSize = 12.sp,
                                color = titleColor,
                                fontFamily = fontInterMediumHelper(),
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.forward),
                                contentDescription = "logo",
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(11.dp)

                            )
                        }
                    }
                }
            }
        }
    }
}

data class SpaceItemModel(
    val color: Long,
    val title: Int,
    val space: Float
)

val itemList = listOf(
    SpaceItemModel(
        color = 0xFF4EDEA3,
        title = R.string.photos,
        space = 10.0f
    ),
    SpaceItemModel(
        color = 0xFF7BD0FF,
        title = R.string.videos,
        space = 20.0f
    ),
    SpaceItemModel(
        color = 0xFF7BD0FF,
        title = R.string.files,
        space = 30.0f
    ),
    SpaceItemModel(
        color = 0xFF86948A,
        title = R.string.others,
        space = 40.0f
    )
)

@Composable
fun SpaceItem(
    color: Long,
    title: Int,
    space: Int,
    modifier: Modifier
) {
    Box(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically

        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        color = Color(color),
                        shape = CircleShape
                    )
            )

            Text(
                text = stringResource(title),
                fontSize = 14.sp,
                color = Color(0xFFBBCABF),
                fontFamily = fontInterMediumHelper(),
            )
        }

        Text(
            text = stringResource(R.string.item_space_value, space),
            fontSize = 14.sp,
            color = Color(0xFFBBCABF),
            fontFamily = fontInterMediumHelper(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
        )
    }
}
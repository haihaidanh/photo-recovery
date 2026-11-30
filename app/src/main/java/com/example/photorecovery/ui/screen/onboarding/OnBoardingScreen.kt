package com.example.photorecovery.ui.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.R
import com.example.photorecovery.ui.component.BaseFilledButon
import com.example.photorecovery.ui.theme.bgColor
import kotlinx.coroutines.launch

@Composable
fun OnBoardingScreen(
    navController: NavController
) {
    val pagerState = rememberPagerState(
        pageCount = {
            3
        }
    )

    val scope = rememberCoroutineScope()
    var currentPage by remember { mutableStateOf(0) }
    var lastPage by remember { mutableStateOf(0) }
    LaunchedEffect(pagerState.currentPage) {
        lastPage = currentPage
        currentPage = pagerState.currentPage
    }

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
                .staticStatusBarPadding()
                .fillMaxHeight(0.6f)
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
            ) {
                HorizontalPager(
                    modifier = Modifier.fillMaxSize(),
                    state = pagerState
                ) {
                    when (it) {
                        0 -> OnBoardingTabView(
                            image = R.drawable.onboarding_1,
                            modifier = Modifier,
                            title = R.string.onboarding_title_1,
                            desc = R.string.onboarding_desc_1
                        )

                        1 -> OnBoardingTabView(
                            image = R.drawable.onboarding_2,
                            modifier = Modifier,
                            title = R.string.onboarding_title_2,
                            desc = R.string.onboarding_desc_2
                        )

                        2 -> OnBoardingTabView(
                            image = R.drawable.onboarding_3,
                            modifier = Modifier,
                            title = R.string.onboarding_title_3,
                            desc = R.string.onboarding_desc_3
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(count = 3) { index ->
                        if (index != pagerState.currentPage) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        color = Color(0xFF2D3449),
                                        shape = CircleShape
                                    )
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(height = 10.dp, width = 24.dp)
                                    .background(
                                        color = Color(0xFF4EDEA3),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            )
                        }
                    }
                }

                BaseFilledButon(
                    modifier = Modifier
                        .align(Alignment.CenterEnd),
                    text = R.string.next,
                    radius = 1000,
                    onClick = {
                        scope.launch {
                            if (pagerState.currentPage < 2) {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            } else {
                                navController.navigate(Screen.RequestPermission.route)
                            }
                        }
                    }
                )
            }
        }
    }
}

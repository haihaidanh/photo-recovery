package com.example.photorecovery.ui.screen.scan

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.R
import com.example.photorecovery.data.model.ScanMode
import com.example.photorecovery.ui.component.Header
import com.example.photorecovery.ui.component.LottieEffect
import com.example.photorecovery.ui.theme.baseColor
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.ui.theme.titleColor
import com.example.photorecovery.ui.viewmodel.RecoveryViewModel
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper
import kotlinx.coroutines.launch

private const val MIN_SCAN_MS = 6000L

@Composable
fun ScanScreen(
    navController: NavController,
    mode: ScanMode,
    recoveryViewModel: RecoveryViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by recoveryViewModel.state.collectAsState()

    val progress = remember { Animatable(0f) }
    var startTime by remember { mutableLongStateOf(0L) }
    var finishing by remember { mutableStateOf(false) }
    val busy = state.loading || finishing
    var scanning by remember { mutableStateOf(false) }

    val icon = when (mode) {
        ScanMode.IMAGE -> R.drawable.photo_home_item
        ScanMode.VIDEO -> R.drawable.video_icon_home
        ScanMode.FILE -> R.drawable.file_icon_home
    }

    val beginScan = {
        startTime = SystemClock.elapsedRealtime()
        scope.launch {
            progress.snapTo(0f)
            progress.animateTo(0.9f, tween(MIN_SCAN_MS.toInt(), easing = LinearEasing))
        }
        recoveryViewModel.startScan(mode)
    }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    LaunchedEffect(Unit) {
        recoveryViewModel.events.collect { event ->
            when (event) {
                is RecoveryViewModel.Event.ScanFinished -> {
                    finishing = true
                    val remaining = (MIN_SCAN_MS - (SystemClock.elapsedRealtime() - startTime))
                        .coerceAtLeast(0L)
                    // chạy nốt lên 100%, tổng thời gian quét luôn >= 3 giây
                    progress.animateTo(
                        1f,
                        tween(maxOf(remaining, 300L).toInt(), easing = LinearEasing)
                    )
                    navController.navigate(Screen.ResultScan.route) {
                        popUpTo("scan/{mode}") { inclusive = true }
                    }
                }
                is RecoveryViewModel.Event.Message ->
                    Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
                else -> Unit
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) beginScan()
        else Toast.makeText(context, "Cần cấp quyền truy cập bộ nhớ để quét", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = bgColor)
            .padding(horizontal = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Header(
                modifier = Modifier
                    .fillMaxWidth()
                    .staticStatusBarPadding(),
                title = R.string.scan,
                onBackClick = {
                    recoveryViewModel.cancelScan()
                    navController.popBackStack()
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                if (busy) {
                    LottieEffect(
                        file = R.raw.radar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                    )
                }
                Image(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.Center)
                        .graphicsLayer {
                            scaleX = if(scanning) scale else 1f
                            scaleY = if(scanning) scale else 1f
                        }
                )
            }

            if (busy) {
                val percent = (progress.value * 100).toInt()

                Text(
                    text = "${stringResource(R.string.scanning)} $percent%",
                    color = titleColor,
                    fontSize = 14.sp,
                    fontFamily = fontInterBoldHelper()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(baseColor.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .background(baseColor, RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        ScanButton(
            scanning = busy,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            onScanClick = {
                scanning = true
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED
                ) beginScan()
                else permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        )
    }
}


@Composable
fun ScanButton(
    scanning: Boolean,
    modifier: Modifier,
    onScanClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(
                shape = RoundedCornerShape(1000.dp)
            )
            .clickable {
                if (!scanning) onScanClick()
            }
            .background(
                color = if (scanning) baseColor.copy(0.5f) else baseColor,
                shape = RoundedCornerShape(1000.dp)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (!scanning) {
            Image(
                painter = painterResource(R.drawable.search_home_icon),
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(12.dp),
                contentDescription = null
            )
        }

        Text(
            text = stringResource(if (scanning) R.string.scanning else R.string.scan_now),
            color = titleColor,
            fontSize = 14.sp,
            modifier = Modifier
                .padding(vertical = 8.dp),
            fontFamily = fontInterBoldHelper()
        )
    }
}
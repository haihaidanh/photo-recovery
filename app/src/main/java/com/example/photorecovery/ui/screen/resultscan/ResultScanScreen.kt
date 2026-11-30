package com.example.photorecovery.ui.screen.resultscan

import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.animal_ringtone.ui.core.modifier.staticStatusBarPadding
import com.example.photorecovery.R
import com.example.photorecovery.data.model.FileType
import com.example.photorecovery.data.model.ScanMode
import com.example.photorecovery.ui.component.Header
import com.example.photorecovery.ui.theme.bgColor
import com.example.photorecovery.ui.theme.titleColor
import com.example.photorecovery.ui.viewmodel.RecoveryViewModel
import com.example.photorecovery.utils.AppUtils.fontInterBoldHelper
import com.example.photorecovery.utils.AppUtils.fontInterSemiBoldHelper
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ResultScanScreen(
    navController: NavController,
    recoveryViewModel: RecoveryViewModel
) {
    val items by recoveryViewModel.items.collectAsState()
    val state by recoveryViewModel.state.collectAsState()
    val isFileMode = state.mode == ScanMode.FILE

    // Đang có item được chọn => chạm vào sẽ tích/bỏ tích
    val inSelectionMode by remember {
        derivedStateOf { items.any { it is ListItem.Photo && it.selected } }
    }

    Box(Modifier.fillMaxSize().background(bgColor)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            Header(
                modifier = Modifier.fillMaxWidth().staticStatusBarPadding(),
                title = R.string.result_scan_title,
                onBackClick = { navController.popBackStack() }
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = items,
                    key = { it.key },
                    span = { item ->
                        if (item is ListItem.Header || isFileMode) GridItemSpan(maxLineSpan)
                        else GridItemSpan(1)
                    },
                    contentType = { it::class }
                ) { item ->
                    when (item) {
                        is ListItem.Header -> DateHeader(item)
                        is ListItem.Photo -> {
                            val toggle = { recoveryViewModel.toggleSelect(item.file.id) }

                            val onClick: () -> Unit = {
                                when {
                                    inSelectionMode -> toggle()
                                    item.file.type == FileType.VIDEO -> {
                                        val source = item.file.uri?.toString() ?: item.file.path
                                        if (source != null) {
                                            navController.navigate("video_player/${Uri.encode(source)}")
                                        }
                                    }
                                    else -> toggle() // ảnh: giữ hành vi cũ (chạm để chọn)
                                }
                            }
                            val onLongClick: () -> Unit = toggle

                            if (isFileMode) FileRow(item, onClick)
                            else PhotoCell(item, onClick, onLongClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateHeader(h: ListItem.Header) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = h.label,
            color = titleColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f),
            fontFamily = fontInterSemiBoldHelper()
        )
        Text(
            text = h.count.toString(),
            color = titleColor,
            modifier = Modifier
                .alpha(0.6f),
            fontFamily = fontInterSemiBoldHelper()
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoCell(
    item: ListItem.Photo,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val f = item.file
    val context = LocalContext.current
    val request = remember(f.id) {
        ImageRequest.Builder(context)
            .data(f.uri ?: f.path?.let { File(it) })
            .size(300)
            .build()
    }

    val scale by animateFloatAsState(
        targetValue = if (item.selected) 0.85f else 1f,
        label = "selectScale"
    )

    Box(
        Modifier
            .aspectRatio(1f)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            if (f.type == FileType.VIDEO) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .size(20.dp)
                )
            }

            if (item.selected) {
                Box(Modifier.fillMaxSize().background(Color(0x8800A86B)))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyScreen(
    image: Int,
    title: Int,
    description: Int,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
        )

        Text(
            text = stringResource(title)
        )

        Text(
            text = stringResource(description),
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

@Composable
private fun FileRow(item: ListItem.Photo, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (item.selected) Color(0x8800A86B)
                else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.file.name,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontFamily = fontInterSemiBoldHelper(),
            modifier = Modifier.weight(1f)
        )
        if (item.selected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(22.dp)
            )
        }
    }
}
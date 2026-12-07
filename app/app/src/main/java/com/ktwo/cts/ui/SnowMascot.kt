package com.ktwo.cts.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.ktwo.cts.R
import kotlin.math.max

/**
 * 状态卡内的「文字后面」底图。
 *
 * 换成 1280×425 的樱色海报(等比裁剪, 不拉伸)。构图变了, 所以把脸部锚点从旧图的 695 改到 768 ——
 * 否则 targetCenterX 对齐会把画面平移到脸偏出可见区。
 * 底色很淡(暗色 0.16 / 亮色 0.24): 它只是氛围, 不能影响徽章与白字的对比度。
 */
@Composable
fun SnowMascot(modifier: Modifier = Modifier, targetCenterX: Float? = null) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val scale = max(size.width / POSTER_W, size.height / POSTER_H)
    val faceX = FACE_CX * scale - (POSTER_W * scale - size.width) / 2f
    val shift = targetCenterX?.let { it - faceX } ?: 0f
    KinBackdrop(
        resId = R.drawable.kin_banner_sakura,
        alpha = if (com.ktwo.cts.ui.theme.isInDarkTheme()) 0.16f else 0.24f,
        saturation = 1.12f,
        modifier = modifier.onSizeChanged { size = it }.graphicsLayer { translationX = shift },
    )
}

// 海报原始尺寸与脸部锚点(像素)
private const val POSTER_W = 1280f
private const val POSTER_H = 425f
private const val FACE_CX = 768f

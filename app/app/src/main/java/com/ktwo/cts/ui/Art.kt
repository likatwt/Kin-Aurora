// Kin 视觉层 —— 图片的唯一入口。
//
// 原则(用户硬要求): **只允许等比缩放 + 裁剪, 绝不允许拉伸**。
// 所以这里只用 ContentScale.Crop(BitmapShader 等比铺满后裁掉溢出)与 BoxWithConstraints 的比例框,
// 从不给 fillMaxSize + ContentScale.FillBounds(那会把画面拉变形)。
//
// 三种用法定型:
//   · KinHero    —— 页面顶部大图(固定宽高比, 圆角, 可压在标题后面)
//   · KinBackdrop—— 卡片内压在文字后面的淡色背景(饱和度略提, 保证白字可读)
//   · KinAvatar  —— 小尺寸头像/图标位(圆形裁剪)

package com.ktwo.cts.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/** 页面顶部 hero 大图。ratio = 宽/高, 默认 2.6:1(与设计稿横幅同构)。 */
@Composable
fun KinHero(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    ratio: Float = 2.6f,
    alpha: Float = 1f,
    corner: Int = 18,
    scrim: Float = 0.18f,
) {
    Box(modifier.fillMaxWidth().aspectRatio(ratio).clip(RoundedCornerShape(corner.dp))) {
        Image(
            painter = painterResource(resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,     // 等比 + 裁剪(不拉伸)
            alpha = alpha,
            modifier = Modifier.fillMaxSize(),
        )
        // 底部压暗: 让叠在图上的一行标题在任何亮度区域都读得清(纯色遮罩, 不重复解码位图)
        if (scrim > 0f) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = scrim)))
    }
}

/** 卡片内压在「文字后面」的淡色底图。saturation > 1 提色但不改构图。 */
@Composable
fun KinBackdrop(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    alpha: Float = 0.20f,
    saturation: Float = 1.18f,
    desaturate: Float = 0f,
) {
    Image(
        painter = painterResource(resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = alpha,
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply {
            setToSaturation(saturation)
            if (desaturate > 0f) setToSaturation(1f - desaturate)
        }),
        modifier = modifier,
    )
}

/** 小尺寸头像位(圆形裁剪, 等比)。 */
@Composable
fun KinAvatar(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    size: Int = 72,
) {
    Image(
        painter = painterResource(resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        // size 必须真正落到 modifier 上: 早先漏了 .size(size.dp), 图片会撑满父容器(参数形同虚设)。
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape),
    )
}

/** 纯色压暗层(替代上面那个取巧写法, 供 Hero 需要更重遮罩时显式调用)。 */
@Composable
fun Scrim(color: Color = Color.Black, alpha: Float = 0.22f) {
    Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha })
}

package org.bakasu.bakasu.ui.component.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.bakasu.bakasu.ui.theme.ThemeConfig
import org.koin.compose.koinInject

inline fun <T> LazyListScope.lazySegmentColumn(
    items: List<T>,
    title: String? = null,
    noHorizontalPadding: Boolean = false,
    noinline key: ((index: Int, item: T) -> Any)? = null,
    crossinline contentType: (index: Int, item: T) -> Any? = { _, _ -> null },
    itemSpacing: Dp = SegmentedItemSpacing,
    crossinline itemContent: @Composable LazyItemScope.(index: Int, item: T) -> Unit,
) {
    if (title != null) {
        item {
            SegmentedTitle(
                text = title,
                startPadding = if (noHorizontalPadding) 0.dp else 32.dp, // 16.dp + 16.dp
            )
        }
    }

    items(
        count = items.size,
        key = if (key != null) { index: Int -> key(index, items[index]) } else null,
        contentType = { index: Int -> contentType(index, items[index]) },
    ) { index ->
        val item = items[index]
        val themeConfig = koinInject<ThemeConfig>()
        val continuous = themeConfig.isEnableBlurExp

        val isFirst = index == 0
        val isLast = index == items.lastIndex

        val topRadius = if (isFirst) {
            16.dp
        } else if (continuous) {
            0.dp
        } else {
            5.dp
        }
        val bottomRadius = if (isLast) {
            16.dp
        } else if (continuous) {
            0.dp
        } else {
            5.dp
        }

        val shape = RoundedCornerShape(
            topStart = topRadius,
            topEnd = topRadius,
            bottomStart = bottomRadius,
            bottomEnd = bottomRadius,
        )

        val topPadding = if (isFirst || continuous) 0.dp else itemSpacing

        val horizontalPadding = if (noHorizontalPadding) 0.dp else 16.dp

        Box(
            modifier = Modifier
                .padding(top = topPadding)
                .padding(horizontal = horizontalPadding),
        ) {
            CompositionLocalProvider(LocalSegmentedItemShape provides shape) {
                itemContent(index, item)
            }
        }
    }
}

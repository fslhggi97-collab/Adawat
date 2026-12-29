package com.adawat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.adawat.app.ui.theme.LocalMonochrome

/**
 * Summary card with the brand teal gradient, or a pure black & white
 * gradient when the monochrome theme is active. Content should use white text.
 */
@Composable
fun HeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val monochrome = LocalMonochrome.current
    val brush = if (monochrome) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF000000), Color(0xFF222222), Color(0xFF000000))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF0F766E), Color(0xFF115E59), Color(0xFF134E4A))
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(brush)
            .padding(22.dp)
    ) {
        Column(content = content)
    }
}

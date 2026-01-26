package com.seenu.dev.android.vibeplayer.presentation.design_system

import android.R.attr.contentDescription
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.presentation.theme.buttonHover

@Composable
fun VibePlayerNavIconButton(
    onClick: () -> Unit,
    tint: Color = LocalContentColor.current,
    iconRes: Int = R.drawable.ic_arrow_left,
    modifier: Modifier = Modifier
) {
    var consumed by remember { mutableStateOf(false) }
    IconButton(
        enabled = !consumed,
        onClick = {
            consumed = true
            onClick()
        },
        modifier = modifier,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.buttonHover,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = "Back",
            tint = tint
        )
    }
}
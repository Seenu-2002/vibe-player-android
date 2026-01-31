package com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet

import android.R.attr.onClick
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.presentation.design_system.VibePlayerButton
import com.seenu.dev.android.vibeplayer.presentation.design_system.VibePlayerNegativeButton
import com.seenu.dev.android.vibeplayer.presentation.design_system.VibePlayerPrimaryButton
import com.seenu.dev.android.vibeplayer.presentation.theme.VibePlayerTheme

@Preview
@Composable
private fun DeletePlaylistConfirmationBottomSheet_Preview() {
    VibePlayerTheme {
        DeletePlaylistConfirmationBottomSheet(
            playlistName = "Mine ..",
            onDismissRequest = {},
            onDelete = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeletePlaylistConfirmationBottomSheet(
    onDismissRequest: () -> Unit,
    playlistName: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        dragHandle = {},
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(R.string.delete_playlist),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(
                    R.string.delete_playlist_msg,
                    playlistName
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VibePlayerButton(
                    iconRes = null,
                    text = stringResource(R.string.cancel),
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f)
                )
                VibePlayerNegativeButton(
                    text = stringResource(R.string.delete),
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
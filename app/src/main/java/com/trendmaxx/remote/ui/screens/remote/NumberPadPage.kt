package com.trendmaxx.remote.ui.screens.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trendmaxx.remote.R
import com.trendmaxx.remote.domain.model.RemoteKey
import com.trendmaxx.remote.ui.theme.TrendMaxxRemoteTheme

/** Pagina de numeros do controle, equivalente a WCR1 do APK original. */
@Composable
fun NumberPadPage(
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberRows = listOf(
        listOf("1" to RemoteKey.V_KEY_1, "2" to RemoteKey.V_KEY_2, "3" to RemoteKey.V_KEY_3),
        listOf("4" to RemoteKey.V_KEY_4, "5" to RemoteKey.V_KEY_5, "6" to RemoteKey.V_KEY_6),
        listOf("7" to RemoteKey.V_KEY_7, "8" to RemoteKey.V_KEY_8, "9" to RemoteKey.V_KEY_9),
        listOf(
            stringResource(R.string.remote_last) to RemoteKey.V_KEY_RECALL,
            "0" to RemoteKey.V_KEY_0,
            stringResource(R.string.remote_info) to RemoteKey.V_KEY_INFOR,
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RemoteTopRow(enabled = enabled, onKey = onKey, middle = TopMiddle.TvRadio)

        numberRows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (label, key) ->
                    RoundKeyButton(
                        label = label,
                        key = key,
                        enabled = enabled,
                        onKey = onKey,
                        text = label,
                        modifier = Modifier.size(68.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            ColumnControl(
                label = stringResource(R.string.remote_ch),
                upKey = RemoteKey.V_KEY_C_UP,
                downKey = RemoteKey.V_KEY_C_DOWN,
                enabled = enabled,
                onKey = onKey,
            )
            ColumnControl(
                label = stringResource(R.string.remote_pg),
                upKey = RemoteKey.V_KEY_P_UP,
                downKey = RemoteKey.V_KEY_P_DOWN,
                enabled = enabled,
                onKey = onKey,
            )
            ColumnControl(
                label = stringResource(R.string.remote_vol),
                upKey = RemoteKey.V_KEY_V_UP,
                downKey = RemoteKey.V_KEY_V_DOWN,
                enabled = enabled,
                onKey = onKey,
            )
        }
    }
}

@Composable
private fun ColumnControl(
    label: String,
    upKey: RemoteKey,
    downKey: RemoteKey,
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FilledTonalButton(
            onClick = { onKey(upKey) },
            enabled = enabled,
            modifier = Modifier.size(60.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp),
        ) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
        FilledTonalButton(
            onClick = { onKey(downKey) },
            enabled = enabled,
            modifier = Modifier.size(60.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp),
        ) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 720)
@Composable
private fun NumberPadPagePreview() {
    TrendMaxxRemoteTheme {
        androidx.compose.material3.Surface(modifier = Modifier.padding(16.dp)) {
            NumberPadPage(enabled = true, onKey = {})
        }
    }
}

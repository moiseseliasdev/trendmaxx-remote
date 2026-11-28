package com.trendmaxx.remote.ui.screens.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trendmaxx.remote.R
import com.trendmaxx.remote.domain.model.RemoteKey
import com.trendmaxx.remote.ui.theme.TrendMaxxRemoteTheme

/** Pagina PVR/midia do controle, equivalente a WCR3 do APK original. */
@Composable
fun PvrPage(
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RemoteTopRow(enabled = enabled, onKey = onKey, middle = TopMiddle.TvRadio)

        TransportKey(
            label = stringResource(R.string.remote_slow),
            key = RemoteKey.V_KEY_SLOW,
            enabled = enabled,
            onKey = onKey,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TransportKey(
                label = stringResource(R.string.remote_fr),
                key = RemoteKey.V_KEY_FB,
                enabled = enabled,
                onKey = onKey,
            )
            TransportKey(
                label = stringResource(R.string.remote_play),
                key = RemoteKey.V_KEY_PLAY,
                enabled = enabled,
                onKey = onKey,
            )
            TransportKey(
                label = stringResource(R.string.remote_ff),
                key = RemoteKey.V_KEY_FF,
                enabled = enabled,
                onKey = onKey,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TransportKey(
                label = stringResource(R.string.remote_sr),
                key = RemoteKey.V_KEY_BACK_STEP,
                enabled = enabled,
                onKey = onKey,
            )
            TransportKey(
                label = stringResource(R.string.remote_stop),
                key = RemoteKey.V_KEY_STOP,
                enabled = enabled,
                onKey = onKey,
            )
            TransportKey(
                label = stringResource(R.string.remote_sf),
                key = RemoteKey.V_KEY_STEP,
                enabled = enabled,
                onKey = onKey,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillKeyButton(
                label = stringResource(R.string.remote_exit),
                key = RemoteKey.V_KEY_EXIT,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_info),
                key = RemoteKey.V_KEY_INFOR,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_rec),
                key = RemoteKey.V_KEY_RECORD,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillKeyButton(
                label = stringResource(R.string.remote_vol_plus),
                key = RemoteKey.V_KEY_V_UP,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_vol_minus),
                key = RemoteKey.V_KEY_V_DOWN,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TransportKey(
    label: String,
    key: RemoteKey,
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
) {
    RoundKeyButton(
        label = label,
        key = key,
        enabled = enabled,
        onKey = onKey,
        text = label,
        modifier = Modifier.size(64.dp),
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 720)
@Composable
private fun PvrPagePreview() {
    TrendMaxxRemoteTheme {
        androidx.compose.material3.Surface {
            PvrPage(enabled = true, onKey = {})
        }
    }
}

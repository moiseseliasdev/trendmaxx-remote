package com.trendmaxx.remote.ui.screens.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trendmaxx.remote.R
import com.trendmaxx.remote.domain.model.RemoteKey
import com.trendmaxx.remote.ui.icons.AppIcons
import com.trendmaxx.remote.ui.theme.TrendMaxxRemoteTheme
import com.trendmaxx.remote.ui.theme.RemoteBlue
import com.trendmaxx.remote.ui.theme.RemoteGreen
import com.trendmaxx.remote.ui.theme.RemotePowerRed
import com.trendmaxx.remote.ui.theme.RemoteRed
import com.trendmaxx.remote.ui.theme.RemoteYellow

/**
 * Controle principal inspirado no layout do APK original: botoes redondos no topo,
 * faixa de quatro teclas coloridas, D-pad circular e botoes de funcao na base.
 *
 * Os rotulos da faixa colorida sao apenas visuais: as teclas enviadas sao as
 * mesmas do APK original (RED/GREEN/YELLOW/BLUE). Os atalhos semanticos
 * (SUBTITLE/TEXT/SAT/AUDIO) ficam na tela de Ajustes.
 */
@Composable
fun RemoteControlPad(
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier,
    coloredKeys: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RemoteTopRow(enabled = enabled, onKey = onKey, middle = TopMiddle.Vf, modifier = Modifier.padding(horizontal = 20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            ColorKeyButton(
                label = stringResource(R.string.remote_sub_t),
                key = RemoteKey.V_KEY_RED,
                color = RemoteRed,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
                colored = coloredKeys,
                shape = RectangleShape,
            )
            ColorKeyButton(
                label = stringResource(R.string.remote_txt),
                key = RemoteKey.V_KEY_GREEN,
                color = RemoteGreen,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
                colored = coloredKeys,
                shape = RectangleShape,
            )
            ColorKeyButton(
                label = stringResource(R.string.remote_sat),
                key = RemoteKey.V_KEY_YELLOW,
                color = RemoteYellow,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
                colored = coloredKeys,
                shape = RectangleShape,
            )
            ColorKeyButton(
                label = stringResource(R.string.remote_audio),
                key = RemoteKey.V_KEY_BLUE,
                color = RemoteBlue,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
                colored = coloredKeys,
                shape = RectangleShape,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundKeyButton(
                label = stringResource(R.string.remote_menu),
                key = RemoteKey.V_KEY_MENU,
                enabled = enabled,
                onKey = onKey,
                icon = Icons.Filled.Menu,
                modifier = Modifier.size(52.dp),
            )
            RoundKeyButton(
                label = stringResource(R.string.remote_epg),
                key = RemoteKey.V_KEY_EPG,
                enabled = enabled,
                onKey = onKey,
                text = stringResource(R.string.remote_epg),
                modifier = Modifier.size(52.dp),
            )
        }

        Dpad(enabled = enabled, onKey = onKey, modifier = Modifier.fillMaxWidth(0.48f))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundKeyButton(
                label = stringResource(R.string.remote_fav),
                key = RemoteKey.V_KEY_FAV,
                enabled = enabled,
                onKey = onKey,
                icon = Icons.Filled.Star,
                modifier = Modifier.size(52.dp),
            )
            RoundKeyButton(
                label = stringResource(R.string.remote_exit),
                key = RemoteKey.V_KEY_EXIT,
                enabled = enabled,
                onKey = onKey,
                icon = Icons.Filled.Close,
                modifier = Modifier.size(52.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillKeyButton(
                label = stringResource(R.string.remote_usb),
                key = RemoteKey.V_KEY_USBREMOVE,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_smart),
                key = RemoteKey.V_KEY_APPS,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_apps),
                key = RemoteKey.V_KEY_APPS,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillKeyButton(
                label = stringResource(R.string.remote_find),
                key = RemoteKey.V_KEY_FIND,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_zoom),
                key = RemoteKey.V_KEY_ZOOM,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_sleep),
                key = RemoteKey.V_KEY_SLEEP,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
            PillKeyButton(
                label = stringResource(R.string.remote_timer),
                key = RemoteKey.V_KEY_TIMER,
                enabled = enabled,
                onKey = onKey,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

internal enum class TopMiddle { Vf, TvRadio }

/** Linha superior compartilhada pelas tres paginas do controle. */
@Composable
internal fun RemoteTopRow(
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    middle: TopMiddle,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundKeyButton(
            label = stringResource(R.string.remote_power),
            key = RemoteKey.V_KEY_POWER,
            enabled = enabled,
            onKey = onKey,
            icon = AppIcons.PowerSettingsNew,
            containerColor = RemotePowerRed,
        )
        when (middle) {
            TopMiddle.Vf -> RoundKeyButton(
                label = stringResource(R.string.remote_vf),
                key = RemoteKey.V_KEY_VIDEO_FORMAT,
                enabled = enabled,
                onKey = onKey,
                text = stringResource(R.string.remote_vf),
            )
            TopMiddle.TvRadio -> RoundKeyButton(
                label = stringResource(R.string.remote_tv_radio),
                key = RemoteKey.V_KEY_TVRADIO,
                enabled = enabled,
                onKey = onKey,
                icon = AppIcons.Tv,
            )
        }
        RoundKeyButton(
            label = stringResource(R.string.remote_mute),
            key = RemoteKey.V_KEY_MUTE,
            enabled = enabled,
            onKey = onKey,
            icon = AppIcons.VolumeOff,
        )
    }
}

@Composable
private fun Dpad(
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(
            onClick = { onKey(RemoteKey.V_KEY_UP) },
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(48.dp),
        ) {
            Icon(
                Icons.Filled.KeyboardArrowUp,
                contentDescription = stringResource(R.string.remote_up),
                modifier = Modifier.size(30.dp),
            )
        }
        IconButton(
            onClick = { onKey(RemoteKey.V_KEY_DOWN) },
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(48.dp),
        ) {
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(R.string.remote_down),
                modifier = Modifier.size(30.dp),
            )
        }
        IconButton(
            onClick = { onKey(RemoteKey.V_KEY_LEFT) },
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(48.dp),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.remote_left),
                modifier = Modifier.size(30.dp),
            )
        }
        IconButton(
            onClick = { onKey(RemoteKey.V_KEY_RIGHT) },
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(48.dp),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.remote_right),
                modifier = Modifier.size(30.dp),
            )
        }
        FilledTonalButton(
            onClick = { onKey(RemoteKey.V_KEY_ENTER) },
            enabled = enabled,
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(
                text = stringResource(R.string.remote_ok),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun RoundKeyButton(
    label: String,
    key: RemoteKey,
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier.size(64.dp),
    icon: ImageVector? = null,
    text: String? = null,
    containerColor: Color? = null,
) {
    val colors = if (containerColor != null) {
        ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = Color.White,
        )
    } else {
        ButtonDefaults.filledTonalButtonColors()
    }
    FilledTonalButton(
        onClick = { onKey(key) },
        enabled = enabled,
        modifier = modifier,
        shape = CircleShape,
        colors = colors,
        contentPadding = PaddingValues(0.dp),
    ) {
        when {
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp),
            )
            text != null -> Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun ColorKeyButton(
    label: String,
    key: RemoteKey,
    color: Color,
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier,
    colored: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.medium,
) {
    val containerColor = if (colored) color else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (colored) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Button(
        onClick = { onKey(key) },
        enabled = enabled,
        modifier = modifier.height(44.dp),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun PillKeyButton(
    label: String,
    key: RemoteKey,
    enabled: Boolean,
    onKey: (RemoteKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = { onKey(key) },
        enabled = enabled,
        modifier = modifier.height(44.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 720)
@Composable
private fun RemoteControlPadPreview() {
    TrendMaxxRemoteTheme {
        Surface {
            RemoteControlPad(enabled = true, onKey = {})
        }
    }
}

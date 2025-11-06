package br.utfpr.lightsensor.presentation

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun LightSensorScreen(lightRate: Int) {

    val context = LocalContext.current


    //define as variáveis de cor, texto da mensagem e tempo de vibração de acordo com a luminosidade
    val (backgroundColor, statusText, vibrationPattern) = when {
        lightRate in 0..5 -> Triple(
            Color(0xFF000000),
            "Relógio coberto",
            longArrayOf(0, 100))

        lightRate in 6..80 -> Triple(
            Color(0xFF130759),
            "Ambiente escuro",
            longArrayOf(0, 100, 100, 100)
        )

        lightRate in 81..300 -> Triple(
            Color(0xFF4ecf80),
            "Luminosidade normal",
            longArrayOf(0, 100, 100, 100, 100, 100)
        )

        lightRate in 301..1000 -> Triple(
            Color(0xFFf7a145),
            "Alta luminosidade",
            longArrayOf(0, 300)
        )

        else -> Triple(Color(0xFFf71111), "Sol forte", longArrayOf(0, 300, 150, 300))
    }


    val animateColor by animateColorAsState(targetValue = backgroundColor, label = "bgColor")

    //pega o último nível de luminosidade
    var lastLevel by remember { mutableStateOf(-1) }

    val currentLevel = when {
        lightRate in 0..5 -> 0
        lightRate in 6..50 -> 1
        lightRate in 51..300 -> 2
        lightRate in 301..1000 -> 3
        else -> 4
    }

    //realiza a vibração de acordo com o nível
    LaunchedEffect(currentLevel) {
        if (currentLevel != lastLevel) {
            vibratePattern(context, vibrationPattern)
            lastLevel = currentLevel
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(animateColor),
        color = animateColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Luminosidade",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "$lightRate lux",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }

}

fun vibratePattern(context: Context, pattern: LongArray) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(pattern, -1)
    }

    //mostra no Logcat quando a vibração é executada
    android.util.Log.d("LightSensor", "Vibração executada com padrão: ${pattern.joinToString()}")
}
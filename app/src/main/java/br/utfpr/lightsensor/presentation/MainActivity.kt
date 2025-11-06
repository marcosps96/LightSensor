/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package br.utfpr.lightsensor.presentation

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.wear.compose.material.MaterialTheme

/*
Este projeto tem a proposta de ser um app para monitorar as condições de luminosidade de determinado ambiente,
informando ao usuário os níveis de iluminação, com alertas de cor e de vibração.
Pode ser interessante para pessoas idosas e deficientes visuais.
 */

class MainActivity : ComponentActivity() {

    private lateinit var sensorManager: SensorManager;

    private var sensor: Sensor? = null;

    private var sensorListener: SensorEventListener? = null;

    private val lightRateViewModel = LightRateViewModel();

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        if (ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED
        ){
            ActivityCompat.requestPermissions(this,
                arrayOf(android.Manifest.permission.BODY_SENSORS), 1)
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)


        setContent {
            val lightRateState by remember { lightRateViewModel.light }

            LaunchedEffect(Unit) {
                val listener = object : SensorEventListener {

                    override fun onSensorChanged(event: SensorEvent?) {
                        event?.values?.firstOrNull()
                            ?.let { value -> lightRateViewModel.updateLighting(value) }
                    }

                    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {}
                }
                sensorListener = listener

                sensor?.let {
                    sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
                }
            }
            DisposableEffect(Unit) {
                onDispose {
                    sensorListener?.let {
                        sensorManager.unregisterListener(it)
                    }
                }
            }

            MaterialTheme {
                LightSensorScreen(lightRate = lightRateState)
            }
        }
    }
}





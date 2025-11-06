package br.utfpr.lightsensor.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class LightRateViewModel : ViewModel(){

    private val lightViewModel = mutableStateOf(0)

    val light: State<Int> get() = lightViewModel;

    private var lastUpdateLighting = 0L

    fun updateLighting(newValueLighting: Float){

        val now = System.currentTimeMillis()

        if (now - lastUpdateLighting > 4000){
            lightViewModel.value = newValueLighting.toInt()
            lastUpdateLighting = now
        }

    }
}
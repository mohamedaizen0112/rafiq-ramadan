package com.rafiq.ramadan

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object Qibla {
    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262

    /** اتجاه القبلة بالدرجات من الشمال الحقيقي. */
    fun bearing(lat: Double, lng: Double): Double {
        val dLng = Math.toRadians(KAABA_LNG - lng)
        val lat1 = Math.toRadians(lat)
        val lat2 = Math.toRadians(KAABA_LAT)
        val y = sin(dLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
        var b = Math.toDegrees(atan2(y, x))
        if (b < 0) b += 360.0
        return b
    }
}

/** زاوية دوران الجهاز عن الشمال، أو null لو مفيش حساس. */
@Composable
fun rememberAzimuth(): Float? {
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf<Float?>(null) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var listener: SensorEventListener? = null

        if (manager != null && sensor != null) {
            listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    try {
                        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                            val rotation = FloatArray(9)
                            SensorManager.getRotationMatrixFromVector(rotation, event.values)
                            val orientation = FloatArray(3)
                            SensorManager.getOrientation(rotation, orientation)
                            var deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            if (deg < 0) deg += 360f
                            azimuth = deg
                        }
                    } catch (e: Exception) {
                        // تجاهل
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            listener?.let { manager?.unregisterListener(it) }
        }
    }

    return azimuth
}

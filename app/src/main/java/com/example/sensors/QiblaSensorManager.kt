package com.example.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs
import kotlin.math.sqrt

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val magneticFieldMicroTesla: Float = 0f,
    val hasAccelerometer: Boolean = false,
    val hasMagnetometer: Boolean = false,
    val isSensorAvailable: Boolean = true,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
)

class QiblaSensorManager(private val context: Context) {

    fun observeHeading(latitude: Double, longitude: Double): Flow<CompassReading> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val hasAccel = accelSensor != null
        val hasMagnet = magnetSensor != null
        val useAccelMagnetFusion = hasAccel && hasMagnet

        if (!useAccelMagnetFusion && rotationSensor == null) {
            trySend(
                CompassReading(
                    azimuthDegrees = 0f,
                    hasAccelerometer = hasAccel,
                    hasMagnetometer = hasMagnet,
                    isSensorAvailable = false
                )
            )
            awaitClose { }
            return@callbackFlow
        }

        val declination = try {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } catch (_: Throwable) {
            0f
        }

        val rotationMatrix = FloatArray(9)
        val inclinationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravityData = false
        var hasGeomagneticData = false
        var smoothedAzimuth = 0f
        var initialized = false
        var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        var latestMicroTesla = 0f

        fun emitOrientation(
            magneticAzimuthDeg: Float,
            pitchRad: Float,
            rollRad: Float
        ) {
            val trueAzimuth = ((magneticAzimuthDeg + declination) + 360f) % 360f
            if (!initialized) {
                smoothedAzimuth = trueAzimuth
                initialized = true
            } else {
                var delta = trueAzimuth - smoothedAzimuth
                if (delta > 180f) delta -= 360f
                if (delta < -180f) delta += 360f
                if (abs(delta) > 0.2f) {
                    smoothedAzimuth = (smoothedAzimuth + 0.16f * delta + 360f) % 360f
                }
            }
            trySend(
                CompassReading(
                    azimuthDegrees = smoothedAzimuth,
                    pitchDegrees = Math.toDegrees(pitchRad.toDouble()).toFloat(),
                    rollDegrees = Math.toDegrees(rollRad.toDouble()).toFloat(),
                    magneticFieldMicroTesla = latestMicroTesla,
                    hasAccelerometer = hasAccel,
                    hasMagnetometer = hasMagnet,
                    isSensorAvailable = true,
                    accuracy = currentAccuracy
                )
            )
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        val alpha = 0.25f
                        if (!hasGravityData) {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravityData = true
                        } else {
                            for (i in 0..2) {
                                gravity[i] = gravity[i] + alpha * (event.values[i] - gravity[i])
                            }
                        }
                        if (hasGeomagneticData &&
                            SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)
                        ) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            emitOrientation((deg + 360f) % 360f, orientation[1], orientation[2])
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val alpha = 0.25f
                        if (!hasGeomagneticData) {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasGeomagneticData = true
                        } else {
                            for (i in 0..2) {
                                geomagnetic[i] = geomagnetic[i] + alpha * (event.values[i] - geomagnetic[i])
                            }
                        }
                        latestMicroTesla = sqrt(
                            geomagnetic[0] * geomagnetic[0] +
                                geomagnetic[1] * geomagnetic[1] +
                                geomagnetic[2] * geomagnetic[2]
                        )
                        if (hasGravityData &&
                            SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)
                        ) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            emitOrientation((deg + 360f) % 360f, orientation[1], orientation[2])
                        }
                    }

                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        emitOrientation((deg + 360f) % 360f, orientation[1], orientation[2])
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || !useAccelMagnetFusion) {
                    currentAccuracy = accuracy
                }
            }
        }

        if (useAccelMagnetFusion) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}

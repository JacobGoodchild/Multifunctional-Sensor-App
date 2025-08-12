package com.example.mynewapplication

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.speech.tts.TextToSpeech
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.util.Locale
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import kotlinx.coroutines.delay
import androidx.compose.ui.geometry.Size
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope

//______________________________________________________________________________________________________________
//____Variable Declarations________________________________________________________________________________________________

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var pressureSensor: Sensor? = null
    private val orientationAngles = mutableStateOf("Pitch: 0.00, Roll: 0.00, Yaw: 0.00")
    private var proximitySensor: Sensor? = null
    private val proximityReading = mutableStateOf("Waiting...")
    private val lightHistory = mutableStateListOf<Float>()
    private val altitudeHistory = mutableStateListOf<Float>()
    private val pitchHistory = mutableStateListOf<Float>()
    private val rollHistory = mutableStateListOf<Float>()
    private val yawHistory = mutableStateListOf<Float>()
    private val batteryLevel = mutableStateOf(0)
    private val chargingStatus = mutableStateOf("Unknown")
    private var isSpeaking = mutableStateOf(false)
    private val velocityVec = FloatArray(3)
    private val displacementVec = FloatArray(3)
    private val azimuthDegrees = mutableStateOf(0f)
    private val stepCadence = mutableStateOf("Cadence: -- steps/min")
    private val stepTimestamps = mutableStateListOf<Long>()
    private val avgStrideLength = mutableStateOf("Stride: -- m")
    private val caloriesBurned = mutableStateOf("Calories: -- kcal")
    private val stableOrientation = FloatArray(3)
    private val motionType = mutableStateOf("Motion: --")
    private val linearMagForUI = mutableStateOf(0f)
    private val dotTrail = mutableStateListOf<Float>()
    private val coachModeOn = mutableStateOf(false)
    private var lastMovementChangeTime = System.currentTimeMillis()
    private var previousState = ""
    private var lastCoachMessage = ""
    private val speedHistory = mutableStateListOf<Float>()
    private val cadenceData = mutableStateListOf<Float>()
    private val passwordStatus = mutableStateOf("Locked")
    private val passwordSequence = listOf("shake", "pause", "shake", "pause", "shake")
    private val detectedSequence = mutableListOf<String>()
    private var lastEventTime = 0L
    private var isShakeActive = false
    private val shakeHighThreshold = 5.0  // shake threshold
    private val shakeResetThreshold = 1.2 // shake minimum
    private val pauseThreshold = 0.5        // below this is considered "still"
    private val pauseMinDuration = 3000L
    private val minShakeInterval = 1000L // ms between shakes
    private var lastActionTime = 0L     // track last shake/pause timestamp
    private var failedAttempts = 0
    private val lockoutDuration = 10000L     // 10-second lockout
    private var lockoutStartTime = 0L
    private var eventTimestamps = mutableListOf<Long>()  // track timestamps of shakes/pauses
    private val stepGoal = 1000  // step goal
    private var lastStepMilestone = 0
    private val stepMilestones = listOf(50, 100, 250, 500, 1000, 2000, 3000, 4000, 5000)
    private val movementGoalMinutes = 20
    private val accelData = mutableStateOf("Waiting...")
    private val gyroData = mutableStateOf("Waiting...")
    private val magnetData = mutableStateOf("Waiting...")
    private val isCollecting = mutableStateOf(false)
    private val elapsedTimeMillis = mutableStateOf(0L)
    private val displacementText = mutableStateOf("Distance: 0.00 m")
    private val accelHistoryX = mutableStateListOf<Float>()
    private val accelHistoryY = mutableStateListOf<Float>()
    private val accelHistoryZ = mutableStateListOf<Float>()
    private val gyroXHistory = mutableStateListOf<Float>()
    private val gyroYHistory = mutableStateListOf<Float>()
    private val gyroZHistory = mutableStateListOf<Float>()
    private val magnetXHistory = mutableStateListOf<Float>()
    private val magnetYHistory = mutableStateListOf<Float>()
    private val magnetZHistory = mutableStateListOf<Float>()
    private val maxGraphPoints = 100
    private var displacement = 0.0
    private var timerRunning = false
    private var handler: Handler? = null
    private var runnable: Runnable? = null
    private var lastSpeedTimestamp = 0L
    private var lastStepTime = 0L
    private var lightSensor: Sensor? = null
    private val lightLevel = mutableStateOf("Waiting...") // Light data
    private var tts: TextToSpeech? = null
    private val activeMinutesToday = mutableStateOf("Active Time: 0 min")
    private var activeStartTime: Long? = null
    private var totalActiveMillis = 0L
    private var nextCoachPromptTime = 0L  // in ms
    private var lastGoalMessageTime = 0L
    private var currentLanguage = Locale.UK
    private val accelMagnitude = mutableStateOf("Waiting...")
    private val movementState = mutableStateOf("Unknown")
    private val compassDirection = mutableStateOf("Waiting...")
    private val stepCount = mutableStateOf(0)
    private val speedEstimate = mutableStateOf("Speed: 0.00 m/s")
    private val altitudeText = mutableStateOf("Waiting...")
    private val gravity = FloatArray(3)
    private val linearAcceleration = FloatArray(3)
    private var accelValues: FloatArray? = null
    private var magnetValues: FloatArray? = null
    private val impulseStatus = mutableStateOf("None")
    private var lastLinearMag = 0.0
    private val impulseThreshold = 2.5  // Sensitivity
    private val visualPitch = mutableStateOf(0f)
    private val visualRoll = mutableStateOf(0f)
    private val visualYaw = mutableStateOf(0f)
    private val motionCategories = listOf("Low", "Moderate", "High", "Extreme")
    private val laps = mutableStateListOf<String>()
    val isDarkMode = mutableStateOf(false)
    private var allTimeSteps by mutableIntStateOf(0)
    private var allTimeActiveMillis by mutableStateOf(0L)
    private var allTimeCalories by mutableStateOf(0.0)
    private var allTimeDistance = 0f  // in meters
    private var allTimeAverageSpeed = 0f // in m/s
    var allTimeAltitudeSum = 0.0
    var allTimeAltitudeCount = 0
    private var allTimeSpeedSum = 0.0
    private var allTimeSpeedCount = 0
    private val gravityPitch = mutableStateOf(0f)
    private val gravityRoll = mutableStateOf(0f)
    private val gravityMagnitude = mutableStateOf(0f)
    private val weeklySteps = mutableMapOf(
        "Mon" to 0,
        "Tue" to 0,
        "Wed" to 0,
        "Thu" to 0,
        "Fri" to 0,
        "Sat" to 0,
        "Sun" to 0
    )



    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent != null) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                batteryLevel.value = level
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                chargingStatus.value = when (status) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                    BatteryManager.BATTERY_STATUS_FULL -> "Fully Charged"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                    else -> "Unknown"
                }
            }
        }
    }



    private fun speak(text: String) {
        if (tts?.isSpeaking == true) {
            tts?.stop()
            isSpeaking.value = false
        } else {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            isSpeaking.value = true
        }
    }



    private fun saveSensorDataToFile() {
        val filename = "sensor_data_${System.currentTimeMillis()}.csv"
        val file = File(getExternalFilesDir(null), filename)

        val output = OutputStreamWriter(FileOutputStream(file))
        output.write("Time(ms),AccelX,AccelY,AccelZ,GyroX,GyroY,GyroZ,Speed(m/s)\n")

        val dataSize = listOf(
            accelHistoryX.size,
            accelHistoryY.size,
            accelHistoryZ.size,
            gyroXHistory.size,
            gyroYHistory.size,
            gyroZHistory.size,
            speedHistory.size
        ).minOrNull() ?: 0

        for (i in 0 until dataSize) {
            val timestamp = System.currentTimeMillis()
            val line = "%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f\n".format(
                timestamp,
                accelHistoryX.getOrNull(i) ?: 0f,
                accelHistoryY.getOrNull(i) ?: 0f,
                accelHistoryZ.getOrNull(i) ?: 0f,
                gyroXHistory.getOrNull(i) ?: 0f,
                gyroYHistory.getOrNull(i) ?: 0f,
                gyroZHistory.getOrNull(i) ?: 0f,
                speedHistory.getOrNull(i) ?: 0f
            )
            output.write(line)
        }

        output.flush()
        output.close()



    }



    private fun playCoachStartupMessage() {
        if (tts?.isSpeaking == true) return  // Don't interrupt current speech
        val quote = coachStartupQuotes.random()
        speak(quote)
    }



    private fun loadAllTimeStats(context: Context): Int {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        return prefs.getInt("all_time_steps", 0)
    }
    private fun saveAllTimeStats(context: Context, totalSteps: Int) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        prefs.edit().putInt("all_time_steps", totalSteps).apply()
    }
    private fun saveAllTimeActiveMillis(context: Context, activeMillis: Long) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        prefs.edit().putLong("all_time_active", activeMillis).apply()
    }

    private fun loadAllTimeActiveMillis(context: Context): Long {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        return prefs.getLong("all_time_active", 0L)
    }
    private fun saveAllTimeCalories(context: Context, calories: Double) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        prefs.edit().putFloat("all_time_calories", calories.toFloat()).apply()
    }

    private fun loadAllTimeCalories(context: Context): Double {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        return prefs.getFloat("all_time_calories", 0f).toDouble()
    }
    // Save altitude data
    private fun saveAllTimeAltitude(context: Context) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        prefs.edit()
            .putFloat("all_time_altitude_sum", allTimeAltitudeSum.toFloat())  // ✅ Convert Double -> Float
            .putInt("all_time_altitude_count", allTimeAltitudeCount)
            .apply()
    }

    // Load altitude data
    private fun loadAllTimeAltitude(context: Context) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        allTimeAltitudeSum = prefs.getFloat("all_time_altitude_sum", 0f).toDouble() // ✅ Float -> Double
        allTimeAltitudeCount = prefs.getInt("all_time_altitude_count", 0)
    }
    // Save speed data
    private fun saveAllTimeSpeed(context: Context) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        prefs.edit()
            .putFloat("all_time_speed_sum", allTimeSpeedSum.toFloat())  // ✅ Double -> Float
            .putInt("all_time_speed_count", allTimeSpeedCount)
            .apply()
    }

    // Load speed data
    private fun loadAllTimeSpeed(context: Context) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        allTimeSpeedSum = prefs.getFloat("all_time_speed_sum", 0f).toDouble()  // ✅ Float -> Double
        allTimeSpeedCount = prefs.getInt("all_time_speed_count", 0)
    }


    private fun saveWeeklySteps(context: Context) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        weeklySteps.forEach { (day, steps) ->
            editor.putInt("weekly_steps_$day", steps)
        }
        editor.apply()
    }

    private fun loadWeeklySteps(context: Context) {
        val prefs = context.getSharedPreferences("all_time_data", Context.MODE_PRIVATE)
        weeklySteps.keys.forEach { day ->
            weeklySteps[day] = prefs.getInt("weekly_steps_$day", 0)
        }
    }







    private val coachStartupQuotes = listOf(
        "Every step counts. Let's get started!",
        "Today is a great day to move! Let's go!",
        "Small efforts add up. You've got this!",
        "Movement is progress. Let's go!",
        "Stay active, stay strong."
    )
    private val coachMessagesStill = listOf(
        "Let's stretch a bit.",
        "A little movement helps.",
        "Sitting too long isn't great!",
        "Time to get up?"
    )
    private val coachMessagesStillZh = listOf(
        "让我们伸展一下。",
        "活动活动身体吧。",
        "久坐可不好哦！",
        "该起来走走了吗？"
    )
    private val coachMessagesMoving = listOf(
        "Nice pace!",
        "Keep going!",
        "You're doing great!",
        "Stay strong!"
    )
    private val coachMessagesMovingZh = listOf(
        "节奏不错！",
        "继续加油！",
        "你做得很好！",
        "保持坚强！"
    )



    private fun getGoalProgressMessage(activeMinutes: Int, goalMinutes: Int): String {
        return if (currentLanguage.language == "zh") {
            if (activeMinutes >= goalMinutes) {
                val over = activeMinutes - goalMinutes
                "你今天已经比目标多活动了 $over 分钟。继续保持！"
            } else {
                "你今天已经活动了 $activeMinutes 分钟。目标是 $goalMinutes 分钟哦。"
            }
        } else {
            if (activeMinutes >= goalMinutes) {
                val over = activeMinutes - goalMinutes
                "You've been active for $over more minute${if (over != 1) "s" else ""} than your goal today. Keep going!"
            } else {
                "You've been active for $activeMinutes minute${if (activeMinutes != 1) "s" else ""} today. Let's aim for $goalMinutes."
            }
        }
    }


//_______________________________________________________________________________________________________________________________________________
//____onCreate____________________________________________________________________________________________


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = currentLanguage
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, filter)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        allTimeSteps = loadAllTimeStats(this)
        allTimeActiveMillis = loadAllTimeActiveMillis(this)
        allTimeCalories = loadAllTimeCalories(this)
        loadAllTimeAltitude(this)
        loadAllTimeSpeed(this)
        loadWeeklySteps(this)



//___________________________________________________________________________________________________________
//____setContent (the UI)_______________________________________________________________________________________________


        setContent {
            val laps = remember { mutableStateListOf<String>() }
            val colorScheme = if (isDarkMode.value) darkColorScheme() else lightColorScheme()
            val calories = stepCount.value * 0.04
            caloriesBurned.value = "Calories: %.2f kcal".format(calories)

            var currentPage by remember { mutableStateOf(0) } // Start on MainControlsPage
            val swipeThreshold = 120f
            var dragOffset by remember { mutableStateOf(0f) }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { dragOffset = 0f },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffset += dragAmount
                                    },
                                    onDragEnd = {
                                        if (dragOffset > swipeThreshold && currentPage > 0) {
                                            currentPage -= 1 // Swipe right
                                        } else if (dragOffset < -swipeThreshold && currentPage < 2) {
                                            currentPage += 1 // Swipe left
                                        }
                                        dragOffset = 0f
                                    }
                                )
                            }
                    ) {
                        AnimatedContent(
                            targetState = currentPage,
                            transitionSpec = {
                                if (targetState > initialState) {
                                    slideInHorizontally(
                                        initialOffsetX = { it },
                                        animationSpec = tween(300, easing = EaseInOut)
                                    ) togetherWith slideOutHorizontally(
                                        targetOffsetX = { -it },
                                        animationSpec = tween(300, easing = EaseInOut)
                                    )
                                } else {
                                    slideInHorizontally(
                                        initialOffsetX = { -it },
                                        animationSpec = tween(300, easing = EaseInOut)
                                    ) togetherWith slideOutHorizontally(
                                        targetOffsetX = { it },
                                        animationSpec = tween(300, easing = EaseInOut)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (page) {
                                0 -> MainControlsPage()
                                1 -> SensorsPage()
                                2 -> StatsPage(currentPage)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(3) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (index == currentPage) 14.dp else 10.dp)
                                        .padding(4.dp)
                                        .background(
                                            if (index == currentPage) Color.Blue else Color.Gray,
                                            shape = MaterialTheme.shapes.small
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

//____Stopwatch Start/Stop functions__________________________________________________________________________________________________________

    private fun startStopwatch() {
        if (timerRunning) return
        timerRunning = true
        handler = Handler(Looper.getMainLooper())
        runnable = object : Runnable {
            override fun run() {
                elapsedTimeMillis.value += 10
                handler?.postDelayed(this, 10)
            }
        }
        handler?.post(runnable!!)
    }

    private fun stopStopwatch() {
        timerRunning = false
        handler?.removeCallbacks(runnable!!)
    }

    private fun startSensors() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        pressureSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) // Register light sensor
        }
        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

    }

    private fun stopSensors() {
        sensorManager.unregisterListener(this)
    }

//______________________________________________________________________________________________________________
//____onSensorChanged__________________________________________________________________________________________________________

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

//______________________________________________________________________________________________________________
//____Light Sensor__________________________________________________________________________________________________________

        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> {
                val lightValue = event.values[0]

                lightLevel.value = if (currentLanguage == Locale.UK) {
                    "Light Level: %.2f lux".format(lightValue)
                } else {
                    "光照等级: %.2f lux".format(lightValue)
                }


                lightHistory.add(lightValue)
                if (lightHistory.size > maxGraphPoints) {
                    lightHistory.removeAt(0)
                }
            }

//______________________________________________________________________________________________________________
//____Accelerometer __________________________________________________________________________________________________________

            Sensor.TYPE_ACCELEROMETER -> {
                accelValues = event.values.clone()
                val currentTime = System.currentTimeMillis()

                val alpha = 0.8f


                gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
                gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
                gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]
                linearAcceleration[0] = event.values[0] - gravity[0]
                linearAcceleration[1] = event.values[1] - gravity[1]
                linearAcceleration[2] = event.values[2] - gravity[2]
                accelHistoryX.add(linearAcceleration[0])
                accelHistoryY.add(linearAcceleration[1])
                accelHistoryZ.add(linearAcceleration[2])
                if (accelHistoryX.size > maxGraphPoints) accelHistoryX.removeAt(0)
                if (accelHistoryY.size > maxGraphPoints) accelHistoryY.removeAt(0)
                if (accelHistoryZ.size > maxGraphPoints) accelHistoryZ.removeAt(0)

//____Orientation__________________________________________________________________________________________________________

                val pitch = Math.toDegrees(stableOrientation[0].toDouble()).toFloat()
                val roll = Math.toDegrees(stableOrientation[1].toDouble()).toFloat()
                val yaw = Math.toDegrees(stableOrientation[2].toDouble()).toFloat()
                pitchHistory.add(pitch)
                rollHistory.add(roll)
                yawHistory.add(yaw)
                if (pitchHistory.size > maxGraphPoints) pitchHistory.removeAt(0)
                if (rollHistory.size > maxGraphPoints) rollHistory.removeAt(0)
                if (yawHistory.size > maxGraphPoints) yawHistory.removeAt(0)
                orientationAngles.value = if (currentLanguage == Locale.UK) {
                    "Pitch: %.2f, Roll: %.2f, Yaw: %.2f".format(pitch, roll, yaw)
                } else {
                    "俯仰角: %.2f, 滚转角: %.2f, 方位角: %.2f".format(pitch, roll, yaw)
                }
                visualPitch.value = pitch
                visualRoll.value = roll
                visualYaw.value = yaw

//____Linear Magnitude__________________________________________________________________________________________________________

                val linearMag = sqrt(
                    (linearAcceleration[0] * linearAcceleration[0] +
                            linearAcceleration[1] * linearAcceleration[1] +
                            linearAcceleration[2] * linearAcceleration[2]).toDouble()
                )

//____Password__________________________________________________________________________________________________________

                if (System.currentTimeMillis() - lockoutStartTime < lockoutDuration) {
                    println(
                        if (currentLanguage == Locale.UK) {
                            "Locked out: wait before retrying"
                        } else {
                            "锁定中：请等待再试"
                        }
                    )

                    return
                }

                if (!isShakeActive && linearMag > shakeHighThreshold &&
                    (System.currentTimeMillis() - lastEventTime > minShakeInterval)) {

                    detectedSequence.add("shake")
                    println("Shake detected at ${System.currentTimeMillis()}")
                    lastEventTime = System.currentTimeMillis()
                    isShakeActive = true
                }


                if (isShakeActive && linearMag < shakeResetThreshold) {
                    isShakeActive = false
                }


                if (linearMag < pauseThreshold &&
                    (System.currentTimeMillis() - lastEventTime >= pauseMinDuration) &&
                    (detectedSequence.isEmpty() || detectedSequence.last() != "pause")) {

                    detectedSequence.add("pause")
                    println("Pause detected at ${System.currentTimeMillis()}")
                    lastEventTime = System.currentTimeMillis()
                }

                lastActionTime = System.currentTimeMillis()

                println("Detected sequence: $detectedSequence")
                if (detectedSequence == passwordSequence) {
                    passwordStatus.value = "Unlocked"
                    println("Password matched: Device unlocked!")
                    detectedSequence.clear()
                }
                else if (detectedSequence.size > passwordSequence.size) {
                    detectedSequence.clear()
                    println("Sequence reset: too many steps or incorrect")
                }
                else if (detectedSequence.size >= passwordSequence.size) {
                    failedAttempts++
                    println("Incorrect sequence: failed attempts = $failedAttempts")
                    detectedSequence.clear()
                    eventTimestamps.clear()
                }

//____Motion State__________________________________________________________________________________________________________

                motionType.value = when {
                    linearMag < 0.5 -> if (currentLanguage == Locale.UK) "Motion: Standing" else "运动状态: 站立"
                    impulseStatus.value == "Detected" && linearMag > 15 -> if (currentLanguage == Locale.UK) "Motion: Shaking" else "运动状态: 震动"
                    stepCount.value > 0 && linearMag in 1.0..3.0 -> if (currentLanguage == Locale.UK) "Motion: Walking" else "运动状态: 行走"
                    linearMag > 8 -> if (currentLanguage == Locale.UK) "Motion: Sudden Move" else "运动状态: 突然移动"
                    else -> if (currentLanguage == Locale.UK) "Motion: Moving" else "运动状态: 移动"
                }
                if (movementState.value == "Moving") {

                if (activeStartTime == null) {
                        activeStartTime = System.currentTimeMillis()
                    }
                } else {
                    if (activeStartTime != null) {
                        totalActiveMillis += (System.currentTimeMillis() - activeStartTime!!)
                        allTimeActiveMillis += (System.currentTimeMillis() - activeStartTime!!)
                        saveAllTimeActiveMillis(this, allTimeActiveMillis)
                        activeStartTime = null
                    }
                }

//____Impulse__________________________________________________________________________________________________________

                val impulseDelta = abs(linearMag - lastLinearMag)
                if (impulseDelta > impulseThreshold) {
                    impulseStatus.value = if (currentLanguage == Locale.UK) "Detected" else "已检测到"
                } else {
                    impulseStatus.value = if (currentLanguage == Locale.UK) "None" else "无"
                }

                lastLinearMag = linearMag

//____Acceleration Magnitude__________________________________________________________________________________________________________

                accelData.value = "x: %.2f, y: %.2f, z: %.2f".format(
                    linearAcceleration[0], linearAcceleration[1], linearAcceleration[2]
                )
                accelMagnitude.value = if (currentLanguage == Locale.UK) {
                    "Magnitude: %.2f m/s²".format(linearMag)
                } else {
                    "加速度幅度: %.2f m/s²".format(linearMag)
                }

//____Movement State__________________________________________________________________________________________________________

                movementState.value = if (linearMag > 0.5) {
                    if (currentLanguage == Locale.UK) "Moving" else "移动"
                } else {
                    if (currentLanguage == Locale.UK) "Still" else "静止"
                }

                val state = movementState.value

                if (state != previousState) {
                    lastMovementChangeTime = System.currentTimeMillis()
                    previousState = state
                    lastCoachMessage = ""
                }

//____Coach Mode__________________________________________________________________________________________________________

                if (coachModeOn.value && tts?.isSpeaking != true) {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime >= nextCoachPromptTime) {
                        val activeMinutes = ((totalActiveMillis +
                                if (activeStartTime != null) (currentTime - activeStartTime!!) else 0L) / 60000).toInt()


                        val movement = movementState.value
                        var message: String? = null

                        if (movement == "Still") {
                            message = if (currentLanguage.language == "zh") {
                                coachMessagesStillZh.random()
                            } else {
                                coachMessagesStill.random()
                            }
                        } else if (movement == "Moving") {
                            val base = if (currentLanguage.language == "zh") {
                                coachMessagesMovingZh.random()
                            } else {
                                coachMessagesMoving.random()
                            }
                            if (movementState.value == "Moving") {
                                if (activeStartTime == null) {
                                    activeStartTime = System.currentTimeMillis()
                                }
                            } else {
                                if (activeStartTime != null) {
                                    totalActiveMillis += (System.currentTimeMillis() - activeStartTime!!)
                                    activeStartTime = null
                                }
                            }

                            if (movementState.value == "Moving") {
                                if (activeStartTime == null) {
                                    activeStartTime = System.currentTimeMillis()
                                }
                            } else {
                                if (activeStartTime != null) {
                                    totalActiveMillis += (System.currentTimeMillis() - activeStartTime!!)
                                    activeStartTime = null
                                }
                            }

                            val includeProgress = currentTime - lastGoalMessageTime > 60_000

//____Movement Goal and Coach Prompts__________________________________________________________________________________________________________

                            message = if (includeProgress) {
                                lastGoalMessageTime = currentTime
                                val progress = getGoalProgressMessage(activeMinutes, movementGoalMinutes)
                                "$base $progress"
                            } else {
                                base
                            }
                        }

                        if (message != null) {
                            speak(message)
                            lastCoachMessage = message

                            val nextDelay = (8000..20000).random()
                            nextCoachPromptTime = currentTime + nextDelay
                        }
                    }
                }
                gravityMagnitude.value = linearMag.toFloat()
                gravityPitch.value = pitch
                gravityRoll.value = roll

//____Cadence __________________________________________________________________________________________________________

                val currentStepTime = System.currentTimeMillis()
                if (linearMag > 1.2 && currentStepTime - lastStepTime > 900) {
                    stepCount.value += 1
                    val today = SimpleDateFormat("EEE", Locale.UK).format(Date()) // e.g., "Mon"
                    weeklySteps[today] = (weeklySteps[today] ?: 0) + 1
                    saveWeeklySteps(this)

                    allTimeSteps += 1
                    val caloriesForStep = 0.04 // kcal per step
                    val newCalories = caloriesForStep
                    allTimeCalories += newCalories
                    saveAllTimeCalories(this, allTimeCalories)
                    val distanceMeters = stepCount.value * 0.7f
                    displacementText.value = if (currentLanguage == Locale.UK) {
                        "Distance: %.2f m".format(distanceMeters)
                    } else {
                        "距离: %.2f 米".format(distanceMeters)
                    }
                    allTimeDistance = distanceMeters
                    if (totalActiveMillis > 0) {
                        allTimeAverageSpeed = allTimeDistance / (totalActiveMillis / 1000f)
                    }

                    saveAllTimeStats(this, allTimeSteps)
                    lastStepTime = currentStepTime
                    stepTimestamps.add(currentStepTime)
                    if (stepTimestamps.size > 10) stepTimestamps.removeAt(0)
                    var stride = 0.7f
                    if (stepTimestamps.size >= 2) {
                        val intervals = stepTimestamps.zipWithNext { a, b -> b - a }
                        val avgIntervalMs = intervals.average()
                        if (avgIntervalMs > 0) {
                            val spm = 60000 / avgIntervalMs
                            stepCadence.value = if (currentLanguage == Locale.UK) {
                                "Cadence: %.0f steps/min".format(spm)
                            } else {
                                "步频: %.0f 步/分钟".format(spm)
                            }


                            cadenceData.add(spm.toFloat())
                            if (cadenceData.size > 100) cadenceData.removeAt(0)
                            stride = when {
                                spm < 60 -> 0.6f   // slow walk
                                spm < 90 -> 0.7f   // normal walk
                                spm < 120 -> 0.8f  // jog
                                else -> 1.0f       // running
                            }
                        }
                    }

//____Stride__________________________________________________________________________________________________________

                    avgStrideLength.value = if (currentLanguage == Locale.UK) {
                        "Stride: %.2f m".format(stride)
                    } else {
                        "步幅: %.2f 米".format(stride)
                    }


//____Distance__________________________________________________________________________________________________________

                    displacementText.value = if (currentLanguage == Locale.UK) {
                        "Distance: %.2f m".format(distanceMeters)
                    } else {
                        "距离: %.2f 米".format(distanceMeters)
                    }

                }

//____Dot Trail__________________________________________________________________________________________________________

                linearMagForUI.value = linearMag.toFloat().coerceIn(0f, 20f)
                val offsetFraction = (linearMag.toFloat().coerceIn(0f, 20f)) / 20f
                dotTrail.add(offsetFraction)
                if (dotTrail.size > 10) {
                    dotTrail.removeAt(0)
                }

//____Step Milestones + Coach Prompts__________________________________________________________________________________________________________

                val steps = stepCount.value
                val nextMilestone = stepMilestones.firstOrNull { it > lastStepMilestone && steps >= it }

                if (nextMilestone != null && tts?.isSpeaking != true) {
                    val phrase = if (currentLanguage == Locale("zh", "CN")) {
                        if ((0..1).random() == 0) {
                            "你已经达到了 $nextMilestone 步，继续努力！"
                        } else {
                            "你已经走了 $nextMilestone 步了，干得漂亮！"
                        }
                    } else {
                        if ((0..1).random() == 0) {
                            "$nextMilestone steps reached. Keep pushing!"
                        } else {
                            "You've done $nextMilestone steps already. Great job!"
                        }
                    }

                    speak(phrase)
                    lastStepMilestone = nextMilestone
                    val currentTime = System.currentTimeMillis()
                    nextCoachPromptTime = currentTime + 15_000
                }

//____Velocity__________________________________________________________________________________________________________

                if (lastSpeedTimestamp != 0L) {
                    val dt = (currentTime - lastSpeedTimestamp) / 1000.0f

                    for (i in 0..2) {
                        val acc = linearAcceleration[i]

                        if (abs(acc) > 0.2f) {
                            velocityVec[i] += acc * dt
                            displacementVec[i] += velocityVec[i] * dt
                        } else {
                            velocityVec[i] *= 0.8f
                        }
                    }

//____Distance__________________________________________________________________________________________________________

                    val totalDisplacement = sqrt(
                        displacementVec[0] * displacementVec[0] +
                                displacementVec[1] * displacementVec[1] +
                                displacementVec[2] * displacementVec[2]
                    )

                    displacementText.value = if (currentLanguage == Locale.UK) {
                        "Distance: %.2f m".format(totalDisplacement)
                    } else {
                        "距离: %.2f 米".format(totalDisplacement)
                    }
                }

//____Speed__________________________________________________________________________________________________________

                val speed = sqrt(
                    velocityVec[0]*velocityVec[0] +
                            velocityVec[1]*velocityVec[1] +
                            velocityVec[2]*velocityVec[2]
                )
                speedEstimate.value = if (currentLanguage == Locale.UK) {
                    "Speed: %.2f m/s".format(speed)
                } else {
                    "速度: %.2f 米/秒".format(speed)
                }

                speedHistory.add(speed)
                if (speedHistory.size > maxGraphPoints) {
                    speedHistory.removeAt(0)
                }


                lastSpeedTimestamp = currentTime

                allTimeSpeedSum += speed
                allTimeSpeedCount++
                saveAllTimeSpeed(this)



                updateCompass()
            }

//______________________________________________________________________________________________________________
//____Gyroscope__________________________________________________________________________________________________________

            Sensor.TYPE_GYROSCOPE -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                gyroXHistory.add(x)
                gyroYHistory.add(y)
                gyroZHistory.add(z)

                if (gyroXHistory.size > 100) gyroXHistory.removeAt(0)
                if (gyroYHistory.size > 100) gyroYHistory.removeAt(0)
                if (gyroZHistory.size > 100) gyroZHistory.removeAt(0)

                gyroData.value = "x: %.2f, y: %.2f, z: %.2f".format(x, y, z)
            }

//______________________________________________________________________________________________________________
//____Magnetometer__________________________________________________________________________________________________________

            Sensor.TYPE_MAGNETIC_FIELD -> {
                magnetXHistory.add(event.values[0])
                magnetYHistory.add(event.values[1])
                magnetZHistory.add(event.values[2])
                if (magnetXHistory.size > maxGraphPoints) magnetXHistory.removeAt(0)
                if (magnetYHistory.size > maxGraphPoints) magnetYHistory.removeAt(0)
                if (magnetZHistory.size > maxGraphPoints) magnetZHistory.removeAt(0)
                magnetValues = event.values.clone()

                magnetData.value = "x: %.2f, y: %.2f, z: %.2f µT".format(
                    event.values[0], event.values[1], event.values[2]
                )

                updateCompass()
            }

//______________________________________________________________________________________________________________
//____Altitude__________________________________________________________________________________________________________

            Sensor.TYPE_PRESSURE -> {
                val pressure = event.values[0]
                val altitude = (44330.0 * (1.0 - (pressure / 1013.25).toDouble().pow(1 / 5.255))).toFloat()
                altitudeText.value = if (currentLanguage == Locale.UK) {
                    "Altitude: %.2f meters".format(altitude)
                } else {
                    "海拔: %.2f 米".format(altitude)
                }

                altitudeHistory.add(altitude)
                if (altitudeHistory.size > maxGraphPoints) {
                    altitudeHistory.removeAt(0)
                }
                allTimeAltitudeSum += altitude
                allTimeAltitudeCount++
                saveAllTimeAltitude(this)
            }

//______________________________________________________________________________________________________________
//____Proximity Sensor__________________________________________________________________________________________________________

            Sensor.TYPE_PROXIMITY -> {
                val distance = event.values[0]
                proximityReading.value = if (currentLanguage == Locale.UK) {
                    if (distance < proximitySensor?.maximumRange ?: 0f) {
                        "Near (%.2f cm)".format(distance)
                    } else {
                        "Far (%.2f cm)".format(distance)
                    }
                } else {
                    if (distance < proximitySensor?.maximumRange ?: 0f) {
                        "靠近 (%.2f 厘米)".format(distance)
                    } else {
                        "远离 (%.2f 厘米)".format(distance)
                    }
                }
            }


        }
    }

//______________________________________________________________________________________________________________
//____updateCompass__________________________________________________________________________________________________________

    private fun updateCompass() {
        val accel = accelValues ?: return
        val magnet = magnetValues ?: return

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)

        if (SensorManager.getRotationMatrix(rotationMatrix, null, accel, magnet)) {
            SensorManager.getOrientation(rotationMatrix, orientationAngles)

            val azimuthRad = orientationAngles[0]
            stableOrientation[0] = orientationAngles[1]
            stableOrientation[1] = orientationAngles[2]
            stableOrientation[2] = orientationAngles[0]


            val azimuthDeg = ((Math.toDegrees(azimuthRad.toDouble()) + 360) % 360).toFloat()
            azimuthDegrees.value = azimuthDeg  // <--- add this

            val direction = when (azimuthDeg) {
                in 337.5..360.0, in 0.0..22.5 -> "N"
                in 22.5..67.5 -> "NE"
                in 67.5..112.5 -> "E"
                in 112.5..157.5 -> "SE"
                in 157.5..202.5 -> "S"
                in 202.5..247.5 -> "SW"
                in 247.5..292.5 -> "W"
                in 292.5..337.5 -> "NW"
                else -> "?"
            }

            compassDirection.value = if (currentLanguage == Locale.UK) {
                "Compass: %.1f° %s".format(azimuthDeg, direction)
            } else {
                "指南针: %.1f° %s".format(azimuthDeg, direction)
            }

        }
    }

//____Stop__________________________________________________________________________________________________________

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onDestroy() {
        super.onDestroy()
        stopSensors()
        stopStopwatch()
        unregisterReceiver(batteryReceiver)
        tts?.stop()
        tts?.shutdown()
    }

//______________________________________________________________________________________________________________
//____Composable__________________________________________________________________________________________________________

    @Composable
    fun PasswordStatusDisplay(
        passwordStatus: String,
        failedAttempts: Int,
        lockoutStartTime: Long,
        lockoutDuration: Long
    ) {
        val displayStatus = when {
            System.currentTimeMillis() - lockoutStartTime < lockoutDuration ->
                if (currentLanguage == Locale.UK) {
                    "Password Status: Locked (Lockout Active)"
                } else {
                    "密码状态: 锁定中（锁定激活）"
                }
            failedAttempts > 0 && passwordStatus == "Locked" ->
                if (currentLanguage == Locale.UK) {
                    "Password Status: Locked (Failed Attempts: $failedAttempts)"
                } else {
                    "密码状态: 锁定中（失败尝试次数: $failedAttempts）"
                }
            else ->
                if (currentLanguage == Locale.UK) {
                    "Password Status: $passwordStatus"
                } else {
                    "密码状态: $passwordStatus"
                }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9))
                .padding(12.dp)
        ) {
            Text(
                displayStatus,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }


//____Compass Composable__________________________________________________________________________________________________________

    @Composable
    fun CompassSection(
        compassDirection: State<String>,
        azimuthDegrees: State<Float>
    ) {
        var isExpanded by remember { mutableStateOf(true) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // Background color applied
                .padding(8.dp) // Optional padding for separation
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (currentLanguage == Locale.UK) "Compass" else "指南针",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Text(compassDirection.value)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = min(size.width, size.height) / 2.5f
                    val angleRad = Math.toRadians(azimuthDegrees.value.toDouble()).toFloat()

                    drawCircle(Color.Gray, center = center, radius = radius, style = Stroke(width = 4f))

                    val tickLength = 20f
                    val cardinalAngles = listOf(0f, 90f, 180f, 270f)
                    for (angle in cardinalAngles) {
                        val angleRadTick = Math.toRadians(angle.toDouble()).toFloat()
                        val outer = Offset(center.x + sin(angleRadTick) * radius, center.y - cos(angleRadTick) * radius)
                        val inner = Offset(center.x + sin(angleRadTick) * (radius - tickLength), center.y - cos(angleRadTick) * (radius - tickLength))
                        drawLine(Color.DarkGray, start = outer, end = inner, strokeWidth = 4f)
                    }

                    for (i in 0 until 360 step 10) {
                        val angleRadTick = Math.toRadians(i.toDouble()).toFloat()
                        val isPrimary = i % 30 == 0
                        val tickLength = if (isPrimary) 16f else 8f
                        val tickColor = if (isPrimary) Color.DarkGray else Color.LightGray
                        val strokeWidth = if (isPrimary) 3f else 1.5f
                        val outer = Offset(center.x + sin(angleRadTick) * radius, center.y - cos(angleRadTick) * radius)
                        val inner = Offset(center.x + sin(angleRadTick) * (radius - tickLength), center.y - cos(angleRadTick) * (radius - tickLength))
                        drawLine(tickColor, start = outer, end = inner, strokeWidth = strokeWidth)
                    }

                    fun drawLetterE(center: Offset, size: Float) {
                        val height = size * 1.4f
                        val width = size
                        val left = center.x - width / 2
                        val right = center.x + width / 2
                        val top = center.y - height / 2
                        val bottom = center.y + height / 2
                        val middle = center.y
                        drawLine(Color.Black, Offset(left, top), Offset(left, bottom), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(left, top), Offset(right, top), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(left, middle), Offset(right - size / 4, middle), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(left, bottom), Offset(right, bottom), strokeWidth = 3f)
                    }

                    fun drawLetterS(center: Offset, size: Float) {
                        val height = size * 1.4f
                        val width = size
                        val top = center.y - height / 2
                        val middle = center.y
                        val bottom = center.y + height / 2
                        val left = center.x - width / 2
                        val right = center.x + width / 2
                        drawLine(Color.Black, Offset(left, top), Offset(right, top), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(left, top), Offset(left, middle), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(left, middle), Offset(right, middle), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(right, middle), Offset(right, bottom), strokeWidth = 3f)
                        drawLine(Color.Black, Offset(right, bottom), Offset(left, bottom), strokeWidth = 3f)
                    }

                    fun drawLetterW(center: Offset, size: Float) {
                        val height = size * 1.4f
                        val halfWidth = size / 2f
                        val quarterWidth = size / 4f
                        val left = Offset(center.x - halfWidth, center.y - height / 2f)
                        val bottom = Offset(center.x - quarterWidth, center.y + height / 2f)
                        val right = Offset(center.x + halfWidth, center.y - height / 2f)
                        val bottom2 = Offset(center.x + quarterWidth, center.y + height / 2f)
                        drawLine(Color.Black, start = left, end = bottom, strokeWidth = 3f)
                        drawLine(Color.Black, start = bottom, end = center, strokeWidth = 3f)
                        drawLine(Color.Black, start = center, end = bottom2, strokeWidth = 3f)
                        drawLine(Color.Black, start = bottom2, end = right, strokeWidth = 3f)
                    }

                    fun drawLetterN(center: Offset, size: Float) {
                        val height = size * 1.4f
                        val halfWidth = size / 2f
                        val topLeft = Offset(center.x - halfWidth, center.y - height / 2f)
                        val bottomLeft = Offset(center.x - halfWidth, center.y + height / 2f)
                        val topRight = Offset(center.x + halfWidth, center.y - height / 2f)
                        val bottomRight = Offset(center.x + halfWidth, center.y + height / 2f)
                        drawLine(Color.Black, start = bottomLeft, end = topLeft, strokeWidth = 3f)
                        drawLine(Color.Black, start = topLeft, end = bottomRight, strokeWidth = 3f)
                        drawLine(Color.Black, start = bottomRight, end = topRight, strokeWidth = 3f)
                    }

                    val labelOffset = radius + 28f
                    val labelSize = 14f
                    drawLetterN(Offset(center.x, center.y - labelOffset), labelSize)
                    drawLetterE(Offset(center.x + labelOffset, center.y), labelSize)
                    drawLetterS(Offset(center.x, center.y + labelOffset), labelSize)
                    drawLetterW(Offset(center.x - labelOffset, center.y), labelSize)

                    val needleLength = radius * 0.9f
                    val needlePath = Path().apply {
                        val tip = Offset(center.x + sin(angleRad) * needleLength, center.y - cos(angleRad) * needleLength)
                        val left = Offset(center.x + sin(angleRad + Math.PI / 2).toFloat() * 10f, center.y - cos(angleRad + Math.PI / 2).toFloat() * 10f)
                        val right = Offset(center.x + sin(angleRad - Math.PI / 2).toFloat() * 10f, center.y - cos(angleRad - Math.PI / 2).toFloat() * 10f)
                        moveTo(tip.x, tip.y)
                        lineTo(left.x, left.y)
                        lineTo(right.x, right.y)
                        close()
                    }
                    drawPath(path = needlePath, color = Color.Red)

                    val tailPath = Path().apply {
                        val tip = Offset(center.x - sin(angleRad) * needleLength * 0.5f, center.y + cos(angleRad) * needleLength * 0.5f)
                        val left = Offset(center.x + sin(angleRad + Math.PI / 2).toFloat() * 8f, center.y - cos(angleRad + Math.PI / 2).toFloat() * 8f)
                        val right = Offset(center.x + sin(angleRad - Math.PI / 2).toFloat() * 8f, center.y - cos(angleRad - Math.PI / 2).toFloat() * 8f)
                        moveTo(tip.x, tip.y)
                        lineTo(left.x, left.y)
                        lineTo(right.x, right.y)
                        close()
                    }
                    drawPath(path = tailPath, color = Color.Black)
                }
            }
        }
    }



//____Altitude Composable__________________________________________________________________________________________________________

    @Composable
    fun AltitudeSection(
        altitudeText: State<String>,
        altitudeHistory: List<Float>,
        maxGraphPoints: Int
    ) {
        var isExpanded by remember { mutableStateOf(true) }
        var isPausedAltitude by remember { mutableStateOf(false) }
        var frozenAltitude by remember { mutableStateOf<List<Float>>(emptyList()) }
        var zoomAltitude by remember { mutableStateOf(1f) }
        var panAltitude by remember { mutableStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Background added
                .padding(8.dp)
        ) {
            // Header row with expand/collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (currentLanguage == Locale.UK) "Altitude" else "海拔",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                // Altitude value + Pause/Resume button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(altitudeText.value)
                    Button(
                        onClick = {
                            if (!isPausedAltitude) frozenAltitude = altitudeHistory.toList()
                            isPausedAltitude = !isPausedAltitude
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPausedAltitude) "Resume" else "Pause")
                    }
                }

                // Altitude graph canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPausedAltitude) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPausedAltitude) {
                                    val newZoom = (zoomAltitude * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomAltitude

                                    val anchor = (centroid.x / size.width)
                                    panAltitude = ((panAltitude + anchor) * zoomChange) - anchor

                                    zoomAltitude = newZoom
                                    panAltitude -= (pan.x / size.width) * 0.4f
                                    val panLimit = (1f - 1f / zoomAltitude) / 2f
                                    panAltitude = panAltitude.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomAltitude = 1f
                                panAltitude = 0f
                            })
                        }
                ) {
                    val data = if (isPausedAltitude) frozenAltitude else altitudeHistory
                    val dataSize = data.size
                    if (dataSize < 2) return@Canvas

                    val visiblePoints = (dataSize / zoomAltitude).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panAltitude * (dataSize - visiblePoints)).toInt()
                    val startIndex = panIndexOffset.coerceIn(0, dataSize - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(dataSize)

                    val subAltitude = data.subList(startIndex, endIndex)
                    val minAltitude = subAltitude.minOrNull() ?: 0f
                    val maxAltitude = subAltitude.maxOrNull() ?: 100f
                    val range = (maxAltitude - minAltitude).coerceAtLeast(1f)
                    val scale = size.height / range
                    val widthStep = size.width / (visiblePoints - 1)

                    for (i in 1 until subAltitude.size) {
                        drawLine(
                            color = Color.Cyan,
                            start = Offset((i - 1) * widthStep, size.height - (subAltitude[i - 1] - minAltitude) * scale),
                            end = Offset(i * widthStep, size.height - (subAltitude[i] - minAltitude) * scale),
                            strokeWidth = 3f
                        )
                    }
                }
            }
        }
    }
//____Accelerometer Composable__________________________________________________________________________________________________________

    @Composable
    fun AccelerometerSection(
        accelData: State<String>,
        accelHistoryX: List<Float>,
        accelHistoryY: List<Float>,
        accelHistoryZ: List<Float>,
        maxGraphPoints: Int
    ) {
        var isExpanded by remember { mutableStateOf(true) }
        var isPausedAccel by remember { mutableStateOf(false) }
        var frozenX by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenY by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenZ by remember { mutableStateOf<List<Float>>(emptyList()) }
        var zoomAccel by remember { mutableStateOf(1f) }
        var panAccel by remember { mutableStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // Background color applied
                .padding(8.dp) // Optional padding for separation
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (currentLanguage == Locale.UK) "Accelerometer" else "加速度计",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accelParts = accelData.value.split(",").map { it.trim() }
                    if (accelParts.size == 3) {
                        val axisColors = listOf(Color.Red, Color.Green, Color.Blue)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (i in 0..2) {
                                val pieces = accelParts[i].split(":").map { it.trim() }
                                if (pieces.size == 2) {
                                    Row {
                                        Text("${pieces[0]}: ", color = axisColors[i])
                                        Text(pieces[1])
                                    }
                                }
                            }
                        }
                    } else {
                        Text(accelData.value)
                    }

                    Button(
                        onClick = {
                            if (!isPausedAccel) {
                                frozenX = accelHistoryX.toList()
                                frozenY = accelHistoryY.toList()
                                frozenZ = accelHistoryZ.toList()
                            }
                            isPausedAccel = !isPausedAccel
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPausedAccel) "Resume" else "Pause")
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPausedAccel) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPausedAccel) {
                                    val newZoom = (zoomAccel * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomAccel
                                    val anchor = (centroid.x / size.width)
                                    panAccel = ((panAccel + anchor) * zoomChange) - anchor

                                    zoomAccel = newZoom
                                    panAccel -= (pan.x / size.width) * 0.4f
                                    val panLimit = (1f - 1f / zoomAccel) / 2f
                                    panAccel = panAccel.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomAccel = 1f
                                panAccel = 0f
                            })
                        }
                ) {
                    val xData = if (isPausedAccel) frozenX else accelHistoryX
                    val yData = if (isPausedAccel) frozenY else accelHistoryY
                    val zData = if (isPausedAccel) frozenZ else accelHistoryZ

                    val dataSize = xData.size
                    if (dataSize < 2) return@Canvas

                    val visiblePoints = (dataSize / zoomAccel).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panAccel * (dataSize - visiblePoints)).toInt()
                    val startIndex = panIndexOffset.coerceIn(0, dataSize - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(dataSize)

                    val subX = xData.subList(startIndex, endIndex)
                    val subY = yData.subList(startIndex, endIndex)
                    val subZ = zData.subList(startIndex, endIndex)

                    val allVisible = subX + subY + subZ
                    val minVal = allVisible.minOrNull() ?: -10f
                    val maxVal = allVisible.maxOrNull() ?: 10f
                    val range = (maxVal - minVal).coerceAtLeast(1f)
                    val scale = size.height / range
                    val baseline = maxVal
                    val widthStep = size.width / (visiblePoints - 1)

                    fun drawLine(points: List<Float>, color: Color) {
                        for (i in 1 until points.size) {
                            drawLine(
                                color = color,
                                start = Offset((i - 1) * widthStep, (baseline - points[i - 1]) * scale),
                                end = Offset(i * widthStep, (baseline - points[i]) * scale),
                                strokeWidth = 3f
                            )
                        }
                    }

                    drawLine(subX, Color.Red)
                    drawLine(subY, Color.Green)
                    drawLine(subZ, Color.Blue)
                }
            }
        }
    }




//____Gyroscope Composable_______________________________________________________________________________

    @Composable
    fun GyroscopeSection(
        gyroData: State<String>,
        gyroXHistory: List<Float>,
        gyroYHistory: List<Float>,
        gyroZHistory: List<Float>,
        maxGraphPoints: Int
    ) {
        var isExpanded by remember { mutableStateOf(true) }
        var isPausedGyro by remember { mutableStateOf(false) }
        var frozenX by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenY by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenZ by remember { mutableStateOf<List<Float>>(emptyList()) }
        var zoomGyro by remember { mutableStateOf(1f) }
        var panGyro by remember { mutableStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Background added
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "Gyroscope" else "陀螺仪",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val gyroParts = gyroData.value.split(",").map { it.trim() }
                    if (gyroParts.size == 3) {
                        val axisColors = listOf(Color.Red, Color.Green, Color.Blue)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            gyroParts.forEachIndexed { index, part ->
                                val pieces = part.split(":").map { it.trim() }
                                if (pieces.size == 2) {
                                    Row {
                                        Text("${pieces[0]}: ", color = axisColors[index])
                                        Text(pieces[1])
                                    }
                                }
                            }
                        }
                    } else {
                        Text(gyroData.value)
                    }

                    Button(
                        onClick = {
                            if (!isPausedGyro) {
                                frozenX = gyroXHistory.toList()
                                frozenY = gyroYHistory.toList()
                                frozenZ = gyroZHistory.toList()
                            }
                            isPausedGyro = !isPausedGyro
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPausedGyro) "Resume" else "Pause")
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPausedGyro) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPausedGyro) {
                                    val newZoom = (zoomGyro * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomGyro
                                    val anchor = (centroid.x / size.width)
                                    panGyro = ((panGyro + anchor) * zoomChange) - anchor

                                    zoomGyro = newZoom
                                    panGyro -= (pan.x / size.width) * 0.4f
                                    val panLimit = (1f - 1f / zoomGyro) / 2f
                                    panGyro = panGyro.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomGyro = 1f
                                panGyro = 0f
                            })
                        }
                ) {
                    val xData = if (isPausedGyro) frozenX else gyroXHistory
                    val yData = if (isPausedGyro) frozenY else gyroYHistory
                    val zData = if (isPausedGyro) frozenZ else gyroZHistory

                    val dataSize = xData.size
                    if (dataSize < 2) return@Canvas

                    val visiblePoints = (dataSize / zoomGyro).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panGyro * (dataSize - visiblePoints)).toInt()
                    val startIndex = panIndexOffset.coerceIn(0, dataSize - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(dataSize)

                    val subX = xData.subList(startIndex, endIndex)
                    val subY = yData.subList(startIndex, endIndex)
                    val subZ = zData.subList(startIndex, endIndex)

                    val allVisible = subX + subY + subZ
                    val minVal = allVisible.minOrNull() ?: -10f
                    val maxVal = allVisible.maxOrNull() ?: 10f
                    val range = (maxVal - minVal).coerceAtLeast(1f)
                    val scale = size.height / range
                    val baseline = maxVal
                    val widthStep = size.width / (visiblePoints - 1)

                    fun drawLine(points: List<Float>, color: Color) {
                        for (i in 1 until points.size) {
                            drawLine(
                                color = color,
                                start = Offset((i - 1) * widthStep, (baseline - points[i - 1]) * scale),
                                end = Offset(i * widthStep, (baseline - points[i]) * scale),
                                strokeWidth = 3f
                            )
                        }
                    }

                    drawLine(subX, Color.Red)
                    drawLine(subY, Color.Green)
                    drawLine(subZ, Color.Blue)
                }
            }
        }
    }

//____Magnetometer Composable_________________________________________________________________________

    @Composable
    fun MagnetometerSection(
        magnetData: State<String>,
        magnetXHistory: List<Float>,
        magnetYHistory: List<Float>,
        magnetZHistory: List<Float>,
        maxGraphPoints: Int
    ) {
        var isExpanded by remember { mutableStateOf(true) }
        var zoomFactor by remember { mutableStateOf(1f) }
        var panOffset by remember { mutableStateOf(0f) }
        var isPaused by remember { mutableStateOf(false) }

        var frozenX by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenY by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenZ by remember { mutableStateOf<List<Float>>(emptyList()) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // Background color applied
                .padding(8.dp) // Optional padding for separation
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "Magnetometer" else "磁力计",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val magnetParts = magnetData.value.split(",").map { it.trim() }
                    if (magnetParts.size == 3) {
                        val axisColors = listOf(Color.Red, Color.Green, Color.Blue)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            magnetParts.forEachIndexed { index, part ->
                                val pieces = part.split(":").map { it.trim() }
                                if (pieces.size == 2) {
                                    Row {
                                        Text("${pieces[0]}: ", color = axisColors[index])
                                        Text(pieces[1])
                                    }
                                }
                            }
                        }
                    } else {
                        Text(magnetData.value)
                    }

                    Button(
                        onClick = {
                            if (!isPaused) {
                                frozenX = magnetXHistory.toList()
                                frozenY = magnetYHistory.toList()
                                frozenZ = magnetZHistory.toList()
                            }
                            isPaused = !isPaused
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPaused) "Resume" else "Pause")
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPaused) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPaused) {
                                    val newZoom = (zoomFactor * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomFactor

                                    val anchor = (centroid.x / size.width)
                                    panOffset = ((panOffset + anchor) * zoomChange) - anchor

                                    zoomFactor = newZoom
                                    panOffset -= (pan.x / size.width) * 0.4f

                                    val panLimit = (1f - 1f / zoomFactor) / 2f
                                    panOffset = panOffset.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomFactor = 1f
                                panOffset = 0f
                            })
                        }
                ) {
                    val xData = if (isPaused) frozenX else magnetXHistory
                    val yData = if (isPaused) frozenY else magnetYHistory
                    val zData = if (isPaused) frozenZ else magnetZHistory

                    val dataSize = xData.size
                    if (dataSize < 2) return@Canvas

                    val visiblePoints = (dataSize / zoomFactor).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panOffset * (dataSize - visiblePoints)).toInt()
                    val startIndex = (panIndexOffset).coerceIn(0, dataSize - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(dataSize)

                    val subX = xData.subList(startIndex, endIndex)
                    val subY = yData.subList(startIndex, endIndex)
                    val subZ = zData.subList(startIndex, endIndex)

                    val allVisibleValues = subX + subY + subZ
                    val minVal = allVisibleValues.minOrNull() ?: -100f
                    val maxVal = allVisibleValues.maxOrNull() ?: 100f
                    val range = (maxVal - minVal).coerceAtLeast(1f)

                    val widthStep = size.width / (visiblePoints - 1)
                    val scaleY = size.height / range

                    fun drawLine(points: List<Float>, color: Color) {
                        for (i in 1 until points.size) {
                            drawLine(
                                color = color,
                                start = Offset((i - 1) * widthStep, size.height - (points[i - 1] - minVal) * scaleY),
                                end = Offset(i * widthStep, size.height - (points[i] - minVal) * scaleY),
                                strokeWidth = 3f
                            )
                        }
                    }

                    drawLine(subX, Color.Red)
                    drawLine(subY, Color.Green)
                    drawLine(subZ, Color.Blue)
                }
            }
        }
    }




    //____Light Levels Composable_______________________________________________________________________________
    @Composable
    fun LightLevelsSection(
        lightLevel: State<String>,
        lightHistory: List<Float>,
        maxGraphPoints: Int
    ) {
        var isExpanded by remember { mutableStateOf(true) }
        var isPausedLight by remember { mutableStateOf(false) }
        var frozenLight by remember { mutableStateOf<List<Float>>(emptyList()) }
        var zoomLight by remember { mutableStateOf(1f) }
        var panLight by remember { mutableStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Background added
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "Light Levels" else "光照等级",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(lightLevel.value)
                    Button(
                        onClick = {
                            if (!isPausedLight) frozenLight = lightHistory.toList()
                            isPausedLight = !isPausedLight
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPausedLight) "Resume" else "Pause")
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPausedLight) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPausedLight) {
                                    val newZoom = (zoomLight * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomLight
                                    val anchor = (centroid.x / size.width)
                                    panLight = ((panLight + anchor) * zoomChange) - anchor

                                    zoomLight = newZoom
                                    panLight -= (pan.x / size.width) * 0.4f
                                    val panLimit = (1f - 1f / zoomLight) / 2f
                                    panLight = panLight.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomLight = 1f
                                panLight = 0f
                            })
                        }
                ) {
                    val data = if (isPausedLight) frozenLight else lightHistory
                    if (data.size < 2) return@Canvas

                    val visiblePoints = (data.size / zoomLight).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panLight * (data.size - visiblePoints)).toInt()
                    val startIndex = panIndexOffset.coerceIn(0, data.size - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(data.size)

                    val subLight = data.subList(startIndex, endIndex)
                    val maxLux = (subLight.maxOrNull() ?: 100f).coerceAtLeast(100f)
                    val scale = size.height / maxLux
                    val widthStep = size.width / (visiblePoints - 1)

                    for (i in 1 until subLight.size) {
                        drawLine(
                            color = Color(0xFFFFD54F),
                            start = Offset((i - 1) * widthStep, size.height - subLight[i - 1] * scale),
                            end = Offset(i * widthStep, size.height - subLight[i] * scale),
                            strokeWidth = 3f
                        )
                    }
                }
            }
        }
    }

    //____3D Orientation View Composable________________________________________________________________________
    @Composable
    fun Orientation3DSection(
        pitch: Float,
        roll: Float,
        yaw: Float
    ) {
        var isExpanded by remember { mutableStateOf(true) }

        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x40C9C9C9))
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "3D Orientation View" else "三维方向视图",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }

            if (isExpanded) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(160.dp)
                ) {
                    val centerX = size.width / 2f + (size.width * 0.4f) // Left shift
                    val centerY = size.height / 2f - (size.height * 0.08f)
                    val cubeSize = min(size.width, size.height) * 0.4f // Cube size
                    val halfSize = cubeSize / 2f

                    val vertices = listOf(
                        floatArrayOf(-halfSize, -halfSize, -halfSize),
                        floatArrayOf( halfSize, -halfSize, -halfSize),
                        floatArrayOf( halfSize,  halfSize, -halfSize),
                        floatArrayOf(-halfSize,  halfSize, -halfSize),
                        floatArrayOf(-halfSize, -halfSize,  halfSize),
                        floatArrayOf( halfSize, -halfSize,  halfSize),
                        floatArrayOf( halfSize,  halfSize,  halfSize),
                        floatArrayOf(-halfSize,  halfSize,  halfSize)
                    )

                    fun rotateX(v: FloatArray, angle: Float): FloatArray {
                        val rad = Math.toRadians(angle.toDouble())
                        val cos = cos(rad).toFloat()
                        val sin = sin(rad).toFloat()
                        return floatArrayOf(v[0], v[1] * cos - v[2] * sin, v[1] * sin + v[2] * cos)
                    }

                    fun rotateY(v: FloatArray, angle: Float): FloatArray {
                        val rad = Math.toRadians(angle.toDouble())
                        val cos = cos(rad).toFloat()
                        val sin = sin(rad).toFloat()
                        return floatArrayOf(v[0] * cos + v[2] * sin, v[1], -v[0] * sin + v[2] * cos)
                    }

                    fun rotateZ(v: FloatArray, angle: Float): FloatArray {
                        val rad = Math.toRadians(angle.toDouble())
                        val cos = cos(rad).toFloat()
                        val sin = sin(rad).toFloat()
                        return floatArrayOf(v[0] * cos - v[1] * sin, v[0] * sin + v[1] * cos, v[2])
                    }

                    val rotatedVertices = vertices.map {
                        rotateZ(rotateY(rotateX(it, pitch), roll), yaw)
                    }

                    val perspective = 400f
                    val projected = rotatedVertices.map { v ->
                        Offset(centerX + v[0], centerY - v[1])
                    }

                    val edges = listOf(
                        0 to 1, 1 to 2, 2 to 3, 3 to 0,
                        4 to 5, 5 to 6, 6 to 7, 7 to 4,
                        0 to 4, 1 to 5, 2 to 6, 3 to 7
                    )

                    edges.forEach { (start, end) ->
                        drawLine(
                            color = Color.Blue,
                            start = projected[start],
                            end = projected[end],
                            strokeWidth = 3f
                        )
                    }
                }
            }
        }
    }


//____Acceleration Magnitude Composable______________________________________________________________________________________________________________

    @Composable
    fun AccelerationMagnitudeSection(
        accelMagnitude: State<String>,
        movementState: State<String>,
        motionType: State<String>,
        dotTrail: List<Float>,
        impulseStatus: State<String>,
        motionCategories: List<String>,
        currentLanguage: Locale
    ) {
        var isExpanded by remember { mutableStateOf(true) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Background color added
                .padding(12.dp) // Padding retained
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "Acceleration Magnitude" else "加速度幅度",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Text(accelMagnitude.value)
                Text(
                    text = if (currentLanguage == Locale.UK) {
                        "Current State: ${movementState.value}"
                    } else {
                        "当前状态: ${movementState.value}"
                    }
                )
                Text(
                    text = if (currentLanguage == Locale.UK) {
                        motionType.value
                    } else {
                        "运动类型: ${motionType.value}"
                    }
                )

                Column {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        motionCategories.forEach {
                            Text(
                                text = if (currentLanguage == Locale.UK) {
                                    it
                                } else {
                                    when (it) {
                                        "Low" -> "低"
                                        "Moderate" -> "中等"
                                        "High" -> "高"
                                        "Extreme" -> "极限"
                                        else -> it
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        val centerY = size.height / 2

                        drawLine(
                            color = Color.Gray,
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 4f
                        )

                        val trailSize = 8f
                        dotTrail.forEachIndexed { i, fraction ->
                            val alpha = (i + 1).toFloat() / dotTrail.size
                            drawCircle(
                                color = Color.Red.copy(alpha = alpha),
                                radius = trailSize,
                                center = Offset(x = size.width * fraction, y = centerY)
                            )
                        }

                        val offsetFraction = dotTrail.lastOrNull() ?: 0f
                        val dotColor = Color(
                            red = 1f - offsetFraction,
                            green = 0f,
                            blue = offsetFraction
                        )
                        drawCircle(
                            color = dotColor,
                            radius = 12f,
                            center = Offset(x = size.width * offsetFraction, y = centerY)
                        )
                    }
                }

                Text(
                    text = if (currentLanguage == Locale.UK) {
                        "Impulse: ${impulseStatus.value}"
                    } else {
                        "冲击: ${impulseStatus.value}"
                    }
                )
            }
        }
    }



//____Steps Composable____________________________________________________________________________________________

    @Composable
    fun StepsActivitySection(
        stepCount: State<Int>,
        stepGoal: Int,
        stepCadence: State<String>,
        cadenceData: List<Float>,
        avgStrideLength: State<String>,
        caloriesBurned: State<String>,
        totalActiveMillis: Long,
        movementGoalMinutes: Int,
        currentLanguage: Locale
    ) {
        var isExpandedSteps by remember { mutableStateOf(true) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9))
                .padding(12.dp) // Padding to give space around the section
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpandedSteps = !isExpandedSteps },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "Steps & Activity" else "步数与活动",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpandedSteps) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpandedSteps) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "Steps: ${stepCount.value}"
                        } else {
                            "步数: ${stepCount.value}"
                        }
                    )
                    Text("$stepGoal")
                }

                val progress = (stepCount.value.toFloat() / stepGoal).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(vertical = 8.dp),
                    color = Color(0xFF4CAF50),
                    trackColor = Color(0xFFB0BEC5)
                )

                Text(
                    text = if (currentLanguage == Locale.UK) {
                        stepCadence.value
                    } else {
                        "步频: ${stepCadence.value}"
                    }
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(8.dp)
                ) {
                    val graphData = cadenceData.toList()
                    if (graphData.size < 2) return@Canvas

                    val spacing = size.width / (graphData.size - 1)
                    val maxVal = 200f
                    val scaleY = size.height / maxVal

                    for (i in 0 until graphData.size - 1) {
                        val x1 = i * spacing
                        val y1 = size.height - graphData[i] * scaleY
                        val x2 = (i + 1) * spacing
                        val y2 = size.height - graphData[i + 1] * scaleY

                        drawLine(
                            color = Color(0xFF00CED1),
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 4f
                        )
                    }
                }

                Text(
                    text = if (currentLanguage == Locale.UK) {
                        avgStrideLength.value
                    } else {
                        "步幅: ${avgStrideLength.value}"
                    }
                )
                Text(
                    text = if (currentLanguage == Locale.UK) {
                        caloriesBurned.value
                    } else {
                        "卡路里: ${caloriesBurned.value}"
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "Active Time: ${totalActiveMillis / 60000} min"
                        } else {
                            "活跃时间: ${totalActiveMillis / 60000} 分钟"
                        }
                    )
                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "20 min"
                        } else {
                            "20 分钟"
                        }
                    )
                }

                val progressActiveTime = (totalActiveMillis.toFloat() / (movementGoalMinutes * 60000)).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = progressActiveTime,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(vertical = 8.dp),
                    color = Color(0xFF4CAF50),
                    trackColor = Color(0xFFB0BEC5)
                )
            }
        }
    }


//____Proximity Composable__________________________________________________________________________

    @Composable
    fun ProximitySection(
        proximityReading: State<String>,
        currentLanguage: Locale
    ) {
        var isExpandedProximity by remember { mutableStateOf(true) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Added background color
                .padding(12.dp) // Added padding for spacing
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpandedProximity = !isExpandedProximity },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) {
                        "Proximity Sensor"
                    } else {
                        "接近传感器"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpandedProximity) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpandedProximity) {
                Spacer(modifier = Modifier.height(8.dp)) // ✅ Small spacing between title and content
                Text(
                    text = proximityReading.value,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }


    //____________________________________________________________________________________________________
    @Composable
    fun DistanceSectionFramework(
        isExpandedDistance: Boolean,
        onToggleExpand: () -> Unit,
        displacementText: State<String>
    ) {
        var isExpandedDistance by remember { mutableStateOf(true) }

        // Apply background to the entire Column, which will include both Row and Text components
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // Apply background to the entire section
                .padding(8.dp) // Optional: Add some padding to separate the content
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpandedDistance = !isExpandedDistance },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) {
                        "Distance"
                    } else {
                        "距离"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpandedDistance) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpandedDistance) {
                Text(displacementText.value)
            }
        }
    }
    @Composable
    fun SpeedSection(
        speedEstimate: State<String>,
        speedHistory: List<Float>
    ) {
        var isExpandedSpeed by remember { mutableStateOf(true) }
        var isPausedSpeed by remember { mutableStateOf(false) }
        var frozenSpeed by remember { mutableStateOf<List<Float>>(emptyList()) }
        var zoomSpeed by remember { mutableStateOf(1f) }
        var panSpeed by remember { mutableStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Added background color
                .padding(12.dp) // ✅ Consistent padding with other sections
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpandedSpeed = !isExpandedSpeed },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Speed", style = MaterialTheme.typography.titleLarge)
                Icon(
                    imageVector = if (isExpandedSpeed) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpandedSpeed) {
                Spacer(modifier = Modifier.height(8.dp)) // ✅ Spacing between header and content

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(speedEstimate.value, style = MaterialTheme.typography.bodyLarge)
                    Button(
                        onClick = {
                            if (!isPausedSpeed) frozenSpeed = speedHistory.toList()
                            isPausedSpeed = !isPausedSpeed
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPausedSpeed) "Resume" else "Pause")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp)) // ✅ Extra space before graph

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPausedSpeed) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPausedSpeed) {
                                    val newZoom = (zoomSpeed * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomSpeed
                                    val anchor = centroid.x / size.width
                                    panSpeed = ((panSpeed + anchor) * zoomChange) - anchor

                                    zoomSpeed = newZoom
                                    panSpeed -= (pan.x / size.width) * 0.4f
                                    val panLimit = (1f - 1f / zoomSpeed) / 2f
                                    panSpeed = panSpeed.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomSpeed = 1f
                                panSpeed = 0f
                            })
                        }
                ) {
                    val data = if (isPausedSpeed) frozenSpeed else speedHistory
                    if (data.size < 2) return@Canvas

                    val visiblePoints = (data.size / zoomSpeed).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panSpeed * (data.size - visiblePoints)).toInt()
                    val startIndex = panIndexOffset.coerceIn(0, data.size - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(data.size)

                    val subData = data.subList(startIndex, endIndex)
                    val minSpeed = subData.minOrNull() ?: 0f
                    val maxSpeed = subData.maxOrNull() ?: 10f
                    val range = (maxSpeed - minSpeed).coerceAtLeast(1f)
                    val scale = size.height / range
                    val widthStep = size.width / (visiblePoints - 1)

                    for (i in 1 until subData.size) {
                        drawLine(
                            color = Color.Magenta,
                            start = Offset((i - 1) * widthStep, size.height - (subData[i - 1] - minSpeed) * scale),
                            end = Offset(i * widthStep, size.height - (subData[i] - minSpeed) * scale),
                            strokeWidth = 3f
                        )
                    }
                }
            }
        }
    }
    @Composable
    fun WeeklyStatsSection(animateBars: Boolean) {
        var isExpanded by remember { mutableStateOf(true) }
        var showCalories by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📊 Weekly Stats", style = MaterialTheme.typography.titleLarge)
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse"
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))

                val maxSteps = (weeklySteps.values.maxOrNull() ?: 1).toFloat()
                val animatedHeights = remember(animateBars) {
                    weeklySteps.values.map { Animatable(0f) }
                }
                val animatedCounts = remember(animateBars) {
                    weeklySteps.values.map { Animatable(0f) }
                }
                val totalCaloriesAnim = remember { Animatable(0f) }

                LaunchedEffect(animateBars) {
                    if (animateBars) {
                        val entriesWithSteps = weeklySteps.entries.withIndex().filter { it.value.value > 0 }

                        for ((actualIndex, entry) in entriesWithSteps) {
                            val index = actualIndex
                            val steps = entry.value
                            val targetRatio = steps / maxSteps

                            animatedHeights[index].animateTo(
                                targetValue = targetRatio,
                                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                            )

                            animatedCounts[index].animateTo(
                                targetValue = steps.toFloat(),
                                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                            )
                        }

                        totalCaloriesAnim.animateTo(
                            targetValue = weeklySteps.values.sum() * 0.04f,
                            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
                        )

                        showCalories = true
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    val barWidth = size.width / (weeklySteps.size * 1.75f)
                    val textPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 32f
                        isAntiAlias = true
                    }

                    weeklySteps.entries.forEachIndexed { index, entry ->
                        if (entry.value > 0) {
                            val x = index * (barWidth * 1.68f) + barWidth * 0.85f
                            val textX = when (index) {
                                weeklySteps.size - 1 -> x + barWidth / 2f - barWidth * 0.4f
                                weeklySteps.size - 2 -> x + barWidth / 2f - barWidth * 0.2f
                                weeklySteps.size - 3 -> x + barWidth / 2f - barWidth * 0.1f
                                else -> x + barWidth / 2f
                            }

                            val barHeight = animatedHeights[index].value * (size.height * 0.8f)
                            val currentStepCount = animatedCounts[index].value.toInt()

                            drawRect(
                                color = Color(0xFF4CAF50),
                                topLeft = Offset(x, size.height - barHeight),
                                size = Size(barWidth, barHeight)
                            )

                            drawContext.canvas.nativeCanvas.drawText(
                                currentStepCount.toString(),
                                textX,
                                size.height - barHeight - 8,
                                textPaint
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    weeklySteps.keys.forEach { day ->
                        Text(day, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = showCalories,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val animatedCalories = remember { Animatable(0f) }

                    LaunchedEffect(showCalories) {
                        animatedCalories.animateTo(
                            targetValue = totalCaloriesAnim.value,
                            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
                        )
                    }

                    Text(
                        text = "🔥 Total Calories Burned: %.2f kcal".format(animatedCalories.value),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFD32F2F),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }


    @Composable
    fun GravityWellVisualizer(
        pitch: Float,
        roll: Float,
        accelerationMagnitude: Float,
        modifier: Modifier = Modifier
    ) {
        val centerX = remember { mutableStateOf(0f) }
        val centerY = remember { mutableStateOf(0f) }

        // Adjust depth based on acceleration magnitude
        val gravityStrength = remember(accelerationMagnitude) {
            min(30f, accelerationMagnitude * 8f) // cap max distortion
        }

        // Offset movement based on pitch and roll
        val offsetX = remember(pitch) { pitch * 2f }
        val offsetY = remember(roll) { roll * 2f }
        val numPhotons = 30
        val photonPositions = remember { List(numPhotons) { mutableStateOf(Offset.Zero) } }
        val time = remember { mutableFloatStateOf(0f) }

        LaunchedEffect(Unit) {
            while (true) {
                time.value += 0.05f
                delay(16L)
            }
        }

        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(8.dp)
        ) {
            centerX.value = size.width / 2f
            centerY.value = size.height / 2f

            val gridRings = 10
            val radialLines = 32

            for (ring in 1..gridRings) {
                val radius = ring * 20f
                val depth = gravityStrength * (ring / gridRings.toFloat())

                // Circular grid lines (like elevation lines)
                drawCircle(
                    color = Color.Black.copy(alpha = 0.1f),
                    radius = radius + depth,
                    center = Offset(centerX.value + offsetX, centerY.value + offsetY),
                    style = Stroke(1f)
                )

                // Radial lines (like spokes on a wheel)
                for (line in 0 until radialLines) {
                    val angle = 2 * PI * line / radialLines
                    val x = cos(angle).toFloat() * (radius + depth)
                    val y = sin(angle).toFloat() * (radius + depth)

                    drawLine(
                        color = Color.Black.copy(alpha = 0.1f),
                        start = Offset(centerX.value + offsetX, centerY.value + offsetY),
                        end = Offset(centerX.value + offsetX + x, centerY.value + offsetY + y),
                        strokeWidth = 1f
                    )
                }
            }
            photonPositions.forEachIndexed { index, state ->
                val angleOffset = (index.toFloat() / numPhotons) * (2 * PI).toFloat()
                val spiralTime = time.value + index * 0.1f

                // Spiral inward with time
                val spiralRadius = (100f + 100f * sin(spiralTime * 0.5f)) * (1f - (accelerationMagnitude / 30f).coerceIn(0f, 1f))

                val angle = spiralTime + angleOffset

                val x = centerX.value + offsetX + cos(angle) * spiralRadius
                val y = centerY.value + offsetY + sin(angle) * spiralRadius

                // Draw photon
                drawCircle(
                    color = Color.Yellow,
                    radius = 4f,
                    center = Offset(x, y)
                )

                state.value = Offset(x, y)
            }


            drawCircle(
                color = Color.Blue,
                radius = 10f,
                center = Offset(centerX.value + offsetX * 10, centerY.value + offsetY * 10)
            )
        }
    }



    @Composable
    fun OrientationSection(
        orientationAngles: State<String>,
        pitchHistory: List<Float>,
        rollHistory: List<Float>,
        yawHistory: List<Float>,
        maxGraphPoints: Int,
        currentLanguage: Locale
    ) {
        var isExpanded by remember { mutableStateOf(true) }
        var isPausedOrientation by remember { mutableStateOf(false) }
        var frozenPitch by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenRoll by remember { mutableStateOf<List<Float>>(emptyList()) }
        var frozenYaw by remember { mutableStateOf<List<Float>>(emptyList()) }
        var zoomOrientation by remember { mutableStateOf(1f) }
        var panOrientation by remember { mutableStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40C9C9C9)) // ✅ Background applied
                .padding(12.dp) // ✅ Consistent padding
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLanguage == Locale.UK) "Orientation" else "方向",
                    style = MaterialTheme.typography.titleLarge
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(8.dp)) // ✅ Space below header

                // Pause/Resume button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (!isPausedOrientation) {
                                frozenPitch = pitchHistory.toList()
                                frozenRoll = rollHistory.toList()
                                frozenYaw = yawHistory.toList()
                            }
                            isPausedOrientation = !isPausedOrientation
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isPausedOrientation) "Resume" else "Pause")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp)) // ✅ Separation before text labels

                // Text labels (Pitch, Roll, Yaw)
                val orientationParts = orientationAngles.value.split(",").map { it.trim() }
                if (orientationParts.size == 3) {
                    val axisColors = listOf(Color.Red, Color.Green, Color.Blue)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (i in 0..2) {
                            val pieces = orientationParts[i].split(":").map { it.trim() }
                            if (pieces.size == 2) {
                                Row {
                                    Text(text = "${pieces[0]}: ", color = axisColors[i])
                                    Text(pieces[1])
                                }
                            }
                        }
                    }
                } else {
                    Text(orientationAngles.value)
                }

                Spacer(modifier = Modifier.height(8.dp)) // ✅ Space before graph

                // Canvas for graph
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(isPausedOrientation) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                if (isPausedOrientation) {
                                    val newZoom = (zoomOrientation * zoom).coerceIn(1f, 5f)
                                    val zoomChange = newZoom / zoomOrientation
                                    val anchor = (centroid.x / size.width)
                                    panOrientation = ((panOrientation + anchor) * zoomChange) - anchor

                                    zoomOrientation = newZoom
                                    panOrientation -= (pan.x / size.width) * 0.4f
                                    val panLimit = (1f - 1f / zoomOrientation) / 2f
                                    panOrientation = panOrientation.coerceIn(-panLimit, panLimit)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                zoomOrientation = 1f
                                panOrientation = 0f
                            })
                        }
                ) {
                    val pData = if (isPausedOrientation) frozenPitch else pitchHistory
                    val rData = if (isPausedOrientation) frozenRoll else rollHistory
                    val yData = if (isPausedOrientation) frozenYaw else yawHistory

                    val dataSize = pData.size
                    if (dataSize < 2) return@Canvas

                    val visiblePoints = (dataSize / zoomOrientation).toInt().coerceAtLeast(2)
                    val panIndexOffset = (panOrientation * (dataSize - visiblePoints)).toInt()
                    val startIndex = panIndexOffset.coerceIn(0, dataSize - visiblePoints)
                    val endIndex = (startIndex + visiblePoints).coerceAtMost(dataSize)

                    val subPitch = pData.subList(startIndex, endIndex)
                    val subRoll = rData.subList(startIndex, endIndex)
                    val subYaw = yData.subList(startIndex, endIndex)

                    val widthStep = size.width / (visiblePoints - 1)
                    val centerY = size.height / 2
                    val scale = size.height / 540f

                    fun drawLine(points: List<Float>, color: Color) {
                        if (points.size < 2) return
                        for (i in 1 until points.size) {
                            drawLine(
                                color = color,
                                start = Offset((i - 1) * widthStep, centerY - points[i - 1] * scale),
                                end = Offset(i * widthStep, centerY - points[i] * scale),
                                strokeWidth = 3f
                            )
                        }
                    }

                    drawLine(subPitch, Color.Red)
                    drawLine(subRoll, Color.Green)
                    drawLine(subYaw, Color.Blue)
                }
            }
        }
    }

    @Composable
    fun ControlsSection(
        isDarkMode: MutableState<Boolean>,
        coachModeOn: MutableState<Boolean>,
        isCollecting: MutableState<Boolean>,
        elapsedTimeMillis: MutableState<Long>,
        laps: SnapshotStateList<String>,
        stepCount: MutableState<Int>,
        accelMagnitude: MutableState<String>,
        movementState: MutableState<String>,
        motionType: MutableState<String>,
        impulseStatus: MutableState<String>,
        stepCadence: MutableState<String>,
        avgStrideLength: MutableState<String>,
        caloriesBurned: MutableState<String>,
        activeMinutesToday: MutableState<String>,
        speedEstimate: MutableState<String>,
        displacementText: MutableState<String>,
        altitudeText: MutableState<String>,
        compassDirection: MutableState<String>,
        lightLevel: MutableState<String>,
        accelData: MutableState<String>,
        gyroData: MutableState<String>,
        magnetData: MutableState<String>,
        orientationAngles: MutableState<String>,
        proximityReading: MutableState<String>,
        batteryLevel: MutableState<Int>,
        chargingStatus: MutableState<String>,
        isSpeaking: MutableState<Boolean>,
        currentLanguage: Locale,
        tts: TextToSpeech?
    ) {
        var languageLabel by remember { mutableStateOf(if (currentLanguage == Locale.UK) "中文" else "English") }

        // Dark Mode + Coach Mode Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { isDarkMode.value = !isDarkMode.value }) {
                Text(if (currentLanguage == Locale.UK) {
                    if (isDarkMode.value) "Light Mode" else "Dark Mode"
                } else {
                    if (isDarkMode.value) "明亮模式" else "暗黑模式"
                })
            }

            Button(onClick = {
                val wasOff = !coachModeOn.value
                coachModeOn.value = !coachModeOn.value
                if (wasOff && coachModeOn.value) playCoachStartupMessage()
            }) {
                Text(if (currentLanguage == Locale.UK) {
                    if (coachModeOn.value) "Coach Off" else "Coach Mode"
                } else {
                    if (coachModeOn.value) "教练关闭" else "教练模式"
                })
            }
        }

        // Start / Lap / Read / Reset Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Start/Stop
            Button(onClick = {
                if (isCollecting.value) {
                    stopSensors()
                    stopStopwatch()
                } else {
                    startSensors()
                    startStopwatch()
                }
                isCollecting.value = !isCollecting.value
            }) {
                Text(if (currentLanguage == Locale.UK) {
                    if (isCollecting.value) "Stop" else "Start"
                } else {
                    if (isCollecting.value) "停止" else "开始"
                })
            }

            // Lap Button
            Button(
                onClick = {
                    val minutes = elapsedTimeMillis.value / 60000
                    val seconds = (elapsedTimeMillis.value % 60000) / 1000
                    val ms = elapsedTimeMillis.value % 1000
                    laps.add("%02d:%02d:%03d".format(minutes, seconds, ms))
                },
                enabled = isCollecting.value
            ) {
                Text(if (currentLanguage == Locale.UK) "Lap" else "圈数")
            }

            // Read Aloud
            Button(onClick = {
                val status = """
                ${accelMagnitude.value}. 
                You are currently ${movementState.value}. 
                ${motionType.value}.
                Impulse: ${impulseStatus.value}.
                Steps: ${stepCount.value}.
                ${stepCadence.value}.
                ${avgStrideLength.value}.
                ${caloriesBurned.value}.
                ${activeMinutesToday.value}.
                ${speedEstimate.value}.
                ${displacementText.value}.
                ${altitudeText.value}.
                ${compassDirection.value}.
                ${lightLevel.value}.
                Accelerometer: ${accelData.value}.
                Gyroscope: ${gyroData.value}.
                Magnetometer: ${magnetData.value}.
                Orientation: ${orientationAngles.value}.
                Proximity: ${proximityReading.value}.
                Battery: ${batteryLevel.value}% (${chargingStatus.value}).
            """.trimIndent()
                speak(status)
            }) {
                Text(if (currentLanguage == Locale.UK) {
                    if (isSpeaking.value) "Stop" else "Read"
                } else {
                    if (isSpeaking.value) "停止" else "朗读"
                })
            }

            // Reset
            Button(onClick = {
                stopStopwatch()
                stopSensors()
                isCollecting.value = false
                elapsedTimeMillis.value = 0L
                laps.clear()
                accelData.value = "Waiting..."
                gyroData.value = "Waiting..."
                magnetData.value = "Waiting..."
                accelMagnitude.value = "Waiting..."
                movementState.value = "Waiting..."
                compassDirection.value = "Waiting..."
                stepCount.value = 0
                lightLevel.value = "Waiting..."
                speedEstimate.value = "Speed: 0.00 m/s"
                altitudeText.value = "Waiting..."
                displacement = 0.0
                displacementText.value = "Distance: 0.00 m"
                proximityReading.value = "Waiting..."
                impulseStatus.value = "None"
                motionType.value = "Motion: --"
                accelHistoryX.clear()
                accelHistoryY.clear()
                accelHistoryZ.clear()
                cadenceData.clear()
                gyroXHistory.clear()
                gyroYHistory.clear()
                gyroZHistory.clear()
                magnetXHistory.clear()
                magnetYHistory.clear()
                magnetZHistory.clear()
                orientationAngles.value = "Pitch: 0.00, Roll: 0.00, Yaw: 0.00"
                lightHistory.clear()
                altitudeHistory.clear()
                pitchHistory.clear()
                rollHistory.clear()
                yawHistory.clear()
                stepTimestamps.clear()
                stepCadence.value = "Cadence: -- steps/min"
                avgStrideLength.value = "Stride: -- m"
                activeStartTime = null
                totalActiveMillis = 0L
                activeMinutesToday.value = "Active Time: 0 min"
                caloriesBurned.value = "Calories: -- kcal"
                speedHistory.clear()
            }) {
                Text(if (currentLanguage == Locale.UK) "Reset" else "重置")
            }
        }

        // Save & Language Toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Button(onClick = { saveSensorDataToFile() }) {
                Text(if (currentLanguage == Locale.UK) "Save" else "保存")
            }

            var localLanguage by remember { mutableStateOf(currentLanguage) }
            var languageLabel by remember { mutableStateOf(if (localLanguage == Locale.UK) "中文" else "English") }

            Button(onClick = {
                localLanguage = if (localLanguage == Locale.UK) Locale("zh", "CN") else Locale.UK
                languageLabel = if (localLanguage == Locale.UK) "中文" else "English"
                val result = tts?.setLanguage(localLanguage)
                val message = if (localLanguage == Locale.UK) "Hello! Language set to English" else "你好! 语言已切换为中文"

                if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, null)
                } else {
                    tts?.speak("Selected language not supported", TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }) {
                Text(languageLabel)
            }

        }

        // Stopwatch Display
        val minutes = elapsedTimeMillis.value / 60000
        val seconds = (elapsedTimeMillis.value % 60000) / 1000
        val milliseconds = elapsedTimeMillis.value % 1000
        val formattedTime = "%02d:%02d:%03d".format(minutes, seconds, milliseconds)
        Text(
            text = if (currentLanguage == Locale.UK) "Time: $formattedTime" else "时间: $formattedTime",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
    }





    @Composable
    fun SensorsPage() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 64.dp, bottom = 16.dp), // Increased top padding
            verticalArrangement = Arrangement.spacedBy(16.dp) // Keeps spacing between sensor sections
        ) {
            // Speed
            SpeedSection(
                speedEstimate = speedEstimate,
                speedHistory = speedHistory
            )

            // Altitude
            AltitudeSection(
                altitudeText = altitudeText,
                altitudeHistory = altitudeHistory,
                maxGraphPoints = maxGraphPoints
            )

            // Compass
            CompassSection(
                compassDirection = compassDirection,
                azimuthDegrees = azimuthDegrees
            )

            // Light Levels
            LightLevelsSection(
                lightLevel = lightLevel,
                lightHistory = lightHistory,
                maxGraphPoints = maxGraphPoints
            )

            // Accelerometer
            AccelerometerSection(
                accelData = accelData,
                accelHistoryX = accelHistoryX,
                accelHistoryY = accelHistoryY,
                accelHistoryZ = accelHistoryZ,
                maxGraphPoints = maxGraphPoints
            )

            // Gyroscope
            GyroscopeSection(
                gyroData = gyroData,
                gyroXHistory = gyroXHistory,
                gyroYHistory = gyroYHistory,
                gyroZHistory = gyroZHistory,
                maxGraphPoints = maxGraphPoints
            )

            // Magnetometer
            MagnetometerSection(
                magnetData = magnetData,
                magnetXHistory = magnetXHistory,
                magnetYHistory = magnetYHistory,
                magnetZHistory = magnetZHistory,
                maxGraphPoints = maxGraphPoints
            )

            // Orientation
            OrientationSection(
                orientationAngles = orientationAngles,
                pitchHistory = pitchHistory,
                rollHistory = rollHistory,
                yawHistory = yawHistory,
                maxGraphPoints = maxGraphPoints,
                currentLanguage = currentLanguage
            )

            // 3D Orientation
            Orientation3DSection(
                pitch = visualPitch.value,
                roll = visualRoll.value,
                yaw = visualYaw.value
            )

            // Proximity Sensor
            ProximitySection(
                proximityReading = proximityReading,
                currentLanguage = currentLanguage
            )
            GravityWellVisualizer(
                pitch = gravityPitch.value,
                roll = gravityRoll.value,
                accelerationMagnitude = gravityMagnitude.value
            )
        }
    }



    @Composable
    fun MainControlsPage() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 64.dp, bottom = 12.dp), // Increased top padding
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Controls Section (Buttons, toggles, etc.)
            ControlsSection(
                isDarkMode = isDarkMode,
                coachModeOn = coachModeOn,
                isCollecting = isCollecting,
                elapsedTimeMillis = elapsedTimeMillis,
                laps = laps,
                stepCount = stepCount,
                accelMagnitude = accelMagnitude,
                movementState = movementState,
                motionType = motionType,
                impulseStatus = impulseStatus,
                stepCadence = stepCadence,
                avgStrideLength = avgStrideLength,
                caloriesBurned = caloriesBurned,
                activeMinutesToday = activeMinutesToday,
                speedEstimate = speedEstimate,
                displacementText = displacementText,
                altitudeText = altitudeText,
                compassDirection = compassDirection,
                lightLevel = lightLevel,
                accelData = accelData,
                gyroData = gyroData,
                magnetData = magnetData,
                orientationAngles = orientationAngles,
                proximityReading = proximityReading,
                batteryLevel = batteryLevel,
                chargingStatus = chargingStatus,
                isSpeaking = isSpeaking,
                currentLanguage = currentLanguage,
                tts = tts
            )

            // Acceleration Magnitude Section
            AccelerationMagnitudeSection(
                accelMagnitude = accelMagnitude,
                movementState = movementState,
                motionType = motionType,
                dotTrail = dotTrail,
                impulseStatus = impulseStatus,
                motionCategories = motionCategories,
                currentLanguage = currentLanguage
            )

            // Steps and Activity
            StepsActivitySection(
                stepCount = stepCount,
                stepGoal = stepGoal,
                stepCadence = stepCadence,
                cadenceData = cadenceData,
                avgStrideLength = avgStrideLength,
                caloriesBurned = caloriesBurned,
                totalActiveMillis = totalActiveMillis,
                movementGoalMinutes = movementGoalMinutes,
                currentLanguage = currentLanguage
            )

            // Distance Section
            var isExpandedDistance by remember { mutableStateOf(true) }
            DistanceSectionFramework(
                isExpandedDistance = isExpandedDistance,
                onToggleExpand = { isExpandedDistance = !isExpandedDistance },
                displacementText = displacementText
            )

            // Battery Section
            var isExpandedBattery by remember { mutableStateOf(true) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x40C9C9C9))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpandedBattery = !isExpandedBattery }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentLanguage == Locale.UK) "Battery" else "电池",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Icon(
                        imageVector = if (isExpandedBattery) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand/Collapse"
                    )
                }

                if (isExpandedBattery) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (currentLanguage == Locale.UK) "Battery Level: ${batteryLevel.value}%" else "电池电量: ${batteryLevel.value}%"
                        )
                        Text(
                            text = if (currentLanguage == Locale.UK) "Status: ${chargingStatus.value}" else "状态: ${chargingStatus.value}"
                        )
                    }

                    val batteryProgress = (batteryLevel.value.toFloat() / 100).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = batteryProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .padding(vertical = 8.dp),
                        color = if (chargingStatus.value == "Charging") Color(0xFF4CAF50) else Color(0xFF2196F3),
                        trackColor = Color(0xFFB0BEC5)
                    )
                }
            }

            // Password Status
            PasswordStatusDisplay(
                passwordStatus = passwordStatus.value,
                failedAttempts = failedAttempts,
                lockoutStartTime = lockoutStartTime,
                lockoutDuration = lockoutDuration
            )

            // Laps Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x40C9C9C9))
                    .padding(8.dp)
            ) {
                var isExpandedLaps by remember { mutableStateOf(true) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpandedLaps = !isExpandedLaps },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentLanguage == Locale.UK) "Laps:" else "圈数:",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Icon(
                        imageVector = if (isExpandedLaps) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }

                if (isExpandedLaps) {
                    laps.forEachIndexed { i, lap ->
                        Text(
                            text = if (currentLanguage == Locale.UK) "Lap ${i + 1}: $lap" else "圈 ${i + 1}: $lap"
                        )
                    }
                }
            }
        }
    }



    @Composable
    fun StatsPage(currentPage: Int) {
    Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 64.dp, bottom = 16.dp), // Added top padding
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x40C9C9C9))
                    .padding(16.dp)
            ) {
                val avgStrideLengthMeters = 0.78
                val earthCircumferenceMeters = 40_075_000.0

                val distanceMeters = allTimeSteps * avgStrideLengthMeters
                val percentEarth = (distanceMeters / earthCircumferenceMeters) * 100
                val activeHours = allTimeActiveMillis / 3600000.0
                val earthRotationPercent = (activeHours / 24.0) * 100
                val avgAltitude = if (allTimeAltitudeCount > 0) {
                    allTimeAltitudeSum / allTimeAltitudeCount
                } else 0.0

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentLanguage == Locale.UK) "🏆          All-Time Stats          🏆" else "🏆  历史数据  🏆",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }


                    Divider(color = Color.DarkGray, thickness = 1.dp)

                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "• Total Steps: $allTimeSteps"
                        } else {
                            "• 总步数: $allTimeSteps"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "   🌍 That’s %.5f%% of Earth's circumference".format(percentEarth)
                        } else {
                            "   🌍 约占地球周长的 %.5f%%".format(percentEarth)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )



                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "• Active Time: ${(allTimeActiveMillis / 60000)} minutes"
                        } else {
                            "• 活跃时间: ${(allTimeActiveMillis / 60000)} 分钟"
                        }
                    )
                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "   🌍 Earth rotated ${"%.3f".format(earthRotationPercent)}% of a turn in this time"
                        } else {
                            "   🌍 在你的活跃时间里，地球自转了 ${"%.3f".format(earthRotationPercent)}% 圈"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    val caloriesValue = allTimeCalories

                    val isPizza = remember { (0..1).random() == 0 }

                    val equivalentText = if (isPizza) {
                        val pizzaEquivalent = caloriesValue / 285f
                        "   🍕 Equivalent to ${"%.3f".format(pizzaEquivalent)} slices of pizza"
                    } else {
                        val chocolateEquivalent = caloriesValue / 200f
                        "   🍫 Equivalent to ${"%.3f".format(chocolateEquivalent)} chocolate bars"
                    }

                    Text(
                        text = if (currentLanguage == Locale.UK) {
                            "• Calories Burned: %.2f kcal".format(allTimeCalories)
                        } else {
                            "• 卡路里消耗: %.2f 千卡".format(allTimeCalories)
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = equivalentText,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    val avgSpeed = if (allTimeSpeedCount > 0) {
                        allTimeSpeedSum / allTimeSpeedCount
                    } else 0.0

                    Text(
                        text = "• Average Speed: %.2f km/h".format(avgSpeed * 3.6), // Convert m/s to km/h
                        style = MaterialTheme.typography.bodyLarge
                    )


                    Text(
                        text = if (allTimeAverageSpeed * 3.6 < 5) "   🚶 Slow walking pace"
                        else if (allTimeAverageSpeed * 3.6 < 15) "   🚴 Similar to cycling speed"
                        else "   🚗 Similar to city traffic",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )


                    // ---- Combined Average Altitude with Landmark Reference ----
                    val avgAltitude =
                        if (allTimeAltitudeCount > 0) allTimeAltitudeSum / allTimeAltitudeCount else 0.0

                    val altitudeCategory = when {
                        avgAltitude < 50 -> "Near sea level"
                        avgAltitude < 200 -> "Low elevation"
                        avgAltitude < 1000 -> "Moderate elevation"
                        else -> "High altitude"
                    }

                    val referenceHeightsWithLandmarks = mapOf(
                        10 to "a two‑story building (~10m)",
                        20 to "a four‑story building (~20m)",
                        50 to "the Leaning Tower of Pisa (~56m)",
                        100 to "a small skyscraper (~100m)",
                        200 to "the Golden Gate Bridge tower (~227m)",
                        300 to "a tall office block (~300m)",
                        500 to "a major city skyscraper (~500m)",
                        1000 to "a mega‑tower (~1000m)"
                    )

                    val threshold = referenceHeightsWithLandmarks.keys
                        .filter { avgAltitude >= it }
                        .maxOrNull()

                    val landmarkRef = if (threshold != null) {
                        "About as tall as ${referenceHeightsWithLandmarks[threshold]}"
                    } else {
                        "Below 10m (ground level)"
                    }

                    Text(
                        text = "• Average Altitude: %.2f m".format(avgAltitude),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = "   ⛰️ $altitudeCategory. $landmarkRef.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        WeeklyStatsSection(animateBars = currentPage == 2)
    }
    }
}


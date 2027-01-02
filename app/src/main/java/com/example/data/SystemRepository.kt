package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.KeyguardManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.StatFs
import android.os.UserHandle
import android.os.UserManager
import android.provider.MediaStore
import android.provider.Settings
import android.view.Display
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.example.model.BluetoothDetails
import com.example.model.BluetoothDeviceItem
import com.example.model.DefaultAppEntry
import com.example.model.HomeLauncherStatus
import com.example.model.InstalledApp
import com.example.model.PermissionAuditEntry
import com.example.model.RingerModeOption
import com.example.model.SettingsEnvironmentInfo
import com.example.model.SystemTelemetry
import com.example.model.WifiConnectionDetails
import com.example.model.WifiNetworkItem
import com.example.model.WorkProfileStatus
import java.net.Inet4Address
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class SystemRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val cameraManager =
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val launcherApps =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
    private val userManager =
        context.getSystemService(Context.USER_SERVICE) as? UserManager

    enum class WorkProfileToggleResult {
        SUCCESS,
        REQUIRES_DEFAULT_HOME,
        UNSUPPORTED_API,
        NO_WORK_PROFILE,
        FAILED
    }

    private var torchCameraId: String? = null
    private var torchEnabled = false
    private var torchMaxStrength = 1
    private var torchCurrentStrength = 1

    @Volatile
    private var latestCallbackWifiInfo: WifiInfo? = null

    init {
        torchCameraId = runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
        val id = torchCameraId
        if (id != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                val chars = cameraManager?.getCameraCharacteristics(id)
                val maxLevel = chars?.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                val defaultLevel = chars?.get(CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL) ?: 1
                torchMaxStrength = maxLevel.coerceAtLeast(1)
                torchCurrentStrength = defaultLevel.coerceIn(1, torchMaxStrength)
            }
        }
    }

    companion object {
        fun dedupeAndSortWifiNetworks(
            raw: List<WifiNetworkItem>,
            query: String = ""
        ): List<WifiNetworkItem> {
            val normalizedQuery = query.trim().lowercase()
            return raw
                .filter { it.ssid.isNotBlank() }
                .groupBy { it.ssid }
                .map { (_, items) ->
                    items.maxWith(
                        compareBy<WifiNetworkItem> { it.isConnected }
                            .thenBy { it.signalLevel }
                    )
                }
                .filter {
                    normalizedQuery.isEmpty() || it.ssid.lowercase().contains(normalizedQuery)
                }
                .sortedWith(
                    compareByDescending<WifiNetworkItem> { it.isConnected }
                        .thenByDescending { it.signalLevel }
                        .thenBy { it.ssid.lowercase() }
                )
        }

        fun mergeBluetoothDevices(
            paired: List<BluetoothDeviceItem>,
            discovered: List<BluetoothDeviceItem>,
            query: String = ""
        ): List<BluetoothDeviceItem> {
            val normalizedQuery = query.trim().lowercase()
            val pairedAddresses = paired.map { it.address.uppercase() }.toSet()
            val uniqueDiscovered = discovered
                .distinctBy { it.address.uppercase() }
                .filterNot { it.address.uppercase() in pairedAddresses }
            return (paired + uniqueDiscovered).filter {
                normalizedQuery.isEmpty() ||
                    it.name.lowercase().contains(normalizedQuery) ||
                    it.categoryLabel.lowercase().contains(normalizedQuery)
            }
        }
    }

    private fun resolveUserHandleBySerial(serial: Long): UserHandle? {
        val um = userManager ?: return null
        return runCatching {
            um.userProfiles.firstOrNull { um.getSerialNumberForUser(it) == serial }
        }.getOrNull()
    }

    private fun findWorkProfileHandle(): UserHandle? {
        val um = userManager ?: return null
        val myHandle = Process.myUserHandle()
        return runCatching {
            um.userProfiles.firstOrNull { it != myHandle }
        }.getOrNull()
    }

    fun readWorkProfileStatus(): WorkProfileStatus {
        val um = userManager ?: return WorkProfileStatus()
        val workHandle = findWorkProfileHandle() ?: return WorkProfileStatus()
        val isPaused = runCatching { um.isQuietModeEnabled(workHandle) }.getOrDefault(false)
        val serial = runCatching { um.getSerialNumberForUser(workHandle) }.getOrNull()
        return WorkProfileStatus(
            hasWorkProfile = true,
            isPaused = isPaused,
            workProfileSerial = serial
        )
    }

    fun requestWorkProfilePaused(pause: Boolean): WorkProfileToggleResult {
        val um = userManager ?: return WorkProfileToggleResult.NO_WORK_PROFILE
        val workHandle = findWorkProfileHandle() ?: return WorkProfileToggleResult.NO_WORK_PROFILE
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return WorkProfileToggleResult.UNSUPPORTED_API
        }
        return try {
            val handled = um.requestQuietModeEnabled(pause, workHandle)
            if (handled) WorkProfileToggleResult.SUCCESS else WorkProfileToggleResult.REQUIRES_DEFAULT_HOME
        } catch (_: SecurityException) {
            WorkProfileToggleResult.REQUIRES_DEFAULT_HOME
        } catch (_: Exception) {
            WorkProfileToggleResult.FAILED
        }
    }

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val selfPackage = context.packageName
        val la = launcherApps
        val um = userManager
        val profiles = runCatching { um?.userProfiles.orEmpty() }.getOrDefault(emptyList())

        if (la != null && um != null && profiles.isNotEmpty()) {
            val myHandle = Process.myUserHandle()
            val collected = mutableListOf<InstalledApp>()
            for (profile in profiles) {
                val isWork = profile != myHandle
                val serial = runCatching { um.getSerialNumberForUser(profile) }.getOrDefault(0L)
                val activityInfos = runCatching {
                    la.getActivityList(null, profile)
                }.getOrDefault(emptyList())
                for (info in activityInfos) {
                    val component = info.componentName
                    val pkg = component.packageName
                    if (!isWork && pkg == selfPackage) continue
                    val label = info.label?.toString()?.trim().orEmpty().ifEmpty { pkg }
                    val icon = runCatching {
                        val drawable = runCatching { info.getBadgedIcon(0) }
                            .getOrElse { info.getIcon(0) }
                        drawableToImageBitmap(drawable)
                    }.getOrNull()
                    val isSystem = (info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    collected.add(
                        InstalledApp(
                            packageName = pkg,
                            activityName = component.className,
                            label = label,
                            icon = icon,
                            isSystemApp = isSystem,
                            isWorkProfile = isWork,
                            userSerialNumber = serial
                        )
                    )
                }
            }
            if (collected.isNotEmpty()) {
                return@withContext collected
                    .distinctBy { "${it.appKey}/${it.activityName}" }
                    .sortedBy { it.label.lowercase() }
            }
        }

        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkg }
                val icon = runCatching {
                    drawableToImageBitmap(info.loadIcon(packageManager))
                }.getOrNull()
                val isSystem = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = icon,
                    isSystemApp = isSystem
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        val profileFilter = IntentFilter().apply {
            addAction(Intent.ACTION_MANAGED_PROFILE_ADDED)
            addAction(Intent.ACTION_MANAGED_PROFILE_REMOVED)
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                addAction(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
            }
        }
        ContextCompat.registerReceiver(context, receiver, pkgFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
        ContextCompat.registerReceiver(context, receiver, profileFilter, ContextCompat.RECEIVER_EXPORTED)

        val laCallback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
                trySend(Unit)
            }
            override fun onPackageAdded(packageName: String?, user: UserHandle?) {
                trySend(Unit)
            }
            override fun onPackageChanged(packageName: String?, user: UserHandle?) {
                trySend(Unit)
            }
            override fun onPackagesAvailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean
            ) {
                trySend(Unit)
            }
            override fun onPackagesUnavailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean
            ) {
                trySend(Unit)
            }
        }
        val registeredCallback = runCatching {
            launcherApps?.registerCallback(laCallback, Handler(Looper.getMainLooper()))
            true
        }.getOrDefault(false)

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
            if (registeredCallback) {
                runCatching { launcherApps?.unregisterCallback(laCallback) }
            }
        }
    }

    fun observeSystemTelemetry(): Flow<SystemTelemetry> = callbackFlow {
        fun emitSnapshot() {
            trySend(readCurrentTelemetry())
        }

        emitSnapshot()

        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                emitSnapshot()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            @Suppress("DEPRECATION")
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(WifiManager.RSSI_CHANGED_ACTION)
        }
        ContextCompat.registerReceiver(
            context,
            batteryReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = emitSnapshot()
            override fun onLost(network: Network) = emitSnapshot()
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) = emitSnapshot()
        }
        val callbackRegistered = runCatching {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
            true
        }.getOrDefault(false)

        val wifiLocationCallback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            object : ConnectivityManager.NetworkCallback(FLAG_INCLUDE_LOCATION_INFO) {
                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    latestCallbackWifiInfo = networkCapabilities.transportInfo as? WifiInfo
                    emitSnapshot()
                }

                override fun onLost(network: Network) {
                    latestCallbackWifiInfo = null
                    emitSnapshot()
                }
            }
        } else null
        val wifiCallbackRegistered = if (wifiLocationCallback != null) {
            runCatching {
                val request = NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .build()
                connectivityManager.registerNetworkCallback(request, wifiLocationCallback)
                true
            }.getOrDefault(false)
        } else false

        awaitClose {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            if (callbackRegistered) {
                runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
            }
            if (wifiCallbackRegistered && wifiLocationCallback != null) {
                runCatching { connectivityManager.unregisterNetworkCallback(wifiLocationCallback) }
            }
        }
    }

    fun readCurrentTelemetry(): SystemTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || plugged != 0
        val batteryPlugSource = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> null
        }
        val rawHealth = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val batteryHealth = when (rawHealth) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> null
        }
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val batteryTemperatureC = if (rawTemp > 0) rawTemp / 10f else null
        val rawVoltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val batteryVoltageMv = if (rawVoltage > 0) rawVoltage else null

        var isWifi = false
        var isCellular = false
        runCatching {
            val activeNetwork = connectivityManager.activeNetwork
            val caps = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
            if (caps != null) {
                isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                isCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            }
        }

        val networkLabel = when {
            isWifi -> "Wi-Fi Connected"
            isCellular -> "Mobile Data"
            else -> "No Internet"
        }

        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val isMuted = curVol == 0
        val maxRingVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
        val curRingVol = audioManager.getStreamVolume(AudioManager.STREAM_RING)
        val maxAlarmVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
        val curAlarmVol = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)

        val brightness = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        }.getOrDefault(140).coerceIn(0, 255)
        val canWriteBrightness = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

        val wifiDetails = readWifiDetails(isWifi)
        val bluetoothDetails = readBluetoothDetails()

        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availRamMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.totalBytes.toFloat()
        val availBytes = statFs.availableBytes.toFloat()
        val gbDivisor = 1024f * 1024f * 1024f
        val totalGb = (totalBytes / gbDivisor).coerceAtLeast(1f)
        val usedGb = ((totalBytes - availBytes) / gbDivisor).coerceAtLeast(0f)

        val model = listOfNotNull(
            Build.MANUFACTURER?.replaceFirstChar { it.uppercase() },
            Build.MODEL
        ).distinct().joinToString(" ").ifBlank { "Android Device" }

        val ringerMode = when (runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)) {
            AudioManager.RINGER_MODE_VIBRATE -> RingerModeOption.VIBRATE
            AudioManager.RINGER_MODE_SILENT -> RingerModeOption.SILENT
            else -> RingerModeOption.NORMAL
        }

        val displayManager = context.getSystemService(DisplayManager::class.java)
        val defaultDisplay = runCatching { displayManager?.getDisplay(Display.DEFAULT_DISPLAY) }.getOrNull()
        val connectedDisplaysCount = runCatching { displayManager?.displays?.size ?: 1 }.getOrDefault(1)
        val resMetrics = context.resources.displayMetrics
        val physicalMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching { defaultDisplay?.mode }.getOrNull()
        } else null
        val screenW = (physicalMode?.physicalWidth ?: resMetrics.widthPixels).coerceAtLeast(1)
        val screenH = (physicalMode?.physicalHeight ?: resMetrics.heightPixels).coerceAtLeast(1)
        val refreshHz = (
            physicalMode?.refreshRate?.roundToInt()
                ?: runCatching { defaultDisplay?.refreshRate?.roundToInt() }.getOrNull()
                ?: 60
            ).coerceAtLeast(30)
        val hdrTypes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            @Suppress("DEPRECATION")
            runCatching { defaultDisplay?.hdrCapabilities?.supportedHdrTypes?.toList().orEmpty() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val hdrNames = hdrTypes.mapNotNull { type ->
            when (type) {
                Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION -> "Dolby Vision"
                Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS -> "HDR10+"
                Display.HdrCapabilities.HDR_TYPE_HDR10 -> "HDR10"
                Display.HdrCapabilities.HDR_TYPE_HLG -> "HLG"
                else -> null
            }
        }.distinct()
        val isHdrSupported = hdrNames.isNotEmpty()
        val hdrTypesLabel = if (isHdrSupported) {
            "Supported (${hdrNames.joinToString(", ")})"
        } else {
            "SDR (Standard dynamic range)"
        }

        return SystemTelemetry(
            batteryPercent = batteryPercent.coerceIn(0, 100),
            isCharging = isCharging,
            batteryPlugSource = batteryPlugSource,
            batteryHealth = batteryHealth,
            batteryTemperatureC = batteryTemperatureC,
            batteryVoltageMv = batteryVoltageMv,
            isWifiConnected = isWifi,
            isCellularConnected = isCellular,
            networkLabel = networkLabel,
            mediaVolume = curVol,
            maxMediaVolume = maxVol,
            isMuted = isMuted,
            ringVolume = curRingVol,
            maxRingVolume = maxRingVol,
            alarmVolume = curAlarmVol,
            maxAlarmVolume = maxAlarmVol,
            ringerMode = ringerMode,
            brightnessLevel = brightness,
            canWriteBrightness = canWriteBrightness,
            isBluetoothEnabled = bluetoothDetails.isEnabled,
            wifiDetails = wifiDetails,
            bluetoothDetails = bluetoothDetails,
            hasTorch = torchCameraId != null,
            isFlashlightOn = torchEnabled,
            torchMaxStrength = torchMaxStrength,
            torchStrength = torchCurrentStrength,
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            totalStorageGb = totalGb,
            usedStorageGb = usedGb,
            deviceModel = model,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            screenWidthPx = screenW,
            screenHeightPx = screenH,
            densityDpi = resMetrics.densityDpi,
            refreshRateHz = refreshHz,
            isHdrSupported = isHdrSupported,
            hdrTypesLabel = hdrTypesLabel,
            connectedDisplaysCount = connectedDisplaysCount
        )
    }

    @SuppressLint("MissingPermission")
    private fun readWifiDetails(isWifiConnected: Boolean): WifiConnectionDetails {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val isEnabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(isWifiConnected)
        if (!isWifiConnected) {
            return WifiConnectionDetails(isWifiEnabled = isEnabled, isConnected = false)
        }
        val activeNetwork = runCatching { connectivityManager.activeNetwork }.getOrNull()
        val caps = activeNetwork?.let { runCatching { connectivityManager.getNetworkCapabilities(it) }.getOrNull() }
        val linkProps = activeNetwork?.let { runCatching { connectivityManager.getLinkProperties(it) }.getOrNull() }
        val callbackWifiInfo = latestCallbackWifiInfo
        val capsWifiInfo: WifiInfo? = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                caps?.transportInfo as? WifiInfo
            } else null
        }.getOrNull()
        @Suppress("DEPRECATION")
        val legacyWifiInfo: WifiInfo? = runCatching { wifiManager?.connectionInfo }.getOrNull()

        val wifiInfos = listOfNotNull(callbackWifiInfo, capsWifiInfo, legacyWifiInfo)
        val primaryWifiInfo = wifiInfos.firstOrNull()

        fun sanitizeSsid(raw: String?): String? {
            val cleaned = raw?.trim()?.trim('"') ?: return null
            if (cleaned.isBlank() ||
                cleaned.equals("<unknown ssid>", ignoreCase = true) ||
                cleaned.equals("0x", ignoreCase = true)
            ) {
                return null
            }
            return cleaned
        }

        val activeBssid = wifiInfos
            .mapNotNull { info ->
                runCatching { info.bssid }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() && it != "02:00:00:00:00:00" }
            }
            .firstOrNull()

        val scanResults: List<ScanResult> = if (wifiManager != null && hasLocationPermission()) {
            runCatching { wifiManager.scanResults.orEmpty() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val matchedScanResult = if (activeBssid != null) {
            scanResults.firstOrNull { it.BSSID.equals(activeBssid, ignoreCase = true) }
        } else null

        val scanResultSsid = matchedScanResult?.let { sr ->
            val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                sr.wifiSsid?.toString()
            } else {
                @Suppress("DEPRECATION")
                sr.SSID
            }
            sanitizeSsid(raw)
        }

        val cleanSsid = wifiInfos.firstNotNullOfOrNull { sanitizeSsid(it.ssid) } ?: scanResultSsid

        val linkSpeed = wifiInfos.firstNotNullOfOrNull { info ->
            info.linkSpeed.takeIf { it > 0 }
        }
        val freq = wifiInfos.firstNotNullOfOrNull { info ->
            info.frequency.takeIf { it > 0 }
        } ?: matchedScanResult?.frequency?.takeIf { it > 0 }

        val rssi = wifiInfos.firstNotNullOfOrNull { info ->
            info.rssi.takeIf { it in -126..-1 }
        } ?: matchedScanResult?.level ?: -60

        val signalLevel = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wifiManager != null) {
                wifiManager.calculateSignalLevel(rssi).coerceIn(0, 4)
            } else {
                @Suppress("DEPRECATION")
                WifiManager.calculateSignalLevel(rssi, 5).coerceIn(0, 4)
            }
        }.getOrDefault(3)

        val wifiStandardLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && primaryWifiInfo != null) {
            when (runCatching { primaryWifiInfo.wifiStandard }.getOrDefault(0)) {
                ScanResult.WIFI_STANDARD_11BE -> "Wi-Fi 7 (802.11be)"
                ScanResult.WIFI_STANDARD_11AX -> "Wi-Fi 6 (802.11ax)"
                ScanResult.WIFI_STANDARD_11AC -> "Wi-Fi 5 (802.11ac)"
                ScanResult.WIFI_STANDARD_11N -> "Wi-Fi 4 (802.11n)"
                ScanResult.WIFI_STANDARD_LEGACY -> "Wi-Fi (802.11a/b/g)"
                else -> null
            }
        } else null

        val securitySummary = matchedScanResult?.capabilities?.uppercase()?.let { srCaps ->
            when {
                srCaps.contains("SAE") -> "Connected, WPA3 secured"
                srCaps.contains("WPA2") -> "Connected, WPA2 secured"
                srCaps.contains("WPA") || srCaps.contains("EAP") -> "Connected, WPA secured"
                srCaps.contains("WEP") -> "Connected, WEP secured"
                else -> "Connected, open network"
            }
        }

        val ipAddress = linkProps?.linkAddresses
            ?.mapNotNull { it.address as? Inet4Address }
            ?.firstOrNull()
            ?.hostAddress

        val gatewayAddress = linkProps?.routes
            ?.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }
            ?.gateway
            ?.hostAddress

        val dnsServersLabel = linkProps?.dnsServers
            ?.mapNotNull { (it as? Inet4Address)?.hostAddress }
            ?.takeIf { it.isNotEmpty() }
            ?.joinToString(", ")

        return WifiConnectionDetails(
            isWifiEnabled = isEnabled,
            isConnected = true,
            ssid = cleanSsid,
            linkSpeedMbps = linkSpeed,
            frequencyMhz = freq,
            signalLevel = signalLevel,
            ipAddress = ipAddress,
            bssid = activeBssid,
            wifiStandardLabel = wifiStandardLabel,
            gatewayAddress = gatewayAddress,
            dnsServersLabel = dnsServersLabel,
            securitySummary = securitySummary
        )
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationEnabled(): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lm.isLocationEnabled
            } else {
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }.getOrDefault(false)
    }

    fun hasBluetoothScanPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            hasLocationPermission()
        }
    }

    fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun readCachedWifiNetworks(connectedSsid: String?): List<WifiNetworkItem> {
        if (!hasLocationPermission()) return emptyList()
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return emptyList()
        val results: List<ScanResult> = runCatching { wm.scanResults.orEmpty() }.getOrDefault(emptyList())
        val items = results.mapNotNull { sr ->
            val ssid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                sr.wifiSsid?.toString()?.trim('"')
            } else {
                @Suppress("DEPRECATION")
                sr.SSID?.trim('"')
            }?.takeIf { it.isNotBlank() && !it.equals("<unknown ssid>", ignoreCase = true) }
                ?: return@mapNotNull null
            val sig = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    wm.calculateSignalLevel(sr.level).coerceIn(0, 4)
                } else {
                    @Suppress("DEPRECATION")
                    WifiManager.calculateSignalLevel(sr.level, 5).coerceIn(0, 4)
                }
            }.getOrDefault(2)
            val caps = sr.capabilities.orEmpty().uppercase()
            val isSecured = caps.contains("WPA") || caps.contains("WEP") ||
                caps.contains("SAE") || caps.contains("EAP")
            WifiNetworkItem(
                ssid = ssid,
                bssid = sr.BSSID.orEmpty(),
                signalLevel = sig,
                frequencyMhz = sr.frequency.takeIf { it > 0 },
                isSecured = isSecured,
                isConnected = connectedSsid != null && ssid == connectedSsid
            )
        }
        return dedupeAndSortWifiNetworks(items)
    }

    fun observeWifiScan(connectedSsid: String?): Flow<Pair<Boolean, List<WifiNetworkItem>>> = callbackFlow {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        if (wm == null || !hasLocationPermission()) {
            trySend(false to emptyList())
            close()
            return@callbackFlow
        }
        val initial = readCachedWifiNetworks(connectedSsid)
        trySend(true to initial)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val updated = readCachedWifiNetworks(connectedSsid)
                trySend(false to updated)
            }
        }
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)

        val started = runCatching {
            @Suppress("DEPRECATION")
            wm.startScan()
        }.getOrDefault(false)
        if (!started) {
            trySend(false to initial)
        }

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    @SuppressLint("MissingPermission")
    fun observeBluetoothDiscovery(): Flow<Pair<Boolean, BluetoothDeviceItem?>> = callbackFlow {
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = runCatching { btManager?.adapter }.getOrNull()
        if (adapter == null || !adapter.isEnabled || !hasBluetoothScanPermission()) {
            trySend(false to null)
            close()
            return@callbackFlow
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }
                        if (device != null) {
                            val name = if (hasBluetoothConnectPermission()) {
                                runCatching { device.name }.getOrNull()
                            } else null
                            val displayName = name?.takeIf { it.isNotBlank() } ?: device.address ?: return
                            val item = BluetoothDeviceItem(
                                name = displayName,
                                address = device.address.orEmpty(),
                                categoryLabel = if (hasBluetoothConnectPermission()) {
                                    describeBluetoothClass(device)
                                } else "Nearby device",
                                isPaired = false
                            )
                            trySend(true to item)
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        trySend(false to null)
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)

        runCatching {
            if (adapter.isDiscovering) adapter.cancelDiscovery()
            adapter.startDiscovery()
        }.onSuccess { started ->
            trySend(started to null)
        }.onFailure {
            trySend(false to null)
        }

        awaitClose {
            runCatching {
                if (hasBluetoothScanPermission() && adapter.isDiscovering) {
                    adapter.cancelDiscovery()
                }
            }
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun toggleWifiOrOpenPanel(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wm != null) {
                val target = !wm.isWifiEnabled
                val ok = runCatching {
                    @Suppress("DEPRECATION")
                    wm.isWifiEnabled = target
                    true
                }.getOrDefault(false)
                if (ok) return if (target) "Wi-Fi turning on..." else "Wi-Fi turning off..."
            }
        }
        openWifiPanel()
        return null
    }

    fun createBluetoothEnableIntent(): Intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)

    @SuppressLint("MissingPermission")
    private fun readBluetoothDetails(): BluetoothDetails {
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = runCatching { btManager?.adapter }.getOrNull()
            ?: return BluetoothDetails(
                hasAdapter = false,
                isEnabled = false,
                hasPermission = true,
                hasScanPermission = hasBluetoothScanPermission()
            )
        val hasPerm = hasBluetoothConnectPermission()
        val hasScanPerm = hasBluetoothScanPermission()
        val isEnabled = runCatching { adapter.isEnabled }.getOrDefault(false)
        if (!hasPerm) {
            return BluetoothDetails(
                hasAdapter = true,
                isEnabled = isEnabled,
                hasPermission = false,
                hasScanPermission = hasScanPerm,
                pairedDevices = emptyList()
            )
        }
        val devices = runCatching {
            adapter.bondedDevices.orEmpty().map { dev ->
                BluetoothDeviceItem(
                    name = dev.name?.takeIf { it.isNotBlank() } ?: dev.address,
                    address = dev.address,
                    categoryLabel = describeBluetoothClass(dev),
                    isPaired = true
                )
            }.sortedBy { it.name.lowercase() }
        }.getOrDefault(emptyList())

        return BluetoothDetails(
            hasAdapter = true,
            isEnabled = isEnabled,
            hasPermission = true,
            hasScanPermission = hasScanPerm,
            pairedDevices = devices
        )
    }

    @SuppressLint("MissingPermission")
    private fun describeBluetoothClass(device: BluetoothDevice): String {
        val major = runCatching { device.bluetoothClass?.majorDeviceClass }.getOrNull()
        return when (major) {
            BluetoothClass.Device.Major.AUDIO_VIDEO -> "Audio device"
            BluetoothClass.Device.Major.COMPUTER -> "Computer"
            BluetoothClass.Device.Major.PHONE -> "Phone"
            BluetoothClass.Device.Major.WEARABLE -> "Wearable"
            BluetoothClass.Device.Major.PERIPHERAL -> "Keyboard / Mouse"
            else -> "Paired device"
        }
    }

    fun setMediaVolume(level: Int) {
        runCatching {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, level.coerceIn(0, max), 0)
        }
    }

    fun setRingVolume(level: Int) {
        runCatching {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
            audioManager.setStreamVolume(AudioManager.STREAM_RING, level.coerceIn(0, max), 0)
        }
    }

    fun setAlarmVolume(level: Int) {
        runCatching {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, level.coerceIn(0, max), 0)
        }
    }

    /**
     * Returns true if applied, or false if Do Not Disturb / Notification Policy access is required.
     */
    fun setRingerMode(option: RingerModeOption): Boolean {
        val target = when (option) {
            RingerModeOption.NORMAL -> AudioManager.RINGER_MODE_NORMAL
            RingerModeOption.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
            RingerModeOption.SILENT -> AudioManager.RINGER_MODE_SILENT
        }
        if (option == RingerModeOption.SILENT) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            if (nm != null && !nm.isNotificationPolicyAccessGranted) {
                return false
            }
        }
        return runCatching {
            audioManager.ringerMode = target
            true
        }.getOrDefault(false)
    }

    fun openNotificationPolicySettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure { openSoundSettings() }
    }

    fun openLocationSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure { openSystemSettings() }
    }

    fun setSystemBrightness(level: Int): Boolean {
        val clamped = level.coerceIn(0, 255)
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                clamped
            )
            true
        }.getOrDefault(false)
    }

    fun toggleMute() {
        runCatching {
            val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (cur > 0) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
            } else {
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (max / 2).coerceAtLeast(1), 0)
            }
        }
    }

    fun setTorchEnabled(enabled: Boolean): Boolean {
        val id = torchCameraId ?: return false
        return runCatching {
            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && torchMaxStrength > 1) {
                cameraManager?.turnOnTorchWithStrengthLevel(id, torchCurrentStrength.coerceIn(1, torchMaxStrength))
            } else {
                cameraManager?.setTorchMode(id, enabled)
            }
            torchEnabled = enabled
            enabled
        }.getOrElse {
            torchEnabled = false
            false
        }
    }

    fun setTorchStrength(level: Int): Int {
        val clamped = level.coerceIn(1, torchMaxStrength.coerceAtLeast(1))
        torchCurrentStrength = clamped
        val id = torchCameraId ?: return clamped
        if (torchEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && torchMaxStrength > 1) {
            runCatching {
                cameraManager?.turnOnTorchWithStrengthLevel(id, clamped)
            }
        }
        return clamped
    }

    fun toggleFlashlight(): Boolean {
        return setTorchEnabled(!torchEnabled)
    }

    fun launchApp(app: InstalledApp): Boolean {
        val component = ComponentName(app.packageName, app.activityName)
        if (app.isWorkProfile) {
            val la = launcherApps ?: return false
            val targetHandle = resolveUserHandleBySerial(app.userSerialNumber) ?: findWorkProfileHandle() ?: return false
            return runCatching {
                la.startMainActivity(component, targetHandle, null, null)
                true
            }.getOrDefault(false)
        }
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                this.component = component
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (fallback != null) {
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun openDefaultBrowser(): Boolean {
        return openExternalUrl("https://www.google.com")
    }

    fun openExternalUrl(url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(app: InstalledApp) {
        if (app.isWorkProfile) {
            val la = launcherApps
            val targetHandle = resolveUserHandleBySerial(app.userSerialNumber) ?: findWorkProfileHandle()
            if (la != null && targetHandle != null) {
                runCatching {
                    la.startAppDetailsActivity(
                        ComponentName(app.packageName, app.activityName),
                        targetHandle,
                        null,
                        null
                    )
                }
                return
            }
        }
        openAppInfo(app.packageName)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun findSuBinaryPath(): String? {
        val candidatePaths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/su/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/data/local/bin/su",
            "/data/local/xbin/su",
            "/vendor/bin/su",
            "/product/bin/su",
            "/apex/com.android.runtime/bin/su",
            "/magisk/.core/bin/su",
            "/data/adb/ksu/bin/su",
            "/data/adb/ap/bin/su"
        )
        return candidatePaths.firstOrNull { path ->
            runCatching {
                val file = java.io.File(path)
                file.exists() && file.canExecute()
            }.getOrDefault(false)
        }
    }

    fun isRootBinaryAvailable(): Boolean = findSuBinaryPath() != null

    suspend fun executePowerAction(action: com.example.model.PowerAction): com.example.model.PowerActionResult =
        withContext(Dispatchers.IO) {
            val suPath = findSuBinaryPath()
            val hasRootBinary = suPath != null
            var rootFailureDetail: String? = null

            if (suPath != null) {
                val execResult = runCatching {
                    val process = ProcessBuilder(suPath, "-c", action.rootCommand)
                        .redirectErrorStream(true)
                        .start()
                    // Close stdin immediately so su never blocks waiting for interactive password input.
                    runCatching { process.outputStream.close() }

                    val outputBuilder = StringBuilder()
                    val readerThread = Thread {
                        runCatching {
                            process.inputStream.bufferedReader().use { reader ->
                                val buffer = CharArray(512)
                                while (true) {
                                    val read = reader.read(buffer)
                                    if (read <= 0) break
                                    if (outputBuilder.length < 2048) {
                                        val remaining = 2048 - outputBuilder.length
                                        outputBuilder.append(buffer, 0, minOf(read, remaining))
                                    }
                                }
                            }
                        }
                    }.apply {
                        isDaemon = true
                        start()
                    }

                    val completed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        process.waitFor(10L, java.util.concurrent.TimeUnit.SECONDS)
                    } else {
                        process.waitFor()
                        true
                    }
                    if (!completed) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            process.destroyForcibly()
                        } else {
                            process.destroy()
                        }
                        runCatching { process.inputStream.close() }
                        Triple(-1, false, "Timeout menunggu izin root")
                    } else {
                        readerThread.join(500L)
                        Triple(process.exitValue(), true, outputBuilder.toString().trim())
                    }
                }.getOrElse { err ->
                    Triple(-1, false, err.message)
                }

                if (execResult.first == 0) {
                    return@withContext com.example.model.PowerActionResult.Success
                }
                rootFailureDetail = execResult.third?.takeIf { it.isNotBlank() }
            }

            // Fallback to system-privileged Android API (succeeds if installed as system app)
            val systemOk = when (action) {
                com.example.model.PowerAction.SHUTDOWN -> performShutdown()
                com.example.model.PowerAction.RESTART -> performReboot(null)
                com.example.model.PowerAction.RECOVERY,
                com.example.model.PowerAction.BOOTLOADER,
                com.example.model.PowerAction.DOWNLOAD -> performReboot(action.systemRebootReason)
                com.example.model.PowerAction.SOFT_REBOOT,
                com.example.model.PowerAction.SAFE_MODE -> false
            }
            if (systemOk) {
                return@withContext com.example.model.PowerActionResult.Success
            }

            if (hasRootBinary) {
                com.example.model.PowerActionResult.RootDenied(rootFailureDetail)
            } else {
                val fallbackMsg = if (action.isAdvancedRoot) {
                    "${action.label} memerlukan akses root (Magisk / KernelSU / APatch)."
                } else {
                    "Android membatasi ${action.label} tanpa akses root. Tahan tombol Power fisik perangkat untuk melanjutkan."
                }
                com.example.model.PowerActionResult.UnavailableNonRoot(fallbackMsg)
            }
        }

    fun performShutdown(): Boolean {
        return runCatching {
            val shutdownIntent = Intent("android.intent.action.ACTION_REQUEST_SHUTDOWN").apply {
                putExtra("android.intent.extra.KEY_CONFIRM", false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(shutdownIntent)
            true
        }.getOrElse {
            false
        }
    }

    fun performReboot(reason: String? = null): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        return runCatching {
            powerManager?.reboot(reason) ?: return false
            true
        }.getOrElse {
            false
        }
    }

    fun openAndroidAccountsSettings(): Boolean {
        val primary = Intent(Settings.ACTION_SYNC_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(primary)
            true
        }.getOrElse {
            runCatching {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun readHomeLauncherStatus(): HomeLauncherStatus {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val selfPackage = context.packageName
        val roleHeld = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val rm = context.getSystemService(RoleManager::class.java)
                rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && rm.isRoleHeld(RoleManager.ROLE_HOME)
            }.getOrDefault(false)
        } else {
            false
        }

        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.resolveActivity(
                    homeIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        }.getOrNull()

        val resolvedPkg = resolved?.activityInfo?.packageName
        val isDefault = roleHeld || resolvedPkg == selfPackage
        val resolvedLabel = when {
            isDefault -> "Win11 Launcher"
            resolvedPkg == "android" || resolvedPkg == "com.android.settings" -> "Belum dipilih (System Picker)"
            resolved != null -> resolved.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                .ifEmpty { resolvedPkg ?: "System Launcher" }
            else -> "System Launcher"
        }

        val allHomes = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    homeIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        }.getOrDefault(emptyList())

        val otherHomes = allHomes
            .asSequence()
            .filter {
                val pkg = it.activityInfo.packageName
                pkg != selfPackage && pkg != "android" && pkg != "com.android.settings"
            }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val icon = runCatching { drawableToImageBitmap(info.loadIcon(packageManager)) }.getOrNull()
                val isSys = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = icon,
                    isSystemApp = isSys
                )
            }
            .sortedByDescending { it.isSystemApp }
            .toList()

        return HomeLauncherStatus(
            isDefaultHome = isDefault,
            currentDefaultHomeLabel = resolvedLabel,
            currentDefaultHomePackage = resolvedPkg,
            otherHomeLaunchers = otherHomes
        )
    }

    fun createHomeRoleRequestIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return runCatching {
                val rm = context.getSystemService(RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                    rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
                } else {
                    null
                }
            }.getOrNull()
        }
        return null
    }

    fun launchFallbackHomeLauncher(target: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                component = ComponentName(target.packageName, target.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openHomeLauncherSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }.onFailure {
                openSystemSettings()
            }
        }
    }

    fun openSystemSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openWifiPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val panel = Intent(Settings.Panel.ACTION_WIFI).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(panel) }.isSuccess) return
        }
        openWifiSettings()
    }

    fun openWifiSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openBluetoothSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openDisplaySettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openSoundSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure { openSystemSettings() }
    }

    fun openBatterySettings() {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }.onFailure { openSystemSettings() }
        }
    }

    fun openWriteSettingsPermission() {
        runCatching {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure { openDisplaySettings() }
    }

    fun openStorageSettings() {
        launchSettingsAction(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
    }

    private fun launchSettingsAction(
        vararg actions: String,
        fallback: () -> Unit = { openSystemSettings() }
    ) {
        for (action in actions) {
            val started = runCatching {
                context.startActivity(
                    Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            }.getOrDefault(false)
            if (started) return
        }
        fallback()
    }

    fun openNotificationsSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val openedAppNotif = runCatching {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (openedAppNotif) return
        }
        launchSettingsAction(Settings.ACTION_SOUND_SETTINGS)
    }

    fun openCastSettings() {
        launchSettingsAction(Settings.ACTION_CAST_SETTINGS, fallback = { openWifiSettings() })
    }

    fun openAboutDeviceSettings() {
        launchSettingsAction(Settings.ACTION_DEVICE_INFO_SETTINGS)
    }

    fun openInputKeyboardSettings() {
        launchSettingsAction(Settings.ACTION_INPUT_METHOD_SETTINGS)
    }

    fun openCellularNetworkSettings() {
        launchSettingsAction(
            Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            Settings.ACTION_DATA_ROAMING_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS
        )
    }

    fun openAirplaneModeSettings() {
        launchSettingsAction(
            Settings.ACTION_AIRPLANE_MODE_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS
        )
    }

    fun openHotspotTetheringSettings() {
        launchSettingsAction(
            "android.settings.TETHER_SETTINGS",
            Settings.ACTION_WIRELESS_SETTINGS
        )
    }

    fun openVpnSettings() {
        launchSettingsAction(
            Settings.ACTION_VPN_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS
        )
    }

    fun openAllAppsSettings() {
        launchSettingsAction(
            Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            Settings.ACTION_APPLICATION_SETTINGS
        )
    }

    fun openDefaultAppsSettings() {
        launchSettingsAction(
            Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            fallback = { openAllAppsSettings() }
        )
    }

    fun openDateTimeSettings() {
        launchSettingsAction(Settings.ACTION_DATE_SETTINGS)
    }

    fun openLanguageRegionSettings() {
        launchSettingsAction(Settings.ACTION_LOCALE_SETTINGS)
    }

    fun openAccessibilitySettings() {
        launchSettingsAction(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }

    fun openCaptioningSettings() {
        launchSettingsAction(
            Settings.ACTION_CAPTIONING_SETTINGS,
            fallback = { openAccessibilitySettings() }
        )
    }

    fun openSecuritySettings() {
        launchSettingsAction(Settings.ACTION_SECURITY_SETTINGS)
    }

    fun openPrivacySettings() {
        launchSettingsAction(
            Settings.ACTION_PRIVACY_SETTINGS,
            Settings.ACTION_SECURITY_SETTINGS
        )
    }

    fun openBatteryOptimizationSettings() {
        launchSettingsAction(
            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
            fallback = { openBatterySettings() }
        )
    }

    fun openSystemUpdateSettings() {
        launchSettingsAction(
            "android.settings.SYSTEM_UPDATE_SETTINGS",
            Settings.ACTION_DEVICE_INFO_SETTINGS
        )
    }

    fun openDocumentFolder(mimeType: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                type = mimeType
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = mimeType
                    addCategory(Intent.CATEGORY_OPENABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    fun readDefaultAppsSummary(): List<DefaultAppEntry> {
        val queries = listOf(
            Triple(
                "browser",
                "Web browser",
                Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE)
            ),
            Triple("phone", "Phone app", Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))),
            Triple("sms", "SMS & messaging", Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))),
            Triple("email", "Email", Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))),
            Triple("camera", "Camera", Intent(MediaStore.ACTION_IMAGE_CAPTURE)),
            Triple("assistant", "Digital assistant", Intent(Intent.ACTION_ASSIST))
        )
        val entries = queries.map { (id, title, intent) ->
            val resolved = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.resolveActivity(
                        intent,
                        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
                }
            }.getOrNull()
            val pkg = resolved?.activityInfo?.packageName
            val isUnset = pkg == null || pkg == "android" || pkg == "com.android.settings" ||
                pkg == "com.android.internal.app"
            val label = if (isUnset) {
                "Not set (Ask / Picker)"
            } else {
                resolved?.loadLabel(packageManager)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            }
            DefaultAppEntry(
                categoryId = id,
                categoryTitle = title,
                appLabel = label,
                packageName = if (isUnset) null else pkg,
                isConfigured = !isUnset
            )
        }
        val homeStatus = readHomeLauncherStatus()
        val homeEntry = DefaultAppEntry(
            categoryId = "home",
            categoryTitle = "Home app",
            appLabel = homeStatus.currentDefaultHomeLabel,
            packageName = homeStatus.currentDefaultHomePackage,
            isConfigured = homeStatus.currentDefaultHomePackage != null &&
                homeStatus.currentDefaultHomePackage != "android" &&
                homeStatus.currentDefaultHomePackage != "com.android.settings"
        )
        return entries + homeEntry
    }

    fun readPermissionAudit(): List<PermissionAuditEntry> {
        val locGranted = hasLocationPermission()
        val writeGranted = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)
        val btConnectGranted = hasBluetoothConnectPermission()
        val btScanGranted = hasBluetoothScanPermission()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dndGranted = runCatching { nm?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            runCatching { nm?.areNotificationsEnabled() ?: true }.getOrDefault(true)
        }

        return listOf(
            PermissionAuditEntry(
                id = "wifi_location",
                title = "Location (Wi-Fi & SSID scan)",
                description = "Required by Android to read nearby Wi-Fi networks and current SSID",
                isGranted = locGranted,
                statusLabel = if (locGranted) "Allowed" else "Not granted"
            ),
            PermissionAuditEntry(
                id = "write_settings",
                title = "Modify system settings",
                description = "Allows changing screen brightness directly from Display & Quick Settings",
                isGranted = writeGranted,
                statusLabel = if (writeGranted) "Allowed" else "Needs approval"
            ),
            PermissionAuditEntry(
                id = "bluetooth_connect",
                title = "Nearby Bluetooth devices",
                description = "Shows paired audio devices, keyboards, and wireless adapters",
                isGranted = btConnectGranted && btScanGranted,
                statusLabel = if (btConnectGranted && btScanGranted) "Allowed" else "Restricted"
            ),
            PermissionAuditEntry(
                id = "dnd_access",
                title = "Do Not Disturb policy",
                description = "Allows Silent / Focus ringer controls from Sound & Focus pages",
                isGranted = dndGranted,
                statusLabel = if (dndGranted) "Allowed" else "Optional"
            ),
            PermissionAuditEntry(
                id = "notifications",
                title = "Launcher notifications",
                description = "Enables in-launcher update alerts and notification indicators",
                isGranted = notifGranted,
                statusLabel = if (notifGranted) "Allowed" else "Blocked"
            )
        )
    }

    fun readEnabledInputMethods(): List<String> {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return emptyList()
        return runCatching {
            imm.enabledInputMethodList.mapNotNull { info ->
                info.loadLabel(packageManager)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            }.distinct()
        }.getOrDefault(emptyList())
    }

    fun isAirplaneModeEnabled(): Boolean {
        return runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)
    }

    fun isDeviceLockSecure(): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
        return runCatching { km.isDeviceSecure }.getOrDefault(false)
    }

    fun readSettingsEnvironmentInfo(): SettingsEnvironmentInfo {
        return SettingsEnvironmentInfo(
            defaultApps = readDefaultAppsSummary(),
            permissionAudit = readPermissionAudit(),
            enabledInputMethods = readEnabledInputMethods(),
            isLocationEnabled = isLocationEnabled(),
            isAirplaneModeOn = isAirplaneModeEnabled(),
            isDeviceSecure = isDeviceLockSecure()
        )
    }

    private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
        val sizePx = 112
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            if (bmp.width <= 144 && bmp.height <= 144) {
                return bmp.asImageBitmap()
            }
            return Bitmap.createScaledBitmap(bmp, sizePx, sizePx, true).asImageBitmap()
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}

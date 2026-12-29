package dev.mahmoud.matixfiles.ftp

import dev.mahmoud.matixfiles.R

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import android.os.IBinder
import androidx.core.content.ContextCompat
import dev.mahmoud.matixfiles.data.files.FileOps
import dev.mahmoud.matixfiles.ui.MainActivity
import dev.mahmoud.matixfiles.work.Notif
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

/** What the FTP screen shows while the server runs. */
data class FtpInfo(val addresses: List<String>, val port: Int, val user: String, val pass: String, val readOnly: Boolean)

/** Keeps the FTP server alive in the background (foreground service with a Stop button). */
class FtpService : Service() {
    private var server: FtpServer? = null
    private var wifi: WifiManager.WifiLock? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var idleJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        goForeground(notification("Starting…"))
    }

    private fun notification(text: String): Notification {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, FtpService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return Notification.Builder(this, Notif.CH_SHARE)
            .setSmallIcon(R.drawable.ic_stat_matix)
            .setContentTitle("MATIX Files FTP server")
            .setContentText(FileOps.ltr(text))
            .setContentIntent(open)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel), "Stop", stop).build())
            .build()
    }

    private fun goForeground(n: Notification) {
        try {
            if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            else startForeground(NOTIF_ID, n)
        } catch (_: Exception) {
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP || intent == null) {
            goForeground(notification("Stopping…"))
            shutdown()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val port = intent.getIntExtra("port", 2121)
        val user = intent.getStringExtra("user").orEmpty().ifBlank { "matix" }
        val pass = intent.getStringExtra("pass").orEmpty()
        val hidden = intent.getBooleanExtra("hidden", false)
        val readOnly = intent.getBooleanExtra("readonly", false)

        goForeground(notification("Starting…"))
        shutdown()
        error.value = null
        try {
            val sl = (application as dev.mahmoud.matixfiles.VaultXApp).sl
            // Files deleted over FTP go to the MATIX Files recycle bin instead of being lost for good.
            val s = FtpServer(Environment.getExternalStorageDirectory(), port, user, pass, hidden, readOnly) { f ->
                runCatching { kotlinx.coroutines.runBlocking { sl.trash.trash(f) } }.isSuccess
            }
            s.start()
            server = s
            grabLocks()
            startIdleWatch(s)
            val addrs = localAddresses().map { "ftp://$it:$port" }
            state.value = FtpInfo(addrs, port, user, pass, readOnly)
            goForeground(notification(addrs.firstOrNull() ?: "Running on port $port"))
        } catch (e: Exception) {
            error.value = e.message ?: "Cannot start the server"
            shutdown()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    @Suppress("DEPRECATION")
    private fun grabLocks() {
        try {
            val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifi = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "matix:ftp").apply { setReferenceCounted(false); acquire() }
        } catch (_: Exception) {
        }
    }

    private fun startIdleWatch(s: FtpServer) {
        idleJob?.cancel()
        idleJob = scope.launch {
            while (isActive) {
                delay(IDLE_CHECK_MS)
                val idle = System.currentTimeMillis() - s.lastActivity
                if (idle >= IDLE_TIMEOUT_MS) {
                    goForeground(notification("Stopped after inactivity"))
                    shutdown()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    break
                }
            }
        }
    }

    private fun shutdown() {
        idleJob?.cancel(); idleJob = null
        runCatching { server?.stop() }
        server = null
        runCatching { if (wifi?.isHeld == true) wifi?.release() }
        wifi = null
        state.value = null
    }

    override fun onDestroy() {
        shutdown()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val NOTIF_ID = 2004
        const val ACTION_STOP = "dev.mahmoud.matixfiles.STOP_FTP"
        private const val IDLE_TIMEOUT_MS = 10 * 60 * 1000L
        private const val IDLE_CHECK_MS = 30 * 1000L

        val state = MutableStateFlow<FtpInfo?>(null)
        val error = MutableStateFlow<String?>(null)
        val running: StateFlow<FtpInfo?> get() = state

        fun start(ctx: Context, port: Int, user: String, pass: String, hidden: Boolean, readOnly: Boolean) {
            val i = Intent(ctx, FtpService::class.java)
                .putExtra("port", port).putExtra("user", user).putExtra("pass", pass)
                .putExtra("hidden", hidden).putExtra("readonly", readOnly)
            ContextCompat.startForegroundService(ctx, i)
        }

        fun stop(ctx: Context) {
            runCatching { ctx.startService(Intent(ctx, FtpService::class.java).setAction(ACTION_STOP)) }
        }

        /** IPv4 addresses of this phone (Wi-Fi, hotspot, USB tethering). */
        fun localAddresses(): List<String> = runCatching {
            Collections.list(NetworkInterface.getNetworkInterfaces())
                .filter { it.isUp && !it.isLoopback }
                .flatMap { Collections.list(it.inetAddresses) }
                .filterIsInstance<Inet4Address>()
                .mapNotNull { it.hostAddress }
        }.getOrDefault(emptyList())
    }
}

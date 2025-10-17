package com.example.notetify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import com.example.notetify.data.repository.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.ContextThemeWrapper
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.example.notetify.data.repository.NoteRepository
import com.example.notetify.data.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.annotation.SuppressLint
import android.view.MotionEvent

@AndroidEntryPoint
class OverlayService : Service() {

    @Inject lateinit var noteRepository: NoteRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    
    private lateinit var clipboardManager: ClipboardManager
    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
        CoroutineScope(Dispatchers.IO).launch {
            if (isAutoSaveEnabled()) {
                captureClipboardAndSave()
            }
        }
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null

    private val channelId = "overlay_channel"
    private val notificationId = 1001

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        
        createNotificationChannel()
        startForeground(notificationId, buildForegroundNotification())
        tryAddOverlay()
        
        setupClipboardListener()
    }
    
    private fun setupClipboardListener() {
        CoroutineScope(Dispatchers.IO).launch {
            if (isAutoSaveEnabled()) {
                withContext(Dispatchers.Main) {
                    clipboardManager.addPrimaryClipChangedListener(clipboardListener)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let { windowManager.removeView(it) }
        overlayView = null
        clipboardManager.removePrimaryClipChangedListener(clipboardListener)
    }

    private fun tryAddOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Overlay permission required", Toast.LENGTH_SHORT).show()
            stopSelf()
            return
        }

        if (overlayView != null) return

        val inflater = (getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater)
            .cloneInContext(ContextThemeWrapper(this, R.style.Theme_Notetify_Overlay))
        overlayView = inflater.inflate(R.layout.overlay_layout, null)

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
            width = WindowManager.LayoutParams.WRAP_CONTENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
        }

        windowManager.addView(overlayView, params)

            overlayView?.findViewById<ImageView>(R.id.btn_make_note)?.setOnClickListener {
                CoroutineScope(Dispatchers.IO).launch {
                    captureClipboardAndSave()
                }
            }

            // Autosave toggle logic
            val autosaveSwitch = overlayView?.findViewById<android.widget.Switch>(R.id.switch_autosave)
            // Observe autosave changes and update switch
            var lastSwitchState: Boolean? = null
            autosaveSwitch?.isEnabled = true
            autosaveSwitch?.isClickable = true
            autosaveSwitch?.setOnCheckedChangeListener { _, isChecked ->
                if (lastSwitchState == isChecked) return@setOnCheckedChangeListener
                CoroutineScope(Dispatchers.IO).launch {
                    settingsRepository.setAutoSaveEnabled(isChecked)
                    withContext(Dispatchers.Main) {
                        updateClipboardListener()
                    }
                }
            }
            CoroutineScope(Dispatchers.Main).launch {
                settingsRepository.autoSaveEnabled.collect { enabled ->
                    if (lastSwitchState != enabled) {
                        autosaveSwitch?.isChecked = enabled
                        lastSwitchState = enabled
                    }
                }
            }

            overlayView?.setOnTouchListener(DraggableTouchListener(params, windowManager))
    }

    private suspend fun captureClipboardAndSave() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip: ClipData? = clipboard.primaryClip
        val copiedText = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(this).toString().trim()
        } else ""

        if (copiedText.isBlank()) {
            withContext(Dispatchers.Main) {
                Toast.makeText(this@OverlayService, "Clipboard empty", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val now = System.currentTimeMillis()
        val note = Note(
            title = copiedText.take(80),
            content = copiedText,
            createdAt = now,
            updatedAt = now
        )
        val id = noteRepository.insertNote(note)
        withContext(Dispatchers.Main) {
            // Open note activity immediately after saving
            val intent = Intent(this@OverlayService, NoteActivity::class.java).apply {
                putExtra("note_id", id)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // Required for starting activity from service
            }
            startActivity(intent)
            showQuickConfirmation(id)
        }
    }

    private fun showQuickConfirmation(noteId: Long) {
        Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
        // Optional: tap notification opens NoteActivity for edit
        val intent = Intent(this, NoteActivity::class.java).apply {
            putExtra("note_id", noteId)
        }
        val pi = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or mutableFlag()
        )
        val n = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_note)
            .setContentTitle("Saved to Notetify")
            .setContentText("Tap to edit your note")
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), n)
    }

    private fun buildForegroundNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_note)
            .setContentTitle("Notetify overlay active")
            .setContentText("Tap bubble to save clipboard")
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Overlay", NotificationManager.IMPORTANCE_MIN)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun mutableFlag(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
    
    fun updateClipboardListener() {
        CoroutineScope(Dispatchers.IO).launch {
            val autoSaveEnabled = isAutoSaveEnabled()
            withContext(Dispatchers.Main) {
                if (autoSaveEnabled) {
                    clipboardManager.addPrimaryClipChangedListener(clipboardListener)
                } else {
                    clipboardManager.removePrimaryClipChangedListener(clipboardListener)
                }
            }
        }
    }
    
    private suspend fun isAutoSaveEnabled(): Boolean {
        return settingsRepository.autoSaveEnabled.first()
    }
}

// Simple draggable touch listener for the overlay bubble
class DraggableTouchListener(
    private val params: WindowManager.LayoutParams,
    private val windowManager: WindowManager
) : View.OnTouchListener {
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isClick = false
    private val CLICK_THRESHOLD = 10

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(v: View, event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                isClick = true
                initialX = params.x
                initialY = params.y
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaX = (event.rawX - initialTouchX).toInt()
                val deltaY = (event.rawY - initialTouchY).toInt()
                
                if (Math.abs(deltaX) > CLICK_THRESHOLD || Math.abs(deltaY) > CLICK_THRESHOLD) {
                    isClick = false
                }
                
                params.x = initialX + deltaX
                params.y = initialY + deltaY
                try {
                    windowManager.updateViewLayout(v, params)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (isClick) {
                    v.performClick()
                }
                return true
            }
        }
        return false
    }
}

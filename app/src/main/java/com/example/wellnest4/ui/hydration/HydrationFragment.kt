package com.example.wellnest4.ui.hydration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.databinding.FragmentHydrationBinding
import com.example.wellnest4.work.HydrationWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import android.Manifest

class HydrationFragment : Fragment() {
    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: WellnessPrefs

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHydrationBinding.inflate(inflater, container, false)
        prefs = WellnessPrefs(requireContext())

        binding.inputCupSize.setText(prefs.cupSizeMl.toString())
        binding.inputDailyGoal.setText(prefs.dailyGoalMl.toString())
        binding.switchReminders.isChecked = prefs.hydrationEnabled
        binding.inputInterval.setText(prefs.hydrationIntervalMinutes.toString())
        
        // Update time button texts to show current values
        updateTimeButtonTexts()

        binding.btnStartTime.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            val dialog = android.app.TimePickerDialog(requireContext(), { _, hour, minute ->
                prefs.windowStartMinutes = hour * 60 + minute
                updateTimeButtonTexts()
            }, cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE), true)
            dialog.show()
        }
        binding.btnEndTime.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            val dialog = android.app.TimePickerDialog(requireContext(), { _, hour, minute ->
                prefs.windowEndMinutes = hour * 60 + minute
                updateTimeButtonTexts()
            }, cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE), true)
            dialog.show()
        }
        binding.btnSaveHydration.setOnClickListener {
            // Save current input values
            prefs.cupSizeMl = binding.inputCupSize.text?.toString()?.toIntOrNull() ?: prefs.cupSizeMl
            prefs.dailyGoalMl = binding.inputDailyGoal.text?.toString()?.toIntOrNull() ?: prefs.dailyGoalMl
            prefs.hydrationEnabled = binding.switchReminders.isChecked
            prefs.hydrationIntervalMinutes = binding.inputInterval.text?.toString()?.toIntOrNull() ?: prefs.hydrationIntervalMinutes
            
            ensureExactAlarmPermissionThenSchedule()
            android.widget.Toast.makeText(requireContext(), "Hydration settings saved!", android.widget.Toast.LENGTH_SHORT).show()
        }
        binding.btnTestReminder.setOnClickListener {
            // Check notification permission first
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
                    return@setOnClickListener
                }
            }
            
            // Check if notifications are enabled
            val notificationManager = NotificationManagerCompat.from(requireContext())
            if (!notificationManager.areNotificationsEnabled()) {
                android.widget.Toast.makeText(requireContext(), "Please enable notifications in settings", android.widget.Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            
            // Send immediate test notification using AlarmManager
            val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(requireContext(), com.example.wellnest4.alarm.HydrationAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(requireContext(), 9999, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            
            // Schedule for 2 seconds from now
            val testTime = System.currentTimeMillis() + 2000
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, testTime, pi)
            
            android.widget.Toast.makeText(requireContext(), "Test reminder scheduled for 2 seconds", android.widget.Toast.LENGTH_SHORT).show()
            
            // Also send immediate notification for testing
            val receiver = com.example.wellnest4.alarm.HydrationAlarmReceiver()
            receiver.onReceive(requireContext(), intent)
        }
        return binding.root
    }

    private fun ensureExactAlarmPermissionThenSchedule() {
        if (!prefs.hydrationEnabled) {
            scheduleHydrationIfEnabled()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val canExact = am.canScheduleExactAlarms()
            if (!canExact) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                intent.data = android.net.Uri.parse("package:" + requireContext().packageName)
                startActivity(intent)
                // User returns; we still schedule periodic; exact will work after they grant
            }
        }
        scheduleHydrationIfEnabled()
    }

    private fun scheduleHydrationIfEnabled() {
        if (!prefs.hydrationEnabled) {
            WorkManager.getInstance(requireContext()).cancelAllWorkByTag("hydration_periodic")
            return
        }
        val interval = prefs.hydrationIntervalMinutes.toLong().coerceAtLeast(15)
        val request = androidx.work.PeriodicWorkRequestBuilder<HydrationWorker>(interval, java.util.concurrent.TimeUnit.MINUTES)
            .addTag("hydration_periodic")
            .build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "hydration_work",
            androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
            request
        )

        // Also schedule an exact next alarm within window
        val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), com.example.wellnest4.alarm.HydrationAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(requireContext(), 2001, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val now = java.util.Calendar.getInstance()
        val nowMin = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
        var nextMin = nowMin + prefs.hydrationIntervalMinutes
        val start = prefs.windowStartMinutes
        val end = prefs.windowEndMinutes
        if (nextMin < start) nextMin = start
        if (nextMin > end) nextMin = start + 24 * 60 // next day start
        val nextCal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            val dayAdjust = if (nextMin >= 24 * 60) 1 else 0
            if (dayAdjust == 1) add(java.util.Calendar.DAY_OF_YEAR, 1)
            val minutesInDay = nextMin % (24 * 60)
            set(java.util.Calendar.HOUR_OF_DAY, minutesInDay / 60)
            set(java.util.Calendar.MINUTE, minutesInDay % 60)
        }
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextCal.timeInMillis, pi)
    }

    private fun updateTimeButtonTexts() {
        val startHour = prefs.windowStartMinutes / 60
        val startMin = prefs.windowStartMinutes % 60
        val endHour = prefs.windowEndMinutes / 60
        val endMin = prefs.windowEndMinutes % 60
        
        val startTime = String.format("%02d:%02d", startHour, startMin)
        val endTime = String.format("%02d:%02d", endHour, endMin)
        
        binding.btnStartTime.text = "Start: $startTime"
        binding.btnEndTime.text = "End: $endTime"
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                android.widget.Toast.makeText(requireContext(), "Notification permission granted! Try test reminder again.", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                android.widget.Toast.makeText(requireContext(), "Notification permission denied. Please enable in settings.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



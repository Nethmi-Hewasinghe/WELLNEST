package com.example.wellnest4.ui.home

import android.animation.ObjectAnimator
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import com.example.wellnest4.R
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.data.WellnessPrefs.Companion.KEY_CUP_SIZE_ML
import com.example.wellnest4.data.WellnessPrefs.Companion.KEY_DAILY_GOAL_ML
import com.example.wellnest4.data.WellnessPrefs.Companion.KEY_HABITS
import com.example.wellnest4.data.WellnessPrefs.Companion.KEY_MOODS
import com.example.wellnest4.data.WellnessPrefs.Companion.KEY_WATER_TODAY_ML
import com.example.wellnest4.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Locale

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: WellnessPrefs

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == KEY_HABITS || key == KEY_MOODS || key == KEY_WATER_TODAY_ML ||
            key == KEY_DAILY_GOAL_ML || key == KEY_CUP_SIZE_ML
        ) {
            setupUI() // refresh when relevant data changes
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        prefs = WellnessPrefs(requireContext())
        setupUI()
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        prefs.registerChangeListener(prefListener)
    }

    override fun onStop() {
        prefs.unregisterChangeListener(prefListener)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        if (this::prefs.isInitialized && _binding != null) setupUI()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Smooth progress animation helper
    private fun android.widget.ProgressBar.animateTo(value: Int) {
        ObjectAnimator.ofInt(this, "progress", progress, value).apply {
            duration = 450
            interpolator = DecelerateInterpolator()
        }.start()
    }

    private fun setupUI() {
        val todayStr = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(java.util.Date())
        val name = prefs.userName ?: "there"
        binding.header.text = "Hi, $name — $todayStr"

        // HABITS
        val habits = prefs.getHabits()
        val completed = habits.count { it.isCompletedToday }
        val percent = if (habits.isEmpty()) 0 else (completed * 100) / habits.size
        binding.sectionHabits.habitsSummary.text = "$completed/${habits.size} (${percent}%)"
        binding.sectionHabits.habitsProgress.animateTo(percent)

        // WATER
        val water = prefs.waterTodayMl
        val goal = prefs.dailyGoalMl
        val waterPercent = if (goal == 0) 0 else (water * 100 / goal)
        binding.sectionWater.waterSummary.text = "$water / $goal ml"
        binding.sectionWater.waterProgress.animateTo(waterPercent)

        // MOOD
        val moods = prefs.getMoods()
        val moodText = if (moods.isNotEmpty()) {
            val last = moods.first()
            val time = SimpleDateFormat("h:mm a", Locale.getDefault())
                .format(java.util.Date(last.timestampMillis))
            "${last.emoji} at $time"
        } else "—"
        binding.sectionMood.moodSummary.text = moodText

        // QUICK ACTIONS
        binding.quickAddHabit.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)
                .selectedItemId = R.id.habitsFragment
        }
        binding.quickAddMood.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)
                .selectedItemId = R.id.moodFragment
        }
        binding.quickLogCup.setOnClickListener {
            prefs.waterTodayMl = prefs.waterTodayMl + prefs.cupSizeMl
            // setupUI() will be called by the preference listener
        }
        binding.btnShare.setOnClickListener {
            val text = "Habits: $completed/${habits.size} (${percent}%)\n" +
                    "Water: $water / $goal ml\n" +
                    "Mood: $moodText"
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }, "Share today's wellness summary"))
        }
    }
}

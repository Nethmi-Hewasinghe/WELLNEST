package com.example.wellnest4.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnest4.R
import com.example.wellnest4.data.Habit
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.databinding.FragmentHabitsBinding
import java.util.Calendar

class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: WellnessPrefs
    private lateinit var adapter: HabitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        prefs = WellnessPrefs(requireContext())

        setupToolbar()
        setupList()
        binding.fabAddHabit.setOnClickListener { showAddHabitDialog() }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- UI setup ------------------------------------------------------------------------------

    private fun setupToolbar() {
        // If you want a navigation icon / menu, set here.
        binding.topAppBar.title = getString(R.string.title_daily_habits)
    }

    private fun setupList() {
        // Seed a few defaults if empty (only first run)
        if (prefs.getHabits().isEmpty()) {
            val seeded = mutableListOf(
                Habit(id = "water", name = "Drink water"),
                Habit(id = "meditate", name = "Meditate"),
                Habit(id = "steps", name = "Walk 5,000 steps")
            )
            prefs.saveHabits(seeded)
        }

        adapter = HabitsAdapter(
            prefs.getHabits(),
            onToggle = { habit -> onToggleHabit(habit) },
            onEdit = { habit -> showEditHabitDialog(habit) },
            onDelete = { habit ->
                val list = prefs.getHabits()
                list.removeAll { it.id == habit.id }
                prefs.saveHabits(list)
                adapter.replaceAll(list)
                refreshProgress()
                toggleEmpty()
                binding.recyclerHabits.scheduleLayoutAnimation()
            }
        )

        binding.recyclerHabits.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHabits.adapter = adapter
        binding.recyclerHabits.setHasFixedSize(true)

        refreshProgress()
        toggleEmpty()
        binding.recyclerHabits.scheduleLayoutAnimation()
    }

    // --- Actions -------------------------------------------------------------------------------

    private fun onToggleHabit(habit: Habit) {
        val list = prefs.getHabits()
        val target = list.find { it.id == habit.id } ?: return
        val todayStart = startOfDayMillis()
        val last = target.lastCompletedDateMillis

        if (!target.isCompletedToday) {
            // Mark complete for today
            if (last != null && isYesterday(last, todayStart)) {
                target.streak += 1
            } else if (last == null || !isSameDay(last, todayStart)) {
                // New streak or resumed after a break
                target.streak = maxOf(1, target.streak)
            }
            target.lastCompletedDateMillis = todayStart
            target.isCompletedToday = true
        } else {
            // Un-complete for today (don’t roll back streak here)
            target.isCompletedToday = false
        }

        prefs.saveHabits(list)
        adapter.replaceAll(list)
        refreshProgress()
        toggleEmpty()
        binding.recyclerHabits.scheduleLayoutAnimation()
    }

    private fun showAddHabitDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            hint = getString(R.string.habit_name_hint)
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.add_habit)
            .setView(input)
            .setPositiveButton(R.string.save) { d, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val list = prefs.getHabits()
                    list.add(Habit(id = System.currentTimeMillis().toString(), name = name))
                    prefs.saveHabits(list)
                    adapter.replaceAll(list)
                    refreshProgress()
                    toggleEmpty()
                    binding.recyclerHabits.scheduleLayoutAnimation()
                }
                d.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val input = android.widget.EditText(requireContext()).apply {
            setText(habit.name)
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.edit_habit)
            .setView(input)
            .setPositiveButton(R.string.save) { d, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val list = prefs.getHabits()
                    list.find { it.id == habit.id }?.name = name
                    prefs.saveHabits(list)
                    adapter.replaceAll(list)
                    binding.recyclerHabits.scheduleLayoutAnimation()
                }
                d.dismiss()
            }
            .setNeutralButton(R.string.delete) { d, _ ->
                val list = prefs.getHabits()
                list.removeAll { it.id == habit.id }
                prefs.saveHabits(list)
                adapter.replaceAll(list)
                refreshProgress()
                toggleEmpty()
                binding.recyclerHabits.scheduleLayoutAnimation()
                d.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    // --- Header progress / empty state ----------------------------------------------------------

    private fun refreshProgress() {
        val list = prefs.getHabits()
        val total = list.size
        val completed = list.count { it.isCompletedToday }
        val percent = if (total == 0) 0 else (completed * 100 / total)

        // Update header: title, progress bar, and percent label
        binding.topAppBar.subtitle = getString(R.string.progress_percent, percent) // e.g., "75%"
        binding.progressBar.setProgressCompat(percent, true)
        binding.tvPercent.text = getString(R.string.progress_percent, percent)
    }

    private fun toggleEmpty() {
        val isEmpty = prefs.getHabits().isEmpty()
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerHabits.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    // --- Date helpers (safe for DST; avoid 24h-millis math) ------------------------------------

    private fun startOfDayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun isSameDay(millisA: Long, millisB: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = millisA }
        val cb = Calendar.getInstance().apply { timeInMillis = millisB }
        return ca.get(Calendar.ERA) == cb.get(Calendar.ERA) &&
                ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
                ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(lastMillis: Long, todayStartMillis: Long): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = todayStartMillis }
        c.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStart = c.timeInMillis
        return isSameDay(lastMillis, yesterdayStart)
    }
}

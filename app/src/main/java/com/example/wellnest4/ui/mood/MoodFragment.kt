package com.example.wellnest4.ui.mood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnest4.R
import com.example.wellnest4.data.MoodEntry
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.databinding.FragmentMoodBinding
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: WellnessPrefs
    private lateinit var adapter: MoodListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        prefs = WellnessPrefs(requireContext())

        setupList()

        binding.btnPickEmoji.setOnClickListener { pickEmoji() }
        binding.btnSaveMood.setOnClickListener { saveMood() }
        binding.btnShareMood.setOnClickListener { shareLatestMood() }

        renderChart()

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = java.util.Calendar.getInstance()
            cal.set(year, month, dayOfMonth, 0, 0, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            val end = start + 24L * 60L * 60L * 1000L
            val filtered = prefs.getMoods().filter { it.timestampMillis in start until end }
            adapter.replaceAll(filtered)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupList() {
        adapter = MoodListAdapter(prefs.getMoods())
        binding.recyclerMoods.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMoods.adapter = adapter
    }

    private fun pickEmoji() {
        val emojis = arrayOf("😀", "🙂", "😐", "😕", "😢", "😡", "🥳", "😴", "🤒")
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.choose_emoji)
            .setItems(emojis) { d, which ->
                binding.emojiSelected.text = emojis[which]
                d.dismiss()
            }
            .show()
    }

    private fun saveMood() {
        val list = prefs.getMoods()
        val entry = MoodEntry(
            id = System.currentTimeMillis().toString(),
            timestampMillis = System.currentTimeMillis(),
            emoji = binding.emojiSelected.text.toString(),
            note = binding.moodNote.text?.toString()
        )
        list.add(0, entry)
        prefs.saveMoods(list)
        adapter.replaceAll(list)
        renderChart()
    }

    private fun shareLatestMood() {
        val moods = prefs.getMoods()
        if (moods.isEmpty()) return
        val last = moods.first()
        val text = "Mood: ${last.emoji} - ${last.note ?: "No note"}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_mood_summary)))
    }

    private fun renderChart() {
        val moods = prefs.getMoods()
        val now = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val dayMillis = 24L * 60L * 60L * 1000L
        val start = now.timeInMillis - 6 * dayMillis

        fun emojiToScore(e: String): Float = when (e) {
            "😀", "🥳" -> 5f
            "🙂" -> 4f
            "😐" -> 3f
            "😕" -> 2f
            "😢", "😡" -> 1f
            else -> 3f
        }

        val scores = FloatArray(7) { 0f }
        val counts = IntArray(7) { 0 }

        for (m in moods) {
            if (m.timestampMillis >= start) {
                val idx = ((m.timestampMillis - start) / dayMillis).toInt().coerceIn(0, 6)
                scores[idx] += emojiToScore(m.emoji)
                counts[idx] += 1
            }
        }

        val entries = ArrayList<Entry>(7)
        for (i in 0..6) {
            val avg = if (counts[i] == 0) 0f else scores[i] / counts[i]
            entries.add(Entry(i.toFloat(), avg))
        }

        val dataSet = LineDataSet(entries, "Mood Avg").apply {
            color = android.graphics.Color.parseColor("#6C4ACF")
            setCircleColor(android.graphics.Color.parseColor("#4B2DBA"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawValues(false)
        }

        val chart = LineChart(requireContext()).apply {
            data = LineData(dataSet)
            description.isEnabled = false
            axisRight.isEnabled = false
            axisLeft.axisMinimum = 0f
            axisLeft.axisMaximum = 5f
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.labelCount = 7
        }

        binding.chartContainer.removeAllViews()
        binding.chartContainer.addView(
            chart,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }
}

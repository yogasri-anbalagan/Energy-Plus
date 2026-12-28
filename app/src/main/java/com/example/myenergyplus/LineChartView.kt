package com.example.myenergyplus

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun LineChartView(data: List<EnergyHistory>) {

    if (data.isEmpty()) return

    AndroidView(
        factory = { context ->
            LineChart(context).apply {

                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    600
                )

                description.isEnabled = false
                legend.isEnabled = false

                setTouchEnabled(true)
                isDragEnabled = true
                setScaleEnabled(true)

                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                xAxis.textColor = Color.GRAY

                axisRight.isEnabled = false
                axisLeft.textColor = Color.GRAY
                axisLeft.setDrawGridLines(true)
                axisLeft.axisMinimum = 0f

                // ✅ FIX: animate only once when chart is first created
                animateX(1000)
            }
        },

        update = { chart ->

            val groupedByMonth = data
                .filter { it.date.length >= 7 }
                .groupBy { it.date.substring(0, 7) }
                .toSortedMap()

            val monthLabels = groupedByMonth.keys.map { yearMonth ->
                val parts = yearMonth.split("-")
                if (parts.size == 2) {
                    val monthNum = parts[1].toIntOrNull() ?: 0
                    val year = parts[0].takeLast(2)
                    val monthName = listOf(
                        "", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
                    ).getOrElse(monthNum) { yearMonth }
                    "$monthName $year"
                } else {
                    yearMonth
                }
            }

            val monthlyTotals = groupedByMonth.values.map { entries ->
                entries.sumOf { it.bill.toDouble() }.toFloat()
            }

            val entries = monthlyTotals.mapIndexed { index, total ->
                Entry(index.toFloat(), total)
            }

            val dataSet = LineDataSet(entries, "Energy (kWh)").apply {
                mode = LineDataSet.Mode.CUBIC_BEZIER
                color = "#2962FF".toColorInt()
                setDrawCircles(true)
                circleRadius = 4f
                setCircleColor("#2962FF".toColorInt())
                setDrawValues(true)
                valueTextSize = 10f
                valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "%.4f".format(value)
                    }
                }
                lineWidth = 3f
                setDrawFilled(true)
                fillDrawable = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        "#882962FF".toColorInt(),
                        Color.TRANSPARENT
                    )
                )
            }

            chart.data = LineData(dataSet)

            chart.xAxis.valueFormatter = IndexAxisValueFormatter(monthLabels)
            chart.xAxis.granularity = 1f
            chart.xAxis.labelRotationAngle = -45f
            chart.xAxis.labelCount = monthLabels.size

            // ✅ FIX: removed animateX(1000) from here
            chart.invalidate()
        }
    )
}
package com.rentify.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Date picker Material menghasilkan milidetik UTC tengah malam, jadi diformat dengan zona UTC. */
object DateUtil {
    private val UTC = TimeZone.getTimeZone("UTC")
    private val fmt = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).apply { timeZone = UTC }

    fun format(utc: Long): String = fmt.format(Date(utc))
    fun daysBetween(start: Long, end: Long): Int = ((end - start) / 86_400_000L).toInt() + 1

    /** Sisa hari sampai tanggal kembali (0 = hari ini, negatif = terlambat). */
    fun daysLeft(endUtc: Long): Int {
        val c = Calendar.getInstance(UTC).apply { timeInMillis = endUtc }
        val end = Calendar.getInstance().apply { clear(); set(c[Calendar.YEAR], c[Calendar.MONTH], c[Calendar.DAY_OF_MONTH]) }
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return Math.round((end.timeInMillis - today.timeInMillis) / 86_400_000.0).toInt()
    }

    /** Waktu pengingat: H-1 pukul 09.00 waktu lokal. */
    fun reminderTime(endUtc: Long): Long {
        val c = Calendar.getInstance(UTC).apply { timeInMillis = endUtc }
        return Calendar.getInstance().apply {
            clear(); set(c[Calendar.YEAR], c[Calendar.MONTH], c[Calendar.DAY_OF_MONTH], 9, 0, 0)
            add(Calendar.DAY_OF_MONTH, -1)
        }.timeInMillis
    }
}

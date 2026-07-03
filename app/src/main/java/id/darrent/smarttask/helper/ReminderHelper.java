package id.darrent.smarttask.helper;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import id.darrent.smarttask.receiver.ReminderReceiver;

import java.util.Calendar;

public class ReminderHelper {

    public static void setReminder(Context context, String title, int hour, int minute, String priority) {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // Jika waktu sudah lewat untuk hari ini, set untuk besok
        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("title", title);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                title.hashCode(), // Unik per tugas
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            if (priority != null && priority.equalsIgnoreCase("Sangat Penting")) {
                // Ulangi setiap 1 jam
                alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_HOUR,
                        pendingIntent
                );
            } else if (priority != null && priority.equalsIgnoreCase("Penting")) {
                // Ulangi setiap 3 jam (INTERVAL_HOUR * 3)
                alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_HOUR * 3,
                        pendingIntent
                );
            } else {
                // Sekali saja (Biasa / lainnya)
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            }
        }
    }
}
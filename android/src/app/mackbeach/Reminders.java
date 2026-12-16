package app.mackbeach;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;
import org.json.JSONArray;
import org.json.JSONObject;

/** Lembretes diários/semanais: guarda a lista vinda do app e agenda o próximo alarme. */
public class Reminders {
  static final String PREF = "mb", KEY = "reminders", CH = "lembretes";

  static void save(Context c, String json) {
    c.getSharedPreferences(PREF, 0).edit().putString(KEY, json).apply();
    reschedule(c);
  }

  /** Próximo horário (em ms) de um lembrete, estritamente depois de 'now'. */
  static long next(JSONObject r, long now) throws Exception {
    String[] hm = r.getString("time").split(":");
    JSONArray days = r.optJSONArray("days");
    for (int add = 0; add <= 7; add++) {
      Calendar c = Calendar.getInstance();
      c.setTimeInMillis(now);
      c.add(Calendar.DAY_OF_YEAR, add);
      c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(hm[0]));
      c.set(Calendar.MINUTE, Integer.parseInt(hm[1]));
      c.set(Calendar.SECOND, 0);
      c.set(Calendar.MILLISECOND, 0);
      if (c.getTimeInMillis() <= now) continue;
      int dow = c.get(Calendar.DAY_OF_WEEK) - 1; // 0 = domingo, igual ao app
      boolean ok = days == null || days.length() == 0;
      for (int i = 0; days != null && i < days.length(); i++) if (days.getInt(i) == dow) ok = true;
      if (ok) return c.getTimeInMillis();
    }
    return -1;
  }

  static void reschedule(Context c) {
    AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    Intent it = new Intent(c, ReminderReceiver.class);
    PendingIntent old = PendingIntent.getBroadcast(c, 1, it, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
    if (old != null) { am.cancel(old); old.cancel(); }
    try {
      JSONArray a = new JSONArray(c.getSharedPreferences(PREF, 0).getString(KEY, "[]"));
      long now = System.currentTimeMillis(), best = -1;
      StringBuilder texts = new StringBuilder();
      for (int i = 0; i < a.length(); i++) {
        long t = next(a.getJSONObject(i), now);
        if (t < 0) continue;
        if (best < 0 || t < best) { best = t; texts.setLength(0); }
        if (t == best) { if (texts.length() > 0) texts.append("\n"); texts.append(a.getJSONObject(i).optString("text", "Mack Beach")); }
      }
      if (best < 0) return;
      it.putExtra("text", texts.toString());
      it.putExtra("when", best);
      PendingIntent pi = PendingIntent.getBroadcast(c, 1, it, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
      if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, best, pi);
      else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, best, pi);
    } catch (Exception e) { }
  }

  static void notify(Context c, String text) {
    NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= 26)
      nm.createNotificationChannel(new NotificationChannel(CH, "Lembretes", NotificationManager.IMPORTANCE_HIGH));
    Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    PendingIntent pi = PendingIntent.getActivity(c, 2, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new android.app.Notification.Builder(c, CH) : new android.app.Notification.Builder(c);
    b.setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle("Mack Beach")
        .setContentText(text)
        .setStyle(new android.app.Notification.BigTextStyle().bigText(text))
        .setAutoCancel(true)
        .setContentIntent(pi);
    if (Build.VERSION.SDK_INT < 26) b.setPriority(android.app.Notification.PRIORITY_HIGH).setDefaults(android.app.Notification.DEFAULT_ALL);
    try { nm.notify((int) (System.currentTimeMillis() % 100000), b.build()); } catch (SecurityException e) { }
  }
}

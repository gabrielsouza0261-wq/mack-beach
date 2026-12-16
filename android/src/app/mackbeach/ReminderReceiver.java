package app.mackbeach;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    String t = i.getStringExtra("text");
    long when = i.getLongExtra("when", 0);
    // ignora alarmes muito atrasados (ex.: celular desligado por horas)
    if (t != null && Math.abs(System.currentTimeMillis() - when) < 60 * 60 * 1000) Reminders.notify(c, t);
    Reminders.reschedule(c);
  }
}

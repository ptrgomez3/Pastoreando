package com.ismael.plataformas;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class Notifier {
    static final String CH = "avisos";
    static final Locale ES = new Locale("es", "MX");
    static final long TRES_HORAS = 3L * 60L * 60L * 1000L;

    static void channel(Context c) {
        NotificationChannel ch = new NotificationChannel(CH, "Avisos de actividades y citas", NotificationManager.IMPORTANCE_HIGH);
        c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    static void show(Context c, int id, String title, String text) {
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        c.getSystemService(NotificationManager.class).notify(id, n);
    }

    static void schedule(Context c, int code, long at, String title, String text, boolean resched) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        Intent i = new Intent(c, AlarmReceiver.class);
        i.putExtra("id", code);
        i.putExtra("title", title);
        i.putExtra("text", text);
        i.putExtra("resched", resched);
        PendingIntent pi = PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static void cancel(Context c, int code) {
        Intent i = new Intent(c, AlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pi != null) {
            c.getSystemService(AlarmManager.class).cancel(pi);
            pi.cancel();
        }
    }

    /** Aviso la noche anterior (8:00 p. m.) de las actividades que empiezan al día siguiente. */
    static void rescheduleActivities(Context c) {
        ZoneId z = ZoneId.systemDefault();
        LocalDate d = LocalDate.now();
        LocalDate end = LocalDate.of(2028, 1, 1);
        int n = 0;
        while (d.isBefore(end) && n < 40) {
            List<Events.Ev> st = Events.startingOn(d);
            if (!st.isEmpty()) {
                long at = d.minusDays(1).atTime(20, 0).atZone(z).toInstant().toEpochMilli();
                if (at > System.currentTimeMillis()) {
                    StringBuilder sb = new StringBuilder();
                    for (Events.Ev e : st) {
                        if (sb.length() > 0) sb.append("\n");
                        sb.append("• ").append(e.title);
                    }
                    String title = "Mañana, " + d.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES));
                    int code = d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
                    schedule(c, code, at, title, sb.toString(), true);
                    n++;
                }
            }
            d = d.plusDays(1);
        }
    }

    /** Programa el aviso de una cita 3 horas antes. Devuelve true si faltan menos de 3 horas y avisa de inmediato. */
    static boolean scheduleCita(Context c, Prefs.Cita ct) {
        long now = System.currentTimeMillis();
        long at = ct.when - TRES_HORAS;
        boolean inmediato = false;
        if (at <= now) {
            at = now + 5000;
            inmediato = true;
        }
        ZoneId z = ZoneId.systemDefault();
        String hora = Instant.ofEpochMilli(ct.when).atZone(z).toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        LocalDate dAviso = Instant.ofEpochMilli(at).atZone(z).toLocalDate();
        LocalDate dCita = Instant.ofEpochMilli(ct.when).atZone(z).toLocalDate();
        String dia = dAviso.equals(dCita) ? "hoy" : "mañana";
        String title = inmediato ? "Cita pastoral próxima" : "Cita pastoral en 3 horas";
        schedule(c, ct.id, at, title, ct.person + " · " + dia + " a las " + hora, false);
        return inmediato;
    }

    /** Tras reiniciar el teléfono, vuelve a programar los avisos pendientes. */
    static void rescheduleCitas(Context c) {
        long now = System.currentTimeMillis();
        for (Prefs.Cita ct : Prefs.citas(c)) {
            if (ct.when - TRES_HORAS > now) scheduleCita(c, ct);
        }
    }
}

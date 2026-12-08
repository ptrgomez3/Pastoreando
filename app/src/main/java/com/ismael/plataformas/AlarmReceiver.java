package com.ismael.plataformas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Notifier.channel(c);
        Notifier.show(c, i.getIntExtra("id", 0), i.getStringExtra("title"), i.getStringExtra("text"));
        if (i.getBooleanExtra("resched", false)) Notifier.rescheduleActivities(c);
    }
}

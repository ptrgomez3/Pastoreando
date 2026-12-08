package com.ismael.plataformas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Notifier.channel(c);
        Notifier.rescheduleActivities(c);
        Notifier.rescheduleCitas(c);
    }
}

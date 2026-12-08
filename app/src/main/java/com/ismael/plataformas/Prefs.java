package com.ismael.plataformas;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Prefs {
    public static class Cita {
        public final int id;
        public final long when;
        public final String person;
        public Cita(int id, long when, String person) { this.id = id; this.when = when; this.person = person; }
    }

    static SharedPreferences sp(Context c) { return c.getSharedPreferences("app", Context.MODE_PRIVATE); }
    public static String name(Context c) { return sp(c).getString("name", "Ismael Gómez López"); }
    public static String district(Context c) { return sp(c).getString("district", "Tepotzotlán"); }
    public static void setProfile(Context c, String n, String d) {
        sp(c).edit().putString("name", n).putString("district", d).apply();
    }

    public static List<Cita> citas(Context c) {
        List<Cita> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp(c).getString("citas", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                l.add(new Cita(o.getInt("id"), o.getLong("when"), o.getString("person")));
            }
        } catch (Exception e) { }
        Collections.sort(l, (x, y) -> Long.compare(x.when, y.when));
        return l;
    }

    public static void saveCitas(Context c, List<Cita> l) {
        JSONArray a = new JSONArray();
        try {
            for (Cita ct : l) {
                JSONObject o = new JSONObject();
                o.put("id", ct.id);
                o.put("when", ct.when);
                o.put("person", ct.person);
                a.put(o);
            }
        } catch (Exception e) { }
        sp(c).edit().putString("citas", a.toString()).apply();
    }
}

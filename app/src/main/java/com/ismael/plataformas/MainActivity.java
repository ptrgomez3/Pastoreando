package com.ismael.plataformas;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    static final int M = -1, W = -2;
    static final Locale ES = new Locale("es", "MX");
    static final String[] PN = {"UMC Suite", "Ecclesia7", "ACMS"};
    static final String[] PI = {"UM", "E7", "AC"};
    static final String[] PU = {
            "https://www.umcsuite.org/login",
            "https://ecclesia7.net/login",
            "https://www.acmsnet.org/Dashboard"};
    static final int TEAL = 0xFF2FD1B3, DARK = 0xFF0B2530, GLASS = 0x66122236, EDGE = 0x47FFFFFF;
    static final int REQ_PHOTO = 7;

    FrameLayout root, content;
    LinearLayout drawer;
    View scrim;
    boolean drawerOpen = false;
    String current = "home";
    int platform = 0, pastTab = 0;
    LocalDate pDate;
    LocalTime pTime;
    String pName = "";
    EditText nameEt;
    YearMonth calMonth;
    final HashMap<Integer, WebView> webs = new HashMap<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Notifier.channel(this);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        Notifier.rescheduleActivities(this);
        YearMonth now = YearMonth.now();
        calMonth = now.getYear() == 2027 ? now : YearMonth.of(2027, 1);

        root = new FrameLayout(this);
        root.addView(new SunsetView(this), new FrameLayout.LayoutParams(M, M));
        content = new FrameLayout(this);
        root.addView(content, new FrameLayout.LayoutParams(M, M));
        scrim = new View(this);
        scrim.setBackgroundColor(0x66000000);
        scrim.setVisibility(View.GONE);
        scrim.setOnClickListener(v -> closeDrawer());
        root.addView(scrim, new FrameLayout.LayoutParams(M, M));
        setContentView(root);
        show("home");
    }

    // ---------------------------------------------------------------- helpers

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    TextView tv(String s, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    GradientDrawable box(int color, int radiusDp, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    LinearLayout.LayoutParams mp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    LinearLayout glass() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(box(GLASS, 28, EDGE));
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        return l;
    }

    LinearLayout col() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(20), dp(16), dp(20), dp(28));
        return c;
    }

    ScrollView wrap(LinearLayout c) {
        ScrollView s = new ScrollView(this);
        s.setVerticalScrollBarEnabled(false);
        s.addView(c, new ViewGroup.LayoutParams(M, W));
        return s;
    }

    String fmt(LocalDate d, String p) {
        return d.format(DateTimeFormatter.ofPattern(p, ES)).replace(".", "");
    }

    String cap(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(ES) + s.substring(1);
    }

    String first(String s) {
        String[] a = s.trim().split("\\s+");
        return a[0];
    }

    String range(Events.Ev e) {
        if (e.start.getMonth() == e.end.getMonth()) return fmt(e.start, "d") + "–" + fmt(e.end, "d MMM");
        return fmt(e.start, "d MMM") + " – " + fmt(e.end, "d MMM");
    }

    TextView label(String s) {
        TextView t = tv(s.toUpperCase(ES), 11, true);
        t.setLetterSpacing(0.08f);
        return t;
    }

    TextView button(String s) {
        TextView t = tv(s, 15, true);
        t.setTextColor(DARK);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(TEAL, 999, 0));
        return t;
    }

    TextView pill(String s) {
        TextView t = tv(s, 16, true);
        t.setBackground(box(0x24FFFFFF, 16, 0x4DFFFFFF));
        t.setPadding(dp(16), dp(13), dp(16), dp(13));
        return t;
    }

    EditText edit(String hint, String text) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(0xCCFFFFFF);
        e.setTextColor(Color.WHITE);
        e.setTextSize(16);
        e.setTypeface(Typeface.DEFAULT_BOLD);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setText(text);
        e.setBackground(box(0x24FFFFFF, 16, 0x4DFFFFFF));
        e.setPadding(dp(16), dp(13), dp(16), dp(13));
        return e;
    }

    View chip(String top, String bottom) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setBackground(box(0x33FFFFFF, 14, 0));
        c.addView(tv(top, 10, true));
        c.addView(tv(bottom, 16, true));
        return c;
    }

    View line() {
        View v = new View(this);
        v.setBackgroundColor(0x40FFFFFF);
        return v;
    }

    FrameLayout avatar(int sizeDp) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable o = oval(0x24FFFFFF);
        o.setStroke(dp(1), 0x66FFFFFF);
        f.setBackground(o);
        f.setClipToOutline(true);
        f.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        File pf = new File(getFilesDir(), "avatar.jpg");
        if (pf.exists()) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageBitmap(BitmapFactory.decodeFile(pf.getAbsolutePath()));
            f.addView(iv, new FrameLayout.LayoutParams(M, M));
        } else {
            String n = Prefs.name(this).trim();
            TextView t = tv(n.isEmpty() ? "?" : n.substring(0, 1).toUpperCase(ES), sizeDp / 3, true);
            t.setGravity(Gravity.CENTER);
            f.addView(t, new FrameLayout.LayoutParams(M, M));
        }
        return f;
    }

    LinearLayout header(String title, boolean back) {
        LinearLayout h = new LinearLayout(this);
        h.setGravity(Gravity.CENTER_VERTICAL);
        TextView b = tv(back ? "‹" : "☰", back ? 28 : 20, false);
        b.setGravity(Gravity.CENTER);
        b.setBackground(box(GLASS, 16, EDGE));
        b.setOnClickListener(v -> {
            if (back) show("home");
            else openDrawer();
        });
        h.addView(b, new LinearLayout.LayoutParams(dp(44), dp(44)));
        if (title != null) {
            TextView t = tv(title, 22, true);
            t.setShadowLayer(8, 0, 1, 0x8C0A192D);
            h.addView(t, mp(W, W, 14, 0, 0, 0));
        }
        return h;
    }

    // ---------------------------------------------------------------- navigation

    void show(String s) {
        current = s;
        content.removeAllViews();
        View v;
        switch (s) {
            case "goals": v = goalsView(); break;
            case "calendar": v = calendarView(); break;
            case "pastoral": v = pastoralView(); break;
            case "platforms": v = platformsView(); break;
            case "settings": v = settingsView(); break;
            case "web": v = webView(); break;
            default: v = homeView();
        }
        content.addView(v, new FrameLayout.LayoutParams(M, M));
        buildDrawer();
    }

    void go(String s) {
        drawerOpen = false;
        scrim.setVisibility(View.GONE);
        show(s);
    }

    void openDrawer() {
        drawerOpen = true;
        scrim.setVisibility(View.VISIBLE);
        drawer.animate().translationX(0).setDuration(220).start();
    }

    void closeDrawer() {
        drawerOpen = false;
        drawer.animate().translationX(-dp(312)).setDuration(200).withEndAction(() -> scrim.setVisibility(View.GONE)).start();
    }

    View navItem(String icon, String text, String target) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(16), dp(13), dp(16), dp(13));
        boolean active = target.equals(current) || (target.equals("platforms") && current.equals("web"));
        if (active) r.setBackground(box(0x29FFFFFF, 999, 0));
        TextView ic = tv(icon, 20, false);
        ic.setGravity(Gravity.CENTER);
        r.addView(ic, new LinearLayout.LayoutParams(dp(32), W));
        r.addView(tv(text, 16, true), mp(W, W, 10, 0, 0, 0));
        r.setOnClickListener(v -> go(target));
        return r;
    }

    void buildDrawer() {
        if (drawer != null) root.removeView(drawer);
        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setBackground(box(0xB8122236, 0, EDGE));
        drawer.setPadding(dp(24), dp(36), dp(24), dp(24));
        drawer.setClickable(true);
        drawer.addView(avatar(80), new LinearLayout.LayoutParams(dp(80), dp(80)));
        drawer.addView(tv(Prefs.name(this), 20, true), mp(W, W, 0, 14, 0, 0));
        drawer.addView(tv("Distrito " + Prefs.district(this), 14, false), mp(W, W, 0, 2, 0, 0));
        drawer.addView(line(), mp(M, dp(1), 0, 16, 0, 0));
        drawer.addView(tv(cap(fmt(LocalDate.now(), "d 'de' MMMM 'de' yyyy")), 14, false), mp(W, W, 0, 14, 0, 14));
        drawer.addView(line(), mp(M, dp(1), 0, 0, 0, 12));
        drawer.addView(navItem("⌂", "Inicio", "home"));
        drawer.addView(navItem("◎", "Objetivos", "goals"));
        drawer.addView(navItem("▦", "Calendario", "calendar"));
        drawer.addView(navItem("♡", "Atención Pastoral", "pastoral"));
        drawer.addView(navItem("▣", "Plataformas", "platforms"));
        drawer.addView(new View(this), new LinearLayout.LayoutParams(M, 0, 1f));
        drawer.addView(navItem("⚙", "Configuración", "settings"));
        root.addView(drawer, new FrameLayout.LayoutParams(dp(312), M));
        drawer.setTranslationX(drawerOpen ? 0 : -dp(312));
    }

    @Override
    public void onBackPressed() {
        if (drawerOpen) {
            closeDrawer();
            return;
        }
        if (current.equals("web")) {
            WebView w = webs.get(platform);
            if (w != null && w.canGoBack()) {
                w.goBack();
                return;
            }
        }
        if (!current.equals("home")) {
            show("home");
            return;
        }
        super.onBackPressed();
    }

    // ---------------------------------------------------------------- home

    View homeView() {
        LinearLayout c = col();
        c.addView(header(null, false));
        LocalDate today = LocalDate.now();
        TextView dt = tv(cap(fmt(today, "EEEE, d 'de' MMMM 'de' yyyy")), 14, true);
        dt.setShadowLayer(8, 0, 1, 0x8C0A192D);
        c.addView(dt, mp(W, W, 0, 22, 0, 0));
        TextView hi = tv("Hola, " + first(Prefs.name(this)), 30, true);
        hi.setShadowLayer(8, 0, 1, 0x8C0A192D);
        c.addView(hi, mp(W, W, 0, 4, 0, 0));

        LinearLayout q = glass();
        q.addView(label("Accesos rápidos"));
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams p = mp(0, W, i == 0 ? 0 : 5, 0, i == 2 ? 0 : 5, 0);
            p.weight = 1;
            row.addView(tile(i), p);
        }
        q.addView(row, mp(M, W, 0, 12, 0, 0));
        c.addView(q, mp(M, W, 0, 24, 0, 0));
        c.addView(weekWidget(), mp(M, W, 0, 24, 0, 0));
        return wrap(c);
    }

    View tile(final int i) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setPadding(dp(6), dp(14), dp(6), dp(14));
        t.setBackground(box(0x1FFFFFFF, 18, 0));
        TextView ic = tv(PI[i], 16, true);
        ic.setGravity(Gravity.CENTER);
        ic.setBackground(oval(0x38FFFFFF));
        t.addView(ic, new LinearLayout.LayoutParams(dp(44), dp(44)));
        TextView l = tv(PN[i], 12, true);
        l.setGravity(Gravity.CENTER);
        t.addView(l, mp(W, W, 0, 10, 0, 0));
        t.setOnClickListener(v -> {
            platform = i;
            show("web");
        });
        return t;
    }

    View weekWidget() {
        LocalDate today = LocalDate.now();
        final LocalDate mon = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate sun = mon.plusDays(6);
        LinearLayout w = glass();
        LinearLayout h = new LinearLayout(this);
        h.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(0, W, 1f);
        h.addView(tv("Próxima semana", 15, true), hp);
        h.addView(tv(fmt(mon, "d MMM") + " – " + fmt(sun, "d MMM"), 12, false));
        w.addView(h);
        List<Events.Ev> list = Events.between(mon, sun);
        if (list.isEmpty()) {
            w.addView(tv("Sin actividades programadas esa semana.", 14, false), mp(W, W, 0, 12, 0, 0));
            Events.Ev nx = Events.nextAfter(sun);
            if (nx != null) {
                w.addView(tv("Siguiente: " + nx.title + " · " + fmt(nx.start, "d MMM yyyy"), 12, false), mp(W, W, 0, 8, 0, 0));
            }
        } else {
            int shown = Math.min(6, list.size());
            for (int i = 0; i < shown; i++) w.addView(eventRow(list.get(i), mon), mp(M, W, 0, 12, 0, 0));
            if (list.size() > shown) {
                w.addView(tv("+ " + (list.size() - shown) + " más en el calendario", 12, true), mp(W, W, 0, 12, 0, 0));
            }
        }
        w.setOnClickListener(v -> {
            if (mon.getYear() == 2027) calMonth = YearMonth.from(mon);
            show("calendar");
        });
        return w;
    }

    View eventRow(Events.Ev ev, LocalDate from) {
        LocalDate d = ev.start.isBefore(from) ? from : ev.start;
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.addView(chip(fmt(d, "EEE").toUpperCase(ES), String.valueOf(d.getDayOfMonth())), new LinearLayout.LayoutParams(dp(56), dp(52)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.addView(tv(ev.title, 14, true));
        if (!ev.end.equals(ev.start)) t.addView(tv(range(ev), 12, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, W, 1f);
        p.leftMargin = dp(12);
        r.addView(t, p);
        return r;
    }

    // ---------------------------------------------------------------- calendario / objetivos / plataformas

    View goalsView() {
        LinearLayout c = col();
        c.addView(header("Objetivos", false));
        LinearLayout k = glass();
        k.setPadding(dp(20), dp(20), dp(20), dp(20));
        k.addView(tv("Aún no hay objetivos cargados.", 15, true));
        k.addView(tv("Cuando los subas, aparecerán aquí.", 13, false), mp(W, W, 0, 6, 0, 0));
        c.addView(k, mp(M, W, 0, 20, 0, 0));
        return wrap(c);
    }

    TextView arrow(String s, boolean on, final int delta) {
        TextView t = tv(s, 24, false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(GLASS, 16, EDGE));
        if (on) {
            t.setOnClickListener(v -> {
                calMonth = calMonth.plusMonths(delta);
                show("calendar");
            });
        } else {
            t.setAlpha(0.35f);
        }
        return t;
    }

    View calendarView() {
        LinearLayout c = col();
        c.addView(header("Calendario 2027", false));
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.addView(arrow("‹", calMonth.getMonthValue() > 1, -1), new LinearLayout.LayoutParams(dp(44), dp(44)));
        TextView m = tv(cap(fmt(calMonth.atDay(1), "MMMM yyyy")), 18, true);
        m.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams mpm = new LinearLayout.LayoutParams(0, W, 1f);
        nav.addView(m, mpm);
        nav.addView(arrow("›", calMonth.getMonthValue() < 12, 1), new LinearLayout.LayoutParams(dp(44), dp(44)));
        c.addView(nav, mp(M, W, 0, 18, 0, 0));

        LinearLayout g = glass();
        LocalDate first = calMonth.atDay(1);
        List<Events.Ev> list = Events.between(first, calMonth.atEndOfMonth());
        if (list.isEmpty()) {
            g.addView(tv("Sin actividades este mes.", 14, false));
        } else {
            for (int i = 0; i < list.size(); i++) g.addView(eventRow(list.get(i), first), mp(M, W, 0, i == 0 ? 0 : 12, 0, 0));
        }
        c.addView(g, mp(M, W, 0, 14, 0, 0));
        return wrap(c);
    }

    View platformsView() {
        LinearLayout c = col();
        c.addView(header("Plataformas", false));
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout k = glass();
            k.setOrientation(LinearLayout.HORIZONTAL);
            k.setGravity(Gravity.CENTER_VERTICAL);
            TextView ic = tv(PI[i], 16, true);
            ic.setGravity(Gravity.CENTER);
            ic.setBackground(oval(0x38FFFFFF));
            k.addView(ic, new LinearLayout.LayoutParams(dp(48), dp(48)));
            LinearLayout t = new LinearLayout(this);
            t.setOrientation(LinearLayout.VERTICAL);
            t.addView(tv(PN[i], 16, true));
            t.addView(tv(PU[i].replace("https://", ""), 12, false));
            k.addView(t, mp(W, W, 14, 0, 0, 0));
            k.setOnClickListener(v -> {
                platform = idx;
                show("web");
            });
            c.addView(k, mp(M, W, 0, i == 0 ? 20 : 12, 0, 0));
        }
        return wrap(c);
    }

    View webView() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        LinearLayout h = header(PN[platform], true);
        h.setPadding(dp(20), dp(16), dp(20), dp(10));
        c.addView(h);
        WebView w = webs.get(platform);
        if (w == null) {
            w = new WebView(this);
            WebSettings s = w.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setLoadWithOverviewMode(true);
            s.setUseWideViewPort(true);
            s.setBuiltInZoomControls(true);
            s.setDisplayZoomControls(false);
            CookieManager.getInstance().setAcceptCookie(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
            w.setBackgroundColor(Color.WHITE);
            w.setWebViewClient(new WebViewClient());
            w.loadUrl(PU[platform]);
            webs.put(platform, w);
        }
        if (w.getParent() != null) ((ViewGroup) w.getParent()).removeView(w);
        c.addView(w, new LinearLayout.LayoutParams(M, 0, 1f));
        return c;
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }

    // ---------------------------------------------------------------- atención pastoral

    TextView tab(String s, final int idx) {
        TextView t = tv(s, 14, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(12), 0, dp(12));
        if (pastTab == idx) {
            t.setBackground(box(TEAL, 999, 0));
            t.setTextColor(DARK);
        }
        t.setOnClickListener(v -> {
            pastTab = idx;
            show("pastoral");
        });
        return t;
    }

    void refreshPastoral() {
        if (nameEt != null) pName = nameEt.getText().toString();
        show("pastoral");
    }

    View pastoralView() {
        LinearLayout c = col();
        c.addView(header("Atención Pastoral", false));
        LinearLayout tabs = new LinearLayout(this);
        tabs.setBackground(box(GLASS, 999, EDGE));
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        tabs.addView(tab("Agendar", 0), new LinearLayout.LayoutParams(0, W, 1f));
        tabs.addView(tab("Citas", 1), new LinearLayout.LayoutParams(0, W, 1f));
        c.addView(tabs, mp(M, W, 0, 22, 0, 0));
        if (pastTab == 0) {
            c.addView(agendarCard(), mp(M, W, 0, 20, 0, 0));
            TextView save = button("Guardar cita");
            save.setOnClickListener(v -> saveCita());
            c.addView(save, mp(M, dp(52), 0, 20, 0, 0));
        } else {
            nameEt = null;
            c.addView(citasView(), mp(M, W, 0, 20, 0, 0));
        }
        return wrap(c);
    }

    View agendarCard() {
        LinearLayout k = glass();
        k.setPadding(dp(20), dp(20), dp(20), dp(20));
        k.addView(tv("Nueva cita", 15, true));

        k.addView(label("Fecha"), mp(W, W, 0, 16, 0, 0));
        TextView df = pill(pDate == null ? "Selecciona la fecha" : cap(fmt(pDate, "EEEE d 'de' MMMM 'de' yyyy")));
        df.setOnClickListener(v -> {
            LocalDate base = pDate == null ? LocalDate.now() : pDate;
            DatePickerDialog dlg = new DatePickerDialog(this, (view, yy, mm, dd) -> {
                pDate = LocalDate.of(yy, mm + 1, dd);
                refreshPastoral();
            }, base.getYear(), base.getMonthValue() - 1, base.getDayOfMonth());
            dlg.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dlg.show();
        });
        k.addView(df, mp(M, W, 0, 6, 0, 0));

        k.addView(label("Hora"), mp(W, W, 0, 16, 0, 0));
        TextView tf = pill(pTime == null ? "Selecciona la hora" : pTime.format(DateTimeFormatter.ofPattern("HH:mm")));
        tf.setOnClickListener(v -> {
            LocalTime base = pTime == null ? LocalTime.of(9, 0) : pTime;
            new TimePickerDialog(this, (view, hh, mi) -> {
                pTime = LocalTime.of(hh, mi);
                refreshPastoral();
            }, base.getHour(), base.getMinute(), true).show();
        });
        k.addView(tf, mp(M, W, 0, 6, 0, 0));

        k.addView(label("Nombre de la persona"), mp(W, W, 0, 16, 0, 0));
        nameEt = edit("Escribe el nombre", pName);
        k.addView(nameEt, mp(M, W, 0, 6, 0, 0));

        TextView note = tv("Te avisaremos siempre 3 horas antes de la cita.", 13, false);
        note.setBackground(box(0x1FFFFFFF, 16, 0));
        note.setPadding(dp(14), dp(12), dp(14), dp(12));
        k.addView(note, mp(M, W, 0, 18, 0, 0));
        return k;
    }

    void saveCita() {
        String name = nameEt == null ? "" : nameEt.getText().toString().trim();
        if (pDate == null || pTime == null || name.isEmpty()) {
            Toast.makeText(this, "Completa la fecha, la hora y el nombre.", Toast.LENGTH_SHORT).show();
            return;
        }
        long when = LocalDateTime.of(pDate, pTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        if (when <= System.currentTimeMillis()) {
            Toast.makeText(this, "Elige una fecha y hora futuras.", Toast.LENGTH_SHORT).show();
            return;
        }
        Prefs.Cita ct = new Prefs.Cita((int) (System.currentTimeMillis() / 1000L), when, name);
        List<Prefs.Cita> l = Prefs.citas(this);
        l.add(ct);
        Prefs.saveCitas(this, l);
        boolean ya = Notifier.scheduleCita(this, ct);
        Toast.makeText(this, ya ? "Cita guardada. Faltan menos de 3 horas, te avisamos ahora."
                : "Cita guardada. Te avisaremos 3 horas antes.", Toast.LENGTH_LONG).show();
        pDate = null;
        pTime = null;
        pName = "";
        nameEt = null;
        pastTab = 1;
        show("pastoral");
    }

    View citasView() {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        LocalDate today = LocalDate.now();
        List<Prefs.Cita> hoy = new ArrayList<>();
        List<Prefs.Cita> prox = new ArrayList<>();
        for (Prefs.Cita ct : Prefs.citas(this)) {
            LocalDate d = Instant.ofEpochMilli(ct.when).atZone(ZoneId.systemDefault()).toLocalDate();
            if (d.equals(today)) hoy.add(ct);
            else if (d.isAfter(today)) prox.add(ct);
        }
        k.addView(citaCard("Hoy", cap(fmt(today, "EEEE d 'de' MMMM")), hoy, true));
        LinearLayout.LayoutParams p = mp(M, W, 0, 16, 0, 0);
        k.addView(citaCard("Próximos días", "", prox, false), p);
        return k;
    }

    View citaCard(String title, String sub, List<Prefs.Cita> l, boolean isToday) {
        LinearLayout g = glass();
        LinearLayout h = new LinearLayout(this);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.addView(tv(title, 15, true), new LinearLayout.LayoutParams(0, W, 1f));
        if (!sub.isEmpty()) h.addView(tv(sub, 12, false));
        g.addView(h);
        if (l.isEmpty()) {
            g.addView(tv("No hay citas.", 14, false), mp(W, W, 0, 12, 0, 0));
        } else {
            for (Prefs.Cita ct : l) g.addView(citaRow(ct, isToday), mp(M, W, 0, 12, 0, 0));
        }
        return g;
    }

    View citaRow(final Prefs.Cita ct, boolean isToday) {
        LocalDateTime dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(ct.when), ZoneId.systemDefault());
        String hm = dt.format(DateTimeFormatter.ofPattern("HH:mm"));
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        View cp = isToday ? chip("HOY", hm)
                : chip(fmt(dt.toLocalDate(), "EEE").toUpperCase(ES), String.valueOf(dt.getDayOfMonth()));
        r.addView(cp, new LinearLayout.LayoutParams(dp(56), dp(52)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.addView(tv(ct.person, 14, true));
        t.addView(tv((isToday ? "" : hm + " · ") + "Aviso 3 h antes", 12, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, W, 1f);
        p.leftMargin = dp(12);
        r.addView(t, p);
        TextView x = tv("✕", 16, true);
        x.setGravity(Gravity.CENTER);
        x.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("¿Eliminar esta cita?")
                .setPositiveButton("Eliminar", (dlg, which) -> {
                    Notifier.cancel(this, ct.id);
                    List<Prefs.Cita> l = Prefs.citas(this);
                    l.removeIf(z -> z.id == ct.id);
                    Prefs.saveCitas(this, l);
                    show("pastoral");
                })
                .setNegativeButton("Cancelar", null)
                .show());
        r.addView(x, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return r;
    }

    // ---------------------------------------------------------------- configuración

    View settingsView() {
        LinearLayout c = col();
        c.addView(header("Configuración", true));
        LinearLayout k = glass();
        k.setPadding(dp(20), dp(24), dp(20), dp(24));
        k.addView(label("Perfil"));
        LinearLayout.LayoutParams ap = mp(dp(104), dp(104), 0, 18, 0, 0);
        ap.gravity = Gravity.CENTER_HORIZONTAL;
        k.addView(avatar(104), ap);
        TextView ph = tv("Cambiar foto de perfil", 14, true);
        ph.setTextColor(DARK);
        ph.setGravity(Gravity.CENTER);
        ph.setBackground(box(TEAL, 999, 0));
        ph.setPadding(dp(18), dp(10), dp(18), dp(10));
        ph.setOnClickListener(v -> pickPhoto());
        LinearLayout.LayoutParams pp = mp(W, W, 0, 14, 0, 0);
        pp.gravity = Gravity.CENTER_HORIZONTAL;
        k.addView(ph, pp);
        k.addView(label("Nombre"), mp(W, W, 0, 22, 0, 0));
        final EditText ne = edit("Nombre", Prefs.name(this));
        k.addView(ne, mp(M, W, 0, 6, 0, 0));
        k.addView(label("Distrito"), mp(W, W, 0, 16, 0, 0));
        final EditText de = edit("Distrito", Prefs.district(this));
        k.addView(de, mp(M, W, 0, 6, 0, 0));
        c.addView(k, mp(M, W, 0, 20, 0, 0));
        TextView save = button("Guardar cambios");
        save.setOnClickListener(v -> {
            String n = ne.getText().toString().trim();
            String d = de.getText().toString().trim();
            if (n.isEmpty()) {
                Toast.makeText(this, "Escribe tu nombre.", Toast.LENGTH_SHORT).show();
                return;
            }
            Prefs.setProfile(this, n, d);
            Toast.makeText(this, "Cambios guardados.", Toast.LENGTH_SHORT).show();
            show("home");
        });
        c.addView(save, mp(M, dp(52), 0, 20, 0, 0));
        return wrap(c);
    }

    void pickPhoto() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        startActivityForResult(Intent.createChooser(i, "Elegir foto"), REQ_PHOTO);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_PHOTO && res == RESULT_OK && data != null && data.getData() != null) {
            savePhoto(data.getData());
        }
    }

    void savePhoto(Uri u) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(u)) {
                BitmapFactory.decodeStream(in, null, o);
            }
            int sample = 1;
            while (o.outWidth / (sample * 2) >= 600 && o.outHeight / (sample * 2) >= 600) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            Bitmap bm;
            try (InputStream in2 = getContentResolver().openInputStream(u)) {
                bm = BitmapFactory.decodeStream(in2, null, o2);
            }
            if (bm == null) throw new Exception("sin imagen");
            int side = Math.min(bm.getWidth(), bm.getHeight());
            Bitmap sq = Bitmap.createBitmap(bm, (bm.getWidth() - side) / 2, (bm.getHeight() - side) / 2, side, side);
            int rot = 0;
            try (InputStream in3 = getContentResolver().openInputStream(u)) {
                android.media.ExifInterface ex = new android.media.ExifInterface(in3);
                int ori = ex.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1);
                if (ori == 6) rot = 90;
                else if (ori == 3) rot = 180;
                else if (ori == 8) rot = 270;
            } catch (Exception ignore) { }
            if (rot != 0) {
                Matrix mx = new Matrix();
                mx.postRotate(rot);
                sq = Bitmap.createBitmap(sq, 0, 0, sq.getWidth(), sq.getHeight(), mx, true);
            }
            try (FileOutputStream out = new FileOutputStream(new File(getFilesDir(), "avatar.jpg"))) {
                sq.compress(Bitmap.CompressFormat.JPEG, 90, out);
            }
            show("settings");
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo usar esa foto.", Toast.LENGTH_SHORT).show();
        }
    }
}

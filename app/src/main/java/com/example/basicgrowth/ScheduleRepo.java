package com.example.basicgrowth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Holds the signed-in user's workout schedule. Same Firestore layout as the web app:
 * users/{uid}/days/{YYYY-MM-DD} = { rest, items: [{ m, e, s, r, done, doneAt }] }
 */
public final class ScheduleRepo {

    public interface Listener {
        void onChanged();

        default void onError(String message) {}
    }

    public static final class Item {
        public String m = "";
        public String e = "";
        public int s;
        public String r = "";
        public boolean done;
        public String doneAt;
    }

    public static final class Day {
        public boolean rest;
        public final List<Item> items = new ArrayList<>();
    }

    public static final class Row {
        public final String date;
        public final Item item;

        Row(String date, Item item) {
            this.date = date;
            this.item = item;
        }
    }

    private static final ScheduleRepo INSTANCE = new ScheduleRepo();

    public static ScheduleRepo get() {
        return INSTANCE;
    }

    private final Map<String, Day> sched = new HashMap<>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private boolean ready;
    private String uid;

    private ScheduleRepo() {}

    // ---- listeners ----
    public void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    private void fire() {
        for (Listener l : listeners) l.onChanged();
    }

    private void error(String msg) {
        for (Listener l : listeners) l.onError(msg);
    }

    // ---- loading ----
    public boolean isReady() {
        return ready;
    }

    /** Call after sign-in (safe to call repeatedly). */
    public void start() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) {
            clear();
            return;
        }
        if (u.getUid().equals(uid)) return; // already loaded or loading
        uid = u.getUid();
        ready = false;
        sched.clear();
        final String loading = uid;
        days(loading).get()
                .addOnSuccessListener(snap -> {
                    if (!loading.equals(uid)) return;
                    sched.clear();
                    for (DocumentSnapshot d : snap.getDocuments()) sched.put(d.getId(), parse(d));
                    ready = true;
                    fire();
                })
                .addOnFailureListener(e -> {
                    if (!loading.equals(uid)) return;
                    uid = null; // allow a retry next time
                    ready = true;
                    error("Could not load your schedule.");
                    fire();
                });
    }

    /** Call on log out. */
    public void clear() {
        uid = null;
        ready = false;
        sched.clear();
        fire();
    }

    private static CollectionReference days(String uid) {
        return FirebaseFirestore.getInstance().collection("users").document(uid).collection("days");
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private static Day parse(DocumentSnapshot d) {
        Day day = new Day();
        Boolean r = d.getBoolean("rest");
        day.rest = r != null && r;
        Object raw = d.get("items");
        if (raw instanceof List) {
            for (Object o : (List<?>) raw) {
                if (!(o instanceof Map)) continue;
                Map<?, ?> m = (Map<?, ?>) o;
                Item it = new Item();
                it.m = str(m.get("m"));
                it.e = str(m.get("e"));
                Object s = m.get("s");
                it.s = s instanceof Number ? ((Number) s).intValue() : 0;
                it.r = str(m.get("r"));
                it.done = Boolean.TRUE.equals(m.get("done"));
                Object da = m.get("doneAt");
                it.doneAt = da == null ? null : da.toString();
                day.items.add(it);
            }
        }
        return day;
    }

    // ---- reading ----
    public Day day(String date) {
        return sched.get(date);
    }

    public Day dayOrEmpty(String date) {
        Day d = sched.get(date);
        return d != null ? d : new Day();
    }

    /** Completed exercises, newest day first. */
    public List<Row> completed() {
        List<String> keys = new ArrayList<>(sched.keySet());
        Collections.sort(keys, Collections.reverseOrder());
        List<Row> rows = new ArrayList<>();
        for (String k : keys) {
            for (Item it : sched.get(k).items) {
                if (it.done) rows.add(new Row(k, it));
            }
        }
        return rows;
    }

    /** {workouts completed, active days, last 7 days} */
    public int[] stats() {
        List<Row> rows = completed();
        Calendar wk = Calendar.getInstance();
        wk.add(Calendar.DAY_OF_MONTH, -6);
        String from = Data.key(wk);
        java.util.Set<String> active = new java.util.HashSet<>();
        int last7 = 0;
        for (Row r : rows) {
            active.add(r.date);
            if (r.date.compareTo(from) >= 0) last7++;
        }
        return new int[]{rows.size(), active.size(), last7};
    }

    // ---- changing ----
    private Day mutable(String date) {
        Day d = sched.get(date);
        if (d == null) {
            d = new Day();
            sched.put(date, d);
        }
        return d;
    }

    /** Returns false if that day is a rest day. */
    public boolean addExercise(String date, String muscleId, int index) {
        Data.Muscle mu = Data.MUSCLES.get(muscleId);
        if (mu == null || index < 0 || index >= mu.ex.size()) return false;
        Day d = mutable(date);
        if (d.rest) return false;
        Data.Exercise x = mu.ex.get(index);
        Item it = new Item();
        it.m = muscleId;
        it.e = x.name;
        it.s = x.sets;
        it.r = x.reps;
        it.done = false;
        it.doneAt = null;
        d.items.add(it);
        save(date, d);
        fire();
        return true;
    }

    public void removeItem(String date, int i) {
        Day d = sched.get(date);
        if (d == null || i < 0 || i >= d.items.size()) return;
        d.items.remove(i);
        save(date, d);
        fire();
    }

    public void setRest(String date, boolean rest) {
        Day d = mutable(date);
        d.rest = rest;
        save(date, d);
        fire();
    }

    public void toggleDone(String date, int i) {
        Day d = sched.get(date);
        if (d == null || i < 0 || i >= d.items.size()) return;
        Item it = d.items.get(i);
        it.done = !it.done;
        it.doneAt = it.done ? isoNow() : null;
        save(date, d);
        fire();
    }

    private static String isoNow() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date());
    }

    private void save(String date, Day day) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) return;
        Map<String, Object> doc = new HashMap<>();
        doc.put("rest", day.rest);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Item it : day.items) {
            Map<String, Object> m = new HashMap<>();
            m.put("m", it.m);
            m.put("e", it.e);
            m.put("s", it.s);
            m.put("r", it.r);
            m.put("done", it.done);
            m.put("doneAt", it.doneAt);
            items.add(m);
        }
        doc.put("items", items);
        days(u.getUid()).document(date).set(doc)
                .addOnFailureListener(e -> error("Could not save. Check your connection."));
    }
}

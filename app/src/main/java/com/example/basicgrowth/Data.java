package com.example.basicgrowth;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Exercise data, tutorials and muscle shapes (same content as the web app's lib/data.js). */
public final class Data {

    public static final class Exercise {
        public final String name;
        public final int sets;
        public final String reps;
        public final String cue;
        public final String[] steps;

        Exercise(String name, int sets, String reps, String cue, String[] steps) {
            this.name = name;
            this.sets = sets;
            this.reps = reps;
            this.cue = cue;
            this.steps = steps;
        }
    }

    public static final class Muscle {
        public final String id;
        public final String name;
        public final List<Exercise> ex = new ArrayList<>();

        Muscle(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static final Map<String, Muscle> MUSCLES = new LinkedHashMap<>();
    public static final Map<String, float[][]> FRONT = new LinkedHashMap<>();
    public static final Map<String, float[][]> BACK = new LinkedHashMap<>();
    private static final Map<String, String[]> TUT = new LinkedHashMap<>();

    private Data() {}

    private static void muscle(String id, String name, Object[][] list) {
        Muscle m = new Muscle(id, name);
        for (Object[] x : list) {
            String n = (String) x[0];
            String cue = (String) x[3];
            String[] steps = TUT.get(n);
            if (steps == null) steps = new String[]{cue};
            m.ex.add(new Exercise(n, (Integer) x[1], (String) x[2], cue, steps));
        }
        MUSCLES.put(id, m);
    }

    public static String muscleName(String id) {
        Muscle m = MUSCLES.get(id);
        return m != null ? m.name : id;
    }

    public static List<Muscle> muscleList() {
        return new ArrayList<>(MUSCLES.values());
    }

    // ---- dates (same keys as the web app: YYYY-MM-DD) ----
    public static String key(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static String todayKey() {
        return key(Calendar.getInstance());
    }

    public static Calendar parse(String k) {
        String[] p = k.split("-");
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
        return c;
    }

    /** e.g. "Thursday, December 3" */
    public static String nice(String k) {
        return new SimpleDateFormat("EEEE, MMMM d", Locale.ENGLISH).format(parse(k).getTime());
    }

    static {
        TUT.put("Barbell bench press", new String[]{"Lie flat, feet planted, shoulder blades pinched, grip just wider than shoulders.", "Lower the bar to mid-chest with control, then press up until your arms are straight.", "Don’t bounce the bar or flare your elbows far from your body."});
        TUT.put("Incline dumbbell press", new String[]{"Set the bench to 30°, dumbbells at chest height, palms forward.", "Press up and slightly together, then lower slowly to a deep stretch.", "Don’t set the bench too steep; it turns into a shoulder press."});
        TUT.put("Push-ups", new String[]{"Hands just outside your shoulders, body in one straight line.", "Lower until your chest nearly touches the floor, then push away.", "Don’t let your hips sag or your elbows flare wide."});
        TUT.put("Overhead press", new String[]{"Bar at your collarbone, grip just outside shoulders, core and glutes tight.", "Press straight up, moving your head through at the top.", "Don’t lean back or arch your lower back."});
        TUT.put("Lateral raises", new String[]{"Stand tall with light dumbbells at your sides, slight bend in the elbows.", "Raise your arms out to shoulder height, leading with the elbows, then lower slowly.", "Don’t swing the weights or shrug."});
        TUT.put("Face pulls", new String[]{"Set a rope at face height, step back, arms extended.", "Pull to eye level with hands apart, squeezing the rear shoulders.", "Don’t lean back or use momentum."});
        TUT.put("Barbell curl", new String[]{"Stand tall, underhand grip, elbows at your sides.", "Curl the bar to shoulder height, squeeze, then lower for 2–3 seconds.", "Don’t swing your torso or let your elbows drift forward."});
        TUT.put("Hammer curl", new String[]{"Hold dumbbells with your palms facing each other.", "Curl up keeping the grip neutral, then lower slowly.", "Don’t rock your body to lift the weight."});
        TUT.put("Incline dumbbell curl", new String[]{"Sit back on a 45–60° bench with your arms hanging straight down.", "Curl up without moving your upper arm, then lower to a full stretch.", "Don’t shorten the range at the bottom."});
        TUT.put("Close-grip bench press", new String[]{"Lie flat, grip about shoulder-width, elbows tucked in.", "Lower to the lower chest, then press up until your arms lock.", "Don’t go narrower than shoulder width; it strains the wrists."});
        TUT.put("Rope pushdown", new String[]{"Stand at a high cable with your elbows pinned to your ribs.", "Push down and spread the rope at the bottom, then return slowly.", "Don’t let your elbows drift forward or lean over the weight."});
        TUT.put("Overhead extension", new String[]{"Hold one dumbbell overhead with both hands, upper arms by your ears.", "Lower it behind your head by bending your elbows, then extend fully.", "Don’t flare your elbows or arch your back."});
        TUT.put("Wrist curl", new String[]{"Rest your forearms on a bench, palms up, wrists hanging past the edge.", "Curl the weight up using only your wrists, then lower to a full stretch.", "Don’t lift your forearms off the bench."});
        TUT.put("Reverse curl", new String[]{"Hold a bar overhand, hands shoulder-width, elbows at your sides.", "Curl up while keeping your wrists straight, then lower for 3 seconds.", "Don’t let your wrists bend backward."});
        TUT.put("Farmer’s carry", new String[]{"Pick up heavy weights, stand tall, shoulders down and back.", "Walk with short, steady steps for the set distance.", "Don’t lean sideways or let your shoulders hunch."});
        TUT.put("Hanging knee raise", new String[]{"Hang from a bar with a firm grip and a still body.", "Raise your knees to hip height and curl your pelvis up, then lower slowly.", "Don’t swing; stop the set if your grip fails first."});
        TUT.put("Plank", new String[]{"Forearms on the floor, elbows under your shoulders, legs straight.", "Squeeze your glutes and abs so your body forms a straight line, then hold.", "Don’t let your hips sag or pike up."});
        TUT.put("Cable crunch", new String[]{"Kneel at a high cable with the rope by your ears.", "Round your spine and bring your elbows toward your knees, then return.", "Don’t pull with your arms or move your hips."});
        TUT.put("Back squat", new String[]{"Bar on your upper back, feet shoulder-width, toes slightly out.", "Sit down and back until your thighs are parallel, then drive up through your whole foot.", "Don’t let your knees cave in or your chest drop."});
        TUT.put("Leg press", new String[]{"Feet shoulder-width on the platform, lower back flat on the pad.", "Lower until your knees reach about 90°, then press up.", "Don’t lock out your knees or lift your hips."});
        TUT.put("Walking lunges", new String[]{"Stand tall with dumbbells at your sides.", "Step forward, lower until both knees reach 90°, then push off into the next step.", "Don’t let the front knee collapse inward."});
        TUT.put("Standing calf raise", new String[]{"Balls of your feet on a step, heels hanging off.", "Rise as high as you can, pause, then lower to a deep stretch.", "Don’t bounce at the bottom."});
        TUT.put("Seated calf raise", new String[]{"Sit with your knees under the pad, balls of your feet on the platform.", "Raise your heels high, pause, then lower for 3 seconds.", "Don’t rush the lowering."});
        TUT.put("Barbell shrug", new String[]{"Stand holding a bar at thigh level, arms straight.", "Lift your shoulders straight up toward your ears, pause, then lower slowly.", "Don’t roll your shoulders or bend your elbows."});
        TUT.put("Pull-ups", new String[]{"Hang from the bar with an overhand grip a bit wider than your shoulders.", "Pull your chest to the bar, then lower to a full hang.", "Don’t kick or swing for momentum."});
        TUT.put("Barbell row", new String[]{"Hinge at the hips with a flat back, bar hanging below your knees.", "Pull the bar to your lower ribs, squeeze your back, then lower with control.", "Don’t round your back or stand up as you pull."});
        TUT.put("Lat pulldown", new String[]{"Sit with your thighs under the pad, grip wider than your shoulders.", "Pull the bar to your upper chest, driving your elbows down, then return slowly.", "Don’t lean far back or pull behind your neck."});
        TUT.put("Romanian deadlift", new String[]{"Hold the bar at your thighs with soft knees and a flat back.", "Push your hips back and slide the bar down your legs until you feel a hamstring stretch, then stand.", "Don’t round your spine or let the bar drift away."});
        TUT.put("Back extension", new String[]{"Set the pad at hip level, ankles secured, body straight.", "Lower your torso, then rise to a straight line.", "Don’t hyperextend at the top."});
        TUT.put("Hip thrust", new String[]{"Upper back on a bench, bar over your hips, feet flat.", "Drive through your heels until your hips line up with your torso, pause, then lower.", "Don’t overarch your lower back."});
        TUT.put("Bulgarian split squat", new String[]{"Rear foot on a bench, front foot a long step ahead.", "Lower straight down until the front thigh is parallel, then drive up.", "Don’t let the front knee cave in."});
        TUT.put("Lying leg curl", new String[]{"Lie face down with the pad just above your heels and hips down.", "Curl your heels toward your glutes, pause, then lower for 3 seconds.", "Don’t lift your hips off the pad."});
        TUT.put("Stiff-leg deadlift", new String[]{"Stand with the bar at your thighs, legs nearly straight.", "Hinge forward keeping the bar close until you feel the stretch, then stand.", "Don’t round your back."});

        muscle("chest", "Chest", new Object[][]{
                {"Barbell bench press", 4, "8–10", "Shoulder blades pinched, lower to mid-chest, press up."},
                {"Incline dumbbell press", 3, "10–12", "Bench at 30°, press up and slightly in."},
                {"Push-ups", 3, "12–15", "Body in a straight line, chest to the floor."},
        });
        muscle("shoulders", "Shoulders", new Object[][]{
                {"Overhead press", 4, "8–10", "Brace your core, press straight overhead."},
                {"Lateral raises", 3, "12–15", "Lead with elbows, stop at shoulder height."},
                {"Face pulls", 3, "15", "Pull to eye level, squeeze rear delts."},
        });
        muscle("biceps", "Biceps", new Object[][]{
                {"Barbell curl", 3, "10–12", "Keep elbows pinned to your sides."},
                {"Hammer curl", 3, "10–12", "Neutral grip, no swinging."},
                {"Incline dumbbell curl", 3, "12", "Full stretch at the bottom."},
        });
        muscle("triceps", "Triceps", new Object[][]{
                {"Close-grip bench press", 3, "8–10", "Hands shoulder-width, elbows tucked."},
                {"Rope pushdown", 3, "12–15", "Lock elbows in place, spread the rope at the bottom."},
                {"Overhead extension", 3, "10–12", "Keep upper arms near your ears."},
        });
        muscle("forearms", "Forearms", new Object[][]{
                {"Wrist curl", 3, "15", "Rest forearms on a bench, curl through full range."},
                {"Reverse curl", 3, "12", "Overhand grip, slow lowering."},
                {"Farmer’s carry", 3, "40 m", "Heavy, tall posture, firm grip."},
        });
        muscle("abs", "Abs", new Object[][]{
                {"Hanging knee raise", 3, "12–15", "Control the swing, curl the pelvis up."},
                {"Plank", 3, "45 sec", "Squeeze glutes, ribs down."},
                {"Cable crunch", 3, "12–15", "Round the spine, hips stay still."},
        });
        muscle("quads", "Quads", new Object[][]{
                {"Back squat", 4, "6–8", "Knees track over toes, hit parallel or below."},
                {"Leg press", 3, "10–12", "Don’t lock out knees at the top."},
                {"Walking lunges", 3, "10 / leg", "Long step, torso upright."},
        });
        muscle("calves", "Calves", new Object[][]{
                {"Standing calf raise", 4, "12–15", "Pause at the top, full stretch at the bottom."},
                {"Seated calf raise", 3, "15", "Slow 3-second lowering."},
        });
        muscle("traps", "Traps", new Object[][]{
                {"Barbell shrug", 4, "10–12", "Lift straight up, no neck rolling."},
                {"Farmer’s carry", 3, "40 m", "Shoulders down and back."},
        });
        muscle("lats", "Lats", new Object[][]{
                {"Pull-ups", 4, "6–10", "Pull chest to bar, full hang at the bottom."},
                {"Barbell row", 4, "8–10", "Hinge at the hips, pull to your lower ribs."},
                {"Lat pulldown", 3, "10–12", "Drive elbows down toward your pockets."},
        });
        muscle("lowback", "Lower back", new Object[][]{
                {"Romanian deadlift", 3, "8–10", "Soft knees, push hips back, flat spine."},
                {"Back extension", 3, "12–15", "Rise to a straight line, don’t overarch."},
        });
        muscle("glutes", "Glutes", new Object[][]{
                {"Hip thrust", 4, "8–12", "Chin tucked, pause and squeeze at the top."},
                {"Bulgarian split squat", 3, "10 / leg", "Lean slightly forward to load glutes."},
        });
        muscle("hamstrings", "Hamstrings", new Object[][]{
                {"Lying leg curl", 3, "10–12", "Slow lowering, hips stay down."},
                {"Stiff-leg deadlift", 3, "8–10", "Feel the stretch, keep the bar close."},
        });

        FRONT.put("shoulders", new float[][]{{62,92,13,12,0}, {138,92,13,12,0}});
        FRONT.put("chest", new float[][]{{85,112,16,12,0}, {115,112,16,12,0}});
        FRONT.put("biceps", new float[][]{{50,130,8,19,8}, {150,130,8,19,-8}});
        FRONT.put("forearms", new float[][]{{42,174,7,22,6}, {158,174,7,22,-6}});
        FRONT.put("abs", new float[][]{{100,155,12,28,0}});
        FRONT.put("quads", new float[][]{{84,255,16,45,0}, {116,255,16,45,0}});
        FRONT.put("calves", new float[][]{{82,345,10,28,0}, {118,345,10,28,0}});
        BACK.put("shoulders", new float[][]{{62,92,13,12,0}, {138,92,13,12,0}});
        BACK.put("traps", new float[][]{{100,88,20,13,0}});
        BACK.put("lats", new float[][]{{84,132,13,26,-6}, {116,132,13,26,6}});
        BACK.put("triceps", new float[][]{{50,130,8,19,8}, {150,130,8,19,-8}});
        BACK.put("forearms", new float[][]{{42,174,7,22,6}, {158,174,7,22,-6}});
        BACK.put("lowback", new float[][]{{100,185,15,14,0}});
        BACK.put("glutes", new float[][]{{86,222,15,14,0}, {114,222,15,14,0}});
        BACK.put("hamstrings", new float[][]{{84,275,15,38,0}, {116,275,15,38,0}});
        BACK.put("calves", new float[][]{{82,345,10,28,0}, {118,345,10,28,0}});
    }
}

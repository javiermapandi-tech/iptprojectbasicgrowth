package com.example.basicgrowth;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class HomeActivity extends AppCompatActivity {
    private static final int BG=Color.rgb(0,35,8), CARD=Color.rgb(5,43,14), GREEN=Color.rgb(151,224,137), MUTED=Color.rgb(145,169,145);
    private final Map<String, String[][]> exercises = new LinkedHashMap<>();
    private final Map<String, String[]> tutorials = new HashMap<>();
    private LinearLayout root;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadExercises();
        buildScreen();
    }

    private void loadExercises() {
        exercises.put("Chest", new String[][]{{"Barbell bench press","4","8–10","Shoulder blades pinched, lower to mid-chest, press up."},{"Incline dumbbell press","3","10–12","Bench at 30°, press up and slightly in."},{"Push-ups","3","12–15","Body in a straight line, chest to the floor."}});
        exercises.put("Shoulders", new String[][]{{"Overhead press","4","8–10","Brace your core, press straight overhead."},{"Lateral raises","3","12–15","Lead with elbows, stop at shoulder height."},{"Face pulls","3","15","Pull to eye level, squeeze rear delts."}});
        exercises.put("Biceps", new String[][]{{"Barbell curl","3","10–12","Keep elbows pinned to your sides."},{"Hammer curl","3","10–12","Neutral grip, no swinging."},{"Incline dumbbell curl","3","12","Full stretch at the bottom."}});
        exercises.put("Triceps", new String[][]{{"Close-grip bench press","3","8–10","Hands shoulder-width, elbows tucked."},{"Rope pushdown","3","12–15","Lock elbows in place, spread the rope at the bottom."},{"Overhead extension","3","10–12","Keep upper arms near your ears."}});
        exercises.put("Forearms", new String[][]{{"Wrist curl","3","15","Rest forearms on a bench, curl through full range."},{"Reverse curl","3","12","Overhand grip, slow lowering."},{"Farmer’s carry","3","40 m","Heavy, tall posture, firm grip."}});
        exercises.put("Abs", new String[][]{{"Hanging knee raise","3","12–15","Control the swing, curl the pelvis up."},{"Plank","3","45 sec","Squeeze glutes, ribs down."},{"Cable crunch","3","12–15","Round the spine, hips stay still."}});
        exercises.put("Quads", new String[][]{{"Back squat","4","6–8","Knees track over toes, hit parallel or below."},{"Leg press","3","10–12","Don’t lock out knees at the top."},{"Walking lunges","3","10 / leg","Long step, torso upright."}});
        exercises.put("Calves", new String[][]{{"Standing calf raise","4","12–15","Pause at the top, full stretch at the bottom."},{"Seated calf raise","3","15","Slow 3-second lowering."}});
        exercises.put("Traps", new String[][]{{"Barbell shrug","4","10–12","Lift straight up, no neck rolling."},{"Farmer’s carry","3","40 m","Shoulders down and back."}});
        exercises.put("Lats", new String[][]{{"Pull-ups","4","6–10","Pull chest to bar, full hang at the bottom."},{"Barbell row","4","8–10","Hinge at the hips, pull to your lower ribs."},{"Lat pulldown","3","10–12","Drive elbows down toward your pockets."}});
        exercises.put("Lower back", new String[][]{{"Romanian deadlift","3","8–10","Soft knees, push hips back, flat spine."},{"Back extension","3","12–15","Rise to a straight line, don’t overarch."}});
        exercises.put("Glutes", new String[][]{{"Hip thrust","4","8–12","Chin tucked, pause and squeeze at the top."},{"Bulgarian split squat","3","10 / leg","Lean slightly forward to load glutes."}});
        exercises.put("Hamstrings", new String[][]{{"Lying leg curl","3","10–12","Slow lowering, hips stay down."},{"Stiff-leg deadlift","3","8–10","Feel the stretch, keep the bar close."}});
    }

    private void buildScreen() {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(18),dp(28),dp(18),dp(28)); scroll.addView(root);
        TextView title=label("Basic ",30,Color.WHITE,true); TextView growth=label("Growth",30,0xff78b879,true);
        LinearLayout heading=new LinearLayout(this); heading.addView(title); heading.addView(growth); root.addView(heading);
        TextView sub=label("MUSCLE GROUPS",17,Color.WHITE,true); sub.setPadding(dp(2),dp(18),0,0); root.addView(sub);
        TextView hint=label("Tap a highlighted muscle to explore exercises",12,MUTED,false); root.addView(hint);
        AnatomyView anatomy=new AnatomyView(this, muscle -> showMuscle(muscle));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(390)); ap.topMargin=dp(8); root.addView(anatomy,ap);
        TextView calendarTitle=label("Workout Calendar",19,Color.WHITE,true); calendarTitle.setPadding(0,dp(18),0,dp(8)); root.addView(calendarTitle);
        TextView calendarText=label("Your workout schedule and completed exercises will appear here.",13,MUTED,false); root.addView(calendarText);
        TextView about=label("Basic Growth helps you train with a plan. Build strength. Grow better.",13,MUTED,false); about.setPadding(0,dp(24),0,dp(8)); root.addView(about);
        setContentView(scroll);
    }

    private void showMuscle(String muscle) {
        String[][] list=exercises.get(muscle); if(list==null)return;
        String[] names=new String[list.length]; for(int i=0;i<list.length;i++) names[i]=list[i][0]+"  ·  "+list[i][1]+" sets × "+list[i][2];
        new AlertDialog.Builder(this).setTitle(muscle)
            .setMessage("Choose an exercise to see how to do it.")
            .setItems(names,(d,which)->showExercise(muscle,list[which]))
            .setNegativeButton("Close",null).show();
    }

    private void showExercise(String muscle,String[] e) {
        String message=e[1]+" sets × "+e[2]+"\n\nKey cue: "+e[3]+"\n\nAdd this exercise to your workout schedule or watch a tutorial.";
        new AlertDialog.Builder(this).setTitle(e[0]).setMessage(message)
            .setPositiveButton("Add to schedule",(d,w)->{
                String item=e[0]+" — "+muscle+" — "+e[1]+" sets × "+e[2];
                getSharedPreferences("workouts",MODE_PRIVATE).edit().putString("last_added",item).apply();
                Toast.makeText(this,"Added to your workout list: "+e[0],Toast.LENGTH_LONG).show();
            })
            .setNeutralButton("Watch tutorial",(d,w)->{
                String q=Uri.encode("how to "+e[0]);
                startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results?search_query="+q)));
            }).setNegativeButton("Back",(d,w)->showMuscle(muscle)).show();
    }

    private TextView label(String text,int size,int color,boolean bold) {
        TextView v=new TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,1);return v;
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density);}

    public static class AnatomyView extends View {
        interface Pick { void onPick(String name); }
        private final Pick pick; private final Paint p=new Paint(3); private final Map<String,ArrayList<float[]>> zones=new LinkedHashMap<>();
        private float scale,offsetX,offsetY;
        private final int silhouette=0xff294b35, muscle=0xff477d4e, stroke=0xff8fce83, selected=0xffb4f6a5;
        AnatomyView(android.content.Context c,Pick callback){super(c);pick=callback;setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        @Override protected void onDraw(android.graphics.Canvas c){
            super.onDraw(c); c.drawColor(Color.TRANSPARENT);
            float w=getWidth(),h=getHeight(); scale=Math.min(w/360f,h/360f); offsetX=(w-360*scale)/2; offsetY=(h-360*scale)/2;
            c.save();c.translate(offsetX,offsetY);c.scale(scale,scale);
            p.setColor(0xff8dbb8b);p.setTextSize(13);p.setTextAlign(Paint.Align.CENTER);c.drawText("FRONT",90,16,p);c.drawText("BACK",270,16,p);
            drawBody(c,90,true);drawBody(c,270,false);
            zones.clear();
            // Front muscle hotspots
            zone(c,"Shoulders",90,80,43,15); zone(c,"Chest",90,103,33,18); zone(c,"Biceps",48,128,10,25);zone(c,"Biceps",132,128,10,25);
            zone(c,"Forearms",40,174,9,24);zone(c,"Forearms",140,174,9,24);zone(c,"Abs",90,145,17,33);zone(c,"Quads",76,230,15,38);zone(c,"Quads",104,230,15,38);zone(c,"Calves",76,315,11,27);zone(c,"Calves",104,315,11,27);
            // Back hotspots
            zone(c,"Shoulders",270,80,43,15);zone(c,"Traps",270,91,22,13);zone(c,"Lats",252,130,16,29);zone(c,"Lats",288,130,16,29);
            zone(c,"Triceps",228,128,10,25);zone(c,"Triceps",312,128,10,25);zone(c,"Forearms",220,174,9,24);zone(c,"Forearms",320,174,9,24);
            zone(c,"Lower back",270,177,18,18);zone(c,"Glutes",254,208,16,14);zone(c,"Glutes",286,208,16,14);zone(c,"Hamstrings",254,256,15,37);zone(c,"Hamstrings",286,256,15,37);zone(c,"Calves",254,315,11,27);zone(c,"Calves",286,315,11,27);
            c.restore();
        }
        private void drawBody(android.graphics.Canvas c,float x,boolean front){
            p.setColor(silhouette);p.setStyle(Paint.Style.FILL);
            c.drawCircle(x,39,13,p); c.drawRoundRect(x-8,51,x+8,67,5,5,p);
            android.graphics.Path torso=new android.graphics.Path();torso.moveTo(x-28,69);torso.quadTo(x,61,x+28,69);torso.lineTo(x+22,170);torso.quadTo(x,183,x-22,170);torso.close();c.drawPath(torso,p);
            p.setStrokeWidth(13);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x-25,76,x-40,176,p);c.drawLine(x+25,76,x+40,176,p);
            p.setStrokeWidth(17);c.drawLine(x-12,174,x-14,315,p);c.drawLine(x+12,174,x+14,315,p);
            p.setStrokeWidth(11);c.drawLine(x-14,315,x-15,337,p);c.drawLine(x+14,315,x+15,337,p);
            p.setStrokeWidth(1);
        }
        private void zone(android.graphics.Canvas c,String name,float x,float y,float rx,float ry){
            float[] a=new float[]{x,y,rx,ry}; zones.computeIfAbsent(name,k->new ArrayList<>()).add(a);
            p.setColor(muscle);p.setStyle(Paint.Style.FILL);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);
            p.setColor(stroke);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.1f);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);p.setStyle(Paint.Style.FILL);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()!=android.view.MotionEvent.ACTION_UP)return true;
            float x=(e.getX()-offsetX)/scale,y=(e.getY()-offsetY)/scale;
            for(Map.Entry<String,ArrayList<float[]>> en:zones.entrySet())for(float[] a:en.getValue()){
                float dx=(x-a[0])/a[2],dy=(y-a[1])/a[3];if(dx*dx+dy*dy<=1){pick.onPick(en.getKey());return true;}
            }return true;
        }
    }
}

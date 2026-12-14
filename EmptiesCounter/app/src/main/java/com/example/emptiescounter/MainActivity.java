package com.example.emptiescounter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class MainActivity extends Activity {
    private static final int SPEECH_REQUEST = 42;
    private final String[] labels = {"Primo · 5 gallon", "Pure Life · 5 gallon", "Ozarka · 5 gallon", "Ozarka · 3 gallon", "Mountain Valley · 2.5 gallon", "Mountain Valley · 5 gallon"};
    private final String[] keys = {"primo5", "purelife5", "ozarka5", "ozarka3", "mv25", "mv5"};
    private SharedPreferences prefs;
    private final TextView[] countViews = new TextView[6];
    private final EditText[] quantityInputs = new EditText[6];
    private TextView totalView, dateView;
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("empties", MODE_PRIVATE);
        buildUi();
        rolloverIfNeeded();
        refresh();
    }

    private String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    private String prettyDate(String d) {
        try { return new SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(d)); }
        catch (Exception e) { return d; }
    }
    private int getCount(int i) { return prefs.getInt("current_" + keys[i], 0); }
    private int totalCurrent() { int n=0; for (int i=0;i<6;i++) n += getCount(i); return n; }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(18), dp(18), dp(18), dp(24));
        root.setBackgroundColor(0xFFF4F8F8); scroll.addView(root); setContentView(scroll);
        TextView title = text("💧  Empties Counter", 26, true, 0xFF075B63); root.addView(title);
        dateView = text("", 14, false, 0xFF536568); addGap(4); root.addView(dateView);
        LinearLayout totalCard = new LinearLayout(this); totalCard.setOrientation(LinearLayout.VERTICAL); totalCard.setGravity(Gravity.CENTER); totalCard.setPadding(dp(16),dp(14),dp(16),dp(14)); totalCard.setBackground(roundBg(0xFF075B63));
        TextView cap=text("TOTAL PICKED UP TODAY",13,true,0xFFD8F1F0); totalCard.addView(cap);
        totalView=text("0",42,true,0xFFFFFFFF); totalCard.addView(totalView); addGap(14); root.addView(totalCard);
        TextView section=text("Add quantities at each pickup",19,true,0xFF18383B); addGap(18); root.addView(section);
        for (int i=0;i<6;i++) {
            final int index=i;
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(14),dp(10),dp(14),dp(10)); card.setBackground(roundBg(0xFFFFFFFF));
            LinearLayout line=new LinearLayout(this); line.setGravity(Gravity.CENTER_VERTICAL);
            TextView name=text(labels[i],16,true,0xFF18383B); line.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            countViews[i]=text("0",22,true,0xFF087E8B); line.addView(countViews[i]); card.addView(line);
            LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL); actions.setPadding(0,dp(8),0,0);
            quantityInputs[i]=new EditText(this); quantityInputs[i].setSingleLine(true); quantityInputs[i].setInputType(2); quantityInputs[i].setHint("Qty"); quantityInputs[i].setTextSize(16); actions.addView(quantityInputs[i],new LinearLayout.LayoutParams(0,dp(48),1));
            Button add=button("Add",0xFF087E8B); actions.addView(add,new LinearLayout.LayoutParams(dp(92),dp(46))); add.setOnClickListener(v -> addTyped(index));
            Button minus=button("−1",0xFF607D80); LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(64),dp(46)); mp.leftMargin=dp(8); actions.addView(minus,mp); minus.setOnClickListener(v -> change(index,-1));
            card.addView(actions); LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.bottomMargin=dp(10); root.addView(card,cp);
        }
        Button mic=button("🎤  PUSH TO TALK",0xFF075B63); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(58)); bp.topMargin=dp(8); root.addView(mic,bp); mic.setOnClickListener(v -> startSpeech());
        TextView help=text("Say something like: “Add 5 Primo” or “Add 3 Ozarka three gallon.” Review the recognized entry before it is added.",13,false,0xFF536568); help.setPadding(dp(4),dp(8),dp(4),dp(8)); root.addView(help);
        Button history=button("View Daily History",0xFF3D666A); root.addView(history,new LinearLayout.LayoutParams(-1,dp(50))); history.setOnClickListener(v -> showHistory());
        Button reset=button("Reset All (save today's total)",0xFF9A4B37); LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(50)); rp.topMargin=dp(10); root.addView(reset,rp); reset.setOnClickListener(v -> confirmReset());
    }

    private void addTyped(int i) {
        String s=quantityInputs[i].getText().toString().trim();
        if (s.isEmpty()) { Toast.makeText(this,"Enter a quantity first",Toast.LENGTH_SHORT).show(); return; }
        try { int n=Integer.parseInt(s); if(n<=0 || n>10000) throw new NumberFormatException(); change(i,n); quantityInputs[i].setText(""); }
        catch(Exception e) { Toast.makeText(this,"Enter a whole number greater than zero",Toast.LENGTH_SHORT).show(); }
    }
    private void change(int i,int amount) {
        int next=Math.max(0,getCount(i)+amount); prefs.edit().putInt("current_"+keys[i],next).putString("current_date",today()).apply(); refresh();
    }
    private void refresh() {
        dateView.setText(prettyDate(today()));
        for(int i=0;i<6;i++) countViews[i].setText(String.valueOf(getCount(i)));
        totalView.setText(String.valueOf(totalCurrent()));
    }
    private void rolloverIfNeeded() {
        String saved=prefs.getString("current_date",today());
        if(!saved.equals(today())) archive(saved);
        prefs.edit().putString("current_date",today()).apply();
    }
    private void archive(String date) {
        int sum=0; for(int i=0;i<6;i++) sum+=prefs.getInt("current_"+keys[i],0);
        if(sum>0) prefs.edit().putInt("history_"+date,prefs.getInt("history_"+date,0)+sum).apply();
        SharedPreferences.Editor e=prefs.edit(); for(String k:keys)e.putInt("current_"+k,0); e.apply();
    }
    private void confirmReset() {
        new AlertDialog.Builder(this).setTitle("Reset today's count?").setMessage("Today's total will be saved in Daily History before the counters are cleared.")
            .setNegativeButton("Cancel",null).setPositiveButton("Save & Reset",(d,w)->{archive(today()); prefs.edit().putString("current_date",today()).apply(); refresh(); Toast.makeText(this,"Saved to Daily History",Toast.LENGTH_SHORT).show();}).show();
    }
    private void showHistory() {
        Map<String,?> all=prefs.getAll(); TreeMap<String,Integer> records=new TreeMap<>();
        for(String k:all.keySet()) if(k.startsWith("history_")) records.put(k.substring(8),prefs.getInt(k,0));
        StringBuilder b=new StringBuilder();
        if(records.isEmpty()) b.append("No completed days saved yet. Your totals are saved when you reset or when the date changes.");
        else for(String d:records.descendingKeySet()) b.append(prettyDate(d)).append("   —   ").append(records.get(d)).append(" empties\n");
        new AlertDialog.Builder(this).setTitle("Daily History").setMessage(b.toString()).setPositiveButton("Close",null).show();
    }
    private void startSpeech() {
        Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT,"Say a quantity and bottle type, for example: Add 5 Primo");
        try { startActivityForResult(intent,SPEECH_REQUEST); }
        catch(Exception e) { Toast.makeText(this,"Speech recognition isn't available on this phone. You can still enter quantities manually.",Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=SPEECH_REQUEST || resultCode!=RESULT_OK || data==null) return;
        ArrayList<String> results=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if(results==null || results.isEmpty()) return;
        String spoken=results.get(0).toLowerCase(Locale.US);
        int qty=findQuantity(spoken); int idx=matchType(spoken);
        if(qty<=0 || idx<0) { new AlertDialog.Builder(this).setTitle("Couldn't match that entry").setMessage("I heard: “"+results.get(0)+"”\nTry: “Add 5 Primo” or enter the quantity manually.").setPositiveButton("OK",null).show(); return; }
        final int fidx=idx, fqty=qty;
        new AlertDialog.Builder(this).setTitle("Confirm voice entry").setMessage("Add "+qty+" × "+labels[idx]+"?")
            .setNegativeButton("Cancel",null).setPositiveButton("Add",(d,w)->change(fidx,fqty)).show();
    }
    private int findQuantity(String s) {
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\b(\\d+)\\b").matcher(s);
        if(m.find()) try{return Integer.parseInt(m.group(1));}catch(Exception ignored){}
        String[] words={"zero","one","two","three","four","five","six","seven","eight","nine","ten","eleven","twelve","thirteen","fourteen","fifteen","sixteen","seventeen","eighteen","nineteen","twenty"};
        for(int i=words.length-1;i>=1;i--) if(s.matches(".*\\b"+words[i]+"\\b.*")) return i;
        return -1;
    }
    private int matchType(String s) {
        boolean three=s.contains("3 gallon")||s.contains("three gallon")||s.contains("three-gallon")||s.contains("3 gal");
        boolean twofive=s.contains("2.5")||s.contains("two point five")||s.contains("two five")||s.contains("two and a half");
        boolean five=s.contains("5 gallon")||s.contains("five gallon")||s.contains("five-gallon")||s.contains("5 gal")||s.contains("five gal");
        if(s.contains("primo")) return 0;
        if(s.contains("pure life")||s.contains("purel ife")) return 1;
        if(s.contains("ozarka")) return three?3:2;
        if(s.contains("mountain valley")||s.contains("mountainvalley")) return twofive?4:5;
        return -1;
    }
    private TextView text(String s,int size,boolean bold,int color) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); return t; }
    private Button button(String s,int color) { Button b=new Button(this); b.setText(s); b.setTextSize(14); b.setTextColor(0xFFFFFFFF); b.setAllCaps(false); b.setBackground(roundBg(color)); return b; }
    private android.graphics.drawable.GradientDrawable roundBg(int color) { android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(14)); return d; }
    private void addGap(int h) { View v=new View(this); root.addView(v,new LinearLayout.LayoutParams(1,dp(h))); }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density+0.5f); }
}

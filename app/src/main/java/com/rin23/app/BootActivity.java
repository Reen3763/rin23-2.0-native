package com.rin23.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Launcher entry. Kept deliberately small so a crash report from the previous run can still be
 * read even when MainActivity fails during its own startup.
 */
public final class BootActivity extends Activity {
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  setTheme(R.style.AppTheme);
  CrashLog.install(this);
  final String report=CrashLog.last(this);
  if(report==null){openMain();return;}
  // A report left over from a previous build must not hide the current launch: clear it.
  if(!report.contains("(" + AppVersion.CODE + ")")){
   CrashLog.clear(this);
   openMain();
   return;
  }
  final String shown=report.length()>20000?report.substring(0,20000)+"\n…":report;
  TextView body=new TextView(this);
  body.setText(shown);
  body.setTextSize(11);
  body.setTypeface(Typeface.MONOSPACE);
  body.setTextIsSelectable(true);
  body.setPadding(dp(16),dp(12),dp(16),dp(12));
  ScrollView scroller=new ScrollView(this);
  scroller.addView(body);
  new AlertDialog.Builder(this)
   .setTitle("แอปหยุดทำงานล่าสุด (เวอร์ชัน "+AppVersion.NAME+" • "+AppVersion.CODE+")")
   .setView(scroller)
   .setPositiveButton("คัดลอก",(d,w)->{
    ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Rin23 crash log",report));
    Toast.makeText(this,"คัดลอกแล้ว ส่งให้ผู้พัฒนาได้เลย",Toast.LENGTH_LONG).show();
    openMain();
   })
   .setNeutralButton("ลบ",(d,w)->{CrashLog.clear(this);openMain();})
   .setNegativeButton("เข้าหลัก",(d,w)->openMain())
   .setCancelable(false)
   .show();
 }
 private void openMain(){
  try{startActivity(new Intent(this,MainActivity.class));}catch(RuntimeException ignored){}
  finish();
 }
 private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
}

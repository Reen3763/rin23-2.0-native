package com.rin23.app;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Read-only debug screen, not a command shell. Export requires a user-selected destination. */
public final class DebugActivity extends ThemeActivity {
 private static final int SAVE_LOG=4201;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private TextView terminal;private ScrollView scroll;private long shown=-1;private String pendingExport;
 private final Runnable tick=new Runnable(){public void run(){refresh();handler.postDelayed(this,750);}};
 @Override public void onCreate(Bundle state){super.onCreate(state);
  if(state!=null)pendingExport=state.getString("pendingExport");
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),dp(8),dp(8),dp(8));
  Button back=action("‹", "ย้อนกลับ");back.setTextSize(28);back.setOnClickListener(v->finish());bar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
  TextView title=new TextView(this);title.setText("ดีบักเทอร์มินัล");title.setTextSize(20);title.setTextColor(TEXT);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);
  LinearLayout actions=new LinearLayout(this);actions.setPadding(dp(8),0,dp(8),dp(8));
  Button copy=action("คัดลอก","คัดลอกบันทึก");copy.setOnClickListener(v->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Rin23 diagnostic log",exportText()));Toast.makeText(this,"คัดลอกแล้ว",Toast.LENGTH_SHORT).show();});
  Button save=action("บันทึก","บันทึกไฟล์ข้อความ");save.setOnClickListener(v->save());
  Button clear=action("ล้าง","ล้างบันทึก");clear.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("ล้างบันทึกดีบัก?").setMessage("ล้างเฉพาะข้อความในหน้านี้ ไม่ลบข้อมูลแอป").setNegativeButton("ยกเลิก",null).setPositiveButton("ล้าง",(d,w)->{DebugLog.clear();refresh();}).show());
  for(Button button:new Button[]{copy,save,clear})actions.addView(button,new LinearLayout.LayoutParams(0,dp(48),1));root.addView(actions);
  TextView note=new TextView(this);note.setText("บันทึกเฉพาะรอบที่เปิดแอป • ไม่แสดงข้อมูลลับ");note.setTextColor(MUTED);note.setTextSize(12);note.setPadding(dp(14),0,dp(14),dp(10));root.addView(note);
  scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Color.BLACK);
  terminal=new TextView(this);terminal.setTypeface(Typeface.MONOSPACE);terminal.setTextColor(0xff8ad29b);terminal.setTextSize(13);terminal.setLineSpacing(dp(3),1);terminal.setTextIsSelectable(true);terminal.setPadding(dp(12),dp(14),dp(12),dp(14));scroll.addView(terminal);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);refresh();
 }
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private Button action(String label,String description){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(TEXT);b.setContentDescription(description);return b;}
 private void refresh(){long revision=DebugLog.revision();if(revision==shown)return;boolean follow=!scroll.canScrollVertically(1);String content=DebugLog.snapshot();terminal.setText(content.isEmpty()?"ยังไม่มีบันทึกในรอบนี้":content);shown=revision;if(follow)scroll.post(()->scroll.fullScroll(ScrollView.FOCUS_DOWN));}
 private String exportText(){return "Rin23 "+AppVersion.NAME+" diagnostic log\nAndroid API "+android.os.Build.VERSION.SDK_INT+"\n\n"+DebugLog.snapshot();}
 private void save(){pendingExport=exportText();Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"Rin23-debug.txt");try{startActivityForResult(intent,SAVE_LOG);}catch(android.content.ActivityNotFoundException e){pendingExport=null;Toast.makeText(this,"ไม่พบตัวจัดการไฟล์",Toast.LENGTH_LONG).show();}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=SAVE_LOG)return;String content=pendingExport;pendingExport=null;if(result!=RESULT_OK||data==null||data.getData()==null||content==null)return;final android.net.Uri destination=data.getData();new Thread(()->{boolean ok=false;try(OutputStream out=getContentResolver().openOutputStream(destination,"wt")){if(out!=null){out.write(content.getBytes(StandardCharsets.UTF_8));ok=true;}}catch(Exception ignored){ok=false;}final boolean saved=ok;runOnUiThread(()->Toast.makeText(this,saved?"บันทึก Log แล้ว":"บันทึก Log ไม่สำเร็จ",Toast.LENGTH_LONG).show());},"rin23-log-export").start();}
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("pendingExport",pendingExport);}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);handler.post(tick);}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
}

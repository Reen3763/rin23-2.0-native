package com.rin23.app;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/** Process-local, bounded diagnostic buffer. No raw engine output or user data. */
final class DebugLog {
 static final int LIMIT=300;
 enum Event { SERVICE_STARTED, SERVICE_STOPPED, START_REQUESTED, INTEGRITY_PASSED, INTEGRITY_REJECTED, DATABASE_STARTED, DATABASE_READY, SETTINGS_STARTED, LAUNCH_STARTED, ENGINE_STARTED, ENGINE_READY, START_TIMEOUT, ENGINE_EXITED, ENGINE_ERROR, STATE_CHANGED }
 enum Stage { INTEGRITY, DATABASE, SETTINGS, LAUNCH, STREAM, UNKNOWN }
 private static final ArrayDeque<String> lines=new ArrayDeque<>();
 private static final SimpleDateFormat clock=new SimpleDateFormat("HH:mm:ss",Locale.ROOT);
 private static long revision;
 static synchronized void event(Event event){append(event.name());}
 /** Fixed-code diagnostic line (no hosts, payloads or exception messages). */
 static synchronized void note(String text){append(text);}
 static synchronized void state(String value){
  switch(value){case "STARTING":case "SEARCH":case "RESULTS":case "DOWNLOADING":case "VARIANT":case "SAVING":case "ERROR":append("STATE_CHANGED "+value);break;default:append("STATE_CHANGED OTHER");}
 }
 static synchronized void failure(String stage,String code){
  Stage safe;try{safe=Stage.valueOf(stage.toUpperCase(Locale.ROOT));}catch(RuntimeException e){safe=Stage.UNKNOWN;}
  // Only existing public diagnostic codes; do not include exception messages or payloads.
  String reason="OTHER";
  if(code!=null&&(code.matches("DB_(DIRECTORY|CONNECT|READ|DECODE|VALIDATE|WRITE|HTTP_[1-5][0-9]{2})")||code.matches("IOException|FileNotFoundException|SecurityException|InterruptedException|IllegalStateException|IllegalArgumentException")))reason=code;
  append("ENGINE_ERROR "+safe.name()+" "+reason);
 }
 private static void append(String line){if(lines.size()>=LIMIT)lines.removeFirst();lines.addLast("["+clock.format(new Date())+"] "+line);revision++;}
 static synchronized String snapshot(){StringBuilder out=new StringBuilder();for(String line:lines)out.append(line).append('\n');return out.toString();}
 static synchronized long revision(){return revision;}
 static synchronized void clear(){lines.clear();revision++;}
 private DebugLog(){}
}

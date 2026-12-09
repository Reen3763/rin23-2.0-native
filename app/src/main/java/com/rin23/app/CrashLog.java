package com.rin23.app;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

/** Records the last uncaught exception so the next launch can show and copy it. */
final class CrashLog {
 private static final String FILE="last-crash.txt";

 static void install(Context context){
  final Context app=context.getApplicationContext();
  final Thread.UncaughtExceptionHandler previous=Thread.getDefaultUncaughtExceptionHandler();
  Thread.setDefaultUncaughtExceptionHandler((thread,error)->{
   try{
    StringWriter out=new StringWriter();
    out.write("thread="+thread.getName()+"\n");
    out.write("version="+AppVersion.NAME+" ("+AppVersion.CODE+")\n");
    out.write("android="+android.os.Build.VERSION.SDK_INT+"\n\n");
    error.printStackTrace(new PrintWriter(out));
    String text=out.toString();
    write(new File(app.getFilesDir(),FILE),text);
    File external=app.getExternalFilesDir(null);
    if(external!=null)write(new File(external,FILE),text);
   }catch(Throwable ignored){
   }
   if(previous!=null)previous.uncaughtException(thread,error);
   else{android.os.Process.killProcess(android.os.Process.myPid());System.exit(10);}
  });
 }

 private static void write(File file,String text){
  try(FileOutputStream stream=new FileOutputStream(file,false)){
   stream.write(text.getBytes(StandardCharsets.UTF_8));
  }catch(Throwable ignored){
  }
 }

 static String last(Context context){
  String text=read(new File(context.getFilesDir(),FILE));
  if(text!=null)return text;
  File external=context.getExternalFilesDir(null);
  return external==null?null:read(new File(external,FILE));
 }

 static void clear(Context context){
  new File(context.getFilesDir(),FILE).delete();
  File external=context.getExternalFilesDir(null);
  if(external!=null)new File(external,FILE).delete();
 }

 private static String read(File file){
  try{
   if(!file.isFile())return null;
   byte[] data=new byte[(int)Math.min(file.length(),65536)];
   try(java.io.FileInputStream in=new java.io.FileInputStream(file)){int read=0;while(read<data.length){int n=in.read(data,read,data.length-read);if(n<0)break;read+=n;}}
   return new String(data,StandardCharsets.UTF_8);
  }catch(Throwable ignored){
   return null;
  }
 }

 private CrashLog(){}
}

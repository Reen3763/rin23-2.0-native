package com.rin23.app;
public final class DebugLogTest {
 public static void main(String[] args){
  DebugLog.clear();long rev=DebugLog.revision();DebugLog.event(DebugLog.Event.SERVICE_STARTED);check(DebugLog.revision()>rev);check(DebugLog.snapshot().contains("SERVICE_STARTED"));
  DebugLog.failure("database","DB_VALIDATE");check(DebugLog.snapshot().contains("DATABASE DB_VALIDATE"));
  DebugLog.failure("secret-stage","private-data");check(!DebugLog.snapshot().contains("private-data")&&!DebugLog.snapshot().contains("secret-stage"));
  DebugLog.state("private-query");check(!DebugLog.snapshot().contains("private-query"));
  for(int i=0;i<350;i++)DebugLog.event(DebugLog.Event.ENGINE_READY);
  check(DebugLog.snapshot().split("\n").length==300);check(!DebugLog.snapshot().contains("SERVICE_STARTED"));
  DebugLog.clear();check(DebugLog.snapshot().isEmpty());System.out.println("DebugLogTest PASS");
 }
 private static void check(boolean ok){if(!ok)throw new AssertionError();}
}

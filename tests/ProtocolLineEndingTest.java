package com.rin23.app;
import java.util.*;
/** Synthetic, offline terminal fixtures; no network or native executable required. */
public final class ProtocolLineEndingTest implements Protocol.Listener {
 int ready, actions, selections, errors; int page,pages,total; String saved; List<Protocol.Item> rows;
 public void searchReady(){ready++;}
 public void results(List<Protocol.Item> items,int p,int ps,int t){actions++;rows=items;page=p;pages=ps;total=t;}
 public void selectItems(){selections++;}
 public void variants(List<String> labels){}
 public void saved(String name){saved=name;}
 public void failure(String message){errors++;}
 public void status(String message){}
 static void check(boolean yes,String label){if(!yes)throw new AssertionError(label);}
 static void fixture(String eol,int chunk){
  ProtocolLineEndingTest t=new ProtocolLineEndingTest();Protocol p=new Protocol(t);
  String input="› Search [Filter: Default]: "+eol+
   "Showing results 1-10 of 936 [Filter: Default] [Page 1/94]:"+eol+
   "\u001b[36m 1. Example furniture  (Example creator) [Addon] ✓\u001b[0m"+eol+
   " 2. Example world  (Example studio) [World] ✓"+eol+
   "› Action: "+eol+"› Download item(s) (e.g. 1,3): "+eol+
   "Downloading: Example furniture [Addon]"+eol+
   "  ✓ Example (addon).mcaddon saved to \"packs\""+eol+
   "› Search [Filter: Default]: ";
  for(int i=0;i<input.length();i+=chunk)p.feed(input.substring(i,Math.min(i+chunk,input.length())));
  check(t.ready==2&&t.actions==1&&t.selections==1,"prompts");
  check(t.page==1&&t.pages==94&&t.total==936,"header");
  check(t.rows.size()==2&&t.rows.get(0).title.equals("Example furniture"),"rows");
  check(t.rows.get(0).id.isEmpty(),"no fabricated ID");
  check("Example (addon).mcaddon".equals(t.saved),"saved event");
 }
 public static void main(String[] args){
  for(String eol:new String[]{"\n","\r\n"})for(int chunk:new int[]{1,2,7,2048})fixture(eol,chunk);
  ProtocolLineEndingTest t=new ProtocolLineEndingTest();Protocol p=new Protocol(t);
  p.feed("obsolete progress\r");p.feed("\u001b[2K  ✓ Example.mcpack saved to \"packs\"\r");p.feed("\n");
  check("Example.mcpack".equals(t.saved),"standalone CR redraw then CRLF");
  System.out.println("PASS: LF/CRLF fixtures (8 chunk cases), standalone CR redraw, missing ID not fabricated");
 }
}

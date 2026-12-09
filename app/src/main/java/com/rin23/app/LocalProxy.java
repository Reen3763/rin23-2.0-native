package com.rin23.app;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loopback CONNECT proxy that forces IPv4 egress for the native engine.
 * The engine does its own TLS/HTTP work, so the only way to repair a broken route is to hand it a
 * proxy it honours (HTTPS_PROXY / HTTP_PROXY / ALL_PROXY). Names are resolved here - DNS-over-HTTPS
 * first, then the system resolver - and IPv4 addresses are dialled before any other family, with a
 * retry per candidate. Payloads stay end-to-end TLS; only address choice changes.
 * Diagnostics never contain hosts, payloads, keys or exception messages.
 */
final class LocalProxy {
 private static final int CONNECT_TIMEOUT_MS=7000;
 private static final int HEAD_LIMIT=16384;
 private static final Pattern DOTTED=Pattern.compile("\"data\"\\s*:\\s*\"([0-9]{1,3}(?:\\.[0-9]{1,3}){3})\"");
 private static final String[] DOH={"https://dns.google/resolve?name=","https://cloudflare-dns.com/dns-query?name="};

 interface Sink { void line(String text); }

 private final ServerSocket server;
 private final Sink sink;
 private final ExecutorService pool=Executors.newCachedThreadPool(r->{Thread t=new Thread(r,"rin23-proxy");t.setDaemon(true);return t;});
 private final Thread acceptor;
 private volatile boolean running=true;
 private int connects,dialFails,dohHits,dohMisses;

 static volatile LocalProxy active;
 static java.net.Proxy proxy(){LocalProxy current=active;return current==null?java.net.Proxy.NO_PROXY:new java.net.Proxy(java.net.Proxy.Type.HTTP,new InetSocketAddress("127.0.0.1",current.port()));}
 private LocalProxy(ServerSocket server,Sink sink){this.server=server;this.sink=sink;this.acceptor=new Thread(this::accept,"rin23-proxy-accept");this.acceptor.setDaemon(true);}

 static LocalProxy start(Sink sink)throws IOException{
  ServerSocket s=new ServerSocket(0,16,InetAddress.getByName("127.0.0.1"));
  LocalProxy proxy=new LocalProxy(s,sink);
  proxy.acceptor.start();
  active=proxy;
  return proxy;
 }

 int port(){return server.getLocalPort();}

 synchronized void stats(StringBuilder out){out.append("connects=").append(connects).append(" dial_fail=").append(dialFails).append(" doh=").append(dohHits).append('/').append(dohHits+dohMisses);}

 void stop(){
  running=false;
  if(active==this)active=null;
  try{server.close();}catch(IOException ignored){}
  pool.shutdownNow();
 }

 private void accept(){
  while(running){
   try{
    final Socket client=server.accept();
    pool.execute(()->serve(client));
   }catch(IOException e){
    if(running&&sink!=null)sink.line("PROXY_ACCEPT_CLOSED");
    return;
   }
  }
 }

 private void serve(Socket client){
  Socket upstream=null;
  try{
   client.setSoTimeout(CONNECT_TIMEOUT_MS);
   String head=readHead(client.getInputStream());
   if(head==null)return;
   String[] lines=head.split("\r\n");
   if(lines.length==0)return;
   String[] parts=lines[0].split(" ");
   if(parts.length<3)return;
   String method=parts[0];
   String target=parts[1];
   String host;int hostPort;
   boolean connect="CONNECT".equalsIgnoreCase(method);
   String forwardRequest=null;
   if(connect){
    String[] hp=splitHostPort(target,443);
    host=hp[0];hostPort=Integer.parseInt(hp[1]);
   }else{
    URI uri;
    try{uri=URI.create(target);}catch(RuntimeException e){reply(client,400);return;}
    if(!"http".equalsIgnoreCase(uri.getScheme())){reply(client,405);return;}
    host=uri.getHost();
    hostPort=uri.getPort()>0?uri.getPort():80;
    if(host==null){reply(client,400);return;}
    StringBuilder fwd=new StringBuilder(method).append(' ')
      .append(uri.getRawPath()==null||uri.getRawPath().isEmpty()?"/":uri.getRawPath());
    if(uri.getRawQuery()!=null)fwd.append('?').append(uri.getRawQuery());
    fwd.append(' ').append(parts[2]).append("\r\n");
    for(int i=1;i<lines.length;i++){
     String line=lines[i];
     if(line.isEmpty())continue;
     String lower=line.toLowerCase(Locale.ROOT);
     if(lower.startsWith("proxy-connection:")||lower.startsWith("proxy-authorization:"))continue;
     fwd.append(line).append("\r\n");
    }
    fwd.append("\r\n");
    forwardRequest=fwd.toString();
   }
   upstream=dial(host,hostPort);
   if(upstream==null){reply(client,502);return;}
   synchronized(this){connects++;}
   if(connect){
    OutputStream out=client.getOutputStream();
    out.write("HTTP/1.1 200 Connection Established\r\nProxy-Agent: Rin23\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
    out.flush();
   }else{
    OutputStream out=upstream.getOutputStream();
    out.write(forwardRequest.getBytes(StandardCharsets.UTF_8));
    out.flush();
   }
   client.setSoTimeout(0);
   upstream.setSoTimeout(0);
   final Socket clientFinal=client;
   final Socket upstreamFinal=upstream;
   Thread push=new Thread(()->pump(upstreamFinal,clientFinal),"rin23-proxy-up");
   push.setDaemon(true);
   push.start();
   pump(clientFinal,upstreamFinal);
   try{push.join(2000);}catch(InterruptedException ignored){Thread.currentThread().interrupt();}
  }catch(IOException ignored){
  }catch(RuntimeException ignored){
  }finally{
   closeQuietly(client);
   closeQuietly(upstream);
  }
 }

 private static void pump(Socket from,Socket to){
  try{
   InputStream in=from.getInputStream();
   OutputStream out=to.getOutputStream();
   byte[] buffer=new byte[16384];
   int n;
   while((n=in.read(buffer))!=-1){out.write(buffer,0,n);out.flush();}
  }catch(IOException ignored){
  }finally{
   closeQuietly(to);
  }
 }

 /** Resolves, then dials IPv4 candidates first and every remaining candidate after them. */
 private Socket dial(String host,int port){
  List<String> candidates=new ArrayList<>();
  List<String> doh=lookupDoh(host);
  if(!doh.isEmpty()){synchronized(this){dohHits++;}candidates.addAll(doh);}else{synchronized(this){dohMisses++;}}
  candidates.addAll(lookupSystem(host));
  Set<String> ordered=new LinkedHashSet<>(candidates);
  for(String address:ordered){
   Socket socket=null;
   try{
    socket=new Socket();
    socket.connect(new InetSocketAddress(address,port),CONNECT_TIMEOUT_MS);
    return socket;
   }catch(IOException e){
    closeQuietly(socket);
   }
  }
  synchronized(this){dialFails++;}
  if(sink!=null)sink.line("PROXY_DIAL_FAIL");
  return null;
 }

 /** A-record lookup over DNS-over-HTTPS: still works when local DNS or the IPv6 route is unusable. */
 private List<String> lookupDoh(String host){
  List<String> found=new ArrayList<>();
  for(String base:DOH){
   HttpURLConnection c=null;
   try{
    URL url=new URL(base+URLEncoder.encode(host,"UTF-8")+"&type=A");
    c=(HttpURLConnection)url.openConnection(java.net.Proxy.NO_PROXY);
    c.setConnectTimeout(5000);c.setReadTimeout(5000);c.setUseCaches(false);
    c.setRequestProperty("accept","application/dns-json");
    if(c.getResponseCode()!=200)continue;
    String body;
    try(InputStream in=c.getInputStream()){
     ByteArrayOutputStream out=new ByteArrayOutputStream();
     byte[] b=new byte[4096];int n;int total=0;
     while((n=in.read(b))!=-1){total+=n;if(total>65536)break;out.write(b,0,n);}
     body=new String(out.toByteArray(),StandardCharsets.UTF_8);
    }
    Matcher m=DOTTED.matcher(body);
    while(m.find()){String ip=m.group(1);if(!found.contains(ip))found.add(ip);}
    if(!found.isEmpty())return found;
   }catch(IOException ignored){
   }catch(RuntimeException ignored){
   }finally{
    if(c!=null)c.disconnect();
   }
  }
  return found;
 }

 private static List<String> lookupSystem(String host){
  List<String> v4=new ArrayList<>(),v6=new ArrayList<>();
  try{
   for(InetAddress address:InetAddress.getAllByName(host)){
    String text=address.getHostAddress();
    if(address instanceof Inet4Address){if(!v4.contains(text))v4.add(text);}
    else if(!v6.contains(text))v6.add(text);
   }
  }catch(IOException ignored){
  }
  v4.addAll(v6);
  return v4;
 }

 private static String readHead(InputStream in)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  int state=0;
  while(true){
   int c=in.read();
   if(c==-1)return out.size()==0?null:new String(out.toByteArray(),StandardCharsets.UTF_8);
   out.write(c);
   if(out.size()>HEAD_LIMIT)throw new IOException("head too large");
   if(c=='\n')state=state==0?1:(state==1?2:0);
   else if(c=='\r'){if(state==2)return new String(out.toByteArray(),StandardCharsets.UTF_8);}
   else state=0;
   if(state==2)return new String(out.toByteArray(),StandardCharsets.UTF_8);
  }
 }

 private static String[] splitHostPort(String value,int fallback){
  int colon=value.lastIndexOf(':');
  if(colon<0)return new String[]{value,String.valueOf(fallback)};
  String host=value.substring(0,colon);
  int port=fallback;
  try{port=Integer.parseInt(value.substring(colon+1));}catch(NumberFormatException ignored){}
  if(host.startsWith("[")&&host.endsWith("]"))host=host.substring(1,host.length()-1);
  return new String[]{host,String.valueOf(port)};
 }

 private static void reply(Socket client,int code){
  try{
   OutputStream out=client.getOutputStream();
   out.write(("HTTP/1.1 "+code+" Bad Gateway\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
   out.flush();
  }catch(IOException ignored){
  }
 }

 private static void closeQuietly(Socket socket){
  if(socket==null)return;
  try{socket.close();}catch(IOException ignored){}
 }
}

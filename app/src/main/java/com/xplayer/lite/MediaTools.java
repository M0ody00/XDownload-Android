package com.xplayer.lite;
import java.io.*;
import java.security.*;
import java.util.*;
import java.util.regex.*;
final class MediaTools {
 static String sha256(InputStream input)throws Exception{MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] bytes=new byte[65536];int n;while((n=input.read(bytes))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();md.update(bytes,0,n);}StringBuilder result=new StringBuilder(64);for(byte b:md.digest())result.append(String.format(Locale.ROOT,"%02x",b&255));return result.toString();}
 static String readText(InputStream input,int limit)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] bytes=new byte[4096];int n;while((n=input.read(bytes))!=-1){if(out.size()+n>limit)throw new IOException("Text exceeds limit");out.write(bytes,0,n);}byte[] data=out.toByteArray();if(data.length>=2&&(data[0]&255)==255&&(data[1]&255)==254)return new String(data,2,data.length-2,java.nio.charset.StandardCharsets.UTF_16LE);if(data.length>=2&&(data[0]&255)==254&&(data[1]&255)==255)return new String(data,2,data.length-2,java.nio.charset.StandardCharsets.UTF_16BE);return new String(data,java.nio.charset.StandardCharsets.UTF_8).replaceFirst("^\\uFEFF","");}
 static final class Cue{final long start,end;final String text;Cue(long a,long b,String s){start=a;end=b;text=s;}}
 private static final Pattern TIMING=Pattern.compile("(?m)^(\\d{1,3}:\\d{2}:\\d{2}[,.]\\d{3})\\s*-->\\s*(\\d{1,3}:\\d{2}:\\d{2}[,.]\\d{3})[^\\n]*$");
 private static long milliseconds(String s){String[] a=s.split("[:,.]");return Long.parseLong(a[0])*3600000L+Long.parseLong(a[1])*60000L+Long.parseLong(a[2])*1000L+Long.parseLong(a[3]);}
 static List<Cue> parseSrt(String s){ArrayList<Cue> result=new ArrayList<>();for(String block:s.replace("\r\n","\n").replace('\r','\n').split("\\n[ \\t]*\\n+")){Matcher m=TIMING.matcher(block);if(!m.find())continue;long start=milliseconds(m.group(1)),end=milliseconds(m.group(2));String text=block.substring(m.end()).trim();if(end>start&&!text.isEmpty())result.add(new Cue(start,end,text));}return result;}
 private static String time(long t){return String.format(Locale.ROOT,"%02d:%02d:%02d,%03d",t/3600000,t/60000%60,t/1000%60,t%1000);}
 static String shiftSrt(List<Cue> cues,long delta){StringBuilder out=new StringBuilder();int n=0;for(Cue c:cues){long a=Math.max(0,c.start+delta),b=c.end+delta;if(b<=a)continue;out.append(++n).append('\n').append(time(a)).append(" --> ").append(time(b)).append('\n').append(c.text).append("\n\n");}return out.toString();}
}

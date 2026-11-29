package com.xplayer.lite;
import java.util.*;
import java.util.regex.*;
final class LyricsTimeline {
 private final ArrayList<Long> times=new ArrayList<>();private final ArrayList<String> lines=new ArrayList<>();
 private static final Pattern STAMP=Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?\\]");
 static LyricsTimeline parse(String text){LyricsTimeline result=new LyricsTimeline();TreeMap<Long,String> sorted=new TreeMap<>();long offset=0;Matcher off=Pattern.compile("(?im)^\\[offset:([+-]?\\d{1,6})\\]").matcher(text);if(off.find())try{offset=Long.parseLong(off.group(1));}catch(NumberFormatException ignored){}for(String row:text.split("\\r?\\n")){Matcher m=STAMP.matcher(row);ArrayList<Long> stamps=new ArrayList<>();int end=0;while(m.find()){String fraction=m.group(3);long ms=fraction==null?0:Long.parseLong((fraction+"000").substring(0,3));stamps.add(Math.max(0,Long.parseLong(m.group(1))*60000+Long.parseLong(m.group(2))*1000+ms+offset));end=m.end();}String lyric=row.substring(end).trim();for(long stamp:stamps)if(!lyric.isEmpty())sorted.put(stamp,lyric);}for(Map.Entry<Long,String> entry:sorted.entrySet()){result.times.add(entry.getKey());result.lines.add(entry.getValue());}return result;}
 int size(){return times.size();}
 int indexAt(long position){int i=Collections.binarySearch(times,position);return i>=0?i:-i-2;}
 String context(int i){if(i<0)return lines.isEmpty()?"":lines.get(0);if(i>=lines.size())return "";return (i>0?lines.get(i-1)+"\n\n":"")+"▶ "+lines.get(i)+(i+1<lines.size()?"\n\n"+lines.get(i+1):"");}
}

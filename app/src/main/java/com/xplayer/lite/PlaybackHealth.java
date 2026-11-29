package com.xplayer.lite;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import java.util.ArrayList;
final class PlaybackHealth {
 static synchronized void record(Context c,String engine,String error){ArrayList<String> events=ProPrefs.list(c,"playback_diagnostics");events.add(0,android.text.format.DateFormat.format("yyyy-MM-dd HH:mm:ss",System.currentTimeMillis())+" | "+engine+" | "+error);while(events.size()>30)events.remove(events.size()-1);ProPrefs.save(c,"playback_diagnostics",events);}
 static void show(Activity a){ArrayList<String> events=ProPrefs.list(a,"playback_diagnostics");String info="Android "+android.os.Build.VERSION.RELEASE+"\n"+android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL+"\n"+NowPlaying.notificationStatus(a)+"\n\n"+(events.isEmpty()?ProPrefs.label(a,"لا توجد أخطاء مسجلة","No recorded playback errors"):android.text.TextUtils.join("\n",events));new AlertDialog.Builder(a).setTitle(ProPrefs.label(a,"تشخيص التشغيل","Playback diagnostics")).setMessage(info).setNeutralButton(ProPrefs.label(a,"مسح السجل","Clear log"),(d,w)->ProPrefs.save(a,"playback_diagnostics",new ArrayList<String>())).setPositiveButton("OK",null).show();}
}

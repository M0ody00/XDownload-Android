package com.xplayer.lite;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.media3.common.C;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.BaseAudioProcessor;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
/** PCM16 gain and stereo balance. Linked per-frame peak protection, not a look-ahead limiter. */
@androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
final class SoundProcessor extends BaseAudioProcessor {
 private final SharedPreferences prefs;private int channels;
 SoundProcessor(Context context){prefs=ProPrefs.get(context.getApplicationContext());}
 @Override protected AudioFormat onConfigure(AudioFormat format){return format.encoding==C.ENCODING_PCM_16BIT?format:AudioFormat.NOT_SET;}
 @Override public void queueInput(ByteBuffer input){int count=inputAudioFormat.channelCount;if(count<1||input.remaining()==0)return;if(channels!=count)channels=count;int balance=Math.max(0,Math.min(8,prefs.getInt("stereo_balance",4)));int gainIndex=Math.max(0,Math.min(6,prefs.getInt("pcm_preamp",4)));boolean protect=prefs.getBoolean("pcm_peak_guard",false);int amplification=prefs.getBoolean("volume_boost",true)?Math.max(100,Math.min(200,prefs.getInt("amplification",100))):100;double gain=combinedGain(gainIndex,amplification);int length=input.remaining()-input.remaining()%(channels*2);if(length==0)return;ByteBuffer out=replaceOutputBuffer(length).order(ByteOrder.nativeOrder());input.order(ByteOrder.nativeOrder());if(balance==4&&gainIndex==4&&amplification==100&&!protect){int end=input.limit();input.limit(input.position()+length);out.put(input);input.limit(end);}else{int[] frame=new int[channels];for(int consumed=0;consumed<length;consumed+=channels*2){for(int c=0;c<channels;c++)frame[c]=input.getShort();process(frame,gain,balance,protect);for(int value:frame)out.putShort((short)value);}}out.flip();}
 static double combinedGain(int gainIndex,int amplification){return Math.pow(10,(gainIndex-4)*3/20.0)*Math.max(100,Math.min(200,amplification))/100.0;}
 static void process(int[] frame,double gain,int balance,boolean guard){double left=frame.length==2&&balance>4?1-(balance-4)/4.0:1;double right=frame.length==2&&balance<4?balance/4.0:1;double peak=0;for(int i=0;i<frame.length;i++){double channel=i==0?left:i==1?right:1;peak=Math.max(peak,Math.abs(frame[i]*gain*channel));}double factor=guard&&peak>30000?30000/peak:1;for(int i=0;i<frame.length;i++){double channel=i==0?left:i==1?right:1;frame[i]=(int)Math.max(-32768,Math.min(32767,Math.round(frame[i]*gain*channel*factor)));}}
}

package com.xplayer.lite;
import android.content.Context;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.DefaultAudioSink;
import androidx.media3.common.audio.AudioProcessor;
@androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
final class SoundRenderers extends DefaultRenderersFactory {
 SoundRenderers(Context context){super(context);}
 @Override protected AudioSink buildAudioSink(Context context,boolean floatOutput,boolean platformSpeed){return new DefaultAudioSink.Builder(context).setEnableFloatOutput(floatOutput).setEnableAudioTrackPlaybackParams(platformSpeed).setAudioProcessors(new AudioProcessor[]{new SoundProcessor(context)}).build();}
}

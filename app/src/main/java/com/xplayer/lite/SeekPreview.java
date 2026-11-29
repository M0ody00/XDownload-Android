package com.xplayer.lite;
import android.app.Activity;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.util.concurrent.*;
final class SeekPreview {
 private final Activity activity; private final ImageView image; private final ExecutorService worker=Executors.newSingleThreadExecutor(); private Future<?> pending; private int generation; private boolean closed;
 SeekPreview(Activity a,FrameLayout parent){activity=a;image=new ImageView(a);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setBackground(Ui.shape(a,0xdd17191c,8));image.setVisibility(View.GONE);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Ui.dp(a,160),Ui.dp(a,90),Gravity.TOP|Gravity.CENTER_HORIZONTAL);lp.topMargin=Ui.dp(a,58);parent.addView(image,lp);}
 void request(Uri uri,long ms){if(closed)return;if(pending!=null&&!pending.isDone())return;final int id=++generation;pending=worker.submit(()->{Bitmap frame=null;MediaMetadataRetriever r=new MediaMetadataRetriever();try{r.setDataSource(activity.getApplicationContext(),uri);if(Build.VERSION.SDK_INT>=27)frame=r.getScaledFrameAtTime(ms*1000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC,320,180);else{Bitmap raw=r.getFrameAtTime(ms*1000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);if(raw!=null){frame=Bitmap.createScaledBitmap(raw,320,180,true);if(frame!=raw)raw.recycle();}}}catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}final Bitmap result=frame;activity.runOnUiThread(()->{if(result==null)return;if(closed||id!=generation||activity.isFinishing()){result.recycle();return;}image.setImageBitmap(result);image.setVisibility(View.VISIBLE);});});}
 void hide(){generation++;image.setImageDrawable(null);image.setVisibility(View.GONE);}
 void close(){closed=true;hide();if(pending!=null)pending.cancel(true);worker.shutdownNow();}
}

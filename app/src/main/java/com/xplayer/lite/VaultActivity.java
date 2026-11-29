package com.xplayer.lite;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.WindowManager;
import android.widget.*;
import java.io.*;
import java.util.concurrent.*;
public final class VaultActivity extends Activity {
 private final ExecutorService worker=Executors.newSingleThreadExecutor();private VaultStore vault;private LinearLayout root;private boolean unlocked=false,busy=false,dead=false,external=false;private File selected;
 private String tr(String ar,String en){return ProPrefs.label(this,ar,en);}
 @Override protected void onCreate(Bundle state){super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(Ui.dp(this,16),Ui.dp(this,16),Ui.dp(this,16),Ui.dp(this,16));root.setBackgroundColor(Ui.BLACK);scroll.addView(root);setContentView(scroll);try{vault=new VaultStore(this);render();authenticate();}catch(IOException e){toast(e.getMessage());finish();}}
 private void launch(Intent i,int request){try{external=true;startActivityForResult(i,request);}catch(RuntimeException ex){external=false;toast(tr("تعذر فتح النافذة","Cannot open system picker"));}}
 private void authenticate(){KeyguardManager manager=(KeyguardManager)getSystemService(KEYGUARD_SERVICE);if(manager==null||!manager.isDeviceSecure()){toast(tr("فعّل قفل شاشة الهاتف أولًا","Set a secure device screen lock first"));return;}Intent intent=manager.createConfirmDeviceCredentialIntent("X Player Vault",tr("افتح الخزنة بتأكيد قفل الجهاز","Confirm device credential to unlock"));if(intent!=null)launch(intent,1);}
 private void button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setEnabled(!busy);b.setOnClickListener(v->action.run());root.addView(b);}
 private void render(){root.removeAllViews();root.addView(Ui.text(this,tr("خزنة مشفرة","Encrypted vault"),22,Ui.WHITE));root.addView(Ui.text(this,tr("نسخ مشفرة محليًا. لا تحذف الأصل. فقدان مفتاح الجهاز قد يجعل الخزنة غير قابلة للاستعادة.","Encrypted local copies. Originals are not deleted. Loss of device key may make vault unrecoverable."),14,Ui.MUTED));if(!unlocked){button(tr("فتح الخزنة","Unlock"),this::authenticate);return;}button(tr("استيراد نسخة مشفرة","Import encrypted copy"),()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),2));button(tr("قفل","Lock"),()->{unlocked=false;render();});for(File file:vault.files())button(tr("تصدير نسخة","Export copy")+" • "+android.text.format.DateFormat.format("yyyy-MM-dd HH:mm",file.lastModified()),()->runJob(()->{String name=vault.read(file,null,true);runOnUiThread(()->{if(dead||!unlocked)return;selected=file;String safeName=name.replace('/','_').replace('\\','_');launch(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/octet-stream").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,safeName),3);});}));}
 private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
 private interface Job{void run()throws Exception;}
 private void runJob(Job job){if(busy||!unlocked)return;busy=true;render();worker.execute(()->{String error=null;try{job.run();}catch(Exception ex){error=ex.getClass().getSimpleName();}final String message=error;runOnUiThread(()->{if(dead)return;busy=false;if(message!=null){unlocked=false;toast(tr("تعذر إكمال العملية، أعد فتح الخزنة: ","Operation failed; unlock again: ")+message);}render();});});}
 private String name(Uri uri){try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst()&&c.getString(0)!=null)return c.getString(0);}catch(RuntimeException ignored){}return "media";}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);external=false;if(request==1){unlocked=result==RESULT_OK;render();return;}if(result!=RESULT_OK||data==null||data.getData()==null||!unlocked)return;Uri uri=data.getData();if(request==2)runJob(()->{try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new IOException("Read failed");vault.importCopy(in,name(uri));}runOnUiThread(()->{if(!dead)toast(tr("تم الاستيراد","Imported"));});});else if(request==3&&selected!=null){File file=selected;selected=null;runJob(()->{vault.read(file,null,false);try(OutputStream out=getContentResolver().openOutputStream(uri,"w")){if(out==null)throw new IOException("Write failed");vault.read(file,out,false);}runOnUiThread(()->{if(!dead)toast(tr("تم التصدير","Exported"));});});}}
 @Override protected void onStop(){if(!external){unlocked=false;render();}super.onStop();}
 @Override protected void onDestroy(){dead=true;worker.shutdownNow();super.onDestroy();}
}

package com.xplayer.lite;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.os.Build;
import java.io.*;
import java.security.*;
import javax.crypto.*;
final class VaultStore {
 private static final String ALIAS="xplayer_vault_v1";private final File directory;
 VaultStore(Context c)throws IOException{directory=new File(c.getFilesDir(),"encrypted_vault");if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Vault unavailable");}
 File[] files(){File[] entries=directory.listFiles((dir,name)->name.endsWith(".xv"));return entries==null?new File[0]:entries;}
 private SecretKey key(boolean create)throws Exception{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);if(!ks.containsAlias(ALIAS)){if(!create||files().length>0)throw new GeneralSecurityException("Vault key unavailable");KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");KeyGenParameterSpec.Builder builder=new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setUserAuthenticationRequired(true);if(Build.VERSION.SDK_INT>=30)builder.setUserAuthenticationParameters(300,KeyProperties.AUTH_DEVICE_CREDENTIAL|KeyProperties.AUTH_BIOMETRIC_STRONG);else builder.setUserAuthenticationValidityDurationSeconds(300);gen.init(builder.build());gen.generateKey();}return (SecretKey)ks.getKey(ALIAS,null);}
 File importCopy(InputStream source,String label)throws Exception{SecretKey key=key(true);String name=java.util.UUID.randomUUID().toString();File tmp=new File(directory,name+".part"),dest=new File(directory,name+".xv");boolean success=false;try{try(FileOutputStream file=new FileOutputStream(tmp)){VaultCodec.encrypt(source,file,key,label);file.getFD().sync();}if(!tmp.renameTo(dest))throw new IOException("Cannot finish vault import");success=true;return dest;}finally{if(!success)tmp.delete();}}
 String read(File file,OutputStream output,boolean onlyName)throws Exception{try(InputStream in=new FileInputStream(file)){return VaultCodec.decrypt(in,output,key(false),onlyName);}}
}

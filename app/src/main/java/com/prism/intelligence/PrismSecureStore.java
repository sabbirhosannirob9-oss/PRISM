package com.prism.intelligence;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.ByteBuffer;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** AES-GCM encrypted session storage backed by Android Keystore. */
public final class PrismSecureStore {
    private static final String STORE="prism_secure_v1";
    private static final String ALIAS="prism_session_aes_v1";
    private PrismSecureStore(){}

    private static SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        java.security.Key existing=ks.getKey(ALIAS,null);
        if(existing instanceof SecretKey)return (SecretKey)existing;
        KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build());
        return generator.generateKey();
    }

    public static void put(Context context,String name,String value) {
        try {
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE,key());
            byte[] iv=cipher.getIV(), encrypted=cipher.doFinal(value.getBytes("UTF-8"));
            ByteBuffer data=ByteBuffer.allocate(iv.length+encrypted.length);
            data.put(iv);data.put(encrypted);
            prefs(context).edit().putString(name,Base64.encodeToString(data.array(),Base64.NO_WRAP)).apply();
        } catch(Exception e) { remove(context,name); }
    }

    public static String get(Context context,String name) {
        String stored=prefs(context).getString(name,"");
        if(stored==null||stored.isEmpty())return "";
        try {
            byte[] data=Base64.decode(stored,Base64.NO_WRAP);
            if(data.length<29)throw new IllegalStateException("Invalid encrypted session");
            byte[] iv=new byte[12], encrypted=new byte[data.length-12];
            System.arraycopy(data,0,iv,0,12);System.arraycopy(data,12,encrypted,0,encrypted.length);
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,iv));
            return new String(cipher.doFinal(encrypted),"UTF-8");
        } catch(Exception e) { remove(context,name);return ""; }
    }

    public static void remove(Context context,String name){prefs(context).edit().remove(name).apply();}

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
        try {
            KeyStore ks=KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if(ks.containsAlias(ALIAS)) ks.deleteEntry(ALIAS);
        } catch(Exception ignored) {}
    }

    private static SharedPreferences prefs(Context c){return c.getApplicationContext().getSharedPreferences(STORE,Context.MODE_PRIVATE);}
}

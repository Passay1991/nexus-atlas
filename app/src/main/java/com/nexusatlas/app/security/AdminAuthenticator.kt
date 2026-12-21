package com.nexusatlas.app.security
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
/** Device-local PIN gate. Not a replacement for server identity or a secure backend. */
class AdminAuthenticator(context:Context){
 private val prefs=context.getSharedPreferences("nexus_admin_auth",Context.MODE_PRIVATE)
 private val random=SecureRandom()
 fun isConfigured()=prefs.contains("verifier")
 fun setup(pin:CharArray):Boolean{
  if(pin.size<8||!pin.all(Char::isDigit)||isConfigured())return false
  val salt=ByteArray(16).also(random::nextBytes);val verifier=derive(pin,salt);val payload=salt+verifier
  val encrypted=encrypt(payload)?:return false
  prefs.edit().putString("verifier",Base64.encodeToString(encrypted,Base64.NO_WRAP)).apply()
  payload.fill(0);verifier.fill(0);return true
 }
 fun verify(pin:CharArray):Boolean{
  val encoded=prefs.getString("verifier",null)?:return false
  val encrypted=runCatching{Base64.decode(encoded,Base64.NO_WRAP)}.getOrNull()?:return false
  val payload=decrypt(encrypted)?:return false
  if(payload.size!=48){payload.fill(0);return false}
  val salt=payload.copyOfRange(0,16);val expected=payload.copyOfRange(16,48);val actual=derive(pin,salt)
  val matches=java.security.MessageDigest.isEqual(expected,actual)
  payload.fill(0);expected.fill(0);actual.fill(0);return matches
 }
 private fun derive(pin:CharArray,salt:ByteArray):ByteArray{
  val spec=PBEKeySpec(pin,salt,210_000,256)
  return try{SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded}finally{spec.clearPassword()}
 }
 private fun key():SecretKey{
  val store=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
  (store.getKey(KEY_ALIAS,null) as? SecretKey)?.let{return it}
  val generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore")
  generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).build())
  return generator.generateKey()
 }
 private fun encrypt(data:ByteArray):ByteArray?=runCatching{val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());c.iv+c.doFinal(data)}.getOrNull()
 private fun decrypt(data:ByteArray):ByteArray?=runCatching{require(data.size>12);val iv=data.copyOfRange(0,12);val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,iv));cipher.doFinal(data.copyOfRange(12,data.size))}.getOrNull()
 companion object{private const val KEY_ALIAS="nexus_atlas_admin_pin_v1"}
}

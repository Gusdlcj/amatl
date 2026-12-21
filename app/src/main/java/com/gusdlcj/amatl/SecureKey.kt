package com.gusdlcj.amatl

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SecureKey {
    private const val ALIAS = "amatl_ai_key"
    private fun sp(c: Context) = c.getSharedPreferences("amatl_ai", Context.MODE_PRIVATE)

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        g.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build()
        )
        return g.generateKey()
    }

    private fun enc(s: String): String {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key())
        val out = c.doFinal(s.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(c.iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(out, Base64.NO_WRAP)
    }

    private fun dec(s: String): String = try {
        val p = s.split(":")
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, Base64.decode(p[0], Base64.NO_WRAP)))
        String(c.doFinal(Base64.decode(p[1], Base64.NO_WRAP)), Charsets.UTF_8)
    } catch (e: Exception) { "" }

    fun get(c: Context, id: String): String {
        val e = sp(c).getString("ek_" + id, "") ?: ""
        if (e.isNotEmpty()) return dec(e)
        val old = sp(c).getString("key_" + id, "") ?: ""
        if (old.isNotEmpty()) {
            set(c, id, old)
            return old
        }
        return ""
    }

    fun set(c: Context, id: String, k: String): Boolean {
        val t = k.trim()
        val ed = sp(c).edit()
        if (t.isEmpty()) {
            ed.remove("ek_" + id).remove("key_" + id).apply()
            return true
        }
        val e: String? = try { enc(t) } catch (x: Exception) { null }
        if (e == null) return false
        ed.putString("ek_" + id, e).remove("key_" + id).apply()
        return true
    }

    fun purgeOthers(c: Context, keep: Set<String>) {
        val ed = sp(c).edit()
        for (k in sp(c).all.keys) {
            val id = when {
                k.startsWith("ek_") -> k.removePrefix("ek_")
                k.startsWith("key_") -> k.removePrefix("key_")
                else -> null
            }
            if (id != null && id !in keep) ed.remove(k)
        }
        ed.apply()
    }
}

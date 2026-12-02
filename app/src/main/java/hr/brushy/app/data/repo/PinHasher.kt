package hr.brushy.app.data.repo

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Turns a salted PIN into the stored hash. [id] is stored next to the hash so older hashes stay
 * verifiable and get upgraded on the next correct entry.
 */
interface PinHasher {
    val id: String
    fun hash(salt: ByteArray, pin: String): ByteArray
}

/** Slow KDF: a copied settings file costs ~10 000 × [ITERATIONS] HMACs to brute force, not microseconds. */
object Pbkdf2PinHasher : PinHasher {
    private const val ITERATIONS = 120_000
    override val id = "pbkdf2-sha256-$ITERATIONS"

    override fun hash(salt: ByteArray, pin: String): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}

/**
 * PBKDF2, then HMAC with a non-exportable Android Keystore key: the stored hash is useless without
 * this device's secure hardware, so a copied settings file can't be brute forced offline at all.
 */
class KeystorePinHasher(private val alias: String = "brushy_pin_hmac") : PinHasher {
    override val id = "keystore-hmac+" + Pbkdf2PinHasher.id

    override fun hash(salt: ByteArray, pin: String): ByteArray =
        Mac.getInstance("HmacSHA256").run {
            init(key())
            doFinal(Pbkdf2PinHasher.hash(salt, pin))
        }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, KEYSTORE).run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN).build())
            generateKey()
        }
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
    }
}

/** The original one-round salted SHA-256; only read, to upgrade PINs set by older builds. */
object LegacySha256PinHasher : PinHasher {
    override val id = "sha256"

    override fun hash(salt: ByteArray, pin: String): ByteArray =
        MessageDigest.getInstance("SHA-256").run { update(salt); digest(pin.toByteArray(Charsets.UTF_8)) }
}

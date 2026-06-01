package com.toolkit.app.encryption;

import cn.hutool.core.codec.Base64;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.symmetric.AES;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilTest {

    @Test
    void testRsaKeyGeneration() {
        KeyPair keyPair = SecureUtil.generateKeyPair("RSA", 2048);
        assertNotNull(keyPair);
        assertNotNull(keyPair.getPublic());
        assertNotNull(keyPair.getPrivate());
    }

    @Test
    void testRsaEncryptDecrypt() {
        KeyPair keyPair = SecureUtil.generateKeyPair("RSA", 2048);
        String publicKey = Base64.encode(keyPair.getPublic().getEncoded());
        String privateKey = Base64.encode(keyPair.getPrivate().getEncoded());

        RSA rsaForEncrypt = new RSA(null, publicKey);
        String plainText = "Hello RSA Encryption!";
        String encrypted = rsaForEncrypt.encryptBase64(plainText, KeyType.PublicKey);
        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());

        RSA rsaForDecrypt = new RSA(privateKey, null);
        String decrypted = rsaForDecrypt.decryptStr(encrypted, KeyType.PrivateKey);
        assertEquals(plainText, decrypted);
    }

    @Test
    void testAesEncryptDecrypt() {
        byte[] keyBytes = new byte[16];
        new java.security.SecureRandom().nextBytes(keyBytes);
        String key = Base64.encode(keyBytes);
        AES aes = SecureUtil.aes(key.getBytes());

        String plainText = "Hello AES Encryption!";
        String encrypted = aes.encryptBase64(plainText);
        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());

        String decrypted = aes.decryptStr(encrypted);
        assertEquals(plainText, decrypted);
    }

    @Test
    void testMd5() {
        String input = "Hello MD5";
        String md5 = SecureUtil.md5(input);
        assertNotNull(md5);
        assertEquals(32, md5.length());
        assertTrue(md5.matches("[0-9a-f]+"));
    }

    @Test
    void testSha256() {
        String input = "Hello SHA-256";
        String sha256 = SecureUtil.sha256(input);
        assertNotNull(sha256);
        assertEquals(64, sha256.length());
        assertTrue(sha256.matches("[0-9a-f]+"));
    }

    @Test
    void testHmacSha256() {
        String input = "Hello HMAC";
        String key = "secret-key";
        HMac mac = SecureUtil.hmac(HmacAlgorithm.HmacSHA256, key);
        String hmac = mac.digestHex(input);
        assertNotNull(hmac);
        assertFalse(hmac.isEmpty());
    }
}

package furniture;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Crypto {
    public static byte[] md5(String text) throws Exception {
        return MessageDigest.getInstance("MD5").digest(text.getBytes(StandardCharsets.UTF_8));
    }

    public static String md5Hex(String text) throws Exception {
        return String.format("%032x", new BigInteger(1, md5(text)));
    }

    public static void encrypt(String inPath, String outPath, String key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(md5(key), "AES"));
        Files.write(Paths.get(outPath), cipher.doFinal(Files.readAllBytes(Paths.get(inPath))));
    }

    public static void decrypt(String inPath, String outPath, String key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(md5(key), "AES"));
        Files.write(Paths.get(outPath), cipher.doFinal(Files.readAllBytes(Paths.get(inPath))));
    }
}

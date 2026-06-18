import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.security.*;
import java.util.Arrays;

public class AESUtil {

    private static SecretKeySpec generateKey(String password) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(password.getBytes("UTF-8"));
        byte[] keyBytes = Arrays.copyOf(hash, 16); // 128-bit AES
        return new SecretKeySpec(keyBytes, "AES");
    }

public static void encryptFile(File inputFile,
                               OutputStream out,
                               String password) throws Exception {

    SecretKeySpec key = generateKey(password);

    Cipher cipher =
            Cipher.getInstance("AES/CBC/PKCS5Padding");

    byte[] iv = new byte[16];
    new SecureRandom().nextBytes(iv);

    IvParameterSpec ivSpec =
            new IvParameterSpec(iv);

    cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);

    // 🔥 Write IV first
    out.write(iv);

    try (CipherOutputStream cos =
                 new CipherOutputStream(out, cipher);
         FileInputStream fis =
                 new FileInputStream(inputFile)) {

        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = fis.read(buffer)) != -1) {
            cos.write(buffer, 0, bytesRead);
        }
    }
}


    public static void decryptFile(InputStream in,
                               File outputFile,
                               String password) throws Exception {

    SecretKeySpec key = generateKey(password);

    // 🔥 Read IV first
    byte[] iv = new byte[16];
    in.read(iv);

    Cipher cipher =
            Cipher.getInstance("AES/CBC/PKCS5Padding");

    IvParameterSpec ivSpec =
            new IvParameterSpec(iv);

    cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);

    try (CipherInputStream cis =
                 new CipherInputStream(in, cipher);
         FileOutputStream fos =
                 new FileOutputStream(outputFile)) {

        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = cis.read(buffer)) != -1) {
            fos.write(buffer, 0, bytesRead);
        }
    }
}

}

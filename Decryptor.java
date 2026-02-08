package crypto;

import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.file.Files;

public class Decryptor {

    public static void decrypt(String encPath) throws Exception {

        File encFile = new File(encPath);
        File keyFile = new File(encPath.replace(".enc", ".key"));

        byte[] encryptedData = Files.readAllBytes(encFile.toPath());
        byte[] keyBytes = Files.readAllBytes(keyFile.toPath());

        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);

        byte[] decryptedData = cipher.doFinal(encryptedData);

        File outDir = new File("output");
        outDir.mkdirs();

        File outputFile = new File(outDir, encFile.getName().replace(".enc", ""));
        Files.write(outputFile.toPath(), decryptedData);
    }
}

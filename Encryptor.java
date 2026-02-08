package crypto;

import javax.crypto.*;
import java.io.File;
import java.nio.file.Files;
import java.security.SecureRandom;

public class Encryptor {

    public static void encryptToFolder(String inputPath, String folderName) throws Exception {

        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128, new SecureRandom());
        SecretKey aesKey = keyGen.generateKey();

        File inputFile = new File(inputPath);
        byte[] fileData = Files.readAllBytes(inputFile.toPath());

        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, aesKey);
        byte[] encryptedData = cipher.doFinal(fileData);

        File folder = new File(folderName);
        folder.mkdirs();

        Files.write(new File(folder, inputFile.getName() + ".enc").toPath(), encryptedData);
        Files.write(new File(folder, inputFile.getName() + ".key").toPath(), aesKey.getEncoded());
    }
}

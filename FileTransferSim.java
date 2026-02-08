package util;

import java.nio.file.*;

public class FileTransferSim {

    public static void send(String encryptedFilePath) throws Exception {

        Files.createDirectories(Paths.get("transmission"));

        Path sourceEnc = Paths.get(encryptedFilePath);
        Path destEnc = Paths.get("transmission/" + sourceEnc.getFileName());
        Files.copy(sourceEnc, destEnc, StandardCopyOption.REPLACE_EXISTING);

        String baseName = sourceEnc.getFileName().toString().replace(".enc", "");
        Path keySource = Paths.get("keys/bb84.key");
        Path keyDest = Paths.get("transmission/" + baseName + ".key");

        Files.copy(keySource, keyDest, StandardCopyOption.REPLACE_EXISTING);
    }
}

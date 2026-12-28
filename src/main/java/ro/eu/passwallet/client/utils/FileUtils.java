package ro.eu.passwallet.client.utils;

import ro.eu.passwallet.service.LoggerService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.logging.Logger;

public class FileUtils {
    private static final Logger logger = LoggerService.getInstance().getLogger();

    private FileUtils(){}

    public static void backup(String walletXMLFilePath) {
        Path source = Path.of(walletXMLFilePath).toAbsolutePath();
        if (!Files.exists(source)) {
            logger.warning("Wallet file does not exist for backup: " + source);
            return;
        }
        Path backupPath = Path.of(source + "_" + System.currentTimeMillis());
        try {
            Files.copy(source, backupPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Created backup: " + backupPath);
        } catch (IOException e) {
            logger.severe("Failed to backup wallet file: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}

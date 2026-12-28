package ro.eu.passwallet.client.flexui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.Clipboard;
import javafx.stage.Stage;
import ro.eu.passwallet.service.LoggerService;

import java.util.logging.Logger;

public class ApplicationLauncher extends Application {
    private static final Logger logger = LoggerService.getInstance().getLogger();

    @Override
    public void start(Stage primaryStage) throws Exception{
        Parent root = FXMLLoader.load(getClass().getResource("open_passwallet_ui.fxml"));
        primaryStage.setTitle("Pass-Wallet");
        primaryStage.setScene(new Scene(root, 800, 400));
        primaryStage.show();
    }

    @Override
    public void stop() {
        clearClipboardHook();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private static void clearClipboardHook() {
        final Clipboard clipboard = Clipboard.getSystemClipboard();
        clipboard.clear();
        logger.info("Clipboard cleared");
    }
}

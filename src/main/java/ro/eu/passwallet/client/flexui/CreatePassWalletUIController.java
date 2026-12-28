package ro.eu.passwallet.client.flexui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ro.eu.passwallet.client.ClientUIException;
import ro.eu.passwallet.model.UserAccount;
import ro.eu.passwallet.service.LoggerService;
import ro.eu.passwallet.service.xml.XMLFileService;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Logger;

public class CreatePassWalletUIController {
    private static final Logger logger = LoggerService.getInstance().getLogger();

    @FXML
    private AnchorPane ap;

    @FXML
    private PasswordField passwordId;

    @FXML
    private PasswordField confirmPasswordId;

    private final UIControllerHelper uiControllerHelper = new UIControllerHelper();

    @FXML
    private void fileSaveButtonOnAction(ActionEvent event) {
        String password = passwordId.getText();
        String confirmPassword = confirmPasswordId.getText();

        if (password == null || password.isBlank()) {
            uiControllerHelper.showWarning("Validation Error", "Master password cannot be empty.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            uiControllerHelper.showWarning("Validation Error", "Passwords do not match.");
            return;
        }

        Stage stage = (Stage) ap.getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Resource File");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Wallet files (encrypted xml)", "*.xml"));
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                byte[] content = getWalletXMLTemplateContent();
                XMLFileService<UserAccount> xmlFileService = new XMLFileService<>(password, file.getAbsolutePath(), UserAccount.class);
                logger.info("Creating wallet file " + file);
                xmlFileService.saveXMLFile(content);
            } catch (IOException | RuntimeException e) {
                logger.severe("Failed to create wallet file: " + e.getMessage());
                uiControllerHelper.showError("Create Wallet Failed", "Could not create the wallet file.");
                return;
            }

            PassWalletApplicationContext.getInstance().setProperty("password", password);
            PassWalletApplicationContext.getInstance().setProperty("wallet_file", file.getAbsolutePath());
            uiControllerHelper.setPreference("wallet_file", file.getAbsolutePath());

            uiControllerHelper.launchManageWalletUIController(ap);
        }
    }

    @FXML
    private void onCancel(ActionEvent event) {
        Stage primaryStage = (Stage) ap.getScene().getWindow();
        try {
            primaryStage.setScene(new Scene(FXMLLoader.load(getClass().getResource("open_passwallet_ui.fxml")), 800, 400));
            primaryStage.show();
        } catch (IOException e) {
            throw new ClientUIException(e);
        }
    }

    private byte[] getWalletXMLTemplateContent() throws IOException {
        try (InputStream xmlFileInputStream = CreatePassWalletUIController.class.getClassLoader()
                .getResourceAsStream("passwallet_xml_file_template.xml")) {
            if (xmlFileInputStream == null) {
                throw new IOException("Wallet template resource not found: passwallet_xml_file_template.xml");
            }
            byte[] content = xmlFileInputStream.readAllBytes();
            if (content.length == 0) {
                throw new IOException("Wallet template resource is empty: passwallet_xml_file_template.xml");
            }
            return content;
        }
    }
}

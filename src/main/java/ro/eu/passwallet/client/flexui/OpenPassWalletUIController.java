package ro.eu.passwallet.client.flexui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ro.eu.passwallet.client.ClientUIException;
import ro.eu.passwallet.model.UserAccount;
import ro.eu.passwallet.model.dao.UserAccountXMLDAO;
import ro.eu.passwallet.service.LoggerService;
import ro.eu.passwallet.service.UserAccountService;
import ro.eu.passwallet.service.xml.XMLFileService;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class OpenPassWalletUIController implements Initializable {
    private static final Logger logger = LoggerService.getInstance().getLogger();

    @FXML
    private AnchorPane ap;

    @FXML
    private Label fileChooseLabel;

    @FXML
    private PasswordField passwordId;

    private final UIControllerHelper uiControllerHelper = new UIControllerHelper();

    @FXML
    private void fileChooseButtonOnAction(ActionEvent event) {
        Stage stage = (Stage) ap.getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Wallet files (encrypted xml)", "*.xml"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            fileChooseLabel.setText(file.getAbsolutePath());
        }
    }

    @FXML
    private void openWalletOnAction(ActionEvent event) {
        String walletPath = fileChooseLabel.getText();
        String password = passwordId.getText();

        if (walletPath == null || walletPath.isBlank()) {
            uiControllerHelper.showWarning("Validation Error", "Please select a wallet file.");
            return;
        }
        if (!new File(walletPath).isFile()) {
            uiControllerHelper.showError("File Not Found", "The selected wallet file does not exist:\n" + walletPath);
            return;
        }
        if (password == null || password.isEmpty()) {
            uiControllerHelper.showWarning("Validation Error", "Please enter the wallet password.");
            return;
        }

        try {
            UserAccountService userAccountService = new UserAccountService(
                    new UserAccountXMLDAO(new XMLFileService<>(password, walletPath, UserAccount.class), LoggerService.getInstance()));
            userAccountService.search("");
        } catch (RuntimeException e) {
            logger.warning("Failed to open wallet file " + walletPath + ": " + e.getMessage());
            uiControllerHelper.showError("Open Wallet Failed", "Could not open the wallet. Verify the password and that the file is a valid encrypted wallet.");
            return;
        }

        PassWalletApplicationContext.getInstance().setProperty("password", password);
        PassWalletApplicationContext.getInstance().setProperty("wallet_file", walletPath);
        uiControllerHelper.setPreference("wallet_file", walletPath);
        uiControllerHelper.launchManageWalletUIController(ap);
    }

    @FXML
    private void createWalletOnAction(ActionEvent event) {
        Stage primaryStage = (Stage) ap.getScene().getWindow();
        try {
            primaryStage.setScene(new Scene(FXMLLoader.load(getClass().getResource("create_passwallet_ui.fxml")), 700, 400));
            primaryStage.show();
        } catch (IOException e) {
            throw new ClientUIException(e);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String lastWalletFile = uiControllerHelper.getPreference("wallet_file", "");
        if (lastWalletFile.length() > 0) {
            fileChooseLabel.setText(lastWalletFile);
        }
    }
}

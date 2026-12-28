package ro.eu.passwallet.client.flexui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import ro.eu.passwallet.client.utils.FileUtils;
import ro.eu.passwallet.model.UserAccount;
import ro.eu.passwallet.model.dao.UserAccountXMLDAO;
import ro.eu.passwallet.service.LoggerService;
import ro.eu.passwallet.service.UserAccountService;
import ro.eu.passwallet.service.xml.XMLFileService;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class AddUserAccountUIController implements Initializable {
    private static final Logger logger = LoggerService.getInstance().getLogger();

    @FXML
    private AnchorPane ap;

    @FXML
    private PasswordField password;

    @FXML
    private TextField nickName;

    @FXML
    private TextField name;

    @FXML
    private TextField site;

    @FXML
    private TextField description;

    private final UIControllerHelper uiControllerHelper = new UIControllerHelper();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        UserAccount addUserAccount = PassWalletApplicationContext.getInstance().getCurrentUserAccountAttribute();
        if (addUserAccount != null) {
            password.setText(addUserAccount.getPassword());
            nickName.setText(addUserAccount.getNickName());
            name.setText(addUserAccount.getName());
            site.setText(addUserAccount.getSiteURL());
            description.setText(addUserAccount.getDescription());
        }
    }

    @FXML
    private void onCreate(ActionEvent event) {
        if (password.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
            logger.info("Validation failed on create: name or password is empty");
            uiControllerHelper.showWarning("Validation Error", "Both Name and Password are required.");
            return;
        }

        UserAccount userAccount = getCurrentUserAccount();

        String walletPassword = PassWalletApplicationContext.getInstance().getProperty("password");
        String walletXMLFilePath = PassWalletApplicationContext.getInstance().getProperty("wallet_file");
        UserAccountService userAccountService = new UserAccountService(new UserAccountXMLDAO(new XMLFileService<>(walletPassword,
                walletXMLFilePath, UserAccount.class), LoggerService.getInstance()));

        try {
            FileUtils.backup(walletXMLFilePath);
            userAccountService.createUser(userAccount);
        } catch (RuntimeException e) {
            logger.severe("Failed to create account: " + e.getMessage());
            uiControllerHelper.showError("Save Failed", "Could not save the new account to the wallet file.");
            return;
        }

        PassWalletApplicationContext.getInstance().clearCurrentUserAccountAttribute();
        uiControllerHelper.launchManageWalletUIController(ap);
    }

    @FXML
    private void onCancel(ActionEvent event) {
        PassWalletApplicationContext.getInstance().clearCurrentUserAccountAttribute();
        uiControllerHelper.launchManageWalletUIController(ap);
    }

    public void onGenerate(ActionEvent actionEvent) {
        PassWalletApplicationContext.getInstance().setCurrentUserAccountAttribute(AddUserAccountUIController.class.getName(),
                getCurrentUserAccount());
        uiControllerHelper.launchPasswordGeneratorUIController(ap);
    }

    private UserAccount getCurrentUserAccount() {
        UserAccount userAccount = new UserAccount();
        userAccount.setDescription(description.getText());
        userAccount.setPassword(password.getText());
        userAccount.setNickName(nickName.getText());
        userAccount.setSiteURL(site.getText());
        userAccount.setName(name.getText());
        return userAccount;
    }
}

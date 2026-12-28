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

public class EditUserAccountUIController implements Initializable {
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

    @FXML
    private void onSave(ActionEvent event) {
        if (password.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
            logger.info("Validation failed on edit: name or password is empty");
            uiControllerHelper.showWarning("Validation Error", "Both Name and Password are required.");
            return;
        }

        UserAccount selectedUserAccount = PassWalletApplicationContext.getInstance().getCurrentUserAccountAttribute();
        if (selectedUserAccount == null) {
            uiControllerHelper.showError("Edit Failed", "No account is currently selected for editing.");
            uiControllerHelper.launchManageWalletUIController(ap);
            return;
        }

        selectedUserAccount.setDescription(description.getText());
        selectedUserAccount.setPassword(password.getText());
        selectedUserAccount.setNickName(nickName.getText());
        selectedUserAccount.setSiteURL(site.getText());
        selectedUserAccount.setName(name.getText());

        String walletPassword = PassWalletApplicationContext.getInstance().getProperty("password");
        String walletXMLFilePath = PassWalletApplicationContext.getInstance().getProperty("wallet_file");
        UserAccountService userAccountService = new UserAccountService(new UserAccountXMLDAO(new XMLFileService<>(walletPassword, walletXMLFilePath, UserAccount.class), LoggerService.getInstance()));

        try {
            FileUtils.backup(walletXMLFilePath);
            userAccountService.update(selectedUserAccount);
        } catch (RuntimeException e) {
            logger.severe("Failed to update account: " + e.getMessage());
            uiControllerHelper.showError("Save Failed", "Could not update the account in the wallet file.");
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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        UserAccount selectedUserAccount = PassWalletApplicationContext.getInstance().getCurrentUserAccountAttribute();
        if (selectedUserAccount == null) {
            logger.warning("EditUserAccountUIController initialized without a selected account");
            return;
        }
        password.setText(selectedUserAccount.getPassword());
        nickName.setText(selectedUserAccount.getNickName());
        name.setText(selectedUserAccount.getName());
        site.setText(selectedUserAccount.getSiteURL());
        description.setText(selectedUserAccount.getDescription());
    }

    public void onGenerate() {
        PassWalletApplicationContext.getInstance().setCurrentUserAccountAttribute(EditUserAccountUIController.class.getName(),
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
        UserAccount existing = PassWalletApplicationContext.getInstance().getCurrentUserAccountAttribute();
        if (existing != null) {
            userAccount.setId(existing.getId());
        }
        return userAccount;
    }
}

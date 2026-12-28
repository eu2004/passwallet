package ro.eu.passwallet.client.flexui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import ro.eu.passwallet.model.UserAccount;
import ro.eu.passwallet.service.PasswordGenerator;

import java.net.URL;
import java.util.ResourceBundle;

public class PasswordGeneratorUIController implements Initializable {

    private final UIControllerHelper uiControllerHelper = new UIControllerHelper();

    private final PasswordGenerator passwordGenerator = new PasswordGenerator();

    @FXML
    private AnchorPane ap;

    @FXML
    private TextField password;

    @FXML
    private CheckBox useNumbers;

    @FXML
    private CheckBox useUpperCase;

    @FXML
    private CheckBox useLowerCase;

    @FXML
    private CheckBox useSymbols;

    @FXML
    private Spinner<Integer> passLength;

    private enum CLASSES {
        ADDUSER(AddUserAccountUIController.class.getName()),
        EDITUSER(EditUserAccountUIController.class.getName()),
        UNKNOWN("");

        private final String className;

        CLASSES(String className) {
            this.className = className;
        }

        public static CLASSES valueOfClassName(String className) {
            if (className == null) {
                return UNKNOWN;
            }

            for (CLASSES value : values()) {
                if (value.className.equals(className)) {
                    return value;
                }
            }
            return UNKNOWN;
        }
    }

    private static final int MIN_PASSWORD_LENGTH = 3;
    private static final int MAX_PASSWORD_LENGTH = 128;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        boolean isIncludeNumbers = Boolean.parseBoolean(uiControllerHelper.getPreference("pass.gen.use-number", String.valueOf(passwordGenerator.isIncludeNumbers())));
        boolean isIncludeLowerCase = Boolean.parseBoolean(uiControllerHelper.getPreference("pass.gen.use-lower", String.valueOf(passwordGenerator.isIncludeLowerCase())));
        boolean isIncludeUpperCase = Boolean.parseBoolean(uiControllerHelper.getPreference("pass.gen.use-upper", String.valueOf(passwordGenerator.isIncludeUpperCase())));
        boolean isIncludeSymbols = Boolean.parseBoolean(uiControllerHelper.getPreference("pass.gen.use-symbol", String.valueOf(passwordGenerator.isIncludeSymbols())));
        int passwordLength = parsePasswordLength(
                uiControllerHelper.getPreference("pass.gen.pass-length", String.valueOf(passwordGenerator.getLength())),
                passwordGenerator.getLength()
        );

        passwordGenerator.setIncludeSymbols(isIncludeSymbols);
        passwordGenerator.setIncludeLowerCase(isIncludeLowerCase);
        passwordGenerator.setIncludeUpperCase(isIncludeUpperCase);
        passwordGenerator.setIncludeNumbers(isIncludeNumbers);
        passwordGenerator.setLength(passwordLength);

        useNumbers.setSelected(passwordGenerator.isIncludeNumbers());
        useUpperCase.setSelected(passwordGenerator.isIncludeUpperCase());
        useLowerCase.setSelected(passwordGenerator.isIncludeLowerCase());
        useSymbols.setSelected(passwordGenerator.isIncludeSymbols());
        passLength.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH, passwordLength));
        passLength.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                passwordGenerator.setLength(newValue);
            }
        });
    }

    private int parsePasswordLength(String value, int fallback) {
        int parsed = fallback;
        try {
            parsed = Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            parsed = fallback;
        }
        return Math.max(MIN_PASSWORD_LENGTH, Math.min(MAX_PASSWORD_LENGTH, parsed));
    }

    @FXML
    private void onGenerate(ActionEvent event) {
        if (!useNumbers.isSelected() && !useUpperCase.isSelected() && !useLowerCase.isSelected() && !useSymbols.isSelected()) {
            uiControllerHelper.showWarning("Validation Error", "Select at least one character type before generating a password.");
            return;
        }
        try {
            password.setText(passwordGenerator.generate());
        } catch (RuntimeException e) {
            uiControllerHelper.showError("Generation Failed", "Could not generate a password with the selected options.");
        }
    }

    @FXML
    private void onClose(ActionEvent event) {
        String generatedPassword = password.getText();
        if (generatedPassword == null || generatedPassword.isEmpty()) {
            uiControllerHelper.showWarning("No Password Generated", "Click Generate first, or click Cancel to keep the existing password.");
            return;
        }

        UserAccount currentUserAccount = PassWalletApplicationContext.getInstance().getCurrentUserAccountAttribute();
        if (currentUserAccount != null) {
            currentUserAccount.setPassword(generatedPassword);
        }

        savePreferences();
        navigateBack();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        savePreferences();
        navigateBack();
    }

    private void navigateBack() {
        String source = PassWalletApplicationContext.getInstance().getCurrentUserAccountSourceAttribute();
        switch (CLASSES.valueOfClassName(source)) {
            case ADDUSER -> uiControllerHelper.launchAddUserAccountToWalletUIController(ap);
            case EDITUSER -> uiControllerHelper.launchEditAccountToWalletUIController(ap);
            default -> throw new IllegalStateException("Unexpected value: " + source);
        }
    }

    private void savePreferences() {
        uiControllerHelper.setPreference("pass.gen.use-number", String.valueOf(passwordGenerator.isIncludeNumbers()));
        uiControllerHelper.setPreference("pass.gen.use-lower", String.valueOf(passwordGenerator.isIncludeLowerCase()));
        uiControllerHelper.setPreference("pass.gen.use-upper", String.valueOf(passwordGenerator.isIncludeUpperCase()));
        uiControllerHelper.setPreference("pass.gen.use-symbol", String.valueOf(passwordGenerator.isIncludeSymbols()));
        uiControllerHelper.setPreference("pass.gen.pass-length", String.valueOf(passwordGenerator.getLength()));
    }

    public void onUseNumbers() {
        passwordGenerator.setIncludeNumbers(useNumbers.isSelected());
    }

    public void onUseUpperCase() {
        passwordGenerator.setIncludeUpperCase(useUpperCase.isSelected());
    }

    public void onUseLowerCase() {
        passwordGenerator.setIncludeLowerCase(useLowerCase.isSelected());
    }

    public void onUseSymbols() {
        passwordGenerator.setIncludeSymbols(useSymbols.isSelected());
    }

}

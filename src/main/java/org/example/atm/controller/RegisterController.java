package org.example.atm.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.atm.config.AppContext;
import org.example.atm.dto.AccountRegistrationRequest;
import org.example.atm.service.AccountService;
import org.example.atm.view.SceneNavigator;
import org.example.atm.view.ViewRoute;

public class RegisterController {
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField pinField;
    @FXML
    private Label statusLabel;

    private final AccountService accountService = AppContext.accountService();

    @FXML
    protected void handleRegister(ActionEvent event) {
        AccountRegistrationRequest request = new AccountRegistrationRequest();
        request.setUsername(usernameField.getText());
        request.setEmail(emailField.getText());
        request.setPassword(passwordField.getText());
        request.setPin(pinField.getText());
        accountService.register(request);
        statusLabel.setText("Tài khoản đã được tạo");
    }

    @FXML
    protected void handleBackToLogin(ActionEvent event) {
        SceneNavigator.navigate(ViewRoute.LOGIN);
    }
}

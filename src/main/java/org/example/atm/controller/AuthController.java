package org.example.atm.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.atm.config.AppContext;
import org.example.atm.dto.Credentials;
import org.example.atm.service.AuthService;
import org.example.atm.view.SceneNavigator;
import org.example.atm.view.ViewRoute;

public class AuthController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label statusLabel;

    private final AuthService authService = AppContext.authService();

    @FXML
    public void initialize() {
        statusLabel.setText("");
    }

    @FXML
    protected void handleLogin(ActionEvent event) {
        Credentials credentials = new Credentials(usernameField.getText(), passwordField.getText());
        authService.login(credentials).ifPresentOrElse(account -> {
            statusLabel.setText("Đăng nhập thành công");
            Platform.runLater(() -> SceneNavigator.navigate(ViewRoute.DASHBOARD));
        }, () -> statusLabel.setText("Sai tài khoản hoặc mật khẩu"));
    }

    @FXML
    protected void handleRegisterLink(ActionEvent event) {
        SceneNavigator.navigate(ViewRoute.REGISTER);
    }

    @FXML
    protected void handleSendOtp(ActionEvent event) {
        authService.sendOtp(usernameField.getText());
        statusLabel.setText("OTP đã được gửi nếu tài khoản tồn tại");
    }
}

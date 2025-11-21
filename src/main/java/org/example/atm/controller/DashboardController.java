package org.example.atm.controller;

import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.example.atm.config.AppContext;
import org.example.atm.model.Account;
import org.example.atm.service.AuthService;
import org.example.atm.util.SessionContext;
import org.example.atm.view.SceneNavigator;
import org.example.atm.view.ViewRoute;

public class DashboardController {
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")
                    .withLocale(new Locale("vi", "VN"))
                    .withZone(ZoneId.systemDefault());

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label balanceChip;
    @FXML
    private Label roleChip;
    @FXML
    private Label statusChip;
    @FXML
    private Label updatedLabel;
    @FXML
    private Label dashboardStatusLabel;

    private final AuthService authService = AppContext.authService();

    @FXML
    public void initialize() {
        Optional<Account> accountOptional = SessionContext.currentAccount();
        if (accountOptional.isEmpty()) {
            welcomeLabel.setText("Xin chào, Khách");
            balanceChip.setText("0 ₫");
            roleChip.setText("GUEST");
            statusChip.setText("PENDING");
            updatedLabel.setText("Chưa đăng nhập");
            dashboardStatusLabel.setText("Chưa đăng nhập • OTP & cảnh báo sẽ hiển thị tại đây.");
            return;
        }
        Account account = accountOptional.get();
        welcomeLabel.setText("Xin chào, " + account.getUsername());
        balanceChip.setText(CURRENCY.format(account.getBalance()));
        roleChip.setText(formatRoles(account));
        statusChip.setText(account.getStatus().name());
        if (account.getUpdatedAt() != null) {
            updatedLabel.setText("Cập nhật: " + DATE_TIME_FORMATTER.format(account.getUpdatedAt()));
        } else {
            updatedLabel.setText("Chưa có lịch sử cập nhật");
        }
        dashboardStatusLabel.setText("Trạng thái: " + account.getStatus().name() + " • OTP & cảnh báo sẽ hiển thị tại đây.");
    }

    private String formatRoles(Account account) {
        if (account.getRoles().isEmpty()) {
            return "CUSTOMER";
        }
        return account.getRoles().stream()
                .map(role -> role.getCode().name())
                .collect(Collectors.joining(" • "));
    }

    @FXML
    protected void openDeposit(ActionEvent event) {
        SceneNavigator.navigate(ViewRoute.DEPOSIT);
    }

    @FXML
    protected void openWithdraw(ActionEvent event) {
        SceneNavigator.navigate(ViewRoute.WITHDRAW);
    }

    @FXML
    protected void openBalance(ActionEvent event) {
        SceneNavigator.navigate(ViewRoute.BALANCE);
    }

    @FXML
    protected void handleLogout(ActionEvent event) {
        authService.logout();
        SceneNavigator.navigate(ViewRoute.LOGIN);
    }

    @FXML
    protected void requestOtp(ActionEvent event) {
        SessionContext.currentAccount().ifPresentOrElse(account -> {
            authService.sendOtp(account.getUsername());
            dashboardStatusLabel.setText("Đã gửi OTP tới " + maskEmail(account.getEmail()));
        }, () -> dashboardStatusLabel.setText("Chưa đăng nhập"));
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "email đã đăng ký";
        }
        String[] parts = email.split("@", 2);
        String local = parts[0];
        if (local.length() <= 2) {
            return "***@" + parts[1];
        }
        return local.substring(0, 2) + "***@" + parts[1];
    }
}

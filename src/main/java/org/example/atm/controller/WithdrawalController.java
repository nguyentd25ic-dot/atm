package org.example.atm.controller;

import java.math.BigDecimal;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.atm.config.AppContext;
import org.example.atm.model.Account;
import org.example.atm.service.TransactionService;
import org.example.atm.util.BCryptUtils;
import org.example.atm.util.SessionContext;

public class WithdrawalController {
    @FXML
    private TextField amountField;
    @FXML
    private PasswordField pinField;
    @FXML
    private Label statusLabel;

    private final TransactionService transactionService = AppContext.transactionService();

    @FXML
    protected void handleWithdraw(ActionEvent event) {
        Account account = SessionContext.currentAccount().orElseThrow();
        if (!BCryptUtils.matches(pinField.getText(), account.getHashedPin())) {
            statusLabel.setText("PIN không đúng");
            return;
        }
        try {
            BigDecimal amount = new BigDecimal(amountField.getText());
            transactionService.withdraw(account, amount);
            statusLabel.setText("Đã rút " + amount + " VND");
        } catch (NumberFormatException ex) {
            statusLabel.setText("Số tiền không hợp lệ");
        } catch (IllegalArgumentException ex) {
            statusLabel.setText(ex.getMessage());
        }
    }
}

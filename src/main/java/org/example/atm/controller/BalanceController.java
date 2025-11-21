package org.example.atm.controller;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.atm.config.AppContext;
import org.example.atm.dto.TransactionFilter;
import org.example.atm.model.Account;
import org.example.atm.model.Transaction;
import org.example.atm.service.TransactionService;
import org.example.atm.util.BCryptUtils;
import org.example.atm.util.SessionContext;

public class BalanceController {
    @FXML
    private Label balanceLabel;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label statusLabel;
    @FXML
    private TableView<Transaction> historyTable;
    @FXML
    private TableColumn<Transaction, String> typeColumn;
    @FXML
    private TableColumn<Transaction, BigDecimal> amountColumn;
    @FXML
    private TableColumn<Transaction, String> dateColumn;

    private final TransactionService transactionService = AppContext.transactionService();
    private final ObservableList<Transaction> historyItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        dateColumn.setCellValueFactory(param -> Bindings.createStringBinding(() ->
            param.getValue().getCreatedAt() == null ? "" :
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                    .withZone(java.time.ZoneId.systemDefault())
                    .format(param.getValue().getCreatedAt())));
        historyTable.setItems(historyItems);
        updateBalanceLabel();
    }

    @FXML
    protected void handleRefresh(ActionEvent event) {
        Account account = SessionContext.currentAccount().orElseThrow();
        if (!BCryptUtils.matches(passwordField.getText(), account.getHashedPassword())) {
            statusLabel.setText("Mật khẩu không chính xác");
            return;
        }
        List<Transaction> history = transactionService.history(account, new TransactionFilter());
        historyItems.setAll(history);
        updateBalanceLabel();
        statusLabel.setText("Đã tải lịch sử");
    }

    private void updateBalanceLabel() {
        if (balanceLabel == null) {
            return;
        }
        SessionContext.currentAccount()
                .map(Account::getBalance)
                .ifPresentOrElse(balance -> balanceLabel.setText(balance + " VND"),
                        () -> balanceLabel.setText("N/A"));
    }
}

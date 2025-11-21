package org.example.atm.view;

/**
 * Enum describing available JavaFX scenes and metadata used by the navigator.
 */
public enum ViewRoute {
    LOGIN("/view/login.fxml", "ATM - Đăng nhập", 520, 460),
    REGISTER("/view/register.fxml", "ATM - Đăng ký", 560, 520),
    DASHBOARD("/view/dashboard.fxml", "ATM - Dashboard", 960, 600),
    DEPOSIT("/view/deposit.fxml", "ATM - Nạp tiền", 520, 420),
    WITHDRAW("/view/withdraw.fxml", "ATM - Rút tiền", 520, 420),
    BALANCE("/view/balance.fxml", "ATM - Số dư & Lịch sử", 780, 520);

    private final String fxmlPath;
    private final String title;
    private final double width;
    private final double height;

    ViewRoute(String fxmlPath, String title, double width, double height) {
        this.fxmlPath = fxmlPath;
        this.title = title;
        this.width = width;
        this.height = height;
    }

    public String fxmlPath() {
        return fxmlPath;
    }

    public String title() {
        return title;
    }

    public double width() {
        return width;
    }

    public double height() {
        return height;
    }
}

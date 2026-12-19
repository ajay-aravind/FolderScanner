module in.ajay.mlfolderscanner {
    requires javafx.controls;
    requires javafx.fxml;


    opens in.ajay.mlfolderscanner to javafx.fxml;
    exports in.ajay.mlfolderscanner;
}
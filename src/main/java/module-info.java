module com.example.w14 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.w14 to javafx.base, javafx.graphics, javafx.fxml;
    exports com.example.w14;
}
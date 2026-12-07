module edu.finalwork.platform {
    requires javafx.controls;
    requires javafx.fxml;


    opens edu.finalwork.platform to javafx.fxml;
    exports edu.finalwork.platform;
}
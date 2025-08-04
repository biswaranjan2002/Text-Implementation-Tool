module com.raymedis.textimplementation {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.raymedis.textimplementation to javafx.fxml;
    exports com.raymedis.textimplementation;
    exports com.raymedis.textimplementation.utils;
}
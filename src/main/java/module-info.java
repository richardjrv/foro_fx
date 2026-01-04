module com.mycompany.foro_fx {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.foro_fx to javafx.fxml;
    exports com.mycompany.foro_fx;
}

module my.javafx.app {
    requires java.sql;
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    exports main;
    opens main to javafx.fxml, javafx.graphics;
    opens utilitary.controllers to javafx.fxml;
    opens Domain.Entities to javafx.base;

}
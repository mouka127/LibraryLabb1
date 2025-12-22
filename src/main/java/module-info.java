module ahmedmax.labb4.librarylabb1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires mysql.connector.j;

    opens ahmedmax.labb4.librarylabb1.model to javafx.base;

    exports ahmedmax.labb4.librarylabb1;
    exports ahmedmax.labb4.librarylabb1.view;
    exports ahmedmax.labb4.librarylabb1.model;
}
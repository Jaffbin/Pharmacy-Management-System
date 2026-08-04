module pharmacyinventorysystem.app {
    requires javafx.controls;
    requires java.sql;
    requires java.desktop;
    requires javafx.graphics;
    requires javafx.base;
    
    opens pharmacyinventorysystem.app to javafx.base, javafx.controls;
    exports pharmacyinventorysystem.app;
}

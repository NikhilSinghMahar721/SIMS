module com.sims {
    requires javafx.controls;
    requires javafx.graphics;
    requires java.sql;

    opens com.sims to javafx.graphics;
    opens com.sims.model to javafx.base;

    exports com.sims;
}

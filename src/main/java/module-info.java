module org.example.lfrs_group_4_oop {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.bootstrapfx.core;

    opens org.example.lfrs_group_4_oop to javafx.fxml;
    exports org.example.lfrs_group_4_oop;
}
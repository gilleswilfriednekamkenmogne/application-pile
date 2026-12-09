module com.inscription.applicationpile {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.inscription.applicationpile to javafx.fxml;
    exports com.inscription.applicationpile;
}
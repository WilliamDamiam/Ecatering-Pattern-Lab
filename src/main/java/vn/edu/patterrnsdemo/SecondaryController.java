package vn.edu.patterrnsdemo;

import javafx.fxml.FXML;

import java.io.IOException;

public class SecondaryController {

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot(App.ScreenView.PRIMARY);
    }
}

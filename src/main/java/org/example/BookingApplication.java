
package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.util.ScreenManager;

public class BookingApplication extends Application {

    @Override
    public void start(Stage stage) {

        stage.setTitle("Cinema Booking");
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.setWidth(1280);
        stage.setHeight(750);
        stage.setResizable(true);
        stage.setMaximized(false);

        ScreenManager.setStage(stage);

        try {
            ScreenManager.showScreen("main-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}





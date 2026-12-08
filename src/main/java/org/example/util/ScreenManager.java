
package org.example.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class ScreenManager {

    private static Stage stage;

    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void showScreen(String fxmlFile) throws IOException {
        showScreen(fxmlFile, null);
    }

    public static void showScreen(
            String fxmlFile,
            Consumer<Object> controllerAction
    ) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                ScreenManager.class.getResource("/fxml/" + fxmlFile)
        );

        Parent root = loader.load();

        if (controllerAction != null) {
            controllerAction.accept(loader.getController());
        }

        Scene scene = new Scene(root, 1280, 720);

        scene.getStylesheets().add(
                ScreenManager.class.getResource("/css/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.show();
    }
}

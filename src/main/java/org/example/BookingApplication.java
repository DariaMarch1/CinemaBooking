package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.util.ScreenManager;

import org.example.service.ScheduleService;
import org.example.model.Screening;

import java.time.LocalDate;
import java.util.List;

public class BookingApplication extends Application {

    @Override
    public void start(Stage stage) {

        stage.setTitle("Cinema Booking");
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.setWidth(1280);
        stage.setHeight(720);
        stage.setResizable(true);

        ScreenManager.setStage(stage);

        try {
            ScheduleService scheduleService = new ScheduleService();

            LocalDate testDate = LocalDate.now().plusDays(1);

            List<Screening> screenings =
                    scheduleService.generateSchedule(testDate);

            System.out.println("Расписание создано!");
            System.out.println("Количество сеансов: " + screenings.size());

            ScreenManager.showScreen("main-view.fxml");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}




package com.idcardmaker;

import com.idcardmaker.controller.LoginController;
import com.idcardmaker.service.ConfigService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public final class App extends Application {

    private static final ConfigService CONFIG_SERVICE = new ConfigService();

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/idcardmaker/view/login.fxml"));
        Scene scene = new Scene(loader.load(), 560, 360);
        LoginController controller = loader.getController();
        controller.initialize(primaryStage, CONFIG_SERVICE);

        primaryStage.setTitle("All-in-One ID Card Studio");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1480);
        primaryStage.setMinHeight(940);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package org.example.javafx;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import java.io.IOException;

public class RoomApplication extends Application {
    private AppRegAuth appRegAuth;

    @Override
    public void start(Stage stage) throws IOException {
        UserDao userDao = new UserDaoImplBD(
                "jdbc:postgresql://localhost:5432/RPJava",
                "postgres",
                "Justdesserts03"
        );
        this.appRegAuth = new AppRegAuth(userDao);

        showAuthScene(stage);
    }

    private void showAuthScene(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(RoomApplication.class.getResource("auth-view.fxml"));
        Parent root = fxmlLoader.load();

        AuthController authController = fxmlLoader.getController();
        authController.setPrimaryStage(stage);
        authController.setAppRegAuth(appRegAuth);

        Scene scene = new Scene(root, 400, 400);
        stage.setTitle("Авторизация");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

package org.example.javafx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class AuthController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;

    private Stage primaryStage;
    private AppRegAuth appRegAuth;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setAppRegAuth(AppRegAuth appRegAuth) {
        this.appRegAuth = appRegAuth;
    }

    @FXML
    private void handleRegister() {
        handleAction(true);
    }

    @FXML
    private void handleAuth() {
        handleAction(false);
    }

    private void handleAction(boolean isRegister) {
        String login = loginField.getText().trim();
        String password = passwordField.getText().trim();

        if (login.isEmpty() || password.isEmpty()) {
            showAlert("Ошибка", "Логин и пароль не могут быть пустыми!", Alert.AlertType.WARNING);
            return;
        }

        try {
            boolean success;
            if (isRegister) {
                success = appRegAuth.register(login, password);
                if (success) {
                    showAlert("Успех", "Регистрация прошла успешно!", Alert.AlertType.INFORMATION);
                    switchToRoomManagement();
                    clearFields();
                } else {
                    showAlert("Ошибка", "Логин '" + login + "' уже занят!", Alert.AlertType.ERROR);
                }
            } else {
                success = appRegAuth.auth(login, password);
                if (success) {
                    switchToRoomManagement();
                    clearFields();
                } else {
                    showAlert("Ошибка", "Неверный логин или пароль!", Alert.AlertType.ERROR);
                }
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при выполнении операции: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void switchToRoomManagement() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(RoomApplication.class.getResource("room-view.fxml"));
            Parent root = fxmlLoader.load();

            RoomController roomController = fxmlLoader.getController();
            roomController.setPrimaryStage(primaryStage);
            roomController.setAppRegAuth(appRegAuth);

            Scene roomScene = new Scene(root, 600, 600);
            primaryStage.setScene(roomScene);
            primaryStage.setTitle("Гостиница");

        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось загрузить интерфейс управления номерами: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void clearFields() {
        loginField.clear();
        passwordField.clear();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
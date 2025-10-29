package org.example.javafx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RoomController implements Initializable {
    @FXML private TextField roomField;
    @FXML private TextField squareField;
    @FXML private TextField guestsMaxField;
    @FXML private ImageView photoPreview;
    @FXML private TextArea logArea;
    @FXML private Button addRoomButton;
    @FXML private Button showAllRoomsButton;
    @FXML private Button loadPhotoButton;
    @FXML private Button logoutButton;

    private byte[] currentPhoto;
    private AppRoom appRoom;
    private Stage primaryStage;
    private AppRegAuth appRegAuth;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        RoomDao roomDao = new RoomDaoImplBD(
                "jdbc:postgresql://localhost:5432/RPJava",
                "postgres",
                "Justdesserts03"
        );
        this.appRoom = new AppRoom(roomDao);

        setupEventHandlers();
        setupPhotoPreview();
        logoutButton.setOnAction(e -> handleLogout());
    }

    private void handleLogout() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(RoomApplication.class.getResource("auth-view.fxml"));
            Parent root = fxmlLoader.load();

            AuthController authController = fxmlLoader.getController();
            authController.setPrimaryStage(primaryStage);
            authController.setAppRegAuth(appRegAuth);

            Scene authScene = new Scene(root, 400, 400);
            primaryStage.setScene(authScene);
            primaryStage.setTitle("Авторизация");

        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось перейти к авторизации: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setAppRegAuth(AppRegAuth appRegAuth) {
        this.appRegAuth = appRegAuth;
    }

    private void setupEventHandlers() {
        addRoomButton.setOnAction(e -> handleAddRoom());
        showAllRoomsButton.setOnAction(e -> handleShowAllRooms());
        loadPhotoButton.setOnAction(e -> handleLoadPhoto());
    }

    private void setupPhotoPreview() {
        photoPreview.setFitWidth(100);
        photoPreview.setFitHeight(100);
        photoPreview.setPreserveRatio(true);
        photoPreview.setSmooth(true);
        photoPreview.setImage(null);
    }

    private void handleLoadPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите фото номера");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Изображения", "*.jpg", "*.jpeg", "*.png", "*.gif")
        );

        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            try {
                currentPhoto = Files.readAllBytes(file.toPath());
                Image image = new Image(file.toURI().toString());
                photoPreview.setImage(image);
                logMessage("Фото загружено: " + file.getName());
            } catch (IOException ex) {
                showAlert("Ошибка", "Не удалось загрузить фото: " + ex.getMessage(), Alert.AlertType.ERROR);
                logMessage("Ошибка загрузки фото: " + ex.getMessage());
            }
        }
    }

    private void handleAddRoom() {
        if (!validateInput()) {
            return;
        }

        try {
            long room = Long.parseLong(roomField.getText().trim());
            float square = Float.parseFloat(squareField.getText().trim());
            int guestsMax = Integer.parseInt(guestsMaxField.getText().trim());

            boolean success = appRoom.addRoom(room, square, guestsMax, currentPhoto);

            if (success) {
                logMessage("Номер '" + room + "' успешно добавлен");
                clearFields();
            } else {
                logMessage("Номер '" + room + "' уже существует");
            }

        } catch (NumberFormatException e) {
            showAlert("Ошибка ввода", "Проверьте правильность введенных чисел", Alert.AlertType.ERROR);
            logMessage("Ошибка ввода: неверный формат числа");
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось добавить номер: " + e.getMessage(), Alert.AlertType.ERROR);
            logMessage("Ошибка при добавлении номера: " + e.getMessage());
        }
    }

    private void handleShowAllRooms() {
        try {
            List<MyRoom> rooms = appRoom.getAllRooms();
            showRoomsDialog(rooms);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось загрузить список номеров: " + e.getMessage(), Alert.AlertType.ERROR);
            logMessage("Ошибка при загрузке номеров: " + e.getMessage());
        }
    }

    private boolean validateInput() {
        if (roomField.getText().trim().isEmpty() ||
                squareField.getText().trim().isEmpty() ||
                guestsMaxField.getText().trim().isEmpty()) {

            showAlert("Неполные данные", "Заполните все обязательные поля", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void clearFields() {
        roomField.clear();
        squareField.clear();
        guestsMaxField.clear();
        photoPreview.setImage(null);
        currentPhoto = null;
    }

    private void logMessage(String message) {
        logArea.appendText(message + "\n");
        logArea.setScrollTop(Double.MAX_VALUE);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showRoomsDialog(List<MyRoom> rooms) {
        if (rooms.isEmpty()) {
            showAlert("Информация", "Нет сохраненных номеров", Alert.AlertType.INFORMATION);
            logMessage("Нет сохраненных номеров");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Все номера");
        dialog.setHeaderText("Список всех номеров гостиницы (" + rooms.size() + ")");

        VBox roomsContainer = new VBox(10);
        roomsContainer.setStyle("-fx-padding: 10;");

        for (MyRoom room : rooms) {
            roomsContainer.getChildren().add(createRoomCard(room));
        }

        ScrollPane scrollPane = new ScrollPane(roomsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefSize(600, 400);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private GridPane createRoomCard(MyRoom room) {
        GridPane card = new GridPane();
        card.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-padding: 10; -fx-background-color: #f9f9f9;");
        card.setHgap(10);
        card.setVgap(5);

        Label roomLabel = new Label("Номер: " + room.getRoom());
        roomLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        Label squareLabel = new Label("Площадь: " + room.getSquare() + " м²");
        Label guestsLabel = new Label("Вместимость: " + room.getGuestsMax());

        card.add(roomLabel, 0, 0);
        card.add(squareLabel, 0, 1);
        card.add(guestsLabel, 0, 2);

        byte[] photoData = appRoom.getRoomPhoto(room.getRoom());

        if (photoData != null && photoData.length > 0) {
            try {
                ImageView roomPhoto = new ImageView();
                roomPhoto.setFitWidth(120);
                roomPhoto.setFitHeight(120);
                roomPhoto.setPreserveRatio(true);

                Image image = new Image(new java.io.ByteArrayInputStream(photoData));
                roomPhoto.setImage(image);

                Button viewPhotoButton = new Button("+");
                viewPhotoButton.setOnAction(e -> showFullSizePhoto(room.getRoom()));

                VBox photoBox = new VBox(5, roomPhoto, viewPhotoButton);
                photoBox.setAlignment(javafx.geometry.Pos.CENTER);

                card.add(photoBox, 1, 0, 1, 3);
            } catch (Exception e) {
                Label errorLabel = new Label("Ошибка загрузки фото");
                errorLabel.setStyle("-fx-text-fill: red;");
                card.add(errorLabel, 1, 0, 1, 3);
            }
        } else {
            Label noPhotoLabel = new Label("Нет фото");
            noPhotoLabel.setStyle("-fx-text-fill: gray;");
            card.add(noPhotoLabel, 1, 0, 1, 3);
        }

        return card;
    }

    private void showFullSizePhoto(long roomNumber) {
        try {
            byte[] photoData = appRoom.getRoomPhoto(roomNumber);

            if (photoData == null || photoData.length == 0) {
                showAlert("Информация", "Фото для номера " + roomNumber + " не найдено", Alert.AlertType.INFORMATION);
                return;
            }

            Dialog<Void> photoDialog = new Dialog<>();
            photoDialog.setTitle("Фото номера " + roomNumber);

            ImageView fullSizePhoto = new ImageView();
            Image image = new Image(new java.io.ByteArrayInputStream(photoData));
            fullSizePhoto.setImage(image);
            fullSizePhoto.setPreserveRatio(true);

            if (image.getWidth() > 600 || image.getHeight() > 500) {
                fullSizePhoto.setFitWidth(600);
                fullSizePhoto.setFitHeight(500);
            }

            ScrollPane scrollPane = new ScrollPane(fullSizePhoto);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPrefSize(620, 520);

            photoDialog.getDialogPane().setContent(scrollPane);
            photoDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            photoDialog.showAndWait();

        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось отобразить фото: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}
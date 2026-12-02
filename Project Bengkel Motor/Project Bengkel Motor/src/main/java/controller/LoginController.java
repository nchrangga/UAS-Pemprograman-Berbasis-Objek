package main.java.controller;

import java.io.IOException;
import java.sql.SQLException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import main.java.database.PersonDAO;
import main.java.database.UserLoginDAO;
import main.java.model.Mekanik;
import main.java.model.UserLogin;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserLoginDAO userLoginDAO = new UserLoginDAO();
    private final PersonDAO personDAO = new PersonDAO();

    @FXML
    public void handleOpenLoginCrud(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/user_login_crud.fxml"));
            Parent root = loader.load();
            Stage crudStage = new Stage();
            crudStage.setTitle("CRUD Tabel Login Utama (users_login)");
            crudStage.initModality(Modality.APPLICATION_MODAL);
            crudStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            crudStage.setScene(new Scene(root, 900, 600));
            crudStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal membuka jendela CRUD Login.");
        }
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String emailOrUsername = usernameField.getText().trim();
        String password = passwordField.getText();

        if (emailOrUsername.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email / username dan password wajib diisi.");
            return;
        }

        try {
            String displayUser = null;

            UserLogin user = userLoginDAO.login(emailOrUsername, password);
            if (user != null) {
                displayUser = user.getNamaLengkap() + " (" + user.getSpesialisasi() + ")";
            } else {
                Mekanik mekanik = personDAO.findMekanik(emailOrUsername, password);
                if (mekanik != null) {
                    displayUser = mekanik.getNama() + " (" + mekanik.getSpesialisasi() + ")";
                }
            }

            if (displayUser != null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/main_window.fxml"));
                Parent root = loader.load();

                DashboardController controller = loader.getController();
                controller.initialize(displayUser);

                Stage dashboardStage = new Stage();
                dashboardStage.setTitle("Sistem Bengkel Motor Jaya Abadi");
                dashboardStage.setScene(new Scene(root, 1220, 760));
                dashboardStage.setMaximized(true);
                dashboardStage.show();

                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                currentStage.close();

                dashboardStage.setOnCloseRequest(e -> {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Keluar Aplikasi");
                    alert.setHeaderText("Konfirmasi Keluar");
                    alert.setContentText("Apakah Anda yakin ingin menutup aplikasi bengkel?");
                    var result = alert.showAndWait();
                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        Platform.exit();
                    } else {
                        e.consume();
                    }
                });
            } else {
                errorLabel.setText("Email / username atau password tidak cocok dengan akun mana pun.");
            }
        } catch (SQLException e) {
            errorLabel.setText("Database Error: " + e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal membuka dashboard utama.");
        }
    }
}
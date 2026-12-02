package main.java.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class DashboardController {
    @FXML private Label loggedUser;
    @FXML private Label headerTitleLabel;
    @FXML private Label headerSubtitleLabel;
    @FXML private StackPane contentArea;

    @FXML private Button btnTransaksi;
    @FXML private Button btnPerson;
    @FXML private Button btnKendaraan;
    @FXML private Button btnItem;

    private final Map<String, Parent> viewCache = new HashMap<>();

    @FXML
    public void initialize(String userDetail) {
        if (loggedUser != null) {
            loggedUser.setText(userDetail);
        }
        showTransaksiView(null);
    }

    private void setActiveNav(Button activeButton) {
        List<Button> navButtons = List.of(btnTransaksi, btnPerson, btnKendaraan, btnItem);
        for (Button btn : navButtons) {
            if (btn != null) {
                btn.getStyleClass().removeAll("nav-button", "nav-button-active");
                btn.getStyleClass().add(btn == activeButton ? "nav-button-active" : "nav-button");
            }
        }
    }

    private void switchView(String fxmlPath, String title, String breadcrumb, Button navBtn) {
        setActiveNav(navBtn);
        if (headerTitleLabel != null) headerTitleLabel.setText(title);
        if (headerSubtitleLabel != null) headerSubtitleLabel.setText(breadcrumb);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            viewCache.put(fxmlPath, view);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showTransaksiView(ActionEvent event) {
        switchView(
            "/main/resources/transaksi_table.fxml",
            "Transaksi Perintah Kerja Bengkel (PKB)",
            "Dashboard  /  Operasional Servis & Nota Digital",
            btnTransaksi
        );
    }

    @FXML
    private void showPersonView(ActionEvent event) {
        switchView(
            "/main/resources/person_table.fxml",
            "Manajemen Customer & Mekanik",
            "Dashboard  /  Master Data Pengguna (Joined Table Inheritance)",
            btnPerson
        );
    }

    @FXML
    private void showKendaraanView(ActionEvent event) {
        switchView(
            "/main/resources/kendaraan_table.fxml",
            "Manajemen Kendaraan (Motor)",
            "Dashboard  /  Master Data Unit & Odometer",
            btnKendaraan
        );
    }

    @FXML
    private void showItemView(ActionEvent event) {
        switchView(
            "/main/resources/item_table.fxml",
            "Katalog Suku Cadang (Part) & Layanan (Jasa)",
            "Dashboard  /  Inventaris Stok & Tarif Bengkel",
            btnItem
        );
    }

    @FXML
    public void handleLogout(ActionEvent event) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/login_form.fxml"));
        Parent root = loader.load();
        Stage loginStage = new Stage();
        loginStage.setTitle("Login Bengkel Motor Jaya Abadi");
        loginStage.setScene(new Scene(root, 460, 430));
        loginStage.show();

        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.close();
    }
}
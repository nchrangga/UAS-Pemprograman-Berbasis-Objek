package main.java.controller;

import java.sql.SQLException;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.database.KendaraanDAO;
import main.java.model.*;

public class KendaraanTableController {
    @FXML private TextField noPolisiField;
    @FXML private TextField merkField;
    @FXML private TextField tipeField;
    @FXML private TextField tahunField;
    @FXML private TextField warnaField;
    @FXML private TextField kmField;
    @FXML private TextField noRangkaField;
    @FXML private TextField noMesinField;
    @FXML private ComboBox<String> jenisMotorComboBox;

    @FXML private TableView<Kendaraan> kendaraanTable;
    @FXML private TableColumn<Kendaraan, String> colNoPolisi;
    @FXML private TableColumn<Kendaraan, String> colMerk;
    @FXML private TableColumn<Kendaraan, String> colTipe;
    @FXML private TableColumn<Kendaraan, Number> colTahun;
    @FXML private TableColumn<Kendaraan, String> colWarna;
    @FXML private TableColumn<Kendaraan, Number> colKm;
    @FXML private TableColumn<Kendaraan, String> colJenisMotor;

    private final KendaraanDAO kendaraanDAO = new KendaraanDAO();
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    @FXML
    public void initialize() {
        kendaraanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        jenisMotorComboBox.setItems(FXCollections.observableArrayList("Matic", "Bebek", "Sport", "Trail"));
        jenisMotorComboBox.setValue("Matic");

        colNoPolisi.setCellValueFactory(data -> data.getValue().noPolisiProperty());
        colNoPolisi.getStyleClass().add("total-cell");
        colMerk.setCellValueFactory(data -> data.getValue().merkProperty());
        colTipe.setCellValueFactory(data -> data.getValue().tipeProperty());
        colTahun.setCellValueFactory(data -> data.getValue().tahunProperty());
        colWarna.setCellValueFactory(data -> data.getValue().warnaProperty());
        colKm.setCellValueFactory(data -> data.getValue().kmProperty());
        colKm.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format(ID_LOCALE, "%,d km", item.intValue()));
                }
            }
        });

        colJenisMotor.setCellValueFactory(data -> {
            if (data.getValue() instanceof Motor) {
                return ((Motor) data.getValue()).jenisMotorProperty();
            }
            return new SimpleStringProperty("-");
        });

        refreshTable();

        kendaraanTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal instanceof Motor) {
                Motor m = (Motor) newVal;
                noPolisiField.setText(m.getNoPolisi());
                noPolisiField.setDisable(true);
                merkField.setText(m.getMerk());
                tipeField.setText(m.getTipe());
                tahunField.setText(String.valueOf(m.getTahun()));
                warnaField.setText(m.getWarna());
                kmField.setText(String.valueOf(m.getKm()));
                noRangkaField.setText(m.getNoRangka());
                noMesinField.setText(m.getNoMesin());
                jenisMotorComboBox.setValue(m.getJenisMotor());
            }
        });
    }

    private Motor readFormFields() {
        String noPol = noPolisiField.getText().trim().toUpperCase();
        String merk = merkField.getText().trim();
        String tipe = tipeField.getText().trim();
        String warna = warnaField.getText().trim();
        String rangka = noRangkaField.getText().trim();
        String mesin = noMesinField.getText().trim();
        String jenis = jenisMotorComboBox.getValue();

        if (noPol.isEmpty() || merk.isEmpty() || tipe.isEmpty()) {
            throw new IllegalArgumentException("No Polisi, Merk, dan Tipe wajib diisi!");
        }

        int tahun = Integer.parseInt(tahunField.getText().trim());
        int km = Integer.parseInt(kmField.getText().trim());
        return new Motor(noPol, merk, tipe, tahun, warna, km, rangka, mesin, jenis);
    }

    @FXML
    private void handleSubmit() {
        try {
            Motor m = readFormFields();
            kendaraanDAO.saveKendaraan(m);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Data Motor berhasil ditambahkan.");
        } catch (Exception e) {
            showError("Gagal Simpan", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (kendaraanTable.getSelectionModel().getSelectedItem() == null) {
            showError("Pilih Data", "Pilih kendaraan dari tabel.");
            return;
        }
        try {
            Motor m = readFormFields();
            kendaraanDAO.updateKendaraan(m);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Data Motor berhasil diperbarui.");
        } catch (Exception e) {
            showError("Gagal Update", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Kendaraan selected = kendaraanTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Pilih Data", "Pilih kendaraan yang akan dihapus.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus kendaraan " + selected.getNoPolisi() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            try {
                kendaraanDAO.deleteKendaraan(selected.getNoPolisi());
                refreshTable();
                clearForm();
            } catch (SQLException e) {
                showError("Gagal Hapus", e.getMessage());
            }
        }
    }

    @FXML
    private void clearForm() {
        noPolisiField.clear();
        noPolisiField.setDisable(false);
        merkField.clear();
        tipeField.clear();
        tahunField.clear();
        warnaField.clear();
        kmField.clear();
        noRangkaField.clear();
        noMesinField.clear();
        jenisMotorComboBox.setValue("Matic");
        kendaraanTable.getSelectionModel().clearSelection();
    }

    private void refreshTable() {
        try {
            kendaraanTable.setItems(FXCollections.observableArrayList(kendaraanDAO.getAllKendaraan()));
        } catch (SQLException e) {
            showError("Database Error", e.getMessage());
        }
    }

    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.setTitle(title);
        alert.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg);
        alert.setTitle(title);
        alert.showAndWait();
    }
}
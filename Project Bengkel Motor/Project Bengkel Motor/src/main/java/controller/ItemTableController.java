package main.java.controller;

import java.sql.SQLException;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import main.java.database.ItemLayananDAO;
import main.java.model.*;

public class ItemTableController {
    @FXML private TextField kodeField;
    @FXML private TextField namaField;
    @FXML private TextField hargaField;
    @FXML private ComboBox<String> jenisComboBox;
    @FXML private VBox dynamicFormContainer;

    @FXML private TableView<ItemLayanan> itemTable;
    @FXML private TableColumn<ItemLayanan, String> colKode;
    @FXML private TableColumn<ItemLayanan, String> colNama;
    @FXML private TableColumn<ItemLayanan, String> colJenis;
    @FXML private TableColumn<ItemLayanan, Number> colHarga;
    @FXML private TableColumn<ItemLayanan, String> colInfo;

    private TextField merkField;
    private TextField stokField;
    private TextField kategoriField;
    private TextField estimasiField;

    private final ItemLayananDAO itemDAO = new ItemLayananDAO();
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    @FXML
    public void initialize() {
        itemTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        jenisComboBox.setItems(FXCollections.observableArrayList("Part", "Jasa"));
        jenisComboBox.setValue("Part");

        colKode.setCellValueFactory(data -> data.getValue().kodeProperty());
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());
        colJenis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJenisItem()));
        colHarga.setCellValueFactory(data -> data.getValue().hargaProperty());
        colHarga.getStyleClass().add("total-cell");
        colHarga.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Rp " + String.format(ID_LOCALE, "%,.0f", item.doubleValue()));
                }
            }
        });

        colInfo.setCellValueFactory(data -> {
            ItemLayanan item = data.getValue();
            if (item instanceof Part) {
                Part p = (Part) item;
                return new SimpleStringProperty("Merk: " + p.getMerk() + "  •  Stok: " + p.getStok() + " pcs");
            } else if (item instanceof Jasa) {
                Jasa j = (Jasa) item;
                return new SimpleStringProperty("Kategori: " + j.getKategori() + "  •  Estimasi: " + j.getEstimasiWaktu() + " mnt");
            }
            return new SimpleStringProperty("");
        });

        createExtraField("Part", null);
        refreshTable();

        itemTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                kodeField.setText(newVal.getKode());
                kodeField.setDisable(true);
                namaField.setText(newVal.getNama());
                hargaField.setText(String.format("%.0f", newVal.getHarga()));
                jenisComboBox.setValue(newVal.getJenisItem());
                jenisComboBox.setDisable(true);
                createExtraField(newVal.getJenisItem(), newVal);
            }
        });
    }

    @FXML
    private void handleJenisSelection() {
        if (!jenisComboBox.isDisabled()) {
            createExtraField(jenisComboBox.getValue(), null);
        }
    }

    private void createExtraField(String jenis, ItemLayanan item) {
        dynamicFormContainer.getChildren().clear();
        if ("Part".equals(jenis)) {
            merkField = new TextField();
            merkField.setPromptText("Contoh: Yamalube / AHM Oil");
            stokField = new TextField();
            stokField.setPromptText("Jumlah stok tersedia");
            if (item instanceof Part) {
                merkField.setText(((Part) item).getMerk());
                stokField.setText(String.valueOf(((Part) item).getStok()));
            }

            Label l1 = new Label("Merk Suku Cadang");
            l1.getStyleClass().add("field-label");
            Label l2 = new Label("Stok Tersedia");
            l2.getStyleClass().add("field-label");

            VBox b1 = new VBox(4, l1, merkField);
            VBox b2 = new VBox(4, l2, stokField);
            HBox.setHgrow(b1, Priority.ALWAYS);
            HBox.setHgrow(b2, Priority.ALWAYS);
            dynamicFormContainer.getChildren().add(new HBox(16, b1, b2));
        } else if ("Jasa".equals(jenis)) {
            kategoriField = new TextField();
            kategoriField.setPromptText("Contoh: Servis Ringan & Injeksi");
            estimasiField = new TextField();
            estimasiField.setPromptText("Durasi dalam menit (misal: 45)");
            if (item instanceof Jasa) {
                kategoriField.setText(((Jasa) item).getKategori());
                estimasiField.setText(String.valueOf(((Jasa) item).getEstimasiWaktu()));
            }

            Label l1 = new Label("Kategori Layanan");
            l1.getStyleClass().add("field-label");
            Label l2 = new Label("Estimasi Pengerjaan (Menit)");
            l2.getStyleClass().add("field-label");

            VBox b1 = new VBox(4, l1, kategoriField);
            VBox b2 = new VBox(4, l2, estimasiField);
            HBox.setHgrow(b1, Priority.ALWAYS);
            HBox.setHgrow(b2, Priority.ALWAYS);
            dynamicFormContainer.getChildren().add(new HBox(16, b1, b2));
        }
    }

    private ItemLayanan readFormFields() {
        String kode = kodeField.getText().trim().toUpperCase();
        String nama = namaField.getText().trim();
        double harga = Double.parseDouble(hargaField.getText().trim());
        String jenis = jenisComboBox.getValue();

        if (kode.isEmpty() || nama.isEmpty()) {
            throw new IllegalArgumentException("Kode dan Nama Item wajib diisi!");
        }

        if ("Part".equals(jenis)) {
            String merk = merkField.getText().trim();
            int stok = Integer.parseInt(stokField.getText().trim());
            return new Part(kode, nama, harga, merk, stok);
        } else {
            String kategori = kategoriField.getText().trim();
            int estimasi = Integer.parseInt(estimasiField.getText().trim());
            return new Jasa(kode, nama, harga, kategori, estimasi);
        }
    }

    @FXML
    private void handleSubmit() {
        try {
            ItemLayanan item = readFormFields();
            itemDAO.saveItem(item);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Item " + item.getJenisItem() + " berhasil disimpan.");
        } catch (Exception e) {
            showError("Gagal Simpan", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (itemTable.getSelectionModel().getSelectedItem() == null) {
            showError("Pilih Data", "Pilih item dari tabel terlebih dahulu.");
            return;
        }
        try {
            ItemLayanan item = readFormFields();
            itemDAO.updateItem(item);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Item berhasil diperbarui.");
        } catch (Exception e) {
            showError("Gagal Update", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        ItemLayanan selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Pilih Data", "Pilih item yang akan dihapus.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus item " + selected.getNama() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            try {
                itemDAO.deleteItem(selected.getKode());
                refreshTable();
                clearForm();
            } catch (SQLException e) {
                showError("Gagal Hapus", e.getMessage());
            }
        }
    }

    @FXML
    private void clearForm() {
        kodeField.clear();
        kodeField.setDisable(false);
        namaField.clear();
        hargaField.clear();
        jenisComboBox.setDisable(false);
        jenisComboBox.setValue("Part");
        createExtraField("Part", null);
        itemTable.getSelectionModel().clearSelection();
    }

    private void refreshTable() {
        try {
            itemTable.setItems(FXCollections.observableArrayList(itemDAO.getAllItem()));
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
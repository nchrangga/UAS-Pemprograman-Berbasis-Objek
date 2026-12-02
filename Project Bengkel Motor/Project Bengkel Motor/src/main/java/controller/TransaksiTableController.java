package main.java.controller;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.stage.Window;
import main.java.database.*;
import main.java.model.*;

public class TransaksiTableController implements Cetak {
    @FXML private TextField noPkbField;
    @FXML private TextField kmSaatIniField;
    @FXML private ComboBox<Kendaraan> kendaraanComboBox;
    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private ComboBox<Mekanik> mekanikComboBox;
    @FXML private ComboBox<ItemLayanan> itemComboBox;
    @FXML private TextField saranField;
    @FXML private TextField garansiField;
    @FXML private Label liveTotalLabel;
    @FXML private Label selectedItemsSummaryLabel;

    @FXML private TableView<Transaksi> transaksiTable;
    @FXML private TableColumn<Transaksi, String> colNoPkb;
    @FXML private TableColumn<Transaksi, String> colTanggal;
    @FXML private TableColumn<Transaksi, String> colKendaraan;
    @FXML private TableColumn<Transaksi, String> colCustomer;
    @FXML private TableColumn<Transaksi, String> colMekanik;
    @FXML private TableColumn<Transaksi, String> colItems;
    @FXML private TableColumn<Transaksi, String> colTotal;

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final KendaraanDAO kendaraanDAO = new KendaraanDAO();
    private final PersonDAO personDAO = new PersonDAO();
    private final ItemLayananDAO itemDAO = new ItemLayananDAO();

    private final Set<String> selectedItemCodes = new LinkedHashSet<>();
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    @FXML
    public void initialize() {
        transaksiTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setupItemDropdown();
        loadMasterComboBoxes();

        colNoPkb.setCellValueFactory(data -> data.getValue().noPKBProperty());
        colTanggal.setCellValueFactory(data -> {
            LocalDateTime dt = data.getValue().getTanggalWaktu();
            String fmt = dt != null ? dt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : "-";
            return new SimpleStringProperty(fmt);
        });
        colKendaraan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKendaraan().getNoPolisi()));
        colCustomer.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCustomer().getNama()));
        colMekanik.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMekanik().getNama()));
        colItems.setCellValueFactory(data -> {
            String joined = data.getValue().getListItem().stream()
                    .map(ItemLayanan::getNama)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(joined);
        });
        colTotal.setCellValueFactory(data -> new SimpleStringProperty(
            "Rp " + String.format(ID_LOCALE, "%,.0f", data.getValue().getGrandTotal())
        ));
        colTotal.getStyleClass().add("total-cell");

        refreshTable();

        transaksiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                noPkbField.setText(newVal.getNoPKB());
                noPkbField.setDisable(true);
                kmSaatIniField.setText(String.valueOf(newVal.getKmSaatIni()));
                saranField.setText(newVal.getSaranPerbaikan());
                garansiField.setText(newVal.getGaransi());

                for (int i = 0; i < kendaraanComboBox.getItems().size(); i++) {
                    if (kendaraanComboBox.getItems().get(i).getNoPolisi().equals(newVal.getKendaraan().getNoPolisi())) {
                        kendaraanComboBox.getSelectionModel().select(i);
                        break;
                    }
                }
                for (int i = 0; i < customerComboBox.getItems().size(); i++) {
                    if (customerComboBox.getItems().get(i).getNoCustomer().equals(newVal.getCustomer().getNoCustomer())) {
                        customerComboBox.getSelectionModel().select(i);
                        break;
                    }
                }
                for (int i = 0; i < mekanikComboBox.getItems().size(); i++) {
                    if (mekanikComboBox.getItems().get(i).getIdMekanik().equals(newVal.getMekanik().getIdMekanik())) {
                        mekanikComboBox.getSelectionModel().select(i);
                        break;
                    }
                }

                selectedItemCodes.clear();
                for (ItemLayanan chosen : newVal.getListItem()) {
                    selectedItemCodes.add(chosen.getKode());
                }
                if (!newVal.getListItem().isEmpty()) {
                    itemComboBox.setValue(newVal.getListItem().get(0));
                }
                updateButtonCellText();
                updateLiveSummary();
            }
        });
    }

    private void setupItemDropdown() {
        itemComboBox.setVisibleRowCount(7);
        itemComboBox.setPromptText("Klik untuk memilih Part & Jasa...");

        itemComboBox.setCellFactory(lv -> new ListCell<>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setMouseTransparent(true);
                setGraphic(checkBox);
                setContentDisplay(ContentDisplay.LEFT);
                setGraphicTextGap(10);

                addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
                    ItemLayanan item = getItem();
                    if (item != null) {
                        if (selectedItemCodes.contains(item.getKode())) {
                            selectedItemCodes.remove(item.getKode());
                        } else {
                            selectedItemCodes.add(item.getKode());
                        }
                        checkBox.setSelected(selectedItemCodes.contains(item.getKode()));
                        itemComboBox.setValue(item);
                        updateButtonCellText();
                        updateLiveSummary();
                        event.consume();
                    }
                });
            }

            @Override
            protected void updateItem(ItemLayanan item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.toString());
                    checkBox.setSelected(selectedItemCodes.contains(item.getKode()));
                    setGraphic(checkBox);
                }
            }
        });

        itemComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(ItemLayanan item, boolean empty) {
                super.updateItem(item, empty);
                setText(buildButtonDisplayText());
            }
        });
    }

    private String buildButtonDisplayText() {
        ObservableList<ItemLayanan> chosen = getSelectedItemsFromDropdown();
        if (chosen.isEmpty()) {
            return "Klik untuk memilih Suku Cadang (Part) & Layanan (Jasa)...";
        }
        if (chosen.size() == 1) {
            return chosen.get(0).toString();
        }
        String names = chosen.stream().map(ItemLayanan::getNama).collect(Collectors.joining(", "));
        return names + "  (" + chosen.size() + " Item Dipilih)";
    }

    private void updateButtonCellText() {
        ListCell<ItemLayanan> btnCell = (ListCell<ItemLayanan>) itemComboBox.getButtonCell();
        if (btnCell != null) {
            btnCell.setText(buildButtonDisplayText());
        }
    }

    private ObservableList<ItemLayanan> getSelectedItemsFromDropdown() {
        ObservableList<ItemLayanan> result = FXCollections.observableArrayList();
        if (itemComboBox.getItems() != null) {
            for (ItemLayanan item : itemComboBox.getItems()) {
                if (selectedItemCodes.contains(item.getKode())) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    private void updateLiveSummary() {
        ObservableList<ItemLayanan> items = getSelectedItemsFromDropdown();
        double total = items.stream().mapToDouble(ItemLayanan::getHarga).sum();

        if (liveTotalLabel != null) {
            liveTotalLabel.setText(items.size() + " Item Dipilih  •  Estimasi Total: Rp " + String.format(ID_LOCALE, "%,.0f", total));
        }
        if (selectedItemsSummaryLabel != null) {
            if (items.isEmpty()) {
                selectedItemsSummaryLabel.setText("Klik dropdown di atas untuk mencentang satu atau beberapa item servis");
            } else {
                String summary = items.stream()
                        .map(it -> it.getNama() + " (Rp " + String.format(ID_LOCALE, "%,.0f", it.getHarga()) + ")")
                        .collect(Collectors.joining("   •   "));
                selectedItemsSummaryLabel.setText(summary);
            }
        }
    }

    @FXML
    public void loadMasterComboBoxes() {
        try {
            kendaraanComboBox.setItems(FXCollections.observableArrayList(kendaraanDAO.getAllKendaraan()));
            kendaraanComboBox.getSelectionModel().selectFirst();

            customerComboBox.setItems(FXCollections.observableArrayList(personDAO.getAllCustomer()));
            customerComboBox.getSelectionModel().selectFirst();

            mekanikComboBox.setItems(FXCollections.observableArrayList(personDAO.getAllMekanik()));
            mekanikComboBox.getSelectionModel().selectFirst();

            itemComboBox.setItems(FXCollections.observableArrayList(itemDAO.getAllItem()));
            updateButtonCellText();
            updateLiveSummary();
        } catch (SQLException e) {
            showError("Database Error", e.getMessage());
        }
    }

    private Transaksi readFormFields() {
        String noPkb = noPkbField.getText().trim().toUpperCase();
        if (noPkb.isEmpty()) {
            throw new IllegalArgumentException("No PKB tidak boleh kosong!");
        }
        int km = Integer.parseInt(kmSaatIniField.getText().trim());
        Kendaraan k = kendaraanComboBox.getValue();
        Customer c = customerComboBox.getValue();
        Mekanik m = mekanikComboBox.getValue();
        ObservableList<ItemLayanan> selectedItems = getSelectedItemsFromDropdown();

        if (k == null || c == null || m == null) {
            throw new IllegalArgumentException("Kendaraan, Customer, dan Mekanik wajib dipilih!");
        }
        if (selectedItems.isEmpty()) {
            throw new IllegalArgumentException("Klik dropdown Part & Jasa lalu centang minimal 1 item!");
        }

        String saran = saranField.getText() != null && !saranField.getText().trim().isEmpty() ? saranField.getText().trim() : "-";
        String garansi = garansiField.getText() != null && !garansiField.getText().trim().isEmpty() ? garansiField.getText().trim() : "-";

        return new Transaksi(noPkb, LocalDateTime.now(), km, k, c, m, selectedItems, saran, garansi);
    }

    @FXML
    private void handleSubmit() {
        try {
            Transaksi t = readFormFields();
            transaksiDAO.saveTransaksi(t);
            loadMasterComboBoxes();
            refreshTable();
            clearForm();
            showInfo("Sukses", "Transaksi PKB " + t.getNoPKB() + " berhasil disimpan.");
        } catch (Exception e) {
            showError("Gagal Simpan Transaksi", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (transaksiTable.getSelectionModel().getSelectedItem() == null) {
            showError("Pilih Data", "Pilih transaksi yang ingin diubah.");
            return;
        }
        try {
            Transaksi t = readFormFields();
            transaksiDAO.updateTransaksi(t);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Transaksi berhasil diperbarui.");
        } catch (Exception e) {
            showError("Gagal Update", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Transaksi selected = transaksiTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Pilih Data", "Pilih transaksi yang akan dihapus.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus transaksi " + selected.getNoPKB() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            try {
                transaksiDAO.deleteTransaksi(selected.getNoPKB());
                refreshTable();
                clearForm();
            } catch (SQLException e) {
                showError("Gagal Hapus", e.getMessage());
            }
        }
    }

    @FXML
    private void clearForm() {
        noPkbField.clear();
        noPkbField.setDisable(false);
        kmSaatIniField.clear();
        saranField.clear();
        garansiField.clear();
        selectedItemCodes.clear();
        itemComboBox.setValue(null);
        updateButtonCellText();
        updateLiveSummary();
        transaksiTable.getSelectionModel().clearSelection();
    }

    @Override
    @FXML
    public void struk() {
        Transaksi selected = transaksiTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            try {
                selected = readFormFields();
            } catch (Exception e) {
                showError("Cetak Struk", "Pilih transaksi dari tabel atau isi form terlebih dahulu.");
                return;
            }
        }

        WebView webView = new WebView();
        String dynamicHtml = generateStrukHtml(selected);
        webView.getEngine().loadContent(dynamicHtml);

        Stage stage = new Stage();
        stage.setTitle("Preview Invoice PKB - " + selected.getNoPKB());

        Label previewInfo = new Label("Preview Nota Servis (" + selected.getNoPKB() + ")");
        previewInfo.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #334155;");

        Button printBtn = new Button("Print / Simpan PDF");
        printBtn.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18; -fx-background-radius: 8; -fx-cursor: hand;");
        printBtn.setOnAction(e -> printWebView(webView, stage));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(12, spacer, previewInfo, printBtn);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(12, 20, 12, 20));
        topBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");

        VBox.setVgrow(webView, Priority.ALWAYS);
        VBox layout = new VBox(topBar, webView);

        stage.setScene(new Scene(layout, 820, 680));
        stage.show();
    }

    private void printWebView(WebView webView, Window ownerWindow) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null) {
            boolean proceed = job.showPrintDialog(ownerWindow);
            if (proceed) {
                WebEngine engine = webView.getEngine();
                engine.print(job);
                job.endJob();
            }
        }
    }

    private String generateStrukHtml(Transaksi t) {
        try {
            InputStream inputStream = getClass().getResourceAsStream("/main/resources/invoice.html");
            if (inputStream == null) {
                return "<html><body><h2>Error: Template invoice.html tidak ditemukan</h2></body></html>";
            }

            String template;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                template = reader.lines().collect(Collectors.joining("\n"));
            }
            t.hitungTotal();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
            String tgl = t.getTanggalWaktu() != null ? t.getTanggalWaktu().format(formatter) : LocalDateTime.now().format(formatter);

            StringBuilder rowsBuilder = new StringBuilder();
            int no = 1;
            for (ItemLayanan item : t.getListItem()) {
                rowsBuilder.append("<tr>")
                        .append("<td>").append(no++).append("</td>")
                        .append("<td>").append(item.getKode()).append(" - ").append(item.getNama()).append("</td>")
                        .append("<td>").append(item.getJenisItem()).append("</td>")
                        .append("<td style='text-align:right;'>Rp ").append(String.format(ID_LOCALE, "%,.0f", item.getHarga())).append("</td>")
                        .append("</tr>");
            }

            template = template.replace("{{namaToko}}", TOKO);
            template = template.replace("{{alamatToko}}", ALAMAT);
            template = template.replace("{{noPKB}}", t.getNoPKB());
            template = template.replace("{{tanggal}}", tgl);
            template = template.replace("{{customer}}", t.getCustomer().getNama() + " (" + t.getCustomer().getNoCustomer() + ") - " + t.getCustomer().getNoHP());
            template = template.replace("{{kendaraan}}", t.getKendaraan().getNoPolisi() + " - " + t.getKendaraan().getMerk() + " " + t.getKendaraan().getTipe() + " [" + t.getKendaraan().getJenisKendaraan() + "]");
            template = template.replace("{{km}}", String.format(ID_LOCALE, "%,d", t.getKmSaatIni()) + " km");
            template = template.replace("{{mekanik}}", t.getMekanik().getNama() + " (" + t.getMekanik().getSpesialisasi() + ")");
            template = template.replace("{{itemRows}}", rowsBuilder.toString());
            template = template.replace("{{totalJasa}}", "Rp " + String.format(ID_LOCALE, "%,.0f", t.getTotalJasa()));
            template = template.replace("{{totalPart}}", "Rp " + String.format(ID_LOCALE, "%,.0f", t.getTotalPart()));
            template = template.replace("{{grandTotal}}", "Rp " + String.format(ID_LOCALE, "%,.0f", t.getGrandTotal()));
            template = template.replace("{{saran}}", t.getSaranPerbaikan());
            template = template.replace("{{garansi}}", t.getGaransi());

            return template;
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><h2>Gagal membuat struk HTML</h2></body></html>";
        }
    }

    private void refreshTable() {
        try {
            transaksiTable.setItems(FXCollections.observableArrayList(transaksiDAO.getAllTransaksi()));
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
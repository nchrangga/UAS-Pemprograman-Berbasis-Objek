package main.java.controller;

import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import main.java.database.PersonDAO;
import main.java.model.*;

public class PersonTableController {
    @FXML private TextField idField;
    @FXML private TextField namaField;
    @FXML private TextField noHpField;
    @FXML private TextField alamatField;
    @FXML private ComboBox<String> peranComboBox;
    @FXML private VBox dynamicFormContainer;

    @FXML private TableView<Person> personTable;
    @FXML private TableColumn<Person, String> colId;
    @FXML private TableColumn<Person, String> colNama;
    @FXML private TableColumn<Person, String> colNoHp;
    @FXML private TableColumn<Person, String> colAlamat;
    @FXML private TableColumn<Person, String> colPeran;
    @FXML private TableColumn<Person, String> colDetail;

    private TextField noCustomerField;
    private TextField emailField;
    private TextField idMekanikField;
    private TextField spesialisasiField;
    private TextField usernameField;
    private PasswordField passwordField;

    private final PersonDAO personDAO = new PersonDAO();

    @FXML
    public void initialize() {
        personTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        peranComboBox.setItems(FXCollections.observableArrayList("Customer", "Mekanik"));
        peranComboBox.setValue("Customer");

        colId.setCellValueFactory(data -> data.getValue().idProperty());
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());
        colNoHp.setCellValueFactory(data -> data.getValue().noHPProperty());
        colAlamat.setCellValueFactory(data -> data.getValue().alamatProperty());
        colPeran.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPeran()));
        colDetail.setCellValueFactory(data -> {
            Person p = data.getValue();
            if (p instanceof Customer) {
                Customer c = (Customer) p;
                return new SimpleStringProperty("No Cust: " + c.getNoCustomer() + "  •  Email: " + c.getEmail());
            } else if (p instanceof Mekanik) {
                Mekanik m = (Mekanik) p;
                return new SimpleStringProperty("ID Mek: " + m.getIdMekanik() + "  •  User: " + m.getUsername() + "  •  Spesialis: " + m.getSpesialisasi());
            }
            return new SimpleStringProperty("");
        });

        createExtraField("Customer", null);
        refreshTable();

        personTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                idField.setText(newVal.getId());
                idField.setDisable(true);
                namaField.setText(newVal.getNama());
                noHpField.setText(newVal.getNoHP());
                alamatField.setText(newVal.getAlamat());
                peranComboBox.setValue(newVal.getPeran());
                peranComboBox.setDisable(true);
                createExtraField(newVal.getPeran(), newVal);
            }
        });
    }

    @FXML
    private void handlePeranSelection() {
        if (!peranComboBox.isDisabled()) {
            createExtraField(peranComboBox.getValue(), null);
        }
    }

    private void createExtraField(String peran, Person p) {
        dynamicFormContainer.getChildren().clear();
        if ("Customer".equals(peran)) {
            noCustomerField = new TextField();
            noCustomerField.setPromptText("Contoh: CUST-02");
            emailField = new TextField();
            emailField.setPromptText("Contoh: pelanggan@email.com");
            if (p instanceof Customer) {
                noCustomerField.setText(((Customer) p).getNoCustomer());
                emailField.setText(((Customer) p).getEmail());
            }

            Label l1 = new Label("No. Customer");
            l1.getStyleClass().add("field-label");
            Label l2 = new Label("Email Customer");
            l2.getStyleClass().add("field-label");

            VBox b1 = new VBox(4, l1, noCustomerField);
            VBox b2 = new VBox(4, l2, emailField);
            HBox.setHgrow(b1, Priority.ALWAYS);
            HBox.setHgrow(b2, Priority.ALWAYS);
            dynamicFormContainer.getChildren().add(new HBox(16, b1, b2));
        } else if ("Mekanik".equals(peran)) {
            idMekanikField = new TextField();
            idMekanikField.setPromptText("Contoh: MK-02");
            spesialisasiField = new TextField();
            spesialisasiField.setPromptText("Contoh: Mesin & Injeksi");
            usernameField = new TextField();
            usernameField.setPromptText("Masukkan username bebas");
            passwordField = new PasswordField();
            passwordField.setPromptText("Masukkan password bebas");

            if (p instanceof Mekanik) {
                Mekanik m = (Mekanik) p;
                idMekanikField.setText(m.getIdMekanik());
                spesialisasiField.setText(m.getSpesialisasi());
                usernameField.setText(m.getUsername());
                passwordField.setText(m.getPassword());
            }

            Label l1 = new Label("ID Mekanik");
            l1.getStyleClass().add("field-label");
            Label l2 = new Label("Spesialisasi");
            l2.getStyleClass().add("field-label");
            Label l3 = new Label("Username Login");
            l3.getStyleClass().add("field-label");
            Label l4 = new Label("Password Login");
            l4.getStyleClass().add("field-label");

            VBox b1 = new VBox(4, l1, idMekanikField);
            VBox b2 = new VBox(4, l2, spesialisasiField);
            VBox b3 = new VBox(4, l3, usernameField);
            VBox b4 = new VBox(4, l4, passwordField);
            HBox.setHgrow(b1, Priority.ALWAYS);
            HBox.setHgrow(b2, Priority.ALWAYS);
            HBox.setHgrow(b3, Priority.ALWAYS);
            HBox.setHgrow(b4, Priority.ALWAYS);
            dynamicFormContainer.getChildren().add(new HBox(16, b1, b2, b3, b4));
        }
    }

    private Person readFormFields() {
        String id = idField.getText().trim();
        String nama = namaField.getText().trim();
        String noHp = noHpField.getText().trim();
        String alamat = alamatField.getText().trim();
        String peran = peranComboBox.getValue();

        if (id.isEmpty() || nama.isEmpty() || noHp.isEmpty() || alamat.isEmpty()) {
            throw new IllegalArgumentException("Semua field dasar wajib diisi!");
        }

        if ("Customer".equals(peran)) {
            Customer c = new Customer(id, nama, noHp, alamat, noCustomerField.getText().trim(), emailField.getText().trim());
            if (!c.validate()) {
                throw new IllegalArgumentException("Format No HP (8-15 digit) atau Email Customer tidak valid!");
            }
            return c;
        } else {
            Mekanik m = new Mekanik(
                id,
                nama,
                noHp,
                alamat,
                idMekanikField.getText().trim(),
                spesialisasiField.getText().trim(),
                usernameField.getText().trim(),
                passwordField.getText()
            );
            if (!m.validate()) {
                throw new IllegalArgumentException("ID Mekanik, Username Login, dan Password Login wajib diisi!");
            }
            return m;
        }
    }

    @FXML
    private void handleSubmit() {
        try {
            Person p = readFormFields();
            personDAO.savePerson(p);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Data " + p.getPeran() + " berhasil disimpan.");
        } catch (Exception e) {
            showError("Gagal Simpan", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (personTable.getSelectionModel().getSelectedItem() == null) {
            showError("Pilih Data", "Pilih baris pada tabel terlebih dahulu.");
            return;
        }
        try {
            Person p = readFormFields();
            personDAO.updatePerson(p);
            refreshTable();
            clearForm();
            showInfo("Sukses", "Data berhasil diperbarui.");
        } catch (Exception e) {
            showError("Gagal Update", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Person selected = personTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Pilih Data", "Pilih baris yang akan dihapus.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus data " + selected.getNama() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            try {
                personDAO.deletePerson(selected.getId());
                refreshTable();
                clearForm();
            } catch (SQLException e) {
                showError("Gagal Hapus", e.getMessage());
            }
        }
    }

    @FXML
    private void clearForm() {
        idField.clear();
        idField.setDisable(false);
        namaField.clear();
        noHpField.clear();
        alamatField.clear();
        peranComboBox.setDisable(false);
        peranComboBox.setValue("Customer");
        createExtraField("Customer", null);
        personTable.getSelectionModel().clearSelection();
    }

    private void refreshTable() {
        try {
            personTable.setItems(FXCollections.observableArrayList(personDAO.getAllPerson()));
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
package main.java.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class UserLogin {
    private final IntegerProperty idUser = new SimpleIntegerProperty();
    private final StringProperty namaLengkap = new SimpleStringProperty();
    private final StringProperty spesialisasi = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();

    public UserLogin(int idUser, String namaLengkap, String spesialisasi, String email, String password) {
        this.idUser.set(idUser);
        this.namaLengkap.set(namaLengkap);
        this.spesialisasi.set(spesialisasi);
        this.email.set(email);
        this.password.set(password);
    }

    public IntegerProperty idUserProperty() { return idUser; }
    public int getIdUser() { return idUser.get(); }

    public StringProperty namaLengkapProperty() { return namaLengkap; }
    public String getNamaLengkap() { return namaLengkap.get(); }

    public StringProperty spesialisasiProperty() { return spesialisasi; }
    public String getSpesialisasi() { return spesialisasi.get(); }

    public StringProperty emailProperty() { return email; }
    public String getEmail() { return email.get(); }

    public StringProperty passwordProperty() { return password; }
    public String getPassword() { return password.get(); }
}
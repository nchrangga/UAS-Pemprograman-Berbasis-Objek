package main.java.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Mekanik extends Person {
    private final StringProperty idMekanik = new SimpleStringProperty();
    private final StringProperty spesialisasi = new SimpleStringProperty();
    private final StringProperty username = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();

    public Mekanik(String id, String nama, String noHP, String alamat, String idMekanik, String spesialisasi, String username, String password) {
        super(id, nama, noHP, alamat);
        setIdMekanik(idMekanik);
        setSpesialisasi(spesialisasi);
        setUsername(username);
        setPassword(password);
    }

    public StringProperty idMekanikProperty() { return idMekanik; }
    public String getIdMekanik() { return idMekanik.get(); }
    public void setIdMekanik(String value) { idMekanik.set(value); }

    public StringProperty spesialisasiProperty() { return spesialisasi; }
    public String getSpesialisasi() { return spesialisasi.get(); }
    public void setSpesialisasi(String value) { spesialisasi.set(value); }

    public StringProperty usernameProperty() { return username; }
    public String getUsername() { return username.get(); }
    public void setUsername(String value) { username.set(value); }

    public StringProperty passwordProperty() { return password; }
    public String getPassword() { return password.get(); }
    public void setPassword(String value) { password.set(value); }

    @Override
    public String getPeran() {
        return "Mekanik";
    }

    @Override
    public boolean validate() {
        if (getIdMekanik() == null || getIdMekanik().trim().isEmpty()) return false;
        if (getUsername() == null || getUsername().trim().isEmpty()) return false;
        return getPassword() != null && !getPassword().trim().isEmpty();
    }

    @Override
    public String toString() {
        return getIdMekanik() + " - " + getNama() + " [" + getSpesialisasi() + "]";
    }
}
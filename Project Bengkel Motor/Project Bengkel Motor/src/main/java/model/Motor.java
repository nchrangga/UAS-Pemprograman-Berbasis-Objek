package main.java.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Motor extends Kendaraan {
    private final StringProperty jenisMotor = new SimpleStringProperty();

    public Motor(String noPolisi, String merk, String tipe, int tahun,
                 String warna, int km, String noRangka, String noMesin,
                 String jenisMotor) {
        super(noPolisi, merk, tipe, tahun, warna, km, noRangka, noMesin);
        setJenisMotor(jenisMotor);
    }

    public StringProperty jenisMotorProperty() { return jenisMotor; }
    public String getJenisMotor() { return jenisMotor.get(); }
    public void setJenisMotor(String value) { jenisMotor.set(value); }

    @Override
    public String getJenisKendaraan() {
        return "Motor";
    }

    @Override
    public String toString() {
        return getNoPolisi() + " - " + getMerk() + " " + getTipe() + " (" + getJenisMotor() + ")";
    }
}
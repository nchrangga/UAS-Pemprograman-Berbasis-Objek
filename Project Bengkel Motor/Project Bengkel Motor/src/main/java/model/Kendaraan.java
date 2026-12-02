package main.java.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class Kendaraan {
    private final StringProperty noPolisi = new SimpleStringProperty();
    private final StringProperty merk = new SimpleStringProperty();
    private final StringProperty tipe = new SimpleStringProperty();
    private final IntegerProperty tahun = new SimpleIntegerProperty();
    private final StringProperty warna = new SimpleStringProperty();
    private final IntegerProperty km = new SimpleIntegerProperty();
    private final StringProperty noRangka = new SimpleStringProperty();
    private final StringProperty noMesin = new SimpleStringProperty();

    public Kendaraan(String noPolisi, String merk, String tipe, int tahun,
                     String warna, int km, String noRangka, String noMesin) {
        setNoPolisi(noPolisi);
        setMerk(merk);
        setTipe(tipe);
        setTahun(tahun);
        setWarna(warna);
        setKm(km);
        setNoRangka(noRangka);
        setNoMesin(noMesin);
    }

    public abstract String getJenisKendaraan();

    public StringProperty noPolisiProperty() { return noPolisi; }
    public String getNoPolisi() { return noPolisi.get(); }
    public void setNoPolisi(String value) { noPolisi.set(value); }

    public StringProperty merkProperty() { return merk; }
    public String getMerk() { return merk.get(); }
    public void setMerk(String value) { merk.set(value); }

    public StringProperty tipeProperty() { return tipe; }
    public String getTipe() { return tipe.get(); }
    public void setTipe(String value) { tipe.set(value); }

    public IntegerProperty tahunProperty() { return tahun; }
    public int getTahun() { return tahun.get(); }
    public void setTahun(int value) {
        if (value < 1900) throw new IllegalArgumentException("Tahun tidak valid: " + value);
        tahun.set(value);
    }

    public StringProperty warnaProperty() { return warna; }
    public String getWarna() { return warna.get(); }
    public void setWarna(String value) { warna.set(value); }

    public IntegerProperty kmProperty() { return km; }
    public int getKm() { return km.get(); }
    public void setKm(int value) {
        if (value < 0) throw new IllegalArgumentException("KM tidak boleh negatif: " + value);
        km.set(value);
    }

    public StringProperty noRangkaProperty() { return noRangka; }
    public String getNoRangka() { return noRangka.get(); }
    public void setNoRangka(String value) { noRangka.set(value); }

    public StringProperty noMesinProperty() { return noMesin; }
    public String getNoMesin() { return noMesin.get(); }
    public void setNoMesin(String value) { noMesin.set(value); }

    @Override
    public String toString() {
        return getNoPolisi() + " - " + getMerk() + " " + getTipe();
    }
}
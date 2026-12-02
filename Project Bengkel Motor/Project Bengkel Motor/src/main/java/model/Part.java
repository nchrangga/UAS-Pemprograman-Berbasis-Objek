package main.java.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Part extends ItemLayanan {
    private final StringProperty merk = new SimpleStringProperty();
    private final IntegerProperty stok = new SimpleIntegerProperty();

    public Part(String kode, String nama, double harga, String merk, int stok) {
        super(kode, nama, harga);
        setMerk(merk);
        setStok(stok);
    }

    public StringProperty merkProperty() { return merk; }
    public String getMerk() { return merk.get(); }
    public void setMerk(String value) { merk.set(value); }

    public IntegerProperty stokProperty() { return stok; }
    public int getStok() { return stok.get(); }
    public void setStok(int value) {
        if (value < 0) throw new IllegalArgumentException("Stok tidak boleh negatif: " + value);
        stok.set(value);
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        if (jumlah > getStok()) throw new IllegalArgumentException("Stok " + getNama() + " tidak cukup (sisa " + getStok() + ")");
        setStok(getStok() - jumlah);
    }

    @Override
    public String getJenisItem() {
        return "Part";
    }

    @Override
    public String toString() {
        return "[Part] " + getKode() + " - " + getNama() + " (" + getMerk() + ") | Stok: " + getStok() + " | Rp " + String.format("%,.0f", getHarga());
    }
}
package main.java.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Jasa extends ItemLayanan {
    private final StringProperty kategori = new SimpleStringProperty();
    private final IntegerProperty estimasiWaktu = new SimpleIntegerProperty();

    public Jasa(String kode, String nama, double harga, String kategori, int estimasiWaktu) {
        super(kode, nama, harga);
        setKategori(kategori);
        setEstimasiWaktu(estimasiWaktu);
    }

    public StringProperty kategoriProperty() { return kategori; }
    public String getKategori() { return kategori.get(); }
    public void setKategori(String value) { kategori.set(value); }

    public IntegerProperty estimasiWaktuProperty() { return estimasiWaktu; }
    public int getEstimasiWaktu() { return estimasiWaktu.get(); }
    public void setEstimasiWaktu(int value) {
        if (value < 0) throw new IllegalArgumentException("Estimasi waktu tidak boleh negatif: " + value);
        estimasiWaktu.set(value);
    }

    @Override
    public String getJenisItem() {
        return "Jasa";
    }

    @Override
    public String toString() {
        return "[Jasa] " + getKode() + " - " + getNama() + " (" + getEstimasiWaktu() + " mnt) | Rp " + String.format("%,.0f", getHarga());
    }
}
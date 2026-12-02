package main.java.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class ItemLayanan {
    private final StringProperty kode = new SimpleStringProperty();
    private final StringProperty nama = new SimpleStringProperty();
    private final DoubleProperty harga = new SimpleDoubleProperty();

    public ItemLayanan(String kode, String nama, double harga) {
        setKode(kode);
        setNama(nama);
        setHarga(harga);
    }

    public abstract String getJenisItem();

    public StringProperty kodeProperty() { return kode; }
    public String getKode() { return kode.get(); }
    public void setKode(String value) { kode.set(value); }

    public StringProperty namaProperty() { return nama; }
    public String getNama() { return nama.get(); }
    public void setNama(String value) { nama.set(value); }

    public DoubleProperty hargaProperty() { return harga; }
    public double getHarga() { return harga.get(); }
    public void setHarga(double value) {
        if (value < 0) throw new IllegalArgumentException("Harga tidak boleh negatif: " + value);
        harga.set(value);
    }

    @Override
    public String toString() {
        return getKode() + " - " + getNama() + " (Rp " + String.format("%,.0f", getHarga()) + ")";
    }
}
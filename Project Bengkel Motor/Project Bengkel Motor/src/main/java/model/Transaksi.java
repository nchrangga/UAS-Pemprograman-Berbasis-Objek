package main.java.model;

import java.time.LocalDateTime;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Transaksi {
    private final StringProperty noPKB = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> tanggalWaktu = new SimpleObjectProperty<>();
    private final IntegerProperty kmSaatIni = new SimpleIntegerProperty();
    private final ObjectProperty<Kendaraan> kendaraan = new SimpleObjectProperty<>();
    private final ObjectProperty<Customer> customer = new SimpleObjectProperty<>();
    private final ObjectProperty<Mekanik> mekanik = new SimpleObjectProperty<>();
    private final ObjectProperty<ObservableList<ItemLayanan>> listItem = new SimpleObjectProperty<>(FXCollections.observableArrayList());
    private final StringProperty saranPerbaikan = new SimpleStringProperty();
    private final StringProperty garansi = new SimpleStringProperty();
    private final DoubleProperty totalJasa = new SimpleDoubleProperty();
    private final DoubleProperty totalPart = new SimpleDoubleProperty();
    private final DoubleProperty grandTotal = new SimpleDoubleProperty();

    public Transaksi(String noPKB, LocalDateTime tanggalWaktu, int kmSaatIni,
                     Kendaraan kendaraan, Customer customer, Mekanik mekanik,
                     ObservableList<ItemLayanan> listItem, String saranPerbaikan, String garansi) {
        setNoPKB(noPKB);
        setTanggalWaktu(tanggalWaktu);
        setKmSaatIni(kmSaatIni);
        setKendaraan(kendaraan);
        setCustomer(customer);
        setMekanik(mekanik);
        setListItem(listItem != null ? listItem : FXCollections.observableArrayList());
        setSaranPerbaikan(saranPerbaikan);
        setGaransi(garansi);
        hitungTotal();
    }

    public void addItem(ItemLayanan item) {
        listItem.get().add(item);
        hitungTotal();
    }

    public double hitungTotal() {
        double jasa = 0;
        double part = 0;
        if (listItem.get() != null) {
            for (ItemLayanan item : listItem.get()) {
                if (item instanceof Jasa) {
                    jasa += item.getHarga();
                } else if (item instanceof Part) {
                    part += item.getHarga();
                }
            }
        }
        setTotalJasa(jasa);
        setTotalPart(part);
        setGrandTotal(jasa + part);
        return getGrandTotal();
    }

    public StringProperty noPKBProperty() { return noPKB; }
    public String getNoPKB() { return noPKB.get(); }
    public void setNoPKB(String value) { noPKB.set(value); }

    public ObjectProperty<LocalDateTime> tanggalWaktuProperty() { return tanggalWaktu; }
    public LocalDateTime getTanggalWaktu() { return tanggalWaktu.get(); }
    public void setTanggalWaktu(LocalDateTime value) { tanggalWaktu.set(value); }

    public IntegerProperty kmSaatIniProperty() { return kmSaatIni; }
    public int getKmSaatIni() { return kmSaatIni.get(); }
    public void setKmSaatIni(int value) {
        if (value < 0) throw new IllegalArgumentException("KM tidak boleh negatif: " + value);
        kmSaatIni.set(value);
    }

    public ObjectProperty<Kendaraan> kendaraanProperty() { return kendaraan; }
    public Kendaraan getKendaraan() { return kendaraan.get(); }
    public void setKendaraan(Kendaraan value) { kendaraan.set(value); }

    public ObjectProperty<Customer> customerProperty() { return customer; }
    public Customer getCustomer() { return customer.get(); }
    public void setCustomer(Customer value) { customer.set(value); }

    public ObjectProperty<Mekanik> mekanikProperty() { return mekanik; }
    public Mekanik getMekanik() { return mekanik.get(); }
    public void setMekanik(Mekanik value) { mekanik.set(value); }

    public ObjectProperty<ObservableList<ItemLayanan>> listItemProperty() { return listItem; }
    public ObservableList<ItemLayanan> getListItem() { return listItem.get(); }
    public void setListItem(ObservableList<ItemLayanan> value) {
        listItem.set(value);
        hitungTotal();
    }

    public StringProperty saranPerbaikanProperty() { return saranPerbaikan; }
    public String getSaranPerbaikan() { return saranPerbaikan.get(); }
    public void setSaranPerbaikan(String value) { saranPerbaikan.set(value); }

    public StringProperty garansiProperty() { return garansi; }
    public String getGaransi() { return garansi.get(); }
    public void setGaransi(String value) { garansi.set(value); }

    public DoubleProperty totalJasaProperty() { return totalJasa; }
    public double getTotalJasa() { return totalJasa.get(); }
    public void setTotalJasa(double value) { totalJasa.set(value); }

    public DoubleProperty totalPartProperty() { return totalPart; }
    public double getTotalPart() { return totalPart.get(); }
    public void setTotalPart(double value) { totalPart.set(value); }

    public DoubleProperty grandTotalProperty() { return grandTotal; }
    public double getGrandTotal() { return grandTotal.get(); }
    public void setGrandTotal(double value) { grandTotal.set(value); }
}
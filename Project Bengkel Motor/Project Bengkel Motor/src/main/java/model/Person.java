package main.java.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class Person {
    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty nama = new SimpleStringProperty();
    private final StringProperty noHP = new SimpleStringProperty();
    private final StringProperty alamat = new SimpleStringProperty();

    public Person(String id, String nama, String noHP, String alamat) {
        setId(id);
        setNama(nama);
        setNoHP(noHP);
        setAlamat(alamat);
    }

    public abstract String getPeran();
    public abstract boolean validate();

    public StringProperty idProperty() { return id; }
    public String getId() { return id.get(); }
    public void setId(String value) { id.set(value); }

    public StringProperty namaProperty() { return nama; }
    public String getNama() { return nama.get(); }
    public void setNama(String value) { nama.set(value); }

    public StringProperty noHPProperty() { return noHP; }
    public String getNoHP() { return noHP.get(); }
    public void setNoHP(String value) { noHP.set(value); }

    public StringProperty alamatProperty() { return alamat; }
    public String getAlamat() { return alamat.get(); }
    public void setAlamat(String value) { alamat.set(value); }

    @Override
    public String toString() {
        return getNama() + " (" + getPeran() + ")";
    }
}
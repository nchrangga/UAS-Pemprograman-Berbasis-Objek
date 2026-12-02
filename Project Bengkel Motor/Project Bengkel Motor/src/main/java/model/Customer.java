package main.java.model;

import java.util.regex.Pattern;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Customer extends Person {
    private final StringProperty noCustomer = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();

    public Customer(String id, String nama, String noHP, String alamat, String noCustomer, String email) {
        super(id, nama, noHP, alamat);
        setNoCustomer(noCustomer);
        setEmail(email);
    }

    public StringProperty noCustomerProperty() { return noCustomer; }
    public String getNoCustomer() { return noCustomer.get(); }
    public void setNoCustomer(String value) { noCustomer.set(value); }

    public StringProperty emailProperty() { return email; }
    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }

    @Override
    public String getPeran() {
        return "Customer";
    }

    @Override
    public boolean validate() {
        final String EMAIL_REGEX = "^[a-zA-Z0-9_!#$%&'*+/=?{|}~^-]+(?:\\.[a-zA-Z0-9_!#$%&'*+/=?{|}~^-]+)*@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$";
        if (getNoHP() == null || !getNoHP().matches("\\d{8,15}")) return false;
        if (getEmail() == null || !Pattern.compile(EMAIL_REGEX).matcher(getEmail()).matches()) return false;
        return getNoCustomer() != null && !getNoCustomer().trim().isEmpty();
    }

    @Override
    public String toString() {
        return getNoCustomer() + " - " + getNama() + " (" + getNoHP() + ")";
    }
}
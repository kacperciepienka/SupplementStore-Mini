package pl.kacper;

import lombok.*;

@EqualsAndHashCode
@Getter

public class Customer {
    @Setter
    private String login;
    @Setter
    private String name;
    @Setter
    private String sureName;
    private String password;

    public Customer(String login, String name, String sureName, String password) {
        this.login = login;
        this.name = name;
        this.sureName = sureName;
        this.password = passwordSetMethod(password);
    }

    public String passwordSetMethod(String password) {
        if (password == null || password.length() < 8) {
            throw new PasswordException("Hasło musi mieć przynajmniej 8 znaków");
        }

        return password;
    }

    @Override
    public String toString() {
        return  "Login:     -> " + this.login + "\n" +
                "Imię:      -> " + this.name + "\n" +
                "Nazwisko:  -> " + this.sureName + "\n" +
                "------------------------";
    }
}

package models;

import observer.TrainObserver;

public class User implements TrainObserver{
    private String name;
    private String surname;
    private static int count = 0;
    private int id;

    public User(String name, String surname) {
        this.name = name;
        this.surname = surname;
        this.id = count++;
    }

    public String getFullName() {
        return name + " " + surname;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("| %-3s | %-25s | %-25s |\n", id, name, surname);
    }

    @Override
    public void update(String msg) {
        System.out.println("  User " + getFullName() + " has been notified: " + msg);
    }
}

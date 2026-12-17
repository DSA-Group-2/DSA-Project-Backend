package edu.upc.dsa.domain.models;

public class Foro {
    private String message;
    private String user;
    private String date;

    public Foro() {
    }

    public Foro(String message, String user, String date) {
        this.message = message;
        this.user = user;
        this.date = date;
    }

    public String getMessage() {
        return message;
    }

    public String getUser() {
        return user;
    }

    public String getDate() {
        return date;
    }
}

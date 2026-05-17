package com.hit.client.model;

import util.Date;
import util.Time;
import java.io.Serializable;

public class Concert implements Serializable {
    private Long id;
    private String name;
    private String artist;
    private String country;
    private String city;
    private Date date;
    private Time time;
    private double price;

    public Concert(Long id, String name, String artist, String country, String city, Date date, Time time, double price) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.country = country;
        this.city = city;
        this.date = date;
        this.time = time;
        this.price = price;
    }

    // Getters
    public Long getId() { return id; }

    public String getName() { return name; }

    public String getArtist() { return artist; }

    public String getCountry() { return country; }

    public String getCity() { return city; }

    public Date getDate() { return date; }

    public Time getTime() { return time; }

    public double getPrice() { return price; }

    @Override
    public String toString() {
        return artist + " - " + name + " (" + city + ", " + country + ") | Price: $" + price;
    }
}
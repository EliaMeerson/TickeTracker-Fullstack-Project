package com.hit.dm;

import util.Date;
import util.Time;
import java.io.Serializable;

public class Concert implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String name;
    private String artist;
    private String country;
    private String city;
    private Date date;
    private Time time;
    private double price;

    // Builder with an ID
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

    //Builder without an ID
    public Concert(String name, String artist, String country, String city, Date date, Time time, double price) {
        this.id = null;
        this.name = name;
        this.artist = artist;
        this.country = country;
        this.city = city;
        this.date = date;
        this.time = time;
        this.price = price;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getCountry() { return country; }

    public String getCity() { return city; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return "Concert{id=" + id + ", name='" + name + "', artist='" + artist + "', country='" + country + "', city='" + city + "'}";
    }
}
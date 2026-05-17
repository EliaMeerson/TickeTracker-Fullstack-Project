package util;

import java.io.Serializable;

public class Time implements Serializable {
    private static final long serialVersionUID = 1L;

    private int hours;
    private int minutes;

    public Time(int hours, int minutes) {
        this.hours = hours;
        this.minutes = minutes;
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d", hours, minutes);
    }
}
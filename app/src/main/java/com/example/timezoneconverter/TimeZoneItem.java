package com.example.timezoneconverter;

public class TimeZoneItem {
    public String zoneId;
    public String displayName;
    public String city;
    public boolean isFavorite;

    public TimeZoneItem(String zoneId, String displayName, String city) {
        this.zoneId = zoneId;
        this.displayName = displayName;
        this.city = city;
        this.isFavorite = false;
    }
}
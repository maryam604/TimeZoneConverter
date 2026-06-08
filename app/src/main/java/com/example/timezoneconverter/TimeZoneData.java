package com.example.timezoneconverter;

import java.util.ArrayList;
import java.util.List;

public class TimeZoneData {

    public static List<TimeZoneItem> getPopularZones() {
        List<TimeZoneItem> list = new ArrayList<>();
        list.add(new TimeZoneItem("UTC", "UTC", "Universal"));
        list.add(new TimeZoneItem("America/New_York", "EST/EDT", "New York"));
        list.add(new TimeZoneItem("America/Los_Angeles", "PST/PDT", "Los Angeles"));
        list.add(new TimeZoneItem("America/Chicago", "CST/CDT", "Chicago"));
        list.add(new TimeZoneItem("America/Toronto", "EST/EDT", "Toronto"));
        list.add(new TimeZoneItem("America/Vancouver", "PST/PDT", "Vancouver"));
        list.add(new TimeZoneItem("America/Sao_Paulo", "BRT", "São Paulo"));
        list.add(new TimeZoneItem("Europe/London", "GMT/BST", "London"));
        list.add(new TimeZoneItem("Europe/Paris", "CET/CEST", "Paris"));
        list.add(new TimeZoneItem("Europe/Berlin", "CET/CEST", "Berlin"));
        list.add(new TimeZoneItem("Europe/Moscow", "MSK", "Moscow"));
        list.add(new TimeZoneItem("Europe/Istanbul", "TRT", "Istanbul"));
        list.add(new TimeZoneItem("Africa/Cairo", "EET", "Cairo"));
        list.add(new TimeZoneItem("Africa/Lagos", "WAT", "Lagos"));
        list.add(new TimeZoneItem("Asia/Dubai", "GST", "Dubai"));
        list.add(new TimeZoneItem("Asia/Karachi", "PKT", "Islamabad"));
        list.add(new TimeZoneItem("Asia/Kolkata", "IST", "Mumbai/Delhi"));
        list.add(new TimeZoneItem("Asia/Dhaka", "BST", "Dhaka"));
        list.add(new TimeZoneItem("Asia/Bangkok", "ICT", "Bangkok"));
        list.add(new TimeZoneItem("Asia/Singapore", "SGT", "Singapore"));
        list.add(new TimeZoneItem("Asia/Shanghai", "CST", "Shanghai"));
        list.add(new TimeZoneItem("Asia/Tokyo", "JST", "Tokyo"));
        list.add(new TimeZoneItem("Asia/Seoul", "KST", "Seoul"));
        list.add(new TimeZoneItem("Australia/Sydney", "AEST", "Sydney"));
        list.add(new TimeZoneItem("Australia/Melbourne", "AEST", "Melbourne"));
        list.add(new TimeZoneItem("Pacific/Auckland", "NZST", "Auckland"));
        list.add(new TimeZoneItem("Pacific/Honolulu", "HST", "Honolulu"));
        return list;
    }

    public static String[] getDisplayNames() {
        List<TimeZoneItem> zones = getPopularZones();
        String[] names = new String[zones.size()];
        for (int i = 0; i < zones.size(); i++) {
            names[i] = zones.get(i).city + " (" + zones.get(i).displayName + ")";
        }
        return names;
    }
}
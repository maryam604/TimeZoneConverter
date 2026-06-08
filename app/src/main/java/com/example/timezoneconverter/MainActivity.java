package com.example.timezoneconverter;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    private TextView tvLocalTime, tvLocalDate, tvLocalZone, tvResult;
    private Spinner spinnerFrom, spinnerTo;
    private TextInputEditText etTime;
    private LinearLayout layoutZones;
    private final List<TimeZoneItem> addedZones = new ArrayList<>();
    private FavoritesManager favoritesManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<TimeZoneItem> allZones = TimeZoneData.getPopularZones();

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            updateLocalClock();
            updateZoneCards();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        favoritesManager = new FavoritesManager(this);

        tvLocalTime = findViewById(R.id.tvLocalTime);
        tvLocalDate = findViewById(R.id.tvLocalDate);
        tvLocalZone = findViewById(R.id.tvLocalZone);
        tvResult    = findViewById(R.id.tvResult);
        etTime      = findViewById(R.id.etTime);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo   = findViewById(R.id.spinnerTo);
        layoutZones = findViewById(R.id.layoutZones);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item,
                TimeZoneData.getDisplayNames());
        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(spinnerAdapter);
        spinnerTo.setAdapter(spinnerAdapter);
        spinnerFrom.setSelection(getLocalZoneIndex());
        spinnerTo.setSelection(0);

        findViewById(R.id.btnConvert).setOnClickListener(v -> convertTime());
        findViewById(R.id.btnAddZone).setOnClickListener(v -> showAddZoneDialog());
        findViewById(R.id.tvFavorites).setOnClickListener(v ->
                startActivity(new Intent(this, FavoritesActivity.class)));

        addDefaultZones();
        handler.post(clockTick);
    }

    private void addDefaultZones() {
        String[] defaults = {
                "America/New_York", "Europe/London",
                "Asia/Dubai", "Asia/Tokyo"
        };
        for (String zoneId : defaults) {
            for (TimeZoneItem zone : allZones) {
                if (zone.zoneId.equals(zoneId)) {
                    TimeZoneItem item = new TimeZoneItem(
                            zone.zoneId, zone.displayName, zone.city);
                    item.isFavorite = favoritesManager.isFavorite(zone.zoneId);
                    addedZones.add(item);
                    break;
                }
            }
        }
        renderAllZoneCards();
    }

    private void renderAllZoneCards() {
        layoutZones.removeAllViews();
        for (int i = 0; i < addedZones.size(); i++) {
            addZoneCard(addedZones.get(i));
        }
    }

    private void addZoneCard(TimeZoneItem item) {
        View card = LayoutInflater.from(this)
                .inflate(R.layout.item_timezone, layoutZones, false);

        TextView tvName    = card.findViewById(R.id.tvZoneName);
        TextView tvCity    = card.findViewById(R.id.tvZoneCity);
        TextView tvOffset  = card.findViewById(R.id.tvZoneOffset);
        TextView tvTime    = card.findViewById(R.id.tvZoneTime);
        TextView tvDate    = card.findViewById(R.id.tvZoneDate);
        Button btnFavorite = card.findViewById(R.id.btnFavorite);
        Button btnRemove   = card.findViewById(R.id.btnRemove);

        tvName.setText(item.displayName);
        tvCity.setText(item.city);

        TimeZone tz = TimeZone.getTimeZone(item.zoneId);
        int offsetMs  = tz.getOffset(System.currentTimeMillis());
        int offsetHrs = offsetMs / 3600000;
        int offsetMin = Math.abs((offsetMs % 3600000) / 60000);
        tvOffset.setText(String.format(Locale.getDefault(),
                "UTC%+d:%02d", offsetHrs, offsetMin));

        updateCardTime(tvTime, tvDate, tz);

        btnFavorite.setText(item.isFavorite ? "★" : "⭐");
        btnFavorite.setOnClickListener(v -> {
            item.isFavorite = !item.isFavorite;
            if (item.isFavorite) {
                favoritesManager.addFavorite(item.zoneId);
                Toast.makeText(this, item.city + " added to favorites!",
                        Toast.LENGTH_SHORT).show();
            } else {
                favoritesManager.removeFavorite(item.zoneId);
            }
            btnFavorite.setText(item.isFavorite ? "★" : "⭐");
        });

        btnRemove.setOnClickListener(v -> {
            addedZones.remove(item);
            renderAllZoneCards();
        });

        layoutZones.addView(card);
    }

    private void updateCardTime(TextView tvTime, TextView tvDate, TimeZone tz) {
        Date now = new Date();
        SimpleDateFormat timeFmt =
                new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        SimpleDateFormat dateFmt =
                new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
        timeFmt.setTimeZone(tz);
        dateFmt.setTimeZone(tz);
        tvTime.setText(timeFmt.format(now));
        tvDate.setText(dateFmt.format(now));
    }

    private void updateZoneCards() {
        for (int i = 0; i < layoutZones.getChildCount(); i++) {
            View card = layoutZones.getChildAt(i);
            if (card == null) continue;
            TextView tvTime = card.findViewById(R.id.tvZoneTime);
            TextView tvDate = card.findViewById(R.id.tvZoneDate);
            if (i < addedZones.size()) {
                TimeZone tz = TimeZone.getTimeZone(addedZones.get(i).zoneId);
                updateCardTime(tvTime, tvDate, tz);
            }
        }
    }

    private void updateLocalClock() {
        TimeZone local = TimeZone.getDefault();
        Date now = new Date();
        SimpleDateFormat timeFmt =
                new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        SimpleDateFormat dateFmt =
                new SimpleDateFormat("EEEE, MMMM d yyyy", Locale.getDefault());
        timeFmt.setTimeZone(local);
        dateFmt.setTimeZone(local);
        tvLocalTime.setText(timeFmt.format(now));
        tvLocalDate.setText(dateFmt.format(now));
        tvLocalZone.setText(local.getID() + " (UTC" +
                getOffsetString(local) + ")");
    }

    private String getOffsetString(TimeZone tz) {
        int offsetMs  = tz.getOffset(System.currentTimeMillis());
        int offsetHrs = offsetMs / 3600000;
        int offsetMin = Math.abs((offsetMs % 3600000) / 60000);
        return String.format(Locale.getDefault(),
                "%+d:%02d", offsetHrs, offsetMin);
    }

    private void convertTime() {
        String timeStr = etTime.getText().toString().trim();
        if (timeStr.isEmpty() || !timeStr.contains(":")) {
            etTime.setError("Enter time as HH:MM");
            return;
        }
        try {
            String[] parts = timeStr.split(":");
            int hour   = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            int fromIdx = spinnerFrom.getSelectedItemPosition();
            int toIdx   = spinnerTo.getSelectedItemPosition();
            TimeZoneItem fromZone = allZones.get(fromIdx);
            TimeZoneItem toZone   = allZones.get(toIdx);
            TimeZone fromTz = TimeZone.getTimeZone(fromZone.zoneId);
            TimeZone toTz   = TimeZone.getTimeZone(toZone.zoneId);

            Calendar cal = Calendar.getInstance(fromTz);
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, 0);

            SimpleDateFormat fmt =
                    new SimpleDateFormat("HH:mm", Locale.getDefault());
            fmt.setTimeZone(toTz);
            String converted = fmt.format(cal.getTime());

            SimpleDateFormat dayFmt =
                    new SimpleDateFormat("d", Locale.getDefault());
            dayFmt.setTimeZone(fromTz);
            String fromDay = dayFmt.format(cal.getTime());
            dayFmt.setTimeZone(toTz);
            String toDay = dayFmt.format(cal.getTime());
            String dayNote = "";
            if (!fromDay.equals(toDay)) {
                int diff = Integer.parseInt(toDay) - Integer.parseInt(fromDay);
                dayNote = diff > 0 ? " (next day)" : " (previous day)";
            }

            tvResult.setVisibility(View.VISIBLE);
            tvResult.setText(timeStr + " " + fromZone.city +
                    "\n→  " + converted + " " + toZone.city + dayNote);

        } catch (Exception e) {
            etTime.setError("Invalid time format");
        }
    }

    private void showAddZoneDialog() {
        String[] names = TimeZoneData.getDisplayNames();
        new AlertDialog.Builder(this)
                .setTitle("Add Time Zone")
                .setItems(names, (dialog, which) -> {
                    TimeZoneItem selected = allZones.get(which);
                    for (TimeZoneItem z : addedZones) {
                        if (z.zoneId.equals(selected.zoneId)) {
                            Toast.makeText(this,
                                    selected.city + " already added",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    TimeZoneItem newItem = new TimeZoneItem(
                            selected.zoneId, selected.displayName, selected.city);
                    newItem.isFavorite = favoritesManager.isFavorite(selected.zoneId);
                    addedZones.add(newItem);
                    addZoneCard(newItem);
                })
                .show();
    }

    private int getLocalZoneIndex() {
        String localId = TimeZone.getDefault().getID();
        for (int i = 0; i < allZones.size(); i++) {
            if (allZones.get(i).zoneId.equals(localId)) return i;
        }
        return 0;
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(clockTick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockTick);
    }
}
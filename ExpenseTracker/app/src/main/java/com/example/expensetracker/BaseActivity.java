package com.example.expensetracker;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.view.*;
import java.util.Locale;
import java.math.BigDecimal;
import java.text.NumberFormat;

public abstract class BaseActivity extends Activity {
    protected DatabaseHelper db;
    protected SharedPreferences prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
    }

    @Override protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    protected void open(Class<?> screen) {
        if (getClass() != screen) startActivity(new Intent(this, screen));
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuHome) open(MainActivity.class);
        else if (id == R.id.menuHistory) open(HistoryActivity.class);
        else if (id == R.id.menuSettings) open(SettingsActivity.class);
        else return super.onOptionsItemSelected(item);
        return true;
    }

    protected String formatMoney(long kopecks) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("ru", "RU"));
        f.setMinimumFractionDigits(2);
        f.setMaximumFractionDigits(2);
        return f.format(BigDecimal.valueOf(kopecks, 2)) + " ₽";
    }

}

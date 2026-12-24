package com.example.expensetracker;

import android.os.Bundle;
import android.widget.Switch;

public class SettingsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
    }

    @Override protected void onResume() {
        super.onResume();
        bind(R.id.oldFirst, "old", false);
        bind(R.id.showDate, "date", true);
    }

    private void bind(int id, String key, boolean initial) {
        Switch toggle = findViewById(id);
        toggle.setChecked(prefs.getBoolean(key, initial));
        toggle.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean(key, checked).apply());
    }
}

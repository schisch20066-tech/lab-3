package com.example.expensetracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class HistoryActivity extends BaseActivity {
    private List<Transaction> transactions = new ArrayList<>();
    private LinearLayout transactionsContainer;
    private EditText search;
    private Spinner filter;
    AlertDialog confirmation;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_history);
        search = findViewById(R.id.editSearch);
        filter = findViewById(R.id.spinnerFilter);
        transactionsContainer = findViewById(R.id.transactionsContainer);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) {}
            public void afterTextChanged(Editable s) { render(); }
        });
        filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> a,View v,int pos,long id) { render(); }
            public void onNothingSelected(AdapterView<?> a) {}
        });
    }

    @Override protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        transactions = db.getAllTransactions(prefs.getBoolean("old", false));
        render();
    }

    private void render() {
        transactionsContainer.removeAllViews();
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        int mode = filter.getSelectedItemPosition();
        SimpleDateFormat date = new SimpleDateFormat("dd.MM.yyyy HH:mm", new Locale("ru"));
        for (Transaction t : transactions) {
            boolean income = "INCOME".equals(t.getType());
            if ((mode == 1 && !income) || (mode == 2 && income)) continue;
            if (!t.getTitle().toLowerCase(Locale.ROOT).contains(query)) continue;
            String stamp = "";
            if (prefs.getBoolean("date", true))
                stamp = t.getCreatedAt() == 0 ? "\nДата неизвестна" :
                        "\n" + date.format(new Date(t.getCreatedAt()));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(8, 12, 8, 12);
            TextView info = new TextView(this);
            info.setText(t.getTitle() + stamp + "\n" + (income ? "Доход: " : "Расход: ")
                    + formatMoney(t.getAmountKopecks()));
            info.setTextColor(income ? 0xff188038 : 0xffd93025);
            row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            Button remove = new Button(this);
            remove.setText("Удалить");
            remove.setOnClickListener(v -> askDelete(t));
            row.addView(remove, new LinearLayout.LayoutParams(-2, -2));
            transactionsContainer.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        if (transactionsContainer.getChildCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("Операции не найдены");
            transactionsContainer.addView(empty);
        }
    }

    private void askDelete(Transaction t) {
        confirmation = new AlertDialog.Builder(this)
                .setTitle("Удалить операцию?")
                .setMessage(t.getTitle() + " — " + formatMoney(t.getAmountKopecks()))
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) -> {
                    if (db.deleteTransaction(t.getId()) != 1)
                        Toast.makeText(this, "Запись не найдена", Toast.LENGTH_SHORT).show();
                    reload();
                }).show();
    }

}

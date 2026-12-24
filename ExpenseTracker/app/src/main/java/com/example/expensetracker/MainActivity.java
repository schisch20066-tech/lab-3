package com.example.expensetracker;

import android.os.Bundle;
import android.text.InputType;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.math.BigDecimal;

public class MainActivity extends BaseActivity {
    private long totalIncome, totalExpense;
    private EditText titleInput, amountInput;
    private Spinner typeSpinner;
    private TextView balanceText, incomeText, expenseText;


    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        titleInput = findViewById(R.id.titleInput);
        amountInput = findViewById(R.id.amountInput);
        // Keep the numeric keyboard but validate the entire pasted string ourselves.
        amountInput.setKeyListener(android.text.method.TextKeyListener.getInstance());
        amountInput.setRawInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        typeSpinner = findViewById(R.id.typeSpinner);
        balanceText = findViewById(R.id.balanceText);
        incomeText = findViewById(R.id.incomeText);
        expenseText = findViewById(R.id.expenseText);

        findViewById(R.id.addButton).setOnClickListener(v -> addOperation());
        findViewById(R.id.buttonHistory).setOnClickListener(v -> open(HistoryActivity.class));
        findViewById(R.id.buttonSettings).setOnClickListener(v -> open(SettingsActivity.class));
    }

    private long parseAmountToKopecks(String value) {
        String normalized = value.trim().replace(',', '.');
        if (!normalized.matches("[0-9]+([.][0-9]{1,2})?")) throw new NumberFormatException();
        return new BigDecimal(normalized).movePointRight(2).longValueExact();
    }

    private void addOperation() {
        String title = titleInput.getText().toString().trim();
        String value = amountInput.getText().toString().trim();
        if (title.isEmpty()) {
            titleInput.setError("Введите название операции");
            titleInput.requestFocus();
            return;
        }
        if (value.isEmpty()) {
            amountInput.setError("Введите сумму");
            amountInput.requestFocus();
            return;
        }
        boolean income = typeSpinner.getSelectedItemPosition() == 1;
        long amount;
        try {
            amount = parseAmountToKopecks(value);
            if (amount <= 0) throw new NumberFormatException();
            if (Long.MAX_VALUE - (income ? totalIncome : totalExpense) < amount)
                throw new ArithmeticException();
        } catch (NumberFormatException | ArithmeticException e) {
            String message = e instanceof ArithmeticException ? "Слишком большая сумма" :
                    "Введите сумму больше нуля с точностью до копейки";
            amountInput.setError(message);
            amountInput.requestFocus();
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            return;
        }
        Transaction t = new Transaction(0, title, amount, income ? "INCOME" : "EXPENSE",
                System.currentTimeMillis());
        if (db.insertTransaction(t) == -1) {
            Toast.makeText(this, "Не удалось записать операцию", Toast.LENGTH_SHORT).show();
            return;
        }
        titleInput.setText("");
        amountInput.setText("");
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(amountInput.getWindowToken(), 0);
        updateSummary();
    }

    @Override protected void onResume() {
        super.onResume();
        updateSummary();
    }

    private void updateSummary() {
        totalIncome = db.total("INCOME");
        totalExpense = db.total("EXPENSE");
        incomeText.setText("Доходы: " + formatMoney(totalIncome));
        expenseText.setText("Расходы: " + formatMoney(totalExpense));
        balanceText.setText("Баланс: " + formatMoney(totalIncome - totalExpense));
    }
}

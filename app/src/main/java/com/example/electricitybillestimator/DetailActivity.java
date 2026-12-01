package com.example.electricitybillestimator;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private final String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private DBHelper db;
    private int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        db = new DBHelper(this);
        recordId = getIntent().getIntExtra("id", -1);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        spinnerMonth.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months));

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                tvRebate.setText("Rebate: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });

        loadRecord();

        btnUpdate.setOnClickListener(v -> updateRecord());

        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete record")
                        .setMessage("Are you sure you want to delete this record?")
                        .setPositiveButton("Delete", (d, w) -> {
                            db.delete(recordId);
                            Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    private void loadRecord() {
        Cursor c = db.getById(recordId);
        if (c.moveToFirst()) {
            String month = c.getString(c.getColumnIndexOrThrow("month"));
            int units = c.getInt(c.getColumnIndexOrThrow("units"));
            double total = c.getDouble(c.getColumnIndexOrThrow("total"));
            double rebate = c.getDouble(c.getColumnIndexOrThrow("rebate"));
            double finalCost = c.getDouble(c.getColumnIndexOrThrow("finalCost"));

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }
            etUnits.setText(String.valueOf(units));
            seekRebate.setProgress((int) rebate);
            tvRebate.setText("Rebate: " + (int) rebate + "%");
            tvTotal.setText(String.format("Total charges: RM %.2f", total));
            tvFinal.setText(String.format("Final cost: RM %.2f", finalCost));
        }
        c.close();
    }

    private void updateRecord() {
        String s = etUnits.getText().toString().trim();
        if (s.isEmpty()) {
            etUnits.setError("Please enter the units used");
            return;
        }
        int units;
        try {
            units = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a whole number");
            return;
        }
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            return;
        }

        double rebate = seekRebate.getProgress();
        double total = Calculator.calculateCharges(units);
        double finalCost = Calculator.calculateFinal(total, rebate);
        String month = spinnerMonth.getSelectedItem().toString();

        db.update(recordId, month, units, total, rebate, finalCost);
        Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
        finish();
    }
}
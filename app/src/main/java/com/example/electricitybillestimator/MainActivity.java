package com.example.electricitybillestimator;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private final String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private DBHelper db;

    private int units;
    private double rebate, total, finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnRecords = findViewById(R.id.btnRecords);
        Button btnAbout = findViewById(R.id.btnAbout);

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

        btnCalculate.setOnClickListener(v -> compute());

        btnSave.setOnClickListener(v -> {
            if (compute()) {
                String month = spinnerMonth.getSelectedItem().toString();
                db.insert(month, units, total, rebate, finalCost);
                Toast.makeText(this, "Record saved", Toast.LENGTH_SHORT).show();
            }
        });

        // These two pages are built in the next steps
        btnRecords.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, RecordsActivity.class)));
        btnAbout.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, AboutActivity.class)));
    }

    // Validates the input, calculates, and shows the result on this page.
    private boolean compute() {
        String s = etUnits.getText().toString().trim();
        if (s.isEmpty()) {
            etUnits.setError("Please enter the units used");
            return false;
        }
        try {
            units = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a whole number");
            return false;
        }
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            return false;
        }

        rebate = seekRebate.getProgress();
        total = Calculator.calculateCharges(units);
        finalCost = Calculator.calculateFinal(total, rebate);

        tvTotal.setText(String.format("Total charges: RM %.2f", total));
        tvFinal.setText(String.format("Final cost: RM %.2f", finalCost));
        return true;
    }
}
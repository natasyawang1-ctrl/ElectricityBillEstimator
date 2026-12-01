package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class RecordsActivity extends AppCompatActivity {

    private DBHelper db;
    private ListView listView;
    private TextView tvEmpty;
    private final ArrayList<Integer> ids = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        db = new DBHelper(this);
        listView = findViewById(R.id.listRecords);
        tvEmpty = findViewById(R.id.tvEmpty);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("id", ids.get(position));
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // refresh after edit or delete
    }

    private void loadData() {
        ids.clear();
        ArrayList<HashMap<String, String>> data = new ArrayList<>();

        Cursor c = db.getAll();
        while (c.moveToNext()) {
            ids.add(c.getInt(c.getColumnIndexOrThrow("id")));
            HashMap<String, String> row = new HashMap<>();
            row.put("month", c.getString(c.getColumnIndexOrThrow("month")));
            row.put("cost", String.format("RM %.2f", c.getDouble(c.getColumnIndexOrThrow("finalCost"))));
            data.add(row);
        }
        c.close();

        listView.setAdapter(new SimpleAdapter(this, data, R.layout.item_record,
                new String[]{"month", "cost"},
                new int[]{R.id.tvItemMonth, R.id.tvItemCost}));

        tvEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
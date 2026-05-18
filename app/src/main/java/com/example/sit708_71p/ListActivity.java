package com.example.sit708_71p;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListActivity extends AppCompatActivity {

    private ListView listViewItems;
    private Spinner spinnerFilter;
    private DatabaseHelper dbHelper;
    private ArrayList<Item> itemList;
    private ItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        dbHelper = new DatabaseHelper(this);
        listViewItems = findViewById(R.id.listViewItems);
        spinnerFilter = findViewById(R.id.spinnerFilter);

        String[] filterOptions = {"All", "Electronics", "Pets", "Wallets", "Documents", "Others"};
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filterOptions);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadItems(filterOptions[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        listViewItems.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Item selectedItem = itemList.get(position);
                Intent intent = new Intent(ListActivity.this, DetailActivity.class);
                intent.putExtra("itemId", selectedItem.getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems(spinnerFilter.getSelectedItem().toString());
    }

    private void loadItems(String category) {
        itemList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String[] columns = {
                DatabaseHelper.COLUMN_ID,
                DatabaseHelper.COLUMN_TYPE,
                DatabaseHelper.COLUMN_NAME,
                DatabaseHelper.COLUMN_PHONE,
                DatabaseHelper.COLUMN_DESCRIPTION,
                DatabaseHelper.COLUMN_DATE,
                DatabaseHelper.COLUMN_LOCATION,
                DatabaseHelper.COLUMN_LAT,
                DatabaseHelper.COLUMN_LNG,
                DatabaseHelper.COLUMN_CATEGORY,
                DatabaseHelper.COLUMN_TIMESTAMP
        };

        Cursor cursor;
        if (category.equals("All")) {
            cursor = db.query(DatabaseHelper.TABLE_NAME, columns, null, null, null, null, DatabaseHelper.COLUMN_TIMESTAMP + " DESC");
        } else {
            cursor = db.query(DatabaseHelper.TABLE_NAME, columns, DatabaseHelper.COLUMN_CATEGORY + "=?", new String[]{category}, null, null, DatabaseHelper.COLUMN_TIMESTAMP + " DESC");
        }

        if (cursor.moveToFirst()) {
            do {
                Item item = new Item(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LNG)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY)),
                        null,
                        cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIMESTAMP))
                );
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new ItemAdapter(this, itemList);
        listViewItems.setAdapter(adapter);
    }
}

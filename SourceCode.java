// ==========================================
// FILE: DatabaseHelper.java
// ==========================================
package com.example.sit708_71p;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "lost_found.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "items";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_IMAGE = "image";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TYPE + " TEXT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_PHONE + " TEXT,"
                + COLUMN_DESCRIPTION + " TEXT,"
                + COLUMN_DATE + " TEXT,"
                + COLUMN_LOCATION + " TEXT,"
                + COLUMN_CATEGORY + " TEXT,"
                + COLUMN_IMAGE + " BLOB,"
                + COLUMN_TIMESTAMP + " INTEGER" + ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertItem(String type, String name, String phone, String description, String date, String location, String category, byte[] image, long timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_IMAGE, image);
        values.put(COLUMN_TIMESTAMP, timestamp);
        long id = db.insert(TABLE_NAME, null, values);
        db.close();
        return id;
    }

    public Item getItemById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_TYPE, COLUMN_NAME, COLUMN_PHONE, COLUMN_DESCRIPTION, COLUMN_DATE, COLUMN_LOCATION, COLUMN_CATEGORY, COLUMN_TIMESTAMP};
        try {
            Cursor cursor = db.query(TABLE_NAME, columns, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                Item item = new Item(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        null, 
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                );
                cursor.close();
                return item;
            }
        } catch (Exception e) {
            Log.e("DB", "Error loading item text: " + e.getMessage());
        }
        return null;
    }

    public byte[] getItemImage(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            Cursor cursor = db.query(TABLE_NAME, new String[]{COLUMN_IMAGE}, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                byte[] image = cursor.getBlob(0);
                cursor.close();
                return image;
            }
        } catch (Exception e) {
            Log.e("DB", "Image is too large: " + e.getMessage());
        }
        return null;
    }

    public void deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteAllItems() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
        db.close();
    }
}

// ==========================================
// FILE: MainActivity.java
// ==========================================
package com.example.sit708_71p;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnCreateAdvert = findViewById(R.id.btnCreateAdvert);
        Button btnShowItems = findViewById(R.id.btnShowItems);

        btnCreateAdvert.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CreateAdvertActivity.class));
        });

        btnShowItems.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ListActivity.class));
        });
    }
}

// ==========================================
// FILE: CreateAdvertActivity.java
// ==========================================
package com.example.sit708_71p;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class CreateAdvertActivity extends AppCompatActivity {
    private EditText etName, etPhone, etDescription, etDate, etLocation;
    private RadioGroup rgType;
    private Spinner spinnerCategory;
    private ImageView ivSelectedImage;
    private byte[] imageByteArray = null;
    private DatabaseHelper dbHelper;
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);
        dbHelper = new DatabaseHelper(this);
        rgType = findViewById(R.id.rgType);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        
        String[] categories = {"Electronics", "Pets", "Wallets", "Documents", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        spinnerCategory.setAdapter(adapter);

        findViewById(R.id.btnPickImage).setOnClickListener(v -> {
            startActivityForResult(new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI), PICK_IMAGE_REQUEST);
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> saveAdvert());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            try {
                InputStream is = getContentResolver().openInputStream(data.getData());
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                Bitmap scaled = scaleBitmap(bitmap, 500);
                ivSelectedImage.setImageBitmap(scaled);
                ivSelectedImage.setVisibility(View.VISIBLE);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                scaled.compress(Bitmap.CompressFormat.JPEG, 70, stream);
                imageByteArray = stream.toByteArray();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private Bitmap scaleBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth(), height = bitmap.getHeight();
        float ratio = (float) width / (float) height;
        if (ratio > 1) { width = maxSize; height = (int) (width / ratio); }
        else { height = maxSize; width = (int) (height * ratio); }
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    private void saveAdvert() {
        RadioButton rb = findViewById(rgType.getCheckedRadioButtonId());
        String type = rb.getText().toString(), name = etName.getText().toString(), phone = etPhone.getText().toString(),
               desc = etDescription.getText().toString(), date = etDate.getText().toString(), loc = etLocation.getText().toString(),
               cat = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty() || phone.isEmpty() || desc.isEmpty() || date.isEmpty() || loc.isEmpty() || imageByteArray == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.insertItem(type, name, phone, desc, date, loc, cat, imageByteArray, System.currentTimeMillis()) != -1) {
            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}

// ==========================================
// FILE: ListActivity.java
// ==========================================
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        dbHelper = new DatabaseHelper(this);
        listViewItems = findViewById(R.id.listViewItems);
        spinnerFilter = findViewById(R.id.spinnerFilter);

        String[] options = {"All", "Electronics", "Pets", "Wallets", "Documents", "Others"};
        spinnerFilter.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options));

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { loadItems(options[pos]); }
            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });

        listViewItems.setOnItemClickListener((p, v, pos, id) -> {
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra("itemId", itemList.get(pos).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() { super.onResume(); loadItems(spinnerFilter.getSelectedItem().toString()); }

    private void loadItems(String category) {
        itemList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_TYPE, DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_PHONE, DatabaseHelper.COLUMN_DESCRIPTION, DatabaseHelper.COLUMN_DATE, DatabaseHelper.COLUMN_LOCATION, DatabaseHelper.COLUMN_CATEGORY, DatabaseHelper.COLUMN_TIMESTAMP};
        Cursor c = category.equals("All") ? db.query(DatabaseHelper.TABLE_NAME, cols, null, null, null, null, DatabaseHelper.COLUMN_TIMESTAMP + " DESC") :
                db.query(DatabaseHelper.TABLE_NAME, cols, DatabaseHelper.COLUMN_CATEGORY + "=?", new String[]{category}, null, null, DatabaseHelper.COLUMN_TIMESTAMP + " DESC");

        if (c.moveToFirst()) {
            do {
                itemList.add(new Item(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getString(7), null, c.getLong(8)));
            } while (c.moveToNext());
        }
        c.close();
        listViewItems.setAdapter(new ItemAdapter(this, itemList));
    }
}

// ==========================================
// FILE: DetailActivity.java
// ==========================================
package com.example.sit708_71p;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        DatabaseHelper db = new DatabaseHelper(this);
        int itemId = getIntent().getIntExtra("itemId", -1);
        Item item = db.getItemById(itemId);

        if (item != null) {
            ((TextView)findViewById(R.id.tvDetailTitle)).setText(item.getType() + " " + item.getName());
            ((TextView)findViewById(R.id.tvDetailTime)).setText(DateUtils.getRelativeTimeSpanString(item.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));
            ((TextView)findViewById(R.id.tvDetailLocation)).setText("At " + item.getLocation());
            ((TextView)findViewById(R.id.tvDetailDescription)).setText(item.getDescription());
            ((TextView)findViewById(R.id.tvDetailContact)).setText("Contact: " + item.getPhone());
            byte[] img = db.getItemImage(itemId);
            if (img != null) ((ImageView)findViewById(R.id.ivDetailImage)).setImageBitmap(BitmapFactory.decodeByteArray(img, 0, img.length));

            findViewById(R.id.btnRemove).setOnClickListener(v -> {
                db.deleteItem(itemId);
                Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}

// ==========================================
// FILE: Item.java
// ==========================================
package com.example.sit708_71p;
import java.io.Serializable;
public class Item implements Serializable {
    private int id;
    private String type, name, phone, description, date, location, category;
    private byte[] image;
    private long timestamp;
    public Item(int id, String type, String name, String phone, String description, String date, String location, String category, byte[] image, long timestamp) {
        this.id = id; this.type = type; this.name = name; this.phone = phone; this.description = description; this.date = date; this.location = location; this.category = category; this.image = image; this.timestamp = timestamp;
    }
    public int getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public long getTimestamp() { return timestamp; }
    public byte[] getImage() { return image; }
}

// ==========================================
// FILE: ItemAdapter.java
// ==========================================
package com.example.sit708_71p;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.ArrayList;

public class ItemAdapter extends ArrayAdapter<Item> {
    public ItemAdapter(Context context, ArrayList<Item> items) { super(context, 0, items); }
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Item item = getItem(position);
        if (convertView == null) convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_row, parent, false);
        ((TextView)convertView.findViewById(R.id.tvItemTitle)).setText(item.getType() + " " + item.getName());
        ((TextView)convertView.findViewById(R.id.tvLocation)).setText("At " + item.getLocation());
        ((TextView)convertView.findViewById(R.id.tvRelativeTime)).setText(DateUtils.getRelativeTimeSpanString(item.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));
        return convertView;
    }
}

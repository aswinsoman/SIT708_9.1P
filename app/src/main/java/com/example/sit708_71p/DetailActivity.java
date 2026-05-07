package com.example.sit708_71p;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvTime, tvLocation, tvDescription, tvContact;
    private ImageView ivImage;
    private Button btnRemove;
    private DatabaseHelper dbHelper;
    private Item item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DatabaseHelper(this);

        tvTitle = findViewById(R.id.tvDetailTitle);
        tvTime = findViewById(R.id.tvDetailTime);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvContact = findViewById(R.id.tvDetailContact);
        ivImage = findViewById(R.id.ivDetailImage);
        btnRemove = findViewById(R.id.btnRemove);

        int itemId = getIntent().getIntExtra("itemId", -1);
        
        // 1. Load basic text data (safe from "Blob too big" error)
        item = dbHelper.getItemById(itemId);

        if (item != null) {
            tvTitle.setText(item.getType() + " " + item.getName());
            
            CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(item.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
            tvTime.setText(relativeTime);
            
            tvLocation.setText("At " + item.getLocation());
            tvDescription.setText(item.getDescription());
            tvContact.setText("Contact: " + item.getPhone());

            // 2. Try to load the image separately. If it fails (too large), it won't crash the activity.
            byte[] imageBytes = dbHelper.getItemImage(itemId);
            if (imageBytes != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                ivImage.setImageBitmap(bitmap);
            }
            
            btnRemove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dbHelper.deleteItem(item.getId());
                    Toast.makeText(DetailActivity.this, "Item removed", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            Toast.makeText(this, "Error loading item", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}

package com.example.sit708_71p;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class CreateAdvertActivity extends AppCompatActivity {

    private EditText etName, etPhone, etDescription, etDate, etLocation;
    private RadioGroup rgType;
    private Spinner spinnerCategory;
    private ImageView ivSelectedImage;
    private byte[] imageByteArray = null;
    private DatabaseHelper dbHelper;
    private double currentLat = 0, currentLng = 0;

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int AUTOCOMPLETE_REQUEST_CODE = 2;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);


        String apiKey = "AIzaSyBVtMFNr0zQoaCmB8cTSCrdweT7eVuGrXE";
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), apiKey);
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        dbHelper = new DatabaseHelper(this);

        rgType = findViewById(R.id.rgType);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        
        Button btnGetCurrentLocation = findViewById(R.id.btnGetCurrentLocation);
        Button btnPickImage = findViewById(R.id.btnPickImage);
        Button btnSave = findViewById(R.id.btnSave);

        String[] categories = {"Electronics", "Pets", "Wallets", "Others"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories));

        // Open Autocomplete when clicking location box
        etLocation.setOnClickListener(v -> {
            List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG, Place.Field.ADDRESS);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields).build(this);
            startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE);
        });

        btnGetCurrentLocation.setOnClickListener(v -> getCurrentLocation());
        btnPickImage.setOnClickListener(v -> {
            startActivityForResult(new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI), PICK_IMAGE_REQUEST);
        });
        btnSave.setOnClickListener(v -> saveAdvert());
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                etLocation.setText("Current Location (" + currentLat + ", " + currentLng + ")");
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == AUTOCOMPLETE_REQUEST_CODE && resultCode == RESULT_OK) {
            Place place = Autocomplete.getPlaceFromIntent(data);
            etLocation.setText(place.getAddress());
            if (place.getLatLng() != null) {
                currentLat = place.getLatLng().latitude;
                currentLng = place.getLatLng().longitude;
            }
        } else if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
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
        String type = ((RadioButton)findViewById(rgType.getCheckedRadioButtonId())).getText().toString();
        String name = etName.getText().toString(), phone = etPhone.getText().toString(),
               desc = etDescription.getText().toString(), date = etDate.getText().toString(),
               loc = etLocation.getText().toString(), cat = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty() || phone.isEmpty() || desc.isEmpty() || loc.isEmpty() || imageByteArray == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = dbHelper.insertItem(type, name, phone, desc, date, loc, currentLat, currentLng, cat, imageByteArray, System.currentTimeMillis());
        if (id != -1) {
            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}

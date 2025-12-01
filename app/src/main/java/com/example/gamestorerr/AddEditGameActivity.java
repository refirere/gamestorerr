package com.example.gamestorerr;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gamestorerr.model.Game;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class AddEditGameActivity extends AppCompatActivity {
    private EditText etTitle, etDescription, etGenre, etPrice, etRating;
    private Button btnSelectThumbnail, btnSave;
    private TextView tvTitle;
    private ImageView ivThumbnailPreview;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private boolean isEditMode = false;
    private int gameId = -1;
    private Bitmap selectedThumbnail;

    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_game);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);

        initViews();
        checkEditMode();

        btnSelectThumbnail.setOnClickListener(v -> selectImage());
        btnSave.setOnClickListener(v -> saveGame());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etGenre = findViewById(R.id.etGenre);
        etPrice = findViewById(R.id.etPrice);
        etRating = findViewById(R.id.etRating);
        btnSelectThumbnail = findViewById(R.id.btnSelectThumbnail);
        btnSave = findViewById(R.id.btnSave);
        tvTitle = findViewById(R.id.tvTitle);
        ivThumbnailPreview = findViewById(R.id.ivThumbnailPreview);
    }

    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent.hasExtra("GAME_ID")) {
            isEditMode = true;
            gameId = intent.getIntExtra("GAME_ID", -1);
            loadGameData();
        }
    }

    private void loadGameData() {
        Game game = dbHelper.getGameById(gameId);
        if (game != null) {
            etTitle.setText(game.getTitle());
            etDescription.setText(game.getDescription());
            etGenre.setText(game.getGenre());
            etPrice.setText(String.valueOf(game.getPrice()));
            etRating.setText(String.valueOf(game.getRating()));

            tvTitle.setText("Edit Game");
            btnSave.setText("Update Game");

            // Load existing thumbnail if available
            if (game.getThumbnail() != null) {
                selectedThumbnail = BitmapFactory.decodeByteArray(game.getThumbnail(), 0, game.getThumbnail().length);
                ivThumbnailPreview.setImageBitmap(selectedThumbnail);
            }
        }
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                selectedThumbnail = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                ivThumbnailPreview.setImageBitmap(selectedThumbnail);
                Toast.makeText(this, "Thumbnail selected!", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private byte[] bitmapToByteArray(Bitmap bitmap) {
        if (bitmap == null) return null;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    private void saveGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String ratingStr = etRating.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || genre.isEmpty() || priceStr.isEmpty() || ratingStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price, rating;
        try {
            price = Double.parseDouble(priceStr);
            rating = Double.parseDouble(ratingStr);

            if (rating < 0 || rating > 5) {
                Toast.makeText(this, "Rating must be between 0 and 5", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for price and rating", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = sharedPreferences.getInt("user_id", -1);
        byte[] thumbnailBytes = bitmapToByteArray(selectedThumbnail);

        boolean success;
        if (isEditMode) {
            success = dbHelper.updateGame(gameId, title, description, genre, price, rating, thumbnailBytes, null);
        } else {
            long result = dbHelper.addGame(title, description, genre, price, rating, thumbnailBytes, null, userId);
            success = result != -1;
        }

        if (success) {
            Toast.makeText(this,
                    isEditMode ? "Game updated successfully!" : "Game added successfully!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Operation failed", Toast.LENGTH_SHORT).show();
        }
    }
}
package com.example.gamestorerr;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gamestorerr.model.Game;

public class GameDetailActivity extends AppCompatActivity {
    private ImageView ivThumbnail;
    private TextView tvTitle, tvDescription, tvGenre, tvPrice, tvRating;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_detail);

        initViews();
        setupBackButton();
        loadGameData();
    }

    private void initViews() {
        ivThumbnail = findViewById(R.id.ivThumbnail);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvGenre = findViewById(R.id.tvGenre);
        tvPrice = findViewById(R.id.tvPrice);
        tvRating = findViewById(R.id.tvRating);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupBackButton() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadGameData() {
        int gameId = getIntent().getIntExtra("GAME_ID", -1);
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Game game = dbHelper.getGameById(gameId);

        if (game != null) {
            tvTitle.setText(game.getTitle());
            tvDescription.setText(game.getDescription());
            tvGenre.setText(game.getGenre());
            tvPrice.setText(String.format("$%.2f", game.getPrice()));
            tvRating.setText(String.format("⭐ %.1f", game.getRating()));

            // LOAD THUMBNAIL DI DETAIL JUGA
            if (game.getThumbnail() != null && game.getThumbnail().length > 0) {
                Bitmap thumbnail = BitmapFactory.decodeByteArray(
                        game.getThumbnail(), 0, game.getThumbnail().length
                );
                ivThumbnail.setImageBitmap(thumbnail);
            } else {
                ivThumbnail.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            Toast.makeText(this, "Game not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
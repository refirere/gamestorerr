package com.example.gamestorerr;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorerr.model.Game;
import java.util.ArrayList;
import java.util.List;

public class GameListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private GameAdapter adapter;
    private List<Game> gameList;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private EditText etSearch;
    private Button btnSearch, btnAddGame, btnBack;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_list);

        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = sharedPreferences.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupClickListeners();

        gameList = new ArrayList<>();
        adapter = new GameAdapter(gameList, this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadGames(userId);
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewGames);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnAddGame = findViewById(R.id.btnAddGame);
        btnBack = findViewById(R.id.btnBack);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    private void setupClickListeners() {
        btnSearch.setOnClickListener(v -> searchGames());

        btnAddGame.setOnClickListener(v -> {
            Intent intent = new Intent(GameListActivity.this, AddEditGameActivity.class);
            startActivity(intent);
        });

        // FIX: Tombol Back ke MainActivity
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(GameListActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadGames(int userId) {
        List<Game> games = dbHelper.getAllGames(userId);
        gameList.clear();
        if (games != null) {
            gameList.addAll(games);
        }
        adapter.notifyDataSetChanged();

        if (gameList.isEmpty()) {
            tvEmpty.setVisibility(TextView.VISIBLE);
            recyclerView.setVisibility(TextView.GONE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            recyclerView.setVisibility(TextView.VISIBLE);
        }
    }

    private void searchGames() {
        String query = etSearch.getText().toString().trim();
        int userId = sharedPreferences.getInt("user_id", -1);

        List<Game> searchResults = dbHelper.searchGames(query, "", userId);
        gameList.clear();
        if (searchResults != null) {
            gameList.addAll(searchResults);
        }
        adapter.notifyDataSetChanged();

        if (gameList.isEmpty()) {
            tvEmpty.setVisibility(TextView.VISIBLE);
            recyclerView.setVisibility(TextView.GONE);
            tvEmpty.setText("No games found");
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            recyclerView.setVisibility(TextView.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        int userId = sharedPreferences.getInt("user_id", -1);
        loadGames(userId);
    }
}
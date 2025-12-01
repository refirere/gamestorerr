package com.example.gamestorerr;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorerr.model.Game;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {
    private List<Game> gameList;
    private Context context;
    private DatabaseHelper dbHelper;

    public GameAdapter(List<Game> gameList, Context context) {
        this.gameList = gameList;
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = gameList.get(position);
        holder.bind(game);
    }

    @Override
    public int getItemCount() {
        return gameList != null ? gameList.size() : 0;
    }

    class GameViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivThumbnail;
        private TextView tvTitle, tvGenre, tvPrice, tvRating;
        private Button btnEdit, btnDelete;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvRating = itemView.findViewById(R.id.tvRating);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Game game) {
            if (game != null) {
                tvTitle.setText(game.getTitle() != null ? game.getTitle() : "No Title");
                tvGenre.setText(game.getGenre() != null ? game.getGenre() : "Unknown");
                tvPrice.setText(String.format("$%.2f", game.getPrice()));
                tvRating.setText(String.format("⭐ %.1f", game.getRating()));

                // LOAD THUMBNAIL DARI DATABASE
                if (game.getThumbnail() != null && game.getThumbnail().length > 0) {
                    Bitmap thumbnail = BitmapFactory.decodeByteArray(
                            game.getThumbnail(), 0, game.getThumbnail().length
                    );
                    ivThumbnail.setImageBitmap(thumbnail);
                } else {
                    // Default image jika tidak ada thumbnail
                    ivThumbnail.setImageResource(android.R.drawable.ic_menu_report_image);
                }

                // Click untuk lihat detail
                itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(context, GameDetailActivity.class);
                    intent.putExtra("GAME_ID", game.getId());
                    context.startActivity(intent);
                });

                // Tombol Edit
                btnEdit.setOnClickListener(v -> {
                    editGame(game);
                });

                // Tombol Delete
                btnDelete.setOnClickListener(v -> {
                    deleteGame(game);
                });
            }
        }

        private void editGame(Game game) {
            Intent intent = new Intent(context, AddEditGameActivity.class);
            intent.putExtra("GAME_ID", game.getId());
            context.startActivity(intent);
        }

        private void deleteGame(Game game) {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
            builder.setTitle("Confirm Delete");
            builder.setMessage("Are you sure you want to delete '" + game.getTitle() + "'?");
            builder.setPositiveButton("Delete", (dialog, which) -> {
                boolean success = dbHelper.deleteGame(game.getId());
                if (success) {
                    int position = gameList.indexOf(game);
                    if (position != -1) {
                        gameList.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Game deleted successfully!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Failed to delete game", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        }
    }
}
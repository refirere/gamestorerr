package com.example.gamestorerr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.gamestorerr.model.Game;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "GameStore.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_EMAIL = "email";

    private static final String TABLE_GAMES = "games";
    private static final String COLUMN_GAME_ID = "game_id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_GENRE = "genre";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_RATING = "rating";
    private static final String COLUMN_THUMBNAIL = "thumbnail";
    private static final String COLUMN_SCREENSHOTS = "screenshots";
    private static final String COLUMN_USER_ID_FK = "user_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_EMAIL + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_GAMES_TABLE = "CREATE TABLE " + TABLE_GAMES + "("
                + COLUMN_GAME_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_DESCRIPTION + " TEXT,"
                + COLUMN_GENRE + " TEXT,"
                + COLUMN_PRICE + " REAL,"
                + COLUMN_RATING + " REAL,"
                + COLUMN_THUMBNAIL + " BLOB,"
                + COLUMN_SCREENSHOTS + " BLOB,"
                + COLUMN_USER_ID_FK + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_USER_ID_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" + ")";
        db.execSQL(CREATE_GAMES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAMES);
        onCreate(db);
    }

    public boolean addUser(String username, String password, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_EMAIL, email);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public int getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            cursor.close();
            return userId;
        }
        cursor.close();
        return -1;
    }

    public long addGame(String title, String description, String genre, double price,
                        double rating, byte[] thumbnail, byte[] screenshots, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_GENRE, genre);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_RATING, rating);
        values.put(COLUMN_THUMBNAIL, thumbnail);
        values.put(COLUMN_SCREENSHOTS, screenshots);
        values.put(COLUMN_USER_ID_FK, userId);

        return db.insert(TABLE_GAMES, null, values);
    }

    public List<Game> getAllGames(int userId) {
        List<Game> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            String selection = COLUMN_USER_ID_FK + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};

            cursor = db.query(TABLE_GAMES, null, selection, selectionArgs, null, null, COLUMN_TITLE + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Game game = new Game();
                    game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_GAME_ID)));
                    game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                    game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                    game.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
                    game.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
                    game.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
                    game.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID_FK)));
                    gameList.add(game);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return gameList;
    }

    public List<Game> searchGames(String query, String genre, int userId) {
        List<Game> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            StringBuilder selectionBuilder = new StringBuilder(COLUMN_USER_ID_FK + " = ?");
            List<String> selectionArgs = new ArrayList<>();
            selectionArgs.add(String.valueOf(userId));

            if (query != null && !query.isEmpty()) {
                selectionBuilder.append(" AND ").append(COLUMN_TITLE).append(" LIKE ?");
                selectionArgs.add("%" + query + "%");
            }

            cursor = db.query(TABLE_GAMES, null, selectionBuilder.toString(),
                    selectionArgs.toArray(new String[0]), null, null, COLUMN_TITLE + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Game game = new Game();
                    game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_GAME_ID)));
                    game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                    game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                    game.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
                    game.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
                    game.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
                    game.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID_FK)));
                    gameList.add(game);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return gameList;
    }

    public Game getGameById(int gameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            String selection = COLUMN_GAME_ID + " = ?";
            String[] selectionArgs = {String.valueOf(gameId)};

            cursor = db.query(TABLE_GAMES, null, selection, selectionArgs, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                Game game = new Game();
                game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_GAME_ID)));
                game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                game.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
                game.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
                game.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
                game.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID_FK)));
                return game;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public boolean updateGame(int gameId, String title, String description, String genre,
                              double price, double rating, byte[] thumbnail, byte[] screenshots) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_GENRE, genre);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_RATING, rating);

        int rowsAffected = db.update(TABLE_GAMES, values, COLUMN_GAME_ID + " = ?",
                new String[]{String.valueOf(gameId)});
        return rowsAffected > 0;
    }

    public boolean deleteGame(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_GAMES, COLUMN_GAME_ID + " = ?",
                new String[]{String.valueOf(gameId)});
        return rowsAffected > 0;
    }
}
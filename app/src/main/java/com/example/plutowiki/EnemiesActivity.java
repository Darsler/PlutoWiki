package com.example.plutowiki;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EnemiesActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<Enemy> enemies;
    private List<EnemyMove> moves; // Общие ходы для всех противников

    private LinearLayout normalEnemiesContainer;
    private LinearLayout bossesContainer;
    private LinearLayout movesContainer;

    // Переменные для работы с камерой
    private String currentActionType; // "enemy", "move"
    private String currentEnemyId;
    private String currentMoveId;
    private ImageView currentImageView;
    private LinearLayout currentNoImageLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enemies);

        gson = new Gson();
        sharedPreferences = getSharedPreferences("PlutoWikiPrefs", Context.MODE_PRIVATE);

        normalEnemiesContainer = findViewById(R.id.normalEnemiesContainer);
        bossesContainer = findViewById(R.id.bossesContainer);
        movesContainer = findViewById(R.id.movesContainer);

        // Загрузка данных
        loadEnemies();
        loadMoves();

        // Настройка клика по логотипу
        setupLogoClick();

        // Настройка навигации
        setupNavigation();

        // Настройка секции ходов
        setupMovesSection();

        // Кнопки добавления противников
        findViewById(R.id.addNormalEnemyButton).setOnClickListener(v -> addNewEnemy(false));
        findViewById(R.id.addBossButton).setOnClickListener(v -> addNewEnemy(true));

        // Отображение всех противников
        displayEnemies();
    }

    private void loadEnemies() {
        String json = sharedPreferences.getString("enemies_list", "");
        if (json.isEmpty()) {
            enemies = new ArrayList<>();
            addSampleEnemies();
        } else {
            Type type = new TypeToken<ArrayList<Enemy>>(){}.getType();
            enemies = gson.fromJson(json, type);
        }
    }

    private void loadMoves() {
        String json = sharedPreferences.getString("enemy_moves_list", "");
        if (json.isEmpty()) {
            moves = new ArrayList<>();
            addSampleMoves();
        } else {
            Type type = new TypeToken<ArrayList<EnemyMove>>(){}.getType();
            moves = gson.fromJson(json, type);
        }
    }

    private void addSampleEnemies() {
        Enemy goblin = new Enemy("Гоблин", "Маленький, но агрессивный противник. Любит красть сокровища.", false);
        Enemy troll = new Enemy("Тролль", "Огромное существо с каменной кожей. Очень сильный, но медленный.", false);
        Enemy dragon = new Enemy("Дракон", "Древнее огнедышащее создание. Самый опасный босс в игре.", true);

        enemies.add(goblin);
        enemies.add(troll);
        enemies.add(dragon);

        saveEnemies();
    }

    private void addSampleMoves() {
        EnemyMove move1 = new EnemyMove("Удар - наносит 10-15 урона", "");
        EnemyMove move2 = new EnemyMove("Уклонение - увеличивает шанс увернуться", "");
        EnemyMove move3 = new EnemyMove("Огненное дыхание - наносит 25-35 урона", "");

        moves.add(move1);
        moves.add(move2);
        moves.add(move3);

        saveMoves();
    }

    private void saveEnemies() {
        String json = gson.toJson(enemies);
        sharedPreferences.edit().putString("enemies_list", json).apply();
    }

    private void saveMoves() {
        String json = gson.toJson(moves);
        sharedPreferences.edit().putString("enemy_moves_list", json).apply();
    }

    private void setupMovesSection() {
        Button addMoveButton = findViewById(R.id.addMoveButton);
        addMoveButton.setOnClickListener(v -> {
            EnemyMove newMove = new EnemyMove();
            newMove.setDescription("Новый ход");
            moves.add(newMove);
            saveMoves();
            displayMoves();
        });

        displayMoves();
    }

    private void displayMoves() {
        movesContainer.removeAllViews();

        for (EnemyMove move : moves) {
            movesContainer.addView(createMoveView(move));
        }
    }

    private View createMoveView(EnemyMove move) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View moveView = inflater.inflate(R.layout.move_item, null);

        // Настройка описания
        EditText descriptionInput = moveView.findViewById(R.id.moveDescription);
        descriptionInput.setText(move.getDescription());
        descriptionInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                move.setDescription(descriptionInput.getText().toString());
                saveMoves();
            }
        });

        // Настройка изображения
        ImageView moveImage = moveView.findViewById(R.id.moveImage);
        LinearLayout noImageLayout = moveView.findViewById(R.id.noImageLayout);
        Button addImageButton = moveView.findViewById(R.id.addImageButton);

        // Загрузка существующего изображения
        if (move.getImagePath() != null && !move.getImagePath().isEmpty()) {
            File imgFile = new File(move.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (bitmap != null) {
                    moveImage.setImageBitmap(bitmap);
                    moveImage.setVisibility(View.VISIBLE);
                    noImageLayout.setVisibility(View.GONE);
                }
            }
        }

        // Кнопка добавления/изменения изображения
        addImageButton.setOnClickListener(v -> {
            currentActionType = "move";
            currentMoveId = move.getId();
            currentImageView = moveImage;
            currentNoImageLayout = noImageLayout;
            showImagePickerDialog();
        });

        // Кнопка удаления хода
        Button deleteButton = moveView.findViewById(R.id.deleteMoveButton);
        deleteButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Подтверждение удаления");
            builder.setMessage("Вы уверены, что хотите удалить этот ход?");
            builder.setPositiveButton("Удалить", (dialog, which) -> {
                if (move.getImagePath() != null && !move.getImagePath().isEmpty()) {
                    new File(move.getImagePath()).delete();
                }
                moves.remove(move);
                saveMoves();
                displayMoves();
                Toast.makeText(this, "Ход удален", Toast.LENGTH_SHORT).show();
            });
            builder.setNegativeButton("Отмена", null);
            builder.show();
        });

        return moveView;
    }

    private void displayEnemies() {
        normalEnemiesContainer.removeAllViews();
        bossesContainer.removeAllViews();

        for (Enemy enemy : enemies) {
            if (enemy.isBoss()) {
                bossesContainer.addView(createEnemyView(enemy));
            } else {
                normalEnemiesContainer.addView(createEnemyView(enemy));
            }
        }
    }

    private View createEnemyView(Enemy enemy) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View enemyView = inflater.inflate(R.layout.enemy_item, null);

        // Настройка имени
        EditText nameInput = enemyView.findViewById(R.id.enemyName);
        nameInput.setText(enemy.getName());
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                enemy.setName(nameInput.getText().toString());
                saveEnemies();
            }
        });

        // Настройка описания
        EditText descriptionInput = enemyView.findViewById(R.id.enemyDescription);
        descriptionInput.setText(enemy.getDescription());
        descriptionInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                enemy.setDescription(descriptionInput.getText().toString());
                saveEnemies();
            }
        });

        // Настройка изображения противника
        setupEnemyImage(enemyView, enemy);

        // Кнопка удаления
        ImageButton deleteButton = enemyView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog(enemy, enemyView));

        return enemyView;
    }

    private void setupEnemyImage(View enemyView, Enemy enemy) {
        ImageView enemyImage = enemyView.findViewById(R.id.enemyImage);
        LinearLayout noImageLayout = enemyView.findViewById(R.id.noImageLayout);
        LinearLayout imageButtonsLayout = enemyView.findViewById(R.id.imageButtonsLayout);
        Button addImageButton = enemyView.findViewById(R.id.addImageButton);
        Button changeImageButton = enemyView.findViewById(R.id.changeImageButton);
        Button removeImageButton = enemyView.findViewById(R.id.removeImageButton);

        // Загрузка существующего изображения
        if (enemy.getImagePath() != null && !enemy.getImagePath().isEmpty()) {
            File imgFile = new File(enemy.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (bitmap != null) {
                    enemyImage.setImageBitmap(bitmap);
                    enemyImage.setVisibility(View.VISIBLE);
                    noImageLayout.setVisibility(View.GONE);
                    imageButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        addImageButton.setOnClickListener(v -> {
            currentActionType = "enemy";
            currentEnemyId = enemy.getId();
            currentImageView = enemyImage;
            currentNoImageLayout = noImageLayout;
            showImagePickerDialog();
        });

        changeImageButton.setOnClickListener(v -> {
            currentActionType = "enemy";
            currentEnemyId = enemy.getId();
            currentImageView = enemyImage;
            currentNoImageLayout = noImageLayout;
            showImagePickerDialog();
        });

        removeImageButton.setOnClickListener(v -> {
            if (enemy.getImagePath() != null && !enemy.getImagePath().isEmpty()) {
                new File(enemy.getImagePath()).delete();
            }
            enemy.setImagePath("");
            enemyImage.setVisibility(View.GONE);
            noImageLayout.setVisibility(View.VISIBLE);
            imageButtonsLayout.setVisibility(View.GONE);
            saveEnemies();
            Toast.makeText(this, "Изображение удалено", Toast.LENGTH_SHORT).show();
        });
    }

    private void addNewEnemy(boolean isBoss) {
        Enemy newEnemy = new Enemy();
        newEnemy.setName(isBoss ? "Новый босс" : "Новый противник");
        newEnemy.setDescription("Описание противника...");
        newEnemy.setBoss(isBoss);
        enemies.add(newEnemy);
        saveEnemies();
        displayEnemies();

        Toast.makeText(this, isBoss ? "Босс добавлен" : "Противник добавлен", Toast.LENGTH_SHORT).show();
    }

    private void showDeleteConfirmationDialog(Enemy enemy, View enemyView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Подтверждение удаления");
        builder.setMessage("Вы уверены, что хотите удалить \"" + enemy.getName() + "\"?");
        builder.setPositiveButton("Удалить", (dialog, which) -> {
            if (enemy.getImagePath() != null && !enemy.getImagePath().isEmpty()) {
                new File(enemy.getImagePath()).delete();
            }
            enemies.remove(enemy);
            saveEnemies();
            displayEnemies();
            Toast.makeText(this, "Противник удален", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showImagePickerDialog() {
        String[] options = {"Сделать фото", "Выбрать из галереи", "Отмена"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите изображение");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                checkAndOpenCamera();
            } else if (which == 1) {
                openGallery();
            }
        });
        builder.show();
    }

    private void checkAndOpenCamera() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSION_CODE);
                return;
            }
        }
        openCamera();
    }

    private void openCamera() {
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            } else {
                Toast.makeText(this, "Камера не найдена", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                if (imageBitmap != null) {
                    String imagePath = saveBitmapToFile(imageBitmap);
                    if (imagePath != null) {
                        saveImageToData(imagePath);
                    }
                }
            } else if (requestCode == REQUEST_IMAGE_PICK) {
                Uri selectedImage = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);
                    String imagePath = saveBitmapToFile(bitmap);
                    if (imagePath != null) {
                        saveImageToData(imagePath);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void saveImageToData(String imagePath) {
        if (currentActionType.equals("enemy")) {
            for (Enemy enemy : enemies) {
                if (enemy.getId().equals(currentEnemyId)) {
                    if (enemy.getImagePath() != null && !enemy.getImagePath().isEmpty()) {
                        new File(enemy.getImagePath()).delete();
                    }
                    enemy.setImagePath(imagePath);
                    saveEnemies();
                    break;
                }
            }
        } else if (currentActionType.equals("move")) {
            for (EnemyMove move : moves) {
                if (move.getId().equals(currentMoveId)) {
                    if (move.getImagePath() != null && !move.getImagePath().isEmpty()) {
                        new File(move.getImagePath()).delete();
                    }
                    move.setImagePath(imagePath);
                    saveMoves();
                    break;
                }
            }
        }

        // Обновляем UI
        if (currentImageView != null) {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap != null) {
                currentImageView.setImageBitmap(bitmap);
                currentImageView.setVisibility(View.VISIBLE);
                if (currentNoImageLayout != null) {
                    currentNoImageLayout.setVisibility(View.GONE);
                }
            }
        }

        Toast.makeText(this, "Изображение добавлено", Toast.LENGTH_SHORT).show();
    }

    private String saveBitmapToFile(Bitmap bitmap) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "IMG_" + timeStamp + ".jpg";
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

            if (!storageDir.exists()) {
                storageDir.mkdirs();
            }

            File imageFile = new File(storageDir, fileName);
            FileOutputStream out = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.flush();
            out.close();

            return imageFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Разрешение на камеру не получено", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void setupLogoClick() {
        ImageView gameLogo = findViewById(R.id.gameLogo);
        gameLogo.setOnClickListener(v -> {
            Intent intent = new Intent(EnemiesActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    private void setupNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        for (int i = 0; i < bottomNavigation.getMenu().size(); i++) {
            bottomNavigation.getMenu().getItem(i).setEnabled(true);
        }

        bottomNavigation.setSelectedItemId(R.id.navigation_enemies);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_characters) {
                startActivity(new Intent(EnemiesActivity.this, CharactersActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_map) {
                startActivity(new Intent(EnemiesActivity.this, MapActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(EnemiesActivity.this, ItemsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_effects) {
                startActivity(new Intent(EnemiesActivity.this, EffectsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_enemies) {
                return true;
            }
            return false;
        });
    }
}
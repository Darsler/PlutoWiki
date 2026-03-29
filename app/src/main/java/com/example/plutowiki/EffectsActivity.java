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

public class EffectsActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<Effect> effects;

    private LinearLayout playerBuffContainer;
    private LinearLayout playerDebuffContainer;
    private LinearLayout enemyEffectContainer;
    private LinearLayout curseContainer;

    // Переменные для работы с камерой
    private String currentEffectId;
    private ImageView currentImageView;
    private LinearLayout currentNoImageLayout;
    private LinearLayout currentButtonsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_effects);

        gson = new Gson();
        sharedPreferences = getSharedPreferences("PlutoWikiPrefs", Context.MODE_PRIVATE);

        playerBuffContainer = findViewById(R.id.playerBuffContainer);
        playerDebuffContainer = findViewById(R.id.playerDebuffContainer);
        enemyEffectContainer = findViewById(R.id.enemyEffectContainer);
        curseContainer = findViewById(R.id.curseContainer);

        // Загрузка данных
        loadEffects();

        // Настройка клика по логотипу
        setupLogoClick();

        // Настройка навигации
        setupNavigation();

        // Настройка кнопок добавления
        setupAddButtons();

        // Отображение всех эффектов
        displayEffects();
    }

    private void loadEffects() {
        String json = sharedPreferences.getString("effects_list", "");
        if (json.isEmpty()) {
            effects = new ArrayList<>();
            addSampleEffects();
        } else {
            Type type = new TypeToken<ArrayList<Effect>>(){}.getType();
            effects = gson.fromJson(json, type);
        }
    }

    private void addSampleEffects() {
        // Баффы
        effects.add(new Effect("Сила великана", "Увеличивает силу атаки на 50% на 30 секунд", Effect.EffectType.PLAYER_BUFF));
        effects.add(new Effect("Божественная защита", "Уменьшает получаемый урон на 30% на 20 секунд", Effect.EffectType.PLAYER_BUFF));

        // Дебаффы
        effects.add(new Effect("Отравление", "Наносит 5 урона каждую секунду в течение 10 секунд", Effect.EffectType.PLAYER_DEBUFF));
        effects.add(new Effect("Замедление", "Уменьшает скорость передвижения на 40% на 15 секунд", Effect.EffectType.PLAYER_DEBUFF));

        // Эффекты противников
        effects.add(new Effect("Ярость", "Увеличивает урон противника на 50% на 10 секунд", Effect.EffectType.ENEMY_EFFECT));
        effects.add(new Effect("Каменная кожа", "Уменьшает получаемый урон противником на 30%", Effect.EffectType.ENEMY_EFFECT));

        // Проклятия
        effects.add(new Effect("Проклятие слабости", "Уменьшает всю атаку на 40% до конца боя", Effect.EffectType.CURSE));
        effects.add(new Effect("Проклятие вампира", "Противник восстанавливает 20% от нанесенного урона", Effect.EffectType.CURSE));

        saveEffects();
    }

    private void saveEffects() {
        String json = gson.toJson(effects);
        sharedPreferences.edit().putString("effects_list", json).apply();
    }

    private void setupAddButtons() {
        findViewById(R.id.addPlayerBuffButton).setOnClickListener(v -> addNewEffect(Effect.EffectType.PLAYER_BUFF));
        findViewById(R.id.addPlayerDebuffButton).setOnClickListener(v -> addNewEffect(Effect.EffectType.PLAYER_DEBUFF));
        findViewById(R.id.addEnemyEffectButton).setOnClickListener(v -> addNewEffect(Effect.EffectType.ENEMY_EFFECT));
        findViewById(R.id.addCurseButton).setOnClickListener(v -> addNewEffect(Effect.EffectType.CURSE));
    }

    private void addNewEffect(Effect.EffectType type) {
        Effect newEffect = new Effect();
        newEffect.setName("Новый эффект");
        newEffect.setDescription("Описание эффекта...");
        newEffect.setType(type);
        effects.add(newEffect);
        saveEffects();
        displayEffects();

        Toast.makeText(this, "Эффект добавлен", Toast.LENGTH_SHORT).show();
    }

    private void displayEffects() {
        playerBuffContainer.removeAllViews();
        playerDebuffContainer.removeAllViews();
        enemyEffectContainer.removeAllViews();
        curseContainer.removeAllViews();

        for (Effect effect : effects) {
            View effectView = createEffectView(effect);
            switch (effect.getType()) {
                case PLAYER_BUFF:
                    playerBuffContainer.addView(effectView);
                    break;
                case PLAYER_DEBUFF:
                    playerDebuffContainer.addView(effectView);
                    break;
                case ENEMY_EFFECT:
                    enemyEffectContainer.addView(effectView);
                    break;
                case CURSE:
                    curseContainer.addView(effectView);
                    break;
            }
        }
    }

    private View createEffectView(Effect effect) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View effectView = inflater.inflate(R.layout.effect_item, null);

        // Настройка имени
        EditText nameInput = effectView.findViewById(R.id.effectName);
        nameInput.setText(effect.getName());
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                effect.setName(nameInput.getText().toString());
                saveEffects();
            }
        });

        // Настройка описания
        EditText descriptionInput = effectView.findViewById(R.id.effectDescription);
        descriptionInput.setText(effect.getDescription());
        descriptionInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                effect.setDescription(descriptionInput.getText().toString());
                saveEffects();
            }
        });

        // Настройка изображения
        setupEffectImage(effectView, effect);

        // Кнопка удаления
        ImageButton deleteButton = effectView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog(effect, effectView));

        return effectView;
    }

    private void setupEffectImage(View effectView, Effect effect) {
        ImageView effectImage = effectView.findViewById(R.id.effectImage);
        LinearLayout noImageLayout = effectView.findViewById(R.id.noImageLayout);
        LinearLayout imageButtonsLayout = effectView.findViewById(R.id.imageButtonsLayout);
        Button addImageButton = effectView.findViewById(R.id.addImageButton);
        Button changeImageButton = effectView.findViewById(R.id.changeImageButton);
        Button removeImageButton = effectView.findViewById(R.id.removeImageButton);

        // Загрузка существующего изображения
        if (effect.getImagePath() != null && !effect.getImagePath().isEmpty()) {
            File imgFile = new File(effect.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (bitmap != null) {
                    effectImage.setImageBitmap(bitmap);
                    effectImage.setVisibility(View.VISIBLE);
                    noImageLayout.setVisibility(View.GONE);
                    imageButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        addImageButton.setOnClickListener(v -> {
            currentEffectId = effect.getId();
            currentImageView = effectImage;
            currentNoImageLayout = noImageLayout;
            currentButtonsLayout = imageButtonsLayout;
            showImagePickerDialog();
        });

        changeImageButton.setOnClickListener(v -> {
            currentEffectId = effect.getId();
            currentImageView = effectImage;
            currentNoImageLayout = noImageLayout;
            currentButtonsLayout = imageButtonsLayout;
            showImagePickerDialog();
        });

        removeImageButton.setOnClickListener(v -> {
            if (effect.getImagePath() != null && !effect.getImagePath().isEmpty()) {
                new File(effect.getImagePath()).delete();
            }
            effect.setImagePath("");
            effectImage.setVisibility(View.GONE);
            noImageLayout.setVisibility(View.VISIBLE);
            imageButtonsLayout.setVisibility(View.GONE);
            saveEffects();
            Toast.makeText(this, "Изображение удалено", Toast.LENGTH_SHORT).show();
        });
    }

    private void showDeleteConfirmationDialog(Effect effect, View effectView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Подтверждение удаления");
        builder.setMessage("Вы уверены, что хотите удалить эффект \"" + effect.getName() + "\"?");
        builder.setPositiveButton("Удалить", (dialog, which) -> {
            if (effect.getImagePath() != null && !effect.getImagePath().isEmpty()) {
                new File(effect.getImagePath()).delete();
            }
            effects.remove(effect);
            saveEffects();
            displayEffects();
            Toast.makeText(this, "Эффект удален", Toast.LENGTH_SHORT).show();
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
                        saveImageToEffect(imagePath);
                    }
                }
            } else if (requestCode == REQUEST_IMAGE_PICK) {
                Uri selectedImage = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);
                    String imagePath = saveBitmapToFile(bitmap);
                    if (imagePath != null) {
                        saveImageToEffect(imagePath);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void saveImageToEffect(String imagePath) {
        for (Effect effect : effects) {
            if (effect.getId().equals(currentEffectId)) {
                if (effect.getImagePath() != null && !effect.getImagePath().isEmpty()) {
                    new File(effect.getImagePath()).delete();
                }
                effect.setImagePath(imagePath);
                saveEffects();
                break;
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
                if (currentButtonsLayout != null) {
                    currentButtonsLayout.setVisibility(View.VISIBLE);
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
            Intent intent = new Intent(EffectsActivity.this, MainActivity.class);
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

        bottomNavigation.setSelectedItemId(R.id.navigation_effects);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_characters) {
                startActivity(new Intent(EffectsActivity.this, CharactersActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_map) {
                startActivity(new Intent(EffectsActivity.this, MapActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(EffectsActivity.this, ItemsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_effects) {
                return true;
            } else if (itemId == R.id.navigation_enemies) {
                startActivity(new Intent(EffectsActivity.this, EnemiesActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
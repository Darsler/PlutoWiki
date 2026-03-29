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

public class ItemsActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<Item> keychains;

    private EditText ringsDescription;
    private ImageView ringsImage;
    private LinearLayout noRingsImageLayout;
    private LinearLayout ringsImageButtonsLayout;
    private LinearLayout keychainsContainer;

    // Переменные для работы с камерой
    private String currentActionType; // "rings", "keychain"
    private String currentKeychainId;
    private ImageView currentImageView;
    private LinearLayout currentNoImageLayout;
    private LinearLayout currentButtonsLayout;
    private View currentKeychainView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        gson = new Gson();
        sharedPreferences = getSharedPreferences("PlutoWikiPrefs", Context.MODE_PRIVATE);

        ringsDescription = findViewById(R.id.ringsDescription);
        ringsImage = findViewById(R.id.ringsImage);
        noRingsImageLayout = findViewById(R.id.noRingsImageLayout);
        ringsImageButtonsLayout = findViewById(R.id.ringsImageButtonsLayout);
        keychainsContainer = findViewById(R.id.keychainsContainer);

        // Загрузка данных
        loadData();

        // Настройка клика по логотипу
        setupLogoClick();

        // Настройка навигации
        setupNavigation();

        // Настройка блока колец
        setupRingsSection();

        // Настройка блока брелков
        setupKeychainsSection();

        // Отображение брелков
        displayKeychains();
    }

    private void loadData() {
        // Загрузка описания колец
        String savedRingsDescription = sharedPreferences.getString("rings_description",
                "Магические кольца, наделяющие своего владельца невероятной силой. Каждое кольцо имеет уникальные свойства и историю.");
        ringsDescription.setText(savedRingsDescription);

        ringsDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                saveRingsDescription();
            }
        });

        // Загрузка изображения колец
        String ringsImagePath = sharedPreferences.getString("rings_image", "");
        if (!ringsImagePath.isEmpty()) {
            File imgFile = new File(ringsImagePath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(ringsImagePath);
                if (bitmap != null) {
                    ringsImage.setImageBitmap(bitmap);
                    ringsImage.setVisibility(View.VISIBLE);
                    noRingsImageLayout.setVisibility(View.GONE);
                    ringsImageButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        // Загрузка брелков
        String json = sharedPreferences.getString("keychains_list", "");
        if (json.isEmpty()) {
            keychains = new ArrayList<>();
            addSampleKeychains();
        } else {
            Type type = new TypeToken<ArrayList<Item>>(){}.getType();
            keychains = gson.fromJson(json, type);
        }
    }

    private void addSampleKeychains() {
        Item keychain1 = new Item("Серебряный брелок с эльфийской руной", "");
        Item keychain2 = new Item("Кожаный брелок с символом дракона", "");

        keychains.add(keychain1);
        keychains.add(keychain2);

        saveKeychains();
    }

    private void saveRingsDescription() {
        String description = ringsDescription.getText().toString();
        sharedPreferences.edit().putString("rings_description", description).apply();
    }

    private void saveKeychains() {
        String json = gson.toJson(keychains);
        sharedPreferences.edit().putString("keychains_list", json).apply();
    }

    private void setupRingsSection() {
        // Кнопка добавления изображения для колец
        findViewById(R.id.addRingsImageButton).setOnClickListener(v -> {
            currentActionType = "rings";
            // Сохраняем ссылки на UI элементы для обновления
            currentImageView = ringsImage;
            currentNoImageLayout = noRingsImageLayout;
            currentButtonsLayout = ringsImageButtonsLayout;
            showImagePickerDialog();
        });

        // Кнопка изменения изображения
        findViewById(R.id.changeRingsImageButton).setOnClickListener(v -> {
            currentActionType = "rings";
            currentImageView = ringsImage;
            currentNoImageLayout = noRingsImageLayout;
            currentButtonsLayout = ringsImageButtonsLayout;
            showImagePickerDialog();
        });

        // Кнопка удаления изображения
        findViewById(R.id.removeRingsImageButton).setOnClickListener(v -> {
            // Удаляем файл
            String currentPath = sharedPreferences.getString("rings_image", "");
            if (!currentPath.isEmpty()) {
                new File(currentPath).delete();
            }
            sharedPreferences.edit().remove("rings_image").apply();
            ringsImage.setVisibility(View.GONE);
            ringsImage.setImageBitmap(null);
            noRingsImageLayout.setVisibility(View.VISIBLE);
            ringsImageButtonsLayout.setVisibility(View.GONE);
            Toast.makeText(this, "Изображение удалено", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupKeychainsSection() {
        findViewById(R.id.addKeychainButton).setOnClickListener(v -> addNewKeychain());
    }

    private void addNewKeychain() {
        Item newKeychain = new Item();
        newKeychain.setDescription("Новый брелок");
        keychains.add(newKeychain);
        saveKeychains();
        displayKeychains();

        Toast.makeText(this, "Брелок добавлен", Toast.LENGTH_SHORT).show();
    }

    private void displayKeychains() {
        keychainsContainer.removeAllViews();

        for (Item keychain : keychains) {
            keychainsContainer.addView(createKeychainView(keychain));
        }
    }

    private View createKeychainView(Item keychain) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View keychainView = inflater.inflate(R.layout.keychain_item, null);

        // Настройка описания
        EditText descriptionInput = keychainView.findViewById(R.id.keychainDescription);
        descriptionInput.setText(keychain.getDescription());
        descriptionInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                keychain.setDescription(descriptionInput.getText().toString());
                saveKeychains();
            }
        });

        // Настройка изображения (только отображение, без кнопок управления)
        ImageView keychainImage = keychainView.findViewById(R.id.keychainImage);
        LinearLayout noImageLayout = keychainView.findViewById(R.id.noImageLayout);
        Button addImageButton = keychainView.findViewById(R.id.addImageButton);

        // Скрываем кнопки управления изображением (они не нужны)
        LinearLayout imageButtonsLayout = keychainView.findViewById(R.id.imageButtonsLayout);
        imageButtonsLayout.setVisibility(View.GONE);

        // Загрузка существующего изображения
        if (keychain.getImagePath() != null && !keychain.getImagePath().isEmpty()) {
            File imgFile = new File(keychain.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (bitmap != null) {
                    keychainImage.setImageBitmap(bitmap);
                    keychainImage.setVisibility(View.VISIBLE);
                    noImageLayout.setVisibility(View.GONE);
                }
            }
        }

        // Кнопка добавления/изменения изображения
        addImageButton.setOnClickListener(v -> {
            currentActionType = "keychain";
            currentKeychainId = keychain.getId();
            currentImageView = keychainImage;
            currentNoImageLayout = noImageLayout;
            currentKeychainView = keychainView;
            showImagePickerDialog();
        });

        // Кнопка удаления брелка
        Button deleteButton = keychainView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> showDeleteKeychainDialog(keychain, keychainView));

        return keychainView;
    }

    private void showDeleteKeychainDialog(Item keychain, View keychainView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Подтверждение удаления");
        builder.setMessage("Вы уверены, что хотите удалить этот брелок?");
        builder.setPositiveButton("Удалить", (dialog, which) -> {
            // Удаляем файл изображения
            if (keychain.getImagePath() != null && !keychain.getImagePath().isEmpty()) {
                new File(keychain.getImagePath()).delete();
            }
            keychains.remove(keychain);
            saveKeychains();
            displayKeychains();
            Toast.makeText(this, "Брелок удален", Toast.LENGTH_SHORT).show();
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
        if (currentActionType.equals("rings")) {
            // Сохраняем для колец
            String oldPath = sharedPreferences.getString("rings_image", "");
            if (!oldPath.isEmpty()) {
                new File(oldPath).delete();
            }
            sharedPreferences.edit().putString("rings_image", imagePath).apply();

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
            Toast.makeText(this, "Изображение для колец добавлено", Toast.LENGTH_SHORT).show();

        } else if (currentActionType.equals("keychain")) {
            // Сохраняем для брелка
            for (Item keychain : keychains) {
                if (keychain.getId().equals(currentKeychainId)) {
                    // Удаляем старое изображение
                    if (keychain.getImagePath() != null && !keychain.getImagePath().isEmpty()) {
                        new File(keychain.getImagePath()).delete();
                    }
                    keychain.setImagePath(imagePath);
                    saveKeychains();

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
                    break;
                }
            }
            Toast.makeText(this, "Изображение для брелка добавлено", Toast.LENGTH_SHORT).show();
        }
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
            Intent intent = new Intent(ItemsActivity.this, MainActivity.class);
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

        bottomNavigation.setSelectedItemId(R.id.navigation_items);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_characters) {
                startActivity(new Intent(ItemsActivity.this, CharactersActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_map) {
                startActivity(new Intent(ItemsActivity.this, MapActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                return true;
            } else if (itemId == R.id.navigation_effects) {
                startActivity(new Intent(ItemsActivity.this, EffectsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_enemies) {
                startActivity(new Intent(ItemsActivity.this, EnemiesActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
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

public class MapActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<Location> locations;

    private LinearLayout locationsContainer;
    private EditText worldDescription;

    // Переменные для работы с камерой
    private String currentActionType; // "world_description", "location_image1", "location_image2"
    private String currentLocationId;
    private int currentImageNumber; // 1 или 2
    private ImageView currentImageView;
    private FrameLayout currentImageContainer;
    private LinearLayout currentNoImageLayout;
    private LinearLayout currentButtonsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        gson = new Gson();
        sharedPreferences = getSharedPreferences("PlutoWikiPrefs", Context.MODE_PRIVATE);

        locationsContainer = findViewById(R.id.locationsContainer);
        worldDescription = findViewById(R.id.worldDescription);

        // Загрузка данных
        loadData();

        // Настройка клика по логотипу
        setupLogoClick();

        // Настройка навигации
        setupNavigation();

        // Кнопка добавления локации
        findViewById(R.id.addLocationButton).setOnClickListener(v -> addNewLocation());

        // Отображение локаций
        displayLocations();
    }

    private void loadData() {
        // Загрузка описания мира
        String savedDescription = sharedPreferences.getString("world_description",
                "Добро пожаловать в удивительный мир игры! Здесь вас ждут захватывающие приключения.");
        worldDescription.setText(savedDescription);

        worldDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                saveWorldDescription();
            }
        });

        // Загрузка локаций
        String json = sharedPreferences.getString("locations_list", "");
        if (json.isEmpty()) {
            locations = new ArrayList<>();
            addSampleLocations();
        } else {
            Type type = new TypeToken<ArrayList<Location>>(){}.getType();
            locations = gson.fromJson(json, type);
        }
    }

    private void addSampleLocations() {
        Location forest = new Location("Таинственный лес", "Древний лес, полный загадок и опасных существ.", false);
        Location castle = new Location("Замок Тьмы", "Мрачный замок, где обитает главный злодей.", true);

        locations.add(forest);
        locations.add(castle);

        saveLocations();
    }

    private void saveWorldDescription() {
        String description = worldDescription.getText().toString();
        sharedPreferences.edit().putString("world_description", description).apply();
    }

    private void saveLocations() {
        String json = gson.toJson(locations);
        sharedPreferences.edit().putString("locations_list", json).apply();
    }

    private void displayLocations() {
        locationsContainer.removeAllViews();

        for (Location location : locations) {
            locationsContainer.addView(createLocationView(location));
        }
    }

    private View createLocationView(Location location) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View locationView = inflater.inflate(R.layout.location_item, null);

        // Настройка имени
        EditText nameInput = locationView.findViewById(R.id.locationName);
        nameInput.setText(location.getName());
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                location.setName(nameInput.getText().toString());
                saveLocations();
            }
        });

        // Настройка описания
        EditText descriptionInput = locationView.findViewById(R.id.locationDescription);
        descriptionInput.setText(location.getDescription());
        descriptionInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                location.setDescription(descriptionInput.getText().toString());
                saveLocations();
            }
        });

        // Настройка первого изображения
        setupImage(locationView, location,
                R.id.image1, R.id.image1Container, R.id.noImage1Layout, R.id.image1ButtonsLayout,
                R.id.addImage1Button, R.id.changeImage1Button, R.id.removeImage1Button,
                location.getImagePath(), 1);

        // Настройка второго изображения
        setupImage(locationView, location,
                R.id.image2, R.id.image2Container, R.id.noImage2Layout, R.id.image2ButtonsLayout,
                R.id.addImage2Button, R.id.changeImage2Button, R.id.removeImage2Button,
                location.getSecondImagePath(), 2);

        // Кнопка удаления
        ImageButton deleteButton = locationView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog(location, locationView));

        return locationView;
    }

    private void setupImage(View locationView, Location location,
                            int imageViewId, int containerId, int noImageLayoutId, int buttonsLayoutId,
                            int addButtonId, int changeButtonId, int removeButtonId,
                            String imagePath, int imageNumber) {

        ImageView imageView = locationView.findViewById(imageViewId);
        FrameLayout container = locationView.findViewById(containerId);
        LinearLayout noImageLayout = locationView.findViewById(noImageLayoutId);
        LinearLayout buttonsLayout = locationView.findViewById(buttonsLayoutId);
        Button addButton = locationView.findViewById(addButtonId);
        Button changeButton = locationView.findViewById(changeButtonId);
        Button removeButton = locationView.findViewById(removeButtonId);

        // Загрузка существующего изображения
        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    imageView.setVisibility(View.VISIBLE);
                    noImageLayout.setVisibility(View.GONE);
                    buttonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        // Обработчики кнопок
        addButton.setOnClickListener(v -> {
            currentActionType = "location_image" + imageNumber;
            currentLocationId = location.getId();
            currentImageNumber = imageNumber;
            currentImageView = imageView;
            currentImageContainer = container;
            currentNoImageLayout = noImageLayout;
            currentButtonsLayout = buttonsLayout;
            showImagePickerDialog();
        });

        changeButton.setOnClickListener(v -> {
            currentActionType = "location_image" + imageNumber;
            currentLocationId = location.getId();
            currentImageNumber = imageNumber;
            currentImageView = imageView;
            currentImageContainer = container;
            currentNoImageLayout = noImageLayout;
            currentButtonsLayout = buttonsLayout;
            showImagePickerDialog();
        });

        removeButton.setOnClickListener(v -> {
            if (imageNumber == 1) {
                location.setImagePath("");
            } else {
                location.setSecondImagePath("");
            }
            imageView.setVisibility(View.GONE);
            noImageLayout.setVisibility(View.VISIBLE);
            buttonsLayout.setVisibility(View.GONE);
            saveLocations();
            Toast.makeText(this, "Изображение удалено", Toast.LENGTH_SHORT).show();
        });
    }

    private void addNewLocation() {
        Location newLocation = new Location();
        newLocation.setName("Новая локация");
        newLocation.setDescription("Описание локации...");
        locations.add(newLocation);
        saveLocations();
        displayLocations();

        Toast.makeText(this, "Локация добавлена", Toast.LENGTH_SHORT).show();
    }

    private void showDeleteConfirmationDialog(Location location, View locationView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Подтверждение удаления");
        builder.setMessage("Вы уверены, что хотите удалить локацию \"" + location.getName() + "\"?");
        builder.setPositiveButton("Удалить", (dialog, which) -> {
            // Удаляем файлы изображений
            if (location.getImagePath() != null && !location.getImagePath().isEmpty()) {
                new File(location.getImagePath()).delete();
            }
            if (location.getSecondImagePath() != null && !location.getSecondImagePath().isEmpty()) {
                new File(location.getSecondImagePath()).delete();
            }
            locations.remove(location);
            saveLocations();
            displayLocations();
            Toast.makeText(this, "Локация удалена", Toast.LENGTH_SHORT).show();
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

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE && data != null) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                if (imageBitmap != null) {
                    String imagePath = saveBitmapToFile(imageBitmap);
                    if (imagePath != null) {
                        saveImageToLocation(imagePath);
                    }
                }
            } else if (requestCode == REQUEST_IMAGE_PICK && data != null) {
                Uri selectedImage = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);
                    String imagePath = saveBitmapToFile(bitmap);
                    if (imagePath != null) {
                        saveImageToLocation(imagePath);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void saveImageToLocation(String imagePath) {
        for (Location location : locations) {
            if (location.getId().equals(currentLocationId)) {
                if (currentImageNumber == 1) {
                    // Удаляем старое изображение
                    if (location.getImagePath() != null && !location.getImagePath().isEmpty()) {
                        new File(location.getImagePath()).delete();
                    }
                    location.setImagePath(imagePath);
                } else {
                    // Удаляем старое изображение
                    if (location.getSecondImagePath() != null && !location.getSecondImagePath().isEmpty()) {
                        new File(location.getSecondImagePath()).delete();
                    }
                    location.setSecondImagePath(imagePath);
                }
                saveLocations();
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
            Intent intent = new Intent(MapActivity.this, MainActivity.class);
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

        bottomNavigation.setSelectedItemId(R.id.navigation_map);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_characters) {
                startActivity(new Intent(MapActivity.this, CharactersActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_map) {
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(MapActivity.this, ItemsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_effects) {
                startActivity(new Intent(MapActivity.this, EffectsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_enemies) {
                startActivity(new Intent(MapActivity.this, EnemiesActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
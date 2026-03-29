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
import android.widget.ScrollView;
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

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<MainContentItem> contentItems;

    private EditText gameDescription;
    private LinearLayout contentContainer;

    // Переменные для работы с камерой
    private String currentContentItemId;
    private ImageView currentImageView;
    private LinearLayout currentNoImageLayout;
    private LinearLayout currentButtonsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gson = new Gson();
        sharedPreferences = getSharedPreferences("PlutoWikiPrefs", Context.MODE_PRIVATE);

        gameDescription = findViewById(R.id.gameDescription);
        contentContainer = findViewById(R.id.contentContainer);

        // Загрузка данных
        loadData();

        // Настройка клика по логотипу
        setupLogoClick();

        // Настройка навигации
        setupNavigation();

        // Кнопки добавления
        findViewById(R.id.addTextButton).setOnClickListener(v -> addTextItem());
        findViewById(R.id.addImageButton).setOnClickListener(v -> addImageItem());

        // Отображение контента
        displayContentItems();
    }

    private void loadData() {
        // Загрузка описания игры
        String savedDescription = sharedPreferences.getString("game_description",
                "Добро пожаловать в удивительный мир игры! Здесь вы найдете всю необходимую информацию о персонажах, предметах, эффектах и противниках.");
        gameDescription.setText(savedDescription);

        gameDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                saveGameDescription();
            }
        });

        // Загрузка контентных блоков
        String json = sharedPreferences.getString("main_content_items", "");
        if (json.isEmpty()) {
            contentItems = new ArrayList<>();
            // Добавляем примеры для демонстрации
            addSampleContent();
        } else {
            Type type = new TypeToken<ArrayList<MainContentItem>>(){}.getType();
            contentItems = gson.fromJson(json, type);
        }
    }

    private void addSampleContent() {
        MainContentItem text1 = new MainContentItem("text", "Это пример текстового блока. Вы можете добавлять столько текстовых блоков, сколько захотите!", "");
        MainContentItem text2 = new MainContentItem("text", "Здесь можно описать особенности игры, рассказать о мире и его обитателях.", "");
        MainContentItem image1 = new MainContentItem("image", "", "");

        contentItems.add(text1);
        contentItems.add(image1);
        contentItems.add(text2);

        saveContentItems();
    }

    private void saveGameDescription() {
        String description = gameDescription.getText().toString();
        sharedPreferences.edit().putString("game_description", description).apply();
    }

    private void saveContentItems() {
        String json = gson.toJson(contentItems);
        sharedPreferences.edit().putString("main_content_items", json).apply();
    }

    private void addTextItem() {
        MainContentItem newItem = new MainContentItem("text", "Новый текстовый блок", "");
        contentItems.add(newItem);
        saveContentItems();
        displayContentItems();

        Toast.makeText(this, "Текстовый блок добавлен", Toast.LENGTH_SHORT).show();
    }

    private void addImageItem() {
        MainContentItem newItem = new MainContentItem("image", "", "");
        contentItems.add(newItem);
        saveContentItems();
        displayContentItems();

        Toast.makeText(this, "Блок изображения добавлен", Toast.LENGTH_SHORT).show();
    }

    private void displayContentItems() {
        contentContainer.removeAllViews();

        for (MainContentItem item : contentItems) {
            if (item.getType().equals("text")) {
                contentContainer.addView(createTextView(item));
            } else if (item.getType().equals("image")) {
                contentContainer.addView(createImageView(item));
            }
        }
    }

    private View createTextView(MainContentItem item) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View textView = inflater.inflate(R.layout.content_text_item, null);

        EditText textContent = textView.findViewById(R.id.textContent);
        textContent.setText(item.getText());
        textContent.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                item.setText(textContent.getText().toString());
                saveContentItems();
            }
        });

        ImageButton deleteButton = textView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Подтверждение удаления");
            builder.setMessage("Вы уверены, что хотите удалить этот текстовый блок?");
            builder.setPositiveButton("Удалить", (dialog, which) -> {
                contentItems.remove(item);
                saveContentItems();
                displayContentItems();
                Toast.makeText(this, "Текстовый блок удален", Toast.LENGTH_SHORT).show();
            });
            builder.setNegativeButton("Отмена", null);
            builder.show();
        });

        return textView;
    }

    private View createImageView(MainContentItem item) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View imageView = inflater.inflate(R.layout.content_image_item, null);

        ImageView contentImage = imageView.findViewById(R.id.contentImage);
        LinearLayout noImageLayout = imageView.findViewById(R.id.noImageLayout);
        LinearLayout imageButtonsLayout = imageView.findViewById(R.id.imageButtonsLayout);
        Button addImageButton = imageView.findViewById(R.id.addImageButton);
        Button changeImageButton = imageView.findViewById(R.id.changeImageButton);
        Button removeImageButton = imageView.findViewById(R.id.removeImageButton);

        // Загрузка существующего изображения
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            File imgFile = new File(item.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(item.getImagePath());
                if (bitmap != null) {
                    contentImage.setImageBitmap(bitmap);
                    contentImage.setVisibility(View.VISIBLE);
                    noImageLayout.setVisibility(View.GONE);
                    imageButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        addImageButton.setOnClickListener(v -> {
            currentContentItemId = item.getId();
            currentImageView = contentImage;
            currentNoImageLayout = noImageLayout;
            currentButtonsLayout = imageButtonsLayout;
            showImagePickerDialog();
        });

        changeImageButton.setOnClickListener(v -> {
            currentContentItemId = item.getId();
            currentImageView = contentImage;
            currentNoImageLayout = noImageLayout;
            currentButtonsLayout = imageButtonsLayout;
            showImagePickerDialog();
        });

        removeImageButton.setOnClickListener(v -> {
            if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
                new File(item.getImagePath()).delete();
            }
            item.setImagePath("");
            contentImage.setVisibility(View.GONE);
            noImageLayout.setVisibility(View.VISIBLE);
            imageButtonsLayout.setVisibility(View.GONE);
            saveContentItems();
            Toast.makeText(this, "Изображение удалено", Toast.LENGTH_SHORT).show();
        });

        ImageButton deleteButton = imageView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Подтверждение удаления");
            builder.setMessage("Вы уверены, что хотите удалить этот блок с изображением?");
            builder.setPositiveButton("Удалить", (dialog, which) -> {
                if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
                    new File(item.getImagePath()).delete();
                }
                contentItems.remove(item);
                saveContentItems();
                displayContentItems();
                Toast.makeText(this, "Блок изображения удален", Toast.LENGTH_SHORT).show();
            });
            builder.setNegativeButton("Отмена", null);
            builder.show();
        });

        return imageView;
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
                        saveImageToItem(imagePath);
                    }
                }
            } else if (requestCode == REQUEST_IMAGE_PICK) {
                Uri selectedImage = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);
                    String imagePath = saveBitmapToFile(bitmap);
                    if (imagePath != null) {
                        saveImageToItem(imagePath);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void saveImageToItem(String imagePath) {
        for (MainContentItem item : contentItems) {
            if (item.getId().equals(currentContentItemId)) {
                if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
                    new File(item.getImagePath()).delete();
                }
                item.setImagePath(imagePath);
                saveContentItems();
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
            // На главной странице просто прокручиваем вверх
            ScrollView scrollView = findViewById(R.id.scrollView);
            if (scrollView != null) {
                scrollView.smoothScrollTo(0, 0);
            }
        });
    }

    private void setupNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        for (int i = 0; i < bottomNavigation.getMenu().size(); i++) {
            bottomNavigation.getMenu().getItem(i).setEnabled(true);
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_characters) {
                startActivity(new Intent(MainActivity.this, CharactersActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.navigation_map) {
                startActivity(new Intent(MainActivity.this, MapActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(MainActivity.this, ItemsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.navigation_effects) {
                startActivity(new Intent(MainActivity.this, EffectsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.navigation_enemies) {
                startActivity(new Intent(MainActivity.this, EnemiesActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });
    }
}
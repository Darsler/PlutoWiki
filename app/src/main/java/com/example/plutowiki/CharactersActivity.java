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

public class CharactersActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<Character> characters;

    private LinearLayout charactersContainer;

    // Переменные для работы с камерой
    private String currentActionType; // "portrait", "hands", "spells"
    private String currentCharacterId;
    private ImageView currentImageView;
    private LinearLayout currentNoImageLayout;
    private LinearLayout currentButtonsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_characters);

        gson = new Gson();
        sharedPreferences = getSharedPreferences("PlutoWikiPrefs", Context.MODE_PRIVATE);

        charactersContainer = findViewById(R.id.charactersContainer);

        // Загрузка данных
        loadCharacters();

        // Настройка клика по логотипу
        setupLogoClick();

        // Настройка навигации
        setupNavigation();

        // Кнопка добавления персонажа
        findViewById(R.id.addCharacterButton).setOnClickListener(v -> addNewCharacter());

        // Отображение персонажей
        displayCharacters();
    }

    private void loadCharacters() {
        String json = sharedPreferences.getString("characters_list", "");
        if (json.isEmpty()) {
            characters = new ArrayList<>();
            addSampleCharacters();
        } else {
            Type type = new TypeToken<ArrayList<Character>>(){}.getType();
            characters = gson.fromJson(json, type);
        }
    }

    private void addSampleCharacters() {
        Character warrior = new Character("Воин", "Мастер ближнего боя, обладающий огромной силой и выносливостью.", false);
        warrior.getStartingItems().add(new Character.StartingItem("Стальной меч"));
        warrior.getStartingItems().add(new Character.StartingItem("Кожаный доспех"));

        Character mage = new Character("Маг", "Властелин стихий, способный наносить огромный урон на расстоянии.", false);
        mage.getStartingItems().add(new Character.StartingItem("Магический посох"));
        mage.getStartingItems().add(new Character.StartingItem("Свиток огня"));

        Character rogue = new Character("Разбойник", "Скрытный убийца, полагающийся на скорость и ловкость.", false);
        rogue.getStartingItems().add(new Character.StartingItem("Кинжалы"));
        rogue.getStartingItems().add(new Character.StartingItem("Метательные ножи"));

        characters.add(warrior);
        characters.add(mage);
        characters.add(rogue);

        saveCharacters();
    }

    private void saveCharacters() {
        String json = gson.toJson(characters);
        sharedPreferences.edit().putString("characters_list", json).apply();
    }

    private void addNewCharacter() {
        Character newCharacter = new Character();
        newCharacter.setName("Новый персонаж");
        newCharacter.setDescription("Описание персонажа...");
        characters.add(newCharacter);
        saveCharacters();
        displayCharacters();

        Toast.makeText(this, "Персонаж добавлен", Toast.LENGTH_SHORT).show();
    }

    private void displayCharacters() {
        charactersContainer.removeAllViews();

        for (Character character : characters) {
            charactersContainer.addView(createCharacterView(character));
        }
    }

    private View createCharacterView(Character character) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View characterView = inflater.inflate(R.layout.character_item, null);

        // Настройка имени
        EditText nameInput = characterView.findViewById(R.id.characterName);
        nameInput.setText(character.getName());
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                character.setName(nameInput.getText().toString());
                saveCharacters();
            }
        });

        // Настройка описания
        EditText descriptionInput = characterView.findViewById(R.id.characterDescription);
        descriptionInput.setText(character.getDescription());
        descriptionInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                character.setDescription(descriptionInput.getText().toString());
                saveCharacters();
            }
        });

        // Настройка портрета
        setupPortrait(characterView, character);

        // Настройка изображения рук
        setupHands(characterView, character);

        // Настройка изображения заклинаний
        setupSpellsImage(characterView, character);

        // Настройка стартовых предметов
        setupStartingItems(characterView, character);

        // Кнопка удаления персонажа
        ImageButton deleteButton = characterView.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog(character, characterView));

        return characterView;
    }

    private void setupPortrait(View characterView, Character character) {
        ImageView portraitImage = characterView.findViewById(R.id.portraitImage);
        LinearLayout noPortraitLayout = characterView.findViewById(R.id.noPortraitLayout);
        LinearLayout portraitButtonsLayout = characterView.findViewById(R.id.portraitButtonsLayout);
        Button addButton = characterView.findViewById(R.id.addPortraitButton);
        Button changeButton = characterView.findViewById(R.id.changePortraitButton);
        Button removeButton = characterView.findViewById(R.id.removePortraitButton);

        if (character.getPortraitPath() != null && !character.getPortraitPath().isEmpty()) {
            File imgFile = new File(character.getPortraitPath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(character.getPortraitPath());
                if (bitmap != null) {
                    portraitImage.setImageBitmap(bitmap);
                    portraitImage.setVisibility(View.VISIBLE);
                    noPortraitLayout.setVisibility(View.GONE);
                    portraitButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        addButton.setOnClickListener(v -> {
            currentActionType = "portrait";
            currentCharacterId = character.getId();
            currentImageView = portraitImage;
            currentNoImageLayout = noPortraitLayout;
            currentButtonsLayout = portraitButtonsLayout;
            showImagePickerDialog();
        });

        changeButton.setOnClickListener(v -> {
            currentActionType = "portrait";
            currentCharacterId = character.getId();
            currentImageView = portraitImage;
            currentNoImageLayout = noPortraitLayout;
            currentButtonsLayout = portraitButtonsLayout;
            showImagePickerDialog();
        });

        removeButton.setOnClickListener(v -> {
            if (character.getPortraitPath() != null && !character.getPortraitPath().isEmpty()) {
                new File(character.getPortraitPath()).delete();
            }
            character.setPortraitPath("");
            portraitImage.setVisibility(View.GONE);
            noPortraitLayout.setVisibility(View.VISIBLE);
            portraitButtonsLayout.setVisibility(View.GONE);
            saveCharacters();
            Toast.makeText(this, "Портрет удален", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupHands(View characterView, Character character) {
        ImageView handsImage = characterView.findViewById(R.id.handsImage);
        LinearLayout noHandsLayout = characterView.findViewById(R.id.noHandsLayout);
        LinearLayout handsButtonsLayout = characterView.findViewById(R.id.handsButtonsLayout);
        Button addButton = characterView.findViewById(R.id.addHandsButton);
        Button changeButton = characterView.findViewById(R.id.changeHandsButton);
        Button removeButton = characterView.findViewById(R.id.removeHandsButton);

        if (character.getHandsPath() != null && !character.getHandsPath().isEmpty()) {
            File imgFile = new File(character.getHandsPath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(character.getHandsPath());
                if (bitmap != null) {
                    handsImage.setImageBitmap(bitmap);
                    handsImage.setVisibility(View.VISIBLE);
                    noHandsLayout.setVisibility(View.GONE);
                    handsButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        addButton.setOnClickListener(v -> {
            currentActionType = "hands";
            currentCharacterId = character.getId();
            currentImageView = handsImage;
            currentNoImageLayout = noHandsLayout;
            currentButtonsLayout = handsButtonsLayout;
            showImagePickerDialog();
        });

        changeButton.setOnClickListener(v -> {
            currentActionType = "hands";
            currentCharacterId = character.getId();
            currentImageView = handsImage;
            currentNoImageLayout = noHandsLayout;
            currentButtonsLayout = handsButtonsLayout;
            showImagePickerDialog();
        });

        removeButton.setOnClickListener(v -> {
            if (character.getHandsPath() != null && !character.getHandsPath().isEmpty()) {
                new File(character.getHandsPath()).delete();
            }
            character.setHandsPath("");
            handsImage.setVisibility(View.GONE);
            noHandsLayout.setVisibility(View.VISIBLE);
            handsButtonsLayout.setVisibility(View.GONE);
            saveCharacters();
            Toast.makeText(this, "Изображение рук удалено", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSpellsImage(View characterView, Character character) {
        ImageView spellsImage = characterView.findViewById(R.id.spellsImage);
        LinearLayout noSpellsLayout = characterView.findViewById(R.id.noSpellsLayout);
        LinearLayout spellsButtonsLayout = characterView.findViewById(R.id.spellsButtonsLayout);
        Button addButton = characterView.findViewById(R.id.addSpellsButton);
        Button changeButton = characterView.findViewById(R.id.changeSpellsButton);
        Button removeButton = characterView.findViewById(R.id.removeSpellsButton);

        if (character.getSpellsPath() != null && !character.getSpellsPath().isEmpty()) {
            File imgFile = new File(character.getSpellsPath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(character.getSpellsPath());
                if (bitmap != null) {
                    spellsImage.setImageBitmap(bitmap);
                    spellsImage.setVisibility(View.VISIBLE);
                    noSpellsLayout.setVisibility(View.GONE);
                    spellsButtonsLayout.setVisibility(View.VISIBLE);
                }
            }
        }

        addButton.setOnClickListener(v -> {
            currentActionType = "spells";
            currentCharacterId = character.getId();
            currentImageView = spellsImage;
            currentNoImageLayout = noSpellsLayout;
            currentButtonsLayout = spellsButtonsLayout;
            showImagePickerDialog();
        });

        changeButton.setOnClickListener(v -> {
            currentActionType = "spells";
            currentCharacterId = character.getId();
            currentImageView = spellsImage;
            currentNoImageLayout = noSpellsLayout;
            currentButtonsLayout = spellsButtonsLayout;
            showImagePickerDialog();
        });

        removeButton.setOnClickListener(v -> {
            if (character.getSpellsPath() != null && !character.getSpellsPath().isEmpty()) {
                new File(character.getSpellsPath()).delete();
            }
            character.setSpellsPath("");
            spellsImage.setVisibility(View.GONE);
            noSpellsLayout.setVisibility(View.VISIBLE);
            spellsButtonsLayout.setVisibility(View.GONE);
            saveCharacters();
            Toast.makeText(this, "Изображение заклинаний удалено", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupStartingItems(View characterView, Character character) {
        LinearLayout itemsContainer = characterView.findViewById(R.id.itemsContainer);
        Button addItemButton = characterView.findViewById(R.id.addItemButton);

        itemsContainer.removeAllViews();
        for (Character.StartingItem item : character.getStartingItems()) {
            itemsContainer.addView(createStartingItemView(item, character));
        }

        addItemButton.setOnClickListener(v -> {
            Character.StartingItem newItem = new Character.StartingItem();
            newItem.setName("Новый предмет");
            character.getStartingItems().add(newItem);
            saveCharacters();
            setupStartingItems(characterView, character);
        });
    }

    private View createStartingItemView(Character.StartingItem item, Character character) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View itemView = inflater.inflate(R.layout.starting_item_row, null);

        EditText nameInput = itemView.findViewById(R.id.itemName);
        nameInput.setText(item.getName());
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                item.setName(nameInput.getText().toString());
                saveCharacters();
            }
        });

        ImageButton deleteButton = itemView.findViewById(R.id.deleteItemButton);
        deleteButton.setOnClickListener(v -> {
            character.getStartingItems().remove(item);
            saveCharacters();
            displayCharacters();
        });

        return itemView;
    }

    private void showDeleteConfirmationDialog(Character character, View characterView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Подтверждение удаления");
        builder.setMessage("Вы уверены, что хотите удалить персонажа \"" + character.getName() + "\"?");
        builder.setPositiveButton("Удалить", (dialog, which) -> {
            // Удаляем файлы изображений
            if (character.getPortraitPath() != null && !character.getPortraitPath().isEmpty()) {
                new File(character.getPortraitPath()).delete();
            }
            if (character.getHandsPath() != null && !character.getHandsPath().isEmpty()) {
                new File(character.getHandsPath()).delete();
            }
            if (character.getSpellsPath() != null && !character.getSpellsPath().isEmpty()) {
                new File(character.getSpellsPath()).delete();
            }
            characters.remove(character);
            saveCharacters();
            displayCharacters();
            Toast.makeText(this, "Персонаж удален", Toast.LENGTH_SHORT).show();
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
        for (Character character : characters) {
            if (character.getId().equals(currentCharacterId)) {
                if (currentActionType.equals("portrait")) {
                    if (character.getPortraitPath() != null && !character.getPortraitPath().isEmpty()) {
                        new File(character.getPortraitPath()).delete();
                    }
                    character.setPortraitPath(imagePath);
                } else if (currentActionType.equals("hands")) {
                    if (character.getHandsPath() != null && !character.getHandsPath().isEmpty()) {
                        new File(character.getHandsPath()).delete();
                    }
                    character.setHandsPath(imagePath);
                } else if (currentActionType.equals("spells")) {
                    if (character.getSpellsPath() != null && !character.getSpellsPath().isEmpty()) {
                        new File(character.getSpellsPath()).delete();
                    }
                    character.setSpellsPath(imagePath);
                }
                saveCharacters();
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
            Intent intent = new Intent(CharactersActivity.this, MainActivity.class);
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

        bottomNavigation.setSelectedItemId(R.id.navigation_characters);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_characters) {
                return true;
            } else if (itemId == R.id.navigation_map) {
                startActivity(new Intent(CharactersActivity.this, MapActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(CharactersActivity.this, ItemsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_effects) {
                startActivity(new Intent(CharactersActivity.this, EffectsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_enemies) {
                startActivity(new Intent(CharactersActivity.this, EnemiesActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
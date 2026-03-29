package com.example.plutowiki;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class PermissionHelper {

    private AppCompatActivity activity;
    private PermissionCallback callback;

    public interface PermissionCallback {
        void onPermissionsGranted();
        void onPermissionsDenied();
    }

    public PermissionHelper(AppCompatActivity activity, PermissionCallback callback) {
        this.activity = activity;
        this.callback = callback;
    }

    public boolean checkCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int cameraPermission = ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA);

            // Для Android 13+ также проверяем разрешение на чтение медиа
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                int readMediaPermission = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_MEDIA_IMAGES);
                return cameraPermission == PackageManager.PERMISSION_GRANTED &&
                        readMediaPermission == PackageManager.PERMISSION_GRANTED;
            } else {
                int storagePermission = ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE);
                return cameraPermission == PackageManager.PERMISSION_GRANTED &&
                        storagePermission == PackageManager.PERMISSION_GRANTED;
            }
        }
        return true;
    }

    public void requestPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.CAMERA);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        activity.requestPermissions(permissions.toArray(new String[0]), 100);
    }

    public void showPermissionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Необходимо разрешение");
        builder.setMessage("Для использования камеры необходимо предоставить разрешение. Вы можете разрешить доступ в настройках приложения.");

        builder.setPositiveButton("Перейти в настройки", (dialog, which) -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(intent);
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> {
            dialog.dismiss();
            if (callback != null) {
                callback.onPermissionsDenied();
            }
        });

        builder.setCancelable(false);
        builder.show();
    }
}
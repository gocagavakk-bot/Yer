package com.yeralti3d.app;

import android.Manifest;
import androidx.activity.ComponentActivity;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.Executor;

public class MainActivity extends ComponentActivity {
    private static final int CAMERA_PERMISSION_REQUEST = 41;
    private PreviewView previewView;
    private TextView status;
    private Button sessionButton;
    private ImageCapture imageCapture;
    private boolean sessionActive = false;
    private int capturedCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        if (hasCameraPermission()) startCamera();
        else ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 24, 20, 20);
        root.setBackgroundColor(0xFF0C121C);

        TextView title = new TextView(this);
        title.setText("YERALTI 3D");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setText("Kamera izni bekleniyor");
        status.setTextColor(0xFF64DCAA);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = 8;
        statusParams.bottomMargin = 12;
        root.addView(status, statusParams);

        previewView = new PreviewView(this);
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(previewView, previewParams);

        sessionButton = new Button(this);
        sessionButton.setText("TARAMA OTURUMUNU BAŞLAT");
        sessionButton.setOnClickListener(v -> toggleSession());
        LinearLayout.LayoutParams sessionParams = new LinearLayout.LayoutParams(-1, -2);
        sessionParams.topMargin = 12;
        root.addView(sessionButton, sessionParams);

        Button captureButton = new Button(this);
        captureButton.setText("FOTOĞRAF ÇEK");
        captureButton.setOnClickListener(v -> capturePhoto());
        root.addView(captureButton, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = new TextView(this);
        hint.setText("Nesnenin çevresinden farklı açılarda fotoğraf çekin. Görüntüler Galeri'ye kaydedilir. Bu sürüm henüz 3D model üretmez.");
        hint.setTextColor(0xFFB8C1CC);
        hint.setTextSize(12);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = 8;
        root.addView(hint, hintParams);

        setContentView(root);
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                provider.unbindAll();
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA,
                        preview, imageCapture);
                status.setText("Kamera hazır · 0 fotoğraf");
            } catch (Exception e) {
                status.setText("Kamera başlatılamadı: " + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void toggleSession() {
        sessionActive = !sessionActive;
        sessionButton.setText(sessionActive ? "TARAMA OTURUMUNU BİTİR" : "TARAMA OTURUMUNU BAŞLAT");
        status.setText(sessionActive
                ? "Oturum açık · " + capturedCount + " fotoğraf"
                : "Oturum durdu · " + capturedCount + " fotoğraf kaydedildi");
    }

    private void capturePhoto() {
        if (imageCapture == null) {
            status.setText("Kamera henüz hazır değil");
            return;
        }
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                .format(System.currentTimeMillis());
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, "Yeralti3D_" + stamp + ".jpg");
        values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT >= 29) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Yeralti3D");
        }
        ImageCapture.OutputFileOptions options = new ImageCapture.OutputFileOptions.Builder(
                getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build();
        Executor executor = ContextCompat.getMainExecutor(this);
        imageCapture.takePicture(options, executor, new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(ImageCapture.OutputFileResults result) {
                capturedCount++;
                status.setText("Kaydedildi · " + capturedCount + " fotoğraf"
                        + (sessionActive ? " · Oturum açık" : ""));
            }

            @Override
            public void onError(ImageCaptureException exception) {
                status.setText("Fotoğraf kaydedilemedi: " + exception.getMessage());
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                status.setText("Kamera izni verilmedi. Ayarlardan izin verebilirsiniz.");
            }
        }
    }
}
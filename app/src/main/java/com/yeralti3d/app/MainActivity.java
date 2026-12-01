package com.yeralti3d.app;

import android.Manifest;
import androidx.activity.ComponentActivity;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.camera.core.Camera;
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
import java.util.Date;
import java.util.Locale;

public class MainActivity extends ComponentActivity {
    private static final int CAMERA_PERMISSION_REQUEST = 41;
    private PreviewView previewView;
    private TextView status, guidance, countView;
    private Button sessionButton, captureButton, lensButton, flashButton;
    private ImageCapture imageCapture;
    private Camera camera;
    private boolean sessionActive = false, frontCamera = false, flashEnabled = false;
    private int capturedCount = 0, angleIndex = 0;
    private String sessionName = "";
    private final String[] angles = {
        "Ön yüz: nesnenin tam karşısından çekin",
        "Sağ ön: yaklaşık 45° açıya geçin",
        "Sağ yan: nesnenin sağ tarafından çekin",
        "Arka sağ: arka yüzü çaprazdan çekin",
        "Arka yüz: nesnenin arkasına geçin",
        "Arka sol: arka yüzü diğer çaprazdan çekin",
        "Sol yan: nesnenin sol tarafından çekin",
        "Sol ön: başlangıç noktasına yaklaşın",
        "Üst açı: kamerayı hafif yukarıdan tutun",
        "Alt açı: güvenliyse hafif aşağıdan çekin"
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
        if (hasCameraPermission()) startCamera();
        else ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label);
        return b;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(14));
        root.setBackgroundColor(0xFF0B111B);

        TextView title = text("YERALTI 3D", 25, 0xFFFFFFFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        status = text("Kamera izni bekleniyor", 13, 0xFF69DDB0);
        root.addView(status, new LinearLayout.LayoutParams(-1, dp(32)));

        previewView = new PreviewView(this);
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        root.addView(previewView, previewParams);

        guidance = text("Tarama için oturumu başlatın", 14, 0xFFFFFFFF);
        guidance.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(guidance, new LinearLayout.LayoutParams(-1, -2));

        countView = text("0 fotoğraf · 10 açı önerisi", 12, 0xFFB7C2D0);
        root.addView(countView, new LinearLayout.LayoutParams(-1, dp(26)));

        sessionButton = button("＋  YENİ TARAMA OTURUMU");
        sessionButton.setOnClickListener(v -> toggleSession());
        root.addView(sessionButton, new LinearLayout.LayoutParams(-1, -2));

        captureButton = button("●  FOTOĞRAF ÇEK");
        captureButton.setEnabled(false);
        captureButton.setOnClickListener(v -> capturePhoto());
        root.addView(captureButton, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        lensButton = button("KAMERA DEĞİŞTİR");
        lensButton.setOnClickListener(v -> switchCamera());
        flashButton = button("Flaş: Kapalı");
        flashButton.setOnClickListener(v -> toggleFlash());
        tools.addView(lensButton, new LinearLayout.LayoutParams(0, -2, 1));
        tools.addView(flashButton, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(tools);

        Button history = button("OTURUM BİLGİSİ");
        history.setOnClickListener(v -> showSessionInfo());
        root.addView(history, new LinearLayout.LayoutParams(-1, -2));

        TextView note = text("Fotoğraflar Pictures/Yeralti3D klasörüne kaydedilir. Bu sürüm çekim seti hazırlar; otomatik 3D model oluşturma henüz etkin değildir.", 11, 0xFF9AA8B8);
        note.setPadding(dp(4), dp(6), dp(4), 0);
        root.addView(note, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                imageCapture = new ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .setFlashMode(flashEnabled ? ImageCapture.FLASH_MODE_ON : ImageCapture.FLASH_MODE_OFF)
                    .build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                CameraSelector selector = frontCamera ? CameraSelector.DEFAULT_FRONT_CAMERA : CameraSelector.DEFAULT_BACK_CAMERA;
                provider.unbindAll();
                camera = provider.bindToLifecycle(this, selector, preview, imageCapture);
                flashButton.setEnabled(!frontCamera && camera.getCameraInfo().hasFlashUnit());
                status.setText("Kamera hazır · " + (frontCamera ? "Ön kamera" : "Arka kamera"));
            } catch (Exception e) {
                status.setText("Kamera açılamadı: " + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void switchCamera() {
        frontCamera = !frontCamera;
        startCamera();
    }

    private void toggleFlash() {
        flashEnabled = !flashEnabled;
        flashButton.setText("Flaş: " + (flashEnabled ? "Açık" : "Kapalı"));
        startCamera();
    }

    private void toggleSession() {
        if (!sessionActive) {
            sessionActive = true;
            capturedCount = 0;
            angleIndex = 0;
            sessionName = "Tarama_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            sessionButton.setText("■  OTURUMU BİTİR");
            captureButton.setEnabled(true);
            guidance.setText(angles[angleIndex]);
            status.setText("Oturum başladı · " + sessionName);
            updateCount();
        } else {
            sessionActive = false;
            sessionButton.setText("＋  YENİ TARAMA OTURUMU");
            captureButton.setEnabled(false);
            guidance.setText("Oturum tamamlandı. Yeni tarama başlatabilirsiniz.");
            status.setText("Tamamlandı · " + capturedCount + " fotoğraf");
            Toast.makeText(this, capturedCount + " fotoğraf kaydedildi", Toast.LENGTH_LONG).show();
        }
    }

    private void updateCount() {
        countView.setText(capturedCount + " fotoğraf · " + Math.min(angleIndex, angles.length) + "/" + angles.length + " açı önerisi");
    }

    private void capturePhoto() {
        if (!sessionActive) {
            status.setText("Önce yeni tarama oturumu başlatın");
            return;
        }
        if (imageCapture == null) {
            status.setText("Kamera henüz hazır değil");
            return;
        }
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, sessionName + "_" + stamp + ".jpg");
        values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT >= 29) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Yeralti3D/" + sessionName);
        }
        ImageCapture.OutputFileOptions options = new ImageCapture.OutputFileOptions.Builder(
            getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build();

        captureButton.setEnabled(false);
        imageCapture.takePicture(options, ContextCompat.getMainExecutor(this), new ImageCapture.OnImageSavedCallback() {
            @Override public void onImageSaved(ImageCapture.OutputFileResults result) {
                capturedCount++;
                angleIndex = Math.min(angleIndex + 1, angles.length);
                status.setText("Fotoğraf kaydedildi");
                guidance.setText(angleIndex < angles.length ? angles[angleIndex] : "Açı önerileri tamamlandı. Ek detay fotoğrafları çekebilirsiniz.");
                updateCount();
                captureButton.setEnabled(sessionActive);
            }
            @Override public void onError(ImageCaptureException error) {
                status.setText("Kayıt hatası: " + error.getMessage());
                captureButton.setEnabled(sessionActive);
            }
        });
    }

    private void showSessionInfo() {
        String message = sessionActive
            ? "Aktif oturum: " + sessionName + "\nKaydedilen fotoğraf: " + capturedCount
                + "\nKayıt yeri: Galeri / Pictures / Yeralti3D / " + sessionName
            : "Aktif tarama oturumu yok. Yeni tarama başlatarak fotoğraf seti oluşturabilirsiniz.\n\nSon oturum fotoğrafları Galeri'de Pictures/Yeralti3D klasöründedir.";
        new android.app.AlertDialog.Builder(this)
            .setTitle("Tarama oturumu")
            .setMessage(message)
            .setPositiveButton("Tamam", null)
            .show();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startCamera();
            else status.setText("Kamera izni verilmedi. Ayarlardan izin verebilirsiniz.");
        }
    }
}
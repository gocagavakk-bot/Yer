package com.yeralti3d.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private boolean scanning = false;
    private TextView status;
    private Button scanButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 48, 28, 28);
        root.setBackgroundColor(Color.rgb(12, 18, 28));

        TextView title = new TextView(this);
        title.setText("YERALTI 3D");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("3D Tarama Atölyesi");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = 12;
        root.addView(subtitle, subParams);

        status = new TextView(this);
        status.setText("Hazır · Tarama başlatılmadı");
        status.setTextSize(16);
        status.setTextColor(Color.rgb(100, 220, 170));
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = 56;
        root.addView(status, statusParams);

        scanButton = new Button(this);
        scanButton.setText("TARAMAYI BAŞLAT");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, -2);
        buttonParams.topMargin = 28;
        root.addView(scanButton, buttonParams);
        scanButton.setOnClickListener(v -> toggleScan());

        TextView note = new TextView(this);
        note.setText("İlk sürüm: uygulama altyapısı. Gerçek 3D tarama için kamera, hareket takibi ve derinlik/rekonstrüksiyon modülleri eklenecek.");
        note.setTextSize(13);
        note.setTextColor(Color.LTGRAY);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = 36;
        root.addView(note, noteParams);

        setContentView(root);
    }

    private void toggleScan() {
        scanning = !scanning;
        if (scanning) {
            status.setText("Tarama oturumu açık · Kamera modülü sıradaki aşama");
            scanButton.setText("TARAMAYI DURDUR");
        } else {
            status.setText("Tarama durduruldu");
            scanButton.setText("YENİ TARAMA");
        }
    }
}

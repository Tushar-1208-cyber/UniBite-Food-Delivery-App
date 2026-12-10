package com.example;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.fooddelievery.R;

public class TrackOrderPage extends AppCompatActivity {
    private static final int PERMISSION_CODE = 100;
    private static final String DELIVERY_PHONE = "9876543210";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_order_page);

        TextView orderIdText = findViewById(R.id.orderIdText);
        TextView orderTimeText = findViewById(R.id.orderTimeText);

        String orderId = getIntent().getStringExtra("orderId");
        String orderTime = getIntent().getStringExtra("orderTime");
        if (orderId == null || orderId.isEmpty()) {
            orderId = OrderManager.hasOrder() ? OrderManager.getLastOrderId() : "#UNI00000";
        }
        if (orderTime == null || orderTime.isEmpty()) {
            orderTime = OrderManager.getLastOrderTime();
        }
        orderIdText.setText(orderId);
        orderTimeText.setText(orderTime.isEmpty() ? "Just now" : orderTime);

        Button backButton = findViewById(R.id.trackBackButton);
        backButton.setOnClickListener(v -> finish());

        Button callButton = findViewById(R.id.callIcon);
        callButton.setOnClickListener(v -> callDeliveryPartner());

        ImageView timelineIndicator = findViewById(R.id.timelineIndicator);
        int translationDistance = getResources().getDimensionPixelSize(R.dimen.timeline_translation_distance);
        Animation animation = new TranslateAnimation(0, 0, 0, translationDistance);
        animation.setDuration(600);
        animation.setFillAfter(true);
        timelineIndicator.startAnimation(animation);
    }

    private void callDeliveryPartner() {
        Intent intent;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            intent = new Intent(Intent.ACTION_CALL);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, PERMISSION_CODE);
            intent = new Intent(Intent.ACTION_DIAL);
        }
        intent.setData(Uri.parse("tel:" + DELIVERY_PHONE));
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No call app found.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE) {
            Toast.makeText(this, "Permission updated", Toast.LENGTH_SHORT).show();
        }
    }
}

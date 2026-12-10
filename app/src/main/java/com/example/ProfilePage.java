package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.fooddelievery.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfilePage extends AppCompatActivity {

    private ImageView profileImage;
    private TextView profileName, profileEmail, profileAddress, profilePhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileImage = findViewById(R.id.profileImage);
        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profileAddress = findViewById(R.id.profileAddress);
        profilePhone = findViewById(R.id.profilePhone);

        findViewById(R.id.profileBackButton).setOnClickListener(v -> finish());
        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> logout());

        Button trackOrderButton = findViewById(R.id.trackOrderButton);
        trackOrderButton.setOnClickListener(
                v -> startActivity(new Intent(ProfilePage.this, OrderHistoryPage.class)));

        loadProfile();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Button trackOrderButton = findViewById(R.id.trackOrderButton);
        boolean hasOrders = !OrderHistory.getAll(this).isEmpty();
        trackOrderButton.setVisibility(hasOrders ? View.VISIBLE : View.GONE);
    }

    private void loadProfile() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        String email = user.getEmail() != null ? user.getEmail() : "";
        String name = user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                ? user.getDisplayName()
                : email.split("@")[0];

        profileEmail.setText(email);
        profileName.setText(name);
        if (user.getPhotoUrl() != null) {
            Glide.with(this).load(user.getPhotoUrl()).into(profileImage);
        }

        // Show the copy saved on the phone first, then try the database.
        ReadWriteUserDetails localDetails = ProfileStore.load(this, user.getUid());
        if (localDetails != null) {
            showDetails(localDetails);
        }

        try {
            DatabaseReference userRef = FirebaseDatabase.getInstance()
                    .getReference("Registered Users")
                    .child(user.getUid());
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    ReadWriteUserDetails details = snapshot.getValue(ReadWriteUserDetails.class);
                    if (details == null) {
                        return;
                    }
                    showDetails(details);
                    ProfileStore.save(ProfilePage.this, user.getUid(), details);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    if (localDetails == null) {
                        profileAddress.setText(R.string.address);
                        profilePhone.setText(R.string.mobilenumber);
                    }
                }
            });
        } catch (Exception e) {
            if (localDetails == null) {
                profileAddress.setText(R.string.address);
                profilePhone.setText(R.string.mobilenumber);
            }
        }
    }

    private void showDetails(ReadWriteUserDetails details) {
        if (details.fullname != null && !details.fullname.isEmpty()) {
            profileName.setText(details.fullname);
        }
        profileAddress.setText(details.address != null && !details.address.isEmpty()
                ? details.address
                : getString(R.string.address));
        profilePhone.setText(details.mobilenumber != null && !details.mobilenumber.isEmpty()
                ? details.mobilenumber
                : getString(R.string.mobilenumber));
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        CartManager.clear();
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, Login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

package com.example;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fooddelievery.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class main extends AppCompatActivity {
    private static final String FILTER_ALL = "Recommended";
    private static final String FILTER_POPULAR = "Popular";
    private static final String FILTER_HEALTHY = "Healthy";
    private static final String FILTER_SALE = "Sale";

    private final ArrayList<recyclerview_list> allItems = new ArrayList<>();
    private RecyclerView recyclerView;
    private recyclerview_adapter adapter;
    private Context mContext;
    private String activeFilter = FILTER_ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mContext = this;

        recyclerView = findViewById(R.id.FoodItemsList);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        loadMenuItems();

        adapter = new recyclerview_adapter(new ArrayList<>(allItems), this);
        recyclerView.setAdapter(adapter);

        setUpFilters();
        setUpPromotion();

        FirebaseAuth authProfile = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = authProfile.getCurrentUser();
        TextView addressTextView = findViewById(R.id.userlocation);
        ImageView profilePic = findViewById(R.id.profilepicturemain);
        profilePic.setOnClickListener(v -> startActivity(new Intent(main.this, ProfilePage.class)));
        findViewById(R.id.cartHeaderButton).setOnClickListener(
                v -> startActivity(new Intent(main.this, CartPage.class)));
        findViewById(R.id.aiHeaderButton).setOnClickListener(
                v -> startActivity(new Intent(main.this, AiAssistantPage.class)));

        if (firebaseUser != null) {
            Uri photoUrl = firebaseUser.getPhotoUrl();
            if (photoUrl != null && !isFinishing() && !isDestroyed()) {
                Glide.with(mContext).load(photoUrl).into(profilePic);
            }
            // Show the address saved on the phone first, then try the database.
            ReadWriteUserDetails localDetails = ProfileStore.load(this, firebaseUser.getUid());
            if (localDetails != null && localDetails.address != null
                    && !localDetails.address.isEmpty()) {
                addressTextView.setText(localDetails.address);
            }

            try {
                DatabaseReference userRef = FirebaseDatabase.getInstance()
                        .getReference("Registered Users")
                        .child(firebaseUser.getUid());
                userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ReadWriteUserDetails readUserDetails = snapshot.getValue(ReadWriteUserDetails.class);
                        if (readUserDetails != null && readUserDetails.address != null
                                && !readUserDetails.address.isEmpty()) {
                            addressTextView.setText(readUserDetails.address);
                            ProfileStore.save(main.this, firebaseUser.getUid(), readUserDetails);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // The address from the phone stays on screen.
                        Log.w("main", "User details not loaded: " + error.getMessage());
                    }
                });
            } catch (Exception e) {
                Log.w("main", "User details not loaded", e);
            }
        }
    }

    private void loadMenuItems() {
        allItems.add(new recyclerview_list(R.drawable.pzza, "Pizza", "Price: Rs.199",
                "Fats: 21g", "Saturated Fats: 8g", "Calories: 670cal",
                "Freshly baked with tomato, mozzarella and our house spices."));
        allItems.add(new recyclerview_list(R.drawable.img, "Burger", "Price: Rs.99",
                "Fats: 12g", "Saturated Fats: 5g", "Calories: 700cal",
                "Grilled patty, cheese and crunchy lettuce in a soft bun."));
        allItems.add(new recyclerview_list(R.drawable.img_1, "1lb Wings", "Price: Rs.79",
                "Fats: 40g", "Saturated Fats: 20g", "Calories: 1000cal",
                "Spicy chicken wings tossed in our smoky barbeque sauce."));
        allItems.add(new recyclerview_list(R.drawable.img_2, "Espresso", "Price: Rs.59",
                "Fats: 8g", "Saturated Fats: 2g", "Calories: 5cal",
                "Strong single shot, brewed from freshly roasted beans."));
        allItems.add(new recyclerview_list(R.drawable.img_3, "Cobb Salad", "Price: Rs.69",
                "Fats: 9g", "Saturated Fats: 2g", "Calories: 200cal",
                "Crisp greens, corn, olives and a light lemon dressing."));
        allItems.add(new recyclerview_list(R.drawable.img_4, "Cookies", "Price: Rs.129",
                "Fats: 6g", "Saturated Fats: 1g", "Calories: 400cal",
                "Warm chocolate chip cookies, baked fresh every hour."));
    }

    private void setUpFilters() {
        findViewById(R.id.chipRecommended).setOnClickListener(v -> applyFilter(FILTER_ALL));
        findViewById(R.id.chipPopular).setOnClickListener(v -> applyFilter(FILTER_POPULAR));
        findViewById(R.id.chipHealthy).setOnClickListener(v -> applyFilter(FILTER_HEALTHY));
        findViewById(R.id.chipSale).setOnClickListener(v -> applyFilter(FILTER_SALE));
    }

    private void applyFilter(String filter) {
        activeFilter = filter;
        ArrayList<recyclerview_list> shown = new ArrayList<>();
        for (recyclerview_list item : allItems) {
            if (matchesFilter(item.getitemName(), filter)) {
                shown.add(item);
            }
        }
        adapter = new recyclerview_adapter(shown, this);
        recyclerView.setAdapter(adapter);
        updateChipStyles();

        if (shown.isEmpty()) {
            Toast.makeText(this, "No items in this category yet.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean matchesFilter(String name, String filter) {
        if (name == null) {
            return false;
        }
        switch (filter) {
            case FILTER_POPULAR:
                return name.equals("Pizza") || name.equals("Burger") || name.equals("1lb Wings");
            case FILTER_HEALTHY:
                return name.equals("Cobb Salad") || name.equals("Espresso");
            case FILTER_SALE:
                return name.equals("Cookies") || name.equals("Espresso");
            case FILTER_ALL:
            default:
                return true;
        }
    }

    private void updateChipStyles() {
        int selected = R.drawable.recommended_scroll;
        int normal = R.drawable.selected_scroll;
        findViewById(R.id.chipRecommended).setBackgroundResource(
                activeFilter.equals(FILTER_ALL) ? selected : normal);
        findViewById(R.id.chipPopular).setBackgroundResource(
                activeFilter.equals(FILTER_POPULAR) ? selected : normal);
        findViewById(R.id.chipHealthy).setBackgroundResource(
                activeFilter.equals(FILTER_HEALTHY) ? selected : normal);
        findViewById(R.id.chipSale).setBackgroundResource(
                activeFilter.equals(FILTER_SALE) ? selected : normal);
    }

    private void setUpPromotion() {
        findViewById(R.id.buyNowButton).setOnClickListener(v -> {
            Intent intent = new Intent(main.this, itemPage.class);
            intent.putExtra("image", R.drawable.pizza_image_item_page);
            intent.putExtra("itemName", getString(R.string.promotion_food_name));
            intent.putExtra("price", getString(R.string.item_price));
            intent.putExtra("fat", getString(R.string.item_fat));
            intent.putExtra("saturatedFat", getString(R.string.item_saturated_fat));
            intent.putExtra("calories", getString(R.string.item_calories));
            startActivity(intent);
        });
    }
}

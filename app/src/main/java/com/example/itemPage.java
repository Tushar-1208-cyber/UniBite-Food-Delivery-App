package com.example;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.fooddelievery.R;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

public class itemPage extends AppCompatActivity {

    BottomSheetBehavior bottomSheetBehavior;
    FrameLayout bottomSheetContainer;

    Button back, cart, floatingCart;
    private Button button;
    private boolean isChecked = false;
    private String itemName;
    private int numericPrice;
    private int numericCalories;
    private int numericFat;
    private int numericSaturatedFat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_page);
        Intent intent = getIntent();
        int image = intent.getIntExtra("image", 0);
        itemName = intent.getStringExtra("itemName");
        String price = intent.getStringExtra("price");
        String fat = intent.getStringExtra("fat");
        String saturatedFat = intent.getStringExtra("saturatedFat");
        String calories = intent.getStringExtra("calories");
        String description = intent.getStringExtra("description");

        if (itemName == null) itemName = getString(R.string.Food_name);
        if (price == null) price = getString(R.string.item_price);
        if (fat == null) fat = getString(R.string.item_fat);
        if (saturatedFat == null) saturatedFat = getString(R.string.item_saturated_fat);
        if (calories == null) calories = getString(R.string.item_calories);
        if (description == null || description.isEmpty()) description = getString(R.string.item_desc);
        final String itemDescription = description;

        numericPrice = parseFirstInt(price, 199);
        numericCalories = parseFirstInt(calories, 670);
        numericFat = parseFirstInt(fat, 21);
        numericSaturatedFat = parseFirstInt(saturatedFat, 8);

        ImageView itemImageView = findViewById(R.id.imageView);
        if (image != 0) {
            itemImageView.setImageResource(image);
        }

        TextView itemNameTextView = findViewById(R.id.itemNameTextView);
        TextView priceTextView = findViewById(R.id.priceTextView);
        TextView fatTextView = findViewById(R.id.fatTextView);
        TextView saturatedFatTextView = findViewById(R.id.saturatedFatTextView);
        TextView caloriesTextView = findViewById(R.id.caloriesTextView);
        TextView pricecarpopup = findViewById(R.id.item_price_text);
        itemNameTextView.setText(itemName);
        priceTextView.setText(price);
        pricecarpopup.setText("Rs " + numericPrice);
        fatTextView.setText(fat);
        saturatedFatTextView.setText(saturatedFat);
        caloriesTextView.setText(calories);
        ((TextView) findViewById(R.id.itemDescTextView)).setText(itemDescription);
        FrameLayout sheet = findViewById(R.id.sheet);

        BottomSheetBehavior<View> bottomSheetBehavior = BottomSheetBehavior.from(sheet);
        bottomSheetBehavior.setPeekHeight(550);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        back = findViewById(R.id.back_button);
        back.setOnClickListener(view -> finish());

        button = findViewById(R.id.button);
        isChecked = CartManager.containsItem(itemName);
        syncAddButtonUi();

        button.setOnClickListener(v -> {
            isChecked = !isChecked;
            if (isChecked) {
                CartManager.addItem(new FoodItem(
                        itemName.hashCode(),
                        itemName,
                        numericPrice,
                        itemDescription,
                        numericCalories,
                        numericSaturatedFat,
                        numericFat
                ));
            } else {
                CartManager.removeItemByName(itemName);
            }
            syncAddButtonUi();
            updateCartButtonVisibility();
        });

        cart = findViewById(R.id.CartButton);
        cart.setOnClickListener(view -> startActivity(new Intent(itemPage.this, CartPage.class)));

        floatingCart = findViewById(R.id.floating_cart_button);
        floatingCart.setOnClickListener(view -> startActivity(new Intent(itemPage.this, CartPage.class)));
        updateCartButtonVisibility();
    }

    private void syncAddButtonUi() {
        if (isChecked) {
            button.setBackgroundResource(R.drawable.tick_button);
            findViewById(R.id.price_and_button_container).setVisibility(View.VISIBLE);
        } else {
            button.setBackgroundResource(R.drawable.add_button);
            findViewById(R.id.price_and_button_container).setVisibility(View.GONE);
        }
    }

    private int parseFirstInt(String value, int fallback) {
        if (value == null) {
            return fallback;
        }
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void updateCartButtonVisibility() {
        if (itemsAddedToCart()) {
            cart.setVisibility(View.VISIBLE);
        } else {
            cart.setVisibility(View.GONE);
        }
    }

    private boolean itemsAddedToCart() {
        return !CartManager.isEmpty();
    }

    @Override
    protected void onResume() {
        super.onResume();
        isChecked = CartManager.containsItem(itemName);
        syncAddButtonUi();
        updateCartButtonVisibility();
    }
}

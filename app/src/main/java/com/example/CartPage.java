package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fooddelievery.R;

import java.util.List;
import java.util.Locale;

public class CartPage extends AppCompatActivity {
    private static final double DELIVERY_FEE = 20.0;
    private static final double TAX_RATE = 0.05;

    private List<FoodItem> cartItems;
    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private TextView subtotal;
    private TextView delivery;
    private TextView totalTax;
    private TextView totalAmt;
    private TextView emptyCartText;
    private TextView orderSummaryTitle;
    private View summarySection;
    private Button placeOrderButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart_page2);

        cartItems = CartManager.getItems();

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(CartPage.this));

        subtotal = findViewById(R.id.subtotal);
        delivery = findViewById(R.id.delivery);
        totalTax = findViewById(R.id.total_tax);
        totalAmt = findViewById(R.id.total_amt);
        emptyCartText = findViewById(R.id.emptyCartText);
        orderSummaryTitle = findViewById(R.id.textView5);
        summarySection = findViewById(R.id.summarySection);

        placeOrderButton = findViewById(R.id.button5);
        placeOrderButton.setOnClickListener(v -> placeOrder());

        adapter = new CartAdapter(this, cartItems, this::refreshScreen);
        recyclerView.setAdapter(adapter);
        refreshScreen();

        Button backButton = findViewById(R.id.back_buttonCart);
        backButton.setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ConstraintLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshScreen();
    }

    private void placeOrder() {
        if (CartManager.isEmpty()) {
            Toast.makeText(this, R.string.empty_cart_order, Toast.LENGTH_SHORT).show();
            return;
        }
        int total = (int) Math.round(getGrandTotal());
        OrderManager.placeOrder(total);
        CartManager.clear();
        Toast.makeText(this, "Order placed: " + OrderManager.getLastOrderId(), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(CartPage.this, TrackOrderPage.class);
        intent.putExtra("orderId", OrderManager.getLastOrderId());
        intent.putExtra("orderTime", OrderManager.getLastOrderTime());
        startActivity(intent);
        finish();
    }

    private void refreshScreen() {
        boolean empty = CartManager.isEmpty();

        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyCartText.setVisibility(empty ? View.VISIBLE : View.GONE);
        orderSummaryTitle.setVisibility(empty ? View.GONE : View.VISIBLE);
        summarySection.setVisibility(empty ? View.GONE : View.VISIBLE);
        placeOrderButton.setEnabled(!empty);
        placeOrderButton.setAlpha(empty ? 0.5f : 1f);

        double sub = CartManager.getSubtotal();
        double del = sub > 0 ? DELIVERY_FEE : 0.0;
        double tax = sub * TAX_RATE;
        double total = sub + del + tax;

        subtotal.setText(String.format(Locale.getDefault(), "Rs %.2f", sub));
        delivery.setText(String.format(Locale.getDefault(), "Rs %.2f", del));
        totalTax.setText(String.format(Locale.getDefault(), "Rs %.2f", tax));
        totalAmt.setText(String.format(Locale.getDefault(), "Rs %.2f", total));
    }

    private double getGrandTotal() {
        double sub = CartManager.getSubtotal();
        return sub + (sub > 0 ? DELIVERY_FEE : 0) + sub * TAX_RATE;
    }
}

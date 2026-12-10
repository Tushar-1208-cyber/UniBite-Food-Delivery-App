package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fooddelievery.R;

import java.util.List;

public class OrderHistoryPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        findViewById(R.id.historyBackButton).setOnClickListener(v -> finish());

        List<Order> orders = OrderHistory.getAll(this);

        RecyclerView recyclerView = findViewById(R.id.orderHistoryList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new OrderHistoryAdapter(orders, this::openTrackOrder));

        TextView emptyText = findViewById(R.id.emptyHistoryText);
        boolean empty = orders.isEmpty();
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void openTrackOrder(Order order) {
        Intent intent = new Intent(this, TrackOrderPage.class);
        intent.putExtra("orderId", order.getId());
        intent.putExtra("orderTime", order.getTime());
        startActivity(intent);
    }
}

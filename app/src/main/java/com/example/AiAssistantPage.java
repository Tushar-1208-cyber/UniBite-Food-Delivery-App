package com.example;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddelievery.BuildConfig;
import com.example.fooddelievery.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Small chat screen. Gemini answers food questions and suggests dishes from the
 * UniBite menu.
 */
public class AiAssistantPage extends AppCompatActivity {

    // Tried in order. The first model that answers is used.
    private static final String[] MODELS = {
            "gemini-flash-latest", "gemini-3.8-flash", "gemini-3.5-flash"};
    private static final long TOTAL_BUDGET_MS = 45000L;
    private static final String URL_BASE =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    private static final String SYSTEM_PROMPT =
            "You are UniBite, a friendly food ordering assistant for a campus app. "
                    + "The menu has only these dishes: Pizza Rs.199 (670 calories), "
                    + "Burger Rs.99 (700 calories), 1lb Wings Rs.79 (1000 calories), "
                    + "Espresso Rs.59 (5 calories), Cobb Salad Rs.69 (200 calories), "
                    + "Cookies Rs.129 (400 calories). "
                    + "Suggest only dishes from this menu. Answer in at most 3 short lines. "
                    + "Use simple English. If the question is not about food, answer in one line "
                    + "and guide the talk back to the menu.";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private LinearLayout chatContainer;
    private ScrollView chatScroll;
    private EditText input;
    private Button sendButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);

        chatContainer = findViewById(R.id.aiChatContainer);
        chatScroll = findViewById(R.id.aiScroll);
        input = findViewById(R.id.aiInput);
        sendButton = findViewById(R.id.aiSend);

        findViewById(R.id.aiBackButton).setOnClickListener(v -> finish());
        sendButton.setOnClickListener(v -> sendMessage());

        addBubble(getString(R.string.ai_greeting), false);
    }

    private void sendMessage() {
        String question = input.getText().toString().trim();
        if (TextUtils.isEmpty(question)) {
            return;
        }
        input.setText("");
        addBubble(question, true);

        if (BuildConfig.GEMINI_API_KEY == null || BuildConfig.GEMINI_API_KEY.isEmpty()) {
            addBubble(getString(R.string.ai_no_key), false);
            return;
        }

        TextView typing = addBubble(getString(R.string.ai_thinking), false);
        setBusy(true);

        executor.execute(() -> {
            String reply;
            try {
                reply = askGemini(question);
            } catch (Exception e) {
                reply = null;
            }
            if (reply == null) {
                reply = getString(R.string.ai_fallback_intro) + "\n" + localSuggestion(question);
            }
            final String answer = reply;
            runOnUiThread(() -> {
                typing.setText(answer);
                setBusy(false);
                scrollToBottom();
            });
        });
    }

    private String askGemini(String question) throws Exception {
        JSONObject body = new JSONObject();
        JSONObject system = new JSONObject();
        system.put("parts", new JSONArray().put(new JSONObject().put("text", SYSTEM_PROMPT)));
        body.put("systemInstruction", system);

        JSONObject userContent = new JSONObject();
        userContent.put("role", "user");
        userContent.put("parts", new JSONArray().put(new JSONObject().put("text", question)));
        body.put("contents", new JSONArray().put(userContent));

        JSONObject config = new JSONObject();
        config.put("temperature", 0.7);
        config.put("maxOutputTokens", 800);
        body.put("generationConfig", config);

        long deadline = System.currentTimeMillis() + TOTAL_BUDGET_MS;
        for (String model : MODELS) {
            if (System.currentTimeMillis() > deadline) {
                break;
            }
            try {
                String raw = callModel(model, body.toString());
                String answer = extractText(raw);
                if (answer != null) {
                    return answer;
                }
            } catch (Exception e) {
                android.util.Log.e("AiAssistant", "Gemini call failed for " + model, e);
            }
        }
        return null;
    }

    /** Simple rule based pick, used when the AI service is not reachable. */
    private String localSuggestion(String question) {
        String q = question.toLowerCase();
        if (q.contains("drink") || q.contains("thirsty") || q.contains("coffee")) {
            return getString(R.string.menu_espresso);
        }
        if (q.contains("healthy") || q.contains("salad") || q.contains("diet")
                || q.contains("light") || q.contains("veg")) {
            return getString(R.string.menu_salad);
        }
        if (q.contains("sweet") || q.contains("dessert") || q.contains("cookie")) {
            return getString(R.string.menu_cookies);
        }
        if (q.contains("chicken") || q.contains("wings")) {
            return getString(R.string.menu_wings);
        }
        if (q.contains("cheap") || q.contains("budget") || q.contains("under")) {
            return getString(R.string.menu_budget);
        }
        return getString(R.string.menu_default);
    }

    private String callModel(String model, String payload) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(URL_BASE + model + ":generateContent").openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(18000);
        connection.setRequestProperty("content-type", "application/json");
        connection.setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY);
        connection.setDoOutput(true);

        try (OutputStream out = connection.getOutputStream()) {
            out.write(payload.getBytes(StandardCharsets.UTF_8));
        }

        int code = connection.getResponseCode();
        InputStream stream = code >= 200 && code < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
        String raw = readAll(stream);
        connection.disconnect();

        if (code < 200 || code >= 300) {
            String message = getString(R.string.ai_error);
            try {
                message = new JSONObject(raw).getJSONObject("error").getString("message");
            } catch (Exception ignored) {
                // keep the default message
            }
            if (code >= 500) {
                message = getString(R.string.ai_busy);
            }
            throw new ApiError(message);
        }
        return raw;
    }

    /** Returns the answer text, or null when the reply has no text part. */
    private String extractText(String raw) throws Exception {
        JSONObject json = new JSONObject(raw);
        JSONArray candidates = json.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return null;
        }
        JSONArray parts = candidates.getJSONObject(0)
                .getJSONObject("content")
                .optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            return null;
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            String part = parts.getJSONObject(i).optString("text", "");
            if (!part.isEmpty()) {
                if (text.length() > 0) {
                    text.append("\n");
                }
                text.append(part);
            }
        }
        String answer = text.toString().trim();
        return answer.isEmpty() ? null : answer;
    }

    private static class ApiError extends Exception {
        ApiError(String message) {
            super(message);
        }
    }

    private String readAll(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private TextView addBubble(String text, boolean fromUser) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(14f);
        bubble.setTextColor(fromUser ? Color.BLACK : Color.parseColor("#292B2D"));
        bubble.setBackgroundResource(fromUser ? R.drawable.bubble_user : R.drawable.bubble_ai);
        int pad = dp(14);
        bubble.setPadding(pad, dp(10), pad, dp(10));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(10);
        params.gravity = fromUser ? Gravity.END : Gravity.START;
        params.leftMargin = fromUser ? dp(48) : 0;
        params.rightMargin = fromUser ? 0 : dp(48);
        bubble.setLayoutParams(params);

        chatContainer.addView(bubble);
        scrollToBottom();
        return bubble;
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void setBusy(boolean busy) {
        sendButton.setEnabled(!busy);
        sendButton.setAlpha(busy ? 0.6f : 1f);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}

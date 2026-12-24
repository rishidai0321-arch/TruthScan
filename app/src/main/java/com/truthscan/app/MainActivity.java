package com.truthscan.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.net.Uri;

import org.json.JSONObject;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    LinearLayout layout;
    EditText input;
    TextView result;
    TextView imageStatus;
    Button check;
    ExecutorService executor = Executors.newSingleThreadExecutor();

    int blue = Color.rgb(65, 125, 255);
    int white = Color.WHITE;

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(white);
        b.setBackground(shape(blue, 24));
        return b;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(12,18,35));
        showHome();
    }

    void showHome() {
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24, 30, 24, 25);
        layout.setBackgroundColor(Color.rgb(12,18,35));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);

        TextView logo = text("🛡️", 48, white);
        logo.setGravity(Gravity.CENTER);
        layout.addView(logo);

        TextView title = text("TruthScan AI", 30, white);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        TextView subtitle = text(
            "Powered by BRAHMASTRA AI", 15, Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 30);
        layout.addView(subtitle);

        TextView heading = text("Choose Scan Mode", 20, white);
        heading.setTypeface(null, Typeface.BOLD);
        layout.addView(heading);

        Button textMode = makeButton("📝  TEXT SCAN");
        layout.addView(textMode);

        Button imageMode = makeButton("🖼️  IMAGE SCAN");
        LinearLayout.LayoutParams bp =
            new LinearLayout.LayoutParams(-1, -2);
        bp.topMargin = 12;
        layout.addView(imageMode, bp);

        input = new EditText(this);
        input.setHint("Paste news, message or claim here...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(white);
        input.setTextSize(16);
        input.setMinLines(4);
        input.setGravity(Gravity.TOP);
        input.setPadding(16, 16, 16, 16);
        input.setBackground(shape(Color.rgb(30,40,62), 18));

        LinearLayout.LayoutParams ip =
            new LinearLayout.LayoutParams(-1, -2);
        ip.topMargin = 24;
        layout.addView(input, ip);

        check = makeButton("🔍  ASK BRAHMASTRA AI");
        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = 16;
        layout.addView(check, cp);

        imageStatus = text("", 15, Color.LTGRAY);
        imageStatus.setPadding(0, 18, 0, 0);
        layout.addView(imageStatus);

        result = text(
            "BRAHMASTRA AI is ready. Enter your question.",
            16, Color.LTGRAY);
        result.setPadding(0, 24, 0, 20);
        layout.addView(result);

        TextView footer = text(
            "TruthScan AI  •  Verify Before You Believe",
            12, Color.GRAY);
        footer.setGravity(Gravity.CENTER);
        layout.addView(footer);

        textMode.setOnClickListener(v -> {
            input.setHint("Paste news or text here...");
            input.requestFocus();
        });

        imageMode.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });

        check.setOnClickListener(v -> askAI());

        setContentView(scroll);
    }

    void askAI() {
        String claim = input.getText().toString().trim();

        if (claim.isEmpty()) {
            input.setError("Please enter some text");
            return;
        }

        check.setEnabled(false);
        check.setText("⏳  BRAHMASTRA IS THINKING...");
        result.setText("🤖 BRAHMASTRA AI is preparing an answer...");

        executor.execute(() -> {
            String answer;

            try {
                answer = sendToAI(claim);
            } catch (Exception e) {
                answer = "⚠️ AI CONNECTION ERROR\n\n" +
                    e.getMessage() +
                    "\n\nCheck that the BRAHMASTRA server is running in Termux.";
            }

            final String finalAnswer = answer;

            runOnUiThread(() -> {
                result.setText(finalAnswer);
                check.setEnabled(true);
                check.setText("🔍  ASK BRAHMASTRA AI");
            });
        });
    }

    String sendToAI(String claim) throws Exception {

        URL url = new URL(
            "http://127.0.0.1:8080/v1/chat/completions");

        HttpURLConnection connection =
            (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(120000);
        connection.setDoOutput(true);
        connection.setRequestProperty(
            "Content-Type", "application/json; charset=UTF-8");

        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content",
            "You are BRAHMASTRA AI inside the TruthScan app. " +
            "Reply in natural, correct Hindi when the user writes Hindi. " +
            "Be friendly, clear and concise. Use a few suitable emojis. " +
            "Never invent facts, sources, names or evidence. " +
            "If you are unsure, clearly say so. " +
            "Do not claim that you searched the internet or verified a claim. " +
            "Explain that a claim needs reliable evidence before calling it true or false.");

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", claim);

        JSONArray messages = new JSONArray();
        messages.put(systemMessage);
        messages.put(userMessage);

        JSONObject request = new JSONObject();
        request.put("messages", messages);
        request.put("temperature", 0.3);
        request.put("max_tokens", 300);

        try (OutputStream os = connection.getOutputStream()) {
            os.write(request.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        int status = connection.getResponseCode();

        InputStream stream = status >= 200 && status < 300
            ? connection.getInputStream()
            : connection.getErrorStream();

        StringBuilder response = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        connection.disconnect();

        if (status < 200 || status >= 300) {
            throw new Exception("Server HTTP " + status +
                ": " + response.toString());
        }

        JSONObject json = new JSONObject(response.toString());
        JSONArray choices = json.getJSONArray("choices");

        if (choices.length() == 0) {
            throw new Exception("AI returned an empty response.");
        }

        JSONObject message = choices.getJSONObject(0)
            .getJSONObject("message");

        String content = message.optString("content", "").trim();

        if (content.isEmpty()) {
            throw new Exception("AI response was empty. Please try again.");
        }

        return "🤖 BRAHMASTRA AI\n\n" + content +
            "\n\n⚠️ यह AI उत्तर है, स्वतंत्र रूप से प्रमाणित तथ्य-जाँच नहीं।";
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK
            && data != null) {

            Uri image = data.getData();

            imageStatus.setText(
                "Image selected successfully!\n" +
                image.toString() +
                "\n\n⚠️ AI image verification is not connected yet."
            );
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

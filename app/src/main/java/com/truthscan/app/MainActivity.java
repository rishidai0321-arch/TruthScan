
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

public class MainActivity extends Activity {

    LinearLayout layout;
    EditText input;
    TextView result;
    TextView imageStatus;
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
            "Your Digital Truth Detector", 15, Color.LTGRAY);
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

        Button check = makeButton("🔍  CHECK INFORMATION");
        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = 16;
        layout.addView(check, cp);

        imageStatus = text("", 15, Color.LTGRAY);
        imageStatus.setPadding(0, 18, 0, 0);
        layout.addView(imageStatus);

        result = text(
            "Your scan results will appear here.",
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

        check.setOnClickListener(v -> {
            String claim = input.getText().toString().trim();

            if (claim.isEmpty()) {
                input.setError("Please enter some text");
                return;
            }

            result.setText(
                "⚠️ VERIFICATION PENDING\n\n" +
                "Your claim:\n" + claim +
                "\n\nTruthScan has not verified this claim yet. " +
                "AI verification service is not connected.\n\n" +
                "Please check reliable sources before sharing."
            );
        });

        setContentView(scroll);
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
                "\n\nAI image verification is not connected yet."
            );
        }
    }
}
0


package com.truthscan.app;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    EditText input;
    TextView result;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(30,40,30,30);
        layout.setBackgroundColor(Color.rgb(12,18,35));

        TextView title = new TextView(this);
        title.setText("🔍 TruthScan AI");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Fake News & Image Fact Checker");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0,10,0,30);
        layout.addView(subtitle);

        input = new EditText(this);
        input.setHint("Paste news or text here...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setMinLines(4);
        input.setGravity(Gravity.TOP);
        layout.addView(input);

        Button check = new Button(this);
        check.setText("CHECK INFORMATION");
        layout.addView(check);

        result = new TextView(this);
        result.setTextColor(Color.WHITE);
        result.setTextSize(17);
        result.setPadding(0,30,0,0);
        layout.addView(result);

        check.setOnClickListener(v -> {
            String text = input.getText().toString().trim();

            if(text.isEmpty()) {
                input.setError("Please enter some text");
                return;
            }

            result.setText(
                "Analysis Required\n\n" +
                "Your submitted claim:\n" + text +
                "\n\nTruthScan has not verified this claim yet.\n" +
                "Please verify using reliable sources."
            );
        });

        setContentView(layout);
    }
}

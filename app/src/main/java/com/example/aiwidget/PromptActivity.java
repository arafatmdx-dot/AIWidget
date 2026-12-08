package com.example.aiwidget;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

/** The small typing box that opens when a widget box is tapped. */
public class PromptActivity extends Activity {
    public static final String EXTRA_TARGET = "target";

    private EditText input;
    private TextView title;
    private String target = AiLauncher.CLAUDE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prompt);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        input = findViewById(R.id.input);
        title = findViewById(R.id.title);
        Button gemini = findViewById(R.id.btn_gemini);
        Button claude = findViewById(R.id.btn_claude);
        Button chatgpt = findViewById(R.id.btn_chatgpt);

        gemini.setOnClickListener(v -> send(AiLauncher.GEMINI));
        claude.setOnClickListener(v -> send(AiLauncher.CLAUDE));
        chatgpt.setOnClickListener(v -> send(AiLauncher.CHATGPT));

        input.setOnEditorActionListener((v, actionId, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEND || enter) {
                send(target);
                return true;
            }
            return false;
        });

        applyTarget(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        applyTarget(intent);
    }

    private void applyTarget(Intent intent) {
        String t = intent != null ? intent.getStringExtra(EXTRA_TARGET) : null;
        if (t != null) target = t;
        title.setText(getString(R.string.ask_title, AiLauncher.label(target)));
        input.setHint(getString(R.string.ask_hint, AiLauncher.label(target)));
        input.requestFocus();
        input.postDelayed(() -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        }, 150);
    }

    private void send(String to) {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, R.string.empty, Toast.LENGTH_SHORT).show();
            return;
        }
        AiLauncher.launch(this, to, text);
        input.setText("");
        finish();
    }
}

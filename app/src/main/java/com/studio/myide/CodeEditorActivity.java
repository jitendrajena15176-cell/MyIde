package com.studio.myide;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;

public class CodeEditorActivity extends AppCompatActivity {

    private File targetFile;
    private EditText etCode;
    private TextView tvLineNumbers;
    private final Deque<String> undoStack = new ArrayDeque<>();
    private boolean isApplyingUndoOrSync = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        String filePath = getIntent().getStringExtra("file_path");
        if (filePath == null) {
            Toast.makeText(this, "File path missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        targetFile = new File(filePath);

        TextView tvFileName = findViewById(R.id.tvFileName);
        tvLineNumbers = findViewById(R.id.tvLineNumbers);
        etCode = findViewById(R.id.etCode);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnUndo = findViewById(R.id.btnUndo);
        Button btnFind = findViewById(R.id.btnFind);

        tvFileName.setText(targetFile.getName());
        tvLineNumbers.setTypeface(Typeface.MONOSPACE);
        etCode.setTypeface(Typeface.MONOSPACE);

        loadFileContent();
        updateLineNumbers();

        etCode.addTextChangedListener(new TextWatcher() {
            private String beforeText = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if (!isApplyingUndoOrSync) {
                    beforeText = s.toString();
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isApplyingUndoOrSync) return;

                if (!beforeText.equals(s.toString())) {
                    if (undoStack.size() >= 40) {
                        undoStack.removeFirst();
                    }
                    undoStack.addLast(beforeText);
                }

                // Auto-indent after '{' on Enter
                if (count == 1 && s.charAt(start) == '\n' && start > 0 && s.charAt(start - 1) == '{') {
                    isApplyingUndoOrSync = true;
                    etCode.getText().insert(start + 1, "    ");
                    isApplyingUndoOrSync = false;
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateLineNumbers();
            }
        });

        btnUndo.setOnClickListener(v -> performUndo());
        btnFind.setOnClickListener(v -> showFindDialog());
        btnSave.setOnClickListener(v -> saveFileContent());
    }

    private void updateLineNumbers() {
        String text = etCode.getText().toString();
        int lines = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') lines++;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= lines; i++) {
            sb.append(i);
            if (i < lines) sb.append('\n');
        }
        tvLineNumbers.setText(sb.toString());
    }

    private void performUndo() {
        if (undoStack.isEmpty()) {
            Toast.makeText(this, "Nothing to undo", Toast.LENGTH_SHORT).show();
            return;
        }
        isApplyingUndoOrSync = true;
        String prev = undoStack.removeLast();
        etCode.setText(prev);
        etCode.setSelection(prev.length());
        isApplyingUndoOrSync = false;
        updateLineNumbers();
    }

    private void showFindDialog() {
        EditText input = new EditText(this);
        input.setHint("Search text");
        new AlertDialog.Builder(this)
                .setTitle("Find in File")
                .setView(input)
                .setPositiveButton("Find", (d, w) -> {
                    String query = input.getText().toString();
                    if (query.isEmpty()) return;
                    String content = etCode.getText().toString();
                    int start = etCode.getSelectionEnd();
                    int idx = content.indexOf(query, Math.max(0, start));
                    if (idx < 0) idx = content.indexOf(query);
                    if (idx >= 0) {
                        etCode.requestFocus();
                        etCode.setSelection(idx, idx + query.length());
                    } else {
                        Toast.makeText(this, "Not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadFileContent() {
        try (FileInputStream fis = new FileInputStream(targetFile)) {
            byte[] buffer = new byte[(int) targetFile.length()];
            int read = fis.read(buffer);
            String text = read > 0 ? new String(buffer, 0, read, StandardCharsets.UTF_8) : "";
            isApplyingUndoOrSync = true;
            etCode.setText(text);
            isApplyingUndoOrSync = false;
        } catch (IOException e) {
            Toast.makeText(this, "Read error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveFileContent() {
        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            String text = etCode.getText().toString();
            fos.write(text.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Saved: " + targetFile.getName(), Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Save error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}

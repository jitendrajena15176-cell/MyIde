package com.studio.myide;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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
    private ScrollView scrollLines;

    private final Deque<String> undoStack = new ArrayDeque<>();
    private final Deque<String> redoStack = new ArrayDeque<>();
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
        scrollLines = findViewById(R.id.scrollLines);
        tvLineNumbers = findViewById(R.id.tvLineNumbers);
        etCode = findViewById(R.id.etCode);

        Button btnUndo = findViewById(R.id.btnUndo);
        Button btnRedo = findViewById(R.id.btnRedo);
        Button btnFind = findViewById(R.id.btnFind);
        Button btnReplace = findViewById(R.id.btnReplace);
        Button btnGoto = findViewById(R.id.btnGoto);
        Button btnSave = findViewById(R.id.btnSave);

        tvFileName.setText(targetFile.getName());
        tvLineNumbers.setTypeface(Typeface.MONOSPACE);
        etCode.setTypeface(Typeface.MONOSPACE);

        loadFileContent();
        updateLineNumbers();
        setupScrollSync();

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

                String current = s.toString();
                if (!beforeText.equals(current)) {
                    pushUndo(beforeText);
                    redoStack.clear();
                }

                // Auto-indent after '{' on Enter
                if (count == 1 && start < s.length() && s.charAt(start) == '\n'
                        && start > 0 && s.charAt(start - 1) == '{') {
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
        btnRedo.setOnClickListener(v -> performRedo());
        btnFind.setOnClickListener(v -> showFindDialog());
        btnReplace.setOnClickListener(v -> showReplaceDialog());
        btnGoto.setOnClickListener(v -> showGotoLineDialog());
        btnSave.setOnClickListener(v -> saveFileContent());

        int initialLine = getIntent().getIntExtra("goto_line", -1);
        if (initialLine > 0) {
            etCode.post(() -> gotoLine(initialLine));
        }
    }

    private void setupScrollSync() {
        etCode.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollLines != null) {
                scrollLines.scrollTo(0, scrollY);
            }
        });
    }

    private void pushUndo(String snapshot) {
        if (undoStack.size() >= 50) {
            undoStack.removeFirst();
        }
        undoStack.addLast(snapshot);
    }

    private void pushRedo(String snapshot) {
        if (redoStack.size() >= 50) {
            redoStack.removeFirst();
        }
        redoStack.addLast(snapshot);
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
        pushRedo(etCode.getText().toString());
        String prev = undoStack.removeLast();
        etCode.setText(prev);
        etCode.setSelection(Math.min(prev.length(), etCode.getText().length()));
        isApplyingUndoOrSync = false;
        updateLineNumbers();
    }

    private void performRedo() {
        if (redoStack.isEmpty()) {
            Toast.makeText(this, "Nothing to redo", Toast.LENGTH_SHORT).show();
            return;
        }
        isApplyingUndoOrSync = true;
        pushUndo(etCode.getText().toString());
        String next = redoStack.removeLast();
        etCode.setText(next);
        etCode.setSelection(Math.min(next.length(), etCode.getText().length()));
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

    private void showReplaceDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etFind = new EditText(this);
        etFind.setHint("Find");
        layout.addView(etFind);

        EditText etWith = new EditText(this);
        etWith.setHint("Replace with");
        layout.addView(etWith);

        new AlertDialog.Builder(this)
                .setTitle("Find & Replace")
                .setView(layout)
                .setPositiveButton("Replace Next", (d, w) -> {
                    String target = etFind.getText().to

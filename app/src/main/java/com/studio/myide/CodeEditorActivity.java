package com.studio.myide;

import android.graphics.Typeface;
import android.os.Bundle;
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

public class CodeEditorActivity extends AppCompatActivity {

    private File targetFile;
    private EditText etCode;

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
        etCode = findViewById(R.id.etCode);
        Button btnSave = findViewById(R.id.btnSave);

        tvFileName.setText(targetFile.getName());
        etCode.setTypeface(Typeface.MONOSPACE);

        loadFileContent();

        btnSave.setOnClickListener(v -> saveFileContent());
    }

    private void loadFileContent() {
        try (FileInputStream fis = new FileInputStream(targetFile)) {
            byte[] buffer = new byte[(int) targetFile.length()];
            int read = fis.read(buffer);
            String text = read > 0 ? new String(buffer, 0, read, StandardCharsets.UTF_8) : "";
            etCode.setText(text);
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

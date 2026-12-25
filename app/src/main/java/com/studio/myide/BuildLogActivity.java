package com.studio.myide;

import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.List;

public class BuildLogActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_build_log);

        String projectPath = getIntent().getStringExtra("project_path");
        if (projectPath == null) {
            Toast.makeText(this, "Project path missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvLogs = findViewById(R.id.tvBuildLogs);
        tvLogs.setTypeface(Typeface.MONOSPACE);

        File projectDir = new File(projectPath);
        List<String> logs = BuildChecker.checkProject(projectDir);

        StringBuilder sb = new StringBuilder();
        sb.append("Project: ").append(projectDir.getName()).append("\n");
        sb.append("----------------------------------------\n");
        for (String line : logs) {
            sb.append(line).append("\n");
        }

        tvLogs.setText(sb.toString());
    }
}

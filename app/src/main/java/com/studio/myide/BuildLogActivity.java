package com.studio.myide;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BuildLogActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_build_log);

        String projectPath = getIntent().getStringExtra("project_path");
        if (projectPath == null || projectPath.trim().isEmpty()) {
            Toast.makeText(this, "Project path missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        File projectDir = new File(projectPath);
        List<BuildChecker.Issue> issues = BuildChecker.checkProjectDetailed(projectDir);

        TextView tvLogs = findViewById(R.id.tvBuildLogs);
        if (tvLogs != null) {
            tvLogs.setTypeface(Typeface.MONOSPACE);
            tvLogs.setText("Project: " + projectDir.getName()
                    + "\nTap any issue with file:line to open in editor\n"
                    + "----------------------------------------");
        }

        ListView listIssues = new ListView(this);
        listIssues.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        List<String> labels = new ArrayList<>();
        for (BuildChecker.Issue issue : issues) {
            labels.add(issue.toDisplayString());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                labels
        );
        listIssues.setAdapter(adapter);

        listIssues.setOnItemClickListener((parent, view, position, id) -> {
            BuildChecker.Issue selected = issues.get(position);
            if (selected.filePath == null || selected.filePath.trim().isEmpty()) {
                Toast.makeText(this, "No linked file for this log", Toast.LENGTH_SHORT).show();
                return;
            }
            File target = new File(selected.filePath);
            if (!target.exists()) {
                Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, CodeEditorActivity.class);
            intent.putExtra("file_path", target.getAbsolutePath());
            if (selected.lineNumber > 0) {
                intent.putExtra("goto_line", selected.lineNumber);
            }
            startActivity(intent);
        });

        ViewGroup root = findViewById(android.R.id.content);
        if (root != null && root.getChildCount() > 0) {
            ViewGroup container = new LinearLayout(this);
            ((LinearLayout) container).setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (12 * getResources().getDisplayMetrics().density);
            container.setPadding(pad, pad, pad, pad);

            if (tvLogs != null && tvLogs.getParent() instanceof ViewGroup) {
                ((ViewGroup) tvLogs.getParent()).removeView(tvLogs);
                tvLogs.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                container.addView(tvLogs);
            }
            container.addView(listIssues);
            setContentView(container);
        }
    }
}

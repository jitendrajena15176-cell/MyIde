package com.studio.myide;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvStatus = findViewById(R.id.tvStatus);
        Button btnInitTemplate = findViewById(R.id.btnInitTemplate);

        File root = WorkspaceHelper.getRootDir(this);
        File projects = WorkspaceHelper.getProjectsDir(this);
        File templates = WorkspaceHelper.getTemplatesDir(this);

        if (tvStatus != null) {
            tvStatus.setText("Ready:\n" + root.getAbsolutePath()
                    + "\nProjects: " + projects.getName()
                    + "\nTemplates: " + templates.getName());
        }

        if (btnInitTemplate != null) {
            btnInitTemplate.setOnClickListener(v -> {
                Intent intent = new Intent(this, ProjectListActivity.class);
                startActivity(intent);
            });
        }
    }
}

package com.studio.myide;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.io.File;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvStatus = findViewById(R.id.tvStatus);
        Button btnInitTemplate = findViewById(R.id.btnInitTemplate);

        btnInitTemplate.setOnClickListener(v -> {
            File root = WorkspaceHelper.getRootDir(this);
            File projects = WorkspaceHelper.getProjectsDir(this);
            File templates = WorkspaceHelper.getTemplatesDir(this);
            tvStatus.setText("Ready:\n" + root.getAbsolutePath() + "\nProjects: " + projects.getName() + "\nTemplates: " + templates.getName());
        });
    }
}

package com.studio.myide;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProjectListActivity extends AppCompatActivity {

    private File projectsDir;
    private List<File> projectFiles = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_list);

        projectsDir = new File(getExternalFilesDir("MyIdeWorkspace"), "projects");
        projectsDir.mkdirs();

        Button btnNew = findViewById(R.id.btnNewProject);
        ListView listView = findViewById(R.id.listProjects);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listView.setAdapter(adapter);

        btnNew.setOnClickListener(v -> showNewProjectDialog());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            File selected = projectFiles.get(position);
            Intent intent = new Intent(this, FileExplorerActivity.class);
            intent.putExtra("project_path", selected.getAbsolutePath());
            startActivity(intent);
        });

        loadProjects();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjects();
    }

    private void loadProjects() {
        projectFiles.clear();
        List<String> names = new ArrayList<>();
        File[] dirs = projectsDir.listFiles();
        if (dirs != null) {
            for (File f : dirs) {
                if (f.isDirectory()) {
                    projectFiles.add(f);
                    names.add(f.getName());
                }
            }
        }
        adapter.clear();
        adapter.addAll(names);
        adapter.notifyDataSetChanged();
    }

    private void showNewProjectDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(this);
        etName.setHint("App Name (e.g. DemoApp)");
        layout.addView(etName);

        EditText etPkg = new EditText(this);
        etPkg.setHint("Package (e.g. com.studio.demo)");
        etPkg.setText("com.studio.demo");
        layout.addView(etPkg);

        Spinner spSdk = new Spinner(this);
        String[] sdks = {"21", "24", "26"};
        spSdk.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sdks));
        spSdk.setSelection(1);
        layout.addView(spSdk);

        new AlertDialog.Builder(this)
                .setTitle("New Android Project")
                .setView(layout)
                .setPositiveButton("Create", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String pkg = etPkg.getText().toString().trim();
                    int minSdk = Integer.parseInt(spSdk.getSelectedItem().toString());
                    if (name.isEmpty() || pkg.isEmpty()) {
                        Toast.makeText(this, "Name aur package bharo", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    File target = new File(projectsDir, name);
                    try {
                        TemplateHelper.createAndroidProject(target, name, pkg, minSdk);
                        loadProjects();
                        Toast.makeText(this, "Created: " + name, Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

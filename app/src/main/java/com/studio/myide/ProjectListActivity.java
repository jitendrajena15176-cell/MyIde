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
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ProjectListActivity extends AppCompatActivity {

    private File projectsDir;
    private final List<File> projectFiles = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_list);

        projectsDir = WorkspaceHelper.getProjectsDir(this);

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

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            File selected = projectFiles.get(position);
            showProjectActionsDialog(selected);
            return true;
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
        if (projectsDir == null) {
            adapter.clear();
            adapter.notifyDataSetChanged();
            return;
        }
        File[] dirs = projectsDir.listFiles();
        if (dirs != null) {
            Arrays.sort(dirs, Comparator.comparing(f -> f.getName().toLowerCase()));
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

    private void showProjectActionsDialog(File projectDir) {
        String[] actions = {"Rename", "Export ZIP", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(projectDir.getName())
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        showRenameProjectDialog(projectDir);
                    } else if (which == 1) {
                        exportProjectZip(projectDir);
                    } else if (which == 2) {
                        confirmDeleteProject(projectDir);
                    }
                })
                .show();
    }

    private void exportProjectZip(File projectDir) {
        File backupsDir = new File(WorkspaceHelper.getRootDir(this), "backups");
        if (!backupsDir.exists() && !backupsDir.mkdirs()) {
            Toast.makeText(this, "Backup folder create nahi hua", Toast.LENGTH_SHORT).show();
            return;
        }
        File outZip = new File(backupsDir, projectDir.getName() + ".zip");
        new Thread(() -> {
            try {
                ZipHelper.zipDirectory(projectDir, outZip);
                runOnUiThread(() -> Toast.makeText(
                        ProjectListActivity.this,
                        "Exported: " + outZip.getAbsolutePath(),
                        Toast.LENGTH_LONG
                ).show());
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(
                        ProjectListActivity.this,
                        "ZIP failed: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        }).start();
    }

    private void showRenameProjectDialog(File projectDir) {
        EditText input = new EditText(this);
        input.setText(projectDir.getName());

        new AlertDialog.Builder(this)
                .setTitle("Rename Project")
                .setView(input)
                .setPositiveButton("Rename", (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Name khali nahi ho sakta", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (FileManagerHelper.renameTo(projectDir, newName)) {
                        loadProjects();
                        Toast.makeText(this, "Renamed: " + newName, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Rename failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteProject(File projectDir) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Project?")
                .setMessage("Delete " + projectDir.getName() + " aur uski saari files?")
                .setPositiveButton("Delete", (d, w) -> {
                    if (FileManagerHelper.deleteRecursive(projectDir)) {
                        loadProjects();
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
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
        String[] sdks = {"24", "26", "28"};
        spSdk.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sdks));
        spSdk.setSelection(0);
        layout.addView(spSdk);

        Spinner spTemplate = new Spinner(this);
        String[] templates = {
                TemplateHelper.TEMPLATE_BASIC,
                TemplateHelper.TEMPLATE_NETWORK,
                TemplateHelper.TEMPLATE_MEDIA,
                TemplateHelper.TEMPLATE_GAME
        };
        spTemplate.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, templates));
        spTemplate.setSelection(0);
        layout.addView(spTemplate);

        new AlertDialog.Builder(this)
                .setTitle("New Android Project")
                .setView(layout)
                .setPositiveButton("Create", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String pkg = etPkg.getText().toString().trim();
                    if (name.isEmpty() || pkg.isEmpty()) {
                        Toast.makeText(this, "Name aur package bharo", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String folderName = name.replaceAll("[\\\\/:*?\"<>|]", "_");
                    int minSdk = Integer.parseInt(spSdk.getSelectedItem().toString());
                    String templateType = spTemplate.getSelectedItem().toString();

                    File target = new File(projectsDir, folderName);
                    try {
                        TemplateHelper.createAndroidProject(target, name, pkg, minSdk, templateType);
                        loadProjects();
                        Toast.makeText(this, "Created: " + name + " (" + templateType + ")", Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

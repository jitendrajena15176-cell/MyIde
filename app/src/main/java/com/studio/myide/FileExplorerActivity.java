package com.studio.myide;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class FileExplorerActivity extends AppCompatActivity {

    private File rootDir;
    private File currentDir;
    private TextView tvPath;
    private ListView listFiles;
    private final List<File> entries = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_explorer);

        String projectPath = getIntent().getStringExtra("project_path");
        if (projectPath == null || projectPath.trim().isEmpty()) {
            Toast.makeText(this, "Project path missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        rootDir = new File(projectPath);
        currentDir = rootDir;

        tvPath = findViewById(R.id.tvCurrentPath);
        listFiles = findViewById(R.id.listFiles);
        Button btnNewFile = findViewById(R.id.btnNewFile);
        Button btnNewFolder = findViewById(R.id.btnNewFolder);
        Button btnCheckBuild = findViewById(R.id.btnCheckBuild);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listFiles.setAdapter(adapter);

        btnNewFile.setOnClickListener(v -> showCreateDialog(false));
        btnNewFolder.setOnClickListener(v -> showCreateDialog(true));

        btnCheckBuild.setOnClickListener(v -> {
            Intent intent = new Intent(this, BuildLogActivity.class);
            intent.putExtra("project_path", rootDir.getAbsolutePath());
            startActivity(intent);
        });

        listFiles.setOnItemClickListener((parent, view, position, id) -> {
            File target = entries.get(position);
            if (target.isDirectory()) {
                currentDir = target;
                loadDirectory();
            } else {
                Intent intent = new Intent(this, CodeEditorActivity.class);
                intent.putExtra("file_path", target.getAbsolutePath());
                startActivity(intent);
            }
        });

        listFiles.setOnItemLongClickListener((parent, view, position, id) -> {
            File target = entries.get(position);
            showItemActionsDialog(target);
            return true;
        });

        loadDirectory();
    }

    @Override
    public void onBackPressed() {
        if (currentDir != null && !currentDir.equals(rootDir) && currentDir.getParentFile() != null) {
            currentDir = currentDir.getParentFile();
            loadDirectory();
        } else {
            super.onBackPressed();
        }
    }

    private void loadDirectory() {
        entries.clear();
        List<String> labels = new ArrayList<>();

        String rootPath = rootDir.getAbsolutePath();
        String curPath = currentDir.getAbsolutePath();
        String relPath = curPath.startsWith(rootPath) ? curPath.substring(rootPath.length()) : curPath;
        tvPath.setText(relPath.isEmpty() ? "/" : relPath);

        File[] files = currentDir.listFiles();
        if (files != null) {
            Arrays.sort(files, Comparator.comparing((File f) -> !f.isDirectory())
                    .thenComparing(f -> f.getName().toLowerCase()));
            for (File f : files) {
                entries.add(f);
                labels.add(f.isDirectory() ? "[DIR] " + f.getName() : f.getName());
            }
        }

        adapter.clear();
        adapter.addAll(labels);
        adapter.notifyDataSetChanged();
    }

    private void showCreateDialog(boolean isFolder) {
        EditText input = new EditText(this);
        input.setHint(isFolder ? "Folder name" : "File name (e.g. Helper.java)");

        new AlertDialog.Builder(this)
                .setTitle(isFolder ? "New Folder" : "New File")
                .setView(input)
                .setPositiveButton("Create", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        return;
                    }
                    File target = new File(currentDir, name);
                    try {
                        if (isFolder) {
                            if (!target.exists() && !target.mkdirs()) {
                                Toast.makeText(this, "Folder create failed", Toast.LENGTH_SHORT).show();
                                return;
                            }
                        } else {
                            File parent = target.getParentFile();
                            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                                Toast.makeText(this, "Parent folder failed", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            if (!target.exists()) {
                                try (FileOutputStream out = new FileOutputStream(target)) {
                                    out.write(new byte[0]);
                                }
                            }
                        }
                        loadDirectory();
                    } catch (IOException e) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showItemActionsDialog(File target) {
        String[] actions = target.isDirectory()
                ? new String[]{"Rename", "Delete"}
                : new String[]{"Rename", "Duplicate", "Delete"};

        new AlertDialog.Builder(this)
                .setTitle(target.getName())
                .setItems(actions, (dialog, which) -> {
                    String chosen = actions[which];
                    if ("Rename".equals(chosen)) {
                        showRenameDialog(target);
                    } else if ("Duplicate".equals(chosen)) {
                        File copy = new File(currentDir, "Copy_" + target.getName());
                        try {
                            FileManagerHelper.copyFile(target, copy);
                            loadDirectory();
                            Toast.makeText(this, "Copied: " + copy.getName(), Toast.LENGTH_SHORT).show();
                        } catch (IOException e) {
                            Toast.makeText(this, "Copy failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else if ("Delete".equals(chosen)) {
                        confirmDelete(target);
                    }
                })
                .show();
    }

    private void showRenameDialog(File target) {
        EditText input = new EditText(this);
        input.setText(target.getName());

        new AlertDialog.Builder(this)
                .setTitle("Rename")
                .setView(input)
                .setPositiveButton("Rename", (d, w) -> {
                    boolean ok = FileManagerHelper.renameTo(target, input.getText().toString());
                    if (ok) {
                        loadDirectory();
                        Toast.makeText(this, "Renamed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Rename failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(File target) {
        new AlertDialog.Builder(this)
                .setTitle("Delete?")
                .setMessage("Delete " + target.getName() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    boolean ok = FileManagerHelper.deleteRecursive(target);
                    if (ok) {
                        loadDirectory();
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

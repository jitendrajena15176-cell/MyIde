package com.studio.myide;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BuildChecker {

    public static List<String> checkProject(File projectDir) {
        List<String> logs = new ArrayList<>();
        if (projectDir == null || !projectDir.exists()) {
            logs.add("ERROR: Project folder not found.");
            return logs;
        }

        File manifest = new File(projectDir, "app/src/main/AndroidManifest.xml");
        if (!manifest.exists()) {
            logs.add("ERROR: Missing app/src/main/AndroidManifest.xml");
        } else {
            String mText = readText(manifest);
            logs.add("OK: AndroidManifest.xml found.");
            if (!mText.contains("<activity")) {
                logs.add("WARN: No <activity> declaration found in manifest.");
            }
        }

        File buildGradle = new File(projectDir, "app/build.gradle");
        if (!buildGradle.exists()) {
            logs.add("ERROR: Missing app/build.gradle");
        } else {
            String gText = readText(buildGradle);
            logs.add("OK: app/build.gradle found.");
            if (!gText.contains("namespace")) {
                logs.add("WARN: namespace missing in app/build.gradle.");
            }
        }

        List<File> javaFiles = new ArrayList<>();
        collectJavaFiles(projectDir, javaFiles);
        if (javaFiles.isEmpty()) {
            logs.add("WARN: No .java files found.");
        }

        int errorCount = 0;
        int warnCount = 0;
        for (File jf : javaFiles) {
            String code = readText(jf);
            int braceDiff = countDiff(code, '{', '}');
            int parenDiff = countDiff(code, '(', ')');
            if (braceDiff != 0 || parenDiff != 0) {
                errorCount++;
                logs.add("ERROR: " + jf.getName() + " -> braces=" + braceDiff + ", parens=" + parenDiff);
            }
            if (!code.trim().isEmpty() && !code.contains("package ")) {
                warnCount++;
                logs.add("WARN: " + jf.getName() + " -> missing package statement.");
            }
        }

        if (errorCount == 0) {
            logs.add("READY: Checks passed (" + javaFiles.size() + " Java files, " + warnCount + " warnings).");
        }
        return logs;
    }

    private static void collectJavaFiles(File dir, List<File> out) {
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isDirectory()) {
                collectJavaFiles(f, out);
            } else if (f.getName().endsWith(".java")) {
                out.add(f);
            }
        }
    }

    private static int countDiff(String text, char open, char close) {
        int diff = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == open) diff++;
            else if (c == close) diff--;
        }
        return diff;
    }

    private static String readText(File f) {
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[(int) f.length()];
            int n = fis.read(buf);
            return n > 0 ? new String(buf, 0, n, StandardCharsets.UTF_8) : "";
        } catch (IOException e) {
            return "";
        }
    }
}

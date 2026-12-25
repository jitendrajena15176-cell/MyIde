package com.studio.myide;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BuildChecker {

    public static class Issue {
        public final String severity; // OK, WARN, ERROR, READY
        public final String message;
        public final String filePath;
        public final int lineNumber;

        public Issue(String severity, String message, String filePath, int lineNumber) {
            this.severity = severity;
            this.message = message;
            this.filePath = filePath;
            this.lineNumber = lineNumber;
        }

        public String toDisplayString() {
            String base = severity + ": " + message;
            if (filePath != null && lineNumber > 0) {
                File f = new File(filePath);
                base += " (" + f.getName() + ":" + lineNumber + ")";
            }
            return base;
        }
    }

    public static List<Issue> checkProjectDetailed(File projectDir) {
        List<Issue> issues = new ArrayList<>();
        if (projectDir == null || !projectDir.exists()) {
            issues.add(new Issue("ERROR", "Project folder not found.", null, -1));
            return issues;
        }

        File manifest = new File(projectDir, "app/src/main/AndroidManifest.xml");
        if (!manifest.exists()) {
            issues.add(new Issue("ERROR", "Missing app/src/main/AndroidManifest.xml", null, -1));
        } else {
            String mText = readText(manifest);
            issues.add(new Issue("OK", "AndroidManifest.xml found.", manifest.getAbsolutePath(), 1));
            if (!mText.contains("<activity")) {
                issues.add(new Issue("WARN", "No <activity> declaration found in manifest.", manifest.getAbsolutePath(), 1));
            }
        }

        File buildGradle = new File(projectDir, "app/build.gradle");
        if (!buildGradle.exists()) {
            issues.add(new Issue("ERROR", "Missing app/build.gradle", null, -1));
        } else {
            String gText = readText(buildGradle);
            issues.add(new Issue("OK", "app/build.gradle found.", buildGradle.getAbsolutePath(), 1));
            if (!gText.contains("namespace")) {
                issues.add(new Issue("WARN", "namespace missing in app/build.gradle.", buildGradle.getAbsolutePath(), 1));
            }
        }

        List<File> javaFiles = new ArrayList<>();
        collectJavaFiles(projectDir, javaFiles);
        if (javaFiles.isEmpty()) {
            issues.add(new Issue("WARN", "No .java files found.", null, -1));
        }

        int errorCount = 0;
        int warnCount = 0;
        for (File jf : javaFiles) {
            String code = readText(jf);
            int braceDiff = countDiff(code, '{', '}');
            int parenDiff = countDiff(code, '(', ')');
            int lastLine = countLines(code);

            if (braceDiff != 0 || parenDiff != 0) {
                errorCount++;
                issues.add(new Issue(
                        "ERROR",
                        jf.getName() + " -> braces=" + braceDiff + ", parens=" + parenDiff,
                        jf.getAbsolutePath(),
                        lastLine
                ));
            }
            if (!code.trim().isEmpty() && !code.contains("package ")) {
                warnCount++;
                issues.add(new Issue(
                        "WARN",
                        jf.getName() + " -> missing package statement.",
                        jf.getAbsolutePath(),
                        1
                ));
            }
        }

        if (errorCount == 0) {
            issues.add(new Issue(
                    "READY",
                    "Checks passed (" + javaFiles.size() + " Java files, " + warnCount + " warnings).",
                    null,
                    -1
            ));
        }
        return issues;
    }

    public static List<String> checkProject(File projectDir) {
        List<Issue> detailed = checkProjectDetailed(projectDir);
        List<String> logs = new ArrayList<>(detailed.size());
        for (Issue issue : detailed) {
            logs.add(issue.toDisplayString());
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

    private static int countLines(String text) {
        int lines = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') lines++;
        }
        return lines;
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

package com.studio.myide;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class TemplateHelper {

    public static final String TEMPLATE_BASIC = "BASIC";
    public static final String TEMPLATE_NETWORK = "NETWORK";
    public static final String TEMPLATE_MEDIA = "MEDIA";
    public static final String TEMPLATE_GAME = "GAME";

    public static void createAndroidProject(File projectDir, String appName, String pkg, int minSdk) throws IOException {
        createAndroidProject(projectDir, appName, pkg, minSdk, TEMPLATE_BASIC);
    }

    public static void createAndroidProject(
            File projectDir,
            String appName,
            String pkg,
            int minSdk,
            String templateType
    ) throws IOException {
        String type = normalizeType(templateType);

        File appDir = new File(projectDir, "app");
        File srcMain = new File(appDir, "src/main");
        File pkgDir = new File(srcMain, "java/" + pkg.replace('.', '/'));
        File resLayout = new File(srcMain, "res/layout");

        pkgDir.mkdirs();
        resLayout.mkdirs();

        write(new File(projectDir, "settings.gradle"),
                "pluginManagement {\n"
                        + "    repositories {\n"
                        + "        google()\n"
                        + "        mavenCentral()\n"
                        + "        gradlePluginPortal()\n"
                        + "    }\n"
                        + "}\n"
                        + "dependencyResolutionManagement {\n"
                        + "    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)\n"
                        + "    repositories {\n"
                        + "        google()\n"
                        + "        mavenCentral()\n"
                        + "    }\n"
                        + "}\n"
                        + "rootProject.name = \"" + escapeXmlOrGroovy(appName) + "\"\n"
                        + "include ':app'\n");

        write(new File(projectDir, "build.gradle"),
                "plugins {\n"
                        + "    id 'com.android.application' version '8.2.2' apply false\n"
                        + "}\n");

        write(new File(appDir, "build.gradle"), buildAppGradle(pkg, minSdk, type));
        write(new File(srcMain, "AndroidManifest.xml"), buildManifest(appName, type));
        write(new File(pkgDir, "MainActivity.java"), buildMainActivity(pkg, appName, type));
        write(new File(resLayout, "activity_main.xml"), buildLayout(appName, type));
    }

    private static String normalizeType(String templateType) {
        if (templateType == null) return TEMPLATE_BASIC;
        String upper = templateType.trim().toUpperCase();
        switch (upper) {
            case TEMPLATE_NETWORK:
            case TEMPLATE_MEDIA:
            case TEMPLATE_GAME:
                return upper;
            default:
                return TEMPLATE_BASIC;
        }
    }

    private static String buildAppGradle(String pkg, int minSdk, String type) {
        StringBuilder deps = new StringBuilder();
        deps.append("    implementation 'androidx.appcompat:appcompat:1.6.1'\n");
        deps.append("    implementation 'com.google.android.material:material:1.11.0'\n");

        if (TEMPLATE_NETWORK.equals(type)) {
            deps.append("    implementation 'com.squareup.okhttp3:okhttp:4.12.0'\n");
            deps.append("    implementation 'com.google.code.gson:gson:2.10.1'\n");
        } else if (TEMPLATE_MEDIA.equals(type)) {
            deps.append("    implementation 'androidx.recyclerview:recyclerview:1.3.2'\n");
        } else if (TEMPLATE_GAME.equals(type)) {
            deps.append("    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'\n");
        }

        return "plugins {\n"
                + "    id 'com.android.application'\n"
                + "}\n\n"
                + "android {\n"
                + "    namespace '" + pkg + "'\n"
                + "    compileSdk 34\n\n"
                + "    defaultConfig {\n"
                + "        applicationId \"" + pkg + "\"\n"
                + "        minSdk " + minSdk + "\n"
                + "        targetSdk 34\n"
                + "        versionCode 1\n"
                + "        versionName \"1.0\"\n"
                + "    }\n\n"
                + "    compileOptions {\n"
                + "        sourceCompatibility JavaVersion.VERSION_17\n"
                + "        targetCompatibility JavaVersion.VERSION_17\n"
                + "    }\n"
                + "}\n\n"
                + "dependencies {\n"
                + deps
                + "}\n";
    }

    private static String buildManifest(String appName, String type) {
        String permission = TEMPLATE_NETWORK.equals(type)
                ? "    <uses-permission android:name=\"android.permission.INTERNET\"/>\n"
                : "";

        return "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n"
                + permission
                + "    <application android:label=\"" + escapeXmlOrGroovy(appName) + "\" android:theme=\"@style/Theme.AppCompat.Light.DarkActionBar\">\n"
                + "        <activity android:name=\".MainActivity\" android:exported=\"true\">\n"
                + "            <intent-filter>\n"
                + "                <action android:name=\"android.intent.action.MAIN\"/>\n"
                + "                <category android:name=\"android.intent.category.LAUNCHER\"/>\n"
                + "            </intent-filter>\n"
                + "        </activity>\n"
                + "    </application>\n"
                + "</manifest>\n";
    }

    private static String buildMainActivity(String pkg, String appName, String type) {
        String extraNote;
        if (TEMPLATE_NETWORK.equals(type)) {
            extraNote = "        // Preset: NETWORK (OkHttp + Gson + INTERNET ready)\n";
        } else if (TEMPLATE_MEDIA.equals(type)) {
            extraNote = "        // Preset: MEDIA (MediaPlayer / RecyclerView ready)\n";
        } else if (TEMPLATE_GAME.equals(type)) {
            extraNote = "        // Preset: GAME (GLSurfaceView / OpenGL ES 2.0 ready)\n";
        } else {
            extraNote = "        // Preset: BASIC\n";
        }

        return "package " + pkg + ";\n\n"
                + "import android.os.Bundle;\n"
                + "import androidx.appcompat.app.AppCompatActivity;\n\n"
                + "public class MainActivity extends AppCompatActivity {\n"
                + "    @Override\n"
                + "    protected void onCreate(Bundle savedInstanceState) {\n"
                + "        super.onCreate(savedInstanceState);\n"
                + "        setContentView(R.layout.activity_main);\n"
                + extraNote
                + "    }\n"
                + "}\n";
    }

    private static String buildLayout(String appName, String type) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<FrameLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
                + "    android:layout_width=\"match_parent\"\n"
                + "    android:layout_height=\"match_parent\">\n"
                + "    <TextView\n"
                + "        android:layout_width=\"wrap_content\"\n"
                + "        android:layout_height=\"wrap_content\"\n"
                + "        android:layout_gravity=\"center\"\n"
                + "        android:text=\"Hello " + escapeXmlOrGroovy(appName) + " (" + type + ")\"/>\n"
                + "</FrameLayout>\n";
    }

    private static String escapeXmlOrGroovy(String input) {
        if (input == null) return "";
        return input.replace("\"", "").replace("&", "and");
    }

    private static void write(File file, String content) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }
}

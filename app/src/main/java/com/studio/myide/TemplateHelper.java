package com.studio.myide;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class TemplateHelper {

    public static void createAndroidProject(File projectDir, String appName, String pkg, int minSdk) throws IOException {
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
                        + "rootProject.name = \"" + appName + "\"\n"
                        + "include ':app'\n");

        write(new File(projectDir, "build.gradle"),
                "plugins {\n"
                        + "    id 'com.android.application' version '8.2.2' apply false\n"
                        + "}\n");

        write(new File(appDir, "build.gradle"),
                "plugins {\n"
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
                        + "    implementation 'androidx.appcompat:appcompat:1.6.1'\n"
                        + "    implementation 'com.google.android.material:material:1.11.0'\n"
                        + "}\n");

        write(new File(srcMain, "AndroidManifest.xml"),
                "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n"
                        + "    <application android:label=\"" + appName + "\" android:theme=\"@style/Theme.AppCompat.Light.DarkActionBar\">\n"
                        + "        <activity android:name=\".MainActivity\" android:exported=\"true\">\n"
                        + "            <intent-filter>\n"
                        + "                <action android:name=\"android.intent.action.MAIN\"/>\n"
                        + "                <category android:name=\"android.intent.category.LAUNCHER\"/>\n"
                        + "            </intent-filter>\n"
                        + "        </activity>\n"
                        + "    </application>\n"
                        + "</manifest>\n");

        write(new File(pkgDir, "MainActivity.java"),
                "package " + pkg + ";\n\n"
                        + "import android.os.Bundle;\n"
                        + "import androidx.appcompat.app.AppCompatActivity;\n\n"
                        + "public class MainActivity extends AppCompatActivity {\n"
                        + "    @Override\n"
                        + "    protected void onCreate(Bundle savedInstanceState) {\n"
                        + "        super.onCreate(savedInstanceState);\n"
                        + "        setContentView(R.layout.activity_main);\n"
                        + "    }\n"
                        + "}\n");

        write(new File(resLayout, "activity_main.xml"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                        + "<FrameLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
                        + "    android:layout_width=\"match_parent\"\n"
                        + "    android:layout_height=\"match_parent\">\n"
                        + "    <TextView\n"
                        + "        android:layout_width=\"wrap_content\"\n"
                        + "        android:layout_height=\"wrap_content\"\n"
                        + "        android:layout_gravity=\"center\"\n"
                        + "        android:text=\"Hello " + appName + "\"/>\n"
                        + "</FrameLayout>\n");
    }

    private static void write(File file, String content) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        out.write(content.getBytes(StandardCharsets.UTF_8));
        out.close();
    }
}

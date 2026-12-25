package com.studio.myide;

import android.content.Context;
import java.io.File;

public class WorkspaceHelper {

    public static File getRootDir(Context context) {
        File base = context.getExternalFilesDir(null);
        if (base == null) {
            base = context.getFilesDir();
        }
        File root = new File(base, "MyIdeWorkspace");
        if (!root.exists()) {
            root.mkdirs();
        }
        return root;
    }

    public static File getProjectsDir(Context context) {
        File dir = new File(getRootDir(context), "projects");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File getTemplatesDir(Context context) {
        File dir = new File(getRootDir(context), "templates");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }
}

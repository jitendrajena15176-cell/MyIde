package com.studio.myide;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class FileManagerHelper {

    public static boolean deleteRecursive(File target) {
        if (target == null || !target.exists()) {
            return false;
        }
        if (target.isDirectory()) {
            File[] children = target.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!deleteRecursive(child)) {
                        return false;
                    }
                }
            }
        }
        return target.delete();
    }

    public static boolean renameTo(File source, String newName) {
        if (source == null || !source.exists() || newName == null || newName.trim().isEmpty()) {
            return false;
        }
        File parent = source.getParentFile();
        if (parent == null) {
            return false;
        }
        File dest = new File(parent, newName.trim());
        if (dest.exists()) {
            return false;
        }
        return source.renameTo(dest);
    }

    public static void copyFile(File src, File dst) throws IOException {
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        }
    }
}

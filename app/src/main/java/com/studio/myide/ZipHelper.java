package com.studio.myide;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ZipHelper {

    public static void zipDirectory(File sourceDir, File outputZip) throws IOException {
        if (sourceDir == null || !sourceDir.exists()) {
            throw new IOException("Source folder not found");
        }
        File parent = outputZip.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputZip))) {
            String basePath = sourceDir.getAbsolutePath();
            zipRecursive(sourceDir, basePath, zos);
        }
    }

    private static void zipRecursive(File current, String basePath, ZipOutputStream zos) throws IOException {
        File[] children = current.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            String fullPath = child.getAbsolutePath();
            String entryName = fullPath.startsWith(basePath)
                    ? fullPath.substring(basePath.length()).replace('\\', '/')
                    : child.getName();
            if (entryName.startsWith("/")) {
                entryName = entryName.substring(1);
            }
            if (child.isDirectory()) {
                if (!entryName.isEmpty()) {
                    zos.putNextEntry(new ZipEntry(entryName + "/"));
                    zos.closeEntry();
                }
                zipRecursive(child, basePath, zos);
            } else {
                zos.putNextEntry(new ZipEntry(entryName));
                try (FileInputStream fis = new FileInputStream(child)) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = fis.read(buf)) > 0) {
                        zos.write(buf, 0, n);
                    }
                }
                zos.closeEntry();
            }
        }
    }
}

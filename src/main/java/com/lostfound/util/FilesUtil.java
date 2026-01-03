package com.lostfound.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Properties;

public class FilesUtil {
    private static String imagesDir;
    private static String returnsDir;

    static {
        try (InputStream in = FilesUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties p = new Properties();
            if (in != null) p.load(in);
            else {
                try (InputStream ex = FilesUtil.class.getClassLoader().getResourceAsStream("config.example.properties")) {
                    p.load(ex);
                }
            }
            imagesDir = p.getProperty("uploads.images", "uploads/images");
            returnsDir = p.getProperty("uploads.returns", "uploads/return_proofs");
            new File(imagesDir).mkdirs();
            new File(returnsDir).mkdirs();
        } catch (IOException ignored) {}
    }

    public static String saveToImages(File source) throws IOException {
        String name = System.currentTimeMillis() + "_" + source.getName();
        File dest = new File(imagesDir, name);
        Files.copy(source.toPath(), dest.toPath());
        return dest.getPath();
    }

    public static String saveToReturns(File source) throws IOException {
        String name = System.currentTimeMillis() + "_" + source.getName();
        File dest = new File(returnsDir, name);
        Files.copy(source.toPath(), dest.toPath());
        return dest.getPath();
    }
}

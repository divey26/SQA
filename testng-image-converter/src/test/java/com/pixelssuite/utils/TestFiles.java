package com.pixelssuite.utils;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class TestFiles {

    private static final Path TEST_IMAGE_DIR = Paths.get(
            System.getProperty("testImageDir", "../test image")
    ).toAbsolutePath().normalize();

    private TestFiles() {
    }

    public static Path get(String fileName) {
        return TEST_IMAGE_DIR.resolve(fileName).normalize();
    }
}

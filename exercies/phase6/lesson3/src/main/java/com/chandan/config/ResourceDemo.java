package com.chandan.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

// Lesson 6.3, part 1: files that travel inside the app.
public class ResourceDemo {

    public static void main(String[] args) throws IOException {
        System.out.println("--- 1. as a normal file: depends on the folder you run from");
        System.out.println("run from: " + Path.of("").toAbsolutePath());
        try {
            System.out.print(Files.readString(Path.of("src/main/resources/welcome.txt")));
        } catch (NoSuchFileException e) {
            System.out.println("NoSuchFileException: " + e.getMessage());
        }

        System.out.println("--- 2. as a resource: works from every folder");
        try (InputStream in = ResourceDemo.class.getResourceAsStream("/welcome.txt")) {
            System.out.print(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }

        System.out.println("--- 3. missing resource: null, no exception");
        System.out.println(ResourceDemo.class.getResourceAsStream("/nope.txt"));

        System.out.println("--- 4. without the / Java looks in this class's package");
        System.out.println(ResourceDemo.class.getResourceAsStream("welcome.txt"));
    }
}

package com.chandan.demo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;

public class Main {
    static void main() throws IOException {

        Path dir = Path.of("out/phase6/basics");
        Files.createDirectories(dir);

        System.out.println("--- 1. memory forgets, a file remembers");

        Path counterFile = dir.resolve("counter.txt");

        int onDisk = 0;
        if (Files.exists(counterFile)) {
            onDisk = Integer.parseInt(Files.readString(counterFile));
        }
        onDisk++;
        Files.writeString(counterFile, String.valueOf(onDisk));
        System.out.println("file: " + onDisk);

        IO.println("--- 2. a file is only a row of numbers (bytes)");

        Path hiFile = dir.resolve("hi.text");
        Files.writeString(hiFile, "Hi\n");
        IO.println(Arrays.toString(Files.readAllBytes(hiFile)));

        IO.println("--- 3. InputStream: one byte per read(), -1 at the end");

        try (InputStream in = Files.newInputStream(hiFile)) {
            IO.println(in.read());
            IO.println(in.read());
            IO.println(in.read());
            IO.println(in.read());
        }

        IO.println("--- 4. same file, read as bytes and as chars");

        Path priceFile = dir.resolve("price.txt");
        Files.writeString(priceFile, "₹5");

        try (InputStream in = Files.newInputStream(priceFile)) {
            IO.println("InputStream: " + in.read() + " " + in.read() + " " + in.read() + " " + in.read());
        }

        try (Reader reader = Files.newBufferedReader(priceFile)) {
            IO.println("Reader:      " + (char) reader.read() + " " + (char) reader.read());
        }

        IO.println("--- 5. BufferedReader: one line per readLine(), null at the end");

        Path orderFIle = dir.resolve("orders.txt");

        Files.writeString(orderFIle,"asha, 250\nravi,90\n");
        try (BufferedReader reader = Files.newBufferedReader(orderFIle)) {
            IO.println(reader.readAllAsString());
            IO.println(reader.readLine());
            IO.println(reader.readLine());
            IO.println(reader.readLine());


        }

        System.out.println("₹50".length());
        System.out.println("₹50".getBytes(StandardCharsets.UTF_8).length);

        BufferedWriter w = Files.newBufferedWriter(hiFile);
        w.write("hello");
        System.out.println(Files.size(hiFile));
        w.close();
        System.out.println(Files.size(hiFile));

        Files.writeString(hiFile, "a\n\nb\n");
        int count = 0;
        try (BufferedReader r = Files.newBufferedReader(hiFile)) {
            while (r.readLine() != null) {
                count++;
            }
        }
        System.out.println("count "+ count);

        InputStream in = new ByteArrayInputStream(new byte[5]);
        byte[] buffer = new byte[4];
        System.out.println(in.read(buffer));
        System.out.println(in.read(buffer));
        System.out.println(in.read(buffer));

        byte[] bytes = "é".getBytes(StandardCharsets.UTF_8);
        System.out.println(new String(bytes, StandardCharsets.ISO_8859_1).length());


    }
    
}





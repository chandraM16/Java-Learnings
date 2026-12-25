package com.chandan.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Demo {
    static void main() throws Exception {

        RuntimeException e = new RuntimeException("cannot save", new IOException("disk full"));
        System.out.println(e.getMessage());
        System.out.println(e.getCause().getMessage());

    }

    static int parse(String text) {
        int n = 0;
        try {
            n = Integer.parseInt(text);
        } catch (NumberFormatException e) {
        }
        return n;
    }

    static class OrderException extends RuntimeException {
        OrderException(String message) {
            super(message);
        }

        OrderException(String message, Throwable cause) {
            super(message, cause);
        }
    }


}



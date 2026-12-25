package com.chandan.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Demo {
    static void main() throws Exception {

        try {
            try {
                Integer.parseInt("x");
            } catch (NumberFormatException e) {
                throw new OrderException("bad order id", e);
            }
        } catch (OrderException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getCause().getClass().getSimpleName());
        }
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



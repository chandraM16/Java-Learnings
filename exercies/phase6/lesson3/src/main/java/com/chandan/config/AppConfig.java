package com.chandan.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

// Lesson 6.3 debug (REQUIRED). Everything compiles.
//
// Target output:
//   name: Café Chandan
//   currency: ₹
//   port: 9090
//   port without setting: 8080
//   config not found: /nope.properties
public class AppConfig {

    // (1) Loads a .properties resource. Three requirements:
    //     - our files are UTF-8
    //     - a missing file gives an IllegalStateException with the message "config not found: <name>"
    //     - leaves nothing open
    static Properties load(String name) throws IOException {
        Properties props = new Properties();
        InputStream in = AppConfig.class.getResourceAsStream(name);
        props.load(in);
        return props;
    }

    // (2) The port from the config, or 8080 if server.port is not set.
    static int port(Properties props) {
        return Integer.parseInt(props.getProperty("server.port"));
    }

    // main is off-limits.
    public static void main(String[] args) throws IOException {
        Properties props = load("/app.properties");
        System.out.println("name: " + props.getProperty("app.name"));
        System.out.println("currency: " + props.getProperty("app.currency"));
        System.out.println("port: " + port(props));
        System.out.println("port without setting: " + port(new Properties()));
        try {
            load("/nope.properties");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}

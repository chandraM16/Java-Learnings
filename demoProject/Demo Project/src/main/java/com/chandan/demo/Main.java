package com.chandan.demo;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    record Point(int x, int y) {
    }

    record Price(long paise) {
        Price {
            if (paise < 0) {
                throw new IllegalArgumentException("Negative paise");
            }
        }
    }

    record Cart(String id, List<String> items) {
    }

    static void main() {
        Point p = new Point(1, 2);
        Point q = new Point(1, 2);
        IO.println(p);
        IO.println(p.equals(q)); // true
        IO.println(p == q); // false

        Set<Point> set = new HashSet<>();
        set.add(p);
        set.add(q);
        IO.println(set.size());


        List<String> list = new ArrayList<>(List.of("Pen"));
        Cart c = new Cart("C1", list);
        list.add("Book");
        IO.println(c);

        p.getX();
//        p.x = 5;
//        new Price((-5));
    }

}





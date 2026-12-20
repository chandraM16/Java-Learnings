package com.chandan.demo;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public class Demo {
    record Sale(String id, String city, long paise) {
    }

    record Cart(List<String> item) {
    }

    record Box(List<String> item) {
        Box {
            item = List.copyOf(item);
        }
    }

    sealed interface Msg permits Text, Photo {
    }

    record Text(String body) implements Msg {
    }

    record Photo(int kb) implements Msg {
    }

    static String show(Msg m) {
        return switch (m) {
            case Photo(int kb) when kb > 500 -> "big photo";
            case Photo(int kb) -> "photo " + kb;
            case Text t -> "text " + t.body;
        };
    }

    static String make() {
        System.out.println("make run");
        return "made";
    }


    static void main() {

        List<Sale> sales = List.of(new Sale("S1", "pune", 500), new Sale("S2", "delhi", 1500), new Sale("S3", "pune", 2500), new Sale("S4", "goa", 1500));

        System.out.println(sales.stream().filter(s -> s.paise() > 1000).map(Sale::id).toList());

        sales.stream().peek(s -> System.out.println("see " + s.id()));
        System.out.println("built");

        System.out.println(sales.stream().anyMatch(s -> {
            System.out.println("check " + s.id());
            return s.paise() > 1000;
        }));

        Map<String, Long> perCity = sales.stream().collect(groupingBy(Sale::city, TreeMap::new, counting()));
        System.out.println(perCity);

        // A5
        System.out.println(sales.stream().collect(Collectors.partitioningBy(s -> s.paise() > 9000, counting())));

        // A6
//        Map<String, String> byCity = sales.stream().collect(Collectors.toMap(Sale::city, Sale::id));
//        System.out.println(byCity);

        //A7
        System.out.println(Optional.of("x").orElse(make()));

        System.out.println(Optional.<String>empty().map(String::length).orElse(-1));

        Sale p = new Sale("S9", "goa", 10);
        Sale q = new Sale("S9", "goa", 10);

        System.out.println(p.equals(q) + " " + (p == q));

        List<String> list = new ArrayList<>(List.of("a"));
        Cart cart = new Cart(list);
        Box box = new Box(list);
        list.add("b");
        System.out.println(cart.item() + " " + box.item());

        System.out.println(show(new Photo(500)));

        String t = """
                x
                  %d
                """.formatted(7);
        System.out.println("[" + t + "]");

        Status st = Status.SENT;
        switch (st) {
            case NEW -> System.out.println("new");
            case PAID -> System.out.println("paid");
        }
        Comparator<Sale> b8 = Comparator.comparingLong(Sale::paise).reversed();

    }
    enum Status { NEW, PAID, SENT }
}



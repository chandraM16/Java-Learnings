package com.chandan.demo;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    record Order(String id, String customer, String city, long amountPaise, String status) {
    }

    static void main() {
        List<Order> orders = List.of(new Order("A1", "meera", "Pune", 49900, "PAID"), new Order("A2", "zoya", "Delhi", 150000, "CANCELLED"), new Order("A3", "meera", "Pune", 275000, "PAID"), new Order("A4", "arjun", "Mumbai", 9900, "PAID"), new Order("A5", "zoya", "Delhi", 60000, "PAID"));

        Map<String, List<Order>> byCustomer = orders.stream().collect(Collectors.groupingBy(Order::customer));

        IO.println(byCustomer);

        //------

        Map<String, Long> x = orders.stream().collect((Collectors.groupingBy(Order::city, TreeMap::new, Collectors.counting())));

        IO.println(x);

        //------


        Map<String, Long> countPerCustomer = orders.stream().collect(Collectors.groupingBy(Order::customer, TreeMap::new, Collectors.counting()));
        IO.println(countPerCustomer);


        Map<String, Long> revenuePerCity = orders.stream().collect(Collectors.groupingBy(Order::city, Collectors.summingLong(Order::amountPaise)));

        IO.println(revenuePerCity);

        
    }

}





package com.chandan.demo;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    record Money(String currency, Long amount) {
    }

    record Product(String name, long amountPaise){
        Product{
            if(amountPaise < 0){
                throw new IllegalArgumentException("Amount can't be less than zero");
            }
            name = name.trim();
        }
    }

    static void main() {


        Money m1 = new Money("INR", 10000L);
        Money m2 = new Money("INR", 10000L);

        IO.println(m1);

    }

}





package com.chandan.demo;

import java.util.Optional;

public class Main {
    static void main() {
        Optional<String> name =  getName();
        name.ifPresent((n) ->{
            IO.println(n.length());
        });
        String n1 = name.orElse("Unknown");
        IO.println(n1);

        IO.println(name.orElseGet(()-> "No Name"));

//        System.out.println(name.orElseThrow());

        name.ifPresentOrElse(System.out::println, ()->{
            System.out.println("Unknown - - ");
        });
    }

    public static Optional<String> getName() {
//        return Optional.of(null);
//        return Optional.ofNullable(null);
        return Optional.empty();
    }

}





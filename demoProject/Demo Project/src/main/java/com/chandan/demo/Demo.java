package com.chandan.demo;

import java.util.Optional;

public class Demo {
    static void main() {
        Optional<User> u = getUser();
//        if (u != null) {
//            Address address = u.address;
//            if (address != null) {
//                String city = address.city;
//                if (city != null) {
//                    IO.println(city);
//                }
//            }
//        }
//
//        IO.println(u.map(x -> x.address).map(x -> x.city).orElseGet(() -> {
//            IO.println("unkown");
//            return "unknow";
//        }));

        u.map(x -> x.address).map(x -> {
            x.ifPresent((add) -> {
                IO.println(add.city);
            });
            return x.get();
        }).map((x -> x.city));

    }

    private static Optional<User> getUser() {
        Address add = new Address();
        add.city = "Nagpur";

        User user = new User();
        user.address = Optional.of(add);

        return Optional.of(user);
//        return Optional.empty();
    } 
}

class User {
    public Optional<Address> address;
}

class Address {
    public String city;
}

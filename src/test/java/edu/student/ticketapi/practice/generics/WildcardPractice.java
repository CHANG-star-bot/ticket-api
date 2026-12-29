package edu.student.ticketapi.practice.generics;

import java.util.ArrayList;
import java.util.List;

public class WildcardPractice {

    public static double sum(List<? extends Number> items) {
        double total = 0;

        for (Number item : items) {
            total += item.doubleValue();
        }

        return total;
    }

    public static void addNumbers(List<? super Integer> items) {
        items.add(100);
        items.add(200);
    }

    public static void main(String[] args) {

        List<Integer> integers = List.of(1, 2, 3);
        List<Double> doubles = List.of(1.5, 2.5, 3.5);

        System.out.println(sum(integers));
        System.out.println(sum(doubles));

        List<Number> numbers = new ArrayList<>();

        addNumbers(numbers);

        System.out.println(numbers);
    }
}
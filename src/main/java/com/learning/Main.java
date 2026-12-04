package com.learning;

import java.util.ArrayList;
import java.util.SequencedCollection;

public class Main {
    public static void main(String[] args) {
        SequencedCollection<String> names = new ArrayList<>();

        names.add("John");
        names.add("Alex");
        names.add("Brad");

        System.out.println(names.getFirst());
    }
}
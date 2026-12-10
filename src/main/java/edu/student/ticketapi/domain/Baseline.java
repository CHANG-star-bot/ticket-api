package edu.student.ticketapi.domain;

import edu.student.ticketapi.exception.InvalidInputException;

public class Baseline {
    public static String normalizeTitle(String raw) {
        if (raw == null) {
            throw new InvalidInputException("Title cannot be null");
        }

        String title = raw.trim();

        if (title.isEmpty()) {
            throw new InvalidInputException("Title cannot be empty");
        }

        if (title.length() > 60) {
            throw new InvalidInputException("Title cannot exceed 60 characters");
        }

        return title;
    }

    public static void main(String[] args){
        try{
            String result = Baseline.normalizeTitle("");
            System.out.println(result);
        }catch (IllegalArgumentException e){
            System.err.println("捕获到异常: " + e.getMessage());
        }
    }
}

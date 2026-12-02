package edu.student.ticketapi.domain;

public class Baseline {
    public static String normalizeTitle(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Title cannot be null");
        }

        String title = raw.trim();

        if (title.isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (title.length() > 60) {
            throw new IllegalArgumentException("Title cannot exceed 60 characters");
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

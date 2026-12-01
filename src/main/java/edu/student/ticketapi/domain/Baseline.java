package edu.student.ticketapi.domain;

public class Baseline {
    public static String normalizeTitle(String raw)
    {
        if(raw==null||raw.trim().isEmpty()||raw.trim().length()>60){
            throw  new IllegalArgumentException();
        }
        return raw.trim();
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

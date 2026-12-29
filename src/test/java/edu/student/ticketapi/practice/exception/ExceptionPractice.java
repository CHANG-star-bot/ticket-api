package edu.student.ticketapi.practice.exception;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExceptionPractice {
    public static String readFile(Path path) throws IOException {
        if(!Files.exists(path)){
            throw new IOException("文件不存在");
        }

        return  Files.readString(path);
    }

    public static void main(String[] args){
        Path path=Path.of("missing-file.txt");

        try{
            String read=readFile(path);
        }catch (IOException e){
            System.out.println(e.getMessage());
        }
        System.out.println("程序继续运行");
    }
}

package edu.student.ticketapi.practice.io;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class FilePractice {

    public static void main(String[] args) throws IOException {

        Path path = Path.of("day35.txt");

        System.out.println(path.toAbsolutePath());

        System.out.println(Files.exists(path));

        Files.writeString(path, "Hello Java IO!");

        String content = Files.readString(path);

        System.out.println(content);

        System.out.println(Files.exists(path));

        System.out.println(Files.size(path));

        System.out.println("-----------------------------");

        Path path1=Path.of("day35-tickets.txt");
        Files.writeString(path1,"Printer\n");
        Files.writeString(path1,"Network\n", StandardOpenOption.APPEND);
        Files.writeString(path1,"Computer\n", StandardOpenOption.APPEND);
        List<String> stringList=Files.readAllLines(path1).stream().sorted().toList();
        System.out.println(stringList);
        System.out.println(stringList.size());

        System.out.println("\n-----------------------------");

        Path path2 = Path.of("day35-encoding.txt");

        String text = "ABC中";

        Files.writeString(path2, text);

        System.out.println(text.length());
        System.out.println(Files.size(path2));

        byte[] bytes = Files.readAllBytes(path2);

        for (byte b : bytes) {
            System.out.printf("%02X ", b);
        }

        System.out.println("\n-----------------------------");
        FileInputStream input=new FileInputStream("day35-encoding.txt"); //FileInputStream 逐字节读取

        Path path3 = Path.of("day35-copy.txt");
        FileOutputStream output=new FileOutputStream("day35-copy.txt");

        byte[] buffer=new byte[4];
        int len;

        while ((len = input.read(buffer)) != -1) { //批量读写，效率较高
            output.write(buffer,0,len);
            System.out.println("本次读取：" + len);
        }
        input.close();
        output.close();
        System.out.println(Files.readString(path3));

        System.out.println("\n-----------------------------");

        FileReader reader = new FileReader( //FileReader：字符输入流
                "day35-encoding.txt",
                StandardCharsets.UTF_8
        );

        int ch;

        while ((ch = reader.read()) != -1) {
            System.out.println((char) ch);
        }

        reader.close();

        System.out.println("\n-----------------------------");

        FileWriter writer = new FileWriter( //FileWriter：字符输出流
                "day35-text.txt",
                StandardCharsets.UTF_8
        );

        writer.write("你好，Java！");
        writer.write("\n");
        writer.write("今天学习字符流。");

        writer.close();

        System.out.println("\n-----------------------------");

        BufferedReader reader1 = new BufferedReader( //BufferedReader：按行读取
                new FileReader(
                        "day35-tickets.txt",
                        StandardCharsets.UTF_8
                )
        );

        String line;

        while ((line = reader1.readLine()) != null) {
            System.out.println(line);
        }

        reader1.close();

        System.out.println("\n-----------------------------");

        Path logPath = Path.of("day35-log.txt");

        Files.writeString(logPath,
                "INFO Server started\n" +
                        "ERROR Database connection failed\n" +
                        "INFO Request received\n" +
                        "ERROR Ticket not found\n" +
                        "INFO Server stopped\n"
        );

        try(BufferedReader reader2=new BufferedReader(new FileReader("day35-log.txt",StandardCharsets.UTF_8))){
            String line2;
            int count=0;

            while ((line2=reader2.readLine())!=null){
                if(line2.startsWith("ERROR")){
                    System.out.println(line2);
                    count+=1;
                }
            }

            System.out.println("错误日志数量："+count);
        }catch (IOException e){
            System.out.println(e.getMessage());
        }
    }
}
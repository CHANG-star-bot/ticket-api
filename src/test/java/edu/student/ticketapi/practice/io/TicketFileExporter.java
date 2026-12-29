package edu.student.ticketapi.practice.io;

import edu.student.ticketapi.practice.stream.TicketStreamUtils;

import edu.student.ticketapi.domain.Ticket;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;

public class TicketFileExporter {
    public static void exportTickets(
            List<Ticket> tickets,
            Path path
    ) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            List<Ticket> open=TicketStreamUtils.findOpenTickets(tickets).stream().sorted(Comparator.comparing(Ticket::getId)).toList();

                for(int i=0;i<open.size();i++){
                    writer.write(open.get(i).getId()+" | "+open.get(i).getTitle()+" | "+open.get(i).getStatus());
                    writer.newLine();
                }
        }

    }
}

package edu.student.ticketapi.repository;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TicketRowMapper implements RowMapper<Ticket> {

    @Override
    public Ticket mapRow(ResultSet rs,int rowNum) throws SQLException {
        long id=rs.getLong("id");
        String title=rs.getString("title");
        String description=rs.getString("description");
        String status=rs.getString("status");
        try{
            TicketStatus ticketStatus=TicketStatus.valueOf(status);
            return new Ticket(id, title, description, ticketStatus);
        }catch (IllegalArgumentException e){
            throw new DataRetrievalFailureException("Invalid ticket data in database", e);
        }
    }
}

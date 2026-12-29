package edu.student.ticketapi.repository;

import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.query.TicketListItem;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TicketListItemRowMapper
        implements RowMapper<TicketListItem> {

    @Override
    public TicketListItem mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        long id = rs.getLong("id");
        Long reporterId = rs.getObject("reporter_id", Long.class);
        Long assigneeId = rs.getObject("assignee_id", Long.class);
        String title = rs.getString("title");
        String description=rs.getString("description");
        String reporterName=rs.getString("reporter_name");
        String assigneeName=rs.getString("assignee_name");
        String status=rs.getString("status");

        try{
            TicketStatus ticketStatus=TicketStatus.valueOf(status);
            return new TicketListItem(id, title, description, ticketStatus,reporterId,reporterName,assigneeId,assigneeName);
        }catch (IllegalArgumentException e){
            throw new DataRetrievalFailureException("Invalid ticket data in database", e);
        }
    }
}
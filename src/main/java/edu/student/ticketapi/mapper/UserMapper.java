package edu.student.ticketapi.mapper;

import edu.student.ticketapi.domain.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    User findById(Long id);

    List<User> findAll();
}

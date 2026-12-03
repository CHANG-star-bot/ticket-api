package edu.student.ticketapi.web;

import edu.student.ticketapi.exception.TicketNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice //注册统一异常处理组件
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class) //指定要处理的异常类型
    public ResponseEntity<Map<String,String>> handleInvalidArgument(IllegalArgumentException e){ //接受实际发生的异常对象

        String message=e.getMessage();

        if(message==null||message.isBlank()){
            message="Invalid argument";
        }

        return ResponseEntity.status(400).body( //设置http状态码
                Map.of("code","INVALID_ARGUMENT","message",message) //快速创建包含键值对的MAP
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String,String>> handleInvalidJson(HttpMessageNotReadableException e){

        return ResponseEntity.status(400).body(
                Map.of("code","INVALID_JSON","message","Invalid JSON request body")
        );
    }

    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleTicketNotFound(TicketNotFoundException e){

        String message=e.getMessage();
        if(message==null||message.isBlank()){
            message="ticket not found";
        }

        return ResponseEntity.status(404).body(
                Map.of("code","TICKET_NOT_FOUND","message",message)
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String,String>> handleInvalidStatusTransition(IllegalStateException e){
        return ResponseEntity.status(409).body(
                Map.of("code","INVALID_STATUS_TRANSITION","message","Invalid status transition")
        );
    }
}

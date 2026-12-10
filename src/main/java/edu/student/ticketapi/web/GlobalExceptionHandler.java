package edu.student.ticketapi.web;

import edu.student.ticketapi.exception.InvalidStatusTransitionException;
import edu.student.ticketapi.exception.TicketNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import edu.student.ticketapi.exception.InvalidInputException;
import java.util.Map;

@RestControllerAdvice //注册统一异常处理组件
public class GlobalExceptionHandler {

    private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class); //创建了一个属于当前类的日志记录器

    @ExceptionHandler(InvalidInputException.class) //指定要处理的异常类型
    public ResponseEntity<Map<String,String>> handleInvalidArgument(InvalidInputException e){ //接受实际发生的异常对象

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

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<Map<String,String>> handleInvalidStatusTransition(InvalidStatusTransitionException e){
        return ResponseEntity.status(409).body(
                Map.of("code","INVALID_STATUS_TRANSITION","message","Invalid status transition")
        );
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String,String>> handleDatabaseError(DataAccessException e){
        log.error("Database access failed",e); //开发人员	记录详细异常及堆栈
        return ResponseEntity.status(500).body(
                Map.of("code","DATABASE_ERROR","message","Database access failed") //接口调用者	返回安全的错误提示
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String,String>> handleTypeMismatch(MethodArgumentTypeMismatchException e){
        return ResponseEntity.status(400).body(
                Map.of("code","INVALID_ARGUMENT","message","Invalid request parameter")
        );
    }
}

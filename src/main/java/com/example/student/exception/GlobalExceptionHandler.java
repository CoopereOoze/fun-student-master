package com.example.student.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

/**
 * Перехватывает исключения из контроллеров и возвращает JSON {"statusCode": ..., "message": ...}.
 * Каждая ошибка записывается в журнал.
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /** Запись не найдена - 404. */
    @ExceptionHandler
    public ResponseEntity<AppError> catchEntityNotFoundException(EntityNotFoundException e) {
        log.warn("Не найдено: {}", e.getMessage());
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** Email уже занят - 400. */
    @ExceptionHandler
    public ResponseEntity<AppError> catchEmailAlreadyExists(EmailAlreadyExistsException e) {
        log.warn("Повторный email: {}", e.getMessage());
        return build(HttpStatus.BAD_REQUEST, "Пользователь с таким email уже существует");
    }

    /** Не прошла проверка @Valid (например, пустой email при входе) - 400. */
    @ExceptionHandler
    public ResponseEntity<AppError> catchValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("\n"));
        log.warn("Ошибка проверки данных: {}", message);
        return build(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<AppError> build(HttpStatus status, String message) {
        return new ResponseEntity<>(new AppError(status.value(), message), status);
    }
}

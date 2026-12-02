package com.gamecommunity.common.exception;

import com.gamecommunity.common.response.ErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponse> status(ResponseStatusException error) {
        String reason = error.getReason() == null ? "요청을 처리할 수 없습니다." : error.getReason();
        return ResponseEntity.status(error.getStatusCode()).body(new ErrorResponse(reason));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidField(MethodArgumentNotValidException error) {
        String field = error.getBindingResult().getFieldErrors().get(0).getField();
        String message = switch (field) {
            case "email" -> "올바른 이메일 주소를 입력해 주세요.";
            case "nickname" -> "닉네임은 2~30자로 입력해 주세요.";
            case "password" -> "비밀번호 길이를 확인해 주세요. 가입 시 8자 이상, 최대 72바이트입니다.";
            case "slug" -> "게임 주소를 소문자, 숫자, 하이픈 조합으로 64자 이내로 입력해 주세요.";
            case "name" -> "게임 이름을 1~60자로 입력해 주세요.";
            default -> "입력값을 확인해 주세요 (" + field + ").";
        };
        return new ErrorResponse(message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse malformedRequest() {
        return new ErrorResponse("요청 데이터의 형식을 확인해 주세요.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorResponse conflict() {
        return new ErrorResponse("이미 등록되었거나 다른 작업으로 변경된 데이터입니다.");
    }
}

package com.travel.agent.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends BusinessException {

    public BadRequestException(String message) {
        super(400, message, HttpStatus.BAD_REQUEST);
    }
}

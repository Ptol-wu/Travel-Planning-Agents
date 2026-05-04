package com.travel.agent.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(404, message, HttpStatus.NOT_FOUND);
    }
}

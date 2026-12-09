package com.stdevsec.servicehub.identity;

import org.springframework.http.HttpStatus;

/** Error esperado. Su mensaje se muestra a la persona usuaria: no incluyas detalles internos. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

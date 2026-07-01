package com.ecommerce.SpringBootProject.Exceptions;

public class ApiException extends RuntimeException{
    private static final long serialVersionUID=1l;

    public ApiException() {
    }

    public ApiException(String message) {
        super(message);
    }


}

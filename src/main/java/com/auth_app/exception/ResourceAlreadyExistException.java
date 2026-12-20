package com.auth_app.exception;

public class ResourceAlreadyExistException extends RuntimeException{
    private String resourceName;
    public ResourceAlreadyExistException(String message, String resourceName) {
        super(String.format("%s already exists", resourceName));
        this.resourceName = resourceName;
    }
}

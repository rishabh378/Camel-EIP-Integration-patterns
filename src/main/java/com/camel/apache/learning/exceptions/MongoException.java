package com.camel.apache.learning.exceptions;

public class MongoException extends RuntimeException {

    public MongoException(String message) {
        super(message);
    }
}
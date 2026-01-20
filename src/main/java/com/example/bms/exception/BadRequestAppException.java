package com.example.bms.exception;

public class BadRequestAppException extends RuntimeException {
  public BadRequestAppException(String message) { super(message); }
}

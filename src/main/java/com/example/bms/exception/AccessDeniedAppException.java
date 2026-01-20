package com.example.bms.exception;

public class AccessDeniedAppException extends RuntimeException {
  public AccessDeniedAppException(String message) { super(message); }
}

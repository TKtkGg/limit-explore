package com.example.backend.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("ログインに失敗しました。");
    }
}

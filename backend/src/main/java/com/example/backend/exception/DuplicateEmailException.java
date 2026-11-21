package com.example.backend.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("登録に失敗しました。");
    }
}

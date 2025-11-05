package com.myproject.exception;

public class PlaybackNotFoundException extends RuntimeException {
    public PlaybackNotFoundException(String message) {
        super(message);
    }
}

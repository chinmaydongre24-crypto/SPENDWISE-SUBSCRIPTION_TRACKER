package com.spendwise.trial.exception;

public class FreeTrialNotFoundException extends RuntimeException {

    public FreeTrialNotFoundException() {
        super("Free trial was not found.");
    }
}

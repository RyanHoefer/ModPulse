package com.modpulse.modpulse.exception;


public class ModNotFoundException extends RuntimeException {
    public ModNotFoundException (String id){
        super("Mod not found with id:" + id);

    }
}


package com.exia.hcd.cq.exception;

public class ImageNotFoundException extends RuntimeException {
    public ImageNotFoundException(String uid) {
        super("Image non trouvée: " + uid);
    }
}

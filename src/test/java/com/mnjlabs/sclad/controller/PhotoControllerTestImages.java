package com.mnjlabs.sclad.controller;

/** Test images shared by controller and service tests. */
public final class PhotoControllerTestImages {

    private PhotoControllerTestImages() {
    }

    public static byte[] image(String format, int w, int h) throws Exception {
        return PhotoControllerTest.image(format, w, h);
    }
}

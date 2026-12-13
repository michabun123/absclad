package com.mnjlabs.sclad.service;

import com.mnjlabs.sclad.controller.PhotoControllerTestImages;
import com.mnjlabs.sclad.exception.BusinessValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhotoServiceTest {

    @Test
    void recognisesJpegAndPngByContentOnly() throws Exception {
        assertThat(PhotoService.sniff(PhotoControllerTestImages.image("jpg", 10, 10))).isEqualTo("image/jpeg");
        assertThat(PhotoService.sniff(PhotoControllerTestImages.image("png", 10, 10))).isEqualTo("image/png");
        assertThat(PhotoService.sniff("GIF89a....".getBytes())).isNull();
    }

    @Test
    void hugePhotoIsScaledDownToJpeg() throws Exception {
        PhotoService.Decoded d = PhotoService.decode(PhotoControllerTestImages.image("png", 4000, 1000));
        assertThat(d.width()).isEqualTo(PhotoService.MAX_SIDE);
        assertThat(d.height()).isEqualTo(640);
        assertThat(d.contentType()).isEqualTo("image/jpeg");
    }

    @Test
    void smallPhotoIsKeptAsIs() throws Exception {
        byte[] png = PhotoControllerTestImages.image("png", 300, 200);
        PhotoService.Decoded d = PhotoService.decode(png);
        assertThat(d.data()).isSameAs(png);
        assertThat(d.contentType()).isEqualTo("image/png");
    }

    @Test
    void emptyAndBrokenFilesAreRejected() {
        assertThatThrownBy(() -> PhotoService.decode(new byte[0]))
                .isInstanceOf(BusinessValidationException.class).extracting("code").isEqualTo("error.photo.empty");
        byte[] fakeJpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
        assertThatThrownBy(() -> PhotoService.decode(fakeJpeg))
                .isInstanceOf(BusinessValidationException.class).extracting("code").isEqualTo("error.photo.type");
    }
}

package com.mnjlabs.sclad.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mnjlabs.sclad.TestData;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Damage photos: upload, list, image, export (PDF + Word), locking after close. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "clerk1", roles = "CLERK")
class PhotoControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @Test
    void photoIsStoredListedServedAndExported() throws Exception {
        long id = createReport();
        byte[] jpeg = image("jpg", 800, 600);

        String saved = mvc.perform(multipart("/api/v1/tally-reports/{id}/photos", id)
                        .file(new MockMultipartFile("file", "damage.jpg", "image/jpeg", jpeg))
                        .param("lineNo", "2").param("caption", "קרטון קרוע").with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.width").value(800))
                .andExpect(jsonPath("$.lineNo").value(2))
                .andExpect(jsonPath("$.createdBy").value("clerk1"))
                .andReturn().getResponse().getContentAsString();
        long photoId = json.readTree(saved).get("id").asLong();

        mvc.perform(get("/api/v1/tally-reports/{id}/photos", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].caption").value("קרטון קרוע"));
        mvc.perform(get("/api/v1/tally-reports/{id}/photos/{p}/image", id, photoId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(jpeg));

        byte[] pdf = mvc.perform(get("/api/v1/tally-reports/{id}/export", id).param("format", "pdf").header("Accept-Language", "he"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdf, java.nio.charset.StandardCharsets.ISO_8859_1)).contains("/Subtype/Image");

        byte[] docx = mvc.perform(get("/api/v1/tally-reports/{id}/export", id).param("format", "docx"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            assertThat(doc.getAllPictures()).hasSize(1);
        }

        mvc.perform(delete("/api/v1/tally-reports/{id}/photos/{p}", id, photoId).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/tally-reports/{id}/photos", id)).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void nonImagesAreRejected() throws Exception {
        long id = createReport();
        mvc.perform(multipart("/api/v1/tally-reports/{id}/photos", id)
                        .file(new MockMultipartFile("file", "evil.jpg", "image/jpeg", "<html>not an image</html>".getBytes()))
                        .with(csrf()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("error.photo.type"));
    }

    @Test
    void closedReportPhotosAreLocked() throws Exception {
        long id = createReport();
        mvc.perform(post("/api/v1/tally-reports/{id}/close", id).with(csrf())).andExpect(status().isOk());
        mvc.perform(multipart("/api/v1/tally-reports/{id}/photos", id)
                        .file(new MockMultipartFile("file", "a.png", "image/png", image("png", 50, 50)))
                        .with(csrf()))
                .andExpect(status().isConflict());
    }

    private long createReport() throws Exception {
        String body = mvc.perform(post("/api/v1/tally-reports").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(TestData.validRequest())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    static byte[] image(String format, int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.ORANGE);
        g.fillRect(0, 0, w, h);
        g.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, format, out);
        return out.toByteArray();
    }
}

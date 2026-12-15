package com.mnjlabs.sclad.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mnjlabs.sclad.TestData;
import com.lowagie.text.pdf.PdfReader;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** PDF / Word export and e-mail through the REST API (full stack, H2). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "clerk1", roles = "CLERK")
class ReportExportControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private long id;

    @BeforeEach
    void createReport() throws Exception {
        String body = mvc.perform(post("/api/v1/tally-reports").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(TestData.validRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        id = json.readTree(body).get("id").asLong();
    }

    @Test
    void exportsPdfInHebrew() throws Exception {
        byte[] pdf = mvc.perform(get("/api/v1/tally-reports/{id}/export", id).param("format", "pdf")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "he"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"tally-MSKU1234567-" + id + ".pdf\""))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        assertThat(pdf.length).isGreaterThan(5_000);   // embedded font subset + tables
        PdfReader reader = new PdfReader(pdf);
        assertThat(reader.getNumberOfPages()).isEqualTo(1);             // the whole form on one sheet of paper
        assertThat(reader.getPageSizeWithRotation(1).getWidth()).isEqualTo(595f);      // A4 portrait
        assertThat(reader.getPageSizeWithRotation(1).getHeight()).isEqualTo(842f);
    }

    @Test
    void exportsEditableWordWithTranslatedLabels() throws Exception {
        byte[] docx = mvc.perform(get("/api/v1/tally-reports/{id}/export", id).param("format", "DOCX")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "ru"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .andReturn().getResponse().getContentAsByteArray();
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx));
             XWPFWordExtractor text = new XWPFWordExtractor(doc)) {
            assertThat(text.getText())
                    .contains("Тальманский отчёт", "MSKU1234567", "MSC AURORA", "ACME/1", "Итого", "32");
        }
    }

    @Test
    void hebrewWordIsRightToLeft() throws Exception {
        byte[] docx = mvc.perform(get("/api/v1/tally-reports/{id}/export", id).param("format", "docx")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "he"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            assertThat(doc.getTables()).isNotEmpty();
            var page = doc.getDocument().getBody().getSectPr().getPgSz();
            assertThat(page.getW()).hasToString("11906");                // A4 portrait
            assertThat(page.getH()).hasToString("16838");
            assertThat(doc.getTables().get(0).getCTTbl().getTblPr().isSetBidiVisual()).isTrue();
            assertThat(new XWPFWordExtractor(doc).getText()).contains("דוח טאלי", "קרטון קרוע");
        }
    }

    @Test
    void unknownFormatIs422() throws Exception {
        mvc.perform(get("/api/v1/tally-reports/{id}/export", id).param("format", "xls")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("error.export.format"));
    }

    @Test
    void emailWithoutSmtpIs503AndSettingsSayMailIsOff() throws Exception {
        mvc.perform(post("/api/v1/tally-reports/{id}/email", id).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"to\":[\"manager@example.com\"]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("error.mail.notConfigured"));
        mvc.perform(get("/api/v1/settings")).andExpect(jsonPath("$.mailEnabled").value(false));
    }

    @Test
    void emailRejectsBadAddresses() throws Exception {
        mvc.perform(post("/api/v1/tally-reports/{id}/email", id).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"to\":[\"not-an-address\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exportOfMissingReportIs404() throws Exception {
        mvc.perform(get("/api/v1/tally-reports/{id}/export", 999_999)).andExpect(status().isNotFound());
    }
}

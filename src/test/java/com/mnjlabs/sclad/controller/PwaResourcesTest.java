package com.mnjlabs.sclad.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Real Tomcat (MIME mappings only apply there, not in MockMvc). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PwaResourcesTest {

    @Autowired
    private TestRestTemplate http;

    @Test
    void manifestIsServedAsManifestJson() {
        ResponseEntity<String> res = http.getForEntity("/manifest.webmanifest", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getHeaders().getContentType().toString()).startsWith("application/manifest+json");
        assertThat(res.getBody()).contains("\"display\": \"fullscreen\"");
    }

    @Test
    void serviceWorkerIsNeverCached() {
        ResponseEntity<String> res = http.getForEntity("/sw.js", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getHeaders().getCacheControl()).isEqualTo("no-cache");
    }

    @Test
    void csrfCookieIsIssuedForTheSpa() {
        ResponseEntity<String> res = http.getForEntity("/api/auth/me", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(res.getHeaders().get("Set-Cookie")).anyMatch(c -> c.startsWith("XSRF-TOKEN="));
    }

    @Test
    void iconsExist() {
        assertThat(http.getForEntity("/icons/icon-512.png", byte[].class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(http.getForEntity("/icons/maskable-512.png", byte[].class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}

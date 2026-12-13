package com.mnjlabs.sclad.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The page, the script and the service worker must carry the same release number: the script reloads the app
 * when its page is from another release, and the service worker keeps one cache per release.
 */
class BuildVersionTest {

    @Test
    void pageScriptAndServiceWorkerAreTheSameRelease() throws IOException {
        String page = find("static/index.html", "<meta name=\"sclad-build\" content=\"(v\\d+)\">");
        String script = find("static/js/app.js", "const BUILD = '(v\\d+)';");
        String worker = find("static/sw.js", "const VERSION = '(v\\d+)';");

        assertThat(script).as("app.js BUILD").isEqualTo(page);
        assertThat(worker).as("sw.js VERSION").isEqualTo(page);
    }

    private static String find(String path, String regex) throws IOException {
        String text = new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        Matcher m = Pattern.compile(regex).matcher(text);
        assertThat(m.find()).as(regex + " in " + path).isTrue();
        return m.group(1);
    }
}

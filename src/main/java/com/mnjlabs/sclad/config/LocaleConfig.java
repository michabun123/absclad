package com.mnjlabs.sclad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Languages: Hebrew (default), English, Russian. The UI sends its chosen language in Accept-Language;
 * anything else falls back to Hebrew.
 */
@Configuration
public class LocaleConfig {

    public static final Locale HEBREW = Locale.forLanguageTag("he");
    public static final Locale RUSSIAN = Locale.forLanguageTag("ru");
    public static final List<Locale> SUPPORTED = List.of(HEBREW, Locale.ENGLISH, RUSSIAN);

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(SUPPORTED);
        resolver.setDefaultLocale(HEBREW);
        return resolver;
    }
}

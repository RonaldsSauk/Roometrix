package be.kdg.programming3.int3t15.configuration;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

/**
 * Web MVC Configuration
 * Configures static resource handling for CSS, JS, images, etc.
 * Configures i18n MessageSource for multiple translation files
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configure MessageSource to load multiple properties files for i18n
     *
     * NEW STRUCTURE: Language-specific folders
     * i18n/en/ - English (default)
     * i18n/nl/ - Dutch
     * i18n/fr/ - French
     * i18n/de/ - German
     *
     * Each folder contains 7 modular files:
     * 1. messages (common/global)
     * 2. messages_navigation (header, sidebar, navbar, footer)
     * 3. messages_public (index, about, contact, demo, faq, store, pricing)
     * 4. messages_auth (login, signup, password reset)
     * 5. messages_dashboard (real-time, alerts, forecasts)
     * 6. messages_user (settings, subscriptions, feedback)
     * 7. messages_legal (terms, privacy, cookies, refund, warranty)
     *
     * Spring Boot will automatically load the correct language files based on locale
     * Example: For locale 'nl', it loads from i18n/nl/messages.properties
     */
    /**
     * MessageSource bean using custom FolderBasedMessageSource
     * Automatically loads from language-specific folders (i18n/en/, i18n/nl/, etc.)
     * 
     * Supports 4 languages:
     * - en (English) - default
     * - nl (Dutch)
     * - fr (French)
     * - de (German)
     */
    @Bean
    public MessageSource messageSource() {
        return new FolderBasedMessageSource();
    }

    /**
     * LocaleResolver - Determines user's locale from session
     * Stores language preference in HTTP session
     */
    @Bean
    public org.springframework.web.servlet.LocaleResolver localeResolver() {
        org.springframework.web.servlet.i18n.SessionLocaleResolver resolver =
            new org.springframework.web.servlet.i18n.SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    /**
     * LocaleChangeInterceptor - Allows changing locale via URL parameter
     * Usage: /?lang=nl or /?lang=fr or /?lang=de
     * The selected language is stored in session
     */
    @Bean
    public org.springframework.web.servlet.i18n.LocaleChangeInterceptor localeChangeInterceptor() {
        org.springframework.web.servlet.i18n.LocaleChangeInterceptor interceptor =
            new org.springframework.web.servlet.i18n.LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    /**
     * Register LocaleChangeInterceptor
     */
    @Override
    public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // CSS files
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCachePeriod(0); // Disable cache during development

        // JavaScript files
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCachePeriod(0); // Disable cache during development

        // Images
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/")
                .setCachePeriod(0);

        // All other static resources
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(0);
    }
}


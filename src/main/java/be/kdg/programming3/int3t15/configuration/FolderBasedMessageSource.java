package be.kdg.programming3.int3t15.configuration;

import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.util.Locale;

/**
 * Custom MessageSource that loads properties files from language-specific folders
 * 
 * Folder structure:
 * i18n/
 *   ├── en/ (English)
 *   ├── nl/ (Dutch)
 *   ├── fr/ (French)
 *   └── de/ (German)
 * 
 * Each folder contains the same set of modular properties files:
 * - messages.properties
 * - messages_navigation.properties
 * - messages_public.properties
 * - messages_auth.properties
 * - messages_dashboard.properties
 * - messages_user.properties
 * - messages_legal.properties
 * 
 * @author Roometrix Team
 */
public class FolderBasedMessageSource implements MessageSource {
    
    private final ReloadableResourceBundleMessageSource englishSource;
    private final ReloadableResourceBundleMessageSource dutchSource;
    private final ReloadableResourceBundleMessageSource frenchSource;
    private final ReloadableResourceBundleMessageSource germanSource;
    
    private static final String[] MODULE_NAMES = {
        "messages",
        "messages_navigation",
        "messages_public",
        "messages_auth",
        "messages_dashboard",
        "messages_user",
        "messages_legal",
        "messages_admin"
    };
    
    public FolderBasedMessageSource() {
        this.englishSource = createMessageSource("en");
        this.dutchSource = createMessageSource("nl");
        this.frenchSource = createMessageSource("fr");
        this.germanSource = createMessageSource("de");
    }
    
    private ReloadableResourceBundleMessageSource createMessageSource(String language) {
        ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();
        
        String[] basenames = new String[MODULE_NAMES.length];
        for (int i = 0; i < MODULE_NAMES.length; i++) {
            basenames[i] = "classpath:i18n/" + language + "/" + MODULE_NAMES[i];
        }
        
        source.setBasenames(basenames);
        source.setDefaultEncoding("UTF-8");
        source.setCacheSeconds(3600);
        source.setFallbackToSystemLocale(false);
        
        return source;
    }
    
    private ReloadableResourceBundleMessageSource getSourceForLocale(Locale locale) {
        if (locale == null) {
            return englishSource;
        }
        
        String lang = locale.getLanguage().toLowerCase();
        switch (lang) {
            case "nl":
                return dutchSource;
            case "fr":
                return frenchSource;
            case "de":
                return germanSource;
            default:
                return englishSource;
        }
    }
    
    @Override
    public String getMessage(String code, Object[] args, String defaultMessage, Locale locale) {
        return getSourceForLocale(locale).getMessage(code, args, defaultMessage, locale);
    }
    
    @Override
    public String getMessage(String code, Object[] args, Locale locale) throws NoSuchMessageException {
        return getSourceForLocale(locale).getMessage(code, args, locale);
    }
    
    @Override
    public String getMessage(MessageSourceResolvable resolvable, Locale locale) throws NoSuchMessageException {
        return getSourceForLocale(locale).getMessage(resolvable, locale);
    }
}


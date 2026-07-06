/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.service;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 *
 * @author Developer
 */
public class LocaleService {

    private static final Logger LOG = LogManager.getLogger();
    private final String lang;

    public static class Message {

        final public static Message OK = new Message("api_ok");
        final public static Message TOKEN_EXPIRED = new Message("api_token_expired");
        final public static Message GENERIC_ERROR = new Message("api_generic_error");
        final public static Message BAD_REQUEST = new Message("api_bad_request");
        final public static Message UNAUTHORIZED = new Message("api_unauthorized");
        final public static Message USER_UNAUTHORIZED = new Message("api_user_unauthorized");
        final public static Message GSM_ACCESS_REQUIRED = new Message("api_gsm_access_required");
        final public static Message LOYALTY_ACCESS_REQUIRED = new Message("api_loyalty_access_required");
        final public static Message FACEBOOK_ACCESS_REQUIRED = new Message("api_facebook_access_required");
        final public static Message NOT_REGISTERED = new Message("api_not_registered_to_loyalty");
        final public static Message INVALID_RATEPLAN = new Message("api_invalid_rateplan");
        final public static Message INVALID_CUSTOMER = new Message("api_invalid_customer");
        final public static Message TOO_MANY_REQUEST = new Message("api_too_many_request");
        final public static Message PIN_REQUIRED = new Message("api_pin_required");
        //final public static Message INVALID_PIN = new Message("api_invalid_pin");
        final public static Message DEVICE_BLOCKED = new Message("api_device_blocked");
        final public static Message UNKNOWN_DEVICE = new Message("api_unknown_device");
        final public static Message INVALID_OTP = new Message("api_invalid_otp");
        final public static Message UPDATE_REQUIRED = new Message("api_update_required");
        final public static Message LOYALTY_ALREADY_REGISTERED = new Message("api_already_registered_to_loyalty");
        final public static Message BUNDLE_ALREADY_ACTIVATED = new Message("BUNDLE_ALREADY_ACTIVATED");
        final public static Message INVALID_QR = new Message("api_invalid_qr");
        final public static Message test = new Message("SR1098");

        public String value;
        public Object[] p;

        public Message(String value, Object... p) {
            this.value = value;
            this.p = p;
        }
    }

    private static Map<String, LocaleService> instances = new HashMap<>();

    private LocaleService(String language) throws MalformedURLException {
        this.lang = language;
        this.resourceBundle = getResourceBundle("cibMessages", Locale.forLanguageTag(language));
    }

    private static LocaleService getInstance(String language) {
        if (language == null) {
            LOG.warn("locale is null");
            return null;
        }
        if (!instances.containsKey(language)) {
            LocaleService service;
            try {
                service = new LocaleService(language);
            } catch (MalformedURLException ex) {
                return null;
            }
            instances.put(language, service);
        }
        return instances.get(language);
    }

    private ResourceBundle resourceBundle;

    private String getMessage(String key) {
        try {
            String val = resourceBundle.getString(key);
            try {
                return new String(val.getBytes("ISO-8859-1"), "UTF-8");
            } catch (UnsupportedEncodingException ex) {
                return val;
            }
        } catch (MissingResourceException ex) {
            LOG.warn("locale not found {}:{}", lang, key);
            return key;
        }
    }

    public static void clear() {
        instances.clear();
    }

    public static String getLanguage() {
        return getLanguage(null);
    }

    public static String getLanguage(String lang) {
        if (lang == null) {
            lang = (String) ThreadContext.get("lang");
            if (lang == null) {
                return "mn";
            }
        }
        if (lang.startsWith("en")) {
            return "en";
        } else {
            return "mn";
        }
    }

    public static String getMessage(Message key) {
        return getMessage(key, getLanguage());
    }

    public static String getMessage(Message key, String lang) {
        LocaleService ls = getInstance(getLanguage(lang));
        if (ls == null) {
            return key.value;
        }
        String m = ls.getMessage(key.value);
        if (m == null) {
            return key.value;
        }
        try {
            return String.format(m, key.p);
        } catch (Exception ex) {
            return m;
        }
    }

    private ResourceBundle getResourceBundle(String resource, Locale locale) throws MalformedURLException {
        File file = new File(System.getProperty("cib.config.path") + File.separatorChar + "locales");
        URL[] urls = {file.toURI().toURL()};
        ClassLoader loader = new URLClassLoader(urls);
        ResourceBundle rb = ResourceBundle.getBundle(resource, locale, loader);
        return rb;
    }
}

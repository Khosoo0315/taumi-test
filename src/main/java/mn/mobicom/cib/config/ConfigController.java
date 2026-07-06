package mn.mobicom.cib.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Singleton
@Startup
@Path("config")
public class ConfigController {

    private static final Logger logger = LogManager.getLogger();
    private Properties properties;

    public static ConfigController instance = new ConfigController();

    @PostConstruct
    public void setup() {
        this.reload();
    }

    @PreDestroy
    public void clear() {
        if (properties != null) {
            properties.clear();
        }
    }

    public static ConfigController getInstance() {
        return instance;
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String reload() {
        String appConfig = System.getProperty("cib.config.path") + "/config.properties";
        FileInputStream inputStream = null;
        try {
            inputStream = new FileInputStream(appConfig);
            InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            Properties p = new Properties();
            p.load(reader);
            this.properties = p;

        } catch (IOException ex) {
            logger.error("Config reload error", ex);
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException ex) {
                logger.error("Config reload, inputStream close error", ex);
            }
        }
        return appConfig;
    }

    public int getInteger(String name, int _default) {
        String result = properties.getProperty(name, Integer.toString(_default));
        return Integer.parseInt(result);
    }

    public Integer getInteger(String name) {
        Integer value = null;
        if (properties.getProperty(name) != null) {
            value = Integer.valueOf(String.valueOf(properties.get(name)));
        }
        return value;
    }

    public Double getDouble(String name) {
        Double value = null;
        if (properties.getProperty(name) != null) {
            value = Double.valueOf(String.valueOf(properties.get(name)));
        }
        return value;
    }

    public String getString(String name) {
        return properties.getProperty(name);
    }

    public String getString(String name, String defaultValue) {
        String value = defaultValue;
        try {
            if (properties.get(name) != null) {
                value = String.valueOf(properties.get(name));
            }
        } catch (Exception e) {
        }
        return value;
    }

    public boolean is(String name) {
        boolean value = false;
        try {
            String s = String.valueOf(properties.get(name));
            if (s != null) {
                s = s.toUpperCase();
                value = s.equals("YES") || s.equals("ON") || s.equals("TRUE");
            }
        } catch (Exception e) {
        }
        return value;
    }

    public Long getLong(String name) {
        Long value = null;
        try {
            if (properties.get(name) != null) {
                value = Long.valueOf(String.valueOf(properties.get(name)));
            }
        } catch (Exception e) {
        }
        return value;
    }

    public Long getLong(String name, Long defaultValue) {
        Long value = getLong(name);
        if (value == null) {
            value = defaultValue;
        }
        return value;
    }

    public void loadFile(String filename) throws IOException {
        FileInputStream inputStream = null;
        try {
            inputStream = new FileInputStream(filename);
            properties = new Properties();
            properties.load(inputStream);
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException ex) {
            }
        }
    }
}

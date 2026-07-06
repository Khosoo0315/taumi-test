package mn.mobicom.cib.db.clone;

import java.io.FileInputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class Config {

    static private Properties properties = null;

    static public boolean loadConfig(String configFileName) {
        boolean success = true;
        FileInputStream inputStream = null;

        try {
            inputStream = new FileInputStream(configFileName);
            properties = new Properties();
            properties.load(inputStream);
        } catch (Exception e) {
            e.printStackTrace();
            success = false;
        } finally {
            try {
                inputStream.close();
            } catch (Exception e) {
            }
        }

        return success;
    }

    static public Properties getProperties() {
        return properties;
    }

    static public boolean has(String name) {
        return properties.containsKey(name);
    }

    static public String getString(String name) {
        return getString(name, null);
    }

    static public String getString(String name, String defaultValue) {
        String value = defaultValue;
        try {
            if (properties.get(name) != null) {
                value = String.valueOf(properties.get(name));
            }
        } catch (Exception e) {
        }
        return value;
    }

    static public Integer getInt(String name) {
        Integer value = null;
        try {
            if (properties.get(name) != null) {
                value = Integer.valueOf(String.valueOf(properties.get(name)));
            }
        } catch (Exception e) {
        }
        return value;
    }

    static public Integer getInt(String name, Integer defaultValue) {
        Integer value = getInt(name);
        if (value == null) {
            value = defaultValue;
        }
        return value;
    }

    static public Long getLong(String name) {
        Long value = null;
        try {
            if (properties.get(name) != null) {
                value = Long.valueOf(String.valueOf(properties.get(name)));
            }
        } catch (Exception e) {
        }
        return value;
    }

    static public Long getLong(String name, Long defaultValue) {
        Long value = getLong(name);
        if (value == null) {
            value = defaultValue;
        }
        return value;
    }

    static public Byte getByte(String name) {
        Byte value = null;
        try {
            if (properties.get(name) != null) {
                value = Byte.valueOf(String.valueOf(properties.get(name)));
            }
        } catch (Exception e) {
        }
        return value;
    }

    static public Byte getByte(String name, Byte defaultValue) {
        Byte value = getByte(name);
        if (value == null) {
            value = defaultValue;
        }
        return value;
    }

    static public Float getFloat(String name) {
        Float value = null;
        try {
            if (properties.get(name) != null) {
                value = Float.valueOf(String.valueOf(properties.get(name)));
            }
        } catch (Exception e) {
        }
        return value;
    }

    static public Float getFloat(String name, Float defaultValue) {
        Float value = getFloat(name);
        if (value == null) {
            value = defaultValue;
        }
        return value;
    }

    static public boolean is(String name) {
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

    static public <E extends Enum> E getEnum(String name, Class<? extends Enum> clazz) {
        try {
            if (properties.get(name) != null) {
                return (E) E.valueOf(clazz, (String) properties.get(name));
            }
        } catch (Exception e) {
        }
        return null;
    }

    static public <E extends Enum> E getEnum(String name, E defaultValue, Class<? extends Enum> clazz) {
        try {
            if (properties.get(name) != null) {
                return (E) E.valueOf(clazz, (String) properties.get(name));
            }
        } catch (Exception e) {
        }
        return defaultValue;
    }

    static public Date getDate(String name, String defaultDate) {
        DateFormat[] df = {new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"),
            new SimpleDateFormat("yyyy-MM-dd HH:mm"),
            new SimpleDateFormat("yyyy-MM-dd HH"),
            new SimpleDateFormat("yyyy-MM-dd")};

        String date = String.valueOf(properties.get(name));

        for (DateFormat x : df) {
            try {
                return (x.parse(date));
            } catch (Exception e) {
            }
        }

        date = defaultDate;

        for (DateFormat x : df) {
            try {
                System.out.println(x.toString());
                return (x.parse(date));
            } catch (Exception e) {
            }
        }

        return null;
    }

    static public Properties getProperties(String... names) {
        Properties props = new Properties();
        Object value;
        for (String name : names) {
            if ((value = properties.get(name)) != null) {
                props.put(name, value);
            }
        }
        return props;
    }

}

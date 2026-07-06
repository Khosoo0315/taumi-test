/*
 *  Coding is fun! 
 */
package mn.mobicom.cib.helper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate5.Hibernate5Module;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Maagaa
 */
public class JsonObjectMapper extends ObjectMapper {

    private static final long serialVersionUID = 1L;

    static private final JsonObjectMapper instance = new JsonObjectMapper();

    public static JsonObjectMapper getInstance() {
        return instance;
    }

    public JsonObjectMapper() {
        this.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, true);
        // Oroltiin tohirgoo
        this.registerModule(new Hibernate5Module());
        this.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        this.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
    }

    public static void main(String args[]) throws IOException {
        TypeReference<HashMap<String, Object>> typeRef
                = new TypeReference<HashMap<String, Object>>() {
        };
        Map<String, Object> map = instance.readValue("{\"a\": 1, \"b\":\"c\", \"d\": {\"e\": 1.5}}", typeRef);

        System.out.println(map);
        System.out.println(map.get("a").getClass());
        System.out.println(map.get("b").getClass());
        System.out.println(map.get("d").getClass());
    }

    public static <T> T parse(String s, TypeReference<T> typeRef) {
        try {
            return instance.readValue(s, typeRef);
        } catch (Exception ex) {
            return null;
        }

    }

    public static <T> T parse(String s, Class<T> c) {
        TypeReference<T> typeRef
                = new TypeReference<T>() {
        };
        try {
            return instance.readValue(s, typeRef);
        } catch (Exception ex) {
            return null;
        }

    }

    public static String format(Object o) {
        try {
            return instance.writeValueAsString(o);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }
}

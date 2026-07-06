package mn.mobicom.cib.helper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.HttpsURLConnection;
import javax.xml.bind.DatatypeConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;
import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;

/**
 *
 * @author Developer
 */
public class Utils {

    private static final Logger LOGGER = LogManager.getLogger();

    public static final String EMAIL_REGEX = "^[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?$";
    public static final String EMAIL_REGEX_EMPTY_ALLOW = "(^$|^[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?$)";
    public static final String PHONE_REGEX = "^\\d{8}$";
    public static final String PHONE_OR_SHORTID_REGEX = "(^\\d{8}$|^[MD]\\d{4}$)";
    public static final String PHONE_REGEX_EMPTY_ALLOW = "(^$|^\\d{8}$)";
    public static final String UBEDN_USERID_REGEX = "^\\d{7}$";
    public static final String ASCII_REGEX = "^\\p{ASCII}*$";
    //public static final String URL_REGEX= "https?:\\/\\/(www\\.)?[-a-zA-Z0-9@:%._\\+~#=]{2,256}\\.[a-z]{2,6}\\b([-a-zA-Z0-9@:%_\\+.~#?&\\/\\/=]*)";
    public static final String URL_REGEX = "https?:\\/\\/(www\\.)?[-a-zA-Z0-9@:%._\\+~#=]{2,256}\\b([-a-zA-Z0-9@:%_\\+.~#?&\\/\\/=]*)";
    public static final String PHONE_MOBICOM_REGEX = "^(99|95|94|85)\\d{6}$";

    private static final String ALPHANUMERIC = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static Integer BCRYPT_LOG_ROUND = 12;

    public static String CIPHER_KEY = "xvjhyio6";

    public static String CIPHER_IV = "xvcuyu3g";

    private static final PolicyFactory POLICY = Sanitizers.FORMATTING.and(Sanitizers.LINKS)
            .and(Sanitizers.BLOCKS).and(Sanitizers.IMAGES)
            .and(Sanitizers.STYLES).and(Sanitizers.TABLES);

    /**
     * Reads from input stream and resets stream to original state. Method will
     * only read upto readLimit KB data
     *
     * @param inputStream input stream to read
     * @param readLimit maximum KBs to read
     * @return data read from stream
     * @throws java.io.IOException
     */
    public static String readStreamAndReset(InputStream inputStream, int readLimit) throws IOException {
        inputStream.mark(readLimit * 1024);
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        int read = 0;
        while (read < readLimit && (length = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, length);
            read++;
        }
        inputStream.reset();
        return result.toString(StandardCharsets.UTF_8.name());
    }

    public static <T extends Convertable<D>, D> D convert(T t, Map<String, Object> convertOptions) {
        if (t == null) {
            return null;
        }
        try {
            return t.convert(convertOptions);
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return null;
    }

    public static <T extends Convertable<D>, D> List<D> convertAll(List<T> ts, Map<String, Object> convertOptions) {
        if (ts == null) {
            return null;
        }
        try {
            List<D> ds = new ArrayList<>();
            for (T t : ts) {
                ds.add(Utils.convert(t, convertOptions));
            }
            return ds;
        } catch (Exception ex) {
            // ignore lazy init error
            if (!ex.getMessage().startsWith("failed to lazily initialize a collection of role")) {
                System.err.println(ex.getMessage());
            }
        }
        return null;
    }

    public static <T extends Convertable<D>, D> D convert(T t, String language) {
        Map<String, Object> convertOptions = new HashMap<>();
        convertOptions.put("language", language);
        return convert(t, convertOptions);
    }

    public static <T extends Convertable<D>, D> List<D> convertAll(List<T> ts, String language) {
        Map<String, Object> convertOptions = new HashMap<>();
        convertOptions.put("language", language);
        return convertAll(ts, convertOptions);
    }

    public static <T extends Copyable<T>> void copyTo(T from, T to) {
        if (from == null || to == null) {
            return;
        }
        try {
            from.copyTo(to);
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
    }

    public static String getQueryParam(String query, String paramName) {
        if (query == null || paramName == null) {
            return null;
        }

        String[] params = query.split("&");
        for (String param : params) {
            String[] pair = param.split("=", 2);
            if (pair.length == 2 && pair[0].equals(paramName)) {
                return pair[1];
            }
        }
        return null;
    }

    public static Date parseDate(String date) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (date != null) {
            return sdf.parse(date);
        }
        return null;
    }

    public static String randomString(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }

    public static String randomNumber(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(NUMBERS.charAt(RANDOM.nextInt(NUMBERS.length())));
        }
        return sb.toString();
    }

    public static void writeToFile(InputStream contentInputStream, Path fileLocation, String fileName) throws IOException {
        createDirectory(fileLocation);
        Path path = fileLocation.resolve(fileName);
        Files.copy(contentInputStream, path, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void transfer(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[1024];
        while (true) {
            int k = in.read(buf);
            if (k < 0) {
                break;
            }
            out.write(buf, 0, k);
        }
    }

    public static void createDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            Files.createDirectory(directory);
        }
    }

//    public static List<String> fileList(Path directory) throws IOException {
//        List<String> files = new ArrayList<>();
//        Files.list(directory)
//                .forEach(path -> {
//                    files.add(path.getFileName().toString());
//                });
//        return files;
//
//    }
    public static String bcrypt(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_LOG_ROUND));
    }

    public static boolean verifyBcrypt(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }

    public static String encrypt(String toEncrypt) throws Exception {
        return encrypt(toEncrypt, CIPHER_KEY, CIPHER_IV);
    }

    public static String encrypt(String toEncrypt, String key, String initVector) throws Exception {
        SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes(), "DES");
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        byte[] ivspec = initVector.getBytes();
        IvParameterSpec iv = new IvParameterSpec(ivspec);
        cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
        byte[] encrypted = cipher.doFinal(toEncrypt.getBytes());
        return DatatypeConverter.printBase64Binary(encrypted);
    }

    public static String decrypt(String toDecrypt) throws Exception {
        return decrypt(toDecrypt, CIPHER_KEY, CIPHER_IV);
    }

    public static String decrypt(String toDecrypt, String key, String initVector) throws Exception {
        SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes(), "DES");
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        byte[] ivspec = initVector.getBytes();
        IvParameterSpec iv = new IvParameterSpec(ivspec);
        cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
        byte[] decrypted = cipher.doFinal(DatatypeConverter.parseBase64Binary(toDecrypt));
        return new String(decrypted);
    }

    public static String hmacSha1(String message, String key) {
        return hmacDigest(message, key, "HmacSHA1");
    }

    public static String hmacDigest(String msg, String keyString, String algo) {
        String digest = null;
        try {
            SecretKeySpec key = new SecretKeySpec((keyString).getBytes("UTF-8"), algo);
            Mac mac = Mac.getInstance(algo);
            mac.init(key);

            byte[] bytes = mac.doFinal(msg.getBytes("ASCII"));

            StringBuilder hash = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                String hex = Integer.toHexString(0xFF & bytes[i]);
                if (hex.length() == 1) {
                    hash.append('0');
                }
                hash.append(hex);
            }
            digest = hash.toString();
        } catch (UnsupportedEncodingException | InvalidKeyException | NoSuchAlgorithmException e) {
        }
        return digest;
    }

    public static void readInputStream(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[4096];
        while (true) {
            int l = in.read(buf);
            if (l < 0) {
                break;
            }
            out.write(buf, 0, l);
        }
    }

//    public static String readFile(Path file) throws IOException {
//        StringBuilder contentBuilder = new StringBuilder();
//        try (Stream<String> stream = Files.lines(file, StandardCharsets.UTF_8)) {
//            stream.forEach(s -> contentBuilder.append(s).append("\n"));
//        }
//        return contentBuilder.toString();
//    }
    public static String sanitizeHtml(String unsafeHtml) {
        if (unsafeHtml == null) {
            return null;
        }
        return POLICY.sanitize(unsafeHtml);
    }

//    public static Map<String, String> sanitizeHtml(Map<String, String> unsafeHtmlMap) {
//        if (unsafeHtmlMap == null || unsafeHtmlMap.isEmpty()) {
//            return unsafeHtmlMap;
//        }
//
//        return unsafeHtmlMap.entrySet().stream()
//                .collect(Collectors.toMap(
//                        e -> e.getKey(),
//                        e -> POLICY.sanitize(e.getValue())
//                ));
//    }
    public static void downloadFile(String fileURL, Path fileLocation, String fileName) throws IOException {
        URL url = new URL(fileURL);
        HttpsURLConnection httpConn = null;

        try {
            httpConn = (HttpsURLConnection) url.openConnection();
            int responseCode = httpConn.getResponseCode();
            if (responseCode == HttpsURLConnection.HTTP_OK) {
                try (InputStream inputStream = httpConn.getInputStream()) {
                    writeToFile(inputStream, fileLocation, fileName);
                }
            } else {
                LOGGER.debug("responseCode: {}", responseCode);
                LOGGER.debug("responseMessage: {}", httpConn.getResponseMessage());
            }
        } finally {
            if (httpConn != null) {
                httpConn.disconnect();
            }
        }
    }

    public static void main(String[] args) throws Exception {

        System.out.println(verifyBcrypt("Password1", "$2a$06$.rCVZVOThsIa97pEDOxvGuRRgzG64bvtJ0938xuqzv18d3ZpQhstC"));

        // BCRYPT test
        String test_passwd = "Password1";
        String test_hash = "$2a$06$.rCVZVOThsIa97pEDOxvGuRRgzG64bvtJ0938xuqzv18d3ZpQhstC";

        System.out.println("Testing BCrypt Password hashing and verification");
        System.out.println("Test password: " + test_passwd);
        System.out.println("Test stored hash: " + test_hash);
        System.out.println("Hashing test password...");
        System.out.println();

        String computed_hash = bcrypt(test_passwd);
        System.out.println("Test computed hash: " + computed_hash);
        System.out.println();
        System.out.println("Verifying that hash and stored hash both match for the test password...");
        System.out.println();

        String compare_test = verifyBcrypt(test_passwd, test_hash)
                ? "Passwords Match" : "Passwords do not match";
        String compare_computed = verifyBcrypt(test_passwd, computed_hash)
                ? "Passwords Match" : "Passwords do not match";

        System.out.println("Verify against stored hash:   " + compare_test);
        System.out.println("Verify against computed hash: " + compare_computed);

    }
}

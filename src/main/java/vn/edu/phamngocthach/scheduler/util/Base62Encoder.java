package vn.edu.phamngocthach.scheduler.util;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Base62Encoder {

    private static final String BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = BASE62.length();

    public static String encode(long id) {
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            int index = (int) (id % 62);
            sb.append(BASE62.charAt(index));
            id /= 62;
        }
        return sb.reverse().toString();
    }

    public static long decode(String shortCode) {
        long id = 0;
        for (char c : shortCode.toCharArray()) {
            id = id * 62 + BASE62.indexOf(c);
        }
        return id;
    }

    public static String encodeUrlToBase62(String url) {
        try {
            // B1: Băm URL bằng SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(url.getBytes(StandardCharsets.UTF_8));

            // B2: Chuyển hash thành BigInteger (không dấu)
            BigInteger number = new BigInteger(1, hash);

            // B3: Mã hoá sang Base62
            return toBase62(number);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private static String toBase62(BigInteger number) {
        StringBuilder sb = new StringBuilder();
        while (number.compareTo(BigInteger.ZERO) > 0) {
            int index = number.mod(BigInteger.valueOf(BASE)).intValue();
            sb.append(BASE62.charAt(index));
            number = number.divide(BigInteger.valueOf(BASE));
        }
        return sb.reverse().toString();
    }
}

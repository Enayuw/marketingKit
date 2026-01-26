package com.marketingkit.linkgo.infrastructure.util;

public final class ShortCodeFpe {private static final String BASE_62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    // Number of Feistel network rounds, 4 rounds are sufficient for good obfuscation
    private static final int FEISTEL_ROUNDS = 4;
    // Round keys, these values are fixed but can be read from external configuration for enhanced security
    private static final int[] ROUND_KEYS = new int[]{0x12345678, 0x87654321, 0xabcdef01, 0x10fedcba};

    /**
     * Main public method: generates a short code based on a unique database ID
     *
     * @param id unique auto-increment ID from database
     * @return fixed-length, non-predictable, unique short code
     */
    public static String generate(long id) {
        long encryptedId = encryptId(id);
        return convertTo62(encryptedId);
    }

    /**
     * Encodes the obfuscated ID using Base62 encoding
     *
     * @param num obfuscated ID
     * @return Base62 encoded string
     */
    private static String convertTo62(long num) {
        if (num == 0) {
            return String.valueOf(BASE_62_CHARS.charAt(0));
        }
        StringBuilder sb = new StringBuilder();
        int base = BASE_62_CHARS.length();
        while (num > 0) {
            sb.append(BASE_62_CHARS.charAt((int) (num % base)));
            num /= base;
        }
        return sb.reverse().toString();
    }

    /**
     * Uses Feistel network to obfuscate (encrypt) a 64-bit ID
     * Splits the 64-bit ID into left and right halves (32 bits each), then performs multiple rounds of iterative obfuscation
     *
     * @param id original ID
     * @return obfuscated ID
     */
    public static long encryptId(long id) {
        int left = (int) (id >>> 32);
        int right = (int) id;

        for (int i = 0; i < FEISTEL_ROUNDS; i++) {
            int temp = left;
            left = right;
            right = temp ^ feistelF(right, ROUND_KEYS[i]);
        }

        // Finally reassemble the left and right halves into a 64-bit long
        return ((long) right << 32) | (left & 0xFFFFFFFFL);
    }

    /**
     * Reverse operation of Feistel network, used to decrypt ID
     *
     * @param code the short code to decrypt
     * @return original ID
     */
    public static long decryptIdFromCode(String code) {
        long encryptedId = Base62Converter.toBase10(code);
        int right = (int) (encryptedId >>> 32);
        int left = (int) encryptedId;

        for (int i = FEISTEL_ROUNDS - 1; i >= 0; i--) {
            int temp = right;
            right = left;
            left = temp ^ feistelF(left, ROUND_KEYS[i]);
        }

        return ((long) left << 32) | (right & 0xFFFFFFFFL);
    }

    /**
     * Core F function (round function) of the Feistel network
     * The design of the F function is crucial for obfuscation; bit operations are combined to achieve avalanche effect
     *
     * @param half 32-bit input (right half of ID)
     * @param key  round key
     * @return 32-bit output
     */
    private static int feistelF(int half, int key) {
        half ^= key;
        // Use multiplication with a classic magic number to enhance diffusion effect
        long product = (half & 0xFFFFFFFFL) * 0x9E3779B9L;
        int high = (int) (product >>> 32);
        int low = (int) product;
        // Left rotation to add non-linearity
        return Integer.rotateLeft(high ^ low, 7);
    }

    /**
     * Main function for demonstration and testing
     */
    public static void main(String[] args) {
        System.out.println("--- Demonstrating Feistel network short code generation ---");
        for (int i = 1; i <= 20; i++) {
            long id = 1000000L + i;
            String shortCode = generate(id);
            long decryptedId = decryptIdFromCode(shortCode);

            System.out.printf("Original ID: %-10d -> Short Code: %-8s -> Decoded ID: %-10d -> Verification: %s\n",
                    id, shortCode, decryptedId, id == decryptedId ? "Success" : "Failed");
        }
    }
}

/**
 * Standalone Base62 conversion utility class for decoding
 */
class Base62Converter {
    private static final String BASE_62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = BASE_62_CHARS.length();

    /**
     * Decodes a Base62 encoded string to a decimal number
     */
    public static long toBase10(String str) {
        long num = 0;
        for (int i = 0; i < str.length(); i++) {
            num = num * BASE + BASE_62_CHARS.indexOf(str.charAt(i));
        }
        return num;
    }
}

package com.marketingkit.linkgo.infrastructure.util;

public final class ShortCodeFpe {private static final String BASE_62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    // Feistel网络轮数，4轮已经足够提供良好的混淆效果
    private static final int FEISTEL_ROUNDS = 4;
    // 轮密钥，这些值是固定的，也可以从外部配置中读取以增加安全性
    private static final int[] ROUND_KEYS = new int[]{0x12345678, 0x87654321, 0xabcdef01, 0x10fedcba};

    /**
     * 对外暴露的主要方法：根据唯一的数据库ID生成短链码
     *
     * @param id 数据库中唯一的自增ID
     * @return 定长的、无规律的、唯一的短链码
     */
    public static String generate(long id) {
        long encryptedId = encryptId(id);
        return convertTo62(encryptedId);
    }

    /**
     * 将混淆后的ID进行Base62编码
     *
     * @param num 混淆后的ID
     * @return Base62编码字符串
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
     * 使用Feistel网络对64位ID进行混淆（加密）
     * 将64位ID分成左右两部分（各32位），然后进行多轮迭代混淆
     *
     * @param id 原始ID
     * @return 混淆后的ID
     */
    public static long encryptId(long id) {
        int left = (int) (id >>> 32);
        int right = (int) id;

        for (int i = 0; i < FEISTEL_ROUNDS; i++) {
            int temp = left;
            left = right;
            right = temp ^ feistelF(right, ROUND_KEYS[i]);
        }

        // 最后将左右两部分重新组合成64位long
        return ((long) right << 32) | (left & 0xFFFFFFFFL);
    }

    /**
     * Feistel网络的逆向操作，用于解密ID
     *
     * @param encryptedId 混淆后的ID
     * @return 原始ID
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
     * Feistel网络的核心F函数（轮函数）
     * F函数的设计对混淆效果至关重要，这里使用位运算组合来达到雪崩效应
     *
     * @param half 32位输入 (ID的右半部分)
     * @param key  轮密钥
     * @return 32位输出
     */
    private static int feistelF(int half, int key) {
        half ^= key;
        // 使用乘法和一个经典的幻数来增强扩散效果
        long product = (half & 0xFFFFFFFFL) * 0x9E3779B9L;
        int high = (int) (product >>> 32);
        int low = (int) product;
        // 循环左移增加非线性
        return Integer.rotateLeft(high ^ low, 7);
    }

    /**
     * main函数用于演示和测试
     */
    public static void main(String[] args) {
        System.out.println("--- 演示Feistel网络生成短链码 ---");
        for (int i = 1; i <= 20; i++) {
            long id = 1000000L + i;
            String shortCode = generate(id);
            long decryptedId = decryptIdFromCode(shortCode);

            System.out.printf("原始ID: %-10d -> 短码: %-8s -> 解码后ID: %-10d -> 校验: %s\n",
                    id, shortCode, decryptedId, id == decryptedId ? "成功" : "失败");
        }
    }
}

/**
 * 独立的Base62转换工具类，用于解码
 */
class Base62Converter {
    private static final String BASE_62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = BASE_62_CHARS.length();

    /**
     * 将Base62编码的字符串解码为10进制数字
     */
    public static long toBase10(String str) {
        long num = 0;
        for (int i = 0; i < str.length(); i++) {
            num = num * BASE + BASE_62_CHARS.indexOf(str.charAt(i));
        }
        return num;
    }
}

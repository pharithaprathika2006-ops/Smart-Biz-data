package com.smartbiz.util;

import java.security.SecureRandom;

public final class CodeGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodeGenerator() {}

    public static String generate(String prefix) {
        int num = 10000 + RANDOM.nextInt(90000);
        return prefix + "-" + num;
    }
}

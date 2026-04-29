package com.banking.util;

import org.springframework.stereotype.Component;
import java.util.Random;

@Component
public class AccountNumberGenerator {
    public String generate() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("ACC");
        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}

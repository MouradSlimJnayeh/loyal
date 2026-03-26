package com.kata.loyalty.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class VoucherCodeGenerator {
  private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
  private final SecureRandom rnd = new SecureRandom();

  public String generate(int len) {
    var buf = new char[len];
    for (int i = 0; i < len; i++) {
      buf[i] = ALPHABET[rnd.nextInt(ALPHABET.length)];
    }
    return new String(buf);
  }
}


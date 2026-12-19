package com.elysha.petcare.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ValidatorsTest {
    @Test public void nameRequired() {
        assertEquals(Validators.EMPTY, Validators.name(null));
        assertEquals(Validators.EMPTY, Validators.name("   "));
        assertEquals(Validators.OK, Validators.name("Milo"));
    }

    @Test public void emailFormats() {
        assertEquals(Validators.EMPTY, Validators.email(""));
        assertEquals(Validators.INVALID, Validators.email("not-an-email"));
        assertEquals(Validators.INVALID, Validators.email("a@b"));
        assertEquals(Validators.INVALID, Validators.email("a b@example.com"));
        assertEquals(Validators.OK, Validators.email("elysha@example.com"));
        assertEquals(Validators.OK, Validators.email("  elysha+pets@mail.example.co.uk  "));
    }

    @Test public void newPasswordRules() {
        assertEquals(Validators.EMPTY, Validators.newPassword(""));
        assertEquals(Validators.TOO_SHORT, Validators.newPassword("abc1"));
        assertEquals(Validators.WEAK, Validators.newPassword("abcdefgh"));
        assertEquals(Validators.WEAK, Validators.newPassword("12345678"));
        assertEquals(Validators.OK, Validators.newPassword("abcdefg1"));
    }

    @Test public void loginPasswordOnlyNeedsToBePresent() {
        assertEquals(Validators.EMPTY, Validators.loginPassword(""));
        assertEquals(Validators.OK, Validators.loginPassword("x"));
    }

    @Test public void confirmPassword() {
        assertEquals(Validators.EMPTY, Validators.confirmPassword("abcdefg1", ""));
        assertEquals(Validators.MISMATCH, Validators.confirmPassword("abcdefg1", "abcdefg2"));
        assertEquals(Validators.OK, Validators.confirmPassword("abcdefg1", "abcdefg1"));
    }

    @Test public void phoneNumbers() {
        assertEquals(Validators.EMPTY, Validators.phone(" "));
        assertEquals(Validators.INVALID, Validators.phone("12ab34"));
        assertEquals(Validators.INVALID, Validators.phone("123"));
        assertEquals(Validators.OK, Validators.phone("+66 81 234 5678"));
        assertEquals(Validators.OK, Validators.phone("(081) 234-5678"));
        assertEquals("+66812345678", Validators.normalisePhone("+66 81 234 5678"));
    }

    @Test public void weight() {
        assertEquals(Validators.OK, Validators.weight(""));
        assertEquals(Validators.OK, Validators.weight("4.5"));
        assertEquals(Validators.OK, Validators.weight("4,5"));
        assertEquals(Validators.OUT_OF_RANGE, Validators.weight("0"));
        assertEquals(Validators.OUT_OF_RANGE, Validators.weight("-2"));
        assertEquals(Validators.OUT_OF_RANGE, Validators.weight("501"));
        assertEquals(Validators.INVALID, Validators.weight("heavy"));
        assertNull(Validators.parseWeight(""));
        assertEquals(4.5, Validators.parseWeight("4,5"), 0.0001);
    }
}

package com.donatboardai;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FormatUtilsTest {

    @Test
    public void parsesRublesIntoKopecks() {
        assertEquals(25000L, FormatUtils.parseRublesToKopecks("250"));
        assertEquals(25050L, FormatUtils.parseRublesToKopecks("250,50"));
        assertEquals(1L, FormatUtils.parseRublesToKopecks("0.01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsZeroAmount() {
        FormatUtils.parseRublesToKopecks("0");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMoreThanTwoDecimals() {
        FormatUtils.parseRublesToKopecks("1.999");
    }

    @Test
    public void formatsKopecksAsRubles() {
        assertEquals("250.50 ₽", FormatUtils.formatRubles(25050L));
        assertEquals("0.00 ₽", FormatUtils.formatRubles(0L));
    }
}

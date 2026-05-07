package com.stringprocessor;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringProcessorFunctionTest {

    private final String TEST_INPUT = "The quick brown fox jumped over the lazy dog";

    @Test
    public void testCharacterCount() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals(44, sa.characterCount);
    }

    @Test
    public void testWordCount() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals(9, sa.wordCount);
    }

    @Test
    public void testStringReversed() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("god yzal eht revo depmuj xof nworb kciuq ehT", sa.stringReversed);
    }

    @Test
    public void testWordsReversed() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("dog lazy the over jumped fox brown quick The", sa.wordsReversed);
    }

    @Test
    public void testUppercase() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals(TEST_INPUT.toUpperCase(), sa.uppercase);
    }

    @Test
    public void testLowercase() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals(TEST_INPUT.toLowerCase(), sa.lowercase);
    }

    @Test
    public void testCrazyCase() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("tHe QuIcK bRoWn FoX jUmPeD oVeR tHe LaZy DoG", sa.crazyCase);
    }
    @Test
    public void testCamelCase() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("theQuickBrownFoxJumpedOverTheLazyDog", sa.camelCase);
    }

    @Test
    public void testKebabCase() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("the-quick-brown-fox-jumped-over-the-lazy-dog", sa.kebabCase);
    }

    @Test
    public void testSnakeCase() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("the_quick_brown_fox_jumped_over_the_lazy_dog", sa.snakeCase);
    }

    @Test
    public void testVowelsRemoved() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals("Th qck brwn fx jmpd vr th lzy dg", sa.vowelsRemoved);
    }

    @Test
    public void testCharOccurrences() {
        StringProcessorFunction.StringAnalysis sa = new StringProcessorFunction().processString(TEST_INPUT);
        assertEquals((Integer) 4, sa.charOccurrences.get("e"));
        assertEquals((Integer) 8, sa.charOccurrences.get(" "));
        assertEquals((Integer) 1, sa.charOccurrences.get("T"));
    }
}
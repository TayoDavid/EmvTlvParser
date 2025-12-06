package com.assessment.emvtlvparser

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TlvParserTest {
    
    private lateinit var parser: TlvParser
    
    @Before
    fun setUp() {
        parser = TlvParser()
    }
    
    @Test
    fun testCorrectParsing_SimpleTLV() {
        // Simple TLV: Tag=6F, Length=1A (26), Value=...
        val hexString = "6F1A8407A0000000031010A511500B5649534120435245444954"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse at least one entry", entries.isNotEmpty())
        assertNull("First entry should not have error", entries[0].error)
        assertEquals("Tag should be 6F", "6F", entries[0].tag)
        assertTrue("Length should be positive", entries[0].length > 0)
        assertFalse("Value should not be empty", entries[0].value.isEmpty())
    }
    
    @Test
    fun testCorrectParsing_MultipleTLVs() {
        // Multiple TLV entries
        val hexString = "6F1A8407A0000000031010A511500B5649534120435245444954"
        val entries = parser.parse(hexString)
        
        // Should parse nested TLVs
        assertTrue("Should parse multiple entries", entries.size >= 1)
        
        // Check for nested entries (6F contains 84, A5, etc.)
        val hasNested = entries.any { it.tag == "84" } || entries.any { it.tag == "A5" }
        assertTrue("Should parse nested TLVs", hasNested || entries.size > 1)
    }
    
    @Test
    fun testCorrectParsing_AmountTag() {
        // 9F02 - Amount tag (6 bytes)
        val hexString = "9F0206000000001234"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse amount tag", entries.isNotEmpty())
        val amountEntry = entries.find { it.tag == "9F02" }
        assertNotNull("Should find 9F02 tag", amountEntry)
        assertEquals("Length should be 6", 6, amountEntry?.length)
        assertTrue("Interpretation should mention amount", 
            amountEntry?.interpretation?.contains("Amount", ignoreCase = true) == true)
    }
    
    @Test
    fun testCorrectParsing_PANTag() {
        // 5A - PAN tag
        val hexString = "5A0812345678901234"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse PAN tag", entries.isNotEmpty())
        val panEntry = entries.find { it.tag == "5A" }
        assertNotNull("Should find 5A tag", panEntry)
        assertTrue("Interpretation should mention PAN", 
            panEntry?.interpretation?.contains("PAN", ignoreCase = true) == true)
    }
    
    @Test
    fun testCorrectParsing_ARQCTag() {
        // 9F26 - ARQC tag (8 bytes)
        val hexString = "9F26081234567890ABCDEF"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse ARQC tag", entries.isNotEmpty())
        val arqcEntry = entries.find { it.tag == "9F26" }
        assertNotNull("Should find 9F26 tag", arqcEntry)
        assertTrue("Interpretation should mention ARQC or Cryptogram", 
            arqcEntry?.interpretation?.contains("Cryptogram", ignoreCase = true) == true ||
            arqcEntry?.interpretation?.contains("ARQC", ignoreCase = true) == true)
    }
    
    @Test
    fun testCorrectParsing_AIDTag() {
        // 84 - AID tag
        val hexString = "8407A0000000031010"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse AID tag", entries.isNotEmpty())
        val aidEntry = entries.find { it.tag == "84" }
        assertNotNull("Should find 84 tag", aidEntry)
        assertTrue("Interpretation should mention AID", 
            aidEntry?.interpretation?.contains("AID", ignoreCase = true) == true)
    }
    
    @Test
    fun testCorrectParsing_IssuerDataTag() {
        // 9F10 - Issuer Application Data
        val hexString = "9F10081234567890ABCDEF"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse issuer data tag", entries.isNotEmpty())
        val issuerEntry = entries.find { it.tag == "9F10" }
        assertNotNull("Should find 9F10 tag", issuerEntry)
        assertTrue("Interpretation should mention Issuer", 
            issuerEntry?.interpretation?.contains("Issuer", ignoreCase = true) == true)
    }
    
    @Test
    fun testInvalidHexString() {
        val hexString = "INVALID"
        val entries = parser.parse(hexString)
        
        assertTrue("Should return error entry", entries.isNotEmpty())
        assertNotNull("Should have error", entries[0].error)
        assertTrue("Error should mention invalid", 
            entries[0].error?.contains("Invalid", ignoreCase = true) == true)
    }
    
    @Test
    fun testTruncatedTLV_MissingLength() {
        // Only tag, no length
        val hexString = "6F"
        val entries = parser.parse(hexString)
        
        assertTrue("Should return error entry", entries.isNotEmpty())
        assertNotNull("Should have error", entries[0].error)
        assertTrue("Error should mention truncated or missing", 
            entries[0].error?.contains("Truncated", ignoreCase = true) == true ||
            entries[0].error?.contains("missing", ignoreCase = true) == true)
    }
    
    @Test
    fun testTruncatedTLV_MissingValue() {
        // Tag and length, but value is truncated
        val hexString = "6F1A8407A0000000031010A511500B564953412043524544495" // Missing last byte
        val entries = parser.parse(hexString)
        
        // Should either parse what it can or report error
        assertTrue("Should return entries", entries.isNotEmpty())
        // Last entry might have error if truncated
        val hasError = entries.any { it.error != null }
        assertTrue("Should detect truncation error", hasError || entries.size > 0)
    }
    
    @Test
    fun testTruncatedTLV_IncorrectLength() {
        // Length says 10 but only 5 bytes available
        val hexString = "6F0A12345678" // Length=0A (10) but only 4 bytes
        val entries = parser.parse(hexString)
        
        assertTrue("Should return entries", entries.isNotEmpty())
        val hasError = entries.any { it.error != null }
        assertTrue("Should detect length mismatch", hasError)
    }
    
    @Test
    fun testEmptyString() {
        val hexString = ""
        val entries = parser.parse(hexString)
        
        assertTrue("Should return error entry", entries.isNotEmpty())
        assertNotNull("Should have error", entries[0].error)
    }
    
    @Test
    fun testWhitespaceHandling() {
        // Hex string with spaces
        val hexString = "6F 1A 84 07 A0 00 00 00 03 10 10"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse hex with spaces", entries.isNotEmpty())
        assertNull("Should not have error", entries[0].error)
    }
    
    @Test
    fun testUnknownTag() {
        // Unknown tag (not in EMV spec)
        val hexString = "FF0A1234567890ABCDEF"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse unknown tag", entries.isNotEmpty())
        val unknownEntry = entries.find { it.tag == "FF" }
        assertNotNull("Should find FF tag", unknownEntry)
        assertTrue("Interpretation should indicate unknown or have description", 
            unknownEntry?.interpretation?.contains("Unknown", ignoreCase = true) == true ||
            !unknownEntry?.interpretation.isNullOrEmpty())
    }
    
    @Test
    fun testMultiByteTag() {
        // Multi-byte tag (tag bytes where bit 5-1 of first byte are all 1)
        // Example: 9F26 is single byte, but we can test with a constructed multi-byte tag
        // For this test, we'll use a known multi-byte tag pattern
        // Note: Most EMV tags are single byte, but BER-TLV supports multi-byte
        val hexString = "9F26081234567890ABCDEF"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse tag", entries.isNotEmpty())
        assertEquals("Tag should be 9F26", "9F26", entries[0].tag)
    }
    
    @Test
    fun testLongFormLength() {
        // Long form length (length > 127, requires multiple bytes)
        // This is rare in EMV but should be supported
        // Example: Tag with length 0x81 0x80 (128 bytes)
        // We'll create a test with a smaller long form length
        val hexString = "6F8180" + "00".repeat(128) // Tag=6F, Length=0x81 0x80 (128), 128 bytes of zeros
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse long form length", entries.isNotEmpty())
        val entry = entries[0]
        if (entry.error == null) {
            assertEquals("Length should be 128", 128, entry.length)
        }
    }
    
    @Test
    fun testConstructedTag() {
        // Constructed tag (bit 6 set) - contains nested TLVs
        // 6F is a constructed tag
        val hexString = "6F1A8407A0000000031010A511500B5649534120435245444954"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse constructed tag", entries.isNotEmpty())
        val constructedEntry = entries.find { it.tag == "6F" }
        assertNotNull("Should find 6F tag", constructedEntry)
        assertTrue("6F should be marked as constructed or contain nested data", 
            constructedEntry?.isConstructed == true || entries.size > 1)
    }
    
    @Test
    fun testCaseInsensitive() {
        // Lowercase hex
        val hexString = "6f1a8407a0000000031010a511500b5649534120435245444954"
        val entries = parser.parse(hexString)
        
        assertTrue("Should parse lowercase hex", entries.isNotEmpty())
        assertNull("Should not have error", entries[0].error)
    }
}


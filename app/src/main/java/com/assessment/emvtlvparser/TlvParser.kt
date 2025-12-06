package com.assessment.emvtlvparser

class TlvParser {

    fun parse(hexString: String): List<TlvEntry> {
        val entries = mutableListOf<TlvEntry>()
        val cleanHex = hexString.replace("\\s".toRegex(), "").uppercase()
        
        if (cleanHex.isEmpty() || !cleanHex.matches(Regex("[0-9A-F]+"))) {
            entries.add(TlvEntry("", 0, "", "Invalid hex string", error = "Invalid hex string format"))
            return entries
        }
        
        try {
            val bytes = hexStringToByteArray(cleanHex)
            parseRecursive(bytes, 0, bytes.size, entries)
        } catch (e: Exception) {
            entries.add(TlvEntry("", 0, "", "Parse error: ${e.message}", error = e.message))
        }
        
        return entries
    }

    private fun parseRecursive(bytes: ByteArray, startOffset: Int, endOffset: Int, entries: MutableList<TlvEntry>) {
        var offset = startOffset
        
        while (offset < endOffset) {
            val result = parseTlvEntry(bytes, offset, endOffset)
            if (result.error != null) {
                entries.add(result)
                break
            }
            
            entries.add(result)
            
            // If constructed tag, recursively parse nested TLVs
            if (result.isConstructed && result.length > 0) {
                val tagLength = getTagLength(bytes, offset)
                val lengthFieldSize = getLengthFieldSize(bytes, offset + tagLength)
                val valueStart = offset + tagLength + lengthFieldSize
                val valueEnd = valueStart + result.length
                
                if (valueEnd <= bytes.size) {
                    parseRecursive(bytes, valueStart, valueEnd, entries)
                }
            }
            
            // Move to next TLV
            val tagLength = getTagLength(bytes, offset)
            val lengthFieldSize = getLengthFieldSize(bytes, offset + tagLength)
            val length = parseLength(bytes, offset + tagLength).first
            offset += tagLength + lengthFieldSize + length
        }
    }

    private fun parseTlvEntry(bytes: ByteArray, offset: Int, maxOffset: Int = bytes.size): TlvEntry {
        if (offset >= maxOffset) {
            return TlvEntry("", 0, "", "Unexpected end of data", error = "Truncated TLV data")
        }
        
        // Parse tag
        val tagResult = parseTag(bytes, offset)
        val tagBytes = tagResult.first
        val tagOffset = tagResult.second
        val tagHex = bytesToHex(tagBytes)
        val isConstructed = isConstructedTag(tagBytes)
        
        if (tagOffset + offset >= maxOffset) {
            return TlvEntry(tagHex, 0, "", "Tag parsed but no length field", error = "Truncated TLV: missing length")
        }
        
        // Parse length
        val lengthResult = parseLength(bytes, offset + tagOffset)
        val length = lengthResult.first
        val lengthFieldSize = lengthResult.second
        
        
        if (length < 0) {
            return TlvEntry(tagHex, 0, "", "Invalid length field", error = "Invalid length: $length")
        }
        
        val valueOffset = offset + tagOffset + lengthFieldSize
        
        if (valueOffset + length > maxOffset) {
            return TlvEntry(tagHex, length, "", "Length exceeds available data", error = "Truncated value: expected $length bytes, got ${maxOffset - valueOffset}")
        }
        
        // Extract value
        val valueBytes = bytes.sliceArray(valueOffset until (valueOffset + length))
        val valueHex = bytesToHex(valueBytes)
        
        // Get interpretation
        val interpretation = EmvTagInterpreter.interpret(tagHex, valueHex, isConstructed)
        
        return TlvEntry(tagHex, length, valueHex, interpretation, isConstructed)
    }

    private fun parseTag(bytes: ByteArray, offset: Int): Pair<ByteArray, Int> {
        if (offset >= bytes.size) {
            throw IllegalArgumentException("Not enough data for tag")
        }
        
        val firstByte = bytes[offset].toInt() and 0xFF
        
        // Check if multi-byte tag (bits 5-1 are all 1)
        if ((firstByte and 0x1F) == 0x1F) {
            // Multi-byte tag
            var tagSize = 1
            var currentOffset = offset + 1
            
            while (currentOffset < bytes.size) {
                val byte = bytes[currentOffset].toInt() and 0xFF
                tagSize++
                
                // Check if last byte (bit 8 is 0)
                if ((byte and 0x80) == 0) {
                    break
                }
                currentOffset++
            }
            
            if (currentOffset >= bytes.size) {
                throw IllegalArgumentException("Truncated multi-byte tag")
            }
            
            return Pair(bytes.sliceArray(offset until (offset + tagSize)), tagSize)
        } else {
            // Single-byte tag
            return Pair(byteArrayOf(bytes[offset]), 1)
        }
    }

    private fun isConstructedTag(tagBytes: ByteArray): Boolean {
        if (tagBytes.isEmpty()) return false
        val firstByte = tagBytes[0].toInt() and 0xFF
        return (firstByte and 0x20) != 0
    }

    private fun getTagLength(bytes: ByteArray, offset: Int): Int {
        return try {
            parseTag(bytes, offset).second
        } catch (_: Exception) {
            1
        }
    }

    private fun parseLength(bytes: ByteArray, offset: Int): Pair<Int, Int> {
        if (offset >= bytes.size) {
            throw IllegalArgumentException("Not enough data for length")
        }
        
        val firstByte = bytes[offset].toInt() and 0xFF

        // Short form: bit 8 is 0, length is in bits 7-1
        if ((firstByte and 0x80) == 0) {
            return Pair(firstByte, 1)
        }
        
        // Long form: bit 8 is 1, bits 7-1 indicate number of following bytes
        val lengthOfLength = firstByte and 0x7F
        
        if (lengthOfLength == 0) {
            throw IllegalArgumentException("Invalid length: indefinite form not supported")
        }
        
        if (lengthOfLength > 4) {
            throw IllegalArgumentException("Invalid length: length field too large ($lengthOfLength bytes)")
        }
        
        if (offset + 1 + lengthOfLength > bytes.size) {
            throw IllegalArgumentException("Truncated length field")
        }
        
        var length = 0
        for (i in 1..lengthOfLength) {
            length = (length shl 8) or (bytes[offset + i].toInt() and 0xFF)
        }
        
        return Pair(length, 1 + lengthOfLength)
    }

    private fun getLengthFieldSize(bytes: ByteArray, offset: Int): Int {
        return try {
            parseLength(bytes, offset).second
        } catch (_: Exception) {
            1
        }
    }

    private fun hexStringToByteArray(hex: String): ByteArray {
        val cleanHex = hex.replace("\\s".toRegex(), "")
        require(cleanHex.length % 2 == 0) { "Hex string must have even length" }
        
        return ByteArray(cleanHex.length / 2) { i ->
            cleanHex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02X".format(it) }
    }
}


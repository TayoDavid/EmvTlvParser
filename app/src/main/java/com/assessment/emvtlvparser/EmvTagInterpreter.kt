package com.assessment.emvtlvparser

import android.annotation.SuppressLint

/**
 * EMV tags and interpretations
 */
object EmvTagInterpreter {
    
    private val tagDescriptions = mapOf(
        "6F" to "File Control Information (FCI) Template",
        "84" to "Dedicated File (DF) Name / Application Identifier (AID)",
        "A5" to "File Control Information (FCI) Proprietary Template",
        "50" to "Application Label",
        "57" to "Track 2 Equivalent Data",
        "5A" to "Application Primary Account Number (PAN)",
        "5F20" to "Cardholder Name",
        "5F24" to "Application Expiration Date",
        "5F25" to "Application Effective Date",
        "5F28" to "Issuer Country Code",
        "5F2A" to "Transaction Currency Code",
        "5F34" to "Application PAN Sequence Number",
        "61" to "Application Template",
        "4F" to "Application Identifier (AID) - card",
        "9F01" to "Acquirer Identifier",
        "9F02" to "Amount, Authorised (Numeric)",
        "9F03" to "Amount, Other (Numeric)",
        "9F04" to "Amount, Other (Binary)",
        "9F05" to "Application Discretionary Data",
        "9F06" to "Application Identifier (AID) - terminal",
        "9F07" to "Application Usage Control",
        "9F08" to "Application Version Number",
        "9F09" to "Application Version Number",
        "9F0D" to "Issuer Action Code - Default",
        "9F0E" to "Issuer Action Code - Denial",
        "9F0F" to "Issuer Action Code - Online",
        "9F10" to "Issuer Application Data",
        "9F11" to "Issuer Code Table Index",
        "9F12" to "Application Preferred Name",
        "9F13" to "Last Online Application Transaction Counter (ATC) Register",
        "9F14" to "Lower Consecutive Offline Limit",
        "9F15" to "Merchant Category Code",
        "9F16" to "Merchant Identifier",
        "9F17" to "Personal Identification Number (PIN) Try Counter",
        "9F1A" to "Terminal Country Code",
        "9F1B" to "Terminal Floor Limit",
        "9F1C" to "Terminal Identification",
        "9F1D" to "Terminal Risk Management Data",
        "9F1E" to "Interface Device (IFD) Serial Number",
        "9F1F" to "Track 1 Discretionary Data",
        "9F20" to "Track 2 Discretionary Data",
        "9F21" to "Transaction Time",
        "9F22" to "Transaction Date",
        "9F23" to "Transaction Sequence Counter",
        "9F26" to "Application Cryptogram (AC)",
        "9F27" to "Cryptogram Information Data",
        "9F2D" to "Integrated Circuit Card (ICC) PIN Encipherment Public Key Certificate",
        "9F2E" to "Integrated Circuit Card (ICC) PIN Encipherment Public Key Exponent",
        "9F2F" to "Integrated Circuit Card (ICC) PIN Encipherment Public Key Remainder",
        "9F32" to "Issuer Public Key Exponent",
        "9F33" to "Terminal Capabilities",
        "9F34" to "Cardholder Verification Method (CVM) Results",
        "9F35" to "Terminal Type",
        "9F36" to "Application Transaction Counter (ATC)",
        "9F37" to "Unpredictable Number",
        "9F38" to "Processing Options Data Object List (PDOL)",
        "9F39" to "Point-of-Service (POS) Entry Mode",
        "9F3A" to "Amount, Reference Currency",
        "9F3B" to "Application Reference Currency",
        "9F3C" to "Transaction Reference Currency Code",
        "9F3D" to "Transaction Reference Currency Exponent",
        "9F40" to "Additional Terminal Capabilities",
        "9F41" to "Transaction Sequence Counter",
        "9F42" to "Application Currency Code",
        "9F43" to "Application Reference Currency Exponent",
        "9F44" to "Application Currency Exponent",
        "9F45" to "Data Authentication Code",
        "9F46" to "Integrated Circuit Card (ICC) Public Key Certificate",
        "9F47" to "Integrated Circuit Card (ICC) Public Key Exponent",
        "9F48" to "Integrated Circuit Card (ICC) Public Key Remainder",
        "9F49" to "Dynamic Data Authentication Data Object List (DDOL)",
        "9F4A" to "Static Data Authentication Tag List",
        "9F4B" to "Signed Dynamic Application Data",
        "9F4C" to "Integrated Circuit Card (ICC) Dynamic Number",
        "9F4D" to "Log Entry",
        "9F4E" to "Merchant Name and Location",
        "9F4F" to "Log Entry",
        "82" to "Application Interchange Profile",
        "94" to "Application File Locator (AFL)",
        "95" to "Terminal Verification Results",
        "8A" to "Authorisation Response Code",
        "8C" to "Card Risk Management Data Object List 1 (CDOL1)",
        "8D" to "Card Risk Management Data Object List 2 (CDOL2)",
        "8E" to "Cardholder Verification Method (CVM) List",
        "8F" to "Certification Authority Public Key Index",
        "90" to "Issuer Public Key Certificate",
        "91" to "Issuer Authentication Data",
        "92" to "Issuer Public Key Remainder",
        "93" to "Signed Static Application Data",
        "9A" to "Transaction Date",
        "9B" to "Transaction Status Information",
        "9C" to "Transaction Type",
        "9D" to "Directory Definition File (DDF) Name",
        "9E" to "Short File Identifier (SFI)",
        "9F" to "File Control Information (FCI) Issuer Discretionary Data"
    )

    fun interpret(tag: String, value: String, isConstructed: Boolean): String {
        if (isConstructed) {
            return tagDescriptions[tag] ?: "Constructed Tag (contains nested TLVs)"
        }
        
        val description = tagDescriptions[tag] ?: "Unknown Tag"
        
        // Add specific interpretations for known tags
        return when (tag) {
            "9F02" -> interpretAmount(value)
            "9F03" -> interpretAmount(value)
            "5A" -> interpretPAN(value)
            "57" -> interpretTrack2(value)
            "9F26" -> interpretARQC(value)
            "9F10" -> interpretIssuerData(value)
            "84" -> interpretAID(value)
            "50" -> interpretText(value)
            "5F20" -> interpretText(value)
            "9F21" -> interpretTime(value)
            "9F22" -> interpretDate(value)
            "9A" -> interpretDate(value)
            "9F36" -> interpretATC(value)
            "9F37" -> "Unpredictable Number: $value"
            "9F27" -> interpretCryptogramInfo(value)
            "82" -> interpretAIP(value)
            "95" -> interpretTVR(value)
            "8A" -> interpretARC(value)
            else -> description
        }
    }
    
    @SuppressLint("DefaultLocale")
    private fun interpretAmount(value: String): String {
        return try {
            if (value.length == 6) {
                val amount = value.toLong(16)
                val formatted = String.format("%.2f", amount / 100.0)
                "Amount: $formatted (raw: $value)"
            } else {
                "Amount: $value"
            }
        } catch (_: Exception) {
            "Amount: $value"
        }
    }
    
    private fun interpretPAN(value: String): String {
        return try {
            val pan = value.replace("F", "").trim()
            if (pan.length in 13..19) {
                "PAN: $pan"
            } else {
                "PAN: $value"
            }
        } catch (_: Exception) {
            "PAN: $value"
        }
    }
    
    private fun interpretTrack2(value: String): String {
        return try {
            val track2 = value.replace("D", "=").replace("F", "")
            "Track 2: $track2"
        } catch (_: Exception) {
            "Track 2: $value"
        }
    }
    
    private fun interpretARQC(value: String): String {
        return "Application Cryptogram (ARQC): $value"
    }
    
    private fun interpretIssuerData(value: String): String {
        return "Issuer Application Data: $value"
    }
    
    private fun interpretAID(value: String): String {
        return try {
            val aid = value.chunked(2).joinToString(":")
            "AID: $aid"
        } catch (_: Exception) {
            "AID: $value"
        }
    }
    
    private fun interpretText(value: String): String {
        return try {
            val text = value.chunked(2)
                .map { it.toInt(16).toChar() }
                .joinToString("")
            "Text: $text"
        } catch (_: Exception) {
            "Text: $value"
        }
    }
    
    private fun interpretTime(value: String): String {
        return try {
            if (value.length == 6) {
                val hour = value.take(2)
                val minute = value.substring(2, 4)
                val second = value.substring(4, 6)
                "Time: $hour:$minute:$second"
            } else {
                "Time: $value"
            }
        } catch (_: Exception) {
            "Time: $value"
        }
    }
    
    private fun interpretDate(value: String): String {
        return try {
            when (value.length) {
                6 -> {
                    val year = "20" + value.take(2)
                    val month = value.substring(2, 4)
                    val day = value.substring(4, 6)
                    "Date: $year-$month-$day"
                }
                4 -> {
                    val month = value.take(2)
                    val day = value.substring(2, 4)
                    "Date: MM/DD: $month/$day"
                }
                else -> {
                    "Date: $value"
                }
            }
        } catch (_: Exception) {
            "Date: $value"
        }
    }
    
    private fun interpretATC(value: String): String {
        return try {
            val atc = value.toInt(16)
            "Application Transaction Counter: $atc"
        } catch (_: Exception) {
            "ATC: $value"
        }
    }
    
    private fun interpretCryptogramInfo(value: String): String {
        return try {
            if (value.length >= 2) {
                val byte = value.take(2).toInt(16)
                val cryptogramType = when (byte and 0xC0) {
                    0x00 -> "AAC"
                    0x40 -> "TC"
                    0x80 -> "ARQC"
                    else -> "RFU"
                }
                "Cryptogram Type: $cryptogramType (0x${value.take(2)})"
            } else {
                "Cryptogram Info: $value"
            }
        } catch (_: Exception) {
            "Cryptogram Info: $value"
        }
    }
    
    private fun interpretAIP(value: String): String {
        return try {
            if (value.length >= 4) {
                val byte1 = value.take(2).toInt(16)
                val features = mutableListOf<String>()
                
                if ((byte1 and 0x80) != 0) features.add("CDA supported")
                if ((byte1 and 0x40) != 0) features.add("Issuer authentication supported")
                if ((byte1 and 0x20) != 0) features.add("Terminal risk management required")
                if ((byte1 and 0x10) != 0) features.add("Cardholder verification supported")
                if ((byte1 and 0x08) != 0) features.add("DDA supported")
                if ((byte1 and 0x04) != 0) features.add("SDA supported")
                
                "AIP: ${features.joinToString(", ")} (raw: $value)"
            } else {
                "AIP: $value"
            }
        } catch (_: Exception) {
            "AIP: $value"
        }
    }
    
    private fun interpretTVR(value: String): String {
        return "Terminal Verification Results: $value"
    }
    
    private fun interpretARC(value: String): String {
        return try {
            val arc = value.take(2)
            "Authorisation Response Code: $arc"
        } catch (_: Exception) {
            "ARC: $value"
        }
    }
}


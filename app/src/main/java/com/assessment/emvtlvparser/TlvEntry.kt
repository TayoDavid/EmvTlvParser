package com.assessment.emvtlvparser

data class TlvEntry(
    val tag: String,
    val length: Int,
    val value: String,
    val interpretation: String,
    val isConstructed: Boolean = false,
    val error: String? = null
)


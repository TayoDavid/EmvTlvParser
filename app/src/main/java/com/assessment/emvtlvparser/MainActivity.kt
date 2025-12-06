package com.assessment.emvtlvparser

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    
    private lateinit var hexInput: EditText
    private lateinit var parseButton: Button
    private lateinit var tlvRecyclerView: RecyclerView
    private lateinit var tlvAdapter: TlvAdapter
    private val tlvParser = TlvParser()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initializeViews()
        setupRecyclerView()
        setupListeners()
    }
    
    private fun initializeViews() {
        hexInput = findViewById(R.id.hexInput)
        parseButton = findViewById(R.id.parseButton)
        tlvRecyclerView = findViewById(R.id.tlvRecyclerView)
    }
    
    private fun setupRecyclerView() {
        tlvAdapter = TlvAdapter(emptyList())
        tlvRecyclerView.layoutManager = LinearLayoutManager(this)
        tlvRecyclerView.adapter = tlvAdapter
    }
    
    private fun setupListeners() {
        parseButton.setOnClickListener {
            parseTlvData()
        }
        
//        // Optional: Auto-parse on text change (debounced)
//        hexInput.addTextChangedListener(object : TextWatcher {
//            private var lastText = ""
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//                lastText = s?.toString() ?: ""
//            }
//
//            override fun afterTextChanged(s: Editable?) {
//                // Auto-parse could be enabled here, but for now we'll use button click
//            }
//        })
    }
    
    private fun parseTlvData() {
        val hexString = hexInput.text.toString().trim()
        
        if (hexString.isEmpty()) {
            tlvAdapter = TlvAdapter(emptyList())
            tlvRecyclerView.adapter = tlvAdapter
            return
        }
        
        val entries = tlvParser.parse(hexString)
        tlvAdapter = TlvAdapter(entries)
        tlvRecyclerView.adapter = tlvAdapter
    }
}

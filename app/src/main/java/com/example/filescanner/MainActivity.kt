package com.example.filescanner

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.filescanner.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedFileName: String? = null
    private var selectedFileContent: String? = null

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { handleSelectedFile(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupButtons()
    }

    private fun setupTabs() {
        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            when (checkedId) {
                R.id.btnTabPaste -> {
                    binding.cardPaste.isVisible = true
                    binding.cardFile.isVisible = false
                }
                R.id.btnTabFile -> {
                    binding.cardPaste.isVisible = false
                    binding.cardFile.isVisible = true
                }
            }
        }
    }

    private fun setupButtons() {
        binding.btnSelectFile.setOnClickListener {
            filePicker.launch(arrayOf("*/*"))
        }

        binding.btnClear.setOnClickListener {
            clearAll()
        }

        binding.btnScan.setOnClickListener {
            performScan()
        }
    }

    private fun handleSelectedFile(uri: Uri) {
        try {
            val name = getFileName(uri) ?: "Unknown file"
            selectedFileName = name

            contentResolver.openInputStream(uri)?.use { inputStream ->
                val content = BufferedReader(InputStreamReader(inputStream)).readText()
                selectedFileContent = content
            }

            binding.tvFileName.text = getString(R.string.file_selected, name)
            Toast.makeText(this, "File loaded: $name", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to read file: ${e.message}", Toast.LENGTH_LONG).show()
            selectedFileName = null
            selectedFileContent = null
        }
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name ?: uri.lastPathSegment
    }

    private fun performScan() {
        val isPasteMode = binding.cardPaste.isVisible
        val content: String
        val sourceName: String

        if (isPasteMode) {
            content = binding.etCode.text?.toString()?.trim().orEmpty()
            sourceName = "Pasted Code"
            if (content.isEmpty()) {
                Toast.makeText(this, getString(R.string.no_content), Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            content = selectedFileContent.orEmpty()
            sourceName = selectedFileName ?: "Selected File"
            if (content.isEmpty()) {
                Toast.makeText(this, getString(R.string.no_content), Toast.LENGTH_SHORT).show()
                return
            }
        }

        // Show progress
        binding.progressBar.isVisible = true
        binding.tvScanning.isVisible = true
        binding.cardResult.isVisible = false
        binding.btnScan.isEnabled = false

        lifecycleScope.launch {
            // Simulate realistic scan delay for premium feel
            delay(800)

            val result = withContext(Dispatchers.Default) {
                CodeAnalyzer.analyze(content, sourceName)
            }

            binding.progressBar.isVisible = false
            binding.tvScanning.isVisible = false
            binding.btnScan.isEnabled = true

            displayResult(result)
        }
    }

    private fun displayResult(result: AnalysisResult) {
        binding.tvLines.text = result.lineCount.toString()
        binding.tvChars.text = result.charCount.toString()
        binding.tvLang.text = result.language

        binding.tvAnalysis.text = result.fullReport
        binding.cardResult.isVisible = true

        // Smooth scroll to result
        binding.root.post {
            binding.cardResult.parent?.let {
                // NestedScrollView will handle visibility
            }
        }
    }

    private fun clearAll() {
        binding.etCode.setText("")
        selectedFileName = null
        selectedFileContent = null
        binding.tvFileName.text = "No file selected"
        binding.cardResult.isVisible = false
        binding.progressBar.isVisible = false
        binding.tvScanning.isVisible = false
    }
}

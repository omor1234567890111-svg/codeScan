package com.example.filescanner

data class AnalysisResult(
    val language: String,
    val lineCount: Int,
    val charCount: Int,
    val fullReport: String
)

object CodeAnalyzer {

    fun analyze(content: String, sourceName: String): AnalysisResult {
        val lines = content.lines()
        val lineCount = lines.size
        val charCount = content.length
        val language = detectLanguage(content, sourceName)

        val report = buildString {
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine("📁 SOURCE: $sourceName")
            appendLine("🔤 LANGUAGE: $language")
            appendLine("📊 SIZE: $lineCount lines • $charCount characters")
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine()

            appendLine("🎯 FILE PURPOSE / TOOL")
            appendLine(detectPurpose(content, language, sourceName))
            appendLine()

            appendLine("📋 CODE STRUCTURE SUMMARY")
            appendLine(extractStructure(content, language))
            appendLine()

            appendLine("🧩 DETAILED BREAKDOWN")
            appendLine(detailedBreakdown(content, language))
            appendLine()

            appendLine("💡 OVERALL EXPLANATION")
            appendLine(generateExplanation(content, language, sourceName))
            appendLine()

            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine("✨ Scan completed by File Scanner")
            appendLine("Premium local analysis engine")
        }

        return AnalysisResult(language, lineCount, charCount, report)
    }

    private fun detectLanguage(content: String, fileName: String): String {
        val lowerName = fileName.lowercase()
        val lowerContent = content.lowercase()

        // Extension based
        when {
            lowerName.endsWith(".kt") || lowerName.endsWith(".kts") -> return "Kotlin"
            lowerName.endsWith(".java") -> return "Java"
            lowerName.endsWith(".py") -> return "Python"
            lowerName.endsWith(".js") || lowerName.endsWith(".mjs") -> return "JavaScript"
            lowerName.endsWith(".ts") || lowerName.endsWith(".tsx") -> return "TypeScript"
            lowerName.endsWith(".jsx") -> return "React (JSX)"
            lowerName.endsWith(".cpp") || lowerName.endsWith(".cc") || lowerName.endsWith(".cxx") -> return "C++"
            lowerName.endsWith(".c") || lowerName.endsWith(".h") -> return "C"
            lowerName.endsWith(".cs") -> return "C#"
            lowerName.endsWith(".go") -> return "Go"
            lowerName.endsWith(".rs") -> return "Rust"
            lowerName.endsWith(".swift") -> return "Swift"
            lowerName.endsWith(".dart") -> return "Dart"
            lowerName.endsWith(".php") -> return "PHP"
            lowerName.endsWith(".rb") -> return "Ruby"
            lowerName.endsWith(".html") || lowerName.endsWith(".htm") -> return "HTML"
            lowerName.endsWith(".css") || lowerName.endsWith(".scss") -> return "CSS"
            lowerName.endsWith(".xml") -> return "XML"
            lowerName.endsWith(".json") -> return "JSON"
            lowerName.endsWith(".yaml") || lowerName.endsWith(".yml") -> return "YAML"
            lowerName.endsWith(".sql") -> return "SQL"
            lowerName.endsWith(".sh") || lowerName.endsWith(".bash") -> return "Shell Script"
            lowerName.endsWith(".md") || lowerName.endsWith(".markdown") -> return "Markdown"
            lowerName.endsWith(".gradle") -> return "Gradle"
            lowerName.endsWith(".toml") -> return "TOML"
            lowerName.endsWith(".ini") || lowerName.endsWith(".cfg") -> return "Config"
        }

        // Content based heuristics
        return when {
            lowerContent.contains("fun ") && lowerContent.contains("val ") -> "Kotlin"
            lowerContent.contains("public class") || lowerContent.contains("public static void main") -> "Java"
            lowerContent.contains("def ") && (lowerContent.contains("import ") || lowerContent.contains("print(")) -> "Python"
            lowerContent.contains("function ") || lowerContent.contains("const ") || lowerContent.contains("=>") -> "JavaScript"
            lowerContent.contains("#include") && lowerContent.contains("int main") -> "C / C++"
            lowerContent.contains("<!doctype html") || lowerContent.contains("<html") -> "HTML"
            lowerContent.contains("{") && lowerContent.contains("}") && lowerContent.contains("\"") &&
                    !lowerContent.contains("function") && !lowerContent.contains("class ") -> "JSON / Config"
            lowerContent.contains("select ") && lowerContent.contains("from ") -> "SQL"
            lowerContent.contains("package ") && lowerContent.contains("import ") -> "Kotlin / Java"
            else -> "Unknown / Plain Text"
        }
    }

    private fun detectPurpose(content: String, language: String, fileName: String): String {
        val lower = content.lowercase()
        val nameLower = fileName.lowercase()

        return when {
            nameLower.contains("mainactivity") || lower.contains("appcompatactivity") ->
                "Android App Entry Point (Activity). This is the main screen of an Android application."
            nameLower.contains("build.gradle") || lower.contains("dependencies {") ->
                "Gradle Build Script. Used by Android Studio / Gradle to manage project dependencies and build configuration."
            nameLower.contains("androidmanifest") ->
                "Android Manifest. Declares app components, permissions, and metadata for the Android system."
            lower.contains("@restcontroller") || lower.contains("@controller") ->
                "Spring Boot / REST Controller. Backend API endpoint definition."
            lower.contains("react") || lower.contains("usestate") || lower.contains("jsx") ->
                "React Component / Frontend UI. Part of a web application user interface."
            lower.contains("django") || lower.contains("flask") || lower.contains("fastapi") ->
                "Python Web Framework code (Django / Flask / FastAPI)."
            lower.contains("express") || lower.contains("app.get") || lower.contains("app.post") ->
                "Node.js / Express backend server route."
            lower.contains("create table") || lower.contains("select * from") ->
                "Database Script (SQL). Used to define or query database tables."
            lower.contains("docker") || nameLower.contains("dockerfile") ->
                "Docker configuration. Used for containerizing applications."
            lower.contains("kubernetes") || nameLower.contains(".yaml") && lower.contains("apiversion") ->
                "Kubernetes / YAML deployment configuration."
            language == "HTML" ->
                "Web Page Structure. Defines the layout and content of a website page."
            language == "CSS" ->
                "Stylesheet. Controls visual appearance (colors, fonts, layout) of a web page."
            language == "JSON" ->
                "Data interchange / Configuration file. Commonly used for APIs, settings, and structured data."
            language == "Python" && lower.contains("if __name__") ->
                "Python Script / Application entry point."
            language == "Shell Script" ->
                "Shell Script. Automates terminal commands and system tasks."
            language.contains("Kotlin") || language == "Java" ->
                "Mobile / Backend / Desktop application source code written in $language."
            else ->
                "General purpose $language file. Purpose depends on context — could be library code, utility, configuration, or application logic."
        }
    }

    private fun extractStructure(content: String, language: String): String {
        val lines = content.lines()
        val sb = StringBuilder()

        // Count imports
        val imports = lines.filter {
            it.trim().startsWith("import ") ||
            it.trim().startsWith("from ") ||
            it.trim().startsWith("#include") ||
            it.trim().startsWith("using ") ||
            it.trim().startsWith("require(") ||
            it.trim().startsWith("package ")
        }
        if (imports.isNotEmpty()) {
            sb.appendLine("• Imports / Packages (${imports.size}):")
            imports.take(8).forEach { sb.appendLine("    ${it.trim().take(80)}") }
            if (imports.size > 8) sb.appendLine("    … and ${imports.size - 8} more")
            sb.appendLine()
        }

        // Classes / Objects
        val classRegex = Regex(
            """(?:class|object|interface|struct|enum|trait)\s+(\w+)""",
            RegexOption.IGNORE_CASE
        )
        val classes = classRegex.findAll(content).map { it.groupValues[1] }.distinct().toList()
        if (classes.isNotEmpty()) {
            sb.appendLine("• Classes / Objects / Interfaces (${classes.size}):")
            classes.take(10).forEach { sb.appendLine("    → $it") }
            if (classes.size > 10) sb.appendLine("    … and ${classes.size - 10} more")
            sb.appendLine()
        }

        // Functions / Methods
        val funcRegex = when {
            language.contains("Kotlin") || language == "Java" || language == "Swift" ->
                Regex("""(?:fun|function|func|public|private|protected|static)?\s*(?:fun|function|func)?\s+(\w+)\s*\(""")
            language == "Python" ->
                Regex("""def\s+(\w+)\s*\(""")
            language.contains("JavaScript") || language == "TypeScript" ->
                Regex("""(?:function\s+(\w+)|const\s+(\w+)\s*=\s*(?:async\s*)?\(|(\w+)\s*:\s*function)""")
            language == "Go" ->
                Regex("""func\s+(?:\([^)]+\)\s*)?(\w+)\s*\(""")
            else ->
                Regex("""(?:def|fun|function|func|void|int|string|bool)\s+(\w+)\s*\(""", RegexOption.IGNORE_CASE)
        }

        val functions = mutableListOf<String>()
        funcRegex.findAll(content).forEach { match ->
            match.groupValues.drop(1).firstOrNull { it.isNotBlank() }?.let { functions.add(it) }
        }
        val uniqueFuncs = functions.distinct()
        if (uniqueFuncs.isNotEmpty()) {
            sb.appendLine("• Functions / Methods (${uniqueFuncs.size}):")
            uniqueFuncs.take(12).forEach { sb.appendLine("    → $it()") }
            if (uniqueFuncs.size > 12) sb.appendLine("    … and ${uniqueFuncs.size - 12} more")
            sb.appendLine()
        }

        // Variables / constants (simple)
        val valCount = lines.count {
            val t = it.trim()
            t.startsWith("val ") || t.startsWith("var ") || t.startsWith("let ") ||
            t.startsWith("const ") || t.startsWith("final ")
        }
        if (valCount > 0) {
            sb.appendLine("• Variable / Constant declarations: ~$valCount")
        }

        if (sb.isEmpty()) {
            sb.appendLine("• No major structural elements detected (may be data, config, or simple script).")
        }

        return sb.toString().trimEnd()
    }

    private fun detailedBreakdown(content: String, language: String): String {
        val lines = content.lines()
        val sb = StringBuilder()

        // Comments
        val commentLines = lines.count {
            val t = it.trim()
            t.startsWith("//") || t.startsWith("#") || t.startsWith("/*") ||
            t.startsWith("*") || t.startsWith("<!--")
        }
        sb.appendLine("• Comment lines: $commentLines")

        // Empty lines
        val empty = lines.count { it.isBlank() }
        sb.appendLine("• Empty / blank lines: $empty")

        // Code density
        val codeLines = lines.size - commentLines - empty
        sb.appendLine("• Active code lines: $codeLines")

        // Complexity hints
        val ifCount = Regex("""\bif\b""").findAll(content).count()
        val loopCount = Regex("""\b(for|while|foreach|do)\b""", RegexOption.IGNORE_CASE).findAll(content).count()
        val tryCount = Regex("""\btry\b""").findAll(content).count()

        sb.appendLine("• Conditional (if) statements: $ifCount")
        sb.appendLine("• Loops (for/while): $loopCount")
        sb.appendLine("• Error handling (try): $tryCount")

        // Special patterns
        if (content.contains("TODO") || content.contains("FIXME")) {
            sb.appendLine("• ⚠️ Contains TODO / FIXME markers — unfinished work present")
        }
        if (content.contains("System.out.println") || content.contains("print(") || content.contains("console.log")) {
            sb.appendLine("• Contains debug / print statements")
        }
        if (Regex("""https?://""").containsMatchIn(content)) {
            sb.appendLine("• Contains URLs / network endpoints")
        }

        return sb.toString().trimEnd()
    }

    private fun generateExplanation(content: String, language: String, sourceName: String): String {
        val lower = content.lowercase()
        val purpose = detectPurpose(content, language, sourceName)

        return buildString {
            append("This appears to be a $language source file. ")
            append(purpose)
            append(" ")

            when {
                lower.contains("main(") || lower.contains("fun main") || lower.contains("if __name__") ->
                    append("It contains an entry point (main function), so it can be executed directly as a program. ")
                lower.contains("class ") && (lower.contains("activity") || lower.contains("fragment")) ->
                    append("This is likely part of an Android UI layer. ")
                lower.contains("test") || lower.contains("@test") || lower.contains("unittest") ->
                    append("It looks like test / unit-test code. ")
                else ->
                    append("It most likely serves as a library module, utility, or component used by a larger application. ")
            }

            append("Review the structure section above to understand the key classes and functions. ")
            append("You can use this analysis to quickly understand unfamiliar codebases, debug issues, or document your project.")
        }
    }
}

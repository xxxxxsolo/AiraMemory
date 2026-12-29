package com.airamemory.app.ai

/**
 * Offline-first analysis boundary.
 * This baseline provides deterministic local analysis. A bundled/downloadable
 * GGUF model can later implement the same interface through llama.cpp JNI.
 */
data class AnalysisResult(val summary: String, val keywords: List<String>)

interface LocalAiEngine {
    suspend fun analyze(text: String): AnalysisResult
    suspend fun answer(question: String, context: String): String
}

class OnDeviceFallbackEngine : LocalAiEngine {
    override suspend fun analyze(text: String): AnalysisResult {
        val clean = text.trim()
        val words = Regex("[\\p{L}\\p{N}]{4,}").findAll(clean.lowercase())
            .map { it.value }.toList()
        val keywords = words.groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }.take(8).map { it.key }
        val summary = clean.take(700).let {
            if (clean.length > 700) "$it…" else it
        }.ifBlank { "В документе пока нет извлекаемого текста." }
        return AnalysisResult(summary, keywords)
    }

    override suspend fun answer(question: String, context: String): String =
        "Локальный режим без языковой модели: найденный контекст доступен для просмотра.\n\n" +
        context.take(1800) +
        "\n\nДля генеративных ответов подключите совместимую локальную GGUF-модель."
}

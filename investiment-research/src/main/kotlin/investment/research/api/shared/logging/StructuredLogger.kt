package investment.research.api.shared.logging

import org.slf4j.LoggerFactory
import org.slf4j.MDC

class StructuredLogger {
    private val logger = LoggerFactory.getLogger("investment.research")

    fun info(message: String, context: Map<String, String> = emptyMap()) {
        withMdc(context) { logger.info(formatMessage(message, context)) }
    }

    fun warn(message: String, context: Map<String, String> = emptyMap()) {
        withMdc(context) { logger.warn(formatMessage(message, context)) }
    }

    fun error(message: String, context: Map<String, String> = emptyMap(), throwable: Throwable? = null) {
        withMdc(context) {
            if (throwable != null) {
                logger.error(formatMessage(message, context), throwable)
            } else {
                logger.error(formatMessage(message, context))
            }
        }
    }

    private fun withMdc(context: Map<String, String>, block: () -> Unit) {
        context.forEach { (key, value) -> MDC.put(key, value) }
        try {
            block()
        } finally {
            context.keys.forEach { MDC.remove(it) }
        }
    }

    private fun formatMessage(message: String, context: Map<String, String>): String {
        if (context.isEmpty()) return message
        val ctx = context.entries.joinToString(", ") { "${it.key}=${it.value}" }
        return "$message | $ctx"
    }
}

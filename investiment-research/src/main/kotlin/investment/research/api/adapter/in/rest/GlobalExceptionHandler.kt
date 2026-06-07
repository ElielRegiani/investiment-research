package investment.research.api.adapter.`in`.rest

import investment.research.api.adapter.`in`.rest.dto.ErrorResponse
import investment.research.api.domain.exception.DomainException
import investment.research.api.domain.exception.DuplicateSnapshotException
import investment.research.api.domain.exception.FeatureNotFoundException
import investment.research.api.domain.exception.InvalidTickerException
import investment.research.api.domain.exception.MarketDataUnavailableException
import investment.research.api.domain.exception.SnapshotNotFoundException
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.MDC
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(SnapshotNotFoundException::class, FeatureNotFoundException::class)
    fun handleNotFound(ex: DomainException, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.NOT_FOUND, ex.message ?: "Resource not found", request)

    @ExceptionHandler(InvalidTickerException::class, IllegalArgumentException::class)
    fun handleBadRequest(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.BAD_REQUEST, sanitizeMessage(ex.message), request)

    @ExceptionHandler(DuplicateSnapshotException::class)
    fun handleConflict(ex: DomainException, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.CONFLICT, ex.message ?: "Resource conflict", request)

    @ExceptionHandler(MarketDataUnavailableException::class)
    fun handleServiceUnavailable(ex: DomainException, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "Market data temporarily unavailable", request)

    @ExceptionHandler(ConstraintViolationException::class, MethodArgumentNotValidException::class)
    fun handleValidation(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.BAD_REQUEST, "Invalid request parameters", request)

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        buildResponse(HttpStatus.BAD_REQUEST, "Invalid parameter type", request)

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request)
    }

    private fun buildResponse(
        status: HttpStatus,
        message: String,
        request: HttpServletRequest,
    ): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(status).body(
            ErrorResponse(
                status = status.value(),
                error = status.reasonPhrase,
                message = message,
                path = request.requestURI,
                correlationId = MDC.get(CORRELATION_ID),
            ),
        )

    private fun sanitizeMessage(message: String?): String =
        message?.take(200)?.replace(Regex("[<>\"']"), "") ?: "Invalid request"

    companion object {
        const val CORRELATION_ID = "correlationId"
    }
}

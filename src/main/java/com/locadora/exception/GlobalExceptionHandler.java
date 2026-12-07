package com.locadora.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tratador global de exceções: transforma erros em respostas JSON padronizadas,
 * com mensagens em português.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** ID inexistente → 404 Not Found. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return montar(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage(), req, null);
    }

    /** Regra de negócio violada (CPF duplicado, categoria com veículos...) → 400. */
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> regraNegocio(RegraNegocioException ex, HttpServletRequest req) {
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage(), req, null);
    }

    /** Falha nas anotações de validação (@NotBlank, @Email...) → 400 com erro por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return montar(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Um ou mais campos estão inválidos", req, campos);
    }

    /** JSON malformado ou com tipo errado (ex.: texto no campo "ano") → 400. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return montar(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Corpo da requisição ausente ou com formato inválido", req, null);
    }

    /** ID na URL que não é número (ex.: /clientes/abc) → 400. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return montar(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "O parâmetro '" + ex.getName() + "' possui valor inválido: " + ex.getValue(), req, null);
    }

    /** Violação de restrição do banco (UNIQUE, FK...) que escapou das validações → 400. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException ex, HttpServletRequest req) {
        return montar(HttpStatus.BAD_REQUEST, "Violação de integridade",
                "A operação viola uma restrição do banco de dados (registro duplicado ou em uso)", req, null);
    }

    private ResponseEntity<ErroResponse> montar(HttpStatus status, String erro, String mensagem,
                                                HttpServletRequest req, Map<String, String> campos) {
        ErroResponse corpo = new ErroResponse(LocalDateTime.now(), status.value(), erro, mensagem,
                req.getRequestURI(), campos);
        return ResponseEntity.status(status).body(corpo);
    }
}

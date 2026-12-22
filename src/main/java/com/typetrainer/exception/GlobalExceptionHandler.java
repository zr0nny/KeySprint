package com.typetrainer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> tratarResponseStatusException(ResponseStatusException exception) {

        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(exception.getStatusCode(),
                exception.getReason());

        detalhe.setTitle("Erro na requisição");

        return ResponseEntity.status(exception.getStatusCode()).body(detalhe);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tratarParametroInvalido(MethodArgumentTypeMismatchException exception) {

        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O parâmetro informado possui um valor inválido.");

        detalhe.setTitle("Parâmetro inválido");

        return ResponseEntity.badRequest().body(detalhe);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ProblemDetail> tratarParametroAusente(MissingServletRequestParameterException exception) {

        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O parâmetro obrigatório '" + exception.getParameterName() + "' não foi informado.");

        detalhe.setTitle("Parâmetro obrigatório ausente");

        return ResponseEntity.badRequest().body(detalhe);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> tratarCorpoInvalido(HttpMessageNotReadableException exception) {

        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O corpo da requisição está ausente ou possui um formato inválido.");

        detalhe.setTitle("Corpo da requisição inválido");

        return ResponseEntity.badRequest().body(detalhe);
    }
}


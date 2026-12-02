package com.shop.system_shop.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleProdutoNaoEncontrado(
            ProdutoNaoEncontradoException ex){

        ApiError error = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage()
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ClienteNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleClienteNaoEncontrado(
            ClienteNaoEncontradoException ex){

        ApiError error = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage()
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(VendaNaoEncontradaException.class)
    public ResponseEntity<ApiError> handleVendaNaoEncontrada(
            VendaNaoEncontradaException ex){

        ApiError error = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage()
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<ApiError> handleEstoqueInsuficiente(
            EstoqueInsuficienteException ex){

        ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensagem){
        return new ResponseEntity<>(new ApiError(status.value(), mensagem), status);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiError> handleAlteracaoSimultanea(ObjectOptimisticLockingFailureException ex){
        return responder(HttpStatus.CONFLICT, "Outra operação alterou este produto ao mesmo tempo. Confira o estoque e tente de novo.");
    }

    @ExceptionHandler(CreditoNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleCreditoNaoEncontrado(CreditoNaoEncontradoException ex){
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RepasseNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleRepasseNaoEncontrado(RepasseNaoEncontradoException ex){
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ApiError> handleRegraDeNegocio(RegraDeNegocioException ex){
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(VendaComRepassePagoException.class)
    public ResponseEntity<ApiError> handleVendaComRepassePago(VendaComRepassePagoException ex){
        return responder(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleViolacaoIntegridade(
            DataIntegrityViolationException ex){

        ApiError error = new ApiError(
                HttpStatus.CONFLICT.value(),
                "Operação não permitida: o registro está vinculado a outros dados ou viola uma restrição de integridade."
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
}
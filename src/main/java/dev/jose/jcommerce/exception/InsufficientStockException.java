package dev.jose.jcommerce.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException() {
        super("Estoque insuficiente para a quantidade solicitada.");
    }
}

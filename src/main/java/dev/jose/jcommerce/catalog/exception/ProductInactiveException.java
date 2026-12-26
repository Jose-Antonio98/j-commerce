package dev.jose.jcommerce.catalog.exception;

public class ProductInactiveException extends RuntimeException {

    public ProductInactiveException() {
        super("O produto escolhido está inativo.");
    }
}

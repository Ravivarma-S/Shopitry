package com.Shopitry.ShopitryApp.exception;


public class InsufficientStockException extends RuntimeException 
{
    private Integer availableStock;
    private Integer requestedQuantity;

    public InsufficientStockException(Integer availableStock, Integer requestedQuantity) {
        super(String.format("Insufficient stock. Requested: %d, Available: %d",
                requestedQuantity, availableStock));
        this.availableStock = availableStock;
        this.requestedQuantity = requestedQuantity;
    }

    public InsufficientStockException(String message) {
        super(message);
    }

    public Integer getAvailableStock() { return availableStock; }
    public Integer getRequestedQuantity() { return requestedQuantity; }
}
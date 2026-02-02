package pl.kacper;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@EqualsAndHashCode
public class Order {
    private int orderId;
    private static int counterId = 1000;
    private String login;
    private Map<Product, Integer> items;
    private double totalValue;
    private boolean isPaid;

    public Order(String customerName, Map<Product, Integer> items, boolean isPaid){
        this.orderId = counterId;
        counterId += 13;
        this.login = customerName;
        this.items = items;
        this.totalValue = totalValueCalculator();
        this.isPaid = isPaid;
    }


    public double totalValueCalculator(){

        return items.entrySet().stream()
                .mapToDouble(cos -> cos.getKey().getPrice() * cos.getValue()).sum();
    }


    @Override
    public String toString() {
        return  "ID:              --> " + this.orderId + "\n" +
                "Imię:            --> " + this.login + "\n" +
                "Koszt produktów: --> " + this.totalValueCalculator() + "\n" +
                "Opłacone:        -->" + (this.isPaid ? " Tak" : " Nie") + "\n" +
                "Lista produktów:\n" + this.items  + "\n" +
                "-------------------------------";
    }
}

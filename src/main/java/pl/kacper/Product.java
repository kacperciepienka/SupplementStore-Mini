package pl.kacper;

import lombok.*;

@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@Builder
public class Product {
    private String name;
    private double price;
    private int stock;
    private String category;

    @Override
    public String toString() {
        return  "Nazwa:       --> " + this.name + "\n" +
                "Cena:        --> " + this.price + " PLN\n" +
                "Dostępność:  --> " + stock + " szt.\n" +
                "Kategoria:   --> " + category + "\n" +
                "-------------------------------";
    }
}

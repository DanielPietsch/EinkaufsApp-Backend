package Webtech.EinkaufsApp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.ColumnDefault;

@Entity
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    // Startwert 1: Ein POST ohne Menge bleibt gültig.
    // @ColumnDefault: Vorhandene Zeilen in der DB bekommen beim Anlegen der Spalte ebenfalls 1.
    @Min(1)
    @ColumnDefault("1")
    private int quantity = 1;

    @NotBlank
    @ColumnDefault("'Sonstiges'")
    private String category = "Sonstiges";

    private boolean done;

    // Name des Kontos, dem der Artikel gehört. Kommt aus dem Token, nie aus dem JSON.
    @JsonIgnore
    private String owner;

    public Item() {}

    // Jackson soll JSON über Item() und die Setter einlesen, nicht über diesen Konstruktor.
    // Sonst müsste jedes JSON "done" enthalten.
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public Item(String name, boolean done) {
        this.name = name;
        this.done = done;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }
}

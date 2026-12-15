package dev.expensetracker.category;

import dev.expensetracker.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Categoría de gastos personalizable (nombre y color) que pertenece a un usuario. */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 7)
    private String color;

    /** Constructor sin argumentos exigido por JPA; no debe usarse directamente. */
    protected Category() {
    }

    /**
     * Crea una categoría.
     *
     * @param user propietario de la categoría
     * @param name nombre, único para ese usuario
     * @param color color en formato {@code #RRGGBB}
     */
    public Category(User user, String name, String color) {
        this.user = user;
        this.name = name;
        this.color = color;
    }

    /** @return el identificador único de la categoría */
    public Long getId() { return id; }
    /** @return el usuario propietario */
    public User getUser() { return user; }
    /** @return el nombre de la categoría */
    public String getName() { return name; }
    /** @return el color en formato {@code #RRGGBB} */
    public String getColor() { return color; }
    /**
     * Cambia el nombre de la categoría.
     *
     * @param name nuevo nombre
     */
    public void setName(String name) { this.name = name; }
    /**
     * Cambia el color de la categoría.
     *
     * @param color nuevo color en formato {@code #RRGGBB}
     */
    public void setColor(String color) { this.color = color; }
}

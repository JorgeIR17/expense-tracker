package dev.expensetracker.expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import dev.expensetracker.category.Category;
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

/** Gasto registrado por un usuario en una fecha, con un importe y una categoría. */
@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 200)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    /** Constructor sin argumentos exigido por JPA; no debe usarse directamente. */
    protected Expense() {
    }

    /**
     * Crea un gasto.
     *
     * @param user propietario del gasto
     * @param category categoría del gasto (debe ser del mismo usuario)
     * @param description descripción breve
     * @param amount importe positivo con dos decimales como máximo
     * @param expenseDate fecha en que se realizó el gasto
     */
    public Expense(User user, Category category, String description, BigDecimal amount, LocalDate expenseDate) {
        this.user = user;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }

    /** @return el identificador único del gasto */
    public Long getId() { return id; }
    /** @return el usuario propietario */
    public User getUser() { return user; }
    /** @return la categoría del gasto */
    public Category getCategory() { return category; }
    /** @return la descripción del gasto */
    public String getDescription() { return description; }
    /** @return el importe del gasto */
    public BigDecimal getAmount() { return amount; }
    /** @return la fecha en que se realizó el gasto */
    public LocalDate getExpenseDate() { return expenseDate; }

    /**
     * Sustituye los datos editables del gasto.
     *
     * @param category nueva categoría
     * @param description nueva descripción
     * @param amount nuevo importe
     * @param expenseDate nueva fecha
     */
    public void update(Category category, String description, BigDecimal amount, LocalDate expenseDate) {
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }
}

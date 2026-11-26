package ru.itmo.citysystem.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "coordinates")
@Check(constraints = "x > -892")
public class Coordinates {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @Min(-891)
    @Column(nullable = false)
    private Integer x;

    @Column(nullable = false)
    private int y;

    protected Coordinates() {
    }

    public Coordinates(Integer x, int y) {
        this.x = x;
        this.y = y;
    }

    public Integer getId() { return id; }
    public Integer getX() { return x; }
    public int getY() { return y; }
    public void setX(Integer x) { this.x = x; }
    public void setY(int y) { this.y = y; }
}


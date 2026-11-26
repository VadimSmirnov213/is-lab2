package ru.itmo.citysystem.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "humans")
@Check(constraints = "age > 0 AND (height IS NULL OR height > 0) AND btrim(name) <> ''")
public class Human {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Positive
    @Column(nullable = false)
    private int age;

    @Positive
    private Double height;

    protected Human() {
    }

    public Human(String name, int age, Double height) {
        this.name = name;
        this.age = age;
        this.height = height;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public Double getHeight() { return height; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setHeight(Double height) { this.height = height; }
}


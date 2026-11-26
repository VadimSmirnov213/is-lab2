package ru.itmo.citysystem.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "cities")
@Check(constraints = "area > 0 AND population > 0 AND btrim(name) <> ''")
public class City {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Valid
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coordinates_id", nullable = false, unique = true)
    private Coordinates coordinates;

    @NotNull
    @Column(name = "creation_date", nullable = false, updatable = false)
    private ZonedDateTime creationDate;

    @Positive
    @Column(nullable = false)
    private int area;

    @Positive
    @Column(nullable = false)
    private int population;

    private LocalDate establishmentDate;

    @Column(nullable = false)
    private boolean capital;

    private Integer metersAboveSeaLevel;

    @Enumerated(EnumType.STRING)
    private Climate climate;

    @Enumerated(EnumType.STRING)
    private Government government;

    @Enumerated(EnumType.STRING)
    private StandardOfLiving standardOfLiving;

    @Valid
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "governor_id", unique = true)
    private Human governor;

    @Version
    @Column(nullable = false)
    private Long version;

    public City() {
    }

    @PrePersist
    void assignCreationDate() {
        if (creationDate == null) {
            creationDate = ZonedDateTime.now();
        }
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public Coordinates getCoordinates() { return coordinates; }
    public ZonedDateTime getCreationDate() { return creationDate; }
    public int getArea() { return area; }
    public int getPopulation() { return population; }
    public LocalDate getEstablishmentDate() { return establishmentDate; }
    public boolean isCapital() { return capital; }
    public Integer getMetersAboveSeaLevel() { return metersAboveSeaLevel; }
    public Climate getClimate() { return climate; }
    public Government getGovernment() { return government; }
    public StandardOfLiving getStandardOfLiving() { return standardOfLiving; }
    public Human getGovernor() { return governor; }
    public Long getVersion() { return version; }
    public void setName(String name) { this.name = name; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    public void setArea(int area) { this.area = area; }
    public void setPopulation(int population) { this.population = population; }
    public void setEstablishmentDate(LocalDate establishmentDate) { this.establishmentDate = establishmentDate; }
    public void setCapital(boolean capital) { this.capital = capital; }
    public void setMetersAboveSeaLevel(Integer metersAboveSeaLevel) { this.metersAboveSeaLevel = metersAboveSeaLevel; }
    public void setClimate(Climate climate) { this.climate = climate; }
    public void setGovernment(Government government) { this.government = government; }
    public void setStandardOfLiving(StandardOfLiving standardOfLiving) { this.standardOfLiving = standardOfLiving; }
    public void setGovernor(Human governor) { this.governor = governor; }
}

package com.freshchain.inventory.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "fruit")
public class FruitCatalogEntity {
    @Id
    @Column(name = "fruit_id", nullable = false, length = 5)
    private String fruitId;

    @Column(name = "fruit_name", nullable = false)
    private String fruitName;

    @Column(name = "source_city_id", length = 5)
    private String sourceCityId;

    public String getFruitId() {
        return fruitId;
    }

    public void setFruitId(String fruitId) {
        this.fruitId = fruitId;
    }

    public String getFruitName() {
        return fruitName;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public String getSourceCityId() {
        return sourceCityId;
    }

    public void setSourceCityId(String sourceCityId) {
        this.sourceCityId = sourceCityId;
    }
}

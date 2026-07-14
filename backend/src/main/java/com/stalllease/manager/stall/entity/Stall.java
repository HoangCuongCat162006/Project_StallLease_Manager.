package com.stalllease.manager.stall.entity;

import com.stalllease.manager.area.entity.Area;
import com.stalllease.manager.common.model.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "stalls")
public class Stall extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private StallType type;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal sizeM2;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyPrice;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal depositAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private StallStatus status;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 255)
    private String imageUrl;

    @Column(nullable = false)
    private Integer gridRow;

    @Column(nullable = false)
    private Integer gridCol;

    protected Stall() {
    }

    public Stall(
            Area area,
            String code,
            String name,
            StallType type,
            BigDecimal sizeM2,
            BigDecimal monthlyPrice,
            BigDecimal depositAmount,
            StallStatus status,
            String description,
            String imageUrl,
            Integer gridRow,
            Integer gridCol
    ) {
        this.area = area;
        this.code = code;
        this.name = name;
        this.type = type;
        this.sizeM2 = sizeM2;
        this.monthlyPrice = monthlyPrice;
        this.depositAmount = depositAmount;
        this.status = status;
        this.description = description;
        this.imageUrl = imageUrl;
        this.gridRow = gridRow;
        this.gridCol = gridCol;
    }

    public Long getId() {
        return id;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public StallType getType() {
        return type;
    }

    public void setType(StallType type) {
        this.type = type;
    }

    public BigDecimal getSizeM2() {
        return sizeM2;
    }

    public void setSizeM2(BigDecimal sizeM2) {
        this.sizeM2 = sizeM2;
    }

    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public StallStatus getStatus() {
        return status;
    }

    public void setStatus(StallStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getGridRow() {
        return gridRow;
    }

    public void setGridRow(Integer gridRow) {
        this.gridRow = gridRow;
    }

    public Integer getGridCol() {
        return gridCol;
    }

    public void setGridCol(Integer gridCol) {
        this.gridCol = gridCol;
    }
}

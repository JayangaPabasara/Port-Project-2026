package com.targetbonus.payload.response;

import java.math.BigDecimal;

public class BonusResponseDTO {

    private BigDecimal totalBonus;
    private BigDecimal bonusTonnage;
    private BigDecimal slab1Qty;
    private BigDecimal slab2Qty;

    public BigDecimal getTotalBonus() { return totalBonus; }
    public void setTotalBonus(BigDecimal totalBonus) { this.totalBonus = totalBonus; }

    public BigDecimal getBonusTonnage() { return bonusTonnage; }
    public void setBonusTonnage(BigDecimal bonusTonnage) { this.bonusTonnage = bonusTonnage; }

    public BigDecimal getSlab1Qty() { return slab1Qty; }
    public void setSlab1Qty(BigDecimal slab1Qty) { this.slab1Qty = slab1Qty; }

    public BigDecimal getSlab2Qty() { return slab2Qty; }
    public void setSlab2Qty(BigDecimal slab2Qty) { this.slab2Qty = slab2Qty; }
}

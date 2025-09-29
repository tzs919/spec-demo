package com.example.productdisplay.model;

/**
 * 库存状态枚举
 * 根据data-model.md中的枚举类型定义
 */
public enum StockStatus {
    IN_STOCK("有货"),
    OUT_OF_STOCK("缺货");

    private final String displayName;

    StockStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    /**
     * 根据库存数量自动判断库存状态
     * @param stockQuantity 库存数量
     * @return 库存状态
     */
    public static StockStatus fromQuantity(int stockQuantity) {
        return stockQuantity > 0 ? IN_STOCK : OUT_OF_STOCK;
    }
}
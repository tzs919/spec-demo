package com.example.productdisplay.dto;

import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.validation.UniqueProductName;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class ProductCreateRequest {

    @NotBlank(message = "产品名称不能为空")
    @Size(min = 1, max = 100, message = "产品名称长度必须在1-100字符之间")
    @UniqueProductName
    private String name;

    @NotBlank(message = "产品分类不能为空")
    @Size(min = 1, max = 50, message = "产品分类长度必须在1-50字符之间")
    private String category;

    @NotNull(message = "产品价格不能为空")
    @DecimalMin(value = "0.01", message = "产品价格必须大于0")
    @Digits(integer = 10, fraction = 2, message = "价格最多10位整数，2位小数")
    private BigDecimal price;

    @Size(max = 1000, message = "产品描述长度不能超过1000字符")
    private String description;

    @Size(max = 2000, message = "产品规格长度不能超过2000字符")
    private String specifications;

    @NotNull(message = "库存状态不能为空")
    private StockStatus stockStatus;

    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    private Integer stockQuantity;

    @Size(max = 500, message = "供应商信息长度不能超过500字符")
    private String supplierInfo;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSpecifications() {
        return specifications;
    }

    public void setSpecifications(String specifications) {
        this.specifications = specifications;
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getSupplierInfo() {
        return supplierInfo;
    }

    public void setSupplierInfo(String supplierInfo) {
        this.supplierInfo = supplierInfo;
    }
}
package com.example.productdisplay.validation;

import com.example.productdisplay.repository.ProductRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueProductNameValidator implements ConstraintValidator<UniqueProductName, String> {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void initialize(UniqueProductName constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String productName, ConstraintValidatorContext context) {
        if (productName == null || productName.trim().isEmpty()) {
            return true; // Let @NotBlank handle empty validation
        }

        // Check if product name already exists
        return !productRepository.existsByName(productName.trim());
    }
}
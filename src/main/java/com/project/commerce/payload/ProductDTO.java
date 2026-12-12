package com.project.commerce.payload;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long productId;
    @Size(min = 5)
    @NotBlank
    private String productName;
    private String image;
    @Size(min=10)
    @NotBlank
    private String description;
    @NotNull
    @PositiveOrZero
    private Integer quantity;
    @NotNull(message = "Price is required")
    @Positive
    private Double price;
    @NotNull
    @Positive
    private Double discount;
    private Double specialPrice;
}

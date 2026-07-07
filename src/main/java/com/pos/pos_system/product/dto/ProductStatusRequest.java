package com.pos.pos_system.product.dto;

import com.pos.pos_system.product.entity.ProductStatus;
import lombok.Data;

@Data
public class ProductStatusRequest {

    private ProductStatus status;

}
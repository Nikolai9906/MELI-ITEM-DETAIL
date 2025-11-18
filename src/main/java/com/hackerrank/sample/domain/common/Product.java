package com.hackerrank.sample.domain.common;
import lombok.*;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class Product {
    private String id;
    private String name;
    private Category category;
    private BigDecimal price;

}

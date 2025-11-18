package com.hackerrank.sample.presentation.common.controller;

import com.hackerrank.sample.application.config.annotations.ValidUUID;
import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.presentation.common.dto.ProductRequestDTO;
import com.hackerrank.sample.presentation.common.dto.ProductResponseDTO;
import com.hackerrank.sample.application.common.adapter.ProductAdapter;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.application.common.IProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller for managing Products.
 * Responsibility: HTTP mapping + DTO conversion.
 */
@RestController
@RequestMapping("/api/v1/products")
@AllArgsConstructor
public class ProductController {

    private final IProductService productService;

    @Operation(summary = "Crear un nuevo producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponseDTO.class)))
    })
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ProductResponseDTO> createNewProduct(@RequestBody @Valid ProductRequestDTO productRequestDTO) {
        Product product = ProductAdapter.toEntity(productRequestDTO);
        return ResponseEntity.ok(ProductAdapter.toDTO(productService.createProduct(product)));
    }


    @Operation(summary = "Eliminar un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto eliminado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponseDTO.class)))
    })
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<ProductResponseDTO> deleteProductById(
            @Valid @ValidUUID @PathVariable("id") String id) {
        Product product = productService.deleteProductById(id);
        return ResponseEntity.ok(ProductAdapter.toDTO(product));
    }

    @Operation(summary = "Obtener todos los productos con filtros opcionales y paginación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Productos obtenidos exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponseDTO.class))),
            @ApiResponse(responseCode = "204", description = "No hay productos disponibles")
    })
    @GetMapping(
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size ){
        List<Product> products = productService.getAllProducts(category, minPrice, maxPrice, page, size);
        return ResponseEntity.ok(products
                .stream()
                .map(ProductAdapter::toDTO)
                .toList());
    }

    @Operation(summary = "Obtener un producto por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto obtenido exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ProductResponseDTO> getProductById(
            @Valid @ValidUUID @PathVariable("id") String id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(ProductAdapter.toDTO(product));
    }
}

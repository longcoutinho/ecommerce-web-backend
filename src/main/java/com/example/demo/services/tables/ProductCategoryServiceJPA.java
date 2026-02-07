package com.example.demo.services.tables;

import com.example.demo.dtos.ProductCategoryDTO;
import com.example.demo.repositories.tables.ProductCategoryEntity;
import com.example.demo.repositories.tables.ProductCategoryRepositoryJPA;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductCategoryServiceJPA {
    @Autowired
    ProductCategoryRepositoryJPA productCategoryRepositoryJPA;

    public Object getAll() {
        return productCategoryRepositoryJPA.getAll();
    }

    public void create(ProductCategoryDTO params) {
        ProductCategoryEntity productEntity = new ProductCategoryEntity();
        productEntity.setName(params.getName());
        productEntity.setProductId(params.getProductId());
        productCategoryRepositoryJPA.save(productEntity);
    }

    public void save(ProductCategoryEntity productCategory) {
        productCategoryRepositoryJPA.save(productCategory);
    }

    public List<ProductCategoryEntity> findByProductId(Long productId) {
        return productCategoryRepositoryJPA.findByProductId(productId);
    }
}

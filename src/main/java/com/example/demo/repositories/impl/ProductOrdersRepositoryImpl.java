package com.example.demo.repositories.impl;

import com.example.demo.dtos.CardOrderResponse;
import com.example.demo.dtos.ProductOrderResponse;
import com.example.demo.dtos.RequestAllOrder;
import com.example.demo.repositories.CardOrderRepository;
import com.example.demo.repositories.ProductOrdersRepository;
import com.example.demo.repositories.tables.entities.FileEntity;
import com.example.demo.services.tables.FileServiceJPA;
import com.example.demo.services.tables.ResponseAllOrder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class ProductOrdersRepositoryImpl implements ProductOrdersRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    FileServiceJPA fileServiceJPA;

    @Override
    public ResponseAllOrder getListOrder(RequestAllOrder request) {
        String queryList =
                "select c.id as id, " +
                        "c.create_date as createDate, " +
                        "c.status as status, " +
                        "c.create_user as createUser, " +
                        "c.address as address, " +
                        "pc.name as categoriesName, " +
                        "p.name as productName, " +
                        "pd.image_list as imageList, " +
                        "c.price as price \n" +
                        "from product_orders c\n" +
                        "join product_category pc on pc.id = c.categories_id\n" +
                        "join product p on p.id = pc.product_id\n" +
                        "join product_detail pd on p.id = pd.product_id\n" +
                        "where (c.create_user = :create_user or :create_user is null) \n" +
                        "and c.status != 'PENDING' \n";
        if (request.getFromDate() != null && request.getToDate() != null) {
            queryList += "and c.create_date > :fromDate and c.create_date < :toDate \n";
        }
        if (request.getStatus() != null) {
            queryList += "and c.status = :status \n";
        }
        if (request.getTransId() != null) {
            queryList += "and c.id = :transId \n";
        }
        queryList += "order by c.create_date desc";

        Query query = entityManager.createNativeQuery(queryList);
        query.setParameter("create_user", request.getUsername());
        if (request.getFromDate() != null && request.getToDate() != null) {
            query.setParameter("fromDate", request.getFromDate());
            query.setParameter("toDate", request.getToDate());
        }
        if (request.getStatus() != null) {
            query.setParameter("status", request.getStatus());
        }
        if (request.getTransId() != null) {
            query.setParameter("transId", request.getTransId());
        }
        query.setFirstResult((request.getPage()) * request.getPageSize());
        query.setMaxResults(request.getPageSize());

        String queryTotal =
                "select count(1) as total \n" +
                        "from product_orders c\n" +
                        "join product_category pc on pc.id = c.categories_id\n" +
                        "join product p on p.id = pc.product_id\n" +
                        "where (c.create_user = :create_user or :create_user is null) \n" +
                        "and c.status != 'PENDING' \n";
        if (request.getFromDate() != null && request.getToDate() != null) {
            queryTotal += "and c.create_date > :fromDate and c.create_date < :toDate \n";
        }
        if (request.getStatus() != null) {
            queryTotal += "and c.status = :status \n";
        }
        if (request.getTransId() != null) {
            queryTotal += "and c.id = :transId \n";
        }
        Query query2 = entityManager.createNativeQuery(queryTotal);
        query2.setParameter("create_user", request.getUsername());
        if (request.getFromDate() != null && request.getToDate() != null) {
            query2.setParameter("fromDate", request.getFromDate());
            query2.setParameter("toDate", request.getToDate());
        }
        if (request.getStatus() != null) {
            query2.setParameter("status", request.getStatus());
        }
        if (request.getTransId() != null) {
            query2.setParameter("transId", request.getTransId());
        }
        // Mapping kết quả trả về thành List<Object[]>
        List<Map<String, Object>> results = query.unwrap(org.hibernate.query.NativeQuery.class)
                .setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
                .getResultList();
        List<Object> results2 = query2.getResultList();

        ResponseAllOrder response = new ResponseAllOrder();
        response.setListData(results.stream()
                .map(this::mapToProductOrder)
                .collect(Collectors.toList()));
        for (Object row : results2) {
            long count =  (long)row;
            response.setCount(count);
        }
        return response;
    }

    private CardOrderResponse mapToCardOrder(Map<String, Object> row) {
        CardOrderResponse res = new CardOrderResponse();
        res.setId((String)row.get("id"));
        res.setCurrency((String) row.get("currency"));
        res.setPrice((float) row.get("price"));
        res.setCreateDate((Date)row.get("createDate"));
        res.setStatus((String)row.get("status"));
        res.setCreateUser((String)row.get("createUser"));
        res.setIp((String)row.get("ip"));

        return res;
    }

    private ProductOrderResponse mapToProductOrder(Map<String, Object> row) {
        ProductOrderResponse res = new ProductOrderResponse();
        res.setId((String)row.get("id"));
        res.setCurrency((String) row.get("currency"));
        res.setPrice((float) row.get("price"));
        res.setCreateDate((Date)row.get("createDate"));
        res.setStatus((String)row.get("status"));
        res.setCreateUser((String)row.get("createUser"));
        res.setAddress((String)row.get("address"));
        res.setCategoriesName((String)row.get("categoriesName"));
        res.setProductName((String)row.get("productName"));
        res.setIp((String)row.get("ip"));
        String imageListStr = (String)row.get("imageList");
        if (!imageListStr.equals("")) {
            List<String> fileIdList = Arrays.asList(imageListStr.split(", "));
            List<String> imageList = new LinkedList<>();
            for(String fileId: fileIdList) {
                FileEntity fileEntity = fileServiceJPA.findById(Long.valueOf(fileId));
                imageList.add(fileEntity.getUrl());
            }
            res.setImageList(imageList);
        }
        return res;
    }
}

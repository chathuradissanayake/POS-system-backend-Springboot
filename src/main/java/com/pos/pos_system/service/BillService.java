package com.pos.pos_system.service;

import com.pos.pos_system.dto.*;
import com.pos.pos_system.entity.*;
import com.pos.pos_system.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BillService {

    private final BillRepository billRepo;
    private final ProductRepository productRepo;

    public BillService(BillRepository billRepo, ProductRepository productRepo) {
        this.billRepo = billRepo;
        this.productRepo = productRepo;
    }

    public Bill createBill(BillRequest request) {

        Bill bill = new Bill();
        List<BillItem> billItems = new ArrayList<>();
        double total = 0;

        for (BillItemRequest itemReq : request.getItems()) {

            Product product = productRepo.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException(
                        "Not enough stock for product: " + product.getName()
                );
            }

            BillItem item = new BillItem();
            item.setProduct(product);
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(product.getPrice());
            item.setBill(bill);

            product.setQuantity(
                    product.getQuantity() - itemReq.getQuantity()
            );

            total += product.getPrice() * itemReq.getQuantity();
            billItems.add(item);
        }

        bill.setItems(billItems);
        bill.setTotalAmount(total);

        return billRepo.save(bill);
    }
}
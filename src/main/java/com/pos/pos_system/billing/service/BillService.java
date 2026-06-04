package com.pos.pos_system.billing.service;

import com.pos.pos_system.billing.dto.BillItemRequest;
import com.pos.pos_system.billing.dto.BillRequest;
import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.billing.entity.BillItem;
import com.pos.pos_system.billing.repository.BillRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.product.repository.ProductRepository;
import com.pos.pos_system.product.entity.Product;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import com.pos.pos_system.auth.entity.User;

import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;

@Service
public class BillService {

    private final BillRepository billRepo;
    private final ProductRepository productRepo;

    public BillService(BillRepository billRepo, ProductRepository productRepo) {
        this.billRepo = billRepo;
        this.productRepo = productRepo;
    }

    private String generateInvoiceNumber(Company company) {

        return company.getCompanyId()
                + "-INV-"
                + System.currentTimeMillis();
    }

    @Transactional
    public Bill createBill(BillRequest request, User loggedInUser) {

        Company company = loggedInUser.getCompany();

        Bill bill = new Bill();
        List<BillItem> billItems = new ArrayList<>();
        double total = 0;

        for (BillItemRequest itemReq : request.getItems()) {

            Product product = productRepo.findById(itemReq.getProductId())
                    .filter(p -> p.getCompany().getId().equals(company.getId()))
                    .orElseThrow(() -> new RuntimeException("Invalid product for company"));


            if (!product.getCompany().getId().equals(company.getId())) {
                throw new RuntimeException("Product does not belong to this company");
            }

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
            productRepo.save(product);

            total += product.getPrice() * itemReq.getQuantity();
            billItems.add(item);
        }

        bill.setCompany(company);
        bill.setCashier(loggedInUser);
        bill.setInvoiceNumber(generateInvoiceNumber(company));
        bill.setItems(billItems);
        bill.setTotalAmount(total);
        bill.setCreatedAt(LocalDateTime.now());

        return billRepo.save(bill);
    }
}
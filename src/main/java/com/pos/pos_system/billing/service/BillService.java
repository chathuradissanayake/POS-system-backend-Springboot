package com.pos.pos_system.billing.service;

import com.pos.pos_system.billing.dto.BillItemRequest;
import com.pos.pos_system.billing.dto.BillRequest;
import com.pos.pos_system.billing.dto.response.*;
import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.billing.entity.BillItem;
import com.pos.pos_system.billing.repository.BillRepository;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.branch.repository.BranchRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.product.entity.ProductStatus;
import com.pos.pos_system.product.repository.ProductRepository;
import com.pos.pos_system.product.entity.Product;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import com.pos.pos_system.auth.entity.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;

@Service
public class BillService {

    private final BillRepository billRepo;
    private final ProductRepository productRepo;
    private final BranchRepository branchRepo;

    public BillService(BillRepository billRepo, ProductRepository productRepo, BranchRepository branchRepo) {
        this.billRepo = billRepo;
        this.productRepo = productRepo;
        this.branchRepo = branchRepo;
    }

    private String generateInvoiceNumber(Company company, Branch branch) {
        return company.getCompanyId()
                + "-" + branch.getBranchCode()
                + "-INV-"
                + System.currentTimeMillis();
    }

    @Transactional
    public Bill createBill(BillRequest request, User cashier) {

        Bill bill = new Bill();
        List<BillItem> items = new ArrayList<>();
        double total = 0;

        Company company = cashier.getCompany();
        Branch branch = cashier.getBranch();


        bill.setCompany(company);
        bill.setBranch(branch);
        bill.setCashier(cashier);

        for (BillItemRequest itemReq : request.getItems()) {

            Product product = productRepo.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // 🔒 SECURITY CHECK (VERY IMPORTANT)
            if (!product.getCompany().getId().equals(company.getId()) ||
                    !product.getBranch().getId().equals(branch.getId())) {

                throw new RuntimeException("Product does not belong to this branch");
            }

            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Not enough stock for: " + product.getName());
            }

            product.setQuantity(product.getQuantity() - itemReq.getQuantity());

            if(product.getQuantity() == 0){

                product.setStatus(
                        ProductStatus.OUT_OF_STOCK
                );

            }

            if (product.getQuantity() <= 0) {

                throw new RuntimeException(
                        "Product out of stock"
                );
            }



            productRepo.save(product);

            BillItem item = new BillItem();
            item.setProduct(product);
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(product.getPrice());
            item.setBill(bill);

            items.add(item);

            total += product.getPrice() * itemReq.getQuantity();
        }

        bill.setItems(items);
        bill.setTotalAmount(total);
        bill.setCreatedAt(LocalDateTime.now());

        bill.setInvoiceNumber(
                generateInvoiceNumber(company, branch)
        );

        return billRepo.save(bill);
    }



    public BillResponse toResponse(Bill bill) {

        BillResponse response = new BillResponse();

        response.setId(bill.getId());
        response.setInvoiceNumber(bill.getInvoiceNumber());
        response.setTotalAmount(bill.getTotalAmount());
        response.setCreatedAt(bill.getCreatedAt());

        response.setCompanyId(
                bill.getCompany().getCompanyId()
        );

        response.setBranchCode(
                bill.getBranch().getBranchCode()
        );

        CashierResponse cashier = new CashierResponse();

        cashier.setId(
                bill.getCashier().getId()
        );

        cashier.setName(
                bill.getCashier().getName()
        );

        cashier.setEmail(
                bill.getCashier().getEmail()
        );

        response.setCashier(cashier);

        List<BillItemResponse> items =
                bill.getItems()
                        .stream()
                        .map(item -> {

                            BillItemResponse itemResponse =
                                    new BillItemResponse();

                            itemResponse.setId(item.getId());

                            itemResponse.setQuantity(
                                    item.getQuantity()
                            );

                            itemResponse.setPrice(
                                    item.getPrice()
                            );

                            ProductSummaryResponse product =
                                    new ProductSummaryResponse();

                            product.setId(
                                    item.getProduct().getId()
                            );

                            product.setName(
                                    item.getProduct().getName()
                            );

                            product.setBarcode(
                                    item.getProduct().getBarcode()
                            );

                            product.setBrand(
                                    item.getProduct().getBrand()
                            );

                            itemResponse.setProduct(product);

                            return itemResponse;

                        })
                        .toList();

        response.setItems(items);

        return response;
    }


    public List<BillResponse> getBills(User user) {

        Company company = user.getCompany();

        return billRepo.findByCompanyOrderByCreatedAtDesc(company)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BillResponse getBillById(
            Long id,
            User user
    ) {

        Company company = user.getCompany();

        Bill bill = billRepo.findByIdAndCompany(
                        id,
                        company
                )
                .orElseThrow(() ->
                        new RuntimeException("Bill not found"));

        return toResponse(bill);
    }

    public BillResponse getBillByInvoice(
            String invoiceNumber,
            User user
    ) {

        Company company = user.getCompany();

        Bill bill = billRepo.findByInvoiceNumberAndCompany(
                        invoiceNumber,
                        company
                )
                .orElseThrow(() ->
                        new RuntimeException("Bill not found"));

        return toResponse(bill);
    }

    public List<BillResponse> getTodayBills(
            User user
    ) {

        Company company = user.getCompany();

        LocalDateTime start =
                LocalDate.now().atStartOfDay();

        LocalDateTime end =
                start.plusDays(1);

        return billRepo.findByCompanyAndCreatedAtBetween(
                        company,
                        start,
                        end
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BillResponse> getBillsByBranch(
            Long branchId,
            User user
    ) {

        Branch branch = branchRepo.findById(branchId)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        // Security check
        if (!branch.getCompany().getId()
                .equals(user.getCompany().getId())) {

            throw new RuntimeException(
                    "Unauthorized access to branch"
            );
        }

        return billRepo
                .findByBranchOrderByCreatedAtDesc(branch)
                .stream()
                .map(this::toResponse)
                .toList();
    }
}
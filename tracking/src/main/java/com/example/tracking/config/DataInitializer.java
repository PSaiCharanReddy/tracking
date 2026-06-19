package com.example.tracking.config;

import com.example.tracking.entity.*;
import com.example.tracking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final SalesTransactionRepository salesTransactionRepository;

    @Override
    public void run(String... args) {
        Store store1 = new Store();
        store1.setName("Downtown Store");
        store1.setLocation("123 Main St, Downtown");
        store1.setCode("DT001");
        store1.setContactNumber("555-0101");
        store1 = storeRepository.save(store1);

        Store store2 = new Store();
        store2.setName("Suburban Store");
        store2.setLocation("456 Oak Ave, Suburbs");
        store2.setCode("SB002");
        store2.setContactNumber("555-0102");
        store2 = storeRepository.save(store2);

        Store store3 = new Store();
        store3.setName("Airport Store");
        store3.setLocation("789 Airport Rd");
        store3.setCode("AP003");
        store3.setContactNumber("555-0103");
        store3 = storeRepository.save(store3);

        Product product1 = new Product();
        product1.setName("Fresh Sandwich");
        product1.setSku("SAND-001");
        product1.setShelfLifeHours(48);
        product1.setCategory("Ready-to-Eat");
        product1 = productRepository.save(product1);

        Product product2 = new Product();
        product2.setName("Fruit Salad");
        product2.setSku("FSAL-001");
        product2.setShelfLifeHours(24);
        product2.setCategory("Fresh Produce");
        product2 = productRepository.save(product2);

        Product product3 = new Product();
        product3.setName("Dairy Yogurt");
        product3.setSku("YOGT-001");
        product3.setShelfLifeHours(72);
        product3.setCategory("Dairy");
        product3 = productRepository.save(product3);

        LocalDateTime now = LocalDateTime.now();

        Inventory inv1 = new Inventory();
        inv1.setProduct(product1);
        inv1.setStore(store1);
        inv1.setQuantity(50);
        inv1.setManufacturedAt(now.minusHours(12));
        inv1.setExpiresAt(now.plusHours(36));
        inventoryRepository.save(inv1);

        Inventory inv2 = new Inventory();
        inv2.setProduct(product1);
        inv2.setStore(store2);
        inv2.setQuantity(150);
        inv2.setManufacturedAt(now.minusHours(6));
        inv2.setExpiresAt(now.plusHours(42));
        inventoryRepository.save(inv2);

        Inventory inv3 = new Inventory();
        inv3.setProduct(product1);
        inv3.setStore(store3);
        inv3.setQuantity(80);
        inv3.setManufacturedAt(now.minusHours(18));
        inv3.setExpiresAt(now.plusHours(30));
        inventoryRepository.save(inv3);

        Inventory inv4 = new Inventory();
        inv4.setProduct(product2);
        inv4.setStore(store1);
        inv4.setQuantity(40);
        inv4.setManufacturedAt(now.minusHours(8));
        inv4.setExpiresAt(now.plusHours(16));
        inventoryRepository.save(inv4);

        Inventory inv5 = new Inventory();
        inv5.setProduct(product2);
        inv5.setStore(store2);
        inv5.setQuantity(200);
        inv5.setManufacturedAt(now.minusHours(4));
        inv5.setExpiresAt(now.plusHours(20));
        inventoryRepository.save(inv5);

        Inventory inv6 = new Inventory();
        inv6.setProduct(product3);
        inv6.setStore(store1);
        inv6.setQuantity(30);
        inv6.setManufacturedAt(now.minusHours(24));
        inv6.setExpiresAt(now.plusHours(48));
        inventoryRepository.save(inv6);

        Inventory inv7 = new Inventory();
        inv7.setProduct(product3);
        inv7.setStore(store3);
        inv7.setQuantity(100);
        inv7.setManufacturedAt(now.minusHours(20));
        inv7.setExpiresAt(now.plusHours(52));
        inventoryRepository.save(inv7);

        for (int i = 0; i < 7; i++) {
            SalesTransaction sale = new SalesTransaction();
            sale.setStore(store1);
            sale.setProduct(product1);
            sale.setQuantitySold(15 + (i * 2));
            sale.setSoldAt(now.minusDays(6 - i).plusHours(i * 2));
            salesTransactionRepository.save(sale);
        }

        for (int i = 0; i < 7; i++) {
            SalesTransaction sale = new SalesTransaction();
            sale.setStore(store2);
            sale.setProduct(product1);
            sale.setQuantitySold(5 + i);
            sale.setSoldAt(now.minusDays(6 - i).plusHours(i + 3));
            salesTransactionRepository.save(sale);
        }

        for (int i = 0; i < 7; i++) {
            SalesTransaction sale = new SalesTransaction();
            sale.setStore(store3);
            sale.setProduct(product1);
            sale.setQuantitySold(20 + (i * 3));
            sale.setSoldAt(now.minusDays(6 - i).plusHours(i + 1));
            salesTransactionRepository.save(sale);
        }

        for (int i = 0; i < 5; i++) {
            SalesTransaction sale = new SalesTransaction();
            sale.setStore(store1);
            sale.setProduct(product2);
            sale.setQuantitySold(10 + (i * 2));
            sale.setSoldAt(now.minusDays(4 - i).plusHours(i + 2));
            salesTransactionRepository.save(sale);
        }

        System.out.println("Sample data initialized successfully!");
    }
}

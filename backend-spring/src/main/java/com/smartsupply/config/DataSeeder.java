package com.smartsupply.config;

import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final WarehouseRepository warehouseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final SaleRepository saleRepository;
    private final StockMovementRepository movementRepository;
    private final ReorderAlertRepository alertRepository;
    private final PurchaseOrderRepository poRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${smartsupply.seed.enabled:true}")
    private boolean seedEnabled;

    public DataSeeder(
        UserRepository userRepository,
        WarehouseRepository warehouseRepository,
        SupplierRepository supplierRepository,
        ProductRepository productRepository,
        InventoryRepository inventoryRepository,
        SaleRepository saleRepository,
        StockMovementRepository movementRepository,
        ReorderAlertRepository alertRepository,
        PurchaseOrderRepository poRepository,
        AuditLogRepository auditLogRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.warehouseRepository = warehouseRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.saleRepository = saleRepository;
        this.movementRepository = movementRepository;
        this.alertRepository = alertRepository;
        this.poRepository = poRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }
        log.info("Seeding SmartSupply AI enterprise dataset (Users, Warehouses, Suppliers, 14 SKUs, 180-day sales history)...");

        // 1. Seed Role-Based Users
        User admin = createUser("Aarav Kulkarni", "admin@smartsupply.ai", "+91 98220 11001", "admin123", Role.ADMIN);
        createUser("Priya Deshmukh", "manager@smartsupply.ai", "+91 98220 22002", "manager123", Role.MANAGER);
        createUser("Rohan Patil", "staff@smartsupply.ai", "+91 98220 33003", "staff123", Role.STAFF);

        // 2. Seed Multi-Warehouse Network
        Warehouse whPun = createWarehouse("WH-PUN-01", "Pune Central Distribution Hub", "Chakan MIDC, Pune, MH", 12000, "Vikram Joshi");
        Warehouse whMum = createWarehouse("WH-MUM-02", "Mumbai West Logistics Center", "Bhiwandi Logistics Park, MH", 15000, "Neha Sawant");
        Warehouse whBlr = createWarehouse("WH-BLR-03", "Bengaluru South Fulfillment Hub", "Peenya Industrial Area, KA", 10000, "Karthik Rao");
        List<Warehouse> warehouses = List.of(whPun, whMum, whBlr);

        // 3. Seed Suppliers
        Supplier sup1 = createSupplier("SUP-101", "Apex Electronics Distribution", "Rajesh Mehta", "orders@apexelectronics.in", "+91 20 2745 1100", "Pimpri, Pune", 5, 5.2, 96.5);
        Supplier sup2 = createSupplier("SUP-102", "NovaTech Peripherals Pvt Ltd", "Sneha Iyer", "supply@novatech.co.in", "+91 22 4091 2200", "Andheri East, Mumbai", 7, 6.8, 94.2);
        Supplier sup3 = createSupplier("SUP-103", "Horizon Workspace Solutions", "Amit Verma", "b2b@horizonworkspace.in", "+91 80 4123 3300", "Electronic City, Bengaluru", 6, 6.4, 92.8);
        Supplier sup4 = createSupplier("SUP-104", "SonicWave Audio Systems", "Meera Nair", "dispatch@sonicwave.in", "+91 22 4982 4400", "Lower Parel, Mumbai", 8, 8.5, 91.0);
        Supplier sup5 = createSupplier("SUP-105", "PaperCraft Commercial Supply", "Suresh Pawar", "sales@papercraft.in", "+91 20 2567 5500", "Hadapsar, Pune", 4, 4.1, 98.1);
        Supplier sup6 = createSupplier("SUP-106", "ByteVault Storage Technologies", "Divya Menon", "channels@bytevault.in", "+91 80 4789 6600", "Whitefield, Bengaluru", 9, 9.2, 89.5);

        // 4. Seed 14 Products (12 mature + 2 brand-new Cold-Start SKUs)
        record ProductSpec(String sku, String name, String cat, double cost, double price, int rop, int safety, Supplier sup, int qtyPun, int qtyMum, int qtyBlr, double baseDaily, double amp, int histDays) {}
        List<ProductSpec> specs = List.of(
            new ProductSpec("SKU-1001", "Wireless Optical Mouse", "Electronics", 520, 899, 95, 35, sup1, 32, 24, 18, 14.0, 0.25, 180),
            new ProductSpec("SKU-1002", "USB-C Multiport Hub", "Electronics", 1450, 2299, 75, 25, sup1, 20, 15, 12, 9.2, 0.22, 180),
            new ProductSpec("SKU-1003", "Mechanical RGB Keyboard", "Electronics", 2400, 3899, 60, 20, sup2, 54, 42, 30, 6.8, 0.28, 180),
            new ProductSpec("SKU-1004", "4K HDMI Braided Cable", "Accessories", 210, 499, 110, 40, sup2, 95, 78, 62, 17.5, 0.16, 180),
            new ProductSpec("SKU-1005", "27-Inch IPS Monitor", "Electronics", 11800, 16999, 32, 12, sup1, 10, 8, 6, 3.6, 0.30, 180),
            new ProductSpec("SKU-1006", "Noise-Cancelling Headset", "Audio", 3200, 5499, 65, 22, sup4, 18, 14, 10, 7.4, 0.27, 180),
            new ProductSpec("SKU-1007", "Ergonomic Laptop Stand", "Workspace", 890, 1599, 80, 28, sup3, 62, 48, 40, 10.8, 0.20, 180),
            new ProductSpec("SKU-1008", "A5 Hardcover Notebook", "Stationery", 110, 249, 130, 45, sup5, 140, 110, 95, 24.0, 0.18, 180),
            new ProductSpec("SKU-1009", "Modular Desk Organizer", "Workspace", 420, 799, 85, 30, sup3, 22, 18, 14, 11.8, 0.22, 180),
            new ProductSpec("SKU-1010", "1080p Autofocus Webcam", "Electronics", 1650, 2799, 65, 20, sup2, 44, 36, 28, 8.2, 0.24, 180),
            new ProductSpec("SKU-1011", "65W GaN Fast Charger", "Accessories", 1150, 1999, 105, 35, sup1, 28, 22, 15, 15.6, 0.21, 180),
            new ProductSpec("SKU-1012", "1TB NVMe External SSD", "Storage", 5400, 8499, 55, 18, sup6, 38, 30, 24, 5.4, 0.26, 180),
            // Cold-Start newly launched SKUs (<14 days history) to demonstrate Stage 1 Sec 5.3 fallback
            new ProductSpec("SKU-1013", "Smart Thunderbolt 4 Dock", "Electronics", 6800, 10499, 30, 12, sup1, 14, 8, 5, 6.0, 0.15, 6),
            new ProductSpec("SKU-1014", "Bluetooth Studio Soundbar", "Audio", 4200, 6999, 35, 14, sup4, 24, 16, 12, 5.5, 0.18, 5)
        );

        Random rng = new Random(42L);
        LocalDate today = LocalDate.now();
        List<Sale> allSales = new ArrayList<>();
        List<Product> savedProducts = new ArrayList<>();
        String[] channels = {"STORE", "ONLINE", "B2B"};

        int saleSeq = 10000;
        for (ProductSpec sp : specs) {
            Product p = new Product();
            p.setSku(sp.sku());
            p.setName(sp.name());
            p.setCategory(sp.cat());
            p.setDescription("Enterprise catalog item supplied by " + sp.sup().getName());
            p.setUnitCost(BigDecimal.valueOf(sp.cost()));
            p.setUnitPrice(BigDecimal.valueOf(sp.price()));
            p.setReorderLevel(sp.rop());
            p.setSafetyStock(sp.safety());
            p.setReviewPeriodDays(7);
            p.setSupplier(sp.sup());
            p.setManagedBy(admin);
            p.setActive(true);
            Product saved = productRepository.save(p);
            savedProducts.add(saved);

            saveInventory(saved, whPun, sp.qtyPun());
            saveInventory(saved, whMum, sp.qtyMum());
            saveInventory(saved, whBlr, sp.qtyBlr());

            // Generate realistic daily historical sales
            LocalDate start = today.minusDays(sp.histDays());
            for (int d = 0; d < sp.histDays(); d++) {
                LocalDate dt = start.plusDays(d);
                int dow = dt.getDayOfWeek().getValue();
                int doy = dt.getDayOfYear();
                double trend = 1.0 + (0.0008 * d);
                double wk = (dow == 5 || dow == 6) ? 1.24 : (dow == 1 ? 0.86 : 1.0);
                double season = 1.0 + sp.amp() * Math.sin(2.0 * Math.PI * (doy - 220) / 365.0);
                double mean = sp.baseDaily() * trend * wk * season;
                double noisy = mean + rng.nextGaussian() * Math.max(0.8, mean * 0.14);
                int qty = Math.max(1, (int) Math.round(noisy));

                // Inject realistic promotional spikes for anomaly detection demo
                if (sp.histDays() >= 60 && (d == sp.histDays() - 18 || d == sp.histDays() - 52) && rng.nextDouble() < 0.45) {
                    qty = (int) Math.round(qty * 2.9);
                }

                Warehouse wh = warehouses.get(d % 3);
                Sale s = new Sale();
                s.setSaleCode("SAL-" + (++saleSeq));
                s.setProduct(saved);
                s.setWarehouse(wh);
                s.setQuantitySold(qty);
                s.setUnitPrice(saved.getUnitPrice());
                s.setTotalAmount(saved.getUnitPrice().multiply(BigDecimal.valueOf(qty)));
                s.setSaleDate(dt);
                s.setChannel(channels[d % channels.length]);
                s.setRecordedBy("staff@smartsupply.ai");
                allSales.add(s);
            }

            // Create initial Reorder Alert for items below reorder level
            int totalQty = sp.qtyPun() + sp.qtyMum() + sp.qtyBlr();
            if (totalQty <= sp.rop()) {
                int lead = sp.sup().getLeadTimeDays();
                int recQty = Math.max(20, (int) Math.ceil(sp.baseDaily() * (lead + 7) + sp.safety() - totalQty));
                ReorderAlert alert = new ReorderAlert();
                alert.setProduct(saved);
                alert.setWarehouse(whPun);
                alert.setCurrentQty(totalQty);
                alert.setReorderLevel(sp.rop());
                alert.setDynamicRop(sp.rop());
                alert.setPredictedDemand(Math.round(sp.baseDaily() * 30.0 * 10.0) / 10.0);
                alert.setRecommendedQty(recQty);
                alert.setPriority(totalQty < sp.rop() * 0.65 ? "CRITICAL" : "HIGH");
                alert.setStatus("PENDING");
                alert.setReason(String.format("Current stock (%d) <= Reorder Level (%d). Run AI Forecast to refine dynamic ROP.", totalQty, sp.rop()));
                alertRepository.save(alert);
            }
        }
        saleRepository.saveAll(allSales);

        // 5. Seed Sample Purchase Orders
        Product mouse = savedProducts.get(0);
        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber("PO-2026-1001");
        po.setSupplier(sup1);
        po.setWarehouse(whPun);
        po.setStatus("ORDERED");
        po.setExpectedDeliveryDate(today.plusDays(4));
        po.setCreatedBy("manager@smartsupply.ai");
        po.setApprovedBy("admin@smartsupply.ai");
        po.setNotes("Scheduled replenishment batch for Q4 demand");
        PurchaseOrderItem item = new PurchaseOrderItem();
        item.setPurchaseOrder(po);
        item.setProduct(mouse);
        item.setOrderedQty(150);
        item.setReceivedQty(0);
        item.setUnitCost(mouse.getUnitCost());
        item.setLineTotal(mouse.getUnitCost().multiply(BigDecimal.valueOf(150)));
        po.getItems().add(item);
        po.setTotalAmount(item.getLineTotal());
        poRepository.save(po);

        // 6. Seed Opening Ledger Movements & Audit Log
        StockMovement m = new StockMovement();
        m.setProduct(mouse);
        m.setWarehouse(whPun);
        m.setMovementType("RESTOCK");
        m.setQuantityDelta(120);
        m.setBalanceAfter(32);
        m.setReferenceCode("INIT-SEED");
        m.setNotes("Initial warehouse opening inventory sync");
        m.setPerformedBy("admin@smartsupply.ai");
        movementRepository.save(m);

        AuditLog al = new AuditLog();
        al.setActorEmail("system@smartsupply.ai");
        al.setActorRole("SYSTEM");
        al.setAction("SYSTEM_INITIALIZED");
        al.setEntityType("DATABASE");
        al.setEntityId("SEED-V2");
        al.setDetails("Initialized 3 warehouses, 6 suppliers, 14 SKUs (including 2 cold-start), and " + allSales.size() + " historical sales transactions.");
        auditLogRepository.save(al);

        log.info("Seed complete: {} sales records created.", allSales.size());
    }

    private User createUser(String name, String email, String phone, String rawPwd, Role role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPasswordHash(passwordEncoder.encode(rawPwd));
        u.setRole(role);
        u.setActive(true);
        return userRepository.save(u);
    }

    private Warehouse createWarehouse(String code, String name, String loc, int cap, String mgr) {
        Warehouse w = new Warehouse();
        w.setCode(code);
        w.setName(name);
        w.setLocation(loc);
        w.setCapacityUnits(cap);
        w.setManagerName(mgr);
        w.setActive(true);
        return warehouseRepository.save(w);
    }

    private Supplier createSupplier(String code, String name, String contact, String email, String phone, String addr, int lead, double actualLead, double reliability) {
        Supplier s = new Supplier();
        s.setSupplierCode(code);
        s.setName(name);
        s.setContactPerson(contact);
        s.setContactEmail(email);
        s.setPhone(phone);
        s.setAddress(addr);
        s.setLeadTimeDays(lead);
        s.setAvgActualLeadTimeDays(actualLead);
        s.setReliabilityScore(reliability);
        s.setActive(true);
        return supplierRepository.save(s);
    }

    private void saveInventory(Product p, Warehouse w, int qty) {
        Inventory i = new Inventory();
        i.setProduct(p);
        i.setWarehouse(w);
        i.setAvailableQty(qty);
        inventoryRepository.save(i);
    }
}

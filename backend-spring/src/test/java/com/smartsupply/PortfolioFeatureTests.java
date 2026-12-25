package com.smartsupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartsupply.entity.Inventory;
import com.smartsupply.repository.InventoryRepository;
import com.smartsupply.service.AlertStreamService;
import com.smartsupply.service.InventoryService;
import com.smartsupply.service.MlClientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb_features;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.cache.type=caffeine",
    "smartsupply.ml.base-url=http://localhost:19999",
    "smartsupply.seed.enabled=true"
})
class PortfolioFeatureTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private InventoryRepository inventoryRepository;
    @Autowired private InventoryService inventoryService;
    @Autowired private MlClientService mlClientService;
    @Autowired private AlertStreamService alertStreamService;

    private String loginAsAdmin() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "email", "admin@smartsupply.ai",
                    "password", "admin123"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        Map<?, ?> body = objectMapper.readValue(res.getResponse().getContentAsString(), Map.class);
        return String.valueOf(body.get("token"));
    }

    @Test
    void testInventoryPaginationAndDtoValidation() throws Exception {
        String token = loginAsAdmin();

        mockMvc.perform(get("/api/v1/inventory/paged?page=0&size=5")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(5))
            .andExpect(jsonPath("$.totalElements").value(42));

        mockMvc.perform(post("/api/v1/inventory/adjust")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.productId").exists())
            .andExpect(jsonPath("$.fieldErrors.warehouseId").exists())
            .andExpect(jsonPath("$.fieldErrors.quantityDelta").exists());
    }

    @Test
    void testConcurrentStockDeductionPreventsOverselling() throws Exception {
        Inventory inv = inventoryRepository.findAll().get(0);
        Long productId = inv.getProduct().getId();
        Long warehouseId = inv.getWarehouse().getId();
        int originalQty = inv.getAvailableQty();

        inv.setAvailableQty(5);
        inventoryRepository.saveAndFlush(inv);

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger rejectedCount = new AtomicInteger(0);

        try {
            for (int i = 0; i < threads; i++) {
                pool.submit(() -> {
                    try {
                        startGate.await();
                        inventoryService.adjustStock(productId, warehouseId, -3, "SALE", "Concurrency test", "admin@smartsupply.ai");
                        successCount.incrementAndGet();
                    } catch (Exception ex) {
                        rejectedCount.incrementAndGet();
                    } finally {
                        doneGate.countDown();
                    }
                });
            }

            startGate.countDown();
            doneGate.await();

            Inventory after = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId).orElseThrow();

            assertThat(successCount.get()).isEqualTo(1);
            assertThat(rejectedCount.get()).isEqualTo(threads - 1);
            assertThat(after.getAvailableQty()).isEqualTo(2);
        } finally {
            pool.shutdownNow();
            Inventory restore = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId).orElseThrow();
            restore.setAvailableQty(originalQty);
            inventoryRepository.saveAndFlush(restore);
        }
    }

    @Test
    void testResilience4jFallbackWhenMlServiceIsUnreachable() {
        Map<String, Object> health = mlClientService.checkHealth();
        assertThat(health.get("status")).isEqualTo("DEGRADED_FALLBACK");

        Map<String, Object> payload = Map.of(
            "product_id", 1L,
            "sku", "TEST-SKU",
            "horizon_days", 30,
            "current_stock", 20,
            "lead_time_days", 7,
            "review_period_days", 7,
            "base_safety_stock", 15,
            "category_avg_daily_demand", 5.0,
            "historical_sales", List.of(
                Map.of("sale_date", "2026-12-01", "quantity", 6.0),
                Map.of("sale_date", "2026-12-02", "quantity", 8.0),
                Map.of("sale_date", "2026-12-03", "quantity", 7.0)
            )
        );

        Map<String, Object> forecast = mlClientService.requestForecast(payload);
        assertThat(forecast.get("model_used")).isEqualTo("Resilience4j-MovingAverage-Fallback");
        assertThat(((Number) forecast.get("predicted_daily_demand")).doubleValue()).isEqualTo(7.0);
        assertThat(forecast.get("reorder_decision")).isNotNull();
    }

    @Test
    void testSseRealTimeEventStreamSubscribeAndPublish() {
        SseEmitter emitter = alertStreamService.subscribe();
        assertThat(alertStreamService.getActiveSubscribers()).isGreaterThanOrEqualTo(1);

        alertStreamService.publishEvent("LOW_STOCK_ALERT", Map.of(
            "sku", "SKU-001",
            "currentQty", 5,
            "dynamicRop", 20
        ));
        emitter.complete();
    }
}
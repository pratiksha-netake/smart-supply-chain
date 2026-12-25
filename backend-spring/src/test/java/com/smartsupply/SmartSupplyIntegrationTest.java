package com.smartsupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.cache.type=caffeine",
    "smartsupply.seed.enabled=true"
})
class SmartSupplyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAs(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andReturn();
        Map<?, ?> body = objectMapper.readValue(res.getResponse().getContentAsString(), Map.class);
        return String.valueOf(body.get("token"));
    }

    @Test
    void testRbacEnforcementAndDashboard() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard/summary"))
            .andExpect(status().isForbidden());

        String staffToken = loginAs("staff@smartsupply.ai", "staff123");
        mockMvc.perform(get("/api/v1/dashboard/summary").header("Authorization", "Bearer " + staffToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalProducts").value(14))
            .andExpect(jsonPath("$.totalWarehouses").value(3));

        mockMvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + staffToken))
            .andExpect(status().isForbidden());

        String adminToken = loginAs("admin@smartsupply.ai", "admin123");
        mockMvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].email").isNotEmpty());
    }

    @Test
    void testSaleDeductsStockAndWarehouseTransfer() throws Exception {
        String adminToken = loginAs("admin@smartsupply.ai", "admin123");

        MvcResult saleRes = mockMvc.perform(post("/api/v1/sales")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "productId", 1,
                    "warehouseId", 1,
                    "quantitySold", 2,
                    "channel", "ONLINE"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.saleCode").isNotEmpty())
            .andReturn();

        assertThat(saleRes.getResponse().getContentAsString()).contains("remainingWarehouseStock");

        mockMvc.perform(post("/api/v1/warehouses/transfer")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "productId", 1,
                    "fromWarehouseId", 1,
                    "toWarehouseId", 2,
                    "quantity", 3,
                    "notes", "Rebalance test"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.referenceCode").isNotEmpty());
    }

    @Test
    void testAlertToPoAndGrnLifecycle() throws Exception {
        String managerToken = loginAs("manager@smartsupply.ai", "manager123");

        MvcResult alertsRes = mockMvc.perform(get("/api/v1/alerts?status=PENDING")
                .header("Authorization", "Bearer " + managerToken))
            .andExpect(status().isOk())
            .andReturn();

        var alerts = objectMapper.readValue(alertsRes.getResponse().getContentAsString(), java.util.List.class);
        assertThat(alerts).isNotEmpty();
        Map<?, ?> firstAlert = (Map<?, ?>) alerts.get(0);
        Object alertId = firstAlert.get("id");

        MvcResult poRes = mockMvc.perform(post("/api/v1/alerts/" + alertId + "/create-po")
                .header("Authorization", "Bearer " + managerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ORDERED"))
            .andReturn();

        Map<?, ?> po = objectMapper.readValue(poRes.getResponse().getContentAsString(), Map.class);
        Object poId = po.get("id");

        mockMvc.perform(post("/api/v1/purchase-orders/" + poId + "/receive")
                .header("Authorization", "Bearer " + managerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RECEIVED"));
    }
}
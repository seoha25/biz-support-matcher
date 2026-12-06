package com.bizsupportmatcher.backend.reference.internal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ReferenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getTopLevelRegions() throws Exception {
        mockMvc.perform(get("/api/reference/regions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test
    void getChildRegions() throws Exception {
        Short parentId = 1;

        mockMvc.perform(get("/api/reference/regions/{parentId}/children", parentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test
    void getTargetTypes() throws Exception {
        mockMvc.perform(get("/api/reference/target-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].targetTypeId").value(1))
                .andExpect(jsonPath("$[0].code").value("SMALL_BUSINESS"))
                .andExpect(jsonPath("$[0].name").value("소상공인"));
    }

    @Test
    void getSupportCategories() throws Exception {
        mockMvc.perform(get("/api/reference/support-categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].supportCategoryId").value(1))
                .andExpect(jsonPath("$[0].code").value("MANAGEMENT"))
                .andExpect(jsonPath("$[0].name").value("경영"));
    }
}
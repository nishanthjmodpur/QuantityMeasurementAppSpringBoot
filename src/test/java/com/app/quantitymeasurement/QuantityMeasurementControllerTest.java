package com.app.quantitymeasurement;


import com.app.quantitymeasurement.config.SecurityConfig;
import com.app.quantitymeasurement.controller.QuantityMeasurementController;
import com.app.quantitymeasurement.model.QuantityDTO;
import com.app.quantitymeasurement.model.QuantityInputDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuantityMeasurementController.class)
@Import(SecurityConfig.class)
class QuantityMeasurementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IQuantityMeasurementService service;

    @Test
    void testCompareQuantities() throws Exception {
        QuantityMeasurementDTO responseDTO = new QuantityMeasurementDTO();
        responseDTO.setThisValue(1.0);
        responseDTO.setThisUnit("FEET");
        responseDTO.setThisMeasurementType("LengthUnit");
        responseDTO.setThatValue(12.0);
        responseDTO.setThatUnit("INCHES");
        responseDTO.setThatMeasurementType("LengthUnit");
        responseDTO.setOperation("compare");
        responseDTO.setResultString("true");

        when(service.compareQuantities(any(), any())).thenReturn(responseDTO);

        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");

        mockMvc.perform(post("/api/v1/quantities/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultString").value("true"))
                .andExpect(jsonPath("$.operation").value("compare"));
    }

    @Test
    void testConvertQuantity() throws Exception {
        QuantityMeasurementDTO responseDTO = new QuantityMeasurementDTO();
        responseDTO.setThisValue(1.0);
        responseDTO.setThisUnit("FEET");
        responseDTO.setThisMeasurementType("LengthUnit");
        responseDTO.setThatValue(0.0);
        responseDTO.setThatUnit("INCHES");
        responseDTO.setThatMeasurementType("LengthUnit");
        responseDTO.setOperation("convert");
        responseDTO.setResultValue(12.0);

        when(service.convertQuantity(any(), any())).thenReturn(responseDTO);

        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 0.0, "INCHES", "LengthUnit");

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultValue").value(12.0))
                .andExpect(jsonPath("$.operation").value("convert"));
    }

    @Test
    void testAddQuantities() throws Exception {
        QuantityMeasurementDTO responseDTO = new QuantityMeasurementDTO();
        responseDTO.setThisValue(1.0);
        responseDTO.setThisUnit("FEET");
        responseDTO.setThisMeasurementType("LengthUnit");
        responseDTO.setThatValue(12.0);
        responseDTO.setThatUnit("INCHES");
        responseDTO.setThatMeasurementType("LengthUnit");
        responseDTO.setOperation("add");
        responseDTO.setResultValue(2.0);
        responseDTO.setResultUnit("FEET");
        responseDTO.setResultMeasurementType("LengthUnit");

        when(service.addQuantities(any(), any())).thenReturn(responseDTO);

        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");

        mockMvc.perform(post("/api/v1/quantities/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultValue").value(2.0))
                .andExpect(jsonPath("$.resultUnit").value("FEET"));
    }

    @Test
    void testGetOperationHistory() throws Exception {
        QuantityMeasurementDTO dto = new QuantityMeasurementDTO();
        dto.setOperation("compare");
        dto.setThisValue(1.0);
        dto.setThisUnit("FEET");
        dto.setThisMeasurementType("LengthUnit");

        when(service.getOperationHistory("compare")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/quantities/history/operation/COMPARE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].operation").value("compare"));
    }

    @Test
    void testGetMeasurementsByType() throws Exception {
        QuantityMeasurementDTO dto = new QuantityMeasurementDTO();
        dto.setThisMeasurementType("LengthUnit");
        dto.setOperation("compare");

        when(service.getMeasurementsByType("LengthUnit")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/quantities/history/type/LengthUnit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].thisMeasurementType").value("LengthUnit"));
    }

    @Test
    void testGetOperationCount() throws Exception {
        when(service.getOperationCount("compare")).thenReturn(5L);

        mockMvc.perform(get("/api/v1/quantities/count/COMPARE"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }

    @Test
    void testGetErrorHistory() throws Exception {
        QuantityMeasurementDTO dto = new QuantityMeasurementDTO();
        dto.setError(true);
        dto.setErrorMessage("Test error");
        dto.setOperation("add");

        when(service.getErrorHistory()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/quantities/history/errored"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].error").value(true))
                .andExpect(jsonPath("$[0].errorMessage").value("Test error"));
    }

    private QuantityInputDTO createInput(double thisValue, String thisUnit, String thisType,
                                         double thatValue, String thatUnit, String thatType) {
        QuantityInputDTO input = new QuantityInputDTO();
        QuantityDTO thisDTO = new QuantityDTO();
        thisDTO.setValue(thisValue);
        thisDTO.setUnit(thisUnit);
        thisDTO.setMeasurementType(thisType);
        QuantityDTO thatDTO = new QuantityDTO();
        thatDTO.setValue(thatValue);
        thatDTO.setUnit(thatUnit);
        thatDTO.setMeasurementType(thatType);
        input.setThisQuantityDTO(thisDTO);
        input.setThatQuantityDTO(thatDTO);
        return input;
    }
}
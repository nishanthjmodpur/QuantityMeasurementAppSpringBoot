package com.app.quantitymeasurement;

import com.app.quantitymeasurement.model.QuantityDTO;
import com.app.quantitymeasurement.model.QuantityInputDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuantitymeasurementApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port + "/api/v1/quantities";
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testCompareEqualQuantities() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/compare", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("true", response.getBody().getResultString());
        assertEquals("compare", response.getBody().getOperation());
    }

    @Test
    void testCompareUnequalQuantities() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 1.0, "INCHES", "LengthUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/compare", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("false", response.getBody().getResultString());
    }

    @Test
    void testConvertFeetToInches() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 0.0, "INCHES", "LengthUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/convert", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(12.0, response.getBody().getResultValue(), 0.01);
        assertEquals("convert", response.getBody().getOperation());
    }

    @Test
    void testAddQuantities() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/add", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2.0, response.getBody().getResultValue(), 0.01);
        assertEquals("FEET", response.getBody().getResultUnit());
        assertEquals("LengthUnit", response.getBody().getResultMeasurementType());
    }

    @Test
    void testSubtractQuantities() {
        QuantityInputDTO input = createInput(2.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/subtract", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1.0, response.getBody().getResultValue(), 0.01);
    }

    @Test
    void testAddIncompatibleMeasurementTypes() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 1.0, "KILOGRAM", "WeightUnit");

        ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl() + "/add", input, Map.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().get("message").toString().contains("Cannot perform arithmetic"));
    }

    @Test
    void testGetOperationHistory() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");
        restTemplate.postForEntity(baseUrl() + "/compare", input, QuantityMeasurementDTO.class);

        ResponseEntity<QuantityMeasurementDTO[]> response = restTemplate.getForEntity(
                baseUrl() + "/history/operation/COMPARE", QuantityMeasurementDTO[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);
    }

    @Test
    void testGetMeasurementsByType() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");
        restTemplate.postForEntity(baseUrl() + "/compare", input, QuantityMeasurementDTO.class);

        ResponseEntity<QuantityMeasurementDTO[]> response = restTemplate.getForEntity(
                baseUrl() + "/history/type/LengthUnit", QuantityMeasurementDTO[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);
    }

    @Test
    void testGetOperationCount() {
        QuantityInputDTO input = createInput(1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit");
        restTemplate.postForEntity(baseUrl() + "/compare", input, QuantityMeasurementDTO.class);

        ResponseEntity<Long> response = restTemplate.getForEntity(
                baseUrl() + "/count/COMPARE", Long.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() >= 1);
    }

    @Test
    void testGetErrorHistory() {
        QuantityInputDTO errorInput = createInput(1.0, "FEET", "LengthUnit", 1.0, "KILOGRAM", "WeightUnit");
        restTemplate.postForEntity(baseUrl() + "/add", errorInput, Map.class);

        ResponseEntity<QuantityMeasurementDTO[]> response = restTemplate.getForEntity(
                baseUrl() + "/history/errored", QuantityMeasurementDTO[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);
    }

    @Test
    void testVolumeConversion() {
        QuantityInputDTO input = createInput(1.0, "GALLON", "VolumeUnit", 0.0, "LITRE", "VolumeUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/convert", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3.78541, response.getBody().getResultValue(), 0.01);
    }

    @Test
    void testWeightAddition() {
        QuantityInputDTO input = createInput(1.0, "KILOGRAM", "WeightUnit", 1000.0, "GRAM", "WeightUnit");

        ResponseEntity<QuantityMeasurementDTO> response = restTemplate.postForEntity(
                baseUrl() + "/add", input, QuantityMeasurementDTO.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2.0, response.getBody().getResultValue(), 0.01);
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
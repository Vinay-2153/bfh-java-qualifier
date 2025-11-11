package com.vinay.bfh.service;

import com.vinay.bfh.model.WebhookResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void init() {
        try {
            runProcess();
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void runProcess() {
        // Step 1 — Generate Webhook and Token
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("name", "Vinay Kumar C V");
        requestBody.put("regNo", "U25UV22T029079");
        requestBody.put("email", "vinay.k.c@campusuvce.in");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<WebhookResponse> response =
                restTemplate.postForEntity(generateUrl, entity, WebhookResponse.class);

        WebhookResponse body = response.getBody();
        if (body == null) {
            throw new RuntimeException("⚠️ No response from webhook API");
        }

        String webhookUrl = body.getWebhook();
        String token = body.getAccessToken();

        System.out.println("✅ Webhook URL: " + webhookUrl);
        System.out.println("✅ Access Token: " + token);

        // Step 2 — Prepare SQL query (Question 1)
        String finalQuery =
                "SELECT p.AMOUNT AS SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                "d.DEPARTMENT_NAME " +
                "FROM PAYMENTS p " +
                "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                "ORDER BY p.AMOUNT DESC LIMIT 1;";

        Map<String, Object> sqlPayload = new HashMap<>();
        sqlPayload.put("finalQuery", finalQuery);

        HttpHeaders postHeaders = new HttpHeaders();
        postHeaders.setContentType(MediaType.APPLICATION_JSON);
        postHeaders.setBearerAuth(token);

        HttpEntity<Map<String, Object>> postEntity = new HttpEntity<>(sqlPayload, postHeaders);
        ResponseEntity<String> submitResponse =
                restTemplate.postForEntity(webhookUrl, postEntity, String.class);

        System.out.println("✅ Submission Response: " + submitResponse.getBody());
    }
}

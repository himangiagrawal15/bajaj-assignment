package com.bajaj.assignment;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void executeAssignment() {
        try {
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            
            // Step 2: Get the SQL query based on regNo
            String sqlQuery = getSqlQueryBasedOnRegNo("REG12347");
            
            // Step 3: Submit the solution
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken(), sqlQuery);
            
            System.out.println("Assignment completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error executing assignment: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private WebhookResponse generateWebhook() throws Exception {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        
        // Create request body
        WebhookRequest request = new WebhookRequest();
        request.setName("Himangi Agarwal");
        request.setRegNo("22BCE1028");
        request.setEmail("himangi.agarwal.sde@gmail.com");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<WebhookRequest> httpEntity = new HttpEntity<>(request, headers);
        
        System.out.println("Sending POST request to generate webhook...");
        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        
        System.out.println("Response received: " + response.getBody());
        
        // Parse response
        JsonNode jsonNode = objectMapper.readTree(response.getBody());
        WebhookResponse webhookResponse = new WebhookResponse();
        webhookResponse.setWebhook(jsonNode.get("webhook").asText());
        webhookResponse.setAccessToken(jsonNode.get("accessToken").asText());
        
        return webhookResponse;
    }

    private String getSqlQueryBasedOnRegNo(String regNo) {
        // Extract last two digits
        String lastTwoDigits = regNo.substring(regNo.length() - 2);
        int number = Integer.parseInt(lastTwoDigits);
        
        if (number % 2 == 0) {
            // Even - Question 2
            System.out.println("RegNo ends with even number (" + number + "), using Question 2");
            return getQuestion2SqlQuery();
        } else {
            // Odd - Question 1
            System.out.println("RegNo ends with odd number (" + number + "), using Question 1");
            return getQuestion1SqlQuery();
        }
    }

    private String getQuestion1SqlQuery() {
        // Sample SQL for Question 1 - Replace with actual query from the Google Drive link
        // You need to download and solve the actual question
        return "SELECT * FROM employees WHERE department = 'IT' ORDER BY salary DESC LIMIT 10";
    }

    private String getQuestion2SqlQuery() {
        // Sample SQL for Question 2 - Replace with actual query from the Google Drive link
        // You need to download and solve the actual question
        return "SELECT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, d.DEPARTMENT_NAME, \r\n"
        		+ "       COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT \r\n"
        		+ "FROM EMPLOYEE e \r\n"
        		+ "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID \r\n"
        		+ "LEFT JOIN EMPLOYEE e2 ON e.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e.DOB \r\n"
        		+ "GROUP BY e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, d.DEPARTMENT_NAME \r\n"
        		+ "ORDER BY e.EMP_ID DESC";
    }

    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);
        
        SolutionRequest solutionRequest = new SolutionRequest();
        solutionRequest.setFinalQuery(sqlQuery);
        
        HttpEntity<SolutionRequest> httpEntity = new HttpEntity<>(solutionRequest, headers);
        
        System.out.println("Submitting solution to webhook: " + webhookUrl);
        System.out.println("SQL Query: " + sqlQuery);
        
        ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, httpEntity, String.class);
        
        System.out.println("Solution submitted successfully!");
        System.out.println("Response: " + response.getBody());
    }
}
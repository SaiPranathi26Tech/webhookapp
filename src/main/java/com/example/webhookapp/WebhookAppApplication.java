package com.example.webhookapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhookAppApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(WebhookAppApplication.class, args);
    }

    @Override
    public void run(String... args) {
        
        String name = "Sai Pranathi";
        String regNo = "22bcb7210";        
        String email = "pranathi.22bcb7210@vitapstudent.ac.in";
  

        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> req = new HashMap<>();
        req.put("name", name);
        req.put("regNo", regNo);
        req.put("email", email);

        try {
            ResponseEntity<Map> resp = restTemplate.postForEntity(generateUrl, req, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Map body = resp.getBody();
                String webhookUrl = (String) body.get("webhook");
                String accessToken = (String) body.get("accessToken");

                System.out.println("=== Received from generateWebhook ===");
                System.out.println("webhook: " + webhookUrl);
                System.out.println("accessToken: " + accessToken);

                
                String digits = regNo.replaceAll("\\D+", "");
                String lastTwoStr = digits.length() >= 2 ? digits.substring(digits.length() - 2) : digits;
                int lastTwo = Integer.parseInt(lastTwoStr);
                boolean isEven = (lastTwo % 2 == 0);

                System.out.println("Last two digits: " + lastTwo + "  (even? " + isEven + ")");

                
                String finalQuery;
                if (isEven) {
                    finalQuery =  "SELECT id, name, grade FROM students WHERE grade = 'A';";
                } else {
                    finalQuery = "SELECT id, name FROM students WHERE status = 'active';";
                }

                
                sendFinalQuery(webhookUrl, accessToken, finalQuery);
            } else {
                System.err.println("Failed to generate webhook: HTTP " + resp.getStatusCodeValue());
                System.err.println(resp.getBody());
            }
        } catch (Exception ex) {
            System.err.println("Exception while calling generateWebhook: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void sendFinalQuery(String webhookUrl, String token, String query) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("finalQuery", query);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> resp = restTemplate.exchange(webhookUrl, HttpMethod.POST, entity, String.class);
            System.out.println("Submit Response: HTTP " + resp.getStatusCodeValue() + " -> " + resp.getBody());
        } catch (Exception ex) {
            System.err.println("Exception while sending final query: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}


package com.example.myDailyAssisant.service;

import com.example.myDailyAssisant.model.RecipeRequest;
import com.example.myDailyAssisant.model.RecipeResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public RecipeService(
            @Value("${ollama.base-url}") String baseUrl,
            @Value("${ollama.model}") String model,
            ObjectMapper objectMapper) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.objectMapper = objectMapper;
        this.model = model;
    }

    public RecipeResponse suggestRecipes(RecipeRequest request) throws JsonProcessingException {

        if (request == null || request.getIngredients() == null) {
            throw new IllegalArgumentException(
                    "Malzeme listesi boş olamaz."
            );
        }

        String ingredients = request.getIngredients()
                .stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(", "));

        if (ingredients.isBlank()) {
            throw new IllegalArgumentException(
                    "En az bir malzeme girmelisiniz."
            );
        }


        //prompt iyileştiriliecek.
        String prompt = """
        Sen Türk mutfağını bilen bir yemek asistanısın.

        Kullanıcının verdiği malzemeleri kullanarak
        yapılabilecek en fazla 3 Türk yemeği öner.

        Kurallar:
        - Sadece verilen malzemelerle yapılabilecek yemekleri öner.
        - Verilmeyen malzemeleri tarifte zorunlu olarak kullanma.
        - Eksik malzemelerden bahsetme.
        - Sadece bilinen ve gerçek yemek tarifleri öner.
        - Tarifleri Türkçe yaz.
        - Yapılış adımlarını kısa ve anlaşılır tut.
        - En fazla 3 yemek öner.
        - Yemek bulamazsan boş recipes listesi döndür.

        Yanıtı sadece aşağıdaki JSON formatında ver:
        {
          "recipes": [
            {
              "name": "Yemek adı",
              "preparationTime": 20,
              "availableIngredients": ["Domates", "Yumurta"],
              "missingIngredients": [],
              "instructions": [
                "İlk adım",
                "İkinci adım"
              ]
            }
          ]
        }

        Kullanıcının malzemeleri:
        %s
        """.formatted(String.join(", ", request.getIngredients()));



        String ollamaResponse = restClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", model,
                        "prompt", prompt,
                        "stream", false,
                        "format", "json"
                ))
                .retrieve()
                .body(String.class);

        if (ollamaResponse == null || ollamaResponse.isBlank()) {
            throw new RuntimeException(
                    "Ollama'dan geçerli cevap alınamadı."
            );
        }

        JsonNode responseNode =  objectMapper.readTree(ollamaResponse);

        String responseText =
                responseNode.get("response").asText();
        try {
            RecipeResponse result = objectMapper.readValue(
                    responseText,
                    RecipeResponse.class
            );

            validateRecipes(result, request.getIngredients());
            return result;
        } catch (Exception e) {
            throw new RuntimeException(  "Yapay zeka cevabı okunamadı.", e );
        }
    }


    private void validateRecipes(
            RecipeResponse response,
            List<String> userIngredients) {

        if (response == null || response.getRecipes() == null) {
            throw new RuntimeException("Tarif listesi boş.");
        }

        for (RecipeResponse.Recipe recipe : response.getRecipes()) {

            // Kullanıcının elindeki malzemeler
            List<String> available = recipe.getAvailableIngredients();

            // Yapay zekanın eksik olarak belirttiği malzemeler
            List<String> missing = recipe.getMissingIngredients();

            if (available == null || missing == null) {
                throw new RuntimeException("Tarif malzemeleri eksik.");
            }

            // Kullanıcıda olmayan malzemeler available olamaz.
            for (String ingredient : available) {
                boolean exists = userIngredients.stream()
                        .anyMatch(userIngredient ->
                                userIngredient.equalsIgnoreCase(ingredient));

                if (!exists) {
                    throw new RuntimeException(
                            "Yapay zeka mevcut olmayan malzeme belirtti: "
                                    + ingredient
                    );
                }
            }

            // En fazla 3 eksik malzeme olabilir.
            if (missing.size() > 3) {
                throw new RuntimeException(
                        "Tarif 3'ten fazla eksik malzeme içeriyor."
                );
            }

            // Aynı malzeme hem mevcut hem eksik olamaz.
            for (String ingredient : missing) {
                boolean alreadyAvailable = available.stream()
                        .anyMatch(item ->
                                item.equalsIgnoreCase(ingredient));

                if (alreadyAvailable) {
                    throw new RuntimeException(
                            "Bir malzeme hem mevcut hem eksik olamaz: "
                                    + ingredient
                    );
                }
            }
        }

        // En fazla 3 tarif
        if (response.getRecipes().size() > 3) {
            throw new RuntimeException("En fazla 3 tarif döndürülebilir.");
        }
    }

}

package com.example.carrecommendationservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

@Service
public class UnsplashService {

    @Value("${unsplash.access.key:Vqc-rps4qkz0oZwOkDJI9iWnEZlPkBsESUp8n-Vz4E0}")
    private String unsplashAccessKey;

    private final RestTemplate restTemplate;
    private final Map<String, String> modelSpecificQueries;

    public UnsplashService() {
        this.restTemplate = new RestTemplate();
        this.modelSpecificQueries = createModelSpecificQueries();
    }

    /**
     * Mapeamento específico para modelos problemáticos
     */
    private Map<String, String> createModelSpecificQueries() {
        Map<String, String> queries = new HashMap<>();
        
        // Lamborghini
        queries.put("lamborghini huracan", "lamborghini huracan performante exterior");
        queries.put("lamborghini aventador", "lamborghini aventador svj exterior");
        queries.put("lamborghini urus", "lamborghini urus suv exterior");
        
        // BMW
        queries.put("bmw m2", "bmw m2 cs exterior");
        queries.put("bmw m3", "bmw m3 competition exterior");
        queries.put("bmw m4", "bmw m4 g82 exterior");
        queries.put("bmw m5", "bmw m5 cs exterior");
        queries.put("bmw x5", "bmw x5 m competition exterior");
        
        // Porsche
        queries.put("porsche 911", "porsche 911 turbo s exterior");
        queries.put("porsche taycan", "porsche taycan turbo s exterior");
        queries.put("porsche panamera", "porsche panamera turbo s exterior");
        
        // Ferrari
        queries.put("ferrari 488", "ferrari 488 pista exterior");
        queries.put("ferrari f8", "ferrari f8 tributo exterior");
        queries.put("ferrari sf90", "ferrari sf90 stradale exterior");
        
        // Pagani
        queries.put("pagani huayra", "pagani huayra bc exterior");
        queries.put("pagani zonda", "pagani zonda r exterior");
        
        // McLaren
        queries.put("mclaren 720s", "mclaren 720s spider exterior");
        queries.put("mclaren p1", "mclaren p1 gtr exterior");
        queries.put("mclaren senna", "mclaren senna gtr exterior");
        
        // Audi
        queries.put("audi r8", "audi r8 v10 plus exterior");
        queries.put("audi rs6", "audi rs6 avant exterior");
        queries.put("audi rs7", "audi rs7 sportback exterior");
        
        // Mercedes
        queries.put("mercedes amg gt", "mercedes amg gt r exterior");
        queries.put("mercedes s class", "mercedes s class maybach exterior");
        
        return queries;
    }

    /**
     * Busca inteligente de imagem no Unsplash
     */
    public String getCarImageUrl(String carModel) {
        try {
            // Primeiro: busca específica com query otimizada
            String optimizedQuery = getOptimizedQuery(carModel);
            String imageUrl = searchUnsplash(optimizedQuery, carModel);
            
            if (imageUrl != null && !imageUrl.contains("images.unsplash.com/photo-1494976388531")) {
                return imageUrl;
            }
            
            // Segundo: busca alternativa se a primeira falhou
            String alternativeQuery = getAlternativeQuery(carModel);
            String alternativeUrl = searchUnsplash(alternativeQuery, carModel);
            
            if (alternativeUrl != null) {
                return alternativeUrl;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erro na busca inteligente do Unsplash: " + e.getMessage());
        }

        // Fallback para imagem padrão baseada no tipo de carro
        return getDefaultCarImage(carModel);
    }

    /**
     * Retorna várias imagens (até 'limit') para uso em carrossel.
     */
    public List<String> getCarImageUrls(String carModel, int limit) {
        List<String> urls = new ArrayList<>();
        try {
            String query = getOptimizedQuery(carModel);
            String url = String.format(
                "https://api.unsplash.com/search/photos?page=1&query=%s&per_page=%d&orientation=landscape&client_id=%s",
                java.net.URLEncoder.encode(query, "UTF-8"),
                Math.max(limit, 3),
                unsplashAccessKey
            );

            HttpHeaders headers = new HttpHeaders();
            headers.set("Accept-Version", "v1");
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<?> genericResponse = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            @SuppressWarnings("unchecked")
            Map<String, Object> body = (Map<String, Object>) genericResponse.getBody();
            if (genericResponse.getStatusCode() != HttpStatus.OK || body == null) return urls;
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> results = (List<Map<String, Object>>) body.get("results");
            if (results == null || results.isEmpty()) return urls;
            for (Map<String, Object> item : results) {
                @SuppressWarnings("unchecked")
                Map<String, Object> urlsNode = (Map<String, Object>) item.get("urls");
                if (urlsNode == null) continue;
                Object urlRegular = urlsNode.get("regular");
                if (urlRegular != null) {
                    String regular = urlRegular.toString();
                    if (!regular.isEmpty()) {
                        urls.add(regular);
                        if (urls.size() >= limit) break;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar múltiplas imagens no Unsplash para '" + carModel + "': " + e.getMessage());
        }
        if (urls.isEmpty()) {
            urls.add(getDefaultCarImage(carModel));
        }
        return urls;
    }

    // (método duplicado removido)

    /**
     * Busca no Unsplash com tratamento de erros
     */
    private String searchUnsplash(String query, String originalModel) {
        try {
            String url = String.format(
                "https://api.unsplash.com/search/photos?page=1&query=%s&per_page=10&orientation=landscape&client_id=%s",
                java.net.URLEncoder.encode(query, "UTF-8"), 
                unsplashAccessKey
            );

            HttpHeaders headers = new HttpHeaders();
            headers.set("Accept-Version", "v1");
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<?> genericResponse = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if (genericResponse.getStatusCode() == HttpStatus.OK && genericResponse.getBody() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> body = (Map<String, Object>) genericResponse.getBody();
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> results = (List<Map<String, Object>>) body.get("results");
                
                if (results != null && !results.isEmpty()) {
                    // Busca a imagem mais relevante
                    Map<String, Object> bestImage = findMostRelevantImage(results, originalModel, query);
                    @SuppressWarnings("unchecked")
                    Map<String, String> urls = (Map<String, String>) bestImage.get("urls");
                    
                    if (urls != null && urls.containsKey("regular")) {
                        String imageUrl = urls.get("regular");
                        System.out.println("✅ Imagem encontrada - Query: '" + query + "' - URL: " + imageUrl);
                        return imageUrl;
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erro na busca Unsplash para '" + query + "': " + e.getMessage());
        }
        
        return null;
    }

    /**
     * Encontra a imagem mais relevante baseada no modelo
     */
    // Mantido para compatibilidade com outros métodos que usam casts dinâmicos
    private Map<String, Object> findMostRelevantImage(List<Map<String, Object>> results, String originalModel, String query) {
        String modelLower = originalModel.toLowerCase();
        
        // Prioridade 1: Imagens que mencionam o modelo exato
        for (Map<String, Object> result : results) {
            String description = getFullDescription(result).toLowerCase();
            if (description.contains(modelLower)) {
                System.out.println("🎯 Imagem EXATA encontrada para: " + originalModel);
                return result;
            }
        }
        
        // Prioridade 2: Imagens que mencionam partes do modelo
        String[] modelParts = originalModel.split(" ");
        for (Map<String, Object> result : results) {
            String description = getFullDescription(result).toLowerCase();
            boolean containsAllParts = true;
            for (String part : modelParts) {
                if (part.length() > 2 && !description.contains(part.toLowerCase())) {
                    containsAllParts = false;
                    break;
                }
            }
            if (containsAllParts) {
                System.out.println("🎯 Imagem com partes do modelo encontrada para: " + originalModel);
                return result;
            }
        }
        
        // Prioridade 3: Primeira imagem que não é logo
        for (Map<String, Object> result : results) {
            String description = getFullDescription(result).toLowerCase();
            if (!isLogoImage(description)) {
                System.out.println("🎯 Imagem NÃO-LOGO encontrada para: " + originalModel);
                return result;
            }
        }
        
        // Último recurso: primeira imagem
        System.out.println("⚠️ Usando primeira imagem disponível para: " + originalModel);
        return results.get(0);
    }

    /**
     * Verifica se é uma imagem de logo
     */
    private boolean isLogoImage(String description) {
        String[] logoKeywords = {"logo", "badge", "emblem", "symbol", "brand", "marque"};
        for (String keyword : logoKeywords) {
            if (description.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtém query otimizada para o modelo
     */
    private String getOptimizedQuery(String carModel) {
        String modelLower = carModel.toLowerCase();
        
        // Verifica se tem query específica
        for (Map.Entry<String, String> entry : modelSpecificQueries.entrySet()) {
            if (modelLower.contains(entry.getKey())) {
                System.out.println("🎯 Usando query específica para: " + carModel);
                return entry.getValue();
            }
        }
        
        // Query genérica otimizada
        return carModel + " car exterior professional photography side view";
    }

    /**
     * Query alternativa se a primeira falhar
     */
    private String getAlternativeQuery(String carModel) {
        String[] parts = carModel.split(" ");
        if (parts.length >= 2) {
            // Tenta apenas marca + modelo + "car"
            return parts[0] + " " + parts[1] + " car exterior";
        }
        return carModel + " automobile";
    }

    /**
     * Extrai descrição completa
     */
    private String getFullDescription(Map<String, Object> result) {
        StringBuilder description = new StringBuilder();
        
        if (result.containsKey("description") && result.get("description") != null) {
            description.append(result.get("description").toString()).append(" ");
        }
        if (result.containsKey("alt_description") && result.get("alt_description") != null) {
            description.append(result.get("alt_description").toString()).append(" ");
        }
        if (result.containsKey("tags") && result.get("tags") instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> tags = (List<Map<String, Object>>) result.get("tags");
            for (Map<String, Object> tag : tags) {
                if (tag.containsKey("title")) {
                    description.append(tag.get("title")).append(" ");
                }
            }
        }
        
        return description.toString();
    }

    /**
     * Imagens padrão de fallback de alta qualidade
     */
    private String getDefaultCarImage(String carModel) {
        String modelLower = carModel.toLowerCase();
        
        // Mapeamento específico para fallbacks de qualidade
        if (modelLower.contains("lamborghini")) {
            return "https://images.unsplash.com/photo-1507136566006-cfc505b114fc?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("bmw")) {
            return "https://images.unsplash.com/photo-1555215695-3004980ad54e?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("porsche")) {
            return "https://images.unsplash.com/photo-1503376780353-7e6692767b70?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("ferrari")) {
            return "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("pagani")) {
            return "https://images.unsplash.com/photo-1532581140115-3e355d1ed1de?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("mclaren")) {
            return "https://images.unsplash.com/photo-1544636331-e26879cd4d9b?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("audi")) {
            return "https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else if (modelLower.contains("mercedes")) {
            return "https://images.unsplash.com/photo-1563720223485-244c4c131c99?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        } else {
            return "https://images.unsplash.com/photo-1494976388531-d1058494cdd8?ixlib=rb-4.0.3&auto=format&fit=crop&w=1170&q=80";
        }
    }
}
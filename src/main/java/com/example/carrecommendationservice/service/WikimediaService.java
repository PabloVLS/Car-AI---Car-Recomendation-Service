package com.example.carrecommendationservice.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class WikimediaService {

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Busca uma imagem do Wikimedia Commons baseada no modelo do carro.
     * Retorna URL direta da imagem (JPEG/PNG de preferência) ou null se não encontrar.
     */
    @SuppressWarnings("unchecked")
    public String getCarImageUrl(String carModel) {
        try {
            String query = buildSearchQuery(carModel);
            String url = String.format(
                    "https://commons.wikimedia.org/w/api.php?action=query&format=json&prop=imageinfo&iiprop=url|mime|extmetadata&generator=search&gsrsearch=%s&gsrlimit=12&gsrnamespace=6&origin=*",
                    URLEncoder.encode(query, StandardCharsets.UTF_8)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "CarRecommendationService/1.0 (educational use)");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<?> genericResponse = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if (genericResponse.getStatusCode() != HttpStatus.OK || genericResponse.getBody() == null) {
                return null;
            }
            Map<String, Object> body = (Map<String, Object>) genericResponse.getBody();
            Map<String, Object> queryNode = (Map<String, Object>) body.get("query");
            if (queryNode == null) return null;
            Map<String, Object> pages = (Map<String, Object>) queryNode.get("pages");
            if (pages == null || pages.isEmpty()) return null;

            List<Map<String, Object>> candidates = new ArrayList<>();
            for (Object v : pages.values()) {
                if (v instanceof Map) {
                    candidates.add((Map<String, Object>) v);
                }
            }

            // Converte para uma lista de URLs priorizando JPEG/PNG, evita SVG (logos), e filtra por descrição
            List<ImageCandidate> scored = new ArrayList<>();
            for (Map<String, Object> page : candidates) {
                List<Map<String, Object>> imageinfo = (List<Map<String, Object>>) page.get("imageinfo");
                if (imageinfo == null || imageinfo.isEmpty()) continue;
                Map<String, Object> ii = imageinfo.get(0);
                String mime = safeString(ii.get("mime"));
                String imgUrl = safeString(ii.get("url"));
                String title = safeString(page.get("title"));
                String description = extractDescription(ii);

                if (imgUrl == null || imgUrl.isEmpty()) continue;

                // Preferir fotos reais: jpg/jpeg/png. Evitar svg (muito comum para logos).
                int formatScore = 0;
                String mimeLower = mime == null ? "" : mime.toLowerCase();
                if (mimeLower.contains("jpeg") || mimeLower.contains("jpg")) formatScore = 3;
                else if (mimeLower.contains("png")) formatScore = 2;
                else if (mimeLower.contains("webp")) formatScore = 1;
                else if (mimeLower.contains("svg")) formatScore = 0; // depriorizar

                // Evitar logos
                boolean looksLikeLogo = isLogo(title) || isLogo(description);

                // Relevância básica: contém termos do modelo
                int relevance = relevanceScore(carModel, title + " " + description);

                // Score final
                int score = (looksLikeLogo ? -100 : 0) + formatScore * 10 + relevance;
                scored.add(new ImageCandidate(imgUrl, score));
            }

            return scored.stream()
                    .sorted(Comparator.comparingInt((ImageCandidate c) -> c.score).reversed())
                    .map(c -> c.url)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            System.err.println("Erro ao buscar imagem no Wikimedia para '" + carModel + "': " + e.getMessage());
            return null;
        }
    }

    /**
     * Retorna várias imagens (até 'limit') para uso em carrossel.
     * Mesma lógica de scoring da busca de uma imagem.
     */
    @SuppressWarnings("unchecked")
    public List<String> getCarImageUrls(String carModel, int limit) {
        List<String> result = new ArrayList<>();
        try {
            String query = buildSearchQuery(carModel);
            String url = String.format(
                    "https://commons.wikimedia.org/w/api.php?action=query&format=json&prop=imageinfo&iiprop=url|mime|extmetadata&generator=search&gsrsearch=%s&gsrlimit=%d&gsrnamespace=6&origin=*",
                    URLEncoder.encode(query, StandardCharsets.UTF_8), Math.max(limit, 3)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "CarRecommendationService/1.0 (educational use)");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<?> genericResponseList = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if (genericResponseList.getStatusCode() != HttpStatus.OK || genericResponseList.getBody() == null) return result;
            Map<String, Object> body = (Map<String, Object>) genericResponseList.getBody();
            Map<String, Object> queryNode = (Map<String, Object>) body.get("query");
            if (queryNode == null) return result;
            Map<String, Object> pages = (Map<String, Object>) queryNode.get("pages");
            if (pages == null || pages.isEmpty()) return result;

            List<Map<String, Object>> candidates = new ArrayList<>();
            for (Object v : pages.values()) {
                if (v instanceof Map) candidates.add((Map<String, Object>) v);
            }

            List<ImageCandidate> scored = new ArrayList<>();
            for (Map<String, Object> page : candidates) {
                List<Map<String, Object>> imageinfo = (List<Map<String, Object>>) page.get("imageinfo");
                if (imageinfo == null || imageinfo.isEmpty()) continue;
                Map<String, Object> ii = imageinfo.get(0);
                String mime = safeString(ii.get("mime"));
                String imgUrl = safeString(ii.get("url"));
                String title = safeString(page.get("title"));
                String description = extractDescription(ii);
                if (imgUrl == null || imgUrl.isEmpty()) continue;
                int formatScore = 0;
                String mimeLower = mime == null ? "" : mime.toLowerCase();
                if (mimeLower.contains("jpeg") || mimeLower.contains("jpg")) formatScore = 3;
                else if (mimeLower.contains("png")) formatScore = 2;
                else if (mimeLower.contains("webp")) formatScore = 1;
                else if (mimeLower.contains("svg")) formatScore = 0;
                boolean looksLikeLogo = isLogo(title) || isLogo(description);
                int relevance = relevanceScore(carModel, title + " " + description);
                int score = (looksLikeLogo ? -100 : 0) + formatScore * 10 + relevance;
                scored.add(new ImageCandidate(imgUrl, score));
            }

            scored.stream()
                    .sorted(Comparator.comparingInt((ImageCandidate c) -> c.score).reversed())
                    .map(c -> c.url)
                    .filter(u -> u != null && !u.isEmpty())
                    .limit(limit)
                    .forEach(result::add);
        } catch (Exception e) {
            System.err.println("Erro ao buscar múltiplas imagens Wikimedia para '" + carModel + "': " + e.getMessage());
        }
        return result;
    }

    private String buildSearchQuery(String carModel) {
        // Foca em fotos do veículo, não logos/desenhos
        return carModel + " car photo exterior -logo -emblem";
    }

    private boolean isLogo(String text) {
        if (text == null) return false;
        String t = text.toLowerCase();
        return t.contains("logo") || t.contains("emblem") || t.contains("badge") || t.contains("symbol") || t.contains("icon");
    }

    private int relevanceScore(String carModel, String text) {
        if (text == null) return 0;
        String[] parts = carModel.toLowerCase().split(" ");
        String t = text.toLowerCase();
        int score = 0;
        for (String p : parts) {
            if (p.length() > 2 && t.contains(p)) score += 2;
        }
        if (t.contains("car")) score += 1;
        if (t.contains("exterior")) score += 1;
        return score;
    }

    @SuppressWarnings("unchecked")
    private String extractDescription(Map<String, Object> imageinfo) {
        if (imageinfo == null) return "";
        Map<String, Object> ext = (Map<String, Object>) imageinfo.get("extmetadata");
        if (ext != null) {
            Object imageDesc = ext.get("ImageDescription");
            if (imageDesc instanceof Map) {
                Object value = ((Map<?, ?>) imageDesc).get("value");
                if (value != null) return value.toString();
            }
        }
        return "";
    }

    private String safeString(Object o) {
        return o == null ? null : o.toString();
    }

    private static class ImageCandidate {
        final String url;
        final int score;
        ImageCandidate(String url, int score) { this.url = url; this.score = score; }
    }
}

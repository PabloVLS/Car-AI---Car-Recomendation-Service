package com.example.carrecommendationservice.service;

import com.example.carrecommendationservice.model.Car;
import jakarta.xml.bind.JAXBException;
import org.dmg.pmml.PMML;
import org.jpmml.evaluator.*;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class RecommendationService {

    private Evaluator evaluator;

    public RecommendationService() {
        try {
            InputStream pmmlStream = getClass().getClassLoader().getResourceAsStream("modelo_kmeans_carros.pmml");
            if (pmmlStream == null) {
                throw new IOException(
                        "Não foi possível encontrar o arquivo PMML 'modelo_kmeans_carros.pmml' no classpath.");
            }
            PMML pmml = org.jpmml.model.PMMLUtil.unmarshal(pmmlStream);
            this.evaluator = new ModelEvaluatorBuilder(pmml).build();
        } catch (SAXException | JAXBException | IOException | ParserConfigurationException e) {
            throw new RuntimeException("Falha ao carregar ou construir o avaliador PMML", e);
        }
    }

    public String recommend(Car car) {
        Map<String, Object> arguments = new LinkedHashMap<>();
        double precoParaOModelo = car.getPreco() / 1000.0;

        arguments.put("Tamanho do motor (L)", car.getTamanhoMotor());
        arguments.put("Cavalos", car.getCavalos());
        arguments.put("0-100 KM Tempo(Segundos)", car.getTempo0a100());
        arguments.put("Torque (kgfÂ·m)", car.getTorque());
        arguments.put("Ano", (double) car.getAno());
        arguments.put("PreÃ§o (em Real)", precoParaOModelo);

        System.out.println("Argumentos enviados: " + arguments);

        Map<String, ?> results = evaluator.evaluate(arguments);
        System.out.println("Resultado bruto do modelo: " + results);

        // Lógica correta para extrair o resultado de um modelo de cluster
        if (results.containsKey("cluster")) {
            // Abordagem mais comum
            String clusterId = (String) results.get("cluster");
            System.out.println("Cluster identificado (via chave 'cluster'): " + clusterId);
            return clusterId;
        } else if (results.containsKey(null) && results.get(null) instanceof Computable) {
            // Abordagem para resultados mais complexos, como o seu
            Computable resultComputable = (Computable) results.get(null);
            if (resultComputable instanceof HasEntityId) {
                String entityId = ((HasEntityId) resultComputable).getEntityId();
                System.out.println("Cluster identificado (via EntityId): " + entityId);
                // O seu modelo parece retornar um índice (como '2') em vez do nome ('cluster_1').
                // Vamos converter o índice para o nome do cluster.
                // No PMML, os clusters são numerados a partir de 0. Um resultado '2' provavelmente corresponde a 'cluster_1'.
                try {
                    int clusterIndex = Integer.parseInt(entityId);
                    return "cluster_" + (clusterIndex - 1); // Ajuste de índice (ex: 2 -> cluster_1)
                } catch (NumberFormatException e) {
                    // Se o entityId já for o nome (ex: "cluster_1"), retorne diretamente.
                    return entityId;
                }
            }
        }

        System.err.println("Não foi possível extrair o ID do cluster do resultado do modelo.");
        return null; // Retorna null se não conseguir encontrar o cluster
    }
}
package com.example.carrecommendationservice.controller;

import com.example.carrecommendationservice.model.Car;
import com.example.carrecommendationservice.model.CarData;
import com.example.carrecommendationservice.service.ExcelReaderService;
import com.example.carrecommendationservice.service.RecommendationService;
import com.example.carrecommendationservice.service.UnsplashService;
import com.example.carrecommendationservice.service.WikimediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.List;


@Controller
public class HomeController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private ExcelReaderService excelReaderService;

    @Autowired
    private UnsplashService unsplashService;

    @Autowired
    private WikimediaService wikimediaService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("car", new Car());
        return "index";
    }

    @PostMapping("/recommend")
    public String recommend(Car car, Model model) {
        String predictedCluster = recommendationService.recommend(car);

        if (predictedCluster == null) {
            System.err.println("ERRO: O modelo PMML não retornou um cluster.");
            model.addAttribute("error", "Não foi possível determinar um cluster para os dados fornecidos. Tente valores diferentes.");
            model.addAttribute("car", car);
            return "index";
        }

        CarData mostSimilarCar = excelReaderService.findMostSimilarCar(car, predictedCluster);
        // Também buscar e LOGAR os 10 mais parecidos
        try {
            var topSimilar = excelReaderService.findTopSimilarCars(car, predictedCluster, 10);

            String clusterNameForLog = predictedCluster.equalsIgnoreCase("cluster_0")
                    ? "Supercarros Elétricos/Disruptivos"
                    : "Supercarros a Combustão";

            System.out.println("\n=== TOP " + Math.max(1, topSimilar.size()) + " CARROS MAIS PARECIDOS (" + clusterNameForLog + ") ===");
            for (int i = 0; i < topSimilar.size(); i++) {
                CarData cd = topSimilar.get(i);
                System.out.println(String.format("#%02d - %s | Ano: %d | Cavalos: %.0f | Torque: %.1f | Motor(L): %.2f | 0-100(s): %.2f | Preço(unid. mil): %.2f",
                        (i + 1),
                        cd.getNome(),
                        cd.getAno(),
                        cd.getCavalos(),
                        cd.getTorque(),
                        cd.getTamanhoMotor(),
                        cd.getTempo0a100(),
                        cd.getPreco()
                ));
            }
            System.out.println("=== FIM DA LISTA ===\n");
        } catch (Exception e) {
            System.err.println("Falha ao gerar lista dos mais parecidos: " + e.getMessage());
        }
        
        // ***** LOGS PARA DEBUG *****
        // Vamos verificar o que está dentro do objeto mostSimilarCar antes de enviá-lo ao HTML.
        if (mostSimilarCar != null) {
            System.out.println("--- DADOS DO CARRO RECOMENDADO ENVIADOS PARA O HTML ---");
            System.out.println("Nome: " + mostSimilarCar.getNome());
            System.out.println("Ano: " + mostSimilarCar.getAno());
            System.out.println("Cavalos: " + mostSimilarCar.getCavalos());
            System.out.println("Torque: " + mostSimilarCar.getTorque());
            System.out.println("Tamanho Motor: " + mostSimilarCar.getTamanhoMotor());
            System.out.println("Tempo 0-100: " + mostSimilarCar.getTempo0a100());
            System.out.println("Preço (do Excel): " + mostSimilarCar.getPreco());
            // Buscar imagens preferencialmente no Wikimedia; se não encontrar, usar Unsplash como fallback
            try {
                String imageSource = null;
                List<String> imageUrls = null;
                // Tenta Wikimedia primeiro
                try {
                    imageUrls = wikimediaService.getCarImageUrls(mostSimilarCar.getNome(), 5);
                } catch (Exception ex) {
                    System.err.println("Falha Wikimedia: " + ex.getMessage());
                }

                // Se tiver muito poucas imagens do Wikimedia, completar com Unsplash
                List<String> merged = new java.util.ArrayList<>();
                if (imageUrls != null) merged.addAll(imageUrls);
                if (merged.size() < 3) {
                    try {
                        List<String> extra = unsplashService.getCarImageUrls(mostSimilarCar.getNome(), 5);
                        // Adiciona distintas, mantendo ordem
                        for (String u : extra) {
                            if (u != null && !u.isEmpty() && !merged.contains(u)) {
                                merged.add(u);
                            }
                        }
                        if ((imageUrls == null || imageUrls.isEmpty()) && !extra.isEmpty()) {
                            imageSource = "Unsplash";
                        } else if (!merged.isEmpty()) {
                            imageSource = "Wikimedia+Unsplash";
                        }
                    } catch (Exception ex) {
                        System.err.println("Falha Unsplash (complemento): " + ex.getMessage());
                    }
                } else {
                    imageSource = "Wikimedia";
                }

                if (merged.isEmpty()) {
                    // Último recurso: tenta só Unsplash (deve retornar ao menos 1 fallback)
                    try {
                        merged = unsplashService.getCarImageUrls(mostSimilarCar.getNome(), 5);
                        imageSource = (merged == null || merged.isEmpty()) ? null : "Unsplash";
                    } catch (Exception ex) {
                        System.err.println("Falha Unsplash (último recurso): " + ex.getMessage());
                    }
                }

                if (merged != null && !merged.isEmpty()) {
                    // Logar cada URL para facilitar debug
                    for (int i = 0; i < merged.size(); i++) {
                        System.out.println(String.format("[Imagem] URL #%d: %s", i + 1, merged.get(i)));
                    }
                    model.addAttribute("carImageUrls", merged);
                    model.addAttribute("carImageUrl", merged.get(0)); // compatibilidade com toast
                    model.addAttribute("carImageUrlsCount", merged.size());
                } else {
                    System.err.println("[Imagem] Nenhuma URL obtida nem mesmo via fallback.");
                }
                if (imageSource != null) {
                    model.addAttribute("carImageSource", imageSource);
                }
            } catch (Exception e) {
                System.err.println("Falha ao obter imagem do Unsplash: " + e.getMessage());
            }
            System.out.println("----------------------------------------------------");
        } else {
            System.err.println("ERRO: Nenhum carro similar foi encontrado no Excel para o cluster " + predictedCluster);
        }
        
    String clusterName = predictedCluster.equalsIgnoreCase("cluster_0")
                ? "Supercarros Elétricos/Disruptivos"
                : "Supercarros a Combustão";

        model.addAttribute("clusterName", clusterName);
        model.addAttribute("mostSimilarCar", mostSimilarCar);
        model.addAttribute("userInput", car);
        model.addAttribute("car", car);
        
        return "index";
    }
}
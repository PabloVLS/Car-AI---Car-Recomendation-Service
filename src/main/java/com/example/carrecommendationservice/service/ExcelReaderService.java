package com.example.carrecommendationservice.service;

import com.example.carrecommendationservice.model.Car;
import com.example.carrecommendationservice.model.CarData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ExcelReaderService {

    private static final String FILE_PATH = "C:\\Users\\Pichau\\Desktop\\Outros\\InteligenciaNegocioPablo\\Trabalho2-Site\\predicaoKmeansTrab2 - Copia.xlsx";

    public CarData findMostSimilarCar(Car userInput, String clusterId) {
        List<CarData> carsInCluster = readCarsFromCluster(clusterId);
        if (carsInCluster.isEmpty()) {
            System.err.println("Nenhum carro encontrado no Excel para o cluster: " + clusterId);
            return null;
        }

        CarData mostSimilarCar = null;
        double minDistance = Double.MAX_VALUE;

        for (CarData carData : carsInCluster) {
            double distance = calculateDistance(userInput, carData);
            if (distance < minDistance) {
                minDistance = distance;
                mostSimilarCar = carData;
            }
        }
        System.out.println("Carro mais similar encontrado: " + mostSimilarCar.getNome());
        return mostSimilarCar;
    }

    /**
     * Retorna os N carros mais parecidos com a entrada do usuário dentro do mesmo cluster.
     * Apenas logs por enquanto; a lista também é retornada caso queira usar em outro lugar.
     */
    public List<CarData> findTopSimilarCars(Car userInput, String clusterId, int topN) {
        List<CarData> carsInCluster = readCarsFromCluster(clusterId);
        if (carsInCluster.isEmpty()) {
            System.err.println("Nenhum carro encontrado no Excel para o cluster: " + clusterId);
            return List.of();
        }

        // Ordena por distância crescente
        List<CarData> sorted = carsInCluster.stream()
                .sorted(Comparator.comparingDouble(c -> calculateDistance(userInput, c)))
                .toList();

        // Deduplicar por proximidade: torque, 0-100 e tamanho do motor (ignora nome/cavalos/ano)
        final double TORQUE_EPS = 1.0;   // kgf·m
        final double ZERO100_EPS = 0.5;  // segundos
        final double MOTOR_EPS = 0.10;   // litros

        List<CarData> result = new ArrayList<>();
        for (CarData cd : sorted) {
            boolean isNearDuplicate = false;
            for (CarData kept : result) {
                if (Math.abs(cd.getTorque() - kept.getTorque()) <= TORQUE_EPS
                        && Math.abs(cd.getTempo0a100() - kept.getTempo0a100()) <= ZERO100_EPS
                        && Math.abs(cd.getTamanhoMotor() - kept.getTamanhoMotor()) <= MOTOR_EPS) {
                    isNearDuplicate = true;
                    break;
                }
            }

            if (!isNearDuplicate) {
                result.add(cd);
                if (result.size() >= Math.max(1, topN)) {
                    break;
                }
            }
        }

        return result;
    }

    private List<CarData> readCarsFromCluster(String clusterId) {
        List<CarData> cars = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(new File(FILE_PATH));
                Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            boolean isFirstRow = true;
            for (Row row : sheet) {
                if (isFirstRow) {
                    isFirstRow = false;
                    continue;
                }
                if (row == null || row.getCell(0) == null)
                    continue;

                // O cluster está na coluna K (índice 10)
                Cell clusterCell = row.getCell(10);
                String cellClusterValue = getCellValueAsString(clusterCell);

                if (cellClusterValue != null && cellClusterValue.equalsIgnoreCase(clusterId)) {
                    // Validação para garantir que todas as células importantes têm valores
                    if (isRowDataComplete(row)) {
                        CarData carData = new CarData();

                        String marca = getCellValueAsString(row.getCell(0));
                        String modelo = getCellValueAsString(row.getCell(1));
                        carData.setNome(marca + " " + modelo);
                        carData.setCluster(cellClusterValue);

                        carData.setTamanhoMotor(getSafeNumericValue(row.getCell(2)));
                        carData.setCavalos(getSafeNumericValue(row.getCell(3)));
                        carData.setTempo0a100(getSafeNumericValue(row.getCell(5)));
                        carData.setTorque(getSafeNumericValue(row.getCell(6)));
                        carData.setAno((int) getSafeNumericValue(row.getCell(7)));
                        carData.setPreco(getSafeNumericValue(row.getCell(9)));

                        cars.add(carData);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("ERRO CRÍTICO: Não foi possível ler o arquivo Excel em: " + FILE_PATH);
        }
        return cars;
    }

    // Novo método para verificar se a linha tem todos os dados necessários
    private boolean isRowDataComplete(Row row) {
        // Verifica as colunas C, D, F, G, H, J (índices 2, 3, 5, 6, 7, 9)
        int[] requiredNumericColumns = { 2, 3, 5, 6, 7, 9 };
        for (int colIndex : requiredNumericColumns) {
            Cell cell = row.getCell(colIndex);
            if (cell == null || cell.getCellType() == CellType.BLANK) {
                return false; // Se qualquer célula estiver vazia, a linha está incompleta
            }
            // Se for string, verifica se não está vazia
            if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty()) {
                return false;
            }
        }
        return true; // Todos os dados necessários estão presentes
    }

    // Método que converte qualquer célula para String de forma segura
    private String getCellValueAsString(Cell cell) {
        if (cell == null)
            return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell);
    }

    // Método que converte qualquer célula para Double de forma segura
    private double getSafeNumericValue(Cell cell) {
        if (cell == null)
            return 0.0;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        if (cell.getCellType() == CellType.STRING) {
            try {
                // Tenta converter texto para número (ex: "4,1" -> 4.1)
                return Double.parseDouble(cell.getStringCellValue().replace(',', '.'));
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }

    // Método que calcula a distância, ajustado para a escala de preço
    private double calculateDistance(Car userInput, CarData carFromDb) {
        // A lógica está a mesma, apenas o tipo do segundo parâmetro mudou para CarData.
        double userInputPriceInThousands = userInput.getPreco() / 1000.0;

        double dist = Math.pow(userInput.getAno() - carFromDb.getAno(), 2);
        dist += Math.pow(userInput.getCavalos() - carFromDb.getCavalos(), 2);
        dist += Math.pow(userInputPriceInThousands - carFromDb.getPreco(), 2);
        dist += Math.pow(userInput.getTamanhoMotor() - carFromDb.getTamanhoMotor(), 2);
        dist += Math.pow(userInput.getTempo0a100() - carFromDb.getTempo0a100(), 2);
        dist += Math.pow(userInput.getTorque() - carFromDb.getTorque(), 2);
        return Math.sqrt(dist);
    }
}
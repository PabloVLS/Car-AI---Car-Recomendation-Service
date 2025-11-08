# Car Recommendation Service (PT-BR)

## Visão Geral
O CarRecommendationService é uma aplicação Spring Boot que recomenda carros com base nas preferências do usuário. A interface web permite inserir especificações (ano, motor, cavalos, torque, 0–100 e preço) e obter um veículo recomendado com um carrossel de imagens e indicação da fonte (Wikimedia/Unsplash).

Principais recursos:
- Recomendação por similaridade utilizando um modelo PMML (K-Means) e dados de um arquivo Excel.
- Lista dos carros mais parecidos (para logs) e deduplicação por proximidade de atributos.
- Imagens do carro via Wikimedia Commons com complemento/fallback do Unsplash, exibidas em carrossel.
- Toast informando a fonte das imagens (Wikimedia, Unsplash ou ambas).

## Estrutura do Projeto
Estrutura padrão Maven:

```
CarRecommendationService
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com/example/carrecommendationservice
│   │   │       ├── CarRecommendationServiceApplication.java
│   │   │       ├── controller/HomeController.java
│   │   │       ├── service/
│   │   │       │   ├── RecommendationService.java
│   │   │       │   ├── ExcelReaderService.java
│   │   │       │   ├── WikimediaService.java
│   │   │       │   └── UnsplashService.java
│   │   │       └── model/
│   │   │           ├── Car.java
│   │   │           └── CarData.java
│   │   └── resources
│   │       ├── application.properties
│   │       ├── modelo_kmeans_carros.pmml
│   │       ├── static/
│   │       │   ├── css/styles.css
│   │       │   └── js/app.js
│   │       └── templates/index.html
│   └── test/java/com/example/carrecommendationservice
│       └── CarRecommendationServiceApplicationTests.java
├── pom.xml
└── README.md
```

## Pré-requisitos
- Java 21 (ou compatível com a configuração do projeto).
- Maven.
- Acesso à internet para chamadas de API (Wikimedia/Unsplash).
- Arquivo Excel com a base de carros (ver Configuração do Excel).

## Configuração do Excel
O caminho do Excel está definido em `ExcelReaderService` através da constante `FILE_PATH`.

Arquivo: `src/main/java/com/example/carrecommendationservice/service/ExcelReaderService.java`

Atualize o valor de `FILE_PATH` para apontar para o seu arquivo Excel local. Recomenda-se posteriormente externalizar esse caminho via `application.properties`.

## Execução
Na raiz do projeto (pasta `CarRecommendationService`):

1. Compilar:
```
mvn clean install
```

2. Executar:
```
mvn spring-boot:run
```

3. Acessar:
Abra o navegador em: `http://localhost:8085`

## Uso
1. Preencha o formulário com as especificações do carro desejado.
2. Envie para processar a recomendação.
3. A página exibirá o carro recomendado, suas especificações e um carrossel de imagens.
4. Um toast (canto inferior direito) indicará a fonte das imagens: Wikimedia, Unsplash ou ambas.

Observações:
- Se houver poucas imagens retornadas pelo Wikimedia, o sistema complementa com imagens do Unsplash para preencher o carrossel.
- Logs no console mostram a lista dos carros mais parecidos e as URLs de imagens obtidas.

## Configuração de APIs de Imagem
- Wikimedia Commons: não requer chave de API.
- Unsplash: existe uma chave embutida para fins educacionais. Para produção, use sua própria chave definindo a propriedade `unsplash.access.key` no `application.properties`.

Exemplo em `application.properties`:
```
server.port=8085
unsplash.access.key=SEU_ACCESS_KEY_AQUI
```

## Troubleshooting
- Aplicação fecha ao iniciar (Exit Code 1): verifique no console se o modelo PMML foi carregado e se o caminho do Excel é válido.
- Toast não aparece: abra o console do navegador (F12) e verifique mensagens `[Toast]`. O script tenta exibir com múltiplas tentativas.
- Sem imagens: verifique conexão de rede. O Unsplash possui fallback de imagem padrão para evitar tela vazia.

## Contribuição
Pull requests são bem-vindos. Sinta-se à vontade para abrir issues com sugestões e correções.


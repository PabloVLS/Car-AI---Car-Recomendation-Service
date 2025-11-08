//  <script>
//         // Matrix Background Effect
//         const canvas = document.getElementById('matrixCanvas');
//         const ctx = canvas.getContext('2d');
        
//         canvas.width = window.innerWidth;
//         canvas.height = window.innerHeight;
        
//         const chars = "010101010101010101010101010101010101010101010101010101010101";
//         const charArray = chars.split("");
//         const font_size = 12;
//         const columns = canvas.width / font_size;
//         const drops = [];
        
//         for(let x = 0; x < columns; x++)
//             drops[x] = 1;
        
//         function drawMatrix() {
//             ctx.fillStyle = "rgba(10, 14, 23, 0.04)";
//             ctx.fillRect(0, 0, canvas.width, canvas.height);
            
//             ctx.fillStyle = "#00d9ff";
//             ctx.font = font_size + "px monospace";
            
//             for(let i = 0; i < drops.length; i++) {
//                 const text = charArray[Math.floor(Math.random() * charArray.length)];
//                 ctx.fillText(text, i * font_size, drops[i] * font_size);
                
//                 if(drops[i] * font_size > canvas.height && Math.random() > 0.975)
//                     drops[i] = 0;
                
//                 drops[i]++;
//             }
//         }
        
//         setInterval(drawMatrix, 35);
        
//         // SUA CHAVE API DO UNSPLASH - FUNCIONANDO!
//         const UNSPLASH_ACCESS_KEY = 'Vqc-rps4qkz0oZwOkDJI9iWnEZlPkBsESUp8n-Vz4E0';
        
//         // Dados de exemplo para demonstração (simulando o KNIME)
//         const sampleCars = [
//             {
//                 marca: "Nissan",
//                 modelo: "GT-R Nismo",
//                 ano: 2023,
//                 motor: 3.8,
//                 cavalos: 600,
//                 torque: 65.0,
//                 aceleracao: 2.9,
//                 preco: 1200000,
//                 cluster: 3,
//                 descricao: "Supercarro japonês com desempenho excepcional e tecnologia de ponta."
//             },
//             {
//                 marca: "Toyota",
//                 modelo: "Corolla",
//                 ano: 2022,
//                 motor: 2.0,
//                 cavalos: 170,
//                 torque: 20.4,
//                 aceleracao: 9.2,
//                 preco: 130000,
//                 cluster: 1,
//                 descricao: "Sedã médio confiável e econômico, ideal para uso urbano e viagens."
//             },
//             {
//                 marca: "Volkswagen",
//                 modelo: "Golf GTI",
//                 ano: 2021,
//                 motor: 2.0,
//                 cavalos: 230,
//                 torque: 35.7,
//                 aceleracao: 6.4,
//                 preco: 180000,
//                 cluster: 2,
//                 descricao: "Hatch esportivo com desempenho excelente e interior de qualidade."
//             },
//             {
//                 marca: "Ford",
//                 modelo: "Mustang",
//                 ano: 2023,
//                 motor: 5.0,
//                 cavalos: 450,
//                 torque: 53.8,
//                 aceleracao: 4.3,
//                 preco: 450000,
//                 cluster: 3,
//                 descricao: "Ícone americano com motor V8 e desempenho impressionante."
//             }
//         ];
        
//         // Histórico de recomendações
//         let recommendationHistory = [];
        
//         // Elementos DOM
//         const carForm = document.getElementById('carForm');
//         const resultSection = document.getElementById('resultSection');
//         const initialPlaceholder = document.getElementById('initialPlaceholder');
//         const loadingIndicator = document.getElementById('loadingIndicator');
//         const historySection = document.getElementById('historySection');
//         const historyList = document.getElementById('historyList');
//         const compareBtn = document.getElementById('compareBtn');
//         const apiStatus = document.getElementById('apiStatus');
        
//         // Elementos de resultado
//         const carImage = document.getElementById('carImage');
//         const clusterBadge = document.getElementById('clusterBadge');
//         const carName = document.getElementById('carName');
//         const carDescription = document.getElementById('carDescription');
//         const specAno = document.getElementById('specAno');
//         const specMotor = document.getElementById('specMotor');
//         const specCavalos = document.getElementById('specCavalos');
//         const specTorque = document.getElementById('specTorque');
//         const specAceleracao = document.getElementById('specAceleracao');
//         const specPreco = document.getElementById('specPreco');
        
//         // FUNÇÃO PRINCIPAL - Busca imagem na API do Unsplash
//         async function fetchCarImageFromUnsplash(marca, modelo) {
//             const searchTerm = `${marca} ${modelo} car automotive`;
//             const url = `https://api.unsplash.com/search/photos?query=${encodeURIComponent(searchTerm)}&client_id=${UNSPLASH_ACCESS_KEY}&per_page=1`;
            
//             try {
//                 apiStatus.innerHTML = '🔍 Conectando com API Unsplash...';
                
//                 const response = await fetch(url);
                
//                 if (!response.ok) {
//                     throw new Error(`Erro HTTP: ${response.status}`);
//                 }
                
//                 const data = await response.json();
                
//                 if (data.results && data.results.length > 0) {
//                     apiStatus.innerHTML = `✅ Imagem encontrada! (${data.total} resultados)`;
//                     return data.results[0].urls.regular;
//                 } else {
//                     apiStatus.innerHTML = '⚠️ Nenhuma imagem específica encontrada';
//                     return getDefaultCarImage(marca, modelo);
//                 }
                
//             } catch (error) {
//                 console.error('Erro na API Unsplash:', error);
//                 apiStatus.innerHTML = '❌ Erro na API - usando imagem padrão';
//                 return getDefaultCarImage(marca, modelo);
//             }
//         }
        
//         // Fallback para imagens pré-definidas
//         function getDefaultCarImage(marca, modelo) {
//             const imageMap = {
//                 "Nissan GT-R Nismo": "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?ixlib=rb-4.0.3&w=1170",
//                 "Toyota Corolla": "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?ixlib=rb-4.0.3&w=1170",
//                 "Volkswagen Golf GTI": "https://images.unsplash.com/photo-1603584173870-7f23fdae1b7a?ixlib=rb-4.0.3&w=1170",
//                 "Ford Mustang": "https://images.unsplash.com/photo-1544636331-e26879cd4d9b?ixlib=rb-4.0.3&w=1170"
//             };
            
//             const key = `${marca} ${modelo}`;
//             return imageMap[key] || "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?ixlib=rb-4.0.3&w=1170";
//         }
        
//         // Função para normalizar valores (simulação do KNIME)
//         function normalizeValues(carData) {
//             return {
//                 ano: (carData.ano - 2000) / 25,
//                 motor: carData.motor / 8,
//                 cavalos: carData.cavalos / 800,
//                 torque: carData.torque / 80,
//                 aceleracao: (30 - carData.aceleracao) / 28,
//                 preco: carData.preco / 800000
//             };
//         }
        
//         // Função para calcular distância euclidiana
//         function euclideanDistance(car1, car2) {
//             const norm1 = normalizeValues(car1);
//             const norm2 = normalizeValues(car2);
            
//             let sum = 0;
//             sum += Math.pow(norm1.ano - norm2.ano, 2);
//             sum += Math.pow(norm1.motor - norm2.motor, 2);
//             sum += Math.pow(norm1.cavalos - norm2.cavalos, 2);
//             sum += Math.pow(norm1.torque - norm2.torque, 2);
//             sum += Math.pow(norm1.aceleracao - norm2.aceleracao, 2);
//             sum += Math.pow(norm1.preco - norm2.preco, 2);
            
//             return Math.sqrt(sum);
//         }
        
//         // Função para encontrar o carro mais similar
//         function findMostSimilarCar(userCar) {
//             let minDistance = Infinity;
//             let mostSimilarCar = null;
            
//             sampleCars.forEach(car => {
//                 const distance = euclideanDistance(userCar, car);
//                 if (distance < minDistance) {
//                     minDistance = distance;
//                     mostSimilarCar = car;
//                 }
//             });
            
//             return mostSimilarCar;
//         }
        
//         // Função para exibir resultado
//         async function displayResult(car) {
//             carName.textContent = `${car.marca} ${car.modelo}`;
//             carDescription.textContent = car.descricao;
//             specAno.textContent = car.ano;
//             specMotor.textContent = `${car.motor}L`;
//             specCavalos.textContent = `${car.cavalos} HP`;
//             specTorque.textContent = `${car.torque} kgf·m`;
//             specAceleracao.textContent = `${car.aceleracao}s`;
//             specPreco.textContent = `R$ ${car.preco.toLocaleString('pt-BR')}`;
//             clusterBadge.textContent = `CLUSTER ${car.cluster}`;
            
//             // BUSCA IMAGEM NA API UNSPLASH - FUNCIONANDO!
//             const imageUrl = await fetchCarImageFromUnsplash(car.marca, car.modelo);
//             carImage.src = imageUrl;
//             carImage.alt = `${car.marca} ${car.modelo}`;
            
//             initialPlaceholder.style.display = 'none';
//             resultSection.style.display = 'block';
//         }
        
//         // Função para adicionar ao histórico
//         function addToHistory(userCar, recommendedCar) {
//             const historyItem = {
//                 id: Date.now(),
//                 userCar: {...userCar},
//                 recommendedCar: {...recommendedCar},
//                 timestamp: new Date().toLocaleString('pt-BR')
//             };
            
//             recommendationHistory.unshift(historyItem);
            
//             if (recommendationHistory.length > 5) {
//                 recommendationHistory = recommendationHistory.slice(0, 5);
//             }
            
//             updateHistoryDisplay();
//         }
        
//         // Função para atualizar a exibição do histórico
//         function updateHistoryDisplay() {
//             if (recommendationHistory.length === 0) {
//                 historySection.style.display = 'none';
//                 return;
//             }
            
//             historySection.style.display = 'block';
//             historyList.innerHTML = '';
            
//             recommendationHistory.forEach(item => {
//                 const historyElement = document.createElement('div');
//                 historyElement.className = 'history-item';
//                 historyElement.innerHTML = `
//                     <h6>${item.recommendedCar.marca} ${item.recommendedCar.modelo}</h6>
//                     <small class="text-muted">Recomendado em: ${item.timestamp}</small>
//                     <br>
//                     <small>Baseado em: Ano ${item.userCar.ano}, ${item.userCar.motor}L, ${item.userCar.cavalos} HP</small>
//                 `;
//                 historyList.appendChild(historyElement);
//             });
//         }
        
//         // Event listener para o formulário
//         carForm.addEventListener('submit', async function(e) {
//             e.preventDefault();
            
//             loadingIndicator.style.display = 'block';
//             resultSection.style.display = 'none';
            
//             // Coletar dados do formulário
//             const userCar = {
//                 ano: parseInt(document.getElementById('ano').value),
//                 motor: parseFloat(document.getElementById('tamanhoMotor').value),
//                 cavalos: parseInt(document.getElementById('cavalos').value),
//                 torque: parseFloat(document.getElementById('torque').value),
//                 aceleracao: parseFloat(document.getElementById('aceleracao').value),
//                 preco: parseInt(document.getElementById('preco').value)
//             };
            
//             // Simular processamento do KNIME
//             setTimeout(async () => {
//                 const recommendedCar = findMostSimilarCar(userCar);
//                 await displayResult(recommendedCar);
//                 addToHistory(userCar, recommendedCar);
                
//                 // Esconder indicador de carregamento
//                 loadingIndicator.style.display = 'none';
//             }, 2000);
//         });
        
//         // Event listener para o botão de comparar
//         compareBtn.addEventListener('click', function() {
//             carForm.reset();
//             resultSection.style.display = 'none';
//             initialPlaceholder.style.display = 'block';
            
//             document.querySelector('.form-section').scrollIntoView({ behavior: 'smooth' });
//         });
        
//         // Preencher formulário com dados de exemplo para demonstração
//         window.addEventListener('load', function() {
//             document.getElementById('ano').value = 2022;
//             document.getElementById('tamanhoMotor').value = 2.0;
//             document.getElementById('cavalos').value = 200;
//             document.getElementById('torque').value = 30.5;
//             document.getElementById('aceleracao').value = 7.5;
//             document.getElementById('preco').value = 150000;
//         });
        
//         // Ajustar canvas quando a janela for redimensionada
//         window.addEventListener('resize', function() {
//             canvas.width = window.innerWidth;
//             canvas.height = window.innerHeight;
//         });
//     </script>

// Auto-show Bootstrap toast for image source if present
document.addEventListener('DOMContentLoaded', function () {
	const toastEl = document.getElementById('imageSourceToast');
	if (!toastEl) {
		console.debug('[Toast] imageSourceToast element not found.');
		return;
	}

	function attemptShow(reason) {
		try {
			if (window.bootstrap && bootstrap.Toast) {
				let instance = bootstrap.Toast.getInstance(toastEl);
				if (!instance) {
					instance = new bootstrap.Toast(toastEl, { delay: 5000, autohide: true });
				}
				instance.show();
				console.debug('[Toast] Shown successfully (' + reason + ').');
				return true;
			} else {
				console.debug('[Toast] bootstrap.Toast not ready yet (' + reason + ').');
				return false;
			}
		} catch (e) {
			console.warn('[Toast] Error while showing toast (' + reason + '):', e);
			return false;
		}
	}

	// Immediate attempt
	if (!attemptShow('initial')) {
		// Retry after small delays (in case bundle loads slightly later)
		setTimeout(() => attemptShow('retry 1 (200ms)'), 200);
		setTimeout(() => attemptShow('retry 2 (500ms)'), 500);
		setTimeout(() => attemptShow('retry 3 (1000ms)'), 1000);
	}
});
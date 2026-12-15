/* ============================================================
   Txapita Ride — PWA Passageiro
   ============================================================ */

const API = (window.TXAPITA_API_URL || '').replace(/\/+$/, '');
const WS_URL = `${API || window.location.origin}/ws`;
const MAXIXE_CENTER = { lat: -23.8629, lng: 35.3467 };
const MAX_DISTANCIA_VALIDA_KM = 100;
const OSM_TILE_URL = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
const OSM_ATTRIBUTION = '&copy; OpenStreetMap contributors';

// ============================================================
// ESTADO
// ============================================================
const estado = {
    token: localStorage.getItem('txp_token') || null,
    passageiroId: localStorage.getItem('txp_id') || null,
    nome: localStorage.getItem('txp_nome') || null,

    localizacaoAtual: null,
    origemNome: 'A obter...',
    destinoEscolhido: null,
    destinoNome: null,

    tipoVeiculo: 'TXOPELA',
    precoBase: 130,
    valorBase: 130,
    bagagem: false,
    urgente: false,

    corridaAtual: null,
    stompClient: null,
    mapa: null,
    mapaAceite: null,
    mapaViagem: null,
    marcadorEu: null,
    marcadorDestino: null,
    marcadoresReferencia: [],

    modoSelecao: 'destino',
    notaSelecionada: 0,
    contrapropostaPendente: null,
    cacheLocais: [],
    pedidoEmCurso: false,
};

// ============================================================
// UTILITÁRIOS
// ============================================================
function toast(msg, tipo = '') {
    const el = document.getElementById('toast');
    if (!el) return;
    el.textContent = msg;
    el.className = 'toast mostrar ' + tipo;
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.classList.remove('mostrar'), 3000);
}

function mostrarEcra(id) {
    document.querySelectorAll('.ecra').forEach(e => e.classList.remove('ativo'));
    document.getElementById(id).classList.add('ativo');
}

function authHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + estado.token
    };
}

function distanciaKm(lat1, lng1, lat2, lng2) {
    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLng = (lng2 - lng1) * Math.PI / 180;
    const a = Math.sin(dLat / 2) ** 2 +
        Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
        Math.sin(dLng / 2) ** 2;
    return 2 * R * Math.asin(Math.sqrt(a));
}

// ============================================================
// LOGIN / REGISTO
// ============================================================
document.querySelectorAll('.tab').forEach(tab => {
    tab.addEventListener('click', () => {
        document.querySelectorAll('.tab').forEach(t => t.classList.remove('ativo'));
        document.querySelectorAll('.form').forEach(f => f.classList.remove('ativo'));
        tab.classList.add('ativo');
        document.getElementById('form-' + tab.dataset.tab).classList.add('ativo');
    });
});

async function fazerLogin() {
    const telefone = document.getElementById('login-telefone').value.trim();
    const senha = document.getElementById('login-senha').value;
    const erroEl = document.getElementById('login-erro');
    erroEl.textContent = '';
    if (!telefone || !senha) { erroEl.textContent = 'Preenche telefone e senha'; return; }

    try {
        const resp = await fetch(`${API}/api/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ telefone, senha, tipo: 'PASSAGEIRO' })
        });
        const data = await resp.json();
        if (!resp.ok) { erroEl.textContent = data.erro || 'Erro ao entrar'; return; }
        guardarSessao(data);
        iniciarAppPassageiro();
    } catch (e) {
        erroEl.textContent = 'Erro de rede';
    }
}

async function fazerRegisto() {
    const nome = document.getElementById('reg-nome').value.trim();
    const telefone = document.getElementById('reg-telefone').value.trim();
    const senha = document.getElementById('reg-senha').value;
    const erroEl = document.getElementById('reg-erro');
    erroEl.textContent = '';
    if (!nome || !telefone || senha.length < 6) {
        erroEl.textContent = 'Preenche tudo (senha mín. 6)';
        return;
    }
    try {
        const resp = await fetch(`${API}/api/auth/register/passageiro`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nome, telefone, senha })
        });
        const data = await resp.json();
        if (!resp.ok) { erroEl.textContent = data.erro || 'Erro'; return; }
        guardarSessao(data);
        iniciarAppPassageiro();
    } catch (e) {
        erroEl.textContent = 'Erro de rede';
    }
}

function guardarSessao(data) {
    estado.token = data.accessToken;
    estado.passageiroId = data.id;
    estado.nome = data.nome;
    localStorage.setItem('txp_token', data.accessToken);
    localStorage.setItem('txp_id', data.id);
    localStorage.setItem('txp_nome', data.nome);
    if (data.telefone) {
        localStorage.setItem('txp_telefone', data.telefone);
    }
}

function terminarSessao() {
    if (!confirm('Queres sair da conta?')) return;
    localStorage.clear();
    location.reload();
}

// ============================================================
// INICIALIZAÇÃO
// ============================================================
function iniciarAppPassageiro() {
    document.getElementById('nome-passageiro').textContent = estado.nome || 'Passageiro';
    mostrarEcra('ecra-mapa');
    setTimeout(async () => {
        await carregarCacheLocais();
        inicializarMapa();
        obterLocalizacaoAtual();
        conectarWebSocket();
        atualizarPreco();
    }, 100);
}

// ============================================================
// MAPA
// ============================================================
function criarCamadaMapa() {
    return L.tileLayer(OSM_TILE_URL, {
        maxZoom: 19,
        attribution: OSM_ATTRIBUTION,
    });
}

function inicializarMapa() {
    if (estado.mapa) return;

    estado.mapa = L.map('mapa', {
        zoomControl: false,
        attributionControl: true,
    }).setView([MAXIXE_CENTER.lat, MAXIXE_CENTER.lng], 14);

    criarCamadaMapa().addTo(estado.mapa);

    // Clique no mapa
    estado.mapa.on('click', (e) => tratarCliqueMapa(e.latlng.lat, e.latlng.lng));

    // Redesenhar marcadores conforme o zoom muda
    estado.mapa.on('zoomend', () => {
        desenharReferencias(estado.cacheLocais);
    });
}

// ============================================================
// CACHE E MARCADORES
// ============================================================
async function carregarCacheLocais() {
    try {
        const resp = await fetch(`${API}/api/locais`);
        estado.cacheLocais = await resp.json();
    } catch (e) { /* ignorar */ }
}

const ICONE_CAT = {
    FACULDADE: '🎓', MERCADO: '🛒', HOSPITAL: '🏥',
    BAIRRO: '🏘️', PRAIA: '🏖️', SERVICO: '🏛️',
    HOTEL: '🏨', OUTRO: '📍'
};

let clusterReferencias = null;

function desenharReferencias(lista) {
    // Remove cluster anterior se existir
    if (clusterReferencias) {
        estado.mapa.removeLayer(clusterReferencias);
        clusterReferencias = null;
    }
    estado.marcadoresReferencia = [];

    if (!estado.mapa) return;

    const zoom = estado.mapa.getZoom();

    // 🔒 Só mostra marcadores se zoom >= 13 (evita amontoado ao afastar)
    if (zoom < 13) return;

    // Cria grupo de cluster
    clusterReferencias = L.markerClusterGroup({
        maxClusterRadius: 50,         // raio em px para agrupar
        spiderfyOnMaxZoom: true,       // ao clicar, "abre" os marcadores
        showCoverageOnHover: false,
        zoomToBoundsOnClick: true,
        disableClusteringAtZoom: 16,   // a partir do zoom 16, mostra todos (sem cluster)
        iconCreateFunction: function(cluster) {
            const count = cluster.getChildCount();
            let tamanho = 'small';
            if (count >= 10) tamanho = 'medium';
            if (count >= 20) tamanho = 'large';

            return L.divIcon({
                html: '<div style="' +
                    'background: linear-gradient(135deg, #00A85E 0%, #008A4C 100%);' +
                    'color: white;' +
                    'border-radius: 50%;' +
                    'width: 44px; height: 44px;' +
                    'display: flex; align-items: center; justify-content: center;' +
                    'font-weight: 900; font-size: 15px;' +
                    'border: 3px solid white;' +
                    'box-shadow: 0 4px 16px rgba(0,168,94,0.5);">' +
                    count + '</div>',
                className: 'cluster-marker-' + tamanho,
                iconSize: L.point(44, 44)
            });
        }
    });

    // Adiciona cada marcador ao cluster
    lista.forEach(local => {
        const icone = L.divIcon({
            className: '',
            html: `
                <div style="
                    background: white;
                    color: #1A202C;
                    font-size: 11px;
                    font-weight: 700;
                    padding: 4px 10px;
                    border-radius: 100px;
                    white-space: nowrap;
                    box-shadow: 0 2px 8px rgba(0,0,0,0.3);
                    border: 1.5px solid white;
                    cursor: pointer;
                ">${ICONE_CAT[local.categoria] || '📍'} ${local.nome}</div>
            `,
            iconSize: [140, 26],
            iconAnchor: [70, 13]
        });

        const m = L.marker([local.latitude, local.longitude], { icon: icone });
        m.on('click', () => selecionarLocal(local));
        clusterReferencias.addLayer(m);
    });

    estado.mapa.addLayer(clusterReferencias);
}

// ============================================================
// LOCALIZAÇÃO
// ============================================================
function obterLocalizacaoAtual() {
    atualizarCardOrigem('A obter GPS...', false);
    mostrarOpcoesGps(false);

    if (!navigator.geolocation) { usarFallbackMaxixe(); return; }
    navigator.geolocation.getCurrentPosition(
        (pos) => {
            const { latitude, longitude } = pos.coords;
            const dist = distanciaKm(latitude, longitude, MAXIXE_CENTER.lat, MAXIXE_CENTER.lng);
            if (dist > MAX_DISTANCIA_VALIDA_KM) {
                toast('GPS parece incorreto', 'aviso');
                usarFallbackMaxixe();
                return;
            }
            definirOrigem(latitude, longitude, 'Estás aqui (GPS)');
            estado.mapa.setView([latitude, longitude], 15);
        },
        () => {
            toast('GPS indisponível', 'aviso');
            usarFallbackMaxixe();
        },
        { enableHighAccuracy: true, timeout: 8000, maximumAge: 0 }
    );
}

function usarFallbackMaxixe() {
    if (!estado.mapa) return;
    estado.mapa.setView([MAXIXE_CENTER.lat, MAXIXE_CENTER.lng], 14);
    atualizarCardOrigem('GPS indisponível — escolhe a origem', true);
    mostrarOpcoesGps(true);
}

function usarMaxixeCentro() {
    if (!estado.mapa) return;
    definirOrigem(MAXIXE_CENTER.lat, MAXIXE_CENTER.lng, 'Maxixe centro');
    estado.mapa.setView([MAXIXE_CENTER.lat, MAXIXE_CENTER.lng], 15);
    mostrarOpcoesGps(false);
    toast('Origem definida: Maxixe centro', 'sucesso');
}

function centrarNoGPS() {
    if (!navigator.geolocation) { toast('GPS indisponível', 'erro'); return; }
    navigator.geolocation.getCurrentPosition(
        (pos) => {
            estado.mapa.setView([pos.coords.latitude, pos.coords.longitude], 16);
            toast('Centrado');
        },
        () => toast('GPS indisponível', 'aviso')
    );
}

function definirOrigem(lat, lng, label) {
    estado.localizacaoAtual = { lat, lng };
    estado.origemNome = label;

    // Atualiza o card visual
    atualizarCardOrigem(label, false);
    mostrarOpcoesGps(false);

    if (estado.marcadorEu) estado.mapa.removeLayer(estado.marcadorEu);
    estado.marcadorEu = L.marker([lat, lng], {
        icon: L.divIcon({
            className: '',
            html: '<div style="background:#00A85E;width:22px;height:22px;border-radius:50%;border:4px solid white;box-shadow:0 0 0 4px rgba(0,168,94,0.3)"></div>',
            iconSize: [22, 22], iconAnchor: [11, 11]
        })
    }).addTo(estado.mapa);

    const rotaOrigem = document.getElementById('rota-origem');
    if (rotaOrigem) rotaOrigem.textContent = label;
    verificarPodePedir();
}

function definirDestino(lat, lng, nome) {
    estado.destinoEscolhido = { lat, lng };
    estado.destinoNome = nome || `${lat.toFixed(4)}, ${lng.toFixed(4)}`;

    if (estado.marcadorDestino) estado.mapa.removeLayer(estado.marcadorDestino);
    estado.marcadorDestino = L.marker([lat, lng], {
        icon: L.divIcon({
            className: '',
            html: '<div style="background:#FF6B35;width:22px;height:22px;border-radius:50%;border:4px solid white;box-shadow:0 4px 12px rgba(0,0,0,0.3)"></div>',
            iconSize: [22, 22], iconAnchor: [11, 11]
        })
    }).addTo(estado.mapa);

    // Badge de preço no topo
    const badge = document.getElementById('badge-preco');
    if (badge) {
        badge.style.display = 'block';
        document.getElementById('badge-valor').textContent = calcularTotal() + ' MT';
    }

    // Ir para o sheet de viagem
    document.getElementById('sheet-pedir').classList.remove('ativo');
    document.getElementById('sheet-trip').classList.add('ativo');
    document.getElementById('sheet').classList.remove('colapsado');

    // Atualizar rota
    document.getElementById('rota-origem').textContent = estado.origemNome;
    document.getElementById('rota-destino').textContent = estado.destinoNome;

    ocultarModoMapa();
    verificarPodePedir();
}

// ============================================================
// CLIQUE NO MAPA
// ============================================================
function tratarCliqueMapa(lat, lng) {
    if (estado.modoSelecao === 'origem') {
        definirOrigem(lat, lng, `${lat.toFixed(4)}, ${lng.toFixed(4)}`);
        estado.modoSelecao = 'destino';
        if (estado.destinoEscolhido) {
            ocultarModoMapa();
            document.getElementById('sheet').classList.remove('colapsado');
            toast('Origem definida', 'sucesso');
        } else {
            estado.modoSelecao = 'destino';
            mostrarModoMapa('destino');
            toast('Origem definida. Agora escolhe o destino.', 'sucesso');
        }
    } else {
        const nome = `${lat.toFixed(4)}, ${lng.toFixed(4)}`;
        definirDestino(lat, lng, `Ponto (${nome})`);
        ocultarModoMapa();
        toast('Destino definido', 'sucesso');
    }
}

function ativarMapaDestino() {
    estado.modoSelecao = 'destino';
    document.getElementById('sheet').classList.add('colapsado');
    mostrarModoMapa('destino');
}

function ativarMapaOrigem() {
    estado.modoSelecao = 'origem';
    document.getElementById('sheet').classList.add('colapsado');
    mostrarModoMapa('origem');
}

function mostrarModoMapa(tipo) {
    const banner = document.getElementById('mapa-modo-banner');
    const texto = document.getElementById('mapa-modo-texto');
    const icone = document.getElementById('mapa-modo-icone');
    if (!banner || !texto || !icone) return;

    const origem = tipo === 'origem';
    texto.textContent = origem
        ? 'A escolher origem — toca no mapa'
        : 'A escolher destino — toca no mapa';
    icone.textContent = origem ? '📍' : '🎯';
    banner.hidden = false;
}

function ocultarModoMapa() {
    const banner = document.getElementById('mapa-modo-banner');
    if (banner) banner.hidden = true;
}

function cancelarSelecaoMapa() {
    ocultarModoMapa();
    estado.modoSelecao = 'destino';
    document.getElementById('sheet').classList.remove('colapsado');
}

// ============================================================
// PESQUISA (modal fullscreen)
// ============================================================
let debouncePesquisa = null;

function abrirPesquisa() {
    document.getElementById('modal-pesquisa').classList.add('ativo');
    document.getElementById('input-pesquisa').value = '';
    document.getElementById('resultados-pesquisa').innerHTML = '';

    // Mostrar TODOS os locais ao abrir (não esperar por texto)
    if (estado.cacheLocais && estado.cacheLocais.length > 0) {
        renderResultados(estado.cacheLocais, '');
    }

    setTimeout(() => document.getElementById('input-pesquisa').focus(), 200);
}

function fecharPesquisa() {
    document.getElementById('modal-pesquisa').classList.remove('ativo');
    document.getElementById('input-pesquisa').blur();
}

function pesquisarTexto(termo) {
    clearTimeout(debouncePesquisa);
    const resultados = document.getElementById('resultados-pesquisa');
    const valor = (termo || '').trim();

    // Se vazio, mostra todos
    if (valor.length === 0) {
        if (estado.cacheLocais && estado.cacheLocais.length > 0) {
            renderResultados(estado.cacheLocais, '');
        }
        return;
    }

    // Se 1 caractere, mostra os que começam com esse caractere
    if (valor.length === 1) {
        const lista = estado.cacheLocais.filter(l =>
            l.nome.toLowerCase().startsWith(valor.toLowerCase())
        );
        renderResultados(lista, valor);
        return;
    }

    // 2+ caracteres: pesquisa normal
    debouncePesquisa = setTimeout(() => {
        const lista = estado.cacheLocais.filter(l =>
            l.nome.toLowerCase().includes(valor.toLowerCase())
        );
        renderResultados(lista, valor);
    }, 200);
}

function escapeHtml(valor) {
    return String(valor == null ? '' : valor).replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));
}

function renderResultados(lista, termo) {
    const resultados = document.getElementById('resultados-pesquisa');
    if (lista.length === 0) {
        resultados.innerHTML = `
            <div class="resultado-vazio">
                Sem resultados para "${escapeHtml(termo)}"<br>
                <small style="opacity:0.6;">Tenta "Mercado" ou toca no mapa</small>
            </div>
        `;
        return;
    }

    // Contador no topo
    const header = termo
        ? `<div style="padding: 8px 20px; font-size: 11px; color: #94A3B8; font-weight: 700; text-transform: uppercase; letter-spacing: 1px;">${lista.length} resultado${lista.length > 1 ? 's' : ''}</div>`
        : `<div style="padding: 8px 20px; font-size: 11px; color: #94A3B8; font-weight: 700; text-transform: uppercase; letter-spacing: 1px;">${lista.length} locais disponíveis</div>`;

    // Limita a 50 resultados visíveis
    const visiveis = lista.slice(0, 50);

    resultados.innerHTML = header + visiveis.map(l => `
        <div class="resultado" onclick='selecionarLocal(${JSON.stringify(l).replace(/'/g, "&#39;")})'>
            <div class="resultado-icone">${ICONE_CAT[l.categoria] || '📍'}</div>
            <div class="resultado-info">
                <div class="resultado-nome">${escapeHtml(l.nome)}</div>
                <div class="resultado-desc">${escapeHtml(l.descricao || l.categoria)}</div>
            </div>
        </div>
    `).join('');

    if (lista.length > 50) {
        resultados.innerHTML += `<div class="resultado-vazio" style="padding: 20px;">... e mais ${lista.length - 50} locais. Escreve para filtrar.</div>`;
    }
}

function selecionarLocal(local) {
    definirDestino(local.latitude, local.longitude, local.nome);
    fecharPesquisa();
    estado.mapa.setView([local.latitude, local.longitude], 16);
    toast('Destino: ' + local.nome, 'sucesso');
    buscarEstimativa();
}

async function atalho(categoria) {
    const lista = estado.cacheLocais.filter(l => l.categoria === categoria);
    if (lista.length === 0) { toast('Sem locais', 'aviso'); return; }

    // Se o modal estiver aberto, mostra lá
    const modal = document.getElementById('modal-pesquisa');
    if (modal.classList.contains('ativo')) {
        renderResultados(lista, categoria);
        return;
    }

    // Se for só 1, seleciona direto
    if (lista.length === 1) {
        selecionarLocal(lista[0]);
        return;
    }

    // Senão abre modal com resultados
    abrirPesquisa();
    setTimeout(() => renderResultados(lista, categoria), 200);
}

// ============================================================
// VEÍCULOS, EXTRAS, PREÇO
// ============================================================
function escolherVeiculo(tipo, precoBase) {
    estado.tipoVeiculo = tipo;
    estado.precoBase = precoBase;
    estado.valorBase = precoBase;

    document.querySelectorAll('.veiculo').forEach(v => {
        v.classList.toggle('ativo', v.dataset.tipo === tipo);
    });
    atualizarPreco();
}

function toggleBagagem() {
    estado.bagagem = !estado.bagagem;
    document.getElementById('extra-bagagem').classList.toggle('ativo', estado.bagagem);
    atualizarPreco();
}

function toggleUrgente() {
    estado.urgente = !estado.urgente;
    document.getElementById('extra-urgente').classList.toggle('ativo', estado.urgente);
    atualizarPreco();
}

function calcularTotal() {
    let total = estado.valorBase;
    if (estado.bagagem) total += 20;
    if (estado.urgente) total += 30;
    return total;
}

function atualizarPreco() {
    const total = calcularTotal();
    const precoEl = document.getElementById('preco-total');
    if (precoEl) precoEl.textContent = total + ' MT';
    const badge = document.getElementById('badge-valor');
    if (badge) badge.textContent = total + ' MT';
    const espera = document.getElementById('espera-valor');
    if (espera) espera.textContent = total + ' MT';
}

function verificarPodePedir() {
    const botao = document.getElementById('btn-pedir');
    const texto = document.getElementById('btn-pedir-texto');
    if (!botao || !texto) return;

    const temOrigem = Boolean(estado.localizacaoAtual);
    const temDestino = Boolean(estado.destinoEscolhido);
    botao.disabled = !temOrigem || !temDestino || estado.pedidoEmCurso;

    if (!temOrigem) {
        texto.textContent = 'Escolher origem';
    } else if (!temDestino) {
        texto.textContent = 'Escolher destino';
    } else {
        texto.textContent = 'Pedir Txapita';
    }
}

// ============================================================
// PEDIR VIAGEM
// ============================================================
async function pedirViagem() {
    if (!estado.localizacaoAtual) {
        toast('Define a origem primeiro', 'aviso');
        return;
    }
    if (!estado.destinoEscolhido) {
        toast('Escolhe o destino primeiro', 'aviso');
        abrirPesquisa();
        return;
    }
    if (estado.pedidoEmCurso) return;

    const payload = {
        origemLat: estado.localizacaoAtual.lat,
        origemLng: estado.localizacaoAtual.lng,
        destinoLat: estado.destinoEscolhido.lat,
        destinoLng: estado.destinoEscolhido.lng,
        origemEndereco: estado.origemNome,
        destinoEndereco: estado.destinoNome,
        valorOferecido: estado.valorBase,
        modoUrgente: estado.urgente,
        bagagem: estado.bagagem,
        tipoVeiculo: estado.tipoVeiculo
    };

    estado.pedidoEmCurso = true;
    definirEstadoPedido(true);

    try {
        const resp = await fetch(`${API}/api/corridas/solicitar`, {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify(payload)
        });
        const data = await resp.json();
        if (!resp.ok) {
            toast(data.erro || 'Erro', 'erro');
            return;
        }
        estado.corridaAtual = data;
        mostrarEcra('ecra-espera');
        subscreverCorrida(data.id);
    } catch (e) {
        toast('Erro de rede', 'erro');
    } finally {
        if (estado.pedidoEmCurso) {
            estado.pedidoEmCurso = false;
            definirEstadoPedido(false);
        }
    }
}

function definirEstadoPedido(carregando) {
    const botao = document.getElementById('btn-pedir');
    const texto = document.getElementById('btn-pedir-texto');
    if (!botao || !texto) return;

    botao.classList.toggle('carregando', carregando);
    botao.disabled = carregando;
    texto.textContent = carregando ? 'A procurar motorista...' : 'Pedir Txapita';
    if (!carregando) verificarPodePedir();
}

// ============================================================
// SHEET (arrastar)
// ============================================================
function toggleSheet() {
    const sheet = document.getElementById('sheet');
    sheet.classList.toggle('colapsado');
}

function editarOrigem() {
    ativarMapaOrigem();
}

function editarDestino() {
    abrirPesquisa();
}

// ============================================================
// CANCELAR
// ============================================================
function cancelarPedido() {
    confirmarAcao({
        icone: '🚖',
        titulo: 'Cancelar pedido?',
        descricao: 'Vais parar de procurar motorista para esta viagem.',
        labelBotao: 'Sim, cancelar',
        onConfirmar: () => cancelarCorridaAtual(),
    });
}

function cancelarViagem() {
    // Verifica se está dentro dos 2 min grátis
    const corrida = estado.corridaAtual;
    let avisoTaxa = '';

    if (corrida && corrida.aceitoEm) {
        const agora = new Date();
        const aceito = new Date(corrida.aceitoEm);
        const minutos = (agora - aceito) / 1000 / 60;
        if (minutos > 2) {
            avisoTaxa = ' ⚠️ Pode ser aplicada uma taxa de cancelamento de 30 MT.';
        }
    }

    confirmarAcao({
        icone: '⚠️',
        titulo: 'Cancelar viagem?',
        descricao: 'O motorista está a caminho. Se cancelares agora, fica sem efeito.' + avisoTaxa,
        labelBotao: 'Sim, cancelar',
        onConfirmar: () => cancelarCorridaAtual(),
    });
}

async function cancelarCorridaAtual() {
    if (!estado.corridaAtual) return;
    try {
        await fetch(`${API}/api/corridas/${estado.corridaAtual.id}/cancelar?porPassageiro=true`, {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify({ motivo: 'Cancelado pelo passageiro' })
        });
        toast('Cancelado', 'aviso');
        reiniciarPedido();
    } catch (e) { toast('Erro', 'erro'); }
}

function reiniciarPedido() {
    estado.corridaAtual = null;
    estado.destinoEscolhido = null;
    estado.destinoNome = null;
    estado.valorBase = estado.precoBase;
    estado.urgente = false;
    estado.bagagem = false;

    document.getElementById('extra-urgente').classList.remove('ativo');
    document.getElementById('extra-bagagem').classList.remove('ativo');

    if (estado.marcadorDestino) {
        estado.mapa.removeLayer(estado.marcadorDestino);
        estado.marcadorDestino = null;
    }

    document.getElementById('sheet-trip').classList.remove('ativo');
    document.getElementById('sheet-pedir').classList.add('ativo');
    document.getElementById('badge-preco').style.display = 'none';

    atualizarPreco();
    mostrarEcra('ecra-mapa');
    setTimeout(() => estado.mapa && estado.mapa.invalidateSize(), 100);
}

// ============================================================
// WEBSOCKET
// ============================================================
function conectarWebSocket() {
    try {
        const socket = new SockJS(WS_URL);
        estado.stompClient = Stomp.over(socket);
        estado.stompClient.debug = null;
        estado.stompClient.connect({ Authorization: 'Bearer ' + estado.token }, () => {
            console.log('[WS] conectado');
        }, () => {
            setTimeout(conectarWebSocket, 5000);
        });
    } catch (e) {
        console.warn('[WS] erro', e);
    }
}

function subscreverCorrida(corridaId) {
    if (!estado.stompClient) return;
    estado.stompClient.subscribe('/topic/corrida/' + corridaId, (msg) => {
        const payload = JSON.parse(msg.body);
        tratarAtualizacaoCorrida(payload.corrida);
    });
}

function tratarAtualizacaoCorrida(corrida) {
    if (!corrida) return;
    estado.corridaAtual = corrida;
    switch (corrida.status) {
        case 'ACEITA': mostrarEcraAceite(corrida); break;
        case 'CONTRAPROPOSTA': mostrarContraproposta(corrida); break;
        case 'EM_ANDAMENTO': mostrarEcraViagem(corrida); break;
        case 'CONCLUIDA': mostrarEcraAvaliacao(corrida); break;
        case 'CANCELADA_PASSAGEIRO':
        case 'CANCELADA_MOTORISTA':
            toast('Viagem cancelada', 'aviso');
            reiniciarPedido();
            break;
        case 'EMERGENCIA_CRITICA':
            toast('🚨 Emergência registada', 'erro');
            break;
    }
}

// ============================================================
// ECRÃS ACEITE / VIAGEM
// ============================================================
// O PIN não vem nas mensagens WebSocket; só o passageiro o obtém pela API.
async function carregarPin(corridaId) {
    try {
        const resp = await fetch(`${API}/api/corridas/${corridaId}`, { headers: authHeaders() });
        if (!resp.ok) return;
        const corrida = await resp.json();
        if (corrida.pinValidacao) {
            document.getElementById('pin-mostrado').textContent = corrida.pinValidacao;
        }
    } catch (e) {
        console.warn('[PIN] erro', e);
    }
}

function mostrarEcraAceite(corrida) {
    mostrarEcra('ecra-aceite');
    document.getElementById('pin-mostrado').textContent = corrida.pinValidacao || '----';
    if (!corrida.pinValidacao) carregarPin(corrida.id);
    document.getElementById('motorista-nome').textContent =
        'Motorista #' + corrida.motoristaId;
    setTimeout(() => {
        if (!estado.mapaAceite) {
            estado.mapaAceite = L.map('mapa-aceite', {
                zoomControl: false, attributionControl: true
            }).setView([corrida.origemLat, corrida.origemLng], 15);
            criarCamadaMapa().addTo(estado.mapaAceite);
            L.marker([corrida.origemLat, corrida.origemLng]).addTo(estado.mapaAceite);
            L.marker([corrida.destinoLat, corrida.destinoLng]).addTo(estado.mapaAceite);
        }
        estado.mapaAceite.invalidateSize();
    }, 150);
}

function mostrarEcraViagem(corrida) {
    mostrarEcra('ecra-viagem');
    document.getElementById('valor-final').textContent =
        (corrida.valorFinal || corrida.valorOferecido) + ' MT';
    setTimeout(() => {
        if (!estado.mapaViagem) {
            estado.mapaViagem = L.map('mapa-viagem', {
                zoomControl: false, attributionControl: true
            }).setView([corrida.origemLat, corrida.origemLng], 14);
            criarCamadaMapa().addTo(estado.mapaViagem);
            L.marker([corrida.destinoLat, corrida.destinoLng]).addTo(estado.mapaViagem);
        }
        estado.mapaViagem.invalidateSize();
    }, 150);
}

// ============================================================
// CONTRAPROPOSTA
// ============================================================
function mostrarContraproposta(corrida) {
    estado.contrapropostaPendente = corrida;
    document.getElementById('modal-valor-txt').textContent =
        corrida.valorOferecido + ' MT';
    document.getElementById('modal-contraproposta').classList.add('ativo');
}

async function aceitarContraproposta() {
    if (!estado.contrapropostaPendente) return;
    try {
        await fetch(`${API}/api/corridas/${estado.contrapropostaPendente.id}/aceitar-contraproposta`, {
            method: 'POST', headers: authHeaders()
        });
        document.getElementById('modal-contraproposta').classList.remove('ativo');
        estado.contrapropostaPendente = null;
        toast('Proposta aceite!', 'sucesso');
    } catch (e) {
        toast('Erro', 'erro');
    }
}

async function rejeitarContraproposta() {
    if (!estado.contrapropostaPendente) return;
    try {
        await fetch(`${API}/api/corridas/${estado.contrapropostaPendente.id}/rejeitar-contraproposta`, {
            method: 'POST', headers: authHeaders()
        });
        document.getElementById('modal-contraproposta').classList.remove('ativo');
        estado.contrapropostaPendente = null;
        toast('A procurar outro motorista...', 'aviso');
        mostrarEcra('ecra-espera');
    } catch (e) {
        toast('Erro', 'erro');
    }
}

// ============================================================
// SOS
// ============================================================
function acionarSOS() {
    if (!estado.corridaAtual) { toast('SOS só em viagem ativa', 'aviso'); return; }
    if (!confirm('🆘 Acionar emergência?')) return;
    const lat = estado.localizacaoAtual?.lat || MAXIXE_CENTER.lat;
    const lng = estado.localizacaoAtual?.lng || MAXIXE_CENTER.lng;
    fetch(`${API}/api/corridas/${estado.corridaAtual.id}/panico?porPassageiro=true`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ latitude: lat, longitude: lng, observacao: 'Emergência' })
    }).then(() => toast('🆘 Ajuda acionada', 'erro'))
      .catch(() => toast('Erro', 'erro'));
}

// ============================================================
// AVALIAÇÃO
// ============================================================
function mostrarEcraAvaliacao() {
    mostrarEcra('ecra-avaliacao');
    estado.notaSelecionada = 0;
    document.querySelectorAll('.estrelas span').forEach(s => s.classList.remove('ativa'));
    document.getElementById('comentario-avaliacao').value = '';
}

document.querySelectorAll('.estrelas span').forEach(star => {
    star.addEventListener('click', () => {
        estado.notaSelecionada = parseInt(star.dataset.nota);
        document.querySelectorAll('.estrelas span').forEach(s => {
            s.classList.toggle('ativa', parseInt(s.dataset.nota) <= estado.notaSelecionada);
        });
    });
});

async function enviarAvaliacao() {
    if (estado.notaSelecionada === 0) { toast('Escolhe uma nota', 'aviso'); return; }
    const comentario = document.getElementById('comentario-avaliacao').value.trim();
    try {
        await fetch(`${API}/api/corridas/${estado.corridaAtual.id}/avaliar-motorista`, {
            method: 'POST', headers: authHeaders(),
            body: JSON.stringify({ nota: estado.notaSelecionada, comentario })
        });
        toast('Obrigado!', 'sucesso');
        reiniciarPedido();
    } catch (e) { toast('Erro', 'erro'); }
}

function saltarAvaliacao() { reiniciarPedido(); }

// ============================================================
// MAPA DO LOGIN
// ============================================================
function inicializarMapaLogin() {
    if (document._mapaLogin) return;
    if (typeof L === 'undefined') return;
    try {
        const m = L.map('mapa-login', {
            zoomControl: false, attributionControl: false,
            dragging: false, touchZoom: false, scrollWheelZoom: false,
            doubleClickZoom: false, boxZoom: false, keyboard: false,
        }).setView([MAXIXE_CENTER.lat, MAXIXE_CENTER.lng], 14);
        criarCamadaMapa().addTo(m);
        document._mapaLogin = m;
    } catch (e) { /* ignorar */ }
}


// ============================================================
// SISTEMA DE CONFIRMAÇÃO (substitui confirm() nativo)
// ============================================================
let _acaoPerigosaPendente = null;

function confirmarAcao(opcoes) {
    // opcoes: { titulo, descricao, icone, labelBotao, onConfirmar }
    document.getElementById('confirmar-icone').textContent = opcoes.icone || '⚠️';
    document.getElementById('confirmar-titulo').textContent = opcoes.titulo || 'Tens a certeza?';
    document.getElementById('confirmar-desc').textContent = opcoes.descricao || '';
    document.getElementById('btn-confirmar-perigo').textContent = opcoes.labelBotao || 'Sim, confirmar';
    _acaoPerigosaPendente = opcoes.onConfirmar;
    document.getElementById('modal-confirmar').classList.add('ativo');
}

function fecharConfirmacao() {
    document.getElementById('modal-confirmar').classList.remove('ativo');
    _acaoPerigosaPendente = null;
}

function confirmarAcaoPerigosa() {
    if (_acaoPerigosaPendente) {
        _acaoPerigosaPendente();
    }
    fecharConfirmacao();
}


// ============================================================
// MENU LATERAL
// ============================================================
function toggleMenu() {
    const menu = document.getElementById('menu-lateral');
    const overlay = document.getElementById('menu-overlay');
    const btn = document.getElementById('btn-hamburguer');

    const estaAberto = menu.classList.contains('ativo');

    if (estaAberto) {
        menu.classList.remove('ativo');
        overlay.classList.remove('ativo');
        btn.classList.remove('ativo');
    } else {
        // Atualiza dados no menu
        document.getElementById('menu-nome').textContent = estado.nome || 'Passageiro';
        document.getElementById('menu-telefone').textContent =
            localStorage.getItem('txp_telefone') || estado.passageiroId || '—';
        document.getElementById('menu-avatar-letra').textContent =
            (estado.nome || 'M')[0].toUpperCase();

        menu.classList.add('ativo');
        overlay.classList.add('ativo');
        btn.classList.add('ativo');
    }
}

// ============================================================
// PERFIL
// ============================================================
function abrirPerfil() {
    // Fecha menu
    document.getElementById('menu-lateral').classList.remove('ativo');
    document.getElementById('menu-overlay').classList.remove('ativo');
    document.getElementById('btn-hamburguer').classList.remove('ativo');

    // Preenche dados
    const nome = estado.nome || 'Passageiro';
    document.getElementById('perfil-nome').textContent = nome;
    document.getElementById('perfil-avatar-letra').textContent =
        nome[0].toUpperCase();
    const telefone = localStorage.getItem('txp_telefone');
    const bi = localStorage.getItem('txp_bi');
    const carteira = localStorage.getItem('txp_carteira');
    const telefoneTexto = telefone || 'Não informado';

    document.getElementById('perfil-telefone').textContent = telefoneTexto;
    document.getElementById('perfil-item-telefone').textContent = telefoneTexto;
    document.getElementById('perfil-item-bi').textContent = bi || 'Não registado';
    document.getElementById('perfil-item-carteira').textContent =
        carteira || 'Não registada';
    document.getElementById('perfil-item-bi-container').hidden = !bi;
    document.getElementById('perfil-item-carteira-container').hidden = !carteira;

    // Abre ecrã
    setTimeout(() => {
        document.getElementById('ecra-perfil').classList.add('ativo');
    }, 300);
}

function fecharPerfil() {
    document.getElementById('ecra-perfil').classList.remove('ativo');
}

// ============================================================
// OUTRAS AÇÕES DO MENU
// ============================================================
function abrirHistorico() {
    toggleMenu();
    toast('📋 Histórico em breve', 'aviso');
}

function abrirAjuda() {
    toggleMenu();
    toast('💬 Suporte em breve', 'aviso');
}

function abrirSobre() {
    toggleMenu();
    alert('Txapita Ride\n\nPlataforma de mobilidade da Maxixe\nVersão 0.0.1\n\n© 2026');
}

function confirmarSair() {
    toggleMenu();
    confirmarAcao({
        icone: '⏻',
        titulo: 'Terminar sessão?',
        descricao: 'Vais precisar de fazer login novamente para usar o Txapita.',
        labelBotao: 'Sim, sair',
        onConfirmar: () => {
            localStorage.clear();
            location.reload();
        },
    });
}


// ============================================================
// ATUALIZAR CARD DE ORIGEM
// ============================================================
function atualizarCardOrigem(nome, semGps = false) {
    const card = document.getElementById('origem-card');
    const valor = document.getElementById('origem-card-valor');
    if (!card || !valor) return;

    valor.textContent = nome || 'Toca no mapa para escolher';
    if (semGps) {
        card.classList.add('sem-gps');
    } else {
        card.classList.remove('sem-gps');
    }
}

function mostrarOpcoesGps(mostrar) {
    const opcoes = document.getElementById('origem-opcoes');
    if (opcoes) opcoes.hidden = !mostrar;
}



// ============================================================
// LIGAR E CHAT COM MOTORISTA
// ============================================================
function ligarMotorista() {
    if (!estado.corridaAtual) return;
    // Por agora, mostra aviso — o telefone real vem do backend em breve
    toast('📞 A ligar ao motorista...', 'sucesso');
    // TODO: telefone real quando o backend fornecer
}

function abrirChatMotorista() {
    if (!estado.corridaAtual) return;
    toast('💬 Chat em breve', 'aviso');
}

// ============================================================
// PARTILHAR VIAGEM
// ============================================================
async function partilharViagem() {
    if (!estado.corridaAtual) {
        toast('Sem viagem ativa para partilhar', 'aviso');
        return;
    }

    const corrida = estado.corridaAtual;
    // O link usa um token aleatório (não o ID sequencial), que só o passageiro recebe da API.
    let tokenPartilha = corrida.tokenPartilha;
    if (!tokenPartilha) {
        try {
            const resp = await fetch(`${API}/api/corridas/${corrida.id}`, { headers: authHeaders() });
            if (resp.ok) tokenPartilha = (await resp.json()).tokenPartilha;
        } catch (e) {
            console.warn('[PARTILHA] erro', e);
        }
    }
    if (!tokenPartilha) {
        toast('Não foi possível gerar o link de partilha', 'erro');
        return;
    }
    const url = `${window.location.origin}/rota.html?t=${encodeURIComponent(tokenPartilha)}`;
    const texto = `🚖 Acompanha a minha viagem Txapita Ride em tempo real: ${url}`;

    // Tenta Web Share API (nativo em mobile)
    if (navigator.share) {
        navigator.share({
            title: 'A minha viagem Txapita',
            text: texto,
            url: url,
        }).catch(() => {
            // Fallback se o utilizador cancelar
            copiarLink(url);
        });
    } else {
        // Fallback: WhatsApp
        const whatsappUrl = `https://wa.me/?text=${encodeURIComponent(texto)}`;
        window.open(whatsappUrl, '_blank');
    }
}

function copiarLink(url) {
    if (navigator.clipboard) {
        navigator.clipboard.writeText(url).then(() => {
            toast('✅ Link copiado!', 'sucesso');
        });
    } else {
        toast('Link: ' + url, 'aviso');
    }
}


// ============================================================
// ESTIMATIVA COM CHUVA
// ============================================================
async function buscarEstimativa() {
    if (!estado.localizacaoAtual || !estado.destinoEscolhido) return;

    try {
        const resp = await fetch(`${API}/api/estimativa`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                origemLat: estado.localizacaoAtual.lat,
                origemLng: estado.localizacaoAtual.lng,
                destinoLat: estado.destinoEscolhido.lat,
                destinoLng: estado.destinoEscolhido.lng,
                tipoVeiculo: estado.tipoVeiculo,
                modoUrgente: estado.urgente,
                bagagem: estado.bagagem,
            })
        });

        if (!resp.ok) return;
        const est = await resp.json();

        // Guardar no estado
        estado.estimativa = est;

        // Mostrar banner de chuva se estiver a chover
        const banner = document.getElementById('banner-chuva');
        const bannerMini = document.getElementById('banner-chuva-mini');
        const desc = document.getElementById('banner-chuva-desc');

        if (est.chovendo) {
            if (banner) {
                banner.style.display = 'flex';
                if (desc) {
                    const tipoLabel = estado.tipoVeiculo === 'MOTO' ? 'Moto' :
                        estado.tipoVeiculo === 'TAXI' ? 'Conforto' : 'Txopela';
                    desc.innerHTML = `
                        <b>${tipoLabel}:</b> ${est.minimoChuva.toFixed(0)}–${est.maximoChuva.toFixed(0)} MT<br>
                        <small style="opacity:0.7">Normal seria ${est.minimoNormal.toFixed(0)}–${est.maximoNormal.toFixed(0)} MT</small>
                    `;
                }
            }
            if (bannerMini) bannerMini.style.display = 'block';
        } else {
            if (banner) banner.style.display = 'none';
            if (bannerMini) bannerMini.style.display = 'none';
        }

        // Atualizar preço inicial
        atualizarPrecoComEstimativa();

    } catch (e) {
        console.warn('[ESTIMATIVA] Erro:', e);
    }
}

function atualizarPrecoComEstimativa() {
    if (!estado.estimativa) return;

    const est = estado.estimativa;
    // Usa o preço com chuva se estiver a chover
    const min = est.chovendo ? est.minimoChuva : est.minimoNormal;
    const med = est.chovendo ? est.medianaChuva : est.medianaNormal;
    const max = est.chovendo ? est.maximoChuva : est.maximoNormal;

    // Começar na mediana
    estado.valorBase = Math.round(med);
    estado.minimoPermitido = Math.round(min);
    estado.maximoPermitido = Math.round(max);

    atualizarPreco();
}

// Sobrescrever atualizarPreco para considerar os limites
const _atualizarPrecoOriginal = window.atualizarPreco;
window.atualizarPreco = function() {
    const total = calcularTotal();
    const precoEl = document.getElementById('preco-total');
    if (precoEl) precoEl.textContent = total + ' MT';
    const badge = document.getElementById('badge-valor');
    if (badge) badge.textContent = total + ' MT';
    const espera = document.getElementById('espera-valor');
    if (espera) espera.textContent = total + ' MT';
};

function ajustarValor(delta) {
    let novoValor = estado.valorBase + delta;

    // Respeitar os limites (se tivermos estimativa)
    if (estado.minimoPermitido != null && novoValor < estado.minimoPermitido) {
        toast('Valor mínimo: ' + estado.minimoPermitido + ' MT', 'aviso');
        novoValor = estado.minimoPermitido;
    }
    if (estado.maximoPermitido != null && novoValor > estado.maximoPermitido) {
        toast('Valor máximo: ' + estado.maximoPermitido + ' MT', 'aviso');
        novoValor = estado.maximoPermitido;
    }

    estado.valorBase = novoValor;
    atualizarPreco();
}

// ============================================================
// BOOTSTRAP
// ============================================================
window.addEventListener('load', () => {
    if (estado.token && estado.nome) {
        iniciarAppPassageiro();
    } else {
        mostrarEcra('ecra-login');
        setTimeout(inicializarMapaLogin, 100);
    }
});

// Expor funções
window.fazerLogin = fazerLogin;
window.fazerRegisto = fazerRegisto;
window.terminarSessao = terminarSessao;
window.centrarNoGPS = centrarNoGPS;
window.escolherVeiculo = escolherVeiculo;
window.toggleBagagem = toggleBagagem;
window.toggleUrgente = toggleUrgente;
window.pedirViagem = pedirViagem;
window.cancelarPedido = cancelarPedido;
window.cancelarViagem = cancelarViagem;
window.enviarAvaliacao = enviarAvaliacao;
window.saltarAvaliacao = saltarAvaliacao;
window.abrirPesquisa = abrirPesquisa;
window.fecharPesquisa = fecharPesquisa;
window.pesquisarTexto = pesquisarTexto;
window.selecionarLocal = selecionarLocal;
window.atalho = atalho;
window.ativarMapaDestino = ativarMapaDestino;
window.toggleSheet = toggleSheet;
window.editarOrigem = editarOrigem;
window.editarDestino = editarDestino;
window.acionarSOS = acionarSOS;
window.confirmarAcao = confirmarAcao;
window.fecharConfirmacao = fecharConfirmacao;
window.confirmarAcaoPerigosa = confirmarAcaoPerigosa;
window.atualizarCardOrigem = atualizarCardOrigem;
window.partilharViagem = partilharViagem;
window.buscarEstimativa = buscarEstimativa;
window.ligarMotorista = ligarMotorista;
window.abrirChatMotorista = abrirChatMotorista;
window.aceitarContraproposta = aceitarContraproposta;
window.rejeitarContraproposta = rejeitarContraproposta;
window.toggleMenu = toggleMenu;
window.abrirPerfil = abrirPerfil;
window.fecharPerfil = fecharPerfil;
window.abrirHistorico = abrirHistorico;
window.abrirAjuda = abrirAjuda;
window.abrirSobre = abrirSobre;
window.confirmarSair = confirmarSair;

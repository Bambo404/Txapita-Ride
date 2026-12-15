/* ============================================================
   TXAPITA ADMIN — Lógica
   ============================================================ */

const API = (window.TXAPITA_API_URL || '').replace(/\/+$/, '');

// ============================================================
// ESTADO
// ============================================================
const estado = {
    token: localStorage.getItem('adm_token') || null,
    nome: localStorage.getItem('adm_nome') || null,
    email: localStorage.getItem('adm_email') || null,
    tabAtual: 'dashboard',
    filtroMotoristas: '',
    motoristas: [],
    pagamentos: [],
    planos: [],
    corridas: [],
};

function authHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + estado.token,
    };
}

function toast(msg, tipo = '') {
    const el = document.getElementById('toast');
    if (!el) return;
    el.textContent = msg;
    el.className = 'toast mostrar ' + tipo;
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.classList.remove('mostrar'), 3000);
}

// ============================================================
// LOGIN
// ============================================================
async function fazerLogin() {
    const email = document.getElementById('login-email').value.trim();
    const senha = document.getElementById('login-senha').value;
    const erroEl = document.getElementById('login-erro');
    erroEl.textContent = '';

    if (!email || !senha) {
        erroEl.textContent = 'Preenche email e senha';
        return;
    }

    try {
        const resp = await fetch(`${API}/api/admin/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, senha })
        });
        const data = await resp.json();
        if (!resp.ok) {
            erroEl.textContent = data.erro || 'Credenciais inválidas';
            return;
        }

        estado.token = data.accessToken;
        estado.nome = data.nome;
        estado.email = data.email;
        localStorage.setItem('adm_token', data.accessToken);
        localStorage.setItem('adm_nome', data.nome);
        localStorage.setItem('adm_email', data.email);

        iniciarApp();
    } catch (e) {
        erroEl.textContent = 'Erro de rede';
    }
}

function terminarSessao() {
    if (!confirm('Terminar sessão?')) return;
    localStorage.removeItem('adm_token');
    localStorage.removeItem('adm_nome');
    localStorage.removeItem('adm_email');
    location.reload();
}

// ============================================================
// INICIALIZAÇÃO DA APP
// ============================================================
function iniciarApp() {
    document.getElementById('ecra-login').classList.remove('ativo');
    document.getElementById('ecra-app').classList.add('ativo');
    document.getElementById('admin-nome').textContent = estado.nome;
    document.getElementById('admin-email').textContent = estado.email;

    carregarDashboard();
}

// ============================================================
// NAVEGAÇÃO
// ============================================================
function mudarTab(tab) {
    estado.tabAtual = tab;

    // Atualiza botões
    document.querySelectorAll('.nav-item').forEach(b => {
        b.classList.toggle('ativo', b.dataset.tab === tab);
    });

    // Atualiza conteúdo
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('ativo'));
    document.getElementById('tab-' + tab).classList.add('ativo');

    // Atualiza título
    const titulos = {
        dashboard: 'Dashboard',
        motoristas: 'Motoristas',
        pagamentos: 'Pagamentos',
        planos: 'Planos',
        corridas: 'Corridas',
    };
    document.getElementById('topbar-titulo').textContent = titulos[tab] || 'Dashboard';

    // Carrega conteúdo específico
    if (tab === 'motoristas') carregarMotoristas();
    if (tab === 'pagamentos') carregarPagamentos();
    if (tab === 'planos') carregarPlanos();
    if (tab === 'corridas') carregarCorridas();
    if (tab === 'dashboard') carregarDashboard();
}

function recarregarTab() {
    mudarTab(estado.tabAtual);
    toast('A recarregar...', 'aviso');
}

// ============================================================
// DASHBOARD
// ============================================================
async function carregarDashboard() {
    try {
        const resp = await fetch(`${API}/api/admin/dashboard/metricas`, {
            headers: authHeaders()
        });
        const data = await resp.json();

        document.getElementById('m-total-motoristas').textContent = data.totalMotoristas;
        document.getElementById('m-motoristas-online').textContent = data.motoristasOnline;
        document.getElementById('m-motoristas-pendentes').textContent = data.motoristasPendentes;
        document.getElementById('m-total-passageiros').textContent = data.totalPassageiros;
        document.getElementById('m-corridas-hoje').textContent = data.corridasHoje;
        document.getElementById('m-corridas-andamento').textContent = data.corridasEmAndamento;
        document.getElementById('m-receita-mes').textContent = data.receitaMes + ' MT';
        document.getElementById('m-pagamentos-pendentes').textContent = data.pagamentosPendentes;

        document.getElementById('acao-pendentes').textContent = data.motoristasPendentes + ' motoristas aguardam';
        document.getElementById('acao-pagamentos').textContent = data.pagamentosPendentes + ' pagamentos pendentes';

        // Atualiza badges
        const badgeMot = document.getElementById('badge-motoristas');
        if (data.motoristasPendentes > 0) {
            badgeMot.textContent = data.motoristasPendentes;
            badgeMot.classList.add('ativo');
        }

        const badgePag = document.getElementById('badge-pagamentos');
        if (data.pagamentosPendentes > 0) {
            badgePag.textContent = data.pagamentosPendentes;
            badgePag.classList.add('ativo');
        }
    } catch (e) {
        console.warn('Erro a carregar dashboard', e);
    }
}

// ============================================================
// MOTORISTAS
// ============================================================
async function carregarMotoristas() {
    try {
        let url = `${API}/api/admin/motoristas`;
        if (estado.filtroMotoristas) url += `?status=${estado.filtroMotoristas}`;

        const resp = await fetch(url, { headers: authHeaders() });
        const lista = await resp.json();
        estado.motoristas = lista;
        renderMotoristas();
    } catch (e) {
        console.warn('Erro a carregar motoristas', e);
    }
}

function filtrarMotoristas(status) {
    estado.filtroMotoristas = status;
    document.querySelectorAll('.filtro').forEach(f => {
        f.classList.toggle('ativo', f.dataset.status === status);
    });
    carregarMotoristas();
}

function escapeHtml(valor) {
    return String(valor == null ? '' : valor).replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));
}

function renderMotoristas() {
    const container = document.getElementById('lista-motoristas');
    if (!estado.motoristas.length) {
        container.innerHTML = `
            <div class="lista-vazia">
                <div class="lista-vazia-icone">🚗</div>
                <div class="lista-vazia-texto">Nenhum motorista neste filtro</div>
            </div>
        `;
        return;
    }

    const tagMap = {
        PENDENTE: 'tag-pendente',
        APROVADO: 'tag-aprovado',
        REJEITADO: 'tag-rejeitado',
        BANIDO: 'tag-banido',
    };

    container.innerHTML = estado.motoristas.map(m => {
        const inicial = escapeHtml((m.nome || '?')[0].toUpperCase());
        const acoes = m.status === 'PENDENTE'
            ? `<button class="btn-acao btn-aprovar" onclick="aprovarMotorista(${m.id})">✅ Aprovar</button>
               <button class="btn-acao btn-rejeitar" onclick="rejeitarMotorista(${m.id})">❌ Rejeitar</button>`
            : `<button class="btn-acao btn-rejeitar" onclick="banirMotorista(${m.id})">🚫 Banir</button>`;

        return `
            <div class="item-card">
                <div class="item-avatar">${inicial}</div>
                <div class="item-info">
                    <div class="item-nome">${escapeHtml(m.nome)}</div>
                    <div class="item-detalhe">
                        <span>📱 ${escapeHtml(m.telefone)}</span>
                        <span>🛺 ${escapeHtml(m.tipoVeiculo)}</span>
                        <span>⭐ ${escapeHtml(m.avaliacaoMedia || 5.0)}</span>
                        <span class="item-tag ${tagMap[m.status] || ''}">${escapeHtml(m.status)}</span>
                    </div>
                </div>
                <div class="item-acoes">${acoes}</div>
            </div>
        `;
    }).join('');
}

async function aprovarMotorista(id) {
    if (!confirm('Aprovar este motorista?')) return;
    try {
        await fetch(`${API}/api/admin/motoristas/${id}/aprovar`, {
            method: 'POST', headers: authHeaders()
        });
        toast('Motorista aprovado!', 'sucesso');
        carregarMotoristas();
    } catch (e) {
        toast('Erro a aprovar', 'erro');
    }
}

async function rejeitarMotorista(id) {
    if (!confirm('Rejeitar este motorista?')) return;
    try {
        await fetch(`${API}/api/admin/motoristas/${id}/rejeitar`, {
            method: 'POST', headers: authHeaders()
        });
        toast('Motorista rejeitado', 'aviso');
        carregarMotoristas();
    } catch (e) {
        toast('Erro a rejeitar', 'erro');
    }
}

async function banirMotorista(id) {
    if (!confirm('Banir este motorista? Não poderá mais usar o app.')) return;
    try {
        await fetch(`${API}/api/admin/motoristas/${id}/banir`, {
            method: 'POST', headers: authHeaders()
        });
        toast('Motorista banido', 'erro');
        carregarMotoristas();
    } catch (e) {
        toast('Erro a banir', 'erro');
    }
}

// ============================================================
// PAGAMENTOS
// ============================================================
async function carregarPagamentos() {
    try {
        const resp = await fetch(`${API}/api/admin/pagamentos/pendentes`, {
            headers: authHeaders()
        });
        const lista = await resp.json();
        estado.pagamentos = lista;
        renderPagamentos();
    } catch (e) {
        console.warn('Erro a carregar pagamentos', e);
    }
}

function renderPagamentos() {
    const container = document.getElementById('lista-pagamentos');
    if (!estado.pagamentos.length) {
        container.innerHTML = `
            <div class="lista-vazia">
                <div class="lista-vazia-icone">💳</div>
                <div class="lista-vazia-texto">Sem pagamentos pendentes</div>
            </div>
        `;
        return;
    }

    container.innerHTML = estado.pagamentos.map(p => `
        <div class="pagamento-card">
            <div class="pagamento-info">
                <div class="pagamento-valor">${escapeHtml(p.valorMeticais)} MT</div>
                <div class="item-nome">${escapeHtml(p.motoristaNome)}</div>
                <div class="pagamento-detalhe">
                    <span>📱 ${escapeHtml(p.motoristaTelefone)}</span>
                    <span>📋 ${escapeHtml(p.tipoPlano)}</span>
                    <span>💰 ${escapeHtml(p.metodoPagamento)}</span>
                    <span>🔖 ${escapeHtml(p.referenciaTransacao || 'Sem ref.')}</span>
                </div>
            </div>
            <div class="item-acoes">
                <button class="btn-acao btn-aprovar" onclick="aprovarPagamento(${p.id})">✅ Aprovar</button>
                <button class="btn-acao btn-rejeitar" onclick="rejeitarPagamento(${p.id})">❌ Rejeitar</button>
            </div>
        </div>
    `).join('');
}

async function aprovarPagamento(id) {
    if (!confirm('Confirmar que recebeste o pagamento?')) return;
    try {
        await fetch(`${API}/api/admin/assinaturas/${id}/aprovar`, {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify({ observacao: 'Aprovado pelo admin' })
        });
        toast('Pagamento aprovado!', 'sucesso');
        carregarPagamentos();
    } catch (e) {
        toast('Erro a aprovar', 'erro');
    }
}

async function rejeitarPagamento(id) {
    if (!confirm('Rejeitar este pagamento?')) return;
    try {
        await fetch(`${API}/api/admin/assinaturas/${id}/rejeitar`, {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify({ motivo: 'Rejeitado pelo admin' })
        });
        toast('Pagamento rejeitado', 'aviso');
        carregarPagamentos();
    } catch (e) {
        toast('Erro a rejeitar', 'erro');
    }
}

// ============================================================
// PLANOS
// ============================================================
async function carregarPlanos() {
    try {
        const resp = await fetch(`${API}/api/planos`);
        const lista = await resp.json();
        estado.planos = lista;
        renderPlanos();
    } catch (e) {
        console.warn('Erro a carregar planos', e);
    }
}

function renderPlanos() {
    const container = document.getElementById('lista-planos');
    if (!estado.planos.length) {
        container.innerHTML = `
            <div class="lista-vazia">
                <div class="lista-vazia-icone">📋</div>
                <div class="lista-vazia-texto">Sem planos</div>
            </div>
        `;
        return;
    }

    container.innerHTML = estado.planos.map(p => `
        <div class="plano-card ${p.destaque ? 'destaque' : ''}">
            <div class="plano-raio">${p.raioKm >= 999 ? '∞' : p.raioKm + 'km'}</div>
            <div class="plano-info">
                <div class="plano-nome">${escapeHtml(p.nome)}</div>
                <div class="plano-desc">${escapeHtml(p.descricao)}</div>
                ${p.textoPoupanca ? `<span class="plano-poupanca">💰 ${escapeHtml(p.textoPoupanca)}</span>` : ''}
            </div>
            <div class="plano-preco">
                <div class="plano-preco-valor">${p.precoMeticais.toFixed(0)} MT</div>
                <div class="plano-preco-dia">${p.precoPorDia.toFixed(0)} MT/dia</div>
            </div>
        </div>
    `).join('');
}

// ============================================================
// CORRIDAS (placeholder - vamos melhorar depois)
// ============================================================
async function carregarCorridas() {
    const container = document.getElementById('lista-corridas');
    container.innerHTML = `
        <div class="lista-vazia">
            <div class="lista-vazia-icone">🛣️</div>
            <div class="lista-vazia-texto">Em breve: histórico de corridas</div>
        </div>
    `;
}

// ============================================================
// BOOTSTRAP
// ============================================================
window.addEventListener('load', () => {
    if (estado.token && estado.nome) {
        iniciarApp();
    }
});

// Expor
window.fazerLogin = fazerLogin;
window.terminarSessao = terminarSessao;
window.mudarTab = mudarTab;
window.recarregarTab = recarregarTab;
window.filtrarMotoristas = filtrarMotoristas;
window.aprovarMotorista = aprovarMotorista;
window.rejeitarMotorista = rejeitarMotorista;
window.banirMotorista = banirMotorista;
window.aprovarPagamento = aprovarPagamento;
window.rejeitarPagamento = rejeitarPagamento;

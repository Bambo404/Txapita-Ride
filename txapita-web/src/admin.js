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

// Pedido autenticado; se o token expirou ou foi revogado, volta ao login.
async function apiFetch(url, opcoes = {}) {
    const resp = await fetch(url, { ...opcoes, headers: { ...authHeaders(), ...(opcoes.headers || {}) } });
    if (resp.status === 401) {
        sessaoExpirada();
        throw new Error('Sessão expirada');
    }
    return resp;
}

async function lerErro(resp, padrao) {
    try {
        const data = await resp.json();
        return data.erro || padrao;
    } catch (e) {
        return padrao;
    }
}

function sessaoExpirada() {
    limparSessao();
    toast('Sessão expirada. Entra novamente.', 'erro');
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
    limparSessao();
}

function limparSessao() {
    localStorage.removeItem('adm_token');
    localStorage.removeItem('adm_nome');
    localStorage.removeItem('adm_email');
    estado.token = null;
    estado.nome = null;
    estado.email = null;
    document.getElementById('login-senha').value = '';
    fecharModal();
    document.getElementById('ecra-app').classList.remove('ativo');
    document.getElementById('ecra-login').classList.add('ativo');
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
function atualizarBadge(id, total) {
    const badge = document.getElementById(id);
    badge.textContent = total > 0 ? total : '';
    badge.classList.toggle('ativo', total > 0);
}

async function carregarDashboard() {
    try {
        const resp = await apiFetch(`${API}/api/admin/dashboard/metricas`);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar dashboard'));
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
        atualizarBadge('badge-motoristas', data.motoristasPendentes);
        atualizarBadge('badge-pagamentos', data.pagamentosPendentes);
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

        const resp = await apiFetch(url);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar motoristas'));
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
        const id = Number(m.id);
        const docsOk = m.documentosCompletos === true;
        const comuns = `<button class="btn-acao btn-secundario" onclick="verDocumentos(${id})">📄 Documentos</button>
               <button class="btn-acao btn-secundario" onclick="abrirAvisos(${id})">✉️ Avisos</button>`;
        const acoes = m.status === 'PENDENTE'
            ? `${comuns}
               <button class="btn-acao btn-aprovar" onclick="aprovarMotorista(${id})" ${docsOk ? '' : 'disabled title="Documentos incompletos"'}>✅ Aprovar</button>
               <button class="btn-acao btn-rejeitar" onclick="rejeitarMotorista(${id})">❌ Rejeitar</button>`
            : `${comuns}
               <button class="btn-acao btn-rejeitar" onclick="banirMotorista(${id})">🚫 Banir</button>`;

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
                        <span class="item-tag ${docsOk ? 'tag-aprovado' : 'tag-pendente'}">${docsOk ? '📄 Documentos completos' : '📄 Documentos em falta'}</span>
                    </div>
                </div>
                <div class="item-acoes">${acoes}</div>
            </div>
        `;
    }).join('');
}

async function acaoAdmin(url, msgSucesso, tipoToast, msgErro, recarregar, corpo) {
    try {
        const resp = await apiFetch(url, {
            method: 'POST',
            body: corpo ? JSON.stringify(corpo) : undefined,
        });
        if (!resp.ok) {
            toast(await lerErro(resp, msgErro), 'erro');
            return;
        }
        toast(msgSucesso, tipoToast);
        recarregar();
        carregarDashboard();
    } catch (e) {
        if (estado.token) toast(msgErro, 'erro');
    }
}

async function aprovarMotorista(id) {
    if (!confirm('Aprovar este motorista?')) return;
    await acaoAdmin(`${API}/api/admin/motoristas/${id}/aprovar`, 'Motorista aprovado!', 'sucesso', 'Erro a aprovar', carregarMotoristas);
}

async function rejeitarMotorista(id) {
    if (!confirm('Rejeitar este motorista?')) return;
    await acaoAdmin(`${API}/api/admin/motoristas/${id}/rejeitar`, 'Motorista rejeitado', 'aviso', 'Erro a rejeitar', carregarMotoristas);
}

async function banirMotorista(id) {
    if (!confirm('Banir este motorista? Não poderá mais usar o app.')) return;
    await acaoAdmin(`${API}/api/admin/motoristas/${id}/banir`, 'Motorista banido', 'erro', 'Erro a banir', carregarMotoristas);
}

// ============================================================
// MODAL
// ============================================================
let urlsTemporarias = [];

function abrirModal(titulo, html) {
    document.getElementById('modal-titulo').textContent = titulo;
    document.getElementById('modal-corpo').innerHTML = html;
    document.getElementById('modal').classList.add('ativo');
}

function fecharModal() {
    document.getElementById('modal').classList.remove('ativo');
    urlsTemporarias.forEach(u => URL.revokeObjectURL(u));
    urlsTemporarias = [];
}

function nomeMotorista(id) {
    const m = estado.motoristas.find(x => x.id === id);
    return m ? m.nome : `#${id}`;
}

// ============================================================
// DOCUMENTOS DO MOTORISTA
// ============================================================
const DOCUMENTOS = [
    ['fotoBi', 'BI'],
    ['fotoSelfieBi', 'Selfie com o BI'],
    ['fotoCarta', 'Carta de condução'],
    ['fotoLivrete', 'Livrete'],
    ['fotoVeiculo', 'Foto do veículo'],
];

async function verDocumentos(id) {
    abrirModal(`Documentos — ${nomeMotorista(id)}`, '<div class="lista-vazia-texto">A carregar...</div>');
    try {
        const resp = await apiFetch(`${API}/api/admin/motoristas/${id}/documentos`);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar documentos'));
        const docs = await resp.json();

        const enviado = docs.documentosSubmetidosEm
            ? new Date(docs.documentosSubmetidosEm).toLocaleString('pt-PT') : '—';
        document.getElementById('modal-corpo').innerHTML = `
            <p class="modal-info">
                ${docs.documentosCompletos ? '✅ Documentos completos' : '⚠️ Faltam documentos'}
                · Último envio: ${escapeHtml(enviado)}
            </p>
            <div class="docs-grid">
                ${DOCUMENTOS.map(([campo, nome]) => `
                    <div class="doc-item">
                        <div class="doc-nome">${escapeHtml(nome)}</div>
                        <div class="doc-imagem" id="doc-${campo}">
                            ${docs[campo] ? '<span class="doc-vazio">A carregar...</span>' : '<span class="doc-vazio">Não enviado</span>'}
                        </div>
                    </div>
                `).join('')}
            </div>
        `;
        // Os ficheiros exigem token, por isso são descarregados com fetch e mostrados por blob URL.
        DOCUMENTOS.forEach(([campo]) => {
            if (docs[campo]) carregarImagem(docs[campo], `doc-${campo}`);
        });
    } catch (e) {
        if (estado.token) document.getElementById('modal-corpo').innerHTML =
            `<p class="erro">${escapeHtml(e.message)}</p>`;
    }
}

async function carregarImagem(caminho, elementoId) {
    const el = document.getElementById(elementoId);
    try {
        const resp = await apiFetch(`${API}${caminho}`);
        if (!resp.ok) throw new Error();
        const url = URL.createObjectURL(await resp.blob());
        urlsTemporarias.push(url);
        el.innerHTML = '';
        const link = document.createElement('a');
        link.href = url;
        link.target = '_blank';
        link.rel = 'noopener';
        const img = document.createElement('img');
        img.src = url;
        img.alt = 'Documento';
        link.appendChild(img);
        el.appendChild(link);
    } catch (e) {
        if (el) el.innerHTML = '<span class="doc-vazio">Ficheiro indisponível</span>';
    }
}

// ============================================================
// AVISOS AO MOTORISTA
// ============================================================
const TIPOS_AVISO = {
    INSPECAO: '🔧 Inspeção da viatura',
    DOCUMENTOS: '📄 Documentos',
    PAGAMENTO: '💳 Pagamento',
    ADVERTENCIA: '⚠️ Advertência',
    INFORMACAO: 'ℹ️ Informação',
};

const ESTADOS_AVISO = {
    ENVIADO: ['Enviado', 'tag-pendente'],
    LIDO: ['Lido', 'tag-pendente'],
    CONFIRMADO: ['Confirmado', 'tag-aprovado'],
    RESPONDIDO: ['Respondeu', 'tag-rejeitado'],
};

function formatarData(valor) {
    return valor ? new Date(valor).toLocaleString('pt-PT', { dateStyle: 'short', timeStyle: 'short' }) : '';
}

function formularioAviso(submit, destinoHtml = '') {
    return `
        <form class="aviso-form" onsubmit="${submit}">
            ${destinoHtml}
            <div class="aviso-linha">
                <label>Tipo
                    <select id="aviso-tipo" onchange="tipoAvisoMudou()">
                        ${Object.entries(TIPOS_AVISO).map(([v, t]) => `<option value="${v}">${t}</option>`).join('')}
                    </select>
                </label>
                <label>Título
                    <input id="aviso-titulo" maxlength="120" required value="Inspeção da viatura">
                </label>
            </div>
            <label>Mensagem
                <textarea id="aviso-mensagem" maxlength="2000" rows="4" required>Precisamos de inspecionar a tua viatura. Traz o livrete e o BI.</textarea>
            </label>
            <div class="aviso-linha" id="aviso-agenda">
                <label>Data e hora
                    <input type="datetime-local" id="aviso-data" required>
                </label>
                <label>Local
                    <input id="aviso-local" maxlength="255" placeholder="Ex.: Sede Txapita, Maxixe">
                </label>
            </div>
            <button class="btn-acao btn-aprovar" type="submit" id="aviso-enviar">✉️ Enviar aviso</button>
        </form>
    `;
}

function lerFormularioAviso() {
    const data = document.getElementById('aviso-data').value;
    return {
        tipo: document.getElementById('aviso-tipo').value,
        titulo: document.getElementById('aviso-titulo').value.trim(),
        mensagem: document.getElementById('aviso-mensagem').value.trim(),
        dataAgendada: data ? data + ':00' : null,
        local: document.getElementById('aviso-local').value.trim() || null,
    };
}

async function abrirAvisos(id) {
    abrirModal(`Avisos — ${nomeMotorista(id)}`, `
        ${formularioAviso(`enviarAviso(event, ${id})`)}
        <h3 class="aviso-historico-titulo">Histórico</h3>
        <div id="aviso-historico" class="lista"><div class="lista-vazia-texto">A carregar...</div></div>
    `);
    carregarAvisos(id);
}

function tipoAvisoMudou() {
    const tipo = document.getElementById('aviso-tipo').value;
    const titulo = document.getElementById('aviso-titulo');
    const sugestoes = {
        INSPECAO: 'Inspeção da viatura',
        DOCUMENTOS: 'Documentos em falta',
        PAGAMENTO: 'Pagamento da assinatura',
        ADVERTENCIA: 'Advertência',
        INFORMACAO: '',
    };
    if (!titulo.value || Object.values(sugestoes).includes(titulo.value)) titulo.value = sugestoes[tipo];
    document.getElementById('aviso-data').required = tipo === 'INSPECAO';
}

async function carregarAvisos(id) {
    const container = document.getElementById('aviso-historico');
    try {
        const resp = await apiFetch(`${API}/api/admin/motoristas/${id}/avisos`);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar avisos'));
        const avisos = await resp.json();
        if (!avisos.length) {
            container.innerHTML = '<div class="lista-vazia-texto">Ainda não enviaste avisos a este motorista.</div>';
            return;
        }
        container.innerHTML = avisos.map(a => {
            const [estadoTxt, estadoCls] = ESTADOS_AVISO[a.estado] || [a.estado, ''];
            return `
                <div class="aviso-card">
                    <div class="aviso-topo">
                        <b>${escapeHtml(a.titulo)}</b>
                        <span class="item-tag ${estadoCls}">${escapeHtml(estadoTxt)}</span>
                    </div>
                    <div class="aviso-meta">
                        ${escapeHtml(TIPOS_AVISO[a.tipo] || a.tipo)} · enviado ${escapeHtml(formatarData(a.criadoEm))}
                        ${a.dataAgendada ? ` · 📅 ${escapeHtml(formatarData(a.dataAgendada))}` : ''}
                        ${a.local ? ` · 📍 ${escapeHtml(a.local)}` : ''}
                    </div>
                    <div class="aviso-mensagem">${escapeHtml(a.mensagem)}</div>
                    ${a.resposta ? `<div class="aviso-resposta">💬 ${escapeHtml(a.resposta)}</div>` : ''}
                </div>
            `;
        }).join('');
    } catch (e) {
        if (estado.token) container.innerHTML = `<p class="erro">${escapeHtml(e.message)}</p>`;
    }
}

async function enviarAviso(evento, id) {
    evento.preventDefault();
    await submeterAviso(`${API}/api/admin/motoristas/${id}/avisos`, lerFormularioAviso(),
        () => {
            toast('Aviso enviado ao motorista', 'sucesso');
            carregarAvisos(id);
        });
}

async function submeterAviso(url, corpo, aoEnviar) {
    const botao = document.getElementById('aviso-enviar');
    botao.disabled = true;
    try {
        const resp = await apiFetch(url, { method: 'POST', body: JSON.stringify(corpo) });
        if (!resp.ok) {
            toast(await lerErro(resp, 'Erro a enviar aviso'), 'erro');
            return;
        }
        document.getElementById('aviso-mensagem').value = '';
        aoEnviar(await resp.json());
    } catch (e) {
        if (estado.token) toast('Erro a enviar aviso', 'erro');
    } finally {
        botao.disabled = false;
    }
}

// ---------- Aviso para vários motoristas ----------
const DESTINOS_AVISO = {
    APROVADOS: 'Motoristas aprovados',
    PENDENTES: 'Motoristas pendentes',
    TODOS: 'Todos (excepto banidos e rejeitados)',
};

function abrirAvisoMassa() {
    abrirModal('📢 Aviso para vários motoristas', `
        ${formularioAviso('enviarAvisoMassa(event)', `
            <label>Enviar para
                <select id="aviso-destino">
                    ${Object.entries(DESTINOS_AVISO).map(([v, t]) => `<option value="${v}">${t}</option>`).join('')}
                </select>
            </label>`)}
        <h3 class="aviso-historico-titulo">Envios recentes</h3>
        <div id="aviso-lotes" class="lista"><div class="lista-vazia-texto">A carregar...</div></div>
    `);
    carregarLotes();
}

async function enviarAvisoMassa(evento) {
    evento.preventDefault();
    const destino = document.getElementById('aviso-destino');
    if (!confirm(`Enviar este aviso a: ${destino.options[destino.selectedIndex].text}?`)) return;
    await submeterAviso(`${API}/api/admin/avisos/massa`,
        { destino: destino.value, aviso: lerFormularioAviso() },
        r => {
            toast(`Aviso enviado a ${r.total} motorista(s)`, 'sucesso');
            carregarLotes();
        });
}

async function carregarLotes() {
    const container = document.getElementById('aviso-lotes');
    try {
        const resp = await apiFetch(`${API}/api/admin/avisos/lotes`);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar envios'));
        const lotes = await resp.json();
        if (!lotes.length) {
            container.innerHTML = '<div class="lista-vazia-texto">Ainda não há envios em massa.</div>';
            return;
        }
        container.innerHTML = lotes.map(l => `
            <div class="aviso-card">
                <div class="aviso-topo">
                    <b>${escapeHtml(l.titulo)}</b>
                    <button class="btn-acao btn-secundario" data-lote="${escapeHtml(l.loteId)}"
                            onclick="verLote(this.dataset.lote)">Ver respostas</button>
                </div>
                <div class="aviso-meta">
                    ${escapeHtml(TIPOS_AVISO[l.tipo] || l.tipo)} · enviado ${escapeHtml(formatarData(l.criadoEm))}
                </div>
                <div class="lote-contagens">
                    <span>${Number(l.total)} enviados</span>
                    <span>${Number(l.naoLidos)} por ler</span>
                    <span class="tag-aprovado">${Number(l.confirmados)} confirmaram</span>
                    <span class="tag-rejeitado">${Number(l.respondidos)} responderam</span>
                </div>
                <div class="lote-detalhe" id="lote-${escapeHtml(l.loteId)}"></div>
            </div>
        `).join('');
    } catch (e) {
        if (estado.token) container.innerHTML = `<p class="erro">${escapeHtml(e.message)}</p>`;
    }
}

async function verLote(loteId) {
    const container = document.getElementById(`lote-${loteId}`);
    if (container.innerHTML) {
        container.innerHTML = '';
        return;
    }
    container.innerHTML = '<div class="lista-vazia-texto">A carregar...</div>';
    try {
        const resp = await apiFetch(`${API}/api/admin/avisos/lotes/${encodeURIComponent(loteId)}`);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar respostas'));
        const itens = await resp.json();
        container.innerHTML = itens.map(({ aviso, nomeMotorista }) => {
            const [estadoTxt, estadoCls] = ESTADOS_AVISO[aviso.estado] || [aviso.estado, ''];
            return `
                <div class="lote-linha">
                    <span>${escapeHtml(nomeMotorista)}</span>
                    <span class="item-tag ${estadoCls}">${escapeHtml(estadoTxt)}</span>
                    ${aviso.resposta ? `<div class="aviso-resposta">💬 ${escapeHtml(aviso.resposta)}</div>` : ''}
                </div>
            `;
        }).join('');
    } catch (e) {
        if (estado.token) container.innerHTML = `<p class="erro">${escapeHtml(e.message)}</p>`;
    }
}

// ============================================================
// PAGAMENTOS
// ============================================================
async function carregarPagamentos() {
    try {
        const resp = await apiFetch(`${API}/api/admin/pagamentos/pendentes`);
        if (!resp.ok) throw new Error(await lerErro(resp, 'Erro a carregar pagamentos'));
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
    await acaoAdmin(`${API}/api/admin/assinaturas/${id}/aprovar`, 'Pagamento aprovado!', 'sucesso', 'Erro a aprovar', carregarPagamentos,
        { observacao: 'Aprovado pelo admin' });
}

async function rejeitarPagamento(id) {
    if (!confirm('Rejeitar este pagamento?')) return;
    await acaoAdmin(`${API}/api/admin/assinaturas/${id}/rejeitar`, 'Pagamento rejeitado', 'aviso', 'Erro a rejeitar', carregarPagamentos,
        { motivo: 'Rejeitado pelo admin' });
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
document.addEventListener('keydown', e => {
    if (e.key === 'Escape') fecharModal();
});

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
window.verDocumentos = verDocumentos;
window.abrirAvisos = abrirAvisos;
window.tipoAvisoMudou = tipoAvisoMudou;
window.enviarAviso = enviarAviso;
window.abrirAvisoMassa = abrirAvisoMassa;
window.enviarAvisoMassa = enviarAvisoMassa;
window.verLote = verLote;
window.fecharModal = fecharModal;

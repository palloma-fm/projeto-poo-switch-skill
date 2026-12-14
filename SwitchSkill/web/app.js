const state = {
    usuario: null,
    usuarios: [],
    habilidades: [],
    recomendacoes: [],
    solicitacoes: [],
    trocas: [],
    notificacoes: [],
    naoLidasNotif: 0,
    mensagensNaoLidas: [],
    avaliacoesRecebidas: [],
    reputacaoPropria: 0,
    chatParceiroId: null,
    chatMensagens: [],
    ultimasMensagens: {},
    secaoAtual: 'explorar',
    trocaTabAtual: 'recebidas',
    filtroTexto: '',
    filtroCategoria: 'TODAS'
};

const STORAGE_KEY = 'switchskill_user_id';
const THEME_KEY = 'switchskill_theme';

const SECTION_META = {
    explorar: { kicker: 'Descoberta da comunidade', title: 'Feed & Match' },
    trocas: { kicker: 'Fluxo de intercâmbio', title: 'Solicitações e Trocas' },
    mensagens: { kicker: 'Comunicação direta', title: 'Mensagens' },
    habilidades: { kicker: 'Identidade e saberes', title: 'Perfil e Habilidades' },
    notificacoes: { kicker: 'Atividade e confiança', title: 'Atividade & Reputação' }
};

// =========================================================================
// UTILITÁRIOS HTTP, DOM & TOASTS
// =========================================================================
async function api(path, options = {}) {
    const config = {
        headers: { 'Content-Type': 'application/json' },
        ...options
    };
    const resp = await fetch(path, config);
    const data = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        throw new Error(data.erro || `Erro na requisição (${resp.status})`);
    }
    return data;
}

function el(id) {
    return document.getElementById(id);
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function getIniciais(nome) {
    const partes = (nome || 'U').trim().split(/\s+/).filter(Boolean);
    if (partes.length === 1) return partes[0].charAt(0).toUpperCase();
    return (partes[0].charAt(0) + partes[partes.length - 1].charAt(0)).toUpperCase();
}

function avatarCor(id) {
    return `av-${Math.abs(Number(id || 0)) % 6}`;
}

function formatarData(iso) {
    if (!iso) return '';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return iso;
    return d.toLocaleString('pt-BR', {
        day: '2-digit',
        month: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function renderEstrelas(nota) {
    const valor = Number(nota || 0);
    let html = '';
    for (let i = 1; i <= 5; i++) {
        if (valor >= i) {
            html += '<i class="fa-solid fa-star star-gold"></i>';
        } else if (valor >= i - 0.5) {
            html += '<i class="fa-solid fa-star-half-stroke star-gold"></i>';
        } else {
            html += '<i class="fa-regular fa-star star-gold"></i>';
        }
    }
    return html;
}

function mostrarAlertaInline(containerId, mensagem) {
    const box = el(containerId);
    if (!box) return;
    if (!mensagem) {
        box.classList.add('hidden');
        box.textContent = '';
        return;
    }
    box.textContent = mensagem;
    box.classList.remove('hidden');
}

function mostrarToast(mensagem, tipo = 'success') {
    const container = el('toast-container');
    if (!container || !mensagem) return;

    const toast = document.createElement('div');
    toast.className = `toast ${tipo}`;
    const iconClass = tipo === 'success' ? 'fa-circle-check' : 'fa-circle-exclamation';

    toast.innerHTML = `
        <i class="fa-solid ${iconClass} toast-icon"></i>
        <div class="toast-body">${escapeHtml(mensagem)}</div>
        <button type="button" class="toast-close" aria-label="Fechar"><i class="fa-solid fa-xmark"></i></button>
    `;

    toast.querySelector('.toast-close').addEventListener('click', () => toast.remove());
    container.appendChild(toast);

    setTimeout(() => {
        if (toast.isConnected) toast.remove();
    }, 4500);
}

// =========================================================================
// INICIALIZAÇÃO & EVENTOS
// =========================================================================
document.addEventListener('DOMContentLoaded', async () => {
    inicializarTema();
    registrarEventos();

    const savedId = localStorage.getItem(STORAGE_KEY);
    if (savedId) {
        try {
            const data = await api(`/api/usuarios/${savedId}`);
            await entrarNoWorkspace(data.usuario);
        } catch {
            localStorage.removeItem(STORAGE_KEY);
            mostrarTelaAuth();
        }
    } else {
        mostrarTelaAuth();
    }
});

function inicializarTema() {
    const salvo = localStorage.getItem(THEME_KEY) || 'light';
    aplicarTema(salvo);
}

function aplicarTema(tema) {
    const isDark = tema === 'dark';
    if (isDark) {
        document.documentElement.setAttribute('data-theme', 'dark');
    } else {
        document.documentElement.removeAttribute('data-theme');
    }
    localStorage.setItem(THEME_KEY, isDark ? 'dark' : 'light');

    document.querySelectorAll('[data-theme-toggle]').forEach(btn => {
        const icon = btn.querySelector('i');
        const label = btn.querySelector('span');
        if (icon) {
            icon.className = isDark ? 'fa-solid fa-sun' : 'fa-solid fa-moon';
        }
        if (label) {
            label.textContent = isDark ? 'Modo claro' : 'Modo escuro';
        }
    });
}

function alternarTema() {
    const atual = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    aplicarTema(atual === 'dark' ? 'light' : 'dark');
}

function registrarEventos() {
    document.querySelectorAll('[data-theme-toggle]').forEach(btn => {
        btn.addEventListener('click', alternarTema);
    });

    // Tabs Auth
    document.querySelectorAll('[data-auth-tab]').forEach(btn => {
        btn.addEventListener('click', () => {
            const tab = btn.dataset.authTab;
            document.querySelectorAll('[data-auth-tab]').forEach(b => b.classList.toggle('active', b === btn));
            el('form-login').classList.toggle('hidden', tab !== 'login');
            el('form-cadastro').classList.toggle('hidden', tab !== 'cadastro');
            mostrarAlertaInline('auth-alert', '');
        });
    });

    el('form-login').addEventListener('submit', async (e) => {
        e.preventDefault();
        mostrarAlertaInline('auth-alert', '');
        try {
            const data = await api('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({
                    email: el('login-email').value,
                    senha: el('login-senha').value
                })
            });
            await entrarNoWorkspace(data.usuario);
            mostrarToast(`Bem-vindo(a) de volta, ${data.usuario.nome}!`, 'success');
        } catch (err) {
            mostrarAlertaInline('auth-alert', err.message);
            mostrarToast(err.message, 'error');
        }
    });

    el('form-cadastro').addEventListener('submit', async (e) => {
        e.preventDefault();
        mostrarAlertaInline('auth-alert', '');
        try {
            const data = await api('/api/auth/cadastro', {
                method: 'POST',
                body: JSON.stringify({
                    nome: el('cad-nome').value,
                    email: el('cad-email').value,
                    senha: el('cad-senha').value,
                    descricao: el('cad-descricao').value
                })
            });
            await entrarNoWorkspace(data.usuario);
            mostrarToast(`Conta criada! Bem-vindo(a), ${data.usuario.nome}.`, 'success');
        } catch (err) {
            mostrarAlertaInline('auth-alert', err.message);
            mostrarToast(err.message, 'error');
        }
    });

    el('btn-logout').addEventListener('click', () => {
        localStorage.removeItem(STORAGE_KEY);
        state.usuario = null;
        state.chatParceiroId = null;
        state.ultimasMensagens = {};
        mostrarTelaAuth();
        mostrarToast('Sessão encerrada.', 'success');
    });

    // Navegação lateral
    document.querySelectorAll('.nav-item').forEach(btn => {
        btn.addEventListener('click', () => mudarSecao(btn.dataset.section));
    });

    el('sidebar-profile-trigger').addEventListener('click', () => mudarSecao('habilidades'));

    // Sub-abas de Solicitações e Trocas
    document.querySelectorAll('[data-troca-tab]').forEach(btn => {
        btn.addEventListener('click', () => mudarAbaTroca(btn.dataset.trocaTab));
    });

    el('btn-refresh-all').addEventListener('click', async () => {
        await carregarTudo();
        mostrarToast('Feed sincronizado com o banco de dados.', 'success');
    });

    el('btn-nova-solicitacao-global').addEventListener('click', () => abrirModalSolicitacao());

    // Filtro de texto em tempo real no Feed
    el('input-filtro-texto').addEventListener('input', (e) => {
        state.filtroTexto = e.target.value.trim().toLowerCase();
        renderizarExplorar();
    });

    // Busca direta no backend por habilidade
    el('form-busca-habilidade').addEventListener('submit', async (e) => {
        e.preventDefault();
        const habilidadeId = el('select-busca-habilidade').value;
        if (!habilidadeId) return;
        try {
            const data = await api(`/api/busca?habilidadeId=${habilidadeId}`);
            renderizarResultadosBusca(data.usuarios, data.habilidade);
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });

    el('btn-limpar-busca').addEventListener('click', () => {
        el('painel-busca-ativa').classList.add('hidden');
        el('btn-limpar-busca').classList.add('hidden');
    });

    // Salvar perfil
    el('form-perfil').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            const data = await api(`/api/usuarios/${state.usuario.id}`, {
                method: 'PUT',
                body: JSON.stringify({
                    nome: el('perfil-nome').value,
                    email: el('perfil-email').value,
                    descricao: el('perfil-descricao').value
                })
            });
            state.usuario = data.usuario;
            await carregarTudo();
            mostrarToast('Perfil atualizado com sucesso.', 'success');
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });

    // Vincular habilidade
    el('form-vincular-habilidade').addEventListener('submit', async (e) => {
        e.preventDefault();
        const habilidadeId = Number(el('select-vincular-habilidade').value);
        const tipo = el('select-vincular-tipo').value;
        try {
            const data = await api(`/api/usuarios/${state.usuario.id}/habilidades`, {
                method: 'POST',
                body: JSON.stringify({ habilidadeId, tipo })
            });
            state.usuario = data.usuario;
            await carregarTudo();
            mostrarToast('Habilidade vinculada ao seu perfil.', 'success');
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });

    // Cadastrar nova habilidade
    el('form-nova-habilidade').addEventListener('submit', async (e) => {
        e.preventDefault();
        const nome = el('hab-nome').value;
        const categoria = el('hab-categoria').value;
        const nivel = el('hab-nivel').value;
        const autoVinculo = el('hab-auto-vinculo').value;

        try {
            const resp = await api('/api/habilidades', {
                method: 'POST',
                body: JSON.stringify({ nome, categoria, nivel })
            });
            if (autoVinculo && resp.habilidade && resp.habilidade.id) {
                await api(`/api/usuarios/${state.usuario.id}/habilidades`, {
                    method: 'POST',
                    body: JSON.stringify({ habilidadeId: resp.habilidade.id, tipo: autoVinculo })
                });
            }
            el('form-nova-habilidade').reset();
            await carregarTudo();
            mostrarToast(`Habilidade "${resp.habilidade.nome}" adicionada ao catálogo.`, 'success');
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });

    // Enviar solicitação de troca
    el('form-nova-solicitacao').addEventListener('submit', async (e) => {
        e.preventDefault();
        mostrarAlertaInline('modal-sol-alert', '');
        try {
            await api('/api/solicitacoes', {
                method: 'POST',
                body: JSON.stringify({
                    solicitanteId: state.usuario.id,
                    destinatarioId: Number(el('sol-destinatario').value),
                    habilidadeOferecidaId: Number(el('sol-hab-oferecida').value),
                    habilidadeDesejadaId: Number(el('sol-hab-desejada').value)
                })
            });
            fecharModal('modal-solicitacao');
            await carregarTudo();
            mudarSecao('trocas');
            mudarAbaTroca('enviadas');
            mostrarToast('Proposta de troca enviada com sucesso!', 'success');
        } catch (err) {
            mostrarAlertaInline('modal-sol-alert', err.message);
            mostrarToast(err.message, 'error');
        }
    });

    // Seletor interativo de estrelas na avaliação
    document.querySelectorAll('#star-picker .star-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const val = Number(btn.dataset.star);
            el('av-nota').value = String(val);
            atualizarEstrelasPicker(val);
        });
    });
    el('av-nota').addEventListener('input', (e) => {
        atualizarEstrelasPicker(Number(e.target.value || 0));
    });

    // Enviar avaliação
    el('form-nova-avaliacao').addEventListener('submit', async (e) => {
        e.preventDefault();
        mostrarAlertaInline('modal-av-alert', '');
        try {
            await api('/api/avaliacoes', {
                method: 'POST',
                body: JSON.stringify({
                    avaliadorId: state.usuario.id,
                    avaliadoId: Number(el('av-avaliado-id').value),
                    trocaId: Number(el('av-troca-id').value),
                    nota: Number(el('av-nota').value),
                    comentario: el('av-comentario').value
                })
            });
            fecharModal('modal-avaliacao');
            await carregarTudo();
            mostrarToast('Avaliação publicada e reputação atualizada!', 'success');
        } catch (err) {
            mostrarAlertaInline('modal-av-alert', err.message);
            mostrarToast(err.message, 'error');
        }
    });

    // Enviar mensagem no chat (Enter ou botão)
    el('form-enviar-mensagem').addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!state.chatParceiroId) return;
        const input = el('input-mensagem');
        const conteudo = input.value;
        try {
            await api('/api/mensagens', {
                method: 'POST',
                body: JSON.stringify({
                    remetenteId: state.usuario.id,
                    destinatarioId: state.chatParceiroId,
                    conteudo
                })
            });
            input.value = '';
            await carregarConversaAtiva();
            await carregarPrevisoesChat();
            await carregarMensagensNaoLidas();
            renderizarContatosChat();
            renderizarNavegacaoETopo();
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });

    el('btn-marcar-todas-lidas').addEventListener('click', async () => {
        const pendentes = state.chatMensagens.filter(
            m => m.destinatario.id === state.usuario.id && !m.lida
        );
        try {
            for (const m of pendentes) {
                await api(`/api/mensagens/${m.id}/lida`, { method: 'PUT' });
            }
            await carregarConversaAtiva();
            await carregarMensagensNaoLidas();
            renderizarContatosChat();
            renderizarNavegacaoETopo();
            mostrarToast('Mensagens marcadas como lidas.', 'success');
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });

    // Fechar modais
    document.querySelectorAll('[data-close-modal]').forEach(btn => {
        btn.addEventListener('click', () => fecharModal(btn.dataset.closeModal));
    });
    document.querySelectorAll('.modal-backdrop').forEach(backdrop => {
        backdrop.addEventListener('click', (e) => {
            if (e.target === backdrop) backdrop.classList.add('hidden');
        });
    });
}

function atualizarEstrelasPicker(nota) {
    document.querySelectorAll('#star-picker .star-btn').forEach(btn => {
        const s = Number(btn.dataset.star);
        btn.classList.toggle('active', s <= Math.round(nota));
    });
}

function mostrarTelaAuth() {
    el('auth-view').classList.remove('hidden');
    el('app-view').classList.add('hidden');
}

async function entrarNoWorkspace(usuario) {
    state.usuario = usuario;
    localStorage.setItem(STORAGE_KEY, String(usuario.id));
    el('auth-view').classList.add('hidden');
    el('app-view').classList.remove('hidden');
    await carregarTudo();
    mudarSecao('explorar');
}

window.mudarSecao = function (secao) {
    state.secaoAtual = secao;
    document.querySelectorAll('.nav-item').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.section === secao);
    });
    document.querySelectorAll('.view-section').forEach(sec => {
        sec.classList.toggle('hidden', sec.id !== `sec-${secao}`);
    });
    const meta = SECTION_META[secao] || SECTION_META.explorar;
    el('page-kicker').textContent = meta.kicker;
    el('page-title').textContent = meta.title;
};

window.mudarAbaTroca = function (tab) {
    state.trocaTabAtual = tab;
    document.querySelectorAll('[data-troca-tab]').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.trocaTab === tab);
    });
    document.querySelectorAll('.troca-pane').forEach(pane => {
        pane.classList.toggle('hidden', pane.id !== `troca-pane-${tab}`);
    });
};

// =========================================================================
// CARREGAMENTO DO BACKEND
// =========================================================================
async function carregarTudo() {
    if (!state.usuario) return;
    const uid = state.usuario.id;

    try {
        const [
            meRes,
            usersRes,
            habsRes,
            recRes,
            solRes,
            trocasRes,
            notifRes,
            avRes
        ] = await Promise.all([
            api(`/api/usuarios/${uid}`),
            api('/api/usuarios'),
            api('/api/habilidades'),
            api(`/api/recomendacoes?usuarioId=${uid}`),
            api(`/api/solicitacoes?usuarioId=${uid}`),
            api(`/api/trocas?usuarioId=${uid}`),
            api(`/api/notificacoes?usuarioId=${uid}`),
            api(`/api/avaliacoes?usuarioId=${uid}`)
        ]);

        state.usuario = meRes.usuario;
        state.usuarios = usersRes.usuarios || [];
        state.habilidades = habsRes.habilidades || [];
        state.recomendacoes = recRes.parceiros || [];
        state.solicitacoes = solRes.solicitacoes || [];
        state.trocas = trocasRes.trocas || [];
        state.notificacoes = notifRes.notificacoes || [];
        state.naoLidasNotif = notifRes.naoLidas || 0;
        state.avaliacoesRecebidas = avRes.avaliacoes || [];
        state.reputacaoPropria = avRes.reputacao || 0;

        await Promise.all([
            carregarMensagensNaoLidas(),
            carregarPrevisoesChat()
        ]);

        renderizarNavegacaoETopo();
        renderizarPillsCategorias();
        renderizarExplorar();
        renderizarSolicitacoesETrocas();
        renderizarContatosChat();
        if (state.chatParceiroId) {
            await carregarConversaAtiva();
        }
        renderizarPerfilEHabilidades();
        renderizarNotificacoesEReputacao();
        renderizarColunaDireita();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

async function carregarMensagensNaoLidas() {
    if (!state.usuario) return;
    const res = await api(`/api/mensagens/nao-lidas?usuarioId=${state.usuario.id}`);
    state.mensagensNaoLidas = res.mensagens || [];
}

async function carregarPrevisoesChat() {
    if (!state.usuario) return;
    const outros = state.usuarios.filter(u => u.id !== state.usuario.id);
    const results = await Promise.all(
        outros.map(async (u) => {
            try {
                const res = await api(`/api/mensagens/conversa?usuario1=${state.usuario.id}&usuario2=${u.id}`);
                const msgs = res.mensagens || [];
                return [u.id, msgs.length > 0 ? msgs[msgs.length - 1] : null];
            } catch {
                return [u.id, null];
            }
        })
    );
    state.ultimasMensagens = Object.fromEntries(results);
}

// =========================================================================
// RENDERIZAÇÃO: SIDEBAR & TOPBAR
// =========================================================================
function renderizarNavegacaoETopo() {
    const u = state.usuario;
    const av = el('sidebar-avatar');
    av.textContent = getIniciais(u.nome);
    av.className = `avatar-circle ${avatarCor(u.id)}`;

    el('sidebar-nome').textContent = u.nome;
    el('sidebar-email').textContent = u.email;
    el('sidebar-reputacao').textContent = Number(state.reputacaoPropria || 0).toFixed(1);
    el('sidebar-av-count').textContent = `(${state.avaliacoesRecebidas.length} av.)`;

    const pendentesRecebidas = state.solicitacoes.filter(
        s => s.destinatario.id === u.id && s.status === 'PENDENTE'
    ).length;

    atualizarBadge('badge-solicitacoes', pendentesRecebidas);
    atualizarBadge('badge-mensagens', state.mensagensNaoLidas.length);
    atualizarBadge('badge-notificacoes', state.naoLidasNotif);

    el('topbar-notif-text').textContent = `${state.naoLidasNotif} alerta(s)`;
    el('topbar-msg-text').textContent = `${state.mensagensNaoLidas.length} não lida(s)`;
}

function atualizarBadge(id, valor) {
    const badge = el(id);
    if (!badge) return;
    if (valor > 0) {
        badge.textContent = valor;
        badge.classList.remove('hidden');
    } else {
        badge.classList.add('hidden');
    }
}

// =========================================================================
// SEÇÃO 1: FEED & EXPLORAR
// =========================================================================
function renderizarPillsCategorias() {
    const categorias = ['TODAS', ...new Set(state.habilidades.map(h => h.categoria).filter(Boolean))];
    const box = el('pills-categorias');
    box.innerHTML = categorias.map(cat => {
        const label = cat === 'TODAS' ? 'Todas as áreas' : cat;
        const active = state.filtroCategoria === cat ? 'active' : '';
        return `<button type="button" class="cat-pill ${active}" onclick="selecionarCategoria('${escapeHtml(cat)}')">${escapeHtml(label)}</button>`;
    }).join('');
}

window.selecionarCategoria = function (cat) {
    state.filtroCategoria = cat;
    renderizarPillsCategorias();
    renderizarExplorar();
};

function usuarioPassaFiltros(u) {
    const q = state.filtroTexto;
    const cat = state.filtroCategoria;

    const todasHabs = [...(u.habilidadesOferecidas || []), ...(u.habilidadesDesejadas || [])];
    if (cat !== 'TODAS') {
        const temCat = todasHabs.some(h => (h.categoria || '').toLowerCase() === cat.toLowerCase());
        if (!temCat) return false;
    }

    if (q) {
        const texto = [
            u.nome,
            u.descricao,
            ...todasHabs.map(h => `${h.nome} ${h.categoria} ${h.nivel}`)
        ].join(' ').toLowerCase();
        if (!texto.includes(q)) return false;
    }
    return true;
}

function renderizarExplorar() {
    const matchesFiltrados = state.recomendacoes.filter(usuarioPassaFiltros);
    el('count-recomendacoes').textContent = matchesFiltrados.length;

    const recBox = el('lista-recomendacoes');
    if (matchesFiltrados.length === 0) {
        recBox.innerHTML = `
            <div class="empty-box">
                <i class="fa-solid fa-wand-magic-sparkles"></i>
                <p>Nenhum match encontrado para os filtros atuais.</p>
            </div>
        `;
    } else {
        recBox.innerHTML = matchesFiltrados.map(p => renderPersonCard(p, true)).join('');
    }

    // Select para busca direta por habilidade no backend
    const selectBusca = el('select-busca-habilidade');
    const prevVal = selectBusca.value;
    selectBusca.innerHTML = state.habilidades.length === 0
        ? '<option value="">Sem habilidades cadastradas</option>'
        : state.habilidades.map(h => `<option value="${h.id}">${escapeHtml(h.nome)} · ${escapeHtml(h.categoria)}</option>`).join('');
    if (prevVal && state.habilidades.some(h => String(h.id) === prevVal)) {
        selectBusca.value = prevVal;
    }

    const outros = state.usuarios.filter(u => u.id !== state.usuario.id).filter(usuarioPassaFiltros);
    el('count-comunidade').textContent = outros.length;

    const comBox = el('lista-comunidade');
    if (outros.length === 0) {
        comBox.innerHTML = `
            <div class="empty-box">
                <i class="fa-solid fa-users"></i>
                <p>Nenhum participante corresponde aos filtros aplicados.</p>
            </div>
        `;
    } else {
        const matchIds = new Set(state.recomendacoes.map(r => r.id));
        comBox.innerHTML = outros.map(u => renderPersonCard(u, matchIds.has(u.id))).join('');
    }
}

function renderizarResultadosBusca(usuarios, habilidade) {
    const filtrados = (usuarios || []).filter(u => u.id !== state.usuario.id);
    el('busca-habilidade-nome').textContent = `"${habilidade.nome}"`;
    el('count-busca').textContent = filtrados.length;
    el('painel-busca-ativa').classList.remove('hidden');
    el('btn-limpar-busca').classList.remove('hidden');

    const box = el('lista-busca-resultados');
    if (filtrados.length === 0) {
        box.innerHTML = `
            <div class="empty-box">
                <i class="fa-solid fa-magnifying-glass"></i>
                <p>Nenhum outro membro oferece "${escapeHtml(habilidade.nome)}" no momento.</p>
            </div>
        `;
    } else {
        const matchIds = new Set(state.recomendacoes.map(r => r.id));
        box.innerHTML = filtrados.map(u => renderPersonCard(u, matchIds.has(u.id))).join('');
    }
}

function renderPersonCard(u, isMatch) {
    const rep = Number(u.reputacao || 0).toFixed(1);
    const totalAv = u.totalAvaliacoes || 0;

    const ensinaPills = (u.habilidadesOferecidas || [])
        .map(h => `<span class="tag-pill teach"><i class="fa-solid fa-chalkboard-user"></i> ${escapeHtml(h.nome)}</span>`).join('');
    const aprendePills = (u.habilidadesDesejadas || [])
        .map(h => `<span class="tag-pill learn"><i class="fa-solid fa-graduation-cap"></i> ${escapeHtml(h.nome)}</span>`).join('');

    return `
        <article class="person-card ${isMatch ? 'is-match' : ''}">
            <div class="person-top">
                <div class="person-identity">
                    <div class="avatar-wrap">
                        <div class="avatar-circle ${avatarCor(u.id)}">${getIniciais(u.nome)}</div>
                        <span class="online-dot" title="Membro ativo"></span>
                    </div>
                    <div>
                        <strong>${escapeHtml(u.nome)}</strong>
                        <span class="stars-mini">
                            ${renderEstrelas(rep)}
                            <span>${rep}</span>
                            <span class="muted-xs">(${totalAv})</span>
                        </span>
                    </div>
                </div>
                ${isMatch ? '<span class="match-badge"><i class="fa-solid fa-bolt"></i> Match</span>' : ''}
            </div>

            <p class="person-bio">${escapeHtml(u.descricao || 'Membro da comunidade SwitchSkill.')}</p>

            <div class="skills-group">
                <div>
                    <div class="skills-row-label">Ensina</div>
                    <div class="pills-wrap">${ensinaPills || '<span class="muted-xs">Nenhuma vinculada</span>'}</div>
                </div>
                <div>
                    <div class="skills-row-label">Quer aprender</div>
                    <div class="pills-wrap">${aprendePills || '<span class="muted-xs">Nenhuma vinculada</span>'}</div>
                </div>
            </div>

            <div class="person-actions">
                <button type="button" class="btn btn-primary btn-sm btn-flex" onclick="abrirModalSolicitacao(${u.id})">
                    <i class="fa-solid fa-arrow-right-arrow-left"></i> Propor Troca
                </button>
                <button type="button" class="btn btn-soft btn-sm" onclick="abrirConversaCom(${u.id})" title="Enviar Mensagem">
                    <i class="fa-regular fa-comment-dots"></i> Mensagem
                </button>
                <button type="button" class="btn btn-ghost btn-sm" onclick="verPerfilParceiro(${u.id})" title="Ver Perfil">
                    <i class="fa-regular fa-user"></i>
                </button>
            </div>
        </article>
    `;
}

// =========================================================================
// SEÇÃO 2: SOLICITAÇÕES & TROCAS (ABAS)
// =========================================================================
function renderizarSolicitacoesETrocas() {
    const uid = state.usuario.id;
    const recebidas = state.solicitacoes.filter(s => s.destinatario.id === uid);
    const enviadas = state.solicitacoes.filter(s => s.solicitante.id === uid);
    const andamento = state.trocas.filter(t => t.status === 'EM_ANDAMENTO');
    const historico = state.trocas.filter(t => t.status !== 'EM_ANDAMENTO');

    el('tab-count-recebidas').textContent = recebidas.length;
    el('tab-count-enviadas').textContent = enviadas.length;
    el('tab-count-andamento').textContent = andamento.length;
    el('tab-count-historico').textContent = historico.length;

    el('lista-sol-recebidas').innerHTML = recebidas.length === 0
        ? '<div class="empty-box"><i class="fa-solid fa-inbox"></i><p>Nenhuma solicitação recebida até agora.</p></div>'
        : recebidas.map(s => renderCardSolicitacao(s, true)).join('');

    el('lista-sol-enviadas').innerHTML = enviadas.length === 0
        ? '<div class="empty-box"><i class="fa-solid fa-paper-plane"></i><p>Você ainda não enviou propostas de troca.</p></div>'
        : enviadas.map(s => renderCardSolicitacao(s, false)).join('');

    el('lista-trocas-andamento').innerHTML = andamento.length === 0
        ? '<div class="empty-box"><i class="fa-solid fa-hourglass-half"></i><p>Nenhuma troca em andamento. Aceite uma solicitação para iniciar.</p></div>'
        : andamento.map(t => renderCardTroca(t)).join('');

    el('lista-trocas-historico').innerHTML = historico.length === 0
        ? '<div class="empty-box"><i class="fa-solid fa-clock-rotate-left"></i><p>Seu histórico de trocas concluídas aparecerá aqui.</p></div>'
        : historico.map(t => renderCardTroca(t)).join('');
}

function renderCardSolicitacao(s, isRecebida) {
    const outro = isRecebida ? s.solicitante : s.destinatario;
    let acoes = '';

    if (isRecebida && s.status === 'PENDENTE') {
        acoes = `
            <button type="button" class="btn btn-green btn-sm" onclick="responderSolicitacao(${s.id}, 'ACEITA')">
                <i class="fa-solid fa-check"></i> Aceitar
            </button>
            <button type="button" class="btn btn-danger-soft btn-sm" onclick="responderSolicitacao(${s.id}, 'RECUSADA')">
                <i class="fa-solid fa-xmark"></i> Recusar
            </button>
        `;
    } else if (s.status === 'ACEITA' && !s.trocaId) {
        acoes = `
            <button type="button" class="btn btn-primary btn-sm" onclick="criarTroca(${s.id})">
                <i class="fa-solid fa-play"></i> Iniciar troca
            </button>
        `;
    } else if (s.trocaId) {
        acoes = `<span class="status-badge status-${s.trocaStatus}">Troca #${s.trocaId} · ${escapeHtml(s.trocaStatus)}</span>`;
    }

    return `
        <article class="activity-card">
            <div class="activity-top">
                <div class="activity-peer">
                    <div class="avatar-circle sm ${avatarCor(outro.id)}">${getIniciais(outro.nome)}</div>
                    <div>
                        <strong>${isRecebida ? 'Proposta de ' : 'Enviada para '}${escapeHtml(outro.nome)}</strong>
                        <div class="muted-xs">Solicitação #${s.id}</div>
                    </div>
                </div>
                <span class="status-badge status-${s.status}">${escapeHtml(s.status)}</span>
            </div>
            <div class="swap-strip">
                <span class="tag-pill teach">${escapeHtml(s.solicitante.nome)}: ${escapeHtml(s.habilidadeOferecida.nome)}</span>
                <i class="fa-solid fa-arrow-right-arrow-left text-blue"></i>
                <span class="tag-pill learn">${escapeHtml(s.destinatario.nome)}: ${escapeHtml(s.habilidadeDesejada.nome)}</span>
            </div>
            <div class="activity-actions">
                ${acoes}
                <button type="button" class="btn btn-soft btn-sm" onclick="abrirConversaCom(${outro.id})">
                    <i class="fa-regular fa-comment-dots"></i> Conversar
                </button>
            </div>
        </article>
    `;
}

function renderCardTroca(t) {
    const s = t.solicitacao;
    const uid = state.usuario.id;
    const parceiro = s.solicitante.id === uid ? s.destinatario : s.solicitante;

    let acoes = '';
    if (t.status === 'EM_ANDAMENTO') {
        acoes = `
            <button type="button" class="btn btn-green btn-sm" onclick="atualizarStatusTroca(${t.id}, 'CONCLUIDA')">
                <i class="fa-solid fa-circle-check"></i> Concluir troca
            </button>
            <button type="button" class="btn btn-danger-soft btn-sm" onclick="atualizarStatusTroca(${t.id}, 'CANCELADA')">
                <i class="fa-solid fa-ban"></i> Cancelar
            </button>
        `;
    } else if (t.status === 'CONCLUIDA') {
        if (t.avaliadaPeloUsuario) {
            acoes = `<span class="status-badge status-CONCLUIDA"><i class="fa-solid fa-star"></i> Avaliação enviada</span>`;
        } else {
            acoes = `
                <button type="button" class="btn btn-indigo btn-sm" onclick="abrirModalAvaliacao(${t.id}, ${parceiro.id}, '${escapeHtml(parceiro.nome)}')">
                    <i class="fa-solid fa-star"></i> Avaliar parceiro
                </button>
            `;
        }
    }

    return `
        <article class="activity-card">
            <div class="activity-top">
                <div class="activity-peer">
                    <div class="avatar-circle sm ${avatarCor(parceiro.id)}">${getIniciais(parceiro.nome)}</div>
                    <div>
                        <strong>Troca #${t.id} com ${escapeHtml(parceiro.nome)}</strong>
                        <div class="muted-xs">${escapeHtml(s.habilidadeOferecida.nome)} ↔ ${escapeHtml(s.habilidadeDesejada.nome)}</div>
                    </div>
                </div>
                <span class="status-badge status-${t.status}">${escapeHtml(t.status)}</span>
            </div>
            <div class="activity-actions">
                ${acoes}
                <button type="button" class="btn btn-soft btn-sm" onclick="abrirConversaCom(${parceiro.id})">
                    <i class="fa-regular fa-comment-dots"></i> Chat
                </button>
            </div>
        </article>
    `;
}

window.responderSolicitacao = async function (id, resposta) {
    try {
        await api(`/api/solicitacoes/${id}/responder`, {
            method: 'POST',
            body: JSON.stringify({ usuarioId: state.usuario.id, resposta })
        });
        await carregarTudo();
        mostrarToast(`Solicitação #${id} marcada como ${resposta}.`, 'success');
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

window.criarTroca = async function (solicitacaoId) {
    try {
        await api('/api/trocas', {
            method: 'POST',
            body: JSON.stringify({ solicitacaoId })
        });
        await carregarTudo();
        mudarAbaTroca('andamento');
        mostrarToast('Troca iniciada! Acompanhe na aba Em andamento.', 'success');
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

window.atualizarStatusTroca = async function (trocaId, status) {
    try {
        await api(`/api/trocas/${trocaId}/status`, {
            method: 'PUT',
            body: JSON.stringify({ status })
        });
        await carregarTudo();
        if (status === 'CONCLUIDA') {
            mudarAbaTroca('historico');
        }
        mostrarToast(`Troca #${trocaId} atualizada para ${status}.`, 'success');
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

// =========================================================================
// SEÇÃO 3: CHAT EM 2 COLUNAS
// =========================================================================
function renderizarContatosChat() {
    const outros = state.usuarios.filter(u => u.id !== state.usuario.id);
    el('resumo-nao-lidas').textContent = state.mensagensNaoLidas.length;

    const container = el('lista-contatos-chat');
    if (outros.length === 0) {
        container.innerHTML = '<div class="empty-box"><p>Sem contatos disponíveis.</p></div>';
        return;
    }

    container.innerHTML = outros.map(u => {
        const qtd = state.mensagensNaoLidas.filter(m => m.remetente.id === u.id).length;
        const ultima = state.ultimasMensagens[u.id];
        const preview = ultima ? ultima.conteudo : 'Iniciar conversa...';
        const active = state.chatParceiroId === u.id ? 'active' : '';

        return `
            <button type="button" class="contact-item ${active}" onclick="selecionarContatoChat(${u.id})">
                <div class="avatar-wrap">
                    <div class="avatar-circle sm ${avatarCor(u.id)}">${getIniciais(u.nome)}</div>
                    <span class="online-dot"></span>
                </div>
                <div class="contact-meta">
                    <div class="contact-top">
                        <strong>${escapeHtml(u.nome)}</strong>
                        ${qtd > 0 ? `<span class="nav-badge">${qtd}</span>` : ''}
                    </div>
                    <div class="contact-preview">${escapeHtml(preview)}</div>
                </div>
            </button>
        `;
    }).join('');
}

window.selecionarContatoChat = async function (parceiroId) {
    state.chatParceiroId = parceiroId;
    renderizarContatosChat();
    await carregarConversaAtiva();
};

window.abrirConversaCom = async function (parceiroId) {
    mudarSecao('mensagens');
    await selecionarContatoChat(parceiroId);
};

async function carregarConversaAtiva() {
    if (!state.chatParceiroId) return;
    const parceiro = state.usuarios.find(u => u.id === state.chatParceiroId);

    const av = el('chat-parceiro-avatar');
    av.textContent = getIniciais(parceiro ? parceiro.nome : 'U');
    av.className = `avatar-circle sm ${avatarCor(state.chatParceiroId)}`;

    el('chat-parceiro-nome').textContent = parceiro ? parceiro.nome : `Usuário #${state.chatParceiroId}`;
    el('chat-parceiro-sub').textContent = parceiro ? parceiro.email : '';
    el('input-mensagem').disabled = false;
    el('btn-enviar-msg').disabled = false;

    const res = await api(`/api/mensagens/conversa?usuario1=${state.usuario.id}&usuario2=${state.chatParceiroId}`);
    state.chatMensagens = res.mensagens || [];

    const temNaoLidas = state.chatMensagens.some(
        m => m.destinatario.id === state.usuario.id && !m.lida
    );
    el('btn-marcar-todas-lidas').classList.toggle('hidden', !temNaoLidas);

    const box = el('chat-mensagens');
    if (state.chatMensagens.length === 0) {
        box.innerHTML = '<div class="empty-box"><i class="fa-regular fa-paper-plane"></i><p>Nenhuma mensagem ainda. Diga olá!</p></div>';
        return;
    }

    box.innerHTML = state.chatMensagens.map(m => {
        const mine = m.remetente.id === state.usuario.id;
        const btnLida = (!mine && !m.lida)
            ? `<button type="button" class="link-btn" onclick="marcarMensagemComoLida(${m.id})">Marcar lida</button>`
            : '';
        return `
            <div class="msg-bubble ${mine ? 'mine' : ''}">
                <div>${escapeHtml(m.conteudo)}</div>
                <div class="msg-meta">
                    <span>${formatarData(m.dataEnvio)}</span>
                    <span><i class="fa-solid ${m.lida ? 'fa-check-double' : 'fa-check'}"></i> ${m.lida ? 'Lida' : 'Não lida'}</span>
                    ${btnLida}
                </div>
            </div>
        `;
    }).join('');
    box.scrollTop = box.scrollHeight;
}

window.marcarMensagemComoLida = async function (id) {
    try {
        await api(`/api/mensagens/${id}/lida`, { method: 'PUT' });
        await carregarConversaAtiva();
        await carregarMensagensNaoLidas();
        renderizarContatosChat();
        renderizarNavegacaoETopo();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

// =========================================================================
// SEÇÃO 4: PERFIL & HABILIDADES
// =========================================================================
function renderizarPerfilEHabilidades() {
    const u = state.usuario;
    el('perfil-nome').value = u.nome || '';
    el('perfil-email').value = u.email || '';
    el('perfil-descricao').value = u.descricao || '';

    const selectVinc = el('select-vincular-habilidade');
    selectVinc.innerHTML = state.habilidades.length === 0
        ? '<option value="">Crie uma habilidade ao lado</option>'
        : state.habilidades.map(h => `<option value="${h.id}">${escapeHtml(h.nome)} (${escapeHtml(h.categoria)} · ${escapeHtml(h.nivel)})</option>`).join('');

    el('minhas-oferecidas').innerHTML = (u.habilidadesOferecidas || []).length === 0
        ? '<span class="muted-xs">Nenhuma vinculada.</span>'
        : u.habilidadesOferecidas.map(h => `
            <span class="tag-pill teach">
                <i class="fa-solid fa-chalkboard-user"></i> ${escapeHtml(h.nome)} (${escapeHtml(h.nivel)})
                <button type="button" class="tag-remove" title="Remover" onclick="desvincularHabilidade(${h.id}, 'OFERECE')">×</button>
            </span>
        `).join('');

    el('minhas-desejadas').innerHTML = (u.habilidadesDesejadas || []).length === 0
        ? '<span class="muted-xs">Nenhuma vinculada.</span>'
        : u.habilidadesDesejadas.map(h => `
            <span class="tag-pill learn">
                <i class="fa-solid fa-graduation-cap"></i> ${escapeHtml(h.nome)} (${escapeHtml(h.nivel)})
                <button type="button" class="tag-remove" title="Remover" onclick="desvincularHabilidade(${h.id}, 'DESEJA_APRENDER')">×</button>
            </span>
        `).join('');

    el('count-habilidades').textContent = state.habilidades.length;
    el('lista-catalogo-habilidades').innerHTML = state.habilidades.length === 0
        ? '<div class="empty-box"><p>Catálogo vazio.</p></div>'
        : state.habilidades.map(h => `
            <div class="catalog-row">
                <div>
                    <strong>${escapeHtml(h.nome)}</strong>
                    <div class="muted-xs">${escapeHtml(h.categoria)} · ${escapeHtml(h.nivel)}</div>
                </div>
                <span class="pill-count">#${h.id}</span>
            </div>
        `).join('');
}

window.desvincularHabilidade = async function (habilidadeId, tipo) {
    try {
        const data = await api(`/api/usuarios/${state.usuario.id}/habilidades`, {
            method: 'DELETE',
            body: JSON.stringify({ habilidadeId, tipo })
        });
        state.usuario = data.usuario;
        await carregarTudo();
        mostrarToast('Habilidade removida do seu perfil.', 'success');
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

// =========================================================================
// SEÇÃO 5: NOTIFICAÇÕES & REPUTAÇÃO
// =========================================================================
function renderizarNotificacoesEReputacao() {
    el('count-notificacoes').textContent = state.notificacoes.length;
    el('lista-notificacoes').innerHTML = state.notificacoes.length === 0
        ? '<div class="empty-box"><i class="fa-regular fa-bell"></i><p>Nenhuma notificação por enquanto.</p></div>'
        : state.notificacoes.map(n => {
            const icone = n.tipo === 'MENSAGEM'
                ? 'fa-comment-dots text-blue'
                : n.tipo === 'AVALIACAO'
                    ? 'fa-star text-gold'
                    : 'fa-arrow-right-arrow-left text-indigo';
            return `
                <article class="activity-card ${n.lida ? '' : 'unread'}">
                    <div class="activity-top">
                        <div class="activity-peer">
                            <i class="fa-solid ${icone}"></i>
                            <div>
                                <strong>${escapeHtml(n.mensagem)}</strong>
                                <div class="muted-xs">${escapeHtml(n.tipo)} · ${formatarData(n.dataEnvio)}</div>
                            </div>
                        </div>
                        <span class="status-badge ${n.lida ? 'status-CONCLUIDA' : 'status-PENDENTE'}">
                            ${n.lida ? 'Lida' : 'Nova'}
                        </span>
                    </div>
                    ${!n.lida ? `
                        <div class="activity-actions">
                            <button type="button" class="btn btn-soft btn-sm" onclick="marcarNotificacaoComoLida(${n.id})">
                                <i class="fa-solid fa-check"></i> Marcar como lida
                            </button>
                        </div>
                    ` : ''}
                </article>
            `;
        }).join('');

    const rep = Number(state.reputacaoPropria || 0);
    el('rep-nota-grande').textContent = rep.toFixed(1);
    el('rep-estrelas-visuais').innerHTML = renderEstrelas(rep);
    el('rep-total-label').textContent = `${state.avaliacoesRecebidas.length} avaliação(ões) recebida(s)`;

    el('lista-minhas-avaliacoes').innerHTML = state.avaliacoesRecebidas.length === 0
        ? '<div class="empty-box"><p>Você ainda não recebeu avaliações.</p></div>'
        : state.avaliacoesRecebidas.map(a => `
            <article class="activity-card">
                <div class="activity-top">
                    <div class="activity-peer">
                        <div class="avatar-circle sm ${avatarCor(a.avaliador.id)}">${getIniciais(a.avaliador.nome)}</div>
                        <div>
                            <strong>${escapeHtml(a.avaliador.nome)}</strong>
                            <div class="stars-mini">${renderEstrelas(a.nota)} <span>${Number(a.nota).toFixed(1)}</span></div>
                        </div>
                    </div>
                    <span class="muted-xs">Troca #${a.trocaId}</span>
                </div>
                <p class="muted-sm">${escapeHtml(a.comentario || 'Sem comentário.')}</p>
            </article>
        `).join('');
}

window.marcarNotificacaoComoLida = async function (id) {
    try {
        await api(`/api/notificacoes/${id}/lida`, { method: 'PUT' });
        await carregarTudo();
        mostrarToast('Notificação marcada como lida.', 'success');
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

// =========================================================================
// COLUNA DIREITA (CONTEXTO RÁPIDO)
// =========================================================================
function renderizarColunaDireita() {
    // 1. Sugestões rápidas de Match
    const topMatches = state.recomendacoes.slice(0, 3);
    el('right-matches').innerHTML = topMatches.length === 0
        ? '<p class="muted-xs">Vincule habilidades no seu perfil para ver sugestões de match.</p>'
        : topMatches.map(m => `
            <div class="mini-context-item">
                <div class="mini-context-row">
                    <div class="avatar-circle sm ${avatarCor(m.id)}">${getIniciais(m.nome)}</div>
                    <div style="min-width:0; flex:1;">
                        <strong style="display:block; font-size:0.88rem;">${escapeHtml(m.nome)}</strong>
                        <span class="muted-xs"><i class="fa-solid fa-star star-gold"></i> ${Number(m.reputacao || 0).toFixed(1)} · Match mútuo</span>
                    </div>
                </div>
                <div class="activity-actions">
                    <button type="button" class="btn btn-primary btn-sm" onclick="abrirModalSolicitacao(${m.id})">Propor</button>
                    <button type="button" class="btn btn-soft btn-sm" onclick="abrirConversaCom(${m.id})">Chat</button>
                </div>
            </div>
        `).join('');

    // 2. Solicitações pendentes recebidas
    const pendentes = state.solicitacoes.filter(
        s => s.destinatario.id === state.usuario.id && s.status === 'PENDENTE'
    );
    el('right-pendentes').innerHTML = pendentes.length === 0
        ? '<p class="muted-xs">Nenhuma solicitação pendente no momento.</p>'
        : pendentes.slice(0, 3).map(s => `
            <div class="mini-context-item">
                <div class="mini-context-row">
                    <div class="avatar-circle sm ${avatarCor(s.solicitante.id)}">${getIniciais(s.solicitante.nome)}</div>
                    <div style="min-width:0; flex:1;">
                        <strong style="display:block; font-size:0.86rem;">${escapeHtml(s.solicitante.nome)}</strong>
                        <span class="muted-xs">${escapeHtml(s.habilidadeOferecida.nome)} ↔ ${escapeHtml(s.habilidadeDesejada.nome)}</span>
                    </div>
                </div>
                <div class="activity-actions">
                    <button type="button" class="btn btn-green btn-sm" onclick="responderSolicitacao(${s.id}, 'ACEITA')">Aceitar</button>
                    <button type="button" class="btn btn-danger-soft btn-sm" onclick="responderSolicitacao(${s.id}, 'RECUSADA')">Recusar</button>
                </div>
            </div>
        `).join('');

    // 3. Resumo das suas habilidades
    const ensina = (state.usuario.habilidadesOferecidas || [])
        .map(h => `<span class="tag-pill teach">${escapeHtml(h.nome)}</span>`).join('');
    const aprende = (state.usuario.habilidadesDesejadas || [])
        .map(h => `<span class="tag-pill learn">${escapeHtml(h.nome)}</span>`).join('');

    el('right-skills-summary').innerHTML = `
        <div>
            <div class="skills-row-label">Ensina</div>
            <div class="pills-wrap">${ensina || '<span class="muted-xs">Nenhuma</span>'}</div>
        </div>
        <div>
            <div class="skills-row-label">Quer aprender</div>
            <div class="pills-wrap">${aprende || '<span class="muted-xs">Nenhuma</span>'}</div>
        </div>
    `;
}

// =========================================================================
// MODAIS
// =========================================================================
window.abrirModalSolicitacao = function (destinatarioIdPre) {
    mostrarAlertaInline('modal-sol-alert', '');
    const outros = state.usuarios.filter(u => u.id !== state.usuario.id);

    const selDest = el('sol-destinatario');
    selDest.innerHTML = outros.length === 0
        ? '<option value="">Nenhum outro usuário cadastrado</option>'
        : outros.map(u => `<option value="${u.id}">${escapeHtml(u.nome)}</option>`).join('');

    if (destinatarioIdPre) selDest.value = String(destinatarioIdPre);

    const minhasOf = state.usuario.habilidadesOferecidas || [];
    const minhasDes = state.usuario.habilidadesDesejadas || [];
    const todas = state.habilidades || [];

    const listaOf = minhasOf.length > 0 ? minhasOf : todas;
    const listaDes = minhasDes.length > 0 ? minhasDes : todas;

    el('sol-hab-oferecida').innerHTML = listaOf.map(
        h => `<option value="${h.id}">${escapeHtml(h.nome)} (${escapeHtml(h.nivel)})</option>`
    ).join('');

    el('sol-hab-desejada').innerHTML = listaDes.map(
        h => `<option value="${h.id}">${escapeHtml(h.nome)} (${escapeHtml(h.nivel)})</option>`
    ).join('');

    const preencherMatch = () => {
        const dest = state.usuarios.find(u => u.id === Number(selDest.value));
        if (!dest) return;
        const ofComp = minhasOf.find(h => (dest.habilidadesDesejadas || []).some(d => d.id === h.id));
        const desComp = minhasDes.find(h => (dest.habilidadesOferecidas || []).some(o => o.id === h.id));
        if (ofComp) el('sol-hab-oferecida').value = String(ofComp.id);
        if (desComp) el('sol-hab-desejada').value = String(desComp.id);
    };

    selDest.onchange = preencherMatch;
    preencherMatch();

    el('modal-solicitacao').classList.remove('hidden');
};

window.abrirModalAvaliacao = function (trocaId, avaliadoId, nomeAvaliado) {
    mostrarAlertaInline('modal-av-alert', '');
    el('av-troca-id').value = String(trocaId);
    el('av-avaliado-id').value = String(avaliadoId);
    el('av-contexto').textContent = `Avaliando ${nomeAvaliado} · Troca #${trocaId}`;
    el('av-nota').value = '5';
    atualizarEstrelasPicker(5);
    el('av-comentario').value = '';
    el('modal-avaliacao').classList.remove('hidden');
};

window.verPerfilParceiro = async function (usuarioId) {
    try {
        const [userRes, avRes] = await Promise.all([
            api(`/api/usuarios/${usuarioId}`),
            api(`/api/avaliacoes?usuarioId=${usuarioId}`)
        ]);
        const p = userRes.usuario;
        const avs = avRes.avaliacoes || [];
        const rep = Number(avRes.reputacao || 0);

        const ensina = (p.habilidadesOferecidas || [])
            .map(h => `<span class="tag-pill teach">${escapeHtml(h.nome)} · ${escapeHtml(h.nivel)}</span>`).join('');
        const aprende = (p.habilidadesDesejadas || [])
            .map(h => `<span class="tag-pill learn">${escapeHtml(h.nome)} · ${escapeHtml(h.nivel)}</span>`).join('');

        el('modal-parc-titulo').textContent = p.nome;
        el('modal-parc-conteudo').innerHTML = `
            <div class="stack-form">
                <div class="activity-peer">
                    <div class="avatar-circle lg ${avatarCor(p.id)}">${getIniciais(p.nome)}</div>
                    <div>
                        <strong style="font-size:1.08rem;">${escapeHtml(p.nome)}</strong>
                        <div class="muted-xs">${escapeHtml(p.email)}</div>
                        <div class="stars-mini">${renderEstrelas(rep)} <span>${rep.toFixed(1)} (${avs.length} av.)</span></div>
                    </div>
                </div>
                <p class="person-bio">${escapeHtml(p.descricao || 'Sem bio informada.')}</p>
                <div>
                    <div class="skills-row-label">Ensina</div>
                    <div class="pills-wrap">${ensina || '<span class="muted-xs">Nenhuma</span>'}</div>
                </div>
                <div>
                    <div class="skills-row-label">Quer aprender</div>
                    <div class="pills-wrap">${aprende || '<span class="muted-xs">Nenhuma</span>'}</div>
                </div>
                <div>
                    <div class="skills-row-label">Avaliações recebidas</div>
                    <div class="stack-cards">
                        ${avs.length === 0
                            ? '<div class="empty-box"><p>Ainda sem avaliações.</p></div>'
                            : avs.map(a => `
                                <div class="activity-card">
                                    <div class="activity-top">
                                        <strong>${escapeHtml(a.avaliador.nome)}</strong>
                                        <span class="stars-mini">${renderEstrelas(a.nota)} ${Number(a.nota).toFixed(1)}</span>
                                    </div>
                                    <p class="muted-sm">${escapeHtml(a.comentario)}</p>
                                </div>
                            `).join('')}
                    </div>
                </div>
                <div class="modal-actions">
                    <button type="button" class="btn btn-soft" onclick="fecharModal('modal-parceiro'); abrirConversaCom(${p.id})">
                        <i class="fa-regular fa-comment-dots"></i> Enviar mensagem
                    </button>
                    <button type="button" class="btn btn-primary" onclick="fecharModal('modal-parceiro'); abrirModalSolicitacao(${p.id})">
                        <i class="fa-solid fa-arrow-right-arrow-left"></i> Propor troca
                    </button>
                </div>
            </div>
        `;
        el('modal-parceiro').classList.remove('hidden');
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
};

window.fecharModal = function (id) {
    const modal = el(id);
    if (modal) modal.classList.add('hidden');
};

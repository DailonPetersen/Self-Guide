const SUPABASE_URL = 'https://pyfqdfyujlufzuxnzhve.supabase.co';
const SUPABASE_ANON_KEY = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InB5ZnFkZnl1amx1Znp1eG56aHZlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODIxNjMxMDEsImV4cCI6MjA5NzczOTEwMX0.5luOODDxgFvKL_CQ35v8-1gfesgD1Z2qKgBQ_xNl2Qc';

const supabase = window.supabase.createClient(SUPABASE_URL, SUPABASE_ANON_KEY);

let currentUser = null;
let modalCallback = null;

document.addEventListener('DOMContentLoaded', () => {
    checkSession();
    setupLoginForm();
    setupNavigation();
    setupIngestForm();
    setupLogoutButtons();
    setupModal();
});

async function checkSession() {
    const { data: { session } } = await supabase.auth.getSession();
    if (session) {
        const user = session.user;
        const { data: profile } = await supabase
            .from('profiles')
            .select('role')
            .eq('id', user.id)
            .single();

        if (profile && profile.role === 'admin') {
            currentUser = user;
            showAdminScreen(user.email);
            loadSection('ingestao');
        } else {
            showAccessDenied();
        }
    } else {
        showLoginScreen();
    }
}

function showLoginScreen() {
    document.getElementById('login-screen').style.display = 'flex';
    document.getElementById('admin-screen').style.display = 'none';
    document.getElementById('access-denied-screen').style.display = 'none';
}

function showAdminScreen(email) {
    document.getElementById('login-screen').style.display = 'none';
    document.getElementById('admin-screen').style.display = 'block';
    document.getElementById('access-denied-screen').style.display = 'none';
    document.getElementById('user-email').textContent = email;
}

function showAccessDenied() {
    document.getElementById('login-screen').style.display = 'none';
    document.getElementById('admin-screen').style.display = 'none';
    document.getElementById('access-denied-screen').style.display = 'flex';
}

function setupLoginForm() {
    const form = document.getElementById('login-form');
    const errorDiv = document.getElementById('login-error');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        errorDiv.style.display = 'none';

        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;

        const { data, error } = await supabase.auth.signInWithPassword({
            email,
            password
        });

        if (error) {
            errorDiv.textContent = error.message;
            errorDiv.style.display = 'block';
            return;
        }

        if (data.user) {
            const { data: profile } = await supabase
                .from('profiles')
                .select('role')
                .eq('id', data.user.id)
                .single();

            if (profile && profile.role === 'admin') {
                currentUser = data.user;
                showAdminScreen(data.user.email);
                loadSection('ingestao');
            } else {
                await supabase.auth.signOut();
                showAccessDenied();
            }
        }
    });
}

function setupLogoutButtons() {
    document.getElementById('logout-btn').addEventListener('click', async () => {
        await supabase.auth.signOut();
        currentUser = null;
        showLoginScreen();
    });

    document.getElementById('denied-logout-btn').addEventListener('click', async () => {
        await supabase.auth.signOut();
        currentUser = null;
        showLoginScreen();
    });
}

function setupNavigation() {
    const navBtns = document.querySelectorAll('.nav-btn');
    navBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            const section = btn.dataset.section;
            loadSection(section);
        });
    });
}

function loadSection(sectionName) {
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.section === sectionName);
    });

    document.querySelectorAll('.section').forEach(section => {
        section.classList.toggle('active', section.id === 'section-' + sectionName);
    });

    switch (sectionName) {
        case 'pontos':
            loadPontos();
            break;
        case 'sugestoes':
            loadSugestoes();
            break;
        case 'logs':
            loadLogs();
            break;
    }
}

function setupIngestForm() {
    const form = document.getElementById('ingest-form');
    const resultDiv = document.getElementById('ingest-result');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        resultDiv.style.display = 'none';

        const city = document.getElementById('city-name').value;
        const categories = Array.from(document.querySelectorAll('#categories-checkboxes input:checked'))
            .map(cb => cb.value);
        const languages = Array.from(document.querySelectorAll('#languages-checkboxes input:checked'))
            .map(cb => cb.value);

        if (!city) {
            showResult(resultDiv, 'Nome da cidade é obrigatório.', 'error');
            return;
        }

        try {
            const { data, error } = await supabase.functions.invoke('batch-ingestion', {
                body: {
                    city,
                    categories,
                    languages
                }
            });

            if (error) {
                showResult(resultDiv, `Erro: ${error.message}`, 'error');
                return;
            }

            showResult(resultDiv, `Batch iniciado com sucesso! Job ID: ${data?.job_id || 'N/A'}`, 'success');
            form.reset();
        } catch (err) {
            showResult(resultDiv, `Erro ao iniciar batch: ${err.message}`, 'error');
        }
    });
}

function showResult(div, message, type) {
    div.textContent = message;
    div.className = `result-message ${type}`;
    div.style.display = 'block';
    setTimeout(() => { div.style.display = 'none'; }, 5000);
}

async function loadPontos() {
    const tbody = document.getElementById('pontos-tbody');
    tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;">Carregando...</td></tr>';

    const { data, error } = await supabase
        .from('ponto_turistico')
        .select('id, nome, cidade, raio_gatilho_metros, is_ativo')
        .order('id', { ascending: true });

    if (error) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;color:red;">Erro: ${error.message}</td></tr>`;
        return;
    }

    tbody.innerHTML = '';
    data.forEach(ponto => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${ponto.id}</td>
            <td>${ponto.nome}</td>
            <td>${ponto.cidade || ''}</td>
            <td>${ponto.raio_gatilho_metros || ''}</td>
            <td>${ponto.is_ativo ? 'Sim' : 'Não'}</td>
            <td>
                <button class="btn btn-sm btn-outline" onclick="togglePontoAtivo('${ponto.id}', ${!ponto.is_ativo})">${ponto.is_ativo ? 'Desativar' : 'Ativar'}</button>
                <button class="btn btn-sm btn-outline" onclick="editPontoRaio('${ponto.id}', ${ponto.raio_gatilho_metros || 100})">Editar Raio</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

async function togglePontoAtivo(id, newStatus) {
    showConfirmModal(
        'Confirmar alteração',
        `Deseja ${newStatus ? 'ativar' : 'desativar'} este ponto turístico?`,
        async () => {
            const { error } = await supabase
                .from('ponto_turistico')
                .update({ is_ativo: newStatus })
                .eq('id', id);

            if (error) {
                alert(`Erro ao atualizar: ${error.message}`);
            } else {
                loadPontos();
            }
        }
    );
}

async function editPontoRaio(id, currentRaio) {
    const novoRaio = prompt('Novo raio de gatilho (metros):', currentRaio);
    if (novoRaio === null) return;

    const raio = parseInt(novoRaio, 10);
    if (isNaN(raio) || raio <= 0) {
        alert('Por favor, insira um valor numérico válido maior que 0.');
        return;
    }

    showConfirmModal(
        'Confirmar alteração de raio',
        `Deseja alterar o raio de gatilho para ${raio} metros?`,
        async () => {
            const { error } = await supabase
                .from('ponto_turistico')
                .update({ raio_gatilho_metros: raio })
                .eq('id', id);

            if (error) {
                alert(`Erro ao atualizar: ${error.message}`);
            } else {
                loadPontos();
            }
        }
    );
}

async function loadSugestoes() {
    const container = document.getElementById('sugestoes-list');
    container.innerHTML = '<p>Carregando...</p>';

    const { data, error } = await supabase
        .from('sugestoes_usuario')
        .select('*')
        .eq('status', 'rejected')
        .order('created_at', { ascending: false });

    if (error) {
        container.innerHTML = `<p style="color:red;">Erro: ${error.message}</p>`;
        return;
    }

    container.innerHTML = '';
    if (data.length === 0) {
        container.innerHTML = '<p>Nenhuma sugestão rejeitada pendente.</p>';
        return;
    }

    data.forEach(sugestao => {
        const card = document.createElement('div');
        card.className = 'card';
        card.innerHTML = `
            <div class="card-header">
                <span class="card-title">${sugestao.nome || 'Sem título'}</span>
                <span class="card-meta">${new Date(sugestao.created_at).toLocaleDateString('pt-BR')}</span>
            </div>
            <p class="card-description">${sugestao.motivo_rejeicao || 'Sem motivo de rejeição registrado.'}</p>
            <p class="card-meta">Autor: ${sugestao.user_id || 'Desconhecido'}</p>
            <div class="card-actions">
                <button class="btn btn-sm btn-success" onclick="aprovarSugestao('${sugestao.id}')">Aprovar Manualmente</button>
                <button class="btn btn-sm btn-danger" onclick="rejeitarSugestao('${sugestao.id}')">Ignorar</button>
            </div>
        `;
        container.appendChild(card);
    });
}

async function aprovarSugestao(id) {
    showConfirmModal(
        'Aprovar sugestão',
        'Deseja aprovar esta sugestão e inseri-la no banco de dados?',
        async () => {
            const { data: sugestao } = await supabase
                .from('sugestoes_usuario')
                .select('*')
                .eq('id', id)
                .single();

            if (!sugestao) {
                alert('Sugestão não encontrada.');
                return;
            }

            const { error: insertError } = await supabase
                .from('ponto_turistico')
                .insert({
                    nome: sugestao.nome,
                    cidade: sugestao.cidade,
                    descricao: sugestao.descricao,
                    lat: sugestao.lat,
                    lng: sugestao.lng,
                    raio_gatilho_metros: 100,
                    is_ativo: true
                });

            if (insertError) {
                alert(`Erro ao aprovar: ${insertError.message}`);
                return;
            }

            await supabase
                .from('sugestoes_usuario')
                .update({ status: 'approved' })
                .eq('id', id);

            loadSugestoes();
        }
    );
}

async function rejeitarSugestao(id) {
    showConfirmModal(
        'Ignorar sugestão',
        'Deseja rejeitar permanentemente esta sugestão?',
        async () => {
            const { error } = await supabase
                .from('sugestoes_usuario')
                .update({ status: 'ignored' })
                .eq('id', id);

            if (error) {
                alert(`Erro ao ignorar: ${error.message}`);
            } else {
                loadSugestoes();
            }
        }
    );
}

async function loadLogs() {
    const tbody = document.getElementById('logs-tbody');
    tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;">Carregando...</td></tr>';

    const { data, error } = await supabase
        .from('log_jobs')
        .select('*')
        .order('created_at', { ascending: false })
        .limit(50);

    if (error) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;color:red;">Erro: ${error.message}</td></tr>`;
        return;
    }

    tbody.innerHTML = '';
    data.forEach(log => {
        const row = document.createElement('tr');
        const statusBadge = log.status === 'success'
            ? '<span class="badge badge-success">Success</span>'
            : log.status === 'running'
            ? '<span class="badge badge-running">Running</span>'
            : '<span class="badge badge-failed">Failed</span>';

        row.innerHTML = `
            <td>${log.job_id || log.id}</td>
            <td>${log.cidade || 'N/A'}</td>
            <td>${statusBadge}</td>
            <td>${new Date(log.created_at).toLocaleString('pt-BR')}</td>
            <td>${log.completed_at ? new Date(log.completed_at).toLocaleString('pt-BR') : '-'}</td>
        `;
        tbody.appendChild(row);
    });
}

function setupModal() {
    document.getElementById('modal-cancel').addEventListener('click', closeModal);
    document.getElementById('modal-confirm').addEventListener('click', () => {
        if (modalCallback) {
            modalCallback();
            modalCallback = null;
        }
        closeModal();
    });
}

function showConfirmModal(title, message, callback) {
    document.getElementById('modal-title').textContent = title;
    document.getElementById('modal-message').textContent = message;
    modalCallback = callback;
    document.getElementById('confirm-modal').style.display = 'flex';
}

function closeModal() {
    document.getElementById('confirm-modal').style.display = 'none';
    modalCallback = null;
}
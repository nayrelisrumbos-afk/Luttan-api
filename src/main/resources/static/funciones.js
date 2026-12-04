/* Conexión frontend-backend (MySQL) para paneles, ventas, clientes, empleados, gastos, caja y reportes. */
(() => {
    'use strict';

    const ruta = location.pathname.split('/').filter(Boolean);
    const pagina = ruta.at(-2) || 'principal';
    const rol = ruta.at(-3) || 'principal';

    const paginasProductos = ['productos', 'nuevo-producto', 'actualizar-inventario', 'inventario', 'catalogo', 'detalle-producto', 'finalizar-compra'];

    const dinero = n => '$' + Number(n || 0).toLocaleString('es-CO');
    const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));
    const normalizar = s => String(s ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
    const fechaCorta = iso => {
        if (!iso) return '—';
        const d = new Date(iso);
        return Number.isNaN(d.getTime()) ? String(iso) : d.toLocaleDateString('es-CO');
    };
    const fechaHora = iso => {
        if (!iso) return '—';
        const d = new Date(iso);
        return Number.isNaN(d.getTime()) ? String(iso) : d.toLocaleString('es-CO', { dateStyle: 'short', timeStyle: 'short' });
    };
    const horaCorta = iso => {
        if (!iso) return '—';
        const d = new Date(iso);
        return Number.isNaN(d.getTime()) ? String(iso) : d.toLocaleTimeString('es-CO', { hour: '2-digit', minute: '2-digit' });
    };

    const alertaExito = msg => window.LuttanAlert ? window.LuttanAlert.exito(msg) : Promise.resolve();
    const alertaError = msg => window.LuttanAlert ? window.LuttanAlert.error(msg) : Promise.resolve();
    const alertaAviso = msg => window.LuttanAlert ? window.LuttanAlert.advertencia(msg) : Promise.resolve();
    const pedirDato = (msg, def, opc) => window.LuttanAlert ? window.LuttanAlert.pedirDato(msg, def, opc) : Promise.resolve(null);

    async function api(url, opciones = {}) {
        const resp = await fetch(url, {
            credentials: 'same-origin',
            headers: { 'Content-Type': 'application/json', ...(opciones.headers || {}) },
            ...opciones
        });
        const data = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            throw new Error(data.error || 'Error de comunicación con el servidor');
        }
        return data;
    }

    async function sincronizarUsuarioSidebar() {
        if (!['administrador', 'empleado'].includes(rol)) return;
        if (['inicio-sesion', 'cambiar-contrasena'].includes(pagina)) return;
        try {
            const u = await api(`/api/auth/actual?rol=${encodeURIComponent(rol)}`);
            if (!u || !u.nombreCompleto) return;
            const userBox = document.querySelector('.sidebar__user');
            if (userBox) {
                const av = userBox.querySelector('.avatar');
                const nom = userBox.querySelector('strong');
                const cargo = userBox.querySelector('small');
                if (av) av.textContent = u.iniciales || 'LU';
                if (nom) nom.textContent = u.nombreCompleto;
                if (cargo) cargo.textContent = u.rol || (rol === 'administrador' ? 'Administradora' : 'Empleado');
            }
            const iconBtn = document.querySelector('.topbar .icon-button');
            if (iconBtn && u.iniciales) iconBtn.textContent = u.iniciales;
        } catch {}

        document.querySelectorAll('.sidebar__logout').forEach(a => {
            a.addEventListener('click', async e => {
                e.preventDefault();
                try { await api('/api/auth/logout', { method: 'POST' }); } catch {}
                location.href = a.getAttribute('href');
            });
        });

        // Actualizar fecha del encabezado al día actual
        const subTopbar = document.querySelector('[data-fecha-hoy]') || document.querySelector('.topbar p');
        if (subTopbar && (subTopbar.hasAttribute('data-fecha-hoy') || subTopbar.textContent.includes('2026'))) {
            const hoyTexto = new Date().toLocaleDateString('es-CO', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' });
            subTopbar.textContent = hoyTexto.charAt(0).toUpperCase() + hoyTexto.slice(1);
        }
        const badgeHoy = document.querySelector('[data-fecha-corta]') || document.querySelector('.topbar__actions button.button--soft');
        if (badgeHoy && (badgeHoy.hasAttribute('data-fecha-corta') || badgeHoy.textContent.includes('Hoy:'))) {
            badgeHoy.textContent = 'Hoy: ' + new Date().toLocaleDateString('es-CO', { day: '2-digit', month: 'short', year: 'numeric' });
        }
    }

    // Inicio de sesión
    function inicializarLogin() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;
        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            const correo = form.elements.correo?.value || form.querySelector('input[type="email"]')?.value || '';
            const contrasena = form.elements.contrasena?.value || form.querySelector('input[type="password"]')?.value || '';
            try {
                await api('/api/auth/login', {
                    method: 'POST',
                    body: JSON.stringify({ correo, contrasena, rol })
                });
                location.href = form.getAttribute('action') || '../inicio/index.html';
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    // Cambiar contraseña
    function inicializarCambioContrasena() {
        const form = document.querySelector('#form-contrasena');
        if (!form) return;
        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (form.dataset.enviando === '1') return;
            const nueva = form.elements.nueva.value;
            const confirmar = form.elements.confirmar.value;
            const mensaje = document.querySelector('#mensaje-contrasena');
            if (mensaje) mensaje.textContent = '';
            if (nueva !== confirmar) {
                await alertaError('Las contraseñas no coinciden.');
                return;
            }
            form.dataset.enviando = '1';
            try {
                const res = await api('/api/auth/cambiar-contrasena', {
                    method: 'POST',
                    body: JSON.stringify({ nueva, confirmar, rol })
                });
                form.reset();
                await alertaExito(res.mensaje || 'Contraseña actualizada.');
            } catch (err) {
                await alertaError(err.message);
            } finally {
                delete form.dataset.enviando;
            }
        });
    }

    // Perfil administrador
    async function cargarPerfilAdmin() {
        const form = document.querySelector('#profile form.form-stack');
        if (!form) return;
        try {
            const u = await api('/api/auth/actual?rol=administrador');
            if (u.nombreCompleto) {
                const card = document.querySelector('.profile-card');
                if (card) {
                    const av = card.querySelector('.profile-card__avatar');
                    const h2 = card.querySelector('h2');
                    if (av && u.iniciales) av.textContent = u.iniciales;
                    if (h2) h2.textContent = u.nombreCompleto;
                }
                if (form.elements.nombreCompleto) form.elements.nombreCompleto.value = u.nombreCompleto;
                if (form.elements.correo) form.elements.correo.value = u.correo || '';
            }
        } catch {}

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            try {
                const res = await api('/api/auth/perfil', {
                    method: 'PUT',
                    body: JSON.stringify({
                        nombreCompleto: form.elements.nombreCompleto?.value || '',
                        correo: form.elements.correo?.value || ''
                    })
                });
                const h2 = document.querySelector('.profile-card h2');
                if (h2 && res.nombreCompleto) h2.textContent = res.nombreCompleto;
                await sincronizarUsuarioSidebar();
                await alertaExito('Perfil actualizado correctamente.');
            } catch (err) {
                await alertaError(err.message);
            } finally {
                delete form.dataset.enviando;
            }
        });
    }

    // Dashboard Administrador
    async function cargarDashboardAdmin() {
        const stats = document.querySelectorAll('#dashboard .stats-grid .stat-card');
        if (!stats.length) return;
        const d = await api('/api/dashboard/admin');

        stats[0].querySelector('strong').textContent = dinero(d.ventasHoy);
        stats[0].querySelector('small').textContent = `${d.pedidosHoy} pedido(s) hoy`;
        stats[1].querySelector('strong').textContent = dinero(d.gastosHoy);
        stats[1].querySelector('small').textContent = `${d.gastosHoyCount} registro(s)`;
        stats[2].querySelector('strong').textContent = dinero(d.gananciasHoy);
        stats[2].querySelector('small').textContent = 'Neto del día';
        stats[3].querySelector('strong').textContent = String(d.pedidosHoy ?? 0);
        stats[3].querySelector('small').textContent = 'Registrados hoy';

        const barras = document.querySelectorAll('#dashboard .bar-chart i');
        (d.semanaPorcentajes || []).forEach((pct, idx) => {
            if (barras[idx]) {
                barras[idx].style.setProperty('--h', `${pct}%`);
                barras[idx].classList.toggle('active', idx === d.hoyIndex);
            }
        });

        const legend = document.querySelector('#dashboard .legend');
        const donut = document.querySelector('#dashboard .donut-chart');
        if (legend) {
            if (Array.isArray(d.categoriasResumen) && d.categoriasResumen.length) {
                const top4 = d.categoriasResumen.slice(0, 4);
                legend.innerHTML = top4.map(c =>
                    `<li>${esc(c.nombre)}<strong>${c.porcentaje}%</strong></li>`
                ).join('');
                if (donut) {
                    const colores = ['var(--pink-dark)', 'var(--orange)', 'var(--yellow)', 'var(--green)'];
                    let acum = 0;
                    const tramos = top4.map((c, i) => {
                        const ini = acum;
                        acum = Math.min(100, acum + Number(c.porcentaje || 0));
                        return `${colores[i % colores.length]} ${ini}% ${i === top4.length - 1 ? 100 : acum}%`;
                    });
                    donut.style.background = `conic-gradient(${tramos.join(', ')})`;
                }
            } else {
                legend.innerHTML = '<li>Sin ventas aún<strong>0%</strong></li>';
                if (donut) donut.style.background = 'var(--pink-light)';
            }
        }

        const listas = document.querySelectorAll('#dashboard .activity-list');
        if (listas[0]) {
            listas[0].innerHTML = (d.pedidosRecientes || []).map(p => {
                const pill = p.estado === 'Entregado' ? 'pill--green'
                    : p.estado === 'Cancelado' ? 'pill--red' : 'pill--amber';
                return `<li>
                    <span><b>${esc(p.numero)}</b>${esc(p.cliente)}</span>
                    <strong>${dinero(p.total)}<em class="pill ${pill}">${esc(p.estado)}</em></strong>
                </li>`;
            }).join('') || '<li><span>Sin pedidos registrados aún.</span></li>';
        }
        if (listas[1]) {
            listas[1].innerHTML = (d.pocoStock || []).map(i => {
                const pill = i.estado === 'Sin stock' ? 'pill--red' : 'pill--amber';
                return `<li>
                    <span><b>${esc(i.nombre)}</b>${esc(i.categoria)}</span>
                    <em class="pill ${pill}">${esc(i.stock)} / mín. ${esc(i.stockMinimo)}</em>
                </li>`;
            }).join('') || '<li><span>Todo el inventario tiene stock suficiente.</span></li>';
        }
    }

    // Dashboard Empleado
    async function cargarDashboardEmpleado() {
        const stats = document.querySelectorAll('#employee-dashboard .stats-grid .stat-card');
        if (!stats.length) return;
        const d = await api('/api/dashboard/empleado');

        stats[0].querySelector('strong').textContent = `${d.ventasHoyCount} ventas`;
        stats[1].querySelector('strong').textContent = dinero(d.recaudadoHoy);
        stats[2].querySelector('strong').textContent = d.cajaAbierta ? 'Abierta' : 'Cerrada';
        stats[2].querySelector('small').textContent = d.cajaApertura ? `Desde ${horaCorta(d.cajaApertura)}` : 'Sin turno activo';
        stats[3].querySelector('strong').textContent = String(d.pedidosPendientes ?? 0);

        const cashBadge = document.querySelector('.topbar .cash-open');
        if (cashBadge) {
            cashBadge.textContent = d.cajaAbierta ? '● Caja abierta' : '● Caja cerrada';
        }

        const listas = document.querySelectorAll('#employee-dashboard .activity-list');
        if (listas[0]) {
            listas[0].innerHTML = (d.ventasRecientes || []).map(v => `
                <li>
                    <span><b>${esc(v.numero)}</b>${esc(v.cliente)} · ${horaCorta(v.fecha)}</span>
                    <strong>${dinero(v.total)}</strong>
                </li>
            `).join('') || '<li><span>Sin ventas registradas aún.</span></li>';
        }
        if (listas[1]) {
            listas[1].innerHTML = (d.pocoStock || []).map(i => `
                <li>
                    <span><b>${esc(i.nombre)}</b>${esc(i.stock)} / mín. ${esc(i.stockMinimo)}</span>
                    <span class="pill ${i.estado === 'Sin stock' ? 'pill--red' : 'pill--amber'}">${esc(i.estado)}</span>
                </li>
            `).join('') || '<li><span>Sin alertas de inventario.</span></li>';
        }
    }

    // Clientes (Admin y Empleado)
    async function cargarClientes() {
        const tbody = document.querySelector('table tbody');
        if (!tbody) return;
        const d = await api('/api/clientes');

        const stats = document.querySelectorAll('.stats-grid .stat-card strong');
        if (stats.length >= 3) {
            stats[0].textContent = String(d.totalClientes ?? 0);
            stats[1].textContent = String(d.nuevosMes ?? 0);
            stats[2].textContent = String(d.frecuentes ?? 0);
        }

        const inputBuscar = document.querySelector('form.filters input[type="search"]');
        const esAdmin = rol === 'administrador';

        const pintar = () => {
            const q = normalizar(inputBuscar?.value || '');
            const lista = (d.clientes || []).filter(c =>
                normalizar(c.nombre).includes(q) || normalizar(c.correo).includes(q) || normalizar(c.telefono).includes(q)
            );
            tbody.innerHTML = lista.map(c => {
                const urlPerfil = `../perfil-cliente/index.html?id=${encodeURIComponent(c.idCliente)}`;
                if (esAdmin) {
                    return `<tr>
                        <td>${esc(c.nombre)}</td>
                        <td>${esc(c.correo)}</td>
                        <td>${esc(c.telefono)}</td>
                        <td>${c.pedidosCount}</td>
                        <td>${dinero(c.totalCompras)}</td>
                        <td><span class="pill pill--green">${esc(c.estado)}</span></td>
                        <td><a class="table-link" href="${urlPerfil}">Ver perfil</a></td>
                    </tr>`;
                }
                return `<tr>
                    <td>${esc(c.nombre)}</td>
                    <td>${esc(c.telefono)}</td>
                    <td>${esc(c.correo)}</td>
                    <td>${c.pedidosCount}</td>
                    <td><span class="pill pill--green">${esc(c.estado)}</span></td>
                    <td><a class="table-link" href="${urlPerfil}">Ver</a></td>
                </tr>`;
            }).join('') || '<tr><td colspan="7">No hay clientes registrados.</td></tr>';
        };

        inputBuscar?.addEventListener('input', pintar);
        document.querySelector('form.filters')?.addEventListener('submit', e => { e.preventDefault(); pintar(); });
        pintar();
    }

    // Nuevo cliente
    function inicializarNuevoCliente() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;
        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            try {
                await api('/api/clientes', {
                    method: 'POST',
                    body: JSON.stringify({
                        nombre: form.elements.nombre?.value || '',
                        correo: form.elements.correo?.value || '',
                        telefono: form.elements.telefono?.value || '',
                        direccion: form.elements.direccion?.value || '',
                        tipo_cliente: form.elements.tipo_cliente?.value || 'Normal'
                    })
                });
                await alertaExito('Cliente guardado correctamente.');
                location.href = form.getAttribute('action') || '../clientes/index.html';
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    // Perfil cliente
    async function cargarPerfilCliente() {
        const card = document.querySelector('.profile-card');
        const tbody = document.querySelector('table tbody');
        if (!card || !tbody) return;

        let id = new URLSearchParams(location.search).get('id');
        if (!id) {
            const lista = await api('/api/clientes');
            id = lista.clientes?.[0]?.idCliente;
        }
        if (!id) {
            tbody.innerHTML = '<tr><td colspan="5">No hay clientes registrados.</td></tr>';
            return;
        }

        const c = await api(`/api/clientes/${encodeURIComponent(id)}`);
        const partes = (c.nombre || 'CL').trim().split(/\s+/);
        const ini = ((partes[0]?.[0] || '') + (partes[1]?.[0] || '')).toUpperCase() || 'CL';

        const av = card.querySelector('.profile-card__avatar');
        const h2 = card.querySelector('h2');
        const dds = card.querySelectorAll('dl dd');
        const stats = card.querySelectorAll('.profile-card__stats strong');
        if (av) av.textContent = ini;
        if (h2) h2.textContent = c.nombre;
        if (dds[0]) dds[0].textContent = c.correo || '—';
        if (dds[1]) dds[1].textContent = c.telefono || '—';
        if (dds[2]) dds[2].textContent = fechaCorta(c.fechaRegistro);
        if (stats[0]) stats[0].textContent = String(c.pedidosCount ?? 0);
        if (stats[1]) stats[1].textContent = dinero(c.totalCompras);

        tbody.innerHTML = (c.historial || []).map(h => {
            const pill = h.estado === 'Entregado' ? 'pill--green'
                : h.estado === 'Cancelado' ? 'pill--red' : 'pill--amber';
            return `<tr>
                <td>${esc(h.numero)}</td>
                <td>${fechaCorta(h.fecha)}</td>
                <td>${esc(h.productos)}</td>
                <td>${dinero(h.total)}</td>
                <td><span class="pill ${pill}">${esc(h.estado)}</span></td>
            </tr>`;
        }).join('') || '<tr><td colspan="5">Este cliente aún no tiene pedidos registrados.</td></tr>';
    }

    // Empleados
    async function cargarEmpleados() {
        const tbody = document.querySelector('table tbody');
        if (!tbody) return;
        const d = await api('/api/empleados');

        const stats = document.querySelectorAll('.stats-grid .stat-card strong');
        if (stats.length >= 3) {
            stats[0].textContent = String(d.total ?? 0);
            stats[1].textContent = String(d.activos ?? 0);
            stats[2].textContent = String(d.inactivos ?? 0);
        }

        const inputBuscar = document.querySelector('form.filters input[type="search"]');
        const pintar = () => {
            const q = normalizar(inputBuscar?.value || '');
            const lista = (d.empleados || []).filter(e =>
                normalizar(e.nombreCompleto).includes(q) || normalizar(e.correo).includes(q) || normalizar(e.cargo).includes(q)
            );
            tbody.innerHTML = lista.map(e => `
                <tr>
                    <td>${esc(e.nombreCompleto)}</td>
                    <td>${esc(e.correo)}</td>
                    <td>${esc(e.cargo)}</td>
                    <td>${fechaCorta(e.fechaCreacion)}</td>
                    <td><span class="pill ${e.estado === 'Activo' ? 'pill--green' : 'pill--red'}">${esc(e.estado)}</span></td>
                    <td><a class="table-link" href="/administrador/nuevo-empleado/index.html?id=${encodeURIComponent(e.idUsuario)}">Editar</a></td>
                </tr>
            `).join('') || '<tr><td colspan="6">No hay empleados registrados.</td></tr>';
        };

        inputBuscar?.addEventListener('input', pintar);
        document.querySelector('form.filters')?.addEventListener('submit', e => { e.preventDefault(); pintar(); });
        pintar();
    }

    // Nuevo / editar empleado
    async function inicializarNuevoEmpleado() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;
        const id = new URLSearchParams(location.search).get('id');
        if (id) {
            try {
                const emp = await api(`/api/empleados/${encodeURIComponent(id)}`);
                const h1 = document.querySelector('h1');
                if (h1) h1.textContent = 'Editar Empleado';
                for (const k of ['nombre', 'apellido', 'usuario', 'correo', 'idRol', 'estado']) {
                    if (form.elements[k] && emp[k] != null) form.elements[k].value = emp[k];
                }
            } catch {}
        }

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            try {
                const payload = {
                    nombre: form.elements.nombre?.value || '',
                    apellido: form.elements.apellido?.value || '',
                    usuario: form.elements.usuario?.value || '',
                    correo: form.elements.correo?.value || '',
                    contrasena: form.elements.contrasena?.value || '',
                    idRol: form.elements.idRol?.value || 'Empleado',
                    estado: form.elements.estado?.value || 'Activo'
                };
                await api(id ? `/api/empleados/${encodeURIComponent(id)}` : '/api/empleados', {
                    method: id ? 'PUT' : 'POST',
                    body: JSON.stringify(payload)
                });
                await alertaExito('Empleado guardado correctamente.');
                location.href = form.getAttribute('action') || '../empleados/index.html';
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    // Gastos
    async function cargarGastos() {
        const tbody = document.querySelector('table tbody');
        if (!tbody) return;
        const d = await api('/api/gastos');

        const stats = document.querySelectorAll('.stats-grid .stat-card strong');
        if (stats.length >= 3) {
            stats[0].textContent = dinero(d.gastosDia);
            stats[1].textContent = dinero(d.gastosSemana);
            stats[2].textContent = dinero(d.gastosMes);
        }

        const form = document.querySelector('form.filters');
        const inputBuscar = form?.querySelector('input[type="search"]');
        const inputFecha = form?.querySelector('input[type="date"]');
        const selectCat = form?.querySelector('select');

        const pintar = () => {
            const q = normalizar(inputBuscar?.value || '');
            const f = inputFecha?.value || '';
            const cat = normalizar(selectCat?.value || '');
            const lista = (d.gastos || []).filter(g => {
                const matchText = normalizar(g.concepto).includes(q) || normalizar(g.responsable).includes(q);
                const matchFecha = !f || String(g.fecha || '').startsWith(f);
                const matchCat = !cat || cat.startsWith('todas') || normalizar(g.tipo) === cat;
                return matchText && matchFecha && matchCat;
            });

            tbody.innerHTML = lista.map(g => `
                <tr>
                    <td>${fechaCorta(g.fecha)}</td>
                    <td>${esc(g.concepto)}</td>
                    <td>${esc(g.tipo)}</td>
                    <td>${dinero(g.valor)}</td>
                    <td>${esc(g.responsable)}</td>
                </tr>
            `).join('') || '<tr><td colspan="5">No hay gastos registrados.</td></tr>';
        };

        form?.addEventListener('submit', e => { e.preventDefault(); pintar(); });
        inputBuscar?.addEventListener('input', pintar);
        inputFecha?.addEventListener('change', pintar);
        selectCat?.addEventListener('change', pintar);
        pintar();
    }

    // Registrar gasto
    function inicializarRegistrarGasto() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;
        const fechaEl = form.elements.fecha;
        if (fechaEl && !fechaEl.value) {
            fechaEl.value = new Date().toISOString().slice(0, 10);
        }

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            try {
                await api('/api/gastos', {
                    method: 'POST',
                    body: JSON.stringify({
                        concepto: form.elements.concepto?.value || '',
                        tipo: form.elements.tipo?.value || 'Otros',
                        valor: Number(form.elements.valor?.value || 0),
                        fecha: form.elements.fecha?.value || '',
                        descripcion: form.elements.descripcion?.value || ''
                    })
                });
                await alertaExito('Gasto registrado correctamente.');
                location.href = form.getAttribute('action') || '../gastos/index.html';
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    // Ventas (Admin y Empleado)
    async function cargarVentas() {
        const tbody = document.querySelector('table tbody');
        if (!tbody) return;
        const d = await api('/api/ventas');

        const stats = document.querySelectorAll('.stats-grid .stat-card strong');
        if (stats.length >= 3) {
            stats[0].textContent = dinero(d.ventasDia);
            stats[1].textContent = dinero(d.ventasSemana);
            stats[2].textContent = dinero(d.ventasMes);
        }

        const form = document.querySelector('form.filters');
        const inputBuscar = form?.querySelector('input[type="search"]');
        const fechas = form ? [...form.querySelectorAll('input[type="date"]')] : [];
        const esAdmin = rol === 'administrador';

        const pintar = () => {
            const q = normalizar(inputBuscar?.value || '');
            const fDesde = fechas[0]?.value || '';
            const fHasta = fechas[1]?.value || '';
            const lista = (d.ventas || []).filter(v => {
                const matchText = normalizar(v.cliente).includes(q) || normalizar(v.numero).includes(q);
                const fIso = String(v.fecha || '').slice(0, 10);
                const matchDesde = !fDesde || fIso >= fDesde;
                const matchHasta = !fHasta || fIso <= fHasta;
                return matchText && matchDesde && matchHasta;
            });

            tbody.innerHTML = lista.map(v => {
                const pill = v.estado === 'Entregado' ? 'pill--green'
                    : v.estado === 'Cancelado' ? 'pill--red' : 'pill--amber';
                const link = v.idCliente
                    ? `../perfil-cliente/index.html?id=${encodeURIComponent(v.idCliente)}`
                    : '../clientes/index.html';
                if (esAdmin) {
                    return `<tr>
                        <td>${esc(v.numero)}</td>
                        <td>${esc(v.cliente)}</td>
                        <td>${fechaCorta(v.fecha)}</td>
                        <td>${v.cantidadItems} items</td>
                        <td>${dinero(v.total)}</td>
                        <td><span class="pill ${pill}">${esc(v.estado)}</span></td>
                        <td><button type="button" class="table-link" style="border:0;cursor:pointer" data-ver-venta="${v.idPedido}">Ver detalle</button></td>
                    </tr>`;
                }
                return `<tr>
                    <td>${esc(v.numero)}</td>
                    <td>${esc(v.cliente)}</td>
                    <td>${fechaHora(v.fecha)}</td>
                    <td>${dinero(v.total)}</td>
                    <td><span class="pill ${pill}">${esc(v.estado)}</span></td>
                    <td><a class="table-link" href="${link}">Ver detalle</a></td>
                </tr>`;
            }).join('') || `<tr><td colspan="${esAdmin ? 7 : 6}">No hay ventas registradas aún.</td></tr>`;
        };

        form?.addEventListener('submit', e => { e.preventDefault(); pintar(); });
        inputBuscar?.addEventListener('input', pintar);
        fechas.forEach(f => f.addEventListener('change', pintar));
        pintar();

        if (esAdmin && !tbody.dataset.detalleVentaBound) {
            tbody.dataset.detalleVentaBound = '1';
            tbody.addEventListener('click', e => {
                const btn = e.target.closest('[data-ver-venta]');
                if (!btn) return;
                const v = (d.ventas || []).find(item => Number(item.idPedido) === Number(btn.dataset.verVenta));
                if (!v) return;

                window.LuttanAlert?.asegurarEstilos?.();

                const itemsHtml = (v.items && v.items.length)
                    ? v.items.map(it => `<li style="margin-bottom:4px">${esc(it.nombre || 'Producto')} × ${it.cantidad} (${dinero(it.precio)}) — <b>${dinero(it.subtotal)}</b></li>`).join('')
                    : `<li>${v.cantidadItems || 0} item(s)</li>`;

                const entregaHtml = v.tipoPedido === 'Mesa'
                    ? `<p style="margin:0 0 6px"><b>Mesa:</b> ${v.mesa ? `Mesa ${esc(v.mesa)}` : (v.idMesa ? esc(v.idMesa) : 'No asignada')}</p>`
                    : v.tipoPedido === 'Domicilio'
                        ? `<p style="margin:0 0 6px"><b>Dirección:</b> ${esc(v.direccion || 'No registrada')}${v.referencia ? ` (${esc(v.referencia)})` : ''}</p>
                           <p style="margin:0 0 6px"><b>Teléfono:</b> ${esc(v.telefono || 'No registrado')}</p>`
                        : '';
                const pagoHtml = v.metodoPago ? `<p style="margin:0 0 6px"><b>Método de pago:</b> ${esc(v.metodoPago)}</p>` : '';
                const obsHtml = v.observaciones ? `<p style="margin:0 0 6px"><b>Observaciones:</b> ${esc(v.observaciones)}</p>` : '';

                const backdrop = document.createElement('div');
                backdrop.className = 'luttan-modal-backdrop';
                backdrop.innerHTML = `
                    <div class="luttan-modal" role="dialog" aria-modal="true" style="width:min(470px,100%)">
                        <div class="luttan-modal__head">
                            <h2 class="luttan-modal__title">Detalle de venta ${esc(v.numero)}</h2>
                        </div>
                        <div style="font-size:.88rem;line-height:1.55;text-align:left">
                            <p style="margin:0 0 6px"><b>Cliente:</b> ${esc(v.cliente || 'Cliente mostrador')}</p>
                            <p style="margin:0 0 6px"><b>Fecha:</b> ${fechaHora(v.fecha)} · <b>Estado:</b> ${esc(v.estado)}</p>
                            <p style="margin:0 0 6px"><b>Tipo de pedido:</b> ${esc(v.tipoPedido || 'Llevar')}</p>
                            ${entregaHtml}${pagoHtml}${obsHtml}
                            <hr style="margin:10px 0;border:0;border-top:1px solid var(--border)">
                            <p style="margin:0 0 6px"><b>Detalle de productos:</b></p>
                            <ul style="margin:0 0 10px 18px;padding:0">${itemsHtml}</ul>
                            <p style="margin:0;font-size:1rem;color:var(--pink-dark)"><b>Total: ${dinero(v.total)}</b></p>
                        </div>
                        <div class="luttan-modal__actions">
                            <button type="button" class="luttan-modal__btn luttan-modal__btn--confirm" data-cerrar-modal>Cerrar</button>
                        </div>
                    </div>`;
                document.body.appendChild(backdrop);

                const cerrar = () => {
                    document.removeEventListener('keydown', onEsc);
                    backdrop.classList.add('is-leaving');
                    setTimeout(() => backdrop.remove(), 160);
                };
                const onEsc = ev => { if (ev.key === 'Escape') cerrar(); };
                document.addEventListener('keydown', onEsc);
                backdrop.querySelector('[data-cerrar-modal]')?.addEventListener('click', cerrar);
                backdrop.addEventListener('click', ev => { if (ev.target === backdrop) cerrar(); });
            });
        }
    }

    // Nueva venta POS (/empleado/nueva-venta/index.html)
    async function inicializarNuevaVenta() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;

        const [clientesData, productosLista, mesasLista] = await Promise.all([
            api('/api/clientes'),
            api('/api/productos?disponibles=true'),
            api('/api/mesas')
        ]);

        const selCliente = form.elements.idCliente;
        if (selCliente) {
            const opts = [new Option('Cliente mostrador', '')];
            (clientesData.clientes || []).forEach(c => opts.push(new Option(c.nombre, c.idCliente)));
            selCliente.replaceChildren(...opts);
        }

        const selProducto = form.elements.idProducto;
        const mapaProductos = new Map();
        if (selProducto) {
            selProducto.replaceChildren(...productosLista.map(p => {
                mapaProductos.set(String(p.idProducto), p);
                return new Option(`${p.nombre} — ${dinero(p.precioUnitario)}`, p.idProducto);
            }));
        }

        const selMesa = form.elements.idMesa;
        if (selMesa) {
            selMesa.innerHTML = '<option value=""></option>' + mesasLista.map(m =>
                `<option value="${m.idMesa}">Mesa ${m.numero} (${m.estado})</option>`
            ).join('');
        }

        const cantEl = form.elements.cantidad;
        const precioEl = form.elements.precio;
        const tipoEl = form.elements.tipo_pedido;
        const totalEl = form.querySelector('.total-box strong');

        if (cantEl) cantEl.step = '1';

        const recalcular = () => {
            const prod = mapaProductos.get(String(selProducto?.value || ''));
            const unit = Number(prod?.precioUnitario || 0);
            const cant = Math.max(1, Number(cantEl?.value || 1));
            const envio = tipoEl?.value === 'Domicilio' ? 3500 : 0;
            if (precioEl) precioEl.value = dinero(unit);
            if (totalEl) totalEl.textContent = dinero(unit * cant + envio);
        };

        const actualizarCamposTipo = () => {
            const tipo = tipoEl?.value || 'Llevar';
            const esMesa = tipo === 'Mesa';
            const esDom = tipo === 'Domicilio';
            if (selMesa) {
                selMesa.disabled = !esMesa;
                selMesa.required = esMesa;
                const l = selMesa.closest('label');
                if (l) l.hidden = !esMesa;
            }
            for (const k of ['direccion', 'telefono']) {
                const el = form.elements[k];
                if (!el) continue;
                el.disabled = !esDom;
                el.required = esDom;
                const l = el.closest('label');
                if (l) l.hidden = !esDom;
            }
            recalcular();
        };

        selProducto?.addEventListener('change', recalcular);
        cantEl?.addEventListener('input', recalcular);
        tipoEl?.addEventListener('change', actualizarCamposTipo);
        actualizarCamposTipo();

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            const pago = form.querySelector('input[name="payment"]:checked')?.value || 'Efectivo';
            try {
                const res = await api('/api/ventas', {
                    method: 'POST',
                    body: JSON.stringify({
                        idCliente: selCliente?.value || null,
                        idProducto: selProducto?.value,
                        cantidad: Number(cantEl?.value || 1),
                        payment: pago,
                        tipo_pedido: tipoEl?.value || 'Llevar',
                        idMesa: selMesa?.value || null,
                        direccion: form.elements.direccion?.value || '',
                        telefono: form.elements.telefono?.value || ''
                    })
                });
                await alertaExito(`Venta #${res.idPedido} registrada correctamente.`);
                location.href = form.getAttribute('action') || '../ventas/index.html';
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    // Caja (Admin y Empleado)
    async function cargarCaja() {
        const tbody = document.querySelector('table tbody');
        if (!tbody) return;
        const d = await api('/api/caja/actual');

        const stats = document.querySelectorAll('.stats-grid .stat-card strong');
        if (stats.length >= 3) {
            stats[0].textContent = dinero(d.totalIngresos);
            stats[1].textContent = dinero(d.totalEgresos);
            stats[2].textContent = dinero(d.saldoActual);
        }

        const banner = document.querySelector('.cash-open--banner');
        if (banner) {
            banner.textContent = d.abierta
                ? `● Caja actualmente abierta · Turno iniciado ${fechaHora(d.fechaApertura)}`
                : '● Caja cerrada actualmente';
        }

        const abrirInicioCaja = async () => {
            const mensajeBase = d.abierta
                ? 'Ingresa la base inicial para el inicio de caja (si ya hay movimientos se cerrará el turno anterior y se abrirá uno nuevo):'
                : 'Ingresa la base inicial de caja:';
            const valor = await pedirDato(mensajeBase, String(d.dineroBase || 200000), {
                titulo: 'Inicio de caja',
                tipoInput: 'number'
            });
            if (valor === null) return;
            const monto = Number(valor);
            if (Number.isNaN(monto) || monto < 0) {
                await alertaError('Ingresa un valor válido mayor o igual a cero.');
                return;
            }
            try {
                await api('/api/caja/abrir', {
                    method: 'POST',
                    body: JSON.stringify({ dineroBase: monto })
                });
                await alertaExito('Inicio de caja registrado correctamente.');
                location.reload();
            } catch (err) {
                await alertaError(err.message);
            }
        };

        const btnInicio = document.querySelector('[data-abrir-caja]');
        if (btnInicio) {
            btnInicio.addEventListener('click', abrirInicioCaja);
        } else {
            const btnCierre = document.querySelector('.topbar a.button');
            if (btnCierre && !d.abierta) {
                btnCierre.textContent = 'Inicio de caja';
                btnCierre.addEventListener('click', async e => {
                    e.preventDefault();
                    await abrirInicioCaja();
                });
            }
        }

        tbody.innerHTML = (d.movimientos || []).map(m => {
            const esIngreso = m.tipo === 'Ingreso';
            return `<tr>
                <td>${horaCorta(m.fecha)}</td>
                <td><span class="pill ${esIngreso ? 'pill--green' : 'pill--red'}">${esc(m.tipo)}</span></td>
                <td>${esc(m.descripcion)}</td>
                <td>${m.ingreso != null ? dinero(m.ingreso) : '—'}</td>
                <td>${m.egreso != null ? dinero(m.egreso) : '—'}</td>
                <td>${dinero(m.saldo)}</td>
            </tr>`;
        }).join('') || '<tr><td colspan="6">No hay movimientos registrados en este turno.</td></tr>';
    }

    // Cierre de caja (Admin y Empleado)
    async function inicializarCierreCaja() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;
        const d = await api('/api/caja/actual');

        const resumenValores = document.querySelectorAll('.summary-list strong');
        const esperado = Number(d.saldoActual || 0);
        if (resumenValores.length >= 3) {
            resumenValores[0].textContent = dinero(d.totalIngresos);
            resumenValores[1].textContent = dinero(d.totalEgresos);
            resumenValores[2].textContent = dinero(esperado);
        }

        const inputContado = form.elements.dineroContado || form.querySelector('input[type="number"]');
        const diffEl = form.querySelector('.difference strong');
        const actualizarDiferencia = () => {
            const contado = Number(inputContado?.value || 0);
            if (diffEl) diffEl.textContent = dinero(contado - esperado);
        };
        if (inputContado) {
            inputContado.value = String(esperado);
            inputContado.addEventListener('input', actualizarDiferencia);
        }
        actualizarDiferencia();

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            if (!d.abierta) {
                await alertaAviso('La caja ya se encuentra cerrada.');
                location.href = form.getAttribute('action') || '../caja/index.html';
                return;
            }
            try {
                await api('/api/caja/cerrar', {
                    method: 'POST',
                    body: JSON.stringify({
                        dineroContado: Number(inputContado?.value || 0),
                        observaciones: form.elements.observaciones?.value || form.querySelector('textarea')?.value || ''
                    })
                });
                await alertaExito('Cierre de caja registrado correctamente.');
                location.href = form.getAttribute('action') || '../caja/index.html';
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    // Reportes (/administrador/reportes/index.html)
    async function cargarReportes() {
        const form = document.querySelector('form.filters');
        const stats = document.querySelectorAll('#reports .stats-grid .stat-card strong');
        if (!stats.length) return;

        const fechas = form ? [...form.querySelectorAll('input[type="date"]')] : [];
        const consultar = async () => {
            const params = new URLSearchParams();
            if (fechas[0]?.value) params.set('desde', fechas[0].value);
            if (fechas[1]?.value) params.set('hasta', fechas[1].value);
            const r = await api('/api/reportes' + (params.toString() ? `?${params}` : ''));

            stats[0].textContent = dinero(r.totalVentas);
            stats[1].textContent = dinero(r.totalGastos);
            stats[2].textContent = dinero(r.ganancias);
            stats[3].textContent = Number(r.productosVendidos || 0).toLocaleString('es-CO');

            const barras = document.querySelectorAll('#reports .bar-chart i');
            (r.barrasMes || []).forEach((pct, idx) => {
                if (barras[idx]) barras[idx].style.setProperty('--h', `${pct}%`);
            });

            const ranking = document.querySelector('#reports .ranking');
            if (ranking) {
                ranking.innerHTML = (r.topProductos || []).map(p => `
                    <li>
                        <span>${esc(p.nombre)}</span>
                        <i style="--w:${p.porcentaje}%"></i>
                        <strong>${p.unidades} unid</strong>
                    </li>
                `).join('') || '<li><span>Sin ventas registradas en este periodo.</span></li>';
            }
        };

        form?.addEventListener('submit', async e => {
            e.preventDefault();
            await consultar();
        });

        form?.querySelectorAll('button').forEach(b => {
            if (!b.textContent.includes('CSV')) return;
            b.type = 'button';
            b.addEventListener('click', async () => {
                try {
                    const [ventasRes, gastosRes] = await Promise.all([api('/api/ventas'), api('/api/gastos')]);
                    const fDesde = fechas[0]?.value || '';
                    const fHasta = fechas[1]?.value || '';
                    const enRango = iso => {
                        const fIso = String(iso || '').slice(0, 10);
                        return (!fDesde || fIso >= fDesde) && (!fHasta || fIso <= fHasta);
                    };
                    const filas = [['Tipo', 'Fecha', 'Detalle', 'Valor', 'Estado']];
                    (ventasRes.ventas || []).filter(v => enRango(v.fecha))
                        .forEach(v => filas.push(['Venta', fechaCorta(v.fecha), `${v.numero} - ${v.cliente}`, v.total, v.estado]));
                    (gastosRes.gastos || []).filter(g => enRango(g.fecha))
                        .forEach(g => filas.push(['Gasto', fechaCorta(g.fecha), `${g.concepto} (${g.tipo})`, g.valor, g.responsable]));
                    const csv = '\ufeff' + filas.map(f => f.map(v => '"' + String(v ?? '').replace(/"/g, '""') + '"').join(';')).join('\r\n');
                    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = 'reporte-luttan.csv';
                    a.click();
                    setTimeout(() => URL.revokeObjectURL(url), 1000);
                    await alertaExito('Reporte CSV descargado.');
                } catch (err) {
                    await alertaError(err.message);
                }
            });
        });

        await consultar();
    }

    // Nosotros (/cliente/nosotros/index.html)
    function inicializarContacto() {
        const form = document.querySelector('form.form-stack');
        if (!form) return;
        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            try {
                await api('/api/mensajes', {
                    method: 'POST',
                    body: JSON.stringify({
                        nombre: form.elements.nombre?.value || '',
                        correo: form.elements.correo?.value || '',
                        mensaje: form.elements.mensaje?.value || ''
                    })
                });
                form.reset();
                await alertaExito('Mensaje guardado correctamente en la base de datos.');
            } catch (err) {
                await alertaError(err.message);
            } finally {
                delete form.dataset.enviando;
            }
        });
    }

    document.addEventListener('DOMContentLoaded', async () => {
        await sincronizarUsuarioSidebar();
        if (paginasProductos.includes(pagina) || (rol === 'cliente' && pagina === 'inicio')) return;

        try {
            if (pagina === 'inicio-sesion') inicializarLogin();
            else if (pagina === 'cambiar-contrasena') inicializarCambioContrasena();
            else if (pagina === 'perfil') await cargarPerfilAdmin();
            else if (rol === 'administrador' && pagina === 'inicio') await cargarDashboardAdmin();
            else if (rol === 'empleado' && pagina === 'inicio') await cargarDashboardEmpleado();
            else if (pagina === 'clientes') await cargarClientes();
            else if (pagina === 'nuevo-cliente') inicializarNuevoCliente();
            else if (pagina === 'perfil-cliente') await cargarPerfilCliente();
            else if (pagina === 'empleados') await cargarEmpleados();
            else if (pagina === 'nuevo-empleado') await inicializarNuevoEmpleado();
            else if (pagina === 'gastos') await cargarGastos();
            else if (pagina === 'registrar-gasto') inicializarRegistrarGasto();
            else if (pagina === 'ventas') await cargarVentas();
            else if (pagina === 'nueva-venta') await inicializarNuevaVenta();
            else if (pagina === 'caja') await cargarCaja();
            else if (pagina === 'cierre-caja') await inicializarCierreCaja();
            else if (pagina === 'reportes') await cargarReportes();
            else if (pagina === 'nosotros') inicializarContacto();
        } catch (err) {
            console.error('Error cargando datos:', err);
            if (rol === 'administrador') await alertaError(err.message);
        }
    });
})();
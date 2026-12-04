/* Conexión frontend-backend (MySQL) para catálogo, productos, inventario y carrito. */
(() => {
    'use strict';

    const ruta = location.pathname.split('/').filter(Boolean);
    const pagina = ruta.at(-2) || 'principal';
    const rol = ruta.at(-3) || 'principal';

    const dinero = n => '$' + Number(n || 0).toLocaleString('es-CO');
    const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));
    const normalizar = s => String(s ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
    const imagen = p => /^https?:\/\//i.test(p?.imagenUrl || '') ? p.imagenUrl : '/imagenes/luttan.jpeg';
    const alertaExito = msg => window.LuttanAlert ? window.LuttanAlert.exito(msg) : Promise.resolve();
    const alertaError = msg => window.LuttanAlert ? window.LuttanAlert.error(msg) : Promise.resolve();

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

    // Migración única e idempotente de registros previos guardados en localStorage hacia MySQL.
    async function migrarLocalStorageSiExiste() {
        if (localStorage.getItem('luttan_migrado_mysql')) return;
        let productos = [];
        let datos = {};
        try { productos = JSON.parse(localStorage.getItem('luttan_productos_v2') || '[]'); } catch {}
        try { datos = JSON.parse(localStorage.getItem('luttan_datos_v1') || '{}'); } catch {}

        const tieneExtras = (Array.isArray(productos) && productos.some(p => !String(p.idProducto || '').startsWith('demo-')))
            || (datos && Array.isArray(datos.clientes) && datos.clientes.length > 0);
        if (tieneExtras) {
            try {
                await api('/api/migracion/localstorage', {
                    method: 'POST',
                    body: JSON.stringify({ productos, datos })
                });
            } catch {
                return;
            }
        }
        localStorage.setItem('luttan_migrado_mysql', '1');
    }

    async function actualizarContadorCarrito() {
        const contadores = document.querySelectorAll('.cart-count');
        if (!contadores.length) return;
        try {
            const carrito = await api('/api/carrito');
            contadores.forEach(c => { c.textContent = carrito.totalItems ?? 0; });
        } catch {
            // Silencioso si no aplica en la pantalla actual
        }
    }

    async function agregarAlCarrito(idProducto, cantidad) {
        try {
            const carrito = await api('/api/carrito/agregar', {
                method: 'POST',
                body: JSON.stringify({ idProducto: Number(idProducto), cantidad: Number(cantidad || 1) })
            });
            document.querySelectorAll('.cart-count').forEach(c => { c.textContent = carrito.totalItems ?? 0; });
            return true;
        } catch (err) {
            await alertaError(err.message);
            return false;
        }
    }

    // 1. Administración de productos (/administrador/productos/index.html)
    async function cargarProductosAdmin() {
        const grid = document.querySelector('.product-grid');
        if (!grid) return;
        const flashEl = document.getElementById('flash-mensaje');
        const flash = flashEl?.textContent?.trim();
        if (flash) {
            flashEl.remove();
            if (/no se pudo|error/i.test(flash)) alertaError(flash);
            else alertaExito(flash);
        }
        const inputBuscar = document.querySelector('input[type="search"]');
        let lista = await api('/api/productos');

        const pintar = () => {
            const q = normalizar(inputBuscar?.value || '');
            const filtrados = lista.filter(p => normalizar(p.nombre).includes(q));
            grid.innerHTML = filtrados.map(p => {
                const activo = p.estadoEnum !== 'INACTIVO';
                const disponible = Boolean(p.disponible);
                const pillClass = !activo ? 'pill--red' : disponible ? 'pill--green' : 'pill--amber';
                return `<article class="product-card">
                    <div class="product-card__image" style="overflow:hidden"><img src="${esc(imagen(p))}" alt="${esc(p.nombre)}" style="width:100%;height:120px;max-height:120px;object-fit:cover;display:block"></div>
                    <div class="product-card__body">
                        <span class="pill ${pillClass}">${esc(p.estado)}</span>
                        <h2>${esc(p.nombre)}</h2>
                        <p>${esc(p.categoriaNombre || p.descripcion || '')}</p>
                        <strong>${dinero(p.precioUnitario)}</strong>
                        <small>Stock: ${p.stock}</small>
                        <footer>
                            <a class="button button--soft button--small" href="/administrador/nuevo-producto/index.html?id=${encodeURIComponent(p.idProducto)}">Editar</a>
                            <button type="button" class="button ${activo ? 'button--danger' : 'button--success'} button--small" data-estado="${p.idProducto}">${activo ? 'Desactivar' : 'Activar'}</button>
                        </footer>
                    </div>
                </article>`;
            }).join('') || '<p>No hay productos registrados.</p>';

            grid.querySelectorAll('[data-estado]').forEach(btn => {
                btn.addEventListener('click', async () => {
                    try {
                        const actualizado = await api(`/api/productos/${btn.dataset.estado}/estado`, { method: 'PATCH' });
                        lista = lista.map(x => x.idProducto === actualizado.idProducto ? actualizado : x);
                        pintar();
                        await alertaExito(`Producto "${actualizado.nombre}" actualizado a ${actualizado.estado}.`);
                    } catch (err) {
                        await alertaError(err.message);
                    }
                });
            });
        };

        inputBuscar?.addEventListener('input', pintar);
        document.querySelector('form.filters')?.addEventListener('submit', e => { e.preventDefault(); pintar(); });
        pintar();
    }

    // 2. Tienda cliente: inicio y catálogo
    async function cargarTiendaCliente() {
        const grid = document.querySelector('.store-product-grid');
        if (!grid) return;
        const lista = await api('/api/productos?disponibles=true');

        const pintar = () => {
            const filtro = document.querySelector('.catalog-filters .active')?.dataset.filtro || 'todas';
            let filtrados = lista.filter(p => filtro === 'todas' || normalizar(p.categoriaNombre) === filtro);
            if (pagina === 'inicio') {
                filtrados = filtrados.slice(0, 3);
            }
            grid.innerHTML = filtrados.map(p => `
                <article class="store-product" data-categoria="${esc(normalizar(p.categoriaNombre))}">
                    <a href="/cliente/detalle-producto/index.html?id=${encodeURIComponent(p.idProducto)}">
                        <img src="${esc(imagen(p))}" alt="${esc(p.nombre)}">
                    </a>
                    <h3>${esc(p.nombre)}</h3>
                    <p>${esc(p.categoriaNombre)} · ${p.stock} disponibles</p>
                    <footer>
                        <strong>${dinero(p.precioUnitario)}</strong>
                        <a href="/cliente/finalizar-compra/index.html" data-agregar="${p.idProducto}">Agregar +</a>
                    </footer>
                </article>
            `).join('') || '<p>No hay productos en esta categoría.</p>';

            grid.querySelectorAll('[data-agregar]').forEach(a => {
                a.addEventListener('click', async e => {
                    e.preventDefault();
                    if (await agregarAlCarrito(a.dataset.agregar, 1)) {
                        await alertaExito('Producto agregado al pedido.');
                    }
                });
            });
        };

        document.querySelectorAll('.catalog-filters a').forEach(a => {
            a.addEventListener('click', e => {
                e.preventDefault();
                document.querySelectorAll('.catalog-filters a').forEach(x => x.classList.remove('active'));
                a.classList.add('active');
                pintar();
            });
        });

        pintar();
    }

    // 3. Detalle de producto (/cliente/detalle-producto/index.html)
    async function cargarDetalleProducto() {
        const info = document.querySelector('.product-detail__info');
        if (!info) return;
        const params = new URLSearchParams(location.search);
        let id = params.get('id');
        let producto = null;

        try {
            if (id) {
                producto = await api(`/api/productos/${encodeURIComponent(id)}`);
            } else {
                const disponibles = await api('/api/productos?disponibles=true');
                producto = disponibles[0] || null;
                id = producto?.idProducto;
            }
        } catch {
            producto = null;
        }

        if (!producto || producto.estadoEnum === 'INACTIVO') {
            info.textContent = 'Producto no disponible.';
            return;
        }

        const imgEl = document.querySelector('.product-detail__gallery img');
        if (imgEl) {
            imgEl.src = imagen(producto);
            imgEl.alt = producto.nombre;
        }
        info.querySelector('h1').textContent = producto.nombre;
        info.querySelector('.eyebrow').textContent = producto.categoriaNombre || 'Colección';
        info.querySelector('.product-price').textContent = dinero(producto.precioUnitario);
        const descEl = info.querySelector(':scope > p');
        if (descEl) descEl.textContent = producto.descripcion || 'Dona artesanal preparada fresca cada mañana.';
        info.querySelector('.product-rating')?.remove();
        info.querySelector('ul')?.remove();
        info.querySelector(':scope > small')?.remove();

        const form = info.querySelector('form');
        if (!form) return;
        const inputCant = form.querySelector('input[type="number"]');
        if (inputCant) {
            inputCant.step = '1';
            inputCant.min = '1';
            inputCant.max = String(Math.max(1, producto.stock));
            inputCant.required = true;
        }
        const btn = form.querySelector('button');
        if (btn) btn.disabled = !producto.disponible;

        form.addEventListener('submit', async e => {
            e.preventDefault();
            const cantidad = Number(inputCant?.value || 1);
            if (await agregarAlCarrito(producto.idProducto, cantidad)) {
                await alertaExito('Inventario actualizado correctamente.');
                location.href = form.action;
            }
        });
    }

    // 4. Finalizar compra (/cliente/finalizar-compra/index.html)
    async function cargarCheckout() {
        const form = document.querySelector('.checkout-form');
        const lista = document.querySelector('.order-summary ul');
        const resumen = document.querySelector('.order-summary dl');
        if (!form || !lista || !resumen) return;

        try {
            const mesas = await api('/api/mesas');
            const selMesa = form.elements.idMesa;
            if (selMesa && Array.isArray(mesas) && mesas.length) {
                selMesa.innerHTML = '<option value=""></option>' + mesas.map(m =>
                    `<option value="${m.idMesa}">Mesa ${m.numero} (${m.estado})</option>`
                ).join('');
            }
        } catch {}

        const tipoSelect = form.elements.tipo_pedido;

        const renderCarrito = async () => {
            const carrito = await api('/api/carrito');
            const items = carrito.items || [];
            document.querySelectorAll('.cart-count').forEach(c => { c.textContent = carrito.totalItems ?? 0; });

            const valido = items.length > 0 && items.every(i => i.disponible);
            lista.innerHTML = items.map(item => `
                <li>
                    <img src="${esc(imagen(item))}" alt="${esc(item.nombre)}">
                    <span>
                        <strong>${esc(item.nombre)}</strong>
                        <small>${item.disponible ? dinero(item.precioUnitario) : 'Sin existencias suficientes'}</small>
                        <label>Cantidad <input data-cantidad="${item.idProducto}" type="number" min="1" max="${Math.max(1, item.stock)}" value="${item.cantidad}" style="width:65px"></label>
                        <button type="button" class="button button--soft button--small" data-quitar="${item.idProducto}">Quitar</button>
                    </span>
                    <b>${dinero(item.subtotal)}</b>
                </li>
            `).join('') || '<li>Tu pedido está vacío.</li>';

            const subtotal = Number(carrito.subtotal || 0);
            const envio = items.length && tipoSelect.value === 'Domicilio' ? 3500 : 0;
            const total = subtotal + envio;

            resumen.innerHTML = `<dt>Subtotal</dt><dd>${dinero(subtotal)}</dd><dt>Envío</dt><dd>${dinero(envio)}</dd><dt class="order-total">Total</dt><dd class="order-total">${dinero(total)}</dd>`;
            const btn = form.querySelector('button[type="submit"]');
            if (btn) {
                btn.disabled = !valido;
                btn.textContent = 'Confirmar pedido · ' + dinero(total);
            }

            lista.querySelectorAll('[data-quitar]').forEach(b => {
                b.addEventListener('click', async () => {
                    await api(`/api/carrito/item/${b.dataset.quitar}`, { method: 'DELETE' });
                    await renderCarrito();
                });
            });

            lista.querySelectorAll('[data-cantidad]').forEach(inp => {
                inp.addEventListener('change', async () => {
                    try {
                        await api('/api/carrito/actualizar', {
                            method: 'PUT',
                            body: JSON.stringify({
                                idProducto: Number(inp.dataset.cantidad),
                                cantidad: Number(inp.value)
                            })
                        });
                    } catch (err) {
                        await alertaError(err.message);
                    }
                    await renderCarrito();
                });
            });
        };

        const actualizarCamposEntrega = () => {
            const esMesa = tipoSelect.value === 'Mesa';
            const esDomicilio = tipoSelect.value === 'Domicilio';
            for (const [k, activo] of [['idMesa', esMesa], ['direccion', esDomicilio]]) {
                const el = form.elements[k];
                if (!el) continue;
                el.disabled = !activo;
                el.required = activo;
                const label = el.closest('label');
                if (label) label.hidden = !activo;
            }
            const refEl = form.elements.referencia_direccion;
            if (refEl) {
                refEl.disabled = !esDomicilio;
                const label = refEl.closest('label');
                if (label) label.hidden = !esDomicilio;
            }
        };

        tipoSelect.addEventListener('change', async () => {
            actualizarCamposEntrega();
            await renderCarrito();
        });

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            const metodo = form.querySelector('input[name="store-payment"]:checked')?.value || 'Pago contra entrega';
            try {
                const res = await api('/api/pedidos/checkout', {
                    method: 'POST',
                    body: JSON.stringify({
                        tipo_pedido: tipoSelect.value,
                        nombre: form.elements.nombre?.value || '',
                        telefono: form.elements.telefono?.value || '',
                        direccion: form.elements.direccion?.value || '',
                        referencia_direccion: form.elements.referencia_direccion?.value || '',
                        idMesa: form.elements.idMesa?.value || null,
                        metodo_pago: metodo
                    })
                });
                await alertaExito(`Pedido #${res.idPedido} registrado correctamente.`);
                await alertaExito('Inventario actualizado correctamente.');
                location.href = form.action;
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
                await renderCarrito();
            }
        });

        actualizarCamposEntrega();
        await renderCarrito();
    }

    // 5. Inventario (/administrador/inventario y /empleado/inventario)
    async function cargarInventario() {
        const tbody = document.querySelector('table tbody');
        if (!tbody) return;
        const datos = await api('/api/inventario');
        const stats = document.querySelectorAll('.stats-grid .stat-card strong');
        if (stats.length >= 3) {
            stats[0].textContent = `${datos.disponibles} items`;
            stats[1].textContent = `${datos.stockBajo} items`;
            stats[2].textContent = `${datos.sinStock} items`;
        }

        const esEmpleado = rol === 'empleado';
        const formFiltros = document.querySelector('form.filters');
        const inputBuscar = formFiltros?.querySelector('input[type="search"]');
        const selectCat = formFiltros?.querySelector('select');

        const pintar = () => {
            const q = normalizar(inputBuscar?.value || '');
            const catSel = normalizar(selectCat?.value || '');
            const items = (datos.items || []).filter(item => {
                const matchText = normalizar(item.nombre).includes(q) || normalizar(item.categoria).includes(q);
                const matchCat = !catSel || catSel.startsWith('todas')
                    || normalizar(item.categoria).includes(catSel)
                    || (catSel === 'donas' && item.tipoItem === 'producto');
                return matchText && matchCat;
            });

            tbody.innerHTML = items.map(item => {
                const pill = item.estado === 'Disponible' ? 'pill--green'
                    : item.estado === 'Stock bajo' ? 'pill--amber' : 'pill--red';
                if (esEmpleado) {
                    return `<tr>
                        <td>${esc(item.nombre)}</td>
                        <td>${esc(item.categoria)}</td>
                        <td>${esc(item.stock)} ${esc(item.unidad)}</td>
                        <td>${esc(item.stockMinimo)} ${esc(item.unidad)}</td>
                        <td><span class="pill ${pill}">${esc(item.estado)}</span></td>
                    </tr>`;
                }
                return `<tr>
                    <td>${esc(item.nombre)}</td>
                    <td>${esc(item.categoria)}</td>
                    <td>${esc(item.stock)}</td>
                    <td>${esc(item.stockMinimo)}</td>
                    <td>${esc(item.unidad)}</td>
                    <td><span class="pill ${pill}">${esc(item.estado)}</span></td>
                    <td><a class="table-link" href="/administrador/actualizar-inventario/index.html?id=${encodeURIComponent(item.clave)}">Editar</a></td>
                </tr>`;
            }).join('') || '<tr><td colspan="7">No hay registros en inventario.</td></tr>';
        };

        formFiltros?.addEventListener('submit', e => { e.preventDefault(); pintar(); });
        inputBuscar?.addEventListener('input', pintar);
        selectCat?.addEventListener('change', pintar);
        pintar();
    }

    // 6. Actualizar inventario (/administrador/actualizar-inventario/index.html)
    async function cargarActualizarInventario() {
        const form = document.querySelector('form:not(.filters)');
        if (!form) return;
        const sel = form.elements.idProducto;
        const datos = await api('/api/inventario');
        const items = datos.items || [];
        sel.replaceChildren(...items.map(i => new Option(`${i.nombre} (${i.stock} ${i.unidad})`, i.clave)));

        const idParam = new URLSearchParams(location.search).get('id');
        if (idParam) {
            sel.value = idParam;
        }

        form.addEventListener('submit', async e => {
            e.preventDefault();
            if (!form.reportValidity() || form.dataset.enviando === '1') return;
            form.dataset.enviando = '1';
            try {
                await api('/api/inventario/movimiento', {
                    method: 'POST',
                    body: JSON.stringify({
                        idProducto: sel.value,
                        tipo: form.elements.tipo.value,
                        cantidad: Number(form.elements.cantidad.value),
                        observaciones: form.elements.observaciones?.value || ''
                    })
                });
                await alertaExito('Inventario actualizado correctamente.');
                location.href = form.action;
            } catch (err) {
                delete form.dataset.enviando;
                await alertaError(err.message);
            }
        });
    }

    document.addEventListener('DOMContentLoaded', async () => {
        await migrarLocalStorageSiExiste();
        await actualizarContadorCarrito();

        try {
            if (pagina === 'productos') await cargarProductosAdmin();
            if (rol === 'cliente' && (pagina === 'inicio' || pagina === 'catalogo')) await cargarTiendaCliente();
            if (pagina === 'detalle-producto') await cargarDetalleProducto();
            if (pagina === 'finalizar-compra') await cargarCheckout();
            if (pagina === 'inventario') await cargarInventario();
            if (pagina === 'actualizar-inventario') await cargarActualizarInventario();
        } catch (err) {
            console.error('Error inicializando vista:', err);
            if (rol === 'administrador') await alertaError(err.message);
        }
    });
})();

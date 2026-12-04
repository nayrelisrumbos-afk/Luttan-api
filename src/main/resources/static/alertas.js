/* Componente centralizado de alertas y diálogos temáticos para Luttan Donuts. */
(() => {
    'use strict';

    if (window.LuttanAlert) return;

    const DURACION_DEFECTO = 3000;
    const DURACION_SALIDA = 220;
    const STYLE_ID = 'luttan-alert-styles';
    const STACK_ID = 'luttan-alert-stack';

    const ICONOS = {
        exito: `<svg viewBox="0 0 36 36" width="24" height="24" aria-hidden="true">
            <circle cx="18" cy="18" r="14" fill="#f2ca99"/>
            <path d="M18 4a14 14 0 0 1 13.7 11.2c-1.8 1.5-3.9.4-5.4-.8-1.6-1.3-3.1.9-5 .6-1.8-.3-2.9-2.1-4.8-1.3-1.8.8-2.8 2.4-4.7 1.7-1.6-.6-3-2-4.6-.9A14 14 0 0 1 18 4Z" fill="#6dbf8e"/>
            <circle cx="18" cy="18" r="5.2" fill="#ffffff"/>
            <path d="M13 21.5l3.5 3.3L24 17" fill="none" stroke="#2e7d50" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>`,
        error: `<svg viewBox="0 0 36 36" width="24" height="24" aria-hidden="true">
            <circle cx="18" cy="18" r="14" fill="#f2ca99"/>
            <path d="M18 4a14 14 0 0 1 13.6 10.6c-1.7 1.4-3.7.7-5.3-.5-1.7-1.2-3.3.7-5.2.5-1.9-.2-3-1.9-4.9-1.1-1.9.8-2.9 2.3-4.8 1.6-1.5-.5-2.9-1.7-4.4-.7A14 14 0 0 1 18 4Z" fill="#e8716b"/>
            <circle cx="18" cy="18" r="5.2" fill="#ffffff"/>
            <path d="M18 11.2v6.6" fill="none" stroke="#c0392b" stroke-width="2.6" stroke-linecap="round"/>
            <circle cx="18" cy="22.8" r="1.5" fill="#c0392b"/>
        </svg>`,
        advertencia: `<svg viewBox="0 0 36 36" width="24" height="24" aria-hidden="true">
            <circle cx="18" cy="18" r="14" fill="#f2ca99"/>
            <path d="M18 4a14 14 0 0 1 13.6 10.6c-1.7 1.4-3.7.7-5.3-.5-1.7-1.2-3.3.7-5.2.5-1.9-.2-3-1.9-4.9-1.1-1.9.8-2.9 2.3-4.8 1.6-1.5-.5-2.9-1.7-4.4-.7A14 14 0 0 1 18 4Z" fill="#f2ac57"/>
            <circle cx="18" cy="18" r="5.2" fill="#ffffff"/>
            <path d="M18 11.4v6.2" fill="none" stroke="#a0651a" stroke-width="2.6" stroke-linecap="round"/>
            <circle cx="18" cy="22.8" r="1.5" fill="#a0651a"/>
        </svg>`,
        info: `<svg viewBox="0 0 36 36" width="24" height="24" aria-hidden="true">
            <circle cx="18" cy="18" r="14" fill="#f2ca99"/>
            <path d="M18 4a14 14 0 0 1 13.8 11.6c-1.8 1.4-3.7.5-5.3-.7-1.6-1.2-3.2.8-5.1.5-1.8-.3-2.9-2-4.8-1.2-1.9.8-2.9 2.4-4.8 1.7-1.5-.6-2.9-1.8-4.5-.8A14 14 0 0 1 18 4Z" fill="#f23da0"/>
            <circle cx="18" cy="18" r="5" fill="#ffffff"/>
            <rect x="11.5" y="9.2" width="3.4" height="1.6" rx=".8" transform="rotate(-22 11.5 9.2)" fill="#f2d335"/>
            <rect x="21.5" y="9.8" width="3.4" height="1.6" rx=".8" transform="rotate(24 21.5 9.8)" fill="#ffffff"/>
            <rect x="16.4" y="7.5" width="3.2" height="1.6" rx=".8" fill="#6dbf8e"/>
        </svg>`
    };

    const TITULOS = {
        exito: '¡Listo!',
        error: 'Atención',
        advertencia: 'Aviso',
        info: 'Luttan Donuts'
    };

    function asegurarEstilos() {
        if (document.getElementById(STYLE_ID)) return;
        const style = document.createElement('style');
        style.id = STYLE_ID;
        style.textContent = `
            #${STACK_ID} {
                position: fixed;
                top: 20px;
                left: 50%;
                z-index: 9999;
                display: flex;
                width: min(440px, calc(100vw - 28px));
                flex-direction: column;
                align-items: center;
                gap: 10px;
                transform: translateX(-50%);
                pointer-events: none;
            }
            .luttan-alert {
                position: relative;
                display: grid;
                width: 100%;
                grid-template-columns: 42px minmax(0, 1fr) auto;
                align-items: center;
                gap: 12px;
                overflow: hidden;
                padding: 13px 14px 16px;
                border: 1.5px solid var(--border, #ffd6ec);
                border-radius: 18px;
                background: var(--surface, #ffffff);
                color: var(--text, #1a0a14);
                font-family: "Nunito", sans-serif;
                box-shadow: 0 18px 40px rgb(42 10 30 / 16%), 0 6px 16px rgb(242 61 160 / 12%);
                pointer-events: auto;
                animation: luttanAlertIn 240ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
            }
            .luttan-alert.is-leaving {
                animation: luttanAlertOut ${DURACION_SALIDA}ms ease-in forwards;
            }
            .luttan-alert__icon {
                display: grid;
                width: 42px;
                height: 42px;
                place-items: center;
                border-radius: 13px;
                background: var(--pink-light, #ffeaf5);
            }
            .luttan-alert__body {
                min-width: 0;
            }
            .luttan-alert__title {
                display: block;
                margin-bottom: 2px;
                color: var(--pink-dark, #f23da0);
                font-size: 0.72rem;
                font-weight: 900;
                letter-spacing: 0.04em;
                text-transform: uppercase;
            }
            .luttan-alert__msg {
                margin: 0;
                color: var(--text, #1a0a14);
                font-size: 0.88rem;
                font-weight: 700;
                line-height: 1.35;
                word-break: break-word;
            }
            .luttan-alert__close {
                display: grid;
                width: 28px;
                height: 28px;
                place-items: center;
                padding: 0;
                border: 0;
                border-radius: 50%;
                background: transparent;
                color: var(--muted, #b07090);
                font-family: inherit;
                font-size: 1.05rem;
                font-weight: 800;
                line-height: 1;
                cursor: pointer;
                transition: background 150ms ease, color 150ms ease;
            }
            .luttan-alert__close:hover {
                background: var(--pink-light, #ffeaf5);
                color: var(--pink-dark, #f23da0);
            }
            .luttan-alert__bar {
                position: absolute;
                right: 0;
                bottom: 0;
                left: 0;
                height: 3.5px;
                background: linear-gradient(90deg, var(--pink-dark, #f23da0), var(--orange, #f2ac57));
                transform-origin: left center;
                animation: luttanAlertBar var(--luttan-duracion, 3000ms) linear forwards;
            }
            .luttan-alert--exito {
                border-color: #bfe8cf;
            }
            .luttan-alert--exito .luttan-alert__icon {
                background: var(--green-light, #e8f7ee);
            }
            .luttan-alert--exito .luttan-alert__title {
                color: #2e7d50;
            }
            .luttan-alert--exito .luttan-alert__bar {
                background: linear-gradient(90deg, var(--green, #6dbf8e), #2e7d50);
            }
            .luttan-alert--error {
                border-color: #f6c3bf;
            }
            .luttan-alert--error .luttan-alert__icon {
                background: var(--red-light, #fdecea);
            }
            .luttan-alert--error .luttan-alert__title {
                color: #c0392b;
            }
            .luttan-alert--error .luttan-alert__bar {
                background: linear-gradient(90deg, var(--red, #e8716b), #c0392b);
            }
            .luttan-alert--advertencia {
                border-color: #f7d9aa;
            }
            .luttan-alert--advertencia .luttan-alert__icon {
                background: var(--amber-light, #fff3e0);
            }
            .luttan-alert--advertencia .luttan-alert__title {
                color: #a0651a;
            }
            .luttan-alert--advertencia .luttan-alert__bar {
                background: linear-gradient(90deg, var(--orange, #f2ac57), var(--yellow, #f2d335));
            }
            .luttan-modal-backdrop {
                position: fixed;
                inset: 0;
                z-index: 10000;
                display: grid;
                place-items: center;
                padding: 20px;
                background: rgb(42 10 30 / 48%);
                backdrop-filter: blur(4px);
                animation: luttanFadeIn 180ms ease forwards;
            }
            .luttan-modal-backdrop.is-leaving {
                animation: luttanFadeOut 160ms ease forwards;
            }
            .luttan-modal {
                width: min(410px, 100%);
                padding: 28px 26px 24px;
                border: 1.5px solid var(--border, #ffd6ec);
                border-radius: 24px;
                background: var(--surface, #ffffff);
                color: var(--text, #1a0a14);
                font-family: "Nunito", sans-serif;
                box-shadow: 0 24px 60px rgb(42 10 30 / 26%);
                animation: luttanModalIn 220ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
            }
            .luttan-modal-backdrop.is-leaving .luttan-modal {
                animation: luttanModalOut 160ms ease-in forwards;
            }
            .luttan-modal__head {
                display: flex;
                align-items: center;
                gap: 12px;
                margin-bottom: 14px;
            }
            .luttan-modal__title {
                margin: 0;
                color: var(--text, #1a0a14);
                font-family: "DM Serif Display", serif;
                font-size: 1.25rem;
                font-weight: 400;
            }
            .luttan-modal__label {
                display: block;
                margin-bottom: 10px;
                color: var(--text-soft, #7a2e5a);
                font-size: 0.86rem;
                font-weight: 800;
            }
            .luttan-modal__input {
                width: 100%;
                min-height: 44px;
                padding: 10px 14px;
                border: 1.5px solid var(--border, #ffd6ec);
                border-radius: 10px;
                outline: 0;
                background: #ffffff;
                color: var(--text, #1a0a14);
                font-family: inherit;
                font-size: 0.92rem;
                font-weight: 700;
            }
            .luttan-modal__input:focus {
                border-color: var(--pink-dark, #f23da0);
                box-shadow: 0 0 0 3px rgb(242 61 160 / 12%);
            }
            .luttan-modal__actions {
                display: flex;
                justify-content: flex-end;
                gap: 10px;
                margin-top: 18px;
            }
            .luttan-modal__btn {
                display: inline-flex;
                min-height: 40px;
                align-items: center;
                justify-content: center;
                padding: 9px 18px;
                border: 0;
                border-radius: 10px;
                font-family: inherit;
                font-size: 0.84rem;
                font-weight: 800;
                cursor: pointer;
                transition: transform 150ms ease, filter 150ms ease, box-shadow 150ms ease;
            }
            .luttan-modal__btn:hover {
                transform: translateY(-1px);
                filter: brightness(0.97);
            }
            .luttan-modal__btn--cancel {
                background: var(--pink-light, #ffeaf5);
                color: var(--pink-dark, #f23da0);
            }
            .luttan-modal__btn--confirm {
                background: linear-gradient(135deg, var(--pink-dark, #f23da0), var(--orange, #f2ac57));
                color: #ffffff;
                box-shadow: 0 7px 16px rgb(242 61 160 / 20%);
            }
            @keyframes luttanAlertIn {
                from { opacity: 0; transform: translateY(-14px) scale(0.96); }
                to { opacity: 1; transform: translateY(0) scale(1); }
            }
            @keyframes luttanAlertOut {
                from { opacity: 1; transform: translateY(0) scale(1); }
                to { opacity: 0; transform: translateY(-10px) scale(0.97); }
            }
            @keyframes luttanAlertBar {
                from { transform: scaleX(1); }
                to { transform: scaleX(0); }
            }
            @keyframes luttanFadeIn {
                from { opacity: 0; }
                to { opacity: 1; }
            }
            @keyframes luttanFadeOut {
                from { opacity: 1; }
                to { opacity: 0; }
            }
            @keyframes luttanModalIn {
                from { opacity: 0; transform: translateY(10px) scale(0.96); }
                to { opacity: 1; transform: translateY(0) scale(1); }
            }
            @keyframes luttanModalOut {
                from { opacity: 1; transform: translateY(0) scale(1); }
                to { opacity: 0; transform: translateY(8px) scale(0.97); }
            }
            @media (prefers-reduced-motion: reduce) {
                .luttan-alert, .luttan-alert.is-leaving, .luttan-alert__bar,
                .luttan-modal-backdrop, .luttan-modal {
                    animation-duration: 1ms !important;
                }
            }
        `;
        document.head.appendChild(style);
    }

    function asegurarContenedor() {
        let stack = document.getElementById(STACK_ID);
        if (!stack) {
            stack = document.createElement('div');
            stack.id = STACK_ID;
            document.body.appendChild(stack);
        }
        return stack;
    }

    /**
     * Muestra una alerta temática con animación breve y desaparición automática.
     * Devuelve una promesa que se resuelve al cerrarse la alerta para preservar flujos bloqueantes.
     */
    function mostrar(mensaje, tipo = 'info', opciones = {}) {
        asegurarEstilos();
        const stack = asegurarContenedor();
        const variante = ICONOS[tipo] ? tipo : 'info';
        const duracion = Number.isFinite(opciones.duracion) ? opciones.duracion : DURACION_DEFECTO;

        const alerta = document.createElement('div');
        alerta.className = `luttan-alert luttan-alert--${variante}`;
        alerta.setAttribute('role', variante === 'error' ? 'alert' : 'status');
        alerta.setAttribute('aria-live', variante === 'error' ? 'assertive' : 'polite');
        alerta.style.setProperty('--luttan-duracion', `${duracion}ms`);

        const icono = document.createElement('span');
        icono.className = 'luttan-alert__icon';
        icono.innerHTML = ICONOS[variante];

        const body = document.createElement('div');
        body.className = 'luttan-alert__body';

        const titulo = document.createElement('strong');
        titulo.className = 'luttan-alert__title';
        titulo.textContent = opciones.titulo || TITULOS[variante];

        const texto = document.createElement('p');
        texto.className = 'luttan-alert__msg';
        texto.textContent = String(mensaje ?? '');

        body.append(titulo, texto);

        const btnCerrar = document.createElement('button');
        btnCerrar.type = 'button';
        btnCerrar.className = 'luttan-alert__close';
        btnCerrar.setAttribute('aria-label', 'Cerrar alerta');
        btnCerrar.textContent = '×';

        const barra = document.createElement('span');
        barra.className = 'luttan-alert__bar';

        alerta.append(icono, body, btnCerrar, barra);
        stack.appendChild(alerta);

        return new Promise(resolve => {
            let cerrada = false;
            const cerrar = () => {
                if (cerrada) return;
                cerrada = true;
                clearTimeout(timer);
                alerta.classList.add('is-leaving');
                setTimeout(() => {
                    alerta.remove();
                    resolve();
                }, DURACION_SALIDA);
            };

            const timer = setTimeout(cerrar, duracion);
            btnCerrar.addEventListener('click', cerrar);
        });
    }

    /**
     * Muestra un diálogo modal temático para solicitar un dato al usuario (reemplaza prompt()).
     */
    function pedirDato(mensaje, valorInicial = '', opciones = {}) {
        asegurarEstilos();
        return new Promise(resolve => {
            const backdrop = document.createElement('div');
            backdrop.className = 'luttan-modal-backdrop';

            const modal = document.createElement('form');
            modal.className = 'luttan-modal';
            modal.setAttribute('role', 'dialog');
            modal.setAttribute('aria-modal', 'true');

            const head = document.createElement('div');
            head.className = 'luttan-modal__head';

            const icon = document.createElement('span');
            icon.className = 'luttan-alert__icon';
            icon.innerHTML = ICONOS.info;

            const title = document.createElement('h2');
            title.className = 'luttan-modal__title';
            title.textContent = opciones.titulo || 'Luttan Donuts';

            head.append(icon, title);

            const label = document.createElement('label');
            label.className = 'luttan-modal__label';
            label.textContent = String(mensaje ?? '');

            const input = document.createElement('input');
            input.className = 'luttan-modal__input';
            input.type = opciones.tipoInput || 'text';
            if (input.type === 'number') {
                input.min = '0';
                input.step = '0.01';
            }
            input.value = String(valorInicial ?? '');
            input.required = true;

            const actions = document.createElement('div');
            actions.className = 'luttan-modal__actions';

            const btnCancel = document.createElement('button');
            btnCancel.type = 'button';
            btnCancel.className = 'luttan-modal__btn luttan-modal__btn--cancel';
            btnCancel.textContent = 'Cancelar';

            const btnConfirm = document.createElement('button');
            btnConfirm.type = 'submit';
            btnConfirm.className = 'luttan-modal__btn luttan-modal__btn--confirm';
            btnConfirm.textContent = 'Aceptar';

            actions.append(btnCancel, btnConfirm);
            modal.append(head, label, input, actions);
            backdrop.appendChild(modal);
            document.body.appendChild(backdrop);

            input.focus();
            input.select();

            let resuelto = false;
            const finalizar = valor => {
                if (resuelto) return;
                resuelto = true;
                document.removeEventListener('keydown', onKeyDown);
                backdrop.classList.add('is-leaving');
                setTimeout(() => {
                    backdrop.remove();
                    resolve(valor);
                }, 160);
            };

            const onKeyDown = e => {
                if (e.key === 'Escape') {
                    e.preventDefault();
                    finalizar(null);
                }
            };

            document.addEventListener('keydown', onKeyDown);
            btnCancel.addEventListener('click', () => finalizar(null));
            backdrop.addEventListener('click', e => {
                if (e.target === backdrop) finalizar(null);
            });
            modal.addEventListener('submit', e => {
                e.preventDefault();
                finalizar(input.value);
            });
        });
    }

    window.LuttanAlert = {
        asegurarEstilos,
        mostrar,
        exito: (msg, opc) => mostrar(msg, 'exito', opc),
        error: (msg, opc) => mostrar(msg, 'error', opc),
        advertencia: (msg, opc) => mostrar(msg, 'advertencia', opc),
        info: (msg, opc) => mostrar(msg, 'info', opc),
        pedirDato
    };
})();

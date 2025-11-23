// ========== FUNCIONALIDAD GLOBAL DE CARRITO ==========
// Este script debe cargarse después de Bootstrap

(function() {
    'use strict';
    
    // Esperar a que Bootstrap esté disponible
    function waitForBootstrap(callback) {
        if (typeof bootstrap !== 'undefined' && bootstrap.Modal) {
            callback();
        } else {
            setTimeout(() => waitForBootstrap(callback), 50);
        }
    }
    
    waitForBootstrap(function() {
        initCarritoGlobal();
    });
    
    function initCarritoGlobal() {
        // Funciones auxiliares
        const redondearMoneda = (valor) => {
            return Math.round(valor * 100) / 100;
        };

        const calcularSubtotal = (precio, cantidad) => {
            return redondearMoneda(precio * cantidad);
        };

        // Mensajes en el modal del carrito
        let carritoMensajeTimeout = null;
        let carritoMensajeFadeTimeout = null;

        const mostrarMensajeCarritoModal = (mensaje, tipo = 'info') => {
            const mensajeEl = document.getElementById('carritoMensaje');
            if (!mensajeEl) return;

            if (carritoMensajeTimeout) {
                clearTimeout(carritoMensajeTimeout);
                carritoMensajeTimeout = null;
            }
            if (carritoMensajeFadeTimeout) {
                clearTimeout(carritoMensajeFadeTimeout);
                carritoMensajeFadeTimeout = null;
            }

            mensajeEl.className = `alert alert-${tipo} mt-3 mb-0`;
            mensajeEl.textContent = mensaje;
            mensajeEl.classList.remove('d-none');

            carritoMensajeTimeout = setTimeout(() => {
                mensajeEl.style.transition = 'opacity 0.5s ease';
                mensajeEl.style.opacity = '0';
                carritoMensajeFadeTimeout = setTimeout(() => {
                    mensajeEl.classList.add('d-none');
                    mensajeEl.style.opacity = '';
                    mensajeEl.style.transition = '';
                }, 500);
            }, 2000);
        };

        const ocultarMensajeCarritoModal = () => {
            const mensajeEl = document.getElementById('carritoMensaje');
            if (!mensajeEl) return;

            if (carritoMensajeTimeout) {
                clearTimeout(carritoMensajeTimeout);
                carritoMensajeTimeout = null;
            }
            if (carritoMensajeFadeTimeout) {
                clearTimeout(carritoMensajeFadeTimeout);
                carritoMensajeFadeTimeout = null;
            }

            mensajeEl.classList.add('d-none');
            mensajeEl.style.opacity = '';
            mensajeEl.style.transition = '';
        };

        // Función global para mostrar el carrito
        if (typeof window.mostrarCarrito !== 'function') {
            const modalCarritoEl = document.getElementById('modalCarrito');
            const obtenerModalCarrito = () => {
                if (!modalCarritoEl) {
                    return null;
                }
                return bootstrap.Modal.getOrCreateInstance(modalCarritoEl);
            };

            window.mostrarCarrito = function(forceMostrar = true) {
                const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
                const contenido = document.getElementById('carritoContenido');

                if (!contenido) {
                    return;
                }

                ocultarMensajeCarritoModal();

                if (!carrito.length) {
                    contenido.innerHTML = `
                        <div class="text-center py-4">
                            <i class="fas fa-shopping-cart fa-3x text-muted mb-3"></i>
                            <h5>El carrito está vacío</h5>
                            <p class="text-muted">Agrega productos o kits para comenzar tu pedido.</p>
                        </div>
                    `;
                } else {
                    let html = '<div class="table-responsive"><table class="table table-hover">';
                    html += '<thead style="background: linear-gradient(90deg, #ff69b4, #ffcc33); color: white;">';
                    html += '<tr><th>#</th><th>Producto</th><th class="text-center">Cantidad</th><th class="text-end">Precio Unit.</th><th class="text-end">Precio Total</th><th class="text-end">Desc.</th><th class="text-end">Subtotal</th><th class="text-center">Acción</th></tr>';
                    html += '</thead><tbody>';

                    let total = 0;
                    let totalDescuento = 0;

                    carrito.forEach((item, index) => {
                        const precio = Number(item.precio || 0);
                        const cantidad = Number(item.cantidad || 0);
                        const precioOriginal = Number(item.precioOriginal != null ? item.precioOriginal : item.precio || 0);
                        const precioTotal = calcularSubtotal(precioOriginal, cantidad);
                        const subtotal = calcularSubtotal(precio, cantidad);
                        const descuentoUnit = Number(item.descuentoUnitario || 0);
                        const descuentoSubtotal = redondearMoneda(descuentoUnit * cantidad);
                        totalDescuento += descuentoSubtotal;
                        total += subtotal;
                        html += `<tr>
                            <td>${index + 1}</td>
                            <td><strong>${item.nombre || 'Producto'}</strong></td>
                            <td class="text-center">${cantidad}</td>
                            <td class="text-end">S/. ${precioOriginal.toFixed(2)}</td>
                            <td class="text-end">S/. ${precioTotal.toFixed(2)}</td>
                            <td class="text-end">${descuentoSubtotal > 0 ? `S/. ${descuentoSubtotal.toFixed(2)}` : '-'}</td>
                            <td class="text-end fw-bold">S/. ${subtotal.toFixed(2)}</td>
                            <td class="text-center">
                                <button class="btn btn-sm btn-danger" onclick="eliminarDelCarrito(${index})">
                                    <i class="fas fa-trash"></i>
                                </button>
                            </td>
                        </tr>`;
                    });

                    html += '</tbody>';
                    html += `<tfoot style="background: #f8f9fa;">`;
                    if (totalDescuento > 0) {
                        html += `<tr style="font-weight: bold;">
                            <td colspan="6" class="text-end text-success">DESCUENTO APLICADO:</td>
                            <td class="text-end text-success">- S/. ${totalDescuento.toFixed(2)}</td>
                            <td></td>
                        </tr>`;
                    }
                    html += `<tr style="font-weight: bold;">
                            <td colspan="6" class="text-end">TOTAL:</td>
                            <td class="text-end" style="color: #ff69b4; font-size: 1.2rem;">S/. ${total.toFixed(2)}</td>
                            <td></td>
                        </tr>`;
                    html += `</tfoot>`;
                    html += '</table></div>';

                    contenido.innerHTML = html;
                }

                const modal = obtenerModalCarrito();
                if (!modal) {
                    return;
                }
                if (forceMostrar && !modalCarritoEl.classList.contains('show')) {
                    modal.show();
                }
            };

            if (modalCarritoEl) {
                modalCarritoEl.addEventListener('hidden.bs.modal', () => {
                    ocultarMensajeCarritoModal();
                });
            }
        }

        // Función global para eliminar del carrito
        if (typeof window.eliminarDelCarrito !== 'function') {
            window.eliminarDelCarrito = function(index) {
                const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
                if (index < 0 || index >= carrito.length) {
                    return;
                }
                const eliminado = carrito.splice(index, 1)[0];
                localStorage.setItem('carrito', JSON.stringify(carrito));
                if (typeof actualizarContadorCarrito === 'function') {
                    actualizarContadorCarrito();
                }
                if (typeof window.mostrarCarrito === 'function') {
                    window.mostrarCarrito(false);
                }
                const mensajeModal = eliminado && eliminado.nombre
                    ? `Se eliminó "${eliminado.nombre}" del carrito.`
                    : 'Se eliminó un producto del carrito.';
                mostrarMensajeCarritoModal(mensajeModal, 'info');
            };
        }

        // Inicializar botones del carrito
        function initCarritoButtons() {
            // Botón vaciar carrito
            const btnVaciar = document.getElementById('btnVaciarCarrito');
            if (btnVaciar && !btnVaciar.dataset.listener) {
                btnVaciar.dataset.listener = 'true';
                btnVaciar.addEventListener('click', () => {
                    const carritoActual = JSON.parse(localStorage.getItem('carrito') || '[]');
                    if (!carritoActual.length) {
                        mostrarMensajeCarritoModal('El carrito ya está vacío.', 'warning');
                        return;
                    }

                    localStorage.removeItem('carrito');
                    if (typeof actualizarContadorCarrito === 'function') {
                        actualizarContadorCarrito();
                    }
                    if (typeof window.mostrarCarrito === 'function') {
                        window.mostrarCarrito(false);
                    }
                    mostrarMensajeCarritoModal('Carrito vaciado correctamente.', 'info');
                });
            }

            // Botón generar evento
            const btnGenerarEvento = document.getElementById('btnGenerarEvento');
            if (btnGenerarEvento && !btnGenerarEvento.dataset.listener) {
                btnGenerarEvento.dataset.listener = 'true';
                btnGenerarEvento.addEventListener('click', async () => {
                    const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
                    if (!carrito.length) {
                        mostrarMensajeCarritoModal('El carrito está vacío. Agrega productos antes de generar un evento.', 'warning');
                        return;
                    }

                    // Verificar si el usuario está logueado
                    try {
                        const response = await fetch('/api/verificar-sesion');
                        const data = await response.json();
                        
                        if (!data.estaLogueado) {
                            // Si no está logueado, redirigir a login
                            const modalElement = document.getElementById('modalCarrito');
                            if (modalElement) {
                                const modalInstance = bootstrap.Modal.getInstance(modalElement);
                                if (modalInstance) {
                                    modalInstance.hide();
                                }
                            }
                            window.location.href = '/login';
                            return;
                        }
                        
                        // Si está logueado, continuar con el flujo normal (sin mostrar mensaje)
                        // Guardar productos en eventoProductos para la página de evento
                        localStorage.setItem('eventoProductos', JSON.stringify(carrito));

                        // Vaciar el carrito después de guardar los productos
                        localStorage.removeItem('carrito');

                        // Actualizar el contador del carrito
                        if (typeof actualizarContadorCarrito === 'function') {
                            actualizarContadorCarrito();
                        }

                        const modalElement = document.getElementById('modalCarrito');
                        if (modalElement) {
                            const modalInstance = bootstrap.Modal.getInstance(modalElement);
                            if (modalInstance) {
                                modalInstance.hide();
                            }
                        }

                        window.location.href = '/evento';
                    } catch (error) {
                        // En caso de error, redirigir a login por seguridad
                        window.location.href = '/login';
                    }
                });
            }
        }

        // Inicializar cuando el DOM esté listo
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', initCarritoButtons);
        } else {
            initCarritoButtons();
        }
    }
})();

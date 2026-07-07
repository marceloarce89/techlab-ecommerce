const API_URL = "/api";
let lineasPedidoTemporal = [];

document.addEventListener("DOMContentLoaded", async function () {
    await cargarDatosIniciales();
});

async function cargarDatosIniciales() {
    await cargarCategorias();
    await cargarProductos();
    await cargarUsuarios();
    await cargarPedidos();
    await cargarStockBajo();
}

function mostrarSeccionAdmin(id) {
    const secciones = document.querySelectorAll(".seccion-admin");

    secciones.forEach(function (seccion) {
        seccion.classList.remove("activa");
    });

    document.getElementById(id).classList.add("activa");
}

function mostrarRespuesta(data) {
    document.getElementById("respuestaApi").textContent = JSON.stringify(data, null, 2);
}

async function enviarRequest(url, opciones = {}) {
    try {
        const response = await fetch(url, opciones);

        if (response.status === 204) {
            mostrarRespuesta({
                mensaje: "Operación realizada correctamente."
            });
            return null;
        }

        const data = await response.json();
        mostrarRespuesta(data);

        if (!response.ok) {
            return null;
        }

        return data;

    } catch (error) {
        mostrarRespuesta({
            error: "No se pudo conectar con la API.",
            detalle: error.message
        });

        return null;
    }
}

/* =========================
   CATEGORÍAS
========================= */

async function cargarCategorias() {
    const categorias = await enviarRequest(`${API_URL}/categorias`);

    if (!categorias) {
        return;
    }

    const lista = document.getElementById("listaCategorias");
    const selectProductoCategoria = document.getElementById("productoCategoria");

    lista.innerHTML = "";
    selectProductoCategoria.innerHTML = "";

    categorias.forEach(function (categoria) {
        lista.innerHTML += `
            <div class="card-admin">
                <h3>${categoria.nombre}</h3>
                <p>${categoria.descripcion || ""}</p>
                <p>ID: ${categoria.id}</p>

                <div class="acciones-admin">
                    <button class="btn-editar" onclick="editarCategoria(${categoria.id})">
                        Editar
                    </button>
                    <button class="btn-eliminar" onclick="eliminarCategoria(${categoria.id})">
                        Eliminar
                    </button>
                </div>
            </div>
        `;

        selectProductoCategoria.innerHTML += `
            <option value="${categoria.id}">${categoria.nombre}</option>
        `;
    });

    if (categorias.length === 0) {
        lista.innerHTML = "<p>No hay categorías cargadas.</p>";
    }
}

async function crearCategoria() {
    const nombre = document.getElementById("categoriaNombre").value;
    const descripcion = document.getElementById("categoriaDescripcion").value;

    await enviarRequest(`${API_URL}/categorias`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            nombre: nombre,
            descripcion: descripcion
        })
    });

    document.getElementById("categoriaNombre").value = "";
    document.getElementById("categoriaDescripcion").value = "";

    await cargarCategorias();
}

async function editarCategoria(id) {
    const categoria = await enviarRequest(`${API_URL}/categorias/${id}`);

    if (!categoria) {
        return;
    }

    const nombre = prompt("Nuevo nombre de categoría:", categoria.nombre);

    if (!nombre) {
        return;
    }

    const descripcion = prompt("Nueva descripción:", categoria.descripcion || "");

    await enviarRequest(`${API_URL}/categorias/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            nombre: nombre,
            descripcion: descripcion
        })
    });

    await cargarCategorias();
}

async function eliminarCategoria(id) {
    const confirma = confirm(
        "¿Seguro que querés eliminar esta categoría?\n\n" +
        "Advertencia: si la categoría tiene productos asociados, no se podrá eliminar.\n" +
        "Primero deberías eliminar esos productos o cambiarlos de categoría."
    );

    if (!confirma) {
        return;
    }

    await enviarRequest(`${API_URL}/categorias/${id}`, {
        method: "DELETE"
    });

    await cargarCategorias();
}

/* =========================
   PRODUCTOS
========================= */

async function cargarProductos() {
    const productos = await enviarRequest(`${API_URL}/productos`);

    if (!productos) {
        return;
    }

    mostrarProductos(productos);
    cargarProductosEnSelects(productos);
}

function mostrarProductos(productos) {
    const lista = document.getElementById("listaProductos");
    lista.innerHTML = "";

    productos.forEach(function (producto) {
        const stockTexto = producto.stock <= 5
            ? `<span class="stock-bajo">${producto.stock} - Stock bajo</span>`
            : producto.stock;

        lista.innerHTML += `
            <div class="card-admin">
                <h3>${producto.nombre}</h3>
                <p>${producto.descripcion}</p>
                <p>Precio: $${producto.precio}</p>
                <p>Stock: ${stockTexto}</p>
                <p>Categoría: ${producto.categoria ? producto.categoria.nombre : "Sin categoría"}</p>
                <p>ID: ${producto.id}</p>

                <div class="acciones-admin">
                    <button class="btn-editar" onclick="editarProducto(${producto.id})">
                        Editar
                    </button>
                    <button class="btn-eliminar" onclick="eliminarProducto(${producto.id})">
                        Eliminar
                    </button>
                </div>
            </div>
        `;
    });

    if (productos.length === 0) {
        lista.innerHTML = "<p>No hay productos cargados.</p>";
    }
}

function cargarProductosEnSelects(productos) {
    const selectFavoritoProducto = document.getElementById("favoritoProducto");
    const selectPedidoProducto = document.getElementById("pedidoProducto");

    selectFavoritoProducto.innerHTML = "";
    selectPedidoProducto.innerHTML = "";

    productos.forEach(function (producto) {
        selectFavoritoProducto.innerHTML += `
            <option value="${producto.id}">
                ${producto.nombre} - Stock: ${producto.stock}
            </option>
        `;

        selectPedidoProducto.innerHTML += `
            <option value="${producto.id}">
                ${producto.nombre} - Stock: ${producto.stock}
            </option>
        `;
    });
}

async function crearProducto() {
    const nombre = document.getElementById("productoNombre").value;
    const descripcion = document.getElementById("productoDescripcion").value;
    const precio = Number(document.getElementById("productoPrecio").value);
    const imagenUrl = document.getElementById("productoImagen").value;
    const stock = Number(document.getElementById("productoStock").value);
    const categoriaId = Number(document.getElementById("productoCategoria").value);

    await enviarRequest(`${API_URL}/productos`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            nombre: nombre,
            descripcion: descripcion,
            precio: precio,
            imagenUrl: imagenUrl,
            stock: stock,
            categoriaId: categoriaId
        })
    });

    document.getElementById("productoNombre").value = "";
    document.getElementById("productoDescripcion").value = "";
    document.getElementById("productoPrecio").value = "";
    document.getElementById("productoImagen").value = "";
    document.getElementById("productoStock").value = "";

    await cargarProductos();
    await cargarStockBajo();
}

async function editarProducto(id) {
    const producto = await enviarRequest(`${API_URL}/productos/${id}`);

    if (!producto) {
        return;
    }

    const nombre = prompt("Nombre:", producto.nombre);

    if (!nombre) {
        return;
    }

    const descripcion = prompt("Descripción:", producto.descripcion);

    if (!descripcion) {
        return;
    }

    const precio = Number(prompt("Precio:", producto.precio));
    const imagenUrl = prompt("Imagen URL:", producto.imagenUrl || "");
    const stock = Number(prompt("Stock:", producto.stock));
    const categoriaId = Number(prompt("ID Categoría:", producto.categoria.id));

    await enviarRequest(`${API_URL}/productos/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            nombre: nombre,
            descripcion: descripcion,
            precio: precio,
            imagenUrl: imagenUrl,
            stock: stock,
            categoriaId: categoriaId
        })
    });

    await cargarProductos();
    await cargarStockBajo();
}

async function eliminarProducto(id) {
    const confirma = confirm(
        "¿Seguro que querés eliminar este producto?\n\n" +
        "Advertencia: si el producto está asociado a pedidos o favoritos, puede no eliminarse.\n" +
        "Esto evita romper información histórica del sistema."
    );

    if (!confirma) {
        return;
    }

    await enviarRequest(`${API_URL}/productos/${id}`, {
        method: "DELETE"
    });

    await cargarProductos();
    await cargarStockBajo();
}

async function buscarProducto() {
    const texto = document.getElementById("buscarProductoTexto").value.trim();

    if (texto === "") {
        await cargarProductos();
        return;
    }

    if (!isNaN(texto)) {
        const producto = await enviarRequest(`${API_URL}/productos/${texto}`);

        if (producto) {
            mostrarProductos([producto]);
        }

        return;
    }

    const productos = await enviarRequest(`${API_URL}/productos/buscar?nombre=${encodeURIComponent(texto)}`);

    if (productos) {
        mostrarProductos(productos);
    }
}

/* =========================
   USUARIOS
========================= */

async function cargarUsuarios() {
    const usuarios = await enviarRequest(`${API_URL}/usuarios`);

    if (!usuarios) {
        return;
    }

    mostrarUsuarios(usuarios);
    cargarUsuariosEnSelects(usuarios);
}

function mostrarUsuarios(usuarios) {
    const lista = document.getElementById("listaUsuarios");
    const listaFavoritos = document.getElementById("listaFavoritos");

    lista.innerHTML = "";
    listaFavoritos.innerHTML = "";

    usuarios.forEach(function (usuario) {
        let favoritosHtml = "<p>Sin favoritos.</p>";

        if (usuario.productosFavoritos && usuario.productosFavoritos.length > 0) {
            favoritosHtml = "<ul>";

            usuario.productosFavoritos.forEach(function (producto) {
                favoritosHtml += `
                    <li>
                        ${producto.nombre}
                        <button class="btn-eliminar" onclick="quitarFavorito(${usuario.id}, ${producto.id})">
                            Quitar
                        </button>
                    </li>
                `;
            });

            favoritosHtml += "</ul>";
        }

        lista.innerHTML += `
            <div class="card-admin">
                <h3>${usuario.nombre}</h3>
                <p>Email: ${usuario.email}</p>
                <p>ID: ${usuario.id}</p>
                <p>Favoritos: ${obtenerTextoFavoritos(usuario)}</p>

                <div class="acciones-admin">
                    <button class="btn-editar" onclick="editarUsuario(${usuario.id})">
                        Editar
                    </button>
                    <button class="btn-eliminar" onclick="eliminarUsuario(${usuario.id})">
                        Eliminar
                    </button>
                </div>
            </div>
        `;

        listaFavoritos.innerHTML += `
            <div class="card-admin">
                <h3>${usuario.nombre}</h3>
                <p>Email: ${usuario.email}</p>
                <p>ID Usuario: ${usuario.id}</p>
                <h4>Productos favoritos</h4>
                ${favoritosHtml}
            </div>
        `;
    });

    if (usuarios.length === 0) {
        lista.innerHTML = "<p>No hay usuarios cargados.</p>";
        listaFavoritos.innerHTML = "<p>No hay usuarios cargados.</p>";
    }
}

function cargarUsuariosEnSelects(usuarios) {
    const selectFavoritoUsuario = document.getElementById("favoritoUsuario");
    const selectPedidoUsuario = document.getElementById("pedidoUsuario");
    const selectHistorialUsuario = document.getElementById("historialUsuario");

    selectFavoritoUsuario.innerHTML = "";
    selectPedidoUsuario.innerHTML = "";
    selectHistorialUsuario.innerHTML = "";

    usuarios.forEach(function (usuario) {
        selectFavoritoUsuario.innerHTML += `
            <option value="${usuario.id}">
                ${usuario.nombre} - ${usuario.email}
            </option>
        `;

        selectPedidoUsuario.innerHTML += `
            <option value="${usuario.id}">
                ${usuario.nombre} - ${usuario.email}
            </option>
        `;

        selectHistorialUsuario.innerHTML += `
            <option value="${usuario.id}">
                ${usuario.nombre} - ${usuario.email}
            </option>
        `;
    });
}

function obtenerTextoFavoritos(usuario) {
    if (!usuario.productosFavoritos || usuario.productosFavoritos.length === 0) {
        return "Sin favoritos";
    }

    return usuario.productosFavoritos
        .map(function (producto) {
            return producto.nombre;
        })
        .join(", ");
}

async function crearUsuario() {
    const nombre = document.getElementById("usuarioNombre").value;
    const email = document.getElementById("usuarioEmail").value;

    await enviarRequest(`${API_URL}/usuarios`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            nombre: nombre,
            email: email
        })
    });

    document.getElementById("usuarioNombre").value = "";
    document.getElementById("usuarioEmail").value = "";

    await cargarUsuarios();
}

async function editarUsuario(id) {
    const usuario = await enviarRequest(`${API_URL}/usuarios/${id}`);

    if (!usuario) {
        return;
    }

    const nombre = prompt("Nombre:", usuario.nombre);

    if (!nombre) {
        return;
    }

    const email = prompt("Email:", usuario.email);

    if (!email) {
        return;
    }

    await enviarRequest(`${API_URL}/usuarios/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            nombre: nombre,
            email: email
        })
    });

    await cargarUsuarios();
}

async function eliminarUsuario(id) {
    const confirma = confirm(
        "¿Seguro que querés eliminar este usuario?\n\n" +
        "Advertencia: si el usuario tiene pedidos asociados, puede no eliminarse.\n" +
        "Esto evita perder información histórica."
    );

    if (!confirma) {
        return;
    }

    await enviarRequest(`${API_URL}/usuarios/${id}`, {
        method: "DELETE"
    });

    await cargarUsuarios();
}

/* =========================
   FAVORITOS
========================= */

async function agregarFavorito() {
    const usuarioId = Number(document.getElementById("favoritoUsuario").value);
    const productoId = Number(document.getElementById("favoritoProducto").value);

    await enviarRequest(`${API_URL}/usuarios/${usuarioId}/favoritos/${productoId}`, {
        method: "POST"
    });

    await cargarUsuarios();
}

async function quitarFavorito(usuarioId, productoId) {
    await enviarRequest(`${API_URL}/usuarios/${usuarioId}/favoritos/${productoId}`, {
        method: "DELETE"
    });

    await cargarUsuarios();
}

/* =========================
   CREAR PEDIDO
========================= */

async function agregarLineaTemporal() {
    const productoId = Number(document.getElementById("pedidoProducto").value);
    const cantidad = Number(document.getElementById("pedidoCantidad").value);

    if (!productoId || !cantidad || cantidad <= 0) {
        mostrarRespuesta({
            error: "Debe seleccionar un producto e ingresar una cantidad mayor a cero."
        });
        return;
    }

    const producto = await enviarRequest(`${API_URL}/productos/${productoId}`);

    if (!producto) {
        return;
    }

    if (cantidad > producto.stock) {
        mostrarRespuesta({
            error: "No hay stock suficiente.",
            producto: producto.nombre,
            stockDisponible: producto.stock,
            cantidadSolicitada: cantidad
        });
        return;
    }

    const lineaExistente = lineasPedidoTemporal.find(function (linea) {
        return linea.productoId === productoId;
    });

    if (lineaExistente) {
        const nuevaCantidad = lineaExistente.cantidad + cantidad;

        if (nuevaCantidad > producto.stock) {
            mostrarRespuesta({
                error: "No hay stock suficiente para acumular esa cantidad.",
                producto: producto.nombre,
                stockDisponible: producto.stock,
                cantidadSolicitada: nuevaCantidad
            });
            return;
        }

        lineaExistente.cantidad = nuevaCantidad;
    } else {
        lineasPedidoTemporal.push({
            productoId: producto.id,
            nombreProducto: producto.nombre,
            precio: producto.precio,
            cantidad: cantidad
        });
    }

    document.getElementById("pedidoCantidad").value = "";
    renderizarLineasPedidoTemporal();
}

function renderizarLineasPedidoTemporal() {
    const contenedor = document.getElementById("lineasPedidoTemporal");
    contenedor.innerHTML = "";

    if (lineasPedidoTemporal.length === 0) {
        contenedor.innerHTML = "<p>No hay líneas agregadas.</p>";
        return;
    }

    let total = 0;

    lineasPedidoTemporal.forEach(function (linea, index) {
        const subtotal = linea.precio * linea.cantidad;
        total += subtotal;

        contenedor.innerHTML += `
            <div class="linea-temporal">
                <p>
                    Producto: ${linea.nombreProducto} |
                    Cantidad: ${linea.cantidad} |
                    Precio: $${linea.precio} |
                    Subtotal: $${subtotal}
                </p>
                <button class="btn-eliminar" onclick="quitarLineaTemporal(${index})">
                    Quitar línea
                </button>
            </div>
        `;
    });

    contenedor.innerHTML += `
        <p><strong>Total estimado: $${total}</strong></p>
    `;
}

function quitarLineaTemporal(index) {
    lineasPedidoTemporal.splice(index, 1);
    renderizarLineasPedidoTemporal();
}

function limpiarPedidoTemporal() {
    lineasPedidoTemporal = [];
    renderizarLineasPedidoTemporal();
}

async function crearPedido() {
    const usuarioId = Number(document.getElementById("pedidoUsuario").value);

    if (!usuarioId) {
        mostrarRespuesta({
            error: "Debe seleccionar un usuario."
        });
        return;
    }

    if (lineasPedidoTemporal.length === 0) {
        mostrarRespuesta({
            error: "Debe agregar al menos una línea al pedido."
        });
        return;
    }

    const request = {
        usuarioId: usuarioId,
        lineas: lineasPedidoTemporal.map(function (linea) {
            return {
                productoId: linea.productoId,
                cantidad: linea.cantidad
            };
        })
    };

    const pedido = await enviarRequest(`${API_URL}/pedidos`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(request)
    });

    if (pedido) {
        limpiarPedidoTemporal();
        await cargarPedidos();
    }
}

/* =========================
   PEDIDOS
========================= */

async function cargarPedidos() {
    const pedidos = await enviarRequest(`${API_URL}/pedidos`);

    if (!pedidos) {
        return;
    }

    mostrarPedidosEnContenedor(pedidos, "listaPedidos");

    if (pedidos.length === 0) {
        document.getElementById("listaPedidos").innerHTML = "<p>No hay pedidos cargados.</p>";
    }
}

function mostrarPedidosEnContenedor(pedidos, contenedorId) {
    const contenedor = document.getElementById(contenedorId);
    contenedor.innerHTML = "";

    pedidos.forEach(function (pedido) {
        let lineasHtml = "";

        pedido.lineas.forEach(function (linea) {
            lineasHtml += `
                <li>
                    ${linea.nombreProducto} -
                    Cantidad: ${linea.cantidad} -
                    Precio unitario: $${linea.precioUnitario} -
                    Subtotal: $${linea.subtotal}
                </li>
            `;
        });

        contenedor.innerHTML += `
            <div class="card-admin">
                <h3>Pedido ID: ${pedido.id}</h3>
                <p>Usuario: ${pedido.usuario ? pedido.usuario.nombre : "Sin usuario"}</p>
                <p>Estado: ${pedido.estado}</p>
                <p>Fecha: ${pedido.fecha}</p>
                <ul>${lineasHtml}</ul>
                <p><strong>Total: $${pedido.total}</strong></p>

                <div class="acciones-admin">
                    <button class="btn-estado" onclick="actualizarEstadoPedido(${pedido.id}, 'confirmar')">
                        Confirmar
                    </button>
                    <button class="btn-estado" onclick="actualizarEstadoPedido(${pedido.id}, 'cancelar')">
                        Cancelar
                    </button>
                    <button class="btn-estado" onclick="actualizarEstadoPedido(${pedido.id}, 'enviar')">
                        Enviar
                    </button>
                    <button class="btn-estado" onclick="actualizarEstadoPedido(${pedido.id}, 'entregar')">
                        Entregar
                    </button>
                    <button class="btn-eliminar" onclick="eliminarPedido(${pedido.id})">
                        Eliminar
                    </button>
                </div>
            </div>
        `;
    });
}

async function actualizarEstadoPedido(id, accion) {
    await enviarRequest(`${API_URL}/pedidos/${id}/${accion}`, {
        method: "PATCH"
    });

    await cargarPedidos();
    await cargarProductos();
    await cargarStockBajo();
}

async function eliminarPedido(id) {
    const confirma = confirm(
        "¿Seguro que querés eliminar este pedido?\n\n" +
        "Advertencia: al eliminarlo se borra el registro del pedido y sus líneas."
    );

    if (!confirma) {
        return;
    }

    await enviarRequest(`${API_URL}/pedidos/${id}`, {
        method: "DELETE"
    });

    await cargarPedidos();
}

/* =========================
   HISTORIAL POR USUARIO
========================= */

async function cargarHistorialUsuario() {
    const usuarioId = document.getElementById("historialUsuario").value;

    if (!usuarioId) {
        mostrarRespuesta({
            mensaje: "No hay usuario seleccionado."
        });
        return;
    }

    const pedidos = await enviarRequest(`${API_URL}/pedidos/usuario/${usuarioId}`);

    if (!pedidos) {
        return;
    }

    mostrarPedidosEnContenedor(pedidos, "listaHistorial");

    if (pedidos.length === 0) {
        document.getElementById("listaHistorial").innerHTML = "<p>Este usuario no tiene pedidos.</p>";
    }
}

/* =========================
   STOCK BAJO
========================= */

async function cargarStockBajo() {
    try {
        const response = await fetch(`${API_URL}/productos`);
        const productos = await response.json();

        const productosStockBajo = productos.filter(function (producto) {
            return producto.stock <= 5;
        });

        const lista = document.getElementById("listaStockBajo");
        lista.innerHTML = "";

        productosStockBajo.forEach(function (producto) {
            lista.innerHTML += `
                <div class="card-admin">
                    <h3>${producto.nombre}</h3>
                    <p>Stock actual: <span class="stock-bajo">${producto.stock}</span></p>
                    <p>Precio: $${producto.precio}</p>
                    <p>Categoría: ${producto.categoria ? producto.categoria.nombre : "Sin categoría"}</p>
                    <p>ID: ${producto.id}</p>
                </div>
            `;
        });

        if (productosStockBajo.length === 0) {
            lista.innerHTML = "<p>No hay productos con stock bajo.</p>";
        }

    } catch (error) {
        mostrarRespuesta({
            error: "No se pudo cargar el stock bajo.",
            detalle: error.message
        });
    }
}
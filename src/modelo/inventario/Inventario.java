package modelo.inventario;

import excepciones.DatoInvalidoException;
import excepciones.ProductoNoEncontradoException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.productos.Medicamento;
import modelo.productos.Producto;
import modelo.productos.TipoProducto;

/**
 * Catálogo de productos activos EN MEMORIA.
 *
 * Agregación: Inventario es el contenedor de los Producto guardados en el mapa;
 * recibe productos creados fuera de él y quitarlos no destruye esos objetos.
 */
public class Inventario {
    // Encapsulamiento: mantiene privado el catálogo y lo modifica mediante operaciones que conservan sus reglas.

    // Agregación: el mapa contiene referencias a productos independientes del inventario.
    // LinkedHashMap: búsqueda rápida por código y conserva el orden de carga
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    /** Reemplaza el contenido completo (al iniciar o recargar desde la BD). */
    public void cargar(Collection<Producto> lista) {
        productos.clear();
        for (Producto p : lista) {
            productos.put(p.getCodigo(), p);
        }
    }

    // Agrega un producto válido cuyo código no esté registrado.
    public void agregar(Producto producto) {
        if (producto == null) {
            throw new DatoInvalidoException("El producto no puede ser nulo.");
        }
        if (productos.containsKey(producto.getCodigo())) {
            throw new DatoInvalidoException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        productos.put(producto.getCodigo(), producto);
    }

    // Elimina el producto por código o informa si no existe.
    public void quitar(String codigo) {
        if (productos.remove(normalizar(codigo)) == null) {
            throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
        }
    }

    // Indica si existe un producto con ese código.
    public boolean existe(String codigo) {
        return codigo != null && productos.containsKey(normalizar(codigo));
    }

    // Busca un producto por código y valida que exista.
    public Producto buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new DatoInvalidoException("Escribe un código de producto.");
        }
        Producto p = productos.get(normalizar(codigo));
        if (p == null) {
            throw new ProductoNoEncontradoException("No existe el producto con código " + codigo.trim() + ".");
        }
        return p;
    }

    // Devuelve una lista con los productos del inventario.
    public List<Producto> listar() {
        return new ArrayList<>(productos.values());
    }

    /**
     * Filtra por texto (en código o nombre) y por categoría.
     * Si el texto está vacío o la categoría es null, no se filtra por ese criterio.
     */
    public List<Producto> buscar(String texto, TipoProducto categoria) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos.values()) {
            boolean coincideTexto = t.isEmpty()
                    || p.getNombre().toLowerCase().contains(t)
                    || p.getCodigo().toLowerCase().contains(t);
            boolean coincideCategoria = categoria == null || p.getTipo() == categoria;
            if (coincideTexto && coincideCategoria) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /** Medicamentos caducados o que caducan dentro de los próximos "dias". */
    public List<Producto> caducadosOProximos(int dias) {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos.values()) {
            if (p instanceof Medicamento) {
                Medicamento m = (Medicamento) p;
                if (m.estaCaducado() || m.proximoACaducar(dias)) {
                    resultado.add(p);
                }
            }
        }
        return resultado;
    }

    // Devuelve el número de productos registrados.
    public int getTotalProductos() {
        return productos.size();
    }

    // Elimina espacios exteriores y convierte el código a mayúsculas.
    private String normalizar(String codigo) {
        return codigo.trim().toUpperCase();
    }
}

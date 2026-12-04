# Farmacia Salud ∫ — Punto de Venta (POS)

Proyecto integrador de **Programación Orientada a Objetos 2026**.
Sistema de punto de venta de escritorio para una farmacia, hecho en **Java + JavaFX** con base de datos **SQLite**.

## Descripción del sistema

| Módulo | Qué hace |
|---|---|
| **Ventas** | Catálogo con búsqueda y filtro por categoría, ticket con IVA calculado por producto, venta por pieza o empaque, receta obligatoria para controlados, cobro en efectivo (con cambio) o tarjeta. |
| **Comprobante** | Ticket con folio secuencial, detalle, impuestos, forma de pago y datos de receta. |
| **Inventario** | Alta, edición y baja lógica de productos; reposición de stock; aviso de poco stock, caducados y próximos a caducar. |
| **Corte de caja** | Ventas por día o por folio, totales en efectivo y con tarjeta, corte de jornada con diferencia contra el efectivo contado. |
| **Movimientos** | Historial de entradas, salidas y ajustes de inventario, con filtros. |

### Conceptos de POO aplicados

| Requisito | Dónde está |
|---|---|
| Encapsulamiento y setters defensivos | `modelo.productos.Producto`, `Medicamento`, `RecetaMedica`, `PagoTarjeta`… |
| Uso justificado de `static` | `modelo.ventas.GeneradorFolios` (folios), `Producto.contadorInstancias`, `config.ConfiguracionFarmacia` |
| Herencia con clase abstracta | `Producto` → `Medicamento` → `MedicamentoVentaLibre` / `MedicamentoControlado`; `Producto` → `MaterialCuracion`; `MetodoPago` → `PagoEfectivo` / `PagoTarjeta` |
| Agregación / composición | `Inventario` ◇ `Producto`, `Venta` ◆ `DetalleVenta` |
| Interfaces y polimorfismo | `CalculadoraImpuesto`, `FormateadorTicket`, `Repositorio*`, `ObservadorModelo` |
| Excepciones personalizadas | Paquete `excepciones` (todas heredan de `FarmaciaException` → `RuntimeException`) |
| MVC: Observer, Strategy, Composite | `FarmaciaModelo` (sujeto) ↔ `VentanaPrincipalController` (observador y estrategia) ↔ FXML (composite) |

## Prerrequisitos de software

- **JDK 25** o superior (el SDK de JavaFX 27 que usa el proyecto está compilado para Java 25).
- **JavaFX SDK 27.0.1.1** para Windows x64 ([gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/)).
- **Visual Studio Code** con el *Extension Pack for Java*.
- **Git**.
- El driver `sqlite-jdbc-3.41.2.2.jar` ya viene en `lib/`. No hay que instalar ningún servidor de base de datos.

## Cómo clonar, compilar y ejecutar

1. **Clonar el repositorio**
   ```bash
   git clone https://github.com/Julian-tecno/Farmacia-Salud-integral-.git
   cd Farmacia-Salud-integral-
   ```
2. **Instalar JavaFX:** descarga el SDK para Windows x64 y coloca la carpeta `javafx-sdk-27.0.1.1` directamente en `C:\`. Debe quedar esta ruta:
   ```
   C:\javafx-sdk-27.0.1.1\lib\javafx.controls.jar
   ```
   Esta es la ubicación que usan `.vscode/settings.json` y `.vscode/launch.json`; cada integrante debe instalar el SDK en esa ruta en su equipo. JavaFX no se incluye en el proyecto comprimido.
3. **Abrir la carpeta** `FarmaciaPOO` en VS Code y esperar a que cargue el proyecto Java.
4. **Ejecutar la aplicación:** en *Run and Debug* elige **"App (Farmacia)"** y presiona.
   - Usuario: `admin` • Contraseña: `1234`
   - La primera vez se crea `farmacia.db` con 10 productos de ejemplo.
5. **Ejecutar las pruebas del backend:** elige **"Pruebas del backend"** y presiona. Al final debe decir
   `RESULTADO: 68 pruebas pasaron, 0 fallaron`.

### Compilar desde la terminal (opcional, PowerShell)

```powershell
$FX = "C:\javafx-sdk-27.0.1.1\lib"
$fuentes = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d bin --module-path $FX --add-modules javafx.controls,javafx.fxml -cp "lib/sqlite-jdbc-3.41.2.2.jar" $fuentes
Copy-Item -Recurse -Force src/vista bin/ ; Copy-Item -Force src/persistencia/*.sql bin/persistencia/
java --module-path $FX --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics,ALL-UNNAMED -cp "bin;lib/sqlite-jdbc-3.41.2.2.jar" app.App
```

## Estructura

```
src/
├── app/            App.java (punto de entrada, arma todo el sistema)
├── config/         Constantes globales
├── controlador/    Controladores JavaFX (uno por pantalla)
├── excepciones/    Excepciones de negocio
├── modelo/         FarmaciaModelo + Observer
│   ├── impuesto/   CalculadoraImpuesto, IVA, tasa cero
│   ├── inventario/ Inventario, movimientos
│   ├── pagos/      MetodoPago, efectivo, tarjeta
│   ├── productos/  Jerarquía de productos
│   └── ventas/     Venta, detalle, receta, folios, ticket, corte
├── persistencia/   ConexionBD, repositorios SQLite, schema.sql, datos_iniciales.sql
├── pruebas/        PruebaBackend (pruebas automáticas)
├── util/           Dinero (formato y redondeo)
└── vista/          Archivos FXML, CSS e imágenes
```

## Autores

| Nombre | Usuario GitHub |
|---|---|
| Blanca Del Angel Ceballos Medina | `lucasobelia655-cloud` |
| Jimmy Alexander Febles Ciau_ | `feblesalexander06-alt` |
| Angel Julian Tec Medina | `Julian-tecno` |
| Eduardo Alejandro Huerta Gomez | `eduardoahg21` |

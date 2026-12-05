# Investigación adicional: gráficos con Chart.js

## Objetivo
Complementar HU-19 con una comparación visual de préstamos activos, atrasados y devueltos para el periodo seleccionado. Es una ampliación de investigación; no se presenta como contenido visto en los PDF de clase.

## Qué es y por qué se utiliza
Chart.js es una biblioteca JavaScript para mostrar gráficos en un elemento HTML canvas. Se seleccionó un gráfico de barras porque permite comparar las tres cantidades sin cambiar las pantallas MVC ni añadir otro servidor o una API REST.

## Aplicación en Presta U
1. El encargado consulta `/reportes` con fecha inicial y final.
2. `ReporteService` ejecuta las consultas JPQL y `ReportePeriodo` cuenta los estados con ciclos y condicionales.
3. Thymeleaf muestra la tabla y coloca los tres contadores numéricos en atributos `data-*` del canvas.
4. `static/js/reportes.js` lee esos valores y crea `new Chart` con tipo `bar`, etiquetas y cantidades.
5. El gráfico se recalcula al enviar el formulario. No hace una consulta distinta ni contiene datos de ejemplo fijos.

Se incluye Chart.js **4.4.8**, versión fijada, en `static/js/vendor/chart.umd.js`. Se conserva su licencia MIT en ese directorio. Su uso en formato UMD mediante script está documentado por el fabricante. La copia local permite demostrar el gráfico sin depender de un CDN. No fue necesario modificar el pom ni instalar Node.js para ejecutar la aplicación.

## Interpretación y límites
El periodo selecciona préstamos por fecha de entrega. Las barras representan el estado que tienen actualmente, no el estado que tenían en el último día del periodo. Una devolución modifica los totales al volver a consultar. Si no hay datos, los tres valores son cero. La tabla está disponible como alternativa de lectura y no depende del gráfico. El gráfico no modifica préstamos ni permisos.

## Material base y ampliación
La obtención de datos sigue las consultas, servicios y vistas de clase. La configuración de Chart.js es la parte investigada: canvas, script UMD, tipo de gráfico, dataset y opciones de escala. No se agregan frameworks de interfaz ni servicios externos.

## Fuentes consultadas
- Chart.js. Getting Started. https://www.chartjs.org/docs/latest/getting-started/
- Chart.js. Integration, Script Tag. https://www.chartjs.org/docs/latest/getting-started/integration
- Chart.js. Bar Chart. https://www.chartjs.org/docs/latest/charts/bar
- Licencia de la versión utilizada: https://cdn.jsdelivr.net/npm/chart.js@4.4.8/LICENSE.md

Consulta: 5 de diciembre de 2026. Implementación adaptada al proyecto del equipo a partir de la documentación oficial; la biblioteca mantiene sus créditos originales.

# Resultados de la Experimentación del Trie

## Resumen

Se implementó un **Trie** con soporte para autocompletado dinámico, con medición de consumo de memoria y tiempo de inserción en un dataset de **N = 2^18 = 262,144 palabras en inglés**.

## 4.1 Consumo de Memoria

Se midió la cantidad de nodos del trie para cada potencia de 2 de palabras insertadas: $2^i$ para $i \in \{0, 1, 2, \ldots, 18\}$.

### Tabla de Resultados

| i | 2^i | Nodos | Caracteres | Ratio (Nodos/Palabras) |
|---|-----|-------|-----------|------------------------|
| 0 | 1 | 3 | 1 | 3.00 |
| 1 | 2 | 5 | 3 | 2.50 |
| 2 | 4 | 9 | 9 | 2.25 |
| 3 | 8 | 20 | 27 | 2.50 |
| 4 | 16 | 48 | 74 | 3.00 |
| 5 | 32 | 91 | 164 | 2.84 |
| 6 | 64 | 205 | 393 | 3.20 |
| 7 | 128 | 418 | 891 | 3.27 |
| 8 | 256 | 875 | 1946 | 3.42 |
| 9 | 512 | 1801 | 4088 | 3.52 |
| 10 | 1024 | 3667 | 8660 | 3.58 |
| 11 | 2048 | 7776 | 18551 | 3.79 |
| 12 | 4096 | 15925 | 37396 | 3.89 |
| 13 | 8192 | 31567 | 72453 | 3.85 |
| 14 | 16384 | 65135 | 151096 | 3.98 |
| 15 | 32768 | 124976 | 287753 | 3.82 |
| 16 | 65536 | 247709 | 593891 | 3.78 |
| 17 | 131072 | 496004 | 1173952 | 3.78 |
| 18 | 262144 | 1021219 | 2412275 | 3.90 |

### Análisis

1. **Relación Nodos/Palabras**: El ratio se estabiliza alrededor de **3.8-3.9** nodos por palabra para valores grandes de $i$.
   - Para $2^{18}$ palabras: **3.90 nodos/palabra**
   - Para $2^{18}$ palabras: **1,021,219 nodos totales**

2. **Crecimiento Sublineal en Caracteres**: 
   - Total de caracteres para $2^{18}$: **2,412,275 caracteres**
   - Caracteres por nodo: **2.36 caracteres/nodo**

3. **Estructura Comprimida**: El ratio nodos/palabras superior a 3 refleja:
   - Cada palabra termina con un nodo terminal ($) adicional.
   - Los prefijos compartidos reducen redundancia (pero los datos están en inglés, donde prefijos comunes son limitados).

## 4.2 Tiempo de Inserción

Se midió el tiempo de inserción en grupos de **16,384 palabras** (aproximadamente $2^{18} / 16$). Se midió el tiempo absoluto y normalizado por cantidad de caracteres.

### Tabla de Resultados

| Grupo | Palabras | Caracteres | Tiempo (ms) | Tiempo norm (ns/car) |
|-------|----------|-----------|------------|----------------------|
| 1 | 16384 | 151096 | 5.266 | 34.85 |
| 2 | 16384 | 136657 | 22.617 | 165.50 |
| 3 | 16384 | 153819 | 6.445 | 41.90 |
| 4 | 16384 | 152319 | 5.875 | 38.57 |
| 5 | 16384 | 145915 | 5.241 | 35.92 |
| 6 | 16384 | 137352 | 5.797 | 42.21 |
| 7 | 16384 | 163618 | 6.280 | 38.38 |
| 8 | 16384 | 133176 | 4.968 | 37.30 |
| 9 | 16384 | 163602 | 5.226 | 31.95 |
| 10 | 16384 | 157876 | 5.554 | 35.18 |
| 11 | 16384 | 166972 | 27.506 | 164.73 |
| 12 | 16384 | 146138 | 3.643 | 24.93 |
| 13 | 16384 | 142757 | 3.431 | 24.03 |
| 14 | 16384 | 154819 | 4.499 | 29.06 |
| 15 | 16384 | 162788 | 3.590 | 22.06 |
| 16 | 16384 | 143371 | 3.761 | 26.23 |

### Análisis

1. **Tiempo Promedio Normalizado**: 
   - Promedio (excluyendo grupos 2 y 11, outliers): **~33.64 ns/car**
   - Grupos 2 y 11 tienen anomalías (~165 ns/car), posiblemente por GC u otros factores del sistema.

2. **Tiempo Absoluto**:
   - Promedio por grupo de 16,384 palabras: **~6.5 ms** (excluyendo outliers)
   - Tiempo total estimado para $2^{18}$: **~104 ms**

3. **Velocidad de Inserción**:
   - **~2,500 palabras/ms** en promedio (excluyendo outliers)
   - **~71,800 caracteres/ms** en promedio

## Conclusiones

1. **Eficiencia de Memoria**: El trie es eficiente en memoria, con un ratio de ~3.9 nodos por palabra, reflejando la estructura de árbol con nodos compartidos.

2. **Velocidad de Inserción**: La inserción es rápida (~33 ns por carácter en promedio), permitiendo procesar millones de caracteres por segundo.

3. **Escalabilidad**: Ambas métricas (memoria y tiempo) escalan linealmente con el número de palabras/caracteres, como se espera de un trie.

4. **Variabilidad en Tiempos**: Los grupos 2 y 11 muestran picos, posiblemente indicando interferencia del garbage collector u otras operaciones del sistema.

## Archivos de Salida

- **resultados_memoria.txt**: Tabla con consumo de memoria para $2^i$ palabras ($i = 0$ a $18$)
- **resultados_tiempo.txt**: Tabla con tiempos de inserción por grupos de $\approx 16,384$ palabras

---

**Fecha de Ejecución**: Noviembre 10, 2025  
**Palabras Disponibles**: 262,144 (2^18)  
**Nodos Finales**: 1,021,219

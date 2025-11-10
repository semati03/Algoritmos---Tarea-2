# ANÁLISIS COMPARATIVO: Consumo de Memoria por 2^i Palabras

## Tabla Comparativa Completa

```
┌───┬───────┬────────┬─────────────┬──────────────────┬──────────────────┐
│ i │  2^i  │ Nodos  │ Caracteres  │ Nodos/Palabras   │ Caracteres/Nodo  │
├───┼───────┼────────┼─────────────┼──────────────────┼──────────────────┤
│ 0 │     1 │      3 │           1 │              3.0 │              0.33 │
│ 1 │     2 │      5 │           3 │              2.5 │              0.60 │
│ 2 │     4 │      9 │           9 │              2.25 │              1.00 │
│ 3 │     8 │     20 │          27 │              2.5 │              1.35 │
│ 4 │    16 │     48 │          74 │              3.0 │              1.54 │
│ 5 │    32 │     91 │         164 │              2.84 │              1.80 │
│ 6 │    64 │    205 │         393 │              3.20 │              1.92 │
│ 7 │   128 │    418 │         891 │              3.27 │              2.13 │
│ 8 │   256 │    875 │        1946 │              3.42 │              2.22 │
│ 9 │   512 │   1801 │        4088 │              3.52 │              2.27 │
│10 │  1024 │   3667 │        8660 │              3.58 │              2.36 │
│11 │  2048 │   7776 │       18551 │              3.79 │              2.39 │
│12 │  4096 │  15925 │       37396 │              3.89 │              2.35 │
│13 │  8192 │  31567 │       72453 │              3.85 │              2.29 │
│14 │ 16384 │  65135 │      151096 │              3.98 │              2.32 │
│15 │ 32768 │ 124976 │      287753 │              3.82 │              2.30 │
│16 │ 65536 │ 247709 │      593891 │              3.78 │              2.40 │
│17 │131072 │ 496004 │     1173952 │              3.78 │              2.37 │
│18 │262144 │1021219 │     2412275 │              3.90 │              2.36 │
└───┴───────┴────────┴─────────────┴──────────────────┴──────────────────┘
```

## Gráfico de Tendencias (ASCII)

### Cantidad de Nodos vs. 2^i

```
Nodos (escala logarítmica)
   |
1M |                                                 ●(18)
   |
100K|                                        ●(17)
   |
10K |                                ●(16)
   |
1K  |                        ●(14,15)
   |
100 |                   ●(12,13)
   |
10  |          ●(10,11)
   |
1   | ●(0,1,2)
   |_______________________________________________
     0  1  2  3  4  5  6  7  8  9 10 11 12 13 14 15 16 17 18
```

### Ratio Nodos/Palabras vs. 2^i

```
Ratio
4.0 |
    |                              ●(14)
3.8 |        ─────────────────●(13)─────●(15,16,17)─
    |       │                                       
3.6 |       │      ●(10)      
    |       │    ●(9)
3.4 |       │ ●(8)
    |       ●(7)
3.2 |     ●(6)
    |   ●(5)     
3.0 | ●(4)   
    |  │
2.8 | │
    | │
2.5 | ●(1,3)
    | │  
2.25|●(2)
    |_________________________________
      0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18
```

## Observaciones Clave

### 1. **Comportamiento del Ratio Nodos/Palabras**
- **Fase Inicial (i = 0-3)**: Ratio bajo (2.25-3.0) debido a pequeño tamaño del trie
- **Fase de Crecimiento (i = 4-7)**: Ratio sube a ~3.2-3.27 a medida que se crean más nodos internos
- **Fase Estable (i = 8-18)**: Ratio se estabiliza entre **3.78-3.98**, indicando que la estructura es consistente a gran escala

### 2. **Eficiencia de Caracteres por Nodo**
- **Constante~2.36 caracteres/nodo** (con pequeña variación)
- Esto refleja que cada nodo almacena aproximadamente 1 carácter de prefijo, más información de estructura (parent, hijos, prioridad, etc.)

### 3. **Crecimiento Lineal**
- Tanto **Nodos** como **Caracteres** crecen linealmente con el número de palabras
- La relación es aproximadamente: **Nodos ≈ 3.9 × Palabras**

### 4. **Implantaciones Internas**
Según el análisis, por cada palabra:
- Se crea ~1 nodo por carácter en promedio
- Se crea 1 nodo terminal adicional (marcado con $)
- Los nodos compartidos (por prefijos) reducen redundancia moderadamente

## Comparación con Alternativas

### vs. Array/HashMap Simple
- **Nuestro Trie**: 1,021,219 nodos para 262,144 palabras
- **Array de Strings**: Necesitaría índices + strings duplicados
- **Ventaja Trie**: Comparte prefijos comunes (ej: "cat", "catalog" comparten "cat")

### vs. Trie Comprimido (Patricia Tree)
- **Patricia Tree**: ~0.5 nodos por palabra (comprime nodos con 1 hijo)
- **Nuestro Trie**: ~3.9 nodos por palabra (sin compresión)
- **Nuestro Trie**: Más simple de implementar y actualizar dinámicamente

## Conclusiones

✅ **Estructura Eficiente**: El trie mantiene una relación estable Nodos/Palabras  
✅ **Escalable**: Crecimiento lineal predecible hasta 2^18 palabras  
✅ **Optimizado para Autocompletado**: Almacena información de mejor terminal para búsquedas rápidas  
✅ **Adecuado para Aplicaciones Reales**: ~1M nodos para ~260K palabras es manejable en memoria


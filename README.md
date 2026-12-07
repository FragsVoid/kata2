# Kata 2 - InputStream y OutputStream

Ingeniería de Software 2 (ULPGC)

Vídeo: https://youtu.be/lqzfKmihGz4

## Objetivo

Leer un fichero TSV de empleados y escribir cuántos empleados hay en cada departamento. El
lector recibe un `InputStream` y el escritor un `OutputStream`, así que para cambiar de dónde
se lee o dónde se escribe solo hay que tocar el `Main`.

## Cómo ejecutarlo

Requisitos: JDK 25 (por `static void main()` y `Reader.readAllLines()`) y Maven. JUnit 5 solo
se usa en los tests.

Desde IntelliJ se ejecuta `Main` con `Shift+F10`, y los tests con clic derecho en
`src/test/java` → Run 'All Tests'.

Salida del `Main`:

```
Input: Resource. Output: console
Employees per department:
  Development: 1
  R&D: 7
  Sales: 3
  Software Development: 13
  Training: 1
Input: File. Output: memory
Summary in memory (110 bytes):
...
Input: File. Output: file
Summary written to summary.txt
Input: URL. Output: file
Summary written to url_summary.txt
```

## Clases

- `model/Employee` y `model/Gender`: los datos de cada fila que se usan.
- `io/EmployeeLoader`: interfaz `load(InputStream)`. `TsvEmployeeLoader` la implementa para TSV.
- `io/InvalidRowException`: se lanza cuando una fila no se puede leer, indicando la línea.
- `summary/DepartmentCounter`: cuenta empleados por departamento en un `TreeMap`, así el
  resultado sale ordenado aunque cambie el orden de las filas.
- `io/SummaryWriter`: escribe el resumen en cualquier `OutputStream`.
- `Main`: prueba varias combinaciones de entrada y salida (recurso, fichero y URL; consola,
  memoria y fichero).

El dataset es `src/main/resources/employees.tsv` (25 empleados).

## Repeticiones

Cada repetición está en su rama (`develop-rep1`, `develop-rep2`, `develop-rep3`), con merge a
`develop` y después a `master`.

1. Primera versión: fichero → consola y URL → fichero.
2. Rehecha desde cero. Añadí `InvalidRowException` y cambié las combinaciones a recurso →
   consola, fichero → memoria y fichero → fichero.
3. Añadí los tests y, en el vídeo, la lectura desde URL a `url_summary.txt` cambiando solo el
   `Main`.

## Comprobaciones

`SummaryTest` usa `ByteArrayInputStream` y `ByteArrayOutputStream`, sin ficheros:

- cuenta bien por departamento
- con solo la cabecera escribe `No employees found`
- una fila mal formada lanza `InvalidRowException` con su número de línea
- el resultado no cambia si se desordenan las filas

Además lo probé a mano: añadiendo al TSV una línea `Pepe	abc` sale
`Row 27 is malformed: 'Pepe	abc'`, y con una ruta que no existe sale `File not found`.

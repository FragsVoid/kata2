# Kata 2 · InputStream y OutputStream

Ingeniería de Software 2 · Escuela de Ingeniería Informática (ULPGC)

## Vídeo explicativo

**Vídeo:** [https://youtu.be/lqzfKmihGz4](https://youtu.be/lqzfKmihGz4)

## Objetivo

Leer un dataset de empleados en formato TSV, transformarlo en objetos de dominio y
generar un resumen con el **número de empleados por departamento**. La idea de la kata
es que la lógica no dependa de dónde vienen los datos ni de dónde se escribe el
resultado: el cargador recibe un `InputStream` y el escritor un `OutputStream`, así que
cambiar el origen o el destino solo implica tocar el `Main`.

## Requisitos

| Elemento | Versión |
|----------|---------|
| JDK | 25 |
| Herramienta de construcción | Maven (`pom.xml`) |
| IDE | IntelliJ IDEA |
| Dependencias | JUnit Jupiter 5.11.4 (solo para tests, `scope test`) |

Se usa JDK 25 porque el proyecto usa `static void main()` sin `String[] args` y el método
`Reader.readAllLines()`, que no existen en versiones anteriores.

## Cómo ejecutar

### Desde IntelliJ IDEA
1. Abrir la carpeta del proyecto (se detecta como proyecto Maven).
2. Comprobar que el SDK es JDK 25 (*File → Project Structure → Project*).
3. Ejecutar `Main` con `Shift+F10`.
4. Los tests se lanzan con clic derecho sobre `src/test/java` → *Run 'All Tests'*.

### Desde la terminal
```bash
mvn compile exec:java -Dexec.mainClass=software.ulpgc.Main
mvn test
```

### Salida esperada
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
Employees per department:
  Development: 1
  R&D: 7
  Sales: 3
  Software Development: 13
  Training: 1
Input: File. Output: file
Summary written to summary.txt
Input: URL. Output: file
Summary written to url_summary.txt
```

`summary.txt` y `url_summary.txt` contienen el mismo resumen. Están en el `.gitignore`
porque se generan al ejecutar.

## Dataset

`src/main/resources/employees.tsv`: 25 empleados separados por tabuladores. Columnas
usadas:

| Índice | Columna | Campo en `Employee` |
|--------|---------|---------------------|
| 0 | Employee Name | `name` |
| 1 | Age | `age` |
| 3 | Department | `department` |
| 5 | Gender | `gender` |
| 7 | Monthly Income | `monthlyIncome` |

El mismo fichero está publicado en GitHub, y es el que se lee en la combinación
*Input: URL*.

## Estructura del proyecto

```
kata2/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/software/ulpgc/
    │   │   ├── Main.java
    │   │   ├── model/
    │   │   │   ├── Employee.java
    │   │   │   └── Gender.java
    │   │   ├── io/
    │   │   │   ├── EmployeeLoader.java
    │   │   │   ├── TsvEmployeeLoader.java
    │   │   │   ├── SummaryWriter.java
    │   │   │   └── InvalidRowException.java
    │   │   └── summary/
    │   │       └── DepartmentCounter.java
    │   └── resources/
    │       └── employees.tsv
    └── test/java/software/ulpgc/
        └── SummaryTest.java
```

### Flujo

```
InputStream ──► TsvEmployeeLoader ──► List<Employee> ──► DepartmentCounter ──► Map<String, Long> ──► SummaryWriter ──► OutputStream
```

- **`Employee`** (`record`): name, age, department, gender y monthlyIncome.
- **`Gender`** (`enum`): Male, Female y Unknown. Si la celda está vacía se usa Unknown.
- **`EmployeeLoader`**: interfaz con `load(InputStream)`. Con ella se puede añadir otro
  formato (por ejemplo un `CsvEmployeeLoader`) sin tocar el resto.
- **`TsvEmployeeLoader`**: lee las líneas en UTF-8, se salta la cabecera y las líneas
  vacías, y convierte cada fila en un `Employee`.
- **`InvalidRowException`**: se lanza cuando una fila no se puede convertir, e indica el
  número de línea y su contenido.
- **`DepartmentCounter`**: agrupa con `groupingBy` en un `TreeMap`, así el resumen sale
  ordenado alfabéticamente y no depende del orden de las filas.
- **`SummaryWriter`**: escribe el resumen en cualquier `OutputStream` con un `PrintStream`
  en UTF-8. Si no hay empleados escribe `No employees found`.
- **`Main`**: solo elige qué `InputStream` y qué `OutputStream` usar y llama a
  `process(input, output)`.

### Combinaciones de entrada y salida

| Entrada (`InputStream`) | Salida (`OutputStream`) |
|-------------------------|-------------------------|
| Recurso del classpath (`getResourceAsStream`) | Consola (`System.out`) |
| Fichero (`FileInputStream`) | Memoria (`ByteArrayOutputStream`) |
| Fichero (`FileInputStream`) | Fichero (`FileOutputStream` → `summary.txt`) |
| URL (`URI.create(...).toURL().openStream()`) | Fichero (`FileOutputStream` → `url_summary.txt`) |
| Texto en memoria (`ByteArrayInputStream`) | Memoria (`ByteArrayOutputStream`), en los tests |

Todos los streams se abren con *try-with-resources*, así que se cierran aunque haya un
error.

## Control de errores

| Caso | Resultado |
|------|-----------|
| Fichero que no existe | `File not found: ...` |
| Recurso que no existe | `Resource not found: /employees.tsv` |
| Fila con columnas de menos o datos no válidos (por ejemplo `Pepe	abc`) | `Row 27 is malformed: 'Pepe	abc'` |
| Entrada vacía o solo con cabecera | `No employees found` |
| Sin conexión al leer la URL | `Error reading URL: ...` |

El programa no se para con una traza de excepción: cada bloque del `Main` captura su error
y muestra un mensaje.

## Tests

`SummaryTest` (JUnit 5) usa `ByteArrayInputStream` y `ByteArrayOutputStream`, así que no
depende de ficheros ni de la red:

| Test | Qué comprueba |
|------|---------------|
| `countsEmployeesPerDepartment` | El recuento por departamento es correcto |
| `emptyInputGivesNoEmployeesMessage` | Con solo la cabecera se escribe `No employees found` |
| `malformedRowThrowsClearError` | Una fila mal formada lanza `InvalidRowException` con el número de línea |
| `summaryDoesNotDependOnRowOrder` | Cambiar el orden de las filas da el mismo resumen |

Resultado: **4 tests pasados, 0 fallidos**.

## Flujo Git

| Rama | Uso |
|------|-----|
| `master` | Versión final |
| `develop` | Integración |
| `develop-rep1` | Repetición 1 |
| `develop-rep2` | Repetición 2 |
| `develop-rep3` | Repetición 3 |

En cada repetición: crear `develop-repN` desde `develop`, hacer commits pequeños, push,
merge de `develop-repN` en `develop` y de `develop` en `master`. Los merges se hicieron
con `--no-ff` para que cada repetición se vea en el historial (*Git → Log*, `Alt+9`).

## Repeticiones

| Rep | Rama | Duración aprox. | Qué se hizo |
|-----|------|-----------------|-------------|
| 1 | `develop-rep1` | ~65 min | Primera versión: entidad, loader TSV, contador y writer. Entrada fichero → consola y URL → fichero. Al final se movió `DepartmentCounter` del paquete `io` a `summary` |
| 2 | `develop-rep2` | ~20 min | Se reescribió el código desde cero. Se añadió `InvalidRowException` y se cambiaron las combinaciones: recurso → consola, fichero → memoria y fichero → fichero |
| 3 | `develop-rep3` | ~25 min | Se añadieron los tests con JUnit y, en el vídeo, la entrada desde URL con salida a `url_summary.txt`, cambiando solo el `Main` |

Las duraciones salen de las horas de los commits.

## Notas sobre el entorno

Al principio el proyecto estaba con JDK 21 y `readAllLines()` no compilaba. Se cambió el
SDK del proyecto y el `pom.xml` a JDK 25. Los tests tienen que estar en `src/test/java`,
porque JUnit tiene `scope test` y no se ve desde `src/main/java`.

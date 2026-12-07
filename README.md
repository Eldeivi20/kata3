# Kata 3 — Consumo de un servicio web y serialización JSON

Ingeniería de Software 2 · Escuela de Ingeniería Informática (ULPGC)

## Objetivo

Cliente Java que hace una petición `GET` con `java.net.http.HttpClient` al servicio [randomuser.me](https://randomuser.me). Convierte la respuesta JSON en objetos `User` con Gson, calcula un resumen (los nombres ordenados alfabéticamente y el total) y lo guarda con Gson en un fichero JSON en UTF-8.

El cliente controla el tiempo de espera y comprueba el código de estado antes de leer el cuerpo. Distingue tres tipos de error: error HTTP, fallo de conexión o tiempo agotado, y JSON inválido.

## Dependencias

- **JDK 27**.
- **Maven 3.9+** (o el Maven que trae IntelliJ IDEA).
- **Gson 2.15.0**, para leer y escribir JSON.
- **JUnit 5.13.4**, solo para los tests.
- Los tests usan el servidor HTTP que trae el propio JDK (`com.sun.net.httpserver`), así que no necesitan internet.

## Compilar y ejecutar

```bash
mvn clean test                       # compila y pasa los tests
mvn compile exec:java                # consulta https://randomuser.me/api?results=20 y escribe users.json
mvn compile exec:java "-Dexec.args=<url> <fichero-salida>"
```

Los dos argumentos son opcionales:
1. URL del servicio. Por defecto, `https://randomuser.me/api?results=20`.
2. Fichero de salida. Por defecto, `users.json`, que git ignora.

En IntelliJ IDEA basta con ejecutar `Main`. Los argumentos se ponen en *Run configuration → Program arguments*.

## Estructura

```
src/main/java/software/ulpgc/katas/
├── Main.java                         configura URL y fichero de salida y conecta las piezas
├── domain/
│   ├── UserSummarizer.java           transformación: List<User> → UserSummary
│   └── model/
│       ├── User.java                 entidad del dominio (nombre, fecha de nacimiento)
│       └── UserSummary.java          resultado que se serializa (names, total)
├── ports/
│   ├── UserStore.java                origen de usuarios
│   ├── UserDisplay.java              muestra cada usuario
│   ├── UserSummaryWriter.java        destino del resumen
│   ├── HttpStatusException.java      el servicio respondió con un código distinto de 200
│   ├── ConnectionFailedException.java  no se pudo conectar o se agotó el tiempo de espera
│   └── InvalidResponseException.java   el cuerpo no es el JSON esperado
└── adapters/
    ├── RandomUserStore.java          único sitio con HttpClient: petición GET, timeout, estado, Gson → User
    ├── UserDto.java                  campos externos de randomuser.me
    ├── ConsoleUserDisplay.java       escribe cada usuario en consola
    └── JsonUserSummaryWriter.java    escribe el resumen con Gson en un fichero UTF-8
samples/
├── randomuser-response.json          respuesta conocida del servicio (entrada de ejemplo)
└── expected-users.json               JSON que debe generar el cliente con esa entrada
```

La transformación (`UserSummarizer`) recibe objetos Java y no sabe nada de HTTP, de URLs ni de ficheros. La URL y el fichero de destino solo se configuran en `Main`.

## Servicio consultado

**Petición:** `GET https://randomuser.me/api?results=20`, con un tiempo de espera de 10 s.

**Respuesta esperada:** código `200` con un objeto JSON que contiene el array `results`. De cada usuario el cliente solo usa tres campos, modelados en `UserDto`: `name.first`, `name.last` y `dob.date`.

Ejemplo de entrada (resumido de `samples/randomuser-response.json`):

```json
{
  "results": [
    { "name": { "title": "Ms", "first": "Lucía", "last": "Núñez" },   "dob": { "date": "1990-05-03T10:15:00.000Z", "age": 35 } },
    { "name": { "title": "Mr", "first": "Brad", "last": "Gibson" },   "dob": { "date": "1993-07-20T09:44:18.674Z", "age": 32 } },
    { "name": { "title": "Miss", "first": "Anna", "last": "Schmidt" }, "dob": { "date": "1978-11-02T22:01:12.000Z", "age": 47 } }
  ],
  "info": { "seed": "kata3", "results": 3, "page": 1, "version": "1.4" }
}
```

JSON generado (`samples/expected-users.json`): los nombres completos ordenados alfabéticamente y el número de usuarios recibidos.

```json
{
  "names": [
    "Anna Schmidt",
    "Brad Gibson",
    "Lucía Núñez"
  ],
  "total": 3
}
```

Ejecución contra el servicio real:

```
$ mvn -q compile exec:java "-Dexec.args=https://randomuser.me/api?results=5"
Emma Honkala (born 1956-02-26)
Jasna Pavić (born 1946-06-07)
Francisca Roger (born 1951-10-11)
Marco Ortiz (born 1949-04-13)
Sofia Kantola (born 1995-03-11)
Summary written to users.json
```

## Repetir las comprobaciones con un servidor local

El JDK trae `jwebserver`, un servidor de ficheros estáticos. Con él se sirve la respuesta de ejemplo y se compara el JSON generado con el esperado (en PowerShell, desde la raíz del proyecto):

```powershell
jwebserver -d "$PWD\samples" -p 8000          # en otra terminal; se para con Ctrl+C
mvn -q compile exec:java "-Dexec.args=http://localhost:8000/randomuser-response.json"
Compare-Object (Get-Content users.json) (Get-Content samples\expected-users.json)   # sin salida = iguales
```

Errores controlados con ese mismo servidor:

```
$ mvn -q exec:java "-Dexec.args=http://localhost:8000/no-existe.json"        # error HTTP
Error: HTTP error 404 from http://localhost:8000/no-existe.json

$ mvn -q exec:java "-Dexec.args=http://localhost:8000/"                      # HTML en vez de JSON
Error: Invalid JSON response: Expected a com.google.gson.JsonObject but was com.google.gson.JsonPrimitive; at path $

$ mvn -q exec:java "-Dexec.args=http://localhost:8001/api"                   # nadie escuchando en ese puerto
Error: Connection failed: cannot reach http://localhost:8001/api
```

## Verificación

Tests automáticos (`mvn test`): 11 tests, todos en verde. Cada test levanta un servidor HTTP local con respuestas controladas.

| Caso | Test |
|---|---|
| Respuesta conocida → JSON generado igual al esperado | `MainTest.known_response_produces_the_expected_json_file` |
| Respuesta conocida → objetos `User` | `RandomUserStoreTest.known_response_is_converted_to_users` |
| Lista vacía | `RandomUserStoreTest.empty_results_give_no_users`, `UserSummarizerTest.no_users_give_empty_summary` |
| Error HTTP (503) | `RandomUserStoreTest.http_error_is_reported_before_reading_the_body` |
| Respuesta que no es JSON | `RandomUserStoreTest.body_that_is_not_json_is_reported` |
| JSON sin `results` / usuario sin fecha | `RandomUserStoreTest.json_without_results_is_reported`, `RandomUserStoreTest.user_without_date_of_birth_is_reported` |
| Tiempo de espera agotado | `RandomUserStoreTest.server_that_does_not_answer_in_time_is_a_timeout` |
| Fallo de conexión | `RandomUserStoreTest.server_that_is_not_running_is_a_connection_failure` |
| Transformación (orden y total) | `UserSummarizerTest.names_are_sorted_and_counted` |

## Repeticiones de la kata

La kata se ha repetido tres veces, una por rama. Cada repetición rehace los mismos pasos que `master`: `User` → puertos `UserStore`/`UserDisplay` → `ConsoleUserDisplay` → `UserDto` → `RandomUserStore` → `Main` → fecha legible. Las tres consultan el mismo servicio y solo cambian un filtro o un campo seleccionado:

| Rama | Variación |
|---|---|
| `repeticion-1` | Filtro de nacionalidad: `https://randomuser.me/api?nat=es&results=` (solo usuarios españoles) |
| `repeticion-2` | Filtro de género: `https://randomuser.me/api?gender=female&results=` (solo mujeres) |
| `repeticion-3` | Campo seleccionado: el nombre incluye el título (`name.title`), por ejemplo «Ms Lucía Núñez» |

`master` contiene la versión final evaluable. Sobre esos pasos añade la URL configurable, el tiempo de espera, la comprobación del estado HTTP, los errores diferenciados, el resumen escrito con Gson en un fichero JSON y los tests.

## Vídeo explicativo

Vídeo: **[ver vídeo](https://youtu.be/JOtgc6SZfVo)**

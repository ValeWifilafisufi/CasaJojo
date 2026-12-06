<div align="center">

# 🍲 CasaJojo

### App móvil de pedidos de almuerzo para un negocio de comida casera en Viña del Mar

**Examen Transversal · Desarrollo de Aplicaciones Móviles (DSY1105)**

![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?logo=firebase&logoColor=black)
![Tests](https://img.shields.io/badge/Pruebas-154%20OK-2f7d4f)

[📦 Descargar APK firmado](app/release/app-release.apk) · [📋 Tablero Trello](https://trello.com/invite/b/6a3476c457f87cd01465a51f/ATTI296ca57461384d2b9b3ca637c89edb08862D5377/la-casa-jojo)

</div>

---

## 📑 Contenido

1. [Integrantes](#-integrantes)
2. [Caso planteado](#-caso-planteado)
3. [Solución propuesta](#-solución-propuesta)
4. [Capturas de pantalla](#-capturas-de-pantalla)
5. [Flujo de navegación](#-flujo-de-navegación)
6. [Diagramas](#-diagramas)
7. [Tecnologías](#-tecnologías)
8. [API externa](#-api-externa)
9. [Pruebas unitarias](#-pruebas-unitarias)
10. [APK firmado](#-apk-firmado)
11. [Cómo ejecutar el proyecto](#-cómo-ejecutar-el-proyecto)
12. [Organización del equipo](#-organización-del-equipo)

---

## 👥 Integrantes



 Luis Ahumada | 
 Valentina Castro |
 Josué Parra | 
 Mauricio Rojas  

---

## 🧩 Caso planteado

**Casa JoJo** es un negocio de almuerzos caseros en Viña del Mar. Ofrece cada día un **menú del día** (plato principal, opción vegetariana) y una carta de **platos fijos** para que el cliente "arme su menú" con un agregado a elección y una ensalada. El cliente no paga en la aplicación: **pide con anticipación y retira en el local**.

Antes de la app, el negocio dependía de pedidos informales (mensajes y llamadas), lo que generaba:

- **Desorden en la cocina**: no se sabía cuántas raciones preparar ni a qué hora las retiraba cada persona.
- **Filas y esperas** en el horario de almuerzo.
- **Menú desactualizado**: el cliente no sabía qué había disponible hoy.
- **Falta de aviso**: nadie confirmaba al cliente cuándo su pedido estaba listo ni dónde retirarlo.

**Objetivo:** digitalizar el proceso completo, desde que el cliente ve el menú hasta que retira su pedido, y darle al administrador un panel para gestionar la cocina en tiempo real.

---

## 💡 Solución propuesta

CasaJojo es una aplicación Android nativa con **dos perfiles**: **cliente** y **administrador**.

### Perfil cliente

| Funcionalidad | Descripción |
|---|---|
| **Registro e inicio de sesión** | Cuenta con correo y contraseña (Firebase Authentication). Validación de nombre, correo, teléfono chileno (9 dígitos) y contraseña. La sesión **se mantiene** al cerrar la app. |
| **Menú del día** | Lista en tiempo real de los platos disponibles hoy, separada en *Menú del día* y *Arma tu menú*, con distintivo vegetariano y **buscador** por nombre. |
| **Agregados** | Al elegir un plato fijo se escoge 1 agregado entre los disponibles; incluye un mix de ensaladas. |
| **Carrito** | Suma, resta y elimina productos; calcula el total y las raciones. |
| **Hora de retiro** | Se elige entre las 12:00 y las 16:00 en tramos de 15 minutos. |
| **Confirmación de pedido** | El pedido se guarda en la nube y se muestra un resumen con hora, total y raciones. |
| **Avisos de horario** | Banner que informa hasta qué hora conviene pedir y cuándo la cocina está cerrada. |
| **Aviso de feriado** | Consulta una **API externa** y, si hoy es feriado, avisa y marca el local como cerrado. |
| **Notificaciones** | Recordatorio diario del almuerzo y notificaciones push (Firebase Cloud Messaging). |

### Perfil administrador

El administrador es quien inicia sesión con un correo del dominio `@AdminCasaJojo.cl`.

| Funcionalidad | Descripción |
|---|---|
| **Pedidos en tiempo real** | Cada pedido nuevo aparece al instante, con cliente, detalle, total, hora de retiro y etiqueta del tipo de menú. |
| **Flujo de estados** | `Pendiente → En preparación → Listo para retiro → Entregado`, solo avanzando hacia estados posteriores. |
| **Gestión del menú** | Crear, editar y eliminar platos, marcar si son vegetarianos y activar **Disponible hoy / No disponible** sin borrar el plato. |
| **Foto del plato** | Se elige desde la galería con el selector de fotos del sistema (sin pedir permisos de almacenamiento). |
| **Aviso al cliente** | Cuando el pedido queda listo, genera un mensaje con el nombre, la hora de retiro y la **ubicación del local en Google Maps**, que se puede **compartir** (WhatsApp, SMS, correo…) o **copiar**. |

### Recursos nativos utilizados

- 📷 Selector de fotos (galería)
- 📤 Compartir (`Intent.ACTION_SEND`) y portapapeles
- 🔔 Notificaciones locales programadas y push (FCM)
- 💾 Almacenamiento local de la sesión (`SharedPreferences`)

---

## 📱 Capturas de pantalla

### Cliente

| Inicio de sesión | Registro | Menú del día |
|:---:|:---:|:---:|
| <img width="230" alt="login" src="https://github.com/user-attachments/assets/0690301b-bd66-49a5-bf78-203bfc31727d" /> | <img width="230" alt="Registro_Usuario" src="https://github.com/user-attachments/assets/3b2f70d0-26b3-4da6-b70c-74941fd1bd4e" /> | <img width="230" alt="Menu" src="https://github.com/user-attachments/assets/444edf23-2800-462d-825b-1a7bebb9a7cd" /> |

| Selección de agregado | Carrito y hora de retiro | Pedido confirmado |
|:---:|:---:|:---:|
| <img width="230" alt="agregado" src="https://github.com/user-attachments/assets/6c3dbc59-953d-4e1c-bb1a-d78bce5ad883" /> | <img width="230" alt="carrito" src="https://github.com/user-attachments/assets/fc92e7e0-8df4-4075-ba59-dd92d024e3e7" /> | <img width="230" alt="confirmado" src="https://github.com/user-attachments/assets/677b4c2d-0e5d-40eb-8103-c84f53507225" /> |

| Aviso de feriado | Aviso de horario |
|:---:|:---:|
| <img width="300" alt="feriado" src="https://github.com/user-attachments/assets/ebc41571-e000-4d90-b78e-905996465d4e" /> | <img width="300" alt="aviso" src="https://github.com/user-attachments/assets/8c642dc0-2fb8-4f21-9514-8a72a217436e" /> |

### Administrador

| Pedidos actuales | Estados del pedido | Avisos al cliente |
|:---:|:---:|:---:|
| <img width="230" alt="pedidos" src="https://github.com/user-attachments/assets/975c15e5-040d-47e0-b05c-41fe032d0c5e" /> | <img width="230" alt="estados" src="https://github.com/user-attachments/assets/5f6e00b3-8553-43b8-b452-87eceb077716" /> | <img width="230" alt="avisos" src="https://github.com/user-attachments/assets/05198fb2-4a94-44fd-82c2-3bc006f52845" /> |

| Gestión del menú | Agregar / editar plato |
|:---:|:---:|
| <img width="230" alt="gestion" src="https://github.com/user-attachments/assets/ab39bd36-3a38-479c-8599-26a02c8e2a7e" /> | <img width="230" alt="agregar_editar" src="https://github.com/user-attachments/assets/bffa04df-57f0-4f31-9246-94b5413e07b8" /> |

---

## 🧭 Flujo de navegación

```mermaid
flowchart TD
    INICIO(["Abrir la app"]) --> MENU["Menú (pantalla de inicio)"]

    MENU -->|"Ícono de perfil"| LOGIN["Inicio de sesión"]
    LOGIN -->|"Crear cuenta"| REGISTRO["Registro"]
    REGISTRO -->|"Registro exitoso o volver"| LOGIN
    LOGIN -->|"Ingresa como cliente"| MENU
    LOGIN -->|"Ingresa como administrador"| ADMIN["Panel de administración"]
    LOGIN -->|"Volver"| MENU

    MENU -->|"Ícono de carrito"| CARRITO["Carrito"]
    CARRITO -->|"Confirmar pedido"| CONF["Alerta de pedido confirmado"]
    CONF --> MENU
    CARRITO -->|"Volver"| MENU

    ADMIN -->|"Ir al menú"| MENU
    MENU -->|"Cerrar sesión"| MENU
    ADMIN -->|"Cerrar sesión"| MENU
```

**Flujo del pedido, de extremo a extremo**

```mermaid
sequenceDiagram
    actor C as Cliente
    participant App as App (Compose + ViewModel)
    participant FS as Firebase Firestore
    actor A as Administrador

    C->>App: Ve el menú y agrega platos
    FS-->>App: Platos disponibles (en tiempo real)
    C->>App: Elige hora de retiro y confirma
    App->>FS: Guarda el pedido (estado Pendiente)
    FS-->>A: Aparece en el panel al instante
    A->>FS: Cambia el estado (En preparación, Listo para retiro)
    A->>C: Comparte el aviso con la ubicación del local
    C->>A: Retira el pedido en el local
    A->>FS: Marca el pedido como Entregado
```

---

## 🏗️ Diagramas

### Arquitectura (MVVM)

```mermaid
flowchart LR
    subgraph UI["Capa de interfaz · Jetpack Compose"]
        P["Pantallas<br/>Login · Registro · Menú<br/>Carrito · Admin"]
    end

    subgraph VM["Capa de presentación"]
        V["ViewModels<br/>Auth · Login · Registro<br/>Menú · Carrito · Admin"]
    end

    subgraph R["Capa de datos"]
        R1["MenuRepository"]
        R2["UsuarioRepository"]
        R3["FeriadoRepository"]
        R4["SesionPreferencias"]
    end

    subgraph F["Fuentes de datos"]
        FS[("Cloud Firestore")]
        FA["Firebase Auth"]
        API["API de feriados<br/>(Retrofit)"]
        SP[("SharedPreferences")]
    end

    P -->|"eventos"| V
    V -->|"StateFlow"| P
    V --> R1 & R2 & R3 & R4
    R1 --> FS
    R2 --> FA
    R2 --> FS
    R3 --> API
    R4 --> SP
```

La interfaz solo **observa estados** (`StateFlow`) y envía eventos al ViewModel; el ViewModel decide qué hacer y le pide los datos al repositorio. Los repositorios son los únicos que conocen Firebase, Retrofit o `SharedPreferences`.

### Modelo de datos (Cloud Firestore)

```mermaid
erDiagram
    USUARIOS {
        string correo PK
        string nombre
        string telefono
    }
    PLATOS {
        long id PK
        string nombre
        string descripcion
        int precio
        string imagen
        string tipo "DEL_DIA, VEGETARIANO o FIJO"
        string etiqueta
        boolean esDelDia
        boolean estaDisponible
    }
    AGREGADOS {
        long id PK
        string nombre
        boolean estaDisponible
    }
    PEDIDOS {
        long id PK
        string nombreCliente
        string descripcionItems
        int total
        string horaRetiro
        string estado "Pendiente, En preparación, Listo para retiro, Entregado"
        string tiposProducto
    }
    USUARIOS ||--o{ PEDIDOS : "realiza"
    PLATOS }o--o{ PEDIDOS : "se incluye en"
```

> Las contraseñas **no** se guardan en Firestore: las administra Firebase Authentication.

### Estructura del proyecto

```
app/src/main/java/cl/ProyectoMovil/CasaJojo/
├── MainActivity.kt
├── data/
│   ├── network/          FeriadosApi, FeriadoDto (Retrofit)
│   ├── preferences/      SesionPreferencias
│   ├── repository/       MenuRepository, UsuarioRepository, FeriadoRepository
│   └── room/             Entidades de datos (PlatoEntity, PedidoEntity, ...)
├── model/                ItemCarrito, TipoProducto
├── notificaciones/       Recordatorio local, FCM, permisos
├── ui/
│   ├── components/       FoodCard, Encabezado, AvisoPedido, ...
│   ├── navigation/       AppNavigation
│   ├── theme/            Color, Tema, Tipografía
│   └── views/            Login, Registro, Menú, Carrito, Admin
├── utils/                Validaciones, Formato, Compartir, Imagenes, Constantes
└── viewmodel/            Auth, Login, Registro, Menú, Carrito, Admin
```

---

## 🛠️ Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.2 |
| Interfaz | Jetpack Compose + Material 3 |
| Arquitectura | MVVM, `StateFlow`, corrutinas |
| Navegación | Navigation Compose |
| Autenticación | Firebase Authentication |
| Base de datos | Cloud Firestore (tiempo real) |
| Notificaciones | Firebase Cloud Messaging + alarmas locales |
| API externa | Retrofit 2 + Gson |
| Pruebas | Kotest, MockK, kotlinx-coroutines-test, JUnit, JaCoCo |
| Compilación | Gradle (Kotlin DSL), AGP 9 |
| SDK | minSdk 24 · targetSdk 37 |

---

## 🌐 API externa

La aplicación consume una API pública de **feriados de Chile** mediante **Retrofit**, para avisar al cliente y cerrar el local los días feriados.

| | |
|---|---|
| **Base URL** | `https://api.boostr.cl/` |
| **Endpoint** | `GET holidays.json` |
| **Respuesta** | `{ "status": "success", "data": [ { "date": "2026-05-21", "title": "Día de las Glorias Navales", "type": "Civil", "inalienable": false } ] }` |
| **Cliente** | `data/network/FeriadosApi.kt` (interfaz Retrofit) · `data/repository/FeriadoRepository.kt` |
| **Dónde se ve** | Banner "¡Atención! Hoy es Feriado" en el menú y el local aparece **cerrado** ese día |

Si la consulta falla (sin internet), la app sigue funcionando con normalidad y no muestra el aviso.

---

## ✅ Pruebas unitarias

El proyecto tiene **154 pruebas unitarias sin fallos** que cubren la lógica de la aplicación (ViewModels, repositorios, sesión, validaciones, utilidades, entidades y modelos), con **Kotest + MockK + coroutines-test**.

| Capa | Cobertura de líneas |
|---|---|
| ViewModels | 100 % |
| Repositorios | 97,5 % |
| Preferencias, modelos y entidades | 100 % |
| **Lógica total** | **98,8 %** |

> La cobertura del proyecto completo (incluidas las pantallas Compose, que son interfaz) es menor; la meta del 80 % se mide sobre la lógica.

Ejecutar las pruebas y generar el reporte de cobertura:

```powershell
.\gradlew.bat testDebugUnitTest createDebugUnitTestCoverageReport
```

- Resultado de pruebas: `app/build/reports/tests/testDebugUnitTest/index.html`
- Cobertura: `app/build/reports/coverage/test/debug/index.html`

---

## 🔐 APK firmado

El APK de la versión **release** está firmado y se encuentra en el repositorio:

📦 **[`app/release/app-release.apk`](app/release/app-release.apk)**

| | |
|---|---|
| Versión | 1.0 (versionCode 1) |
| Paquete | `cl.ProyectoMovil.CasaJojo` |
| Firma | Esquema APK Signature v2 · RSA 2048 · certificado `CN=Grupo 6` |

Para instalarlo en un teléfono Android (7.0 o superior): descargar el archivo, abrirlo y permitir la instalación de aplicaciones de origen desconocido si el sistema lo solicita.

> Por seguridad, el archivo de claves (`.jks`) y sus contraseñas **no** se publican en el repositorio.

---

## 🚀 Cómo ejecutar el proyecto

**Requisitos:** Android Studio (última versión estable), JDK 17 o superior (incluido en Android Studio) y un dispositivo o emulador con Android 7.0+ e internet.

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/ValeWifilafisufi/CasaJojo.git
   ```
2. Abrir la carpeta en Android Studio y esperar la sincronización de Gradle (**File → Sync Project with Gradle Files**).
3. El archivo `app/google-services.json` ya está incluido y conecta con el proyecto de Firebase del equipo.
4. Ejecutar en un dispositivo o emulador (▶ **Run 'app'**).

**Cuentas para probar**

| Perfil | Cómo entrar |
|---|---|
| Cliente | Crear una cuenta desde **Registro** (cualquier correo válido) |
| Administrador | Iniciar sesión con un correo del dominio `@AdminCasaJojo.cl` (consultar al equipo por las credenciales de prueba) |

---

## 🗂️ Organización del equipo

- **Control de versiones:** GitHub, rama `main`, commits descriptivos por integrante (`feat:`, `fix:`, `ui:`, `build:`).
- **Gestión de tareas:** tablero en [Trello](https://trello.com/invite/b/6a3476c457f87cd01465a51f/ATTI296ca57461384d2b9b3ca637c89edb08862D5377/la-casa-jojo) con las tareas repartidas entre los integrantes.

---

<div align="center">

**CasaJojo** · Desarrollo de Aplicaciones Móviles · 2026

</div>


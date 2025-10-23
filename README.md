# Visualizador de Posts

Esta es una aplicación de Android para visualizar posts de un servicio online. La aplicación demuestra un conjunto de buenas prácticas y un stack tecnológico moderno.

## Stack Tecnológico

La aplicación está construida utilizando un stack moderno de desarrollo de Android:

*   **Lenguaje**: [Kotlin](https://kotlinlang.org/)
*   **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) para una UI declarativa y moderna.
*   **Navegación**: [Navigation Compose](https://developer.android.com/jetpack/compose/navigation) para gestionar la navegación entre pantallas.
*   **Inyección de Dependencias (DI)**: [Koin](https://insert-koin.io/) para una inyección de dependencias simple y pragmática.
*   **Networking**: [Ktor Client](https://ktor.io/docs/client-introduction.html) para realizar llamadas de red de forma eficiente y asíncrona.
*   **Serialización**: [Kotlinx.Serialization](https://github.com/Kotlin/kotlinx.serialization) para convertir objetos JSON a objetos Kotlin y viceversa.
*   **Persistencia Local**: [Room](https://developer.android.com/training/data-storage/room) para cachear los datos de red y permitir el funcionamiento offline.
*   **Testing**:
    *   [JUnit](https://junit.org/junit5/) para la estructura de los tests.
    *   [MockK](https://mockk.io/) para crear mocks y spies en los tests unitarios.
    *   [Turbine](https://github.com/cashapp/turbine) para testear `Flows` de Kotlin.
    *   [Robolectric](http://robolectric.org/) para ejecutar tests que requieren el framework de Android en la JVM.

## Arquitectura

La aplicación sigue una arquitectura limpia y escalable, basada en patrones de diseño bien establecidos.

*   **Patrón General**: **MVVM (Model-View-ViewModel)**. La UI (View) observa los datos expuestos por el ViewModel y reacciona a los cambios de estado. El ViewModel contiene la lógica de presentación y no tiene conocimiento directo de la UI.

*   **Alineación con Clean Architecture**: La estructura del proyecto se organiza en capas lógicas:
    *   **Capa de UI (Presentación)**: Compuesta por los Composables (Vistas), el ViewModel y los estados de la UI. Su responsabilidad es mostrar los datos en pantalla y gestionar las interacciones del usuario.
    *   **Capa de Dominio (Domain)**: Aunque no está explícitamente separada en un módulo, esta capa está representada por la lógica de negocio contenida en el `PostRepository`. Define las operaciones que la aplicación puede realizar.
    *   **Capa de Datos (Data)**: Incluye el `PostRepository`, las fuentes de datos (local con Room y remota con Ktor) y los modelos de datos (`Post`). Es la responsable de abstraer el origen de los datos.

*   **Patrón de Fuente de Datos (Data Source Pattern)**: Se implementa una estrategia **Remote + Local**.
    *   El **Repositorio** actúa como "fuente única de la verdad" (Single Source of Truth).
    *   La aplicación siempre intenta obtener los datos más frescos de la fuente **remota** (API de red).
    *   Si la llamada remota tiene éxito, los datos se guardan en la fuente **local** (base de datos Room), que actúa como caché.
    *   Si la llamada remota falla, la aplicación recurre a los datos de la caché local para proporcionar una experiencia de usuario funcional incluso sin conexión.

## Diagrama de la aplicación

     +-----------------------------------------------------------------+
     |                            UI Layer                             |
     |-----------------------------------------------------------------|
     |                                                                 |
     |  +------------------+       (observes)      +-----------------+ |
     |  |  PostListScreen  |--------------------> | PostViewModel   | |
     |  | (Compose View)   |                       | (Handles State) | |
     |  +------------------+       (emits UiState) +-----------------+ |
     |          ^                                          |           |
     |          | (User clicks/swipes)                     | (Requests data)
     |          v                                          v           |
     +-----------------------------------------------------------------+
                                                            |
     +-----------------------------------------------------------------+
     |                           Data Layer                            |
     |-----------------------------------------------------------------|
     |                                                                 |
     |                                           +-------------------+ |
     |                                           |  PostRepository   | |
     |                                           | (Source of Truth) | |
     |                                           +-------------------+ |
     |                                               /           \     |
     |                              (Fetches if needed)     (Reads/Writes)
     |                                             /                 \   |
     |                           +------------------+    +------------------+
     |                           | PostApiService   |    |     PostDao      |
     |                           | (Remote - Ktor)  |    |  (Local - Room)  |
     |                           +------------------+    +------------------+
     |                                                                 |
     +-----------------------------------------------------------------+

     +-----------------------------------------------------------------+
     |                  Dependency Injection (Koin)                    |
     |-----------------------------------------------------------------|
     |                                                                 |
     |   - networkModule  (provides PostApiService)                    |
     |   - dataModule     (provides PostDao)                           |
     |   - repositoryModule (provides PostRepository)                   |
     |   - viewModelModule (provides ViewModels)                      |
     |                                                                 |
     |      ...conecta todas las capas de forma automática...          |
     |                                                                 |
     +-----------------------------------------------------------------+

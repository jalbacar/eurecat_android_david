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

# Arquitectura

La aplicación sigue una arquitectura **MVVM (Model–View–ViewModel)** clara y moderna, organizada en capas lógicas que reflejan la estructura del proyecto.

## Capa de Presentación (`ui`, `viewmodel`)

La capa de UI está compuesta por los *Composables* (`PostListScreen`, `PostDetailScreen`), responsables de construir la interfaz de usuario con **Jetpack Compose**.  
Esta capa se mantiene pasiva: observa los cambios de estado y envía los eventos del usuario al `ViewModel`.

Los *ViewModels* (`PostViewModel`, `PostDetailViewModel`) contienen la lógica de presentación.  
Exponen el estado de la interfaz mediante `StateFlow` y se comunican con el repositorio para obtener o actualizar la información.  
Este enfoque favorece el desacoplamiento, la testabilidad y la reactividad de la aplicación.

## Capa de Repositorio (`repository`)

El `PostRepository` actúa como punto central de acceso a los datos y como mediador entre la lógica de la aplicación y las fuentes de información.  
Su responsabilidad es coordinar la obtención de datos, decidir cuándo acceder a la red o a la base local, y emitir resultados de forma reactiva y segura para la UI.

## Capa de Datos (`data`, `network`)

Las fuentes de datos se dividen entre un origen remoto y uno local.

- **Fuente remota (`network`):**  
  Implementada por `PostApiServiceImpl`, que utiliza **Ktor** para realizar las llamadas HTTP y obtener los datos más recientes desde la API externa.

- **Fuente local (`data`):**  
  Implementada por `PostDao`, que utiliza **Room** para interactuar con la base de datos SQLite y funcionar como una caché persistente.

En esta capa también se definen los modelos (`Post`, `PostEntity`) y las funciones de mapeo que permiten convertir los datos entre sus distintas representaciones (remota, local y de dominio).

---

## Estrategia de Datos

### Enfoque *Network-First, Cache Fallback*

La aplicación implementa una estrategia de obtención de datos basada en la red como fuente principal, con respaldo automático en la caché local.  
Este enfoque garantiza que los usuarios vean siempre la información más actual posible, sin perder funcionalidad en caso de falta de conexión.

Cuando un `ViewModel` solicita datos al repositorio, este emite inicialmente un estado de carga (`Resource.Loading`) para que la UI pueda mostrar un indicador de progreso.  
A continuación, intenta obtener los datos desde la fuente remota.

Si la respuesta de la red es exitosa, los datos se almacenan en la base local (**Room**) y el repositorio emite un `Resource.Success` con la información actualizada.  
Si la solicitud falla, el repositorio recupera los datos almacenados en la base local y los devuelve a la UI como resultado exitoso desde la caché.  
De forma simultánea, emite un `Resource.Error` para que la interfaz pueda notificar al usuario del problema o permitir reintentar la carga.


## Diagrama de la aplicación

  
![Diagrama de la aplicación](Untitled%20diagram-2025-10-23-180250.png)


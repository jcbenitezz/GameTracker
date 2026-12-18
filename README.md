# GameTracker - Ofertas de Steam & Wishlist

Aplicación nativa para Android desarrollada en **Kotlin** que permite explorar el catálogo y ofertas de videojuegos de Steam, gestionar una lista de deseos (*wishlist*) y consultar el detalle de cada título.

## Características principales

* **Gestión de usuarios (Login):** Inicio de sesión y persistencia local de usuarios.
* **Catálogo y Ofertas:** Listado paginado de juegos y ofertas mediante consumo de API REST (`CheapSharkApi`).
* **Detalle del juego:** Vista con pestañas (`ViewPager2` y `Fragments`) para consultar información general, ofertas y gestión del título.
* **Wishlist personalizada:** Guardado y administración de juegos favoritos de forma local.
* **Dashboard:** Resumen y navegación centralizada dentro de la app.

## Stack tecnológico

* **Lenguaje:** Kotlin
* **Arquitectura:** MVVM (`ViewModel`, separación entre `ui` y `data`)
* **UI:** ViewBinding / DataBinding, `RecyclerView`, `Fragments`, `ViewPager2` y Material Design
* **Persistencia local:** Room DB (`AppDatabase`, `UsuarioDao`, `WishlistDao`)
* **Red:** API REST (CheapShark API)

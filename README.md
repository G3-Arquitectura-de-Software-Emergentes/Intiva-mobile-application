# Intiva Mobile Application

## Local delivery fixes (2 December 2026)

The AI planning increment is integrated with the existing main-line application. The transaction bell opens in-app notifications; selecting a notification shows its full message and persists READ through `PATCH /api/v1/notifications/{id}/read`. A failed request remains visible and can be retried. The transaction sharing control opens Android's chooser, and the help control opens the existing help center; it does not submit a support ticket.

Password recovery and Google sign-in remain unsupported by the current API and are not presented as completed. Local checks use `testDebugUnitTest` and `assembleDebug`; these do not prove device push delivery. The new read endpoint must be deployed in the backend before verifying this increment against AWS. No Firebase distribution or deployment is triggered by these local commands.

This repository contains the mobile application for the Intiva Platform, which is a platform for managing expenses, savings and incomes.
The mobile application is built using Kotlin and Jetpack Compose and provides a user-friendly interface for users to interact with the features.
It also uses Room for local data storage and Retrofit for network communication with the backend API.

## Summary

This application is a mobile application for the Intiva Platform. It includes the following features:

- Transaction management: Register and monitor all transactions, including expenses and incomes.
- Categorization: Classify transactions into different categories for better organization and analysis.
- Budget management: Set and track budgets for different categories of expenses and for different periods of time.
- Savings management: Set and track savings goals, and monitor progress towards those goals.
- Reminders and notifications: Set up reminders for upcoming bills, budget limits, and savings goals, and receive notifications to stay on track.
- Family group management: Create and manage family groups to share expenses, budgets, and savings goals among family members.
- Reporting and analytics: Generate reports and visualizations to analyze spending patterns, savings progress, and overall financial health.
- User management: Manage user accounts, including registration, authentication, and authorization.

## Technologies Used

For the development of this API, the following technologies were used:

### Main Stack

- Kotlin: The programming language used for the development of the mobile application.
- Jetpack Compose: A modern toolkit for building native Android UI, used to create the user interface of the mobile application.
- Room: A persistence library for Android, used for local data storage in the mobile application.
- Retrofit: A type-safe HTTP client for Android, used for network communication with the backend API.
- Coroutines: A concurrency framework for Kotlin, used for asynchronous programming in the mobile application.
- Dagger Hilt: A dependency injection framework for Android, used for managing dependencies in the mobile application.
- Firebase Cloud Messaging: Receives the push notices of the monthly plan.
- Navigation Component: A framework for handling navigation in Android applications, used for managing navigation between different screens in the mobile application.
- ViewModel: A component of the Android Architecture Components, used for managing UI-related data in a lifecycle-conscious way in the mobile application.

### Approaches and Patterns

- MVVC (Model-View-ViewModel): The application follows the MVVC architectural pattern, which separates the user interface (View) from the business logic (ViewModel) and the data (Model).
- Clean Architecture: The application is structured following the principles of Clean Architecture, which promotes separation of concerns and makes the codebase more maintainable and testable.
- Feature-based module organization: The codebase is organized into modules based on features, which helps to keep the codebase organized and makes it easier to navigate and maintain.

## Documentation

The project includes basic documentation and is available in the `docs` folder. It includes:

- C4 Model Software Architecture Diagrams: includes context, container and component level diagrams to provide an overview of the system architecture and its components.
- Class Diagrams: includes class diagrams to illustrate the structure of the codebase and the relationships between classes.
## PoC: plan mensual con IA

La parte de IA es un asistente financiero respaldado por Gemini en el backend; la app no contiene claves ni llama al modelo directamente. Ofrece dos funciones: el **plan mensual** (borrador editable con límite, aporte previsto y recordatorio que la persona aprueba o descarta) y la **sugerencia de categoría** al registrar un gasto, marcada «(IA)» cuando se acepta. Los avisos llegan en la app y por push.

La app consume las rutas de la PoC a través del Gateway. En el emulador, el build debug usa `http://10.0.2.2:8080/api/v1/`. Se puede cambiar por `-PintivaDebugGateway=...`; para release configurar `-PintivaGateway=https://.../api/v1/` o la variable de entorno `INTIVA_GATEWAY_URL`. Firebase App Distribution toma el valor de la variable del repositorio del mismo nombre.

En Inicio, abrir **Agente · Plan mensual**. La app distingue borrador, aplicación, confirmación y error. El botón de consulta recupera el estado y el aviso del plan. En el formulario de gastos personales, **Sugerir categoría con IA** ofrece una categoría que se puede aceptar o cambiar; el botón de guardar sigue siendo la única acción que registra el movimiento.

## Firebase del equipo actual

El proyecto es **Intiva Emergentes** (`intiva-emergentes`), con paquete Android `com.resolum.intiva` y Firebase App ID `1:34979036796:android:7a079b93764466a39d53f9`. El archivo Android nuevo se coloca en `app/google-services.json` y permanece fuera de Git; CI lo obtiene del secreto `GOOGLE_SERVICES_JSON`. La cuenta privada de Firebase Admin se guarda únicamente en `FIREBASE_SERVICE_ACCOUNT`, nunca en el repositorio ni dentro del APK.

En GitHub Actions, configurar las variables `FIREBASE_PROJECT_ID=intiva-emergentes`, `FIREBASE_APP_ID` con el ID anterior y `FIREBASE_TESTERS` con los destinatarios autorizados. Actualmente se distribuye solo a `didier.sebas80@gmail.com`; el build ya no contiene la lista del equipo anterior. La cuenta de servicio necesita acceso a App Distribution. La URL HTTPS real del Gateway debe estar en `INTIVA_GATEWAY_URL`. La firma sigue usando `KEYSTORE_BASE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`; cambiar Firebase no exige cambiar esa firma.

Como no había una firma de publicación disponible para el equipo actual, se preparó una firma propia para esta entrega y se configuraron esos cuatro secretos. Conservar el respaldo privado de la firma para las siguientes actualizaciones. Un APK firmado con esta clave no puede actualizar directamente otro firmado con una clave distinta; esto depende de la firma, no de Firebase.

El workflow compila y conserva el APK como artefacto de Actions. Publicar en App Distribution requiere ejecutarlo manualmente con `publish=true`; sin esa opción no sube la versión ni envía invitaciones. Una URL vacía o de ejemplo se rechaza antes de compilar. También se comprueba que los dos JSON correspondan al proyecto configurado y que el paquete Android sea el correcto.

Tras instalar un APK compilado con el Firebase nuevo, iniciar sesión y aceptar notificaciones para registrar un token nuevo. Los tokens del Firebase anterior no permiten enviar desde el nuevo proyecto. El login, los gastos y los planes continúan en la API de AWS/PostgreSQL; Gemini y la URL del Gateway no cambian por esta migración.

Los enlaces de invitación reconocen los dominios del proyecto definido en el JSON, además del esquema `intiva://`. Se conserva la lectura de enlaces antiguos para compatibilidad; esto no envía notificaciones al proyecto anterior. Los dominios HTTPS nuevos no alojan una página por sí solos: Firebase Hosting y los enlaces verificados de Android requieren una configuración aparte si se necesita que las invitaciones funcionen como páginas web cuando la app no está instalada.

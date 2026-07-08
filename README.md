# UPN Salud+

Aplicación móvil desarrollada para el registro y seguimiento de hábitos saludables en estudiantes universitarios.

## Integrantes

1. CISNEROS ALMEYDA, Cristhian Axel Martin
2. CAMPOS LANDA, Jesús Ángel
3. LIZANA CABREJOS, Angel Emilio
4. SOLIS CASTILLO, Jean Orlando

## Descripción del proyecto

UPN Salud+ permite registrar y monitorear hábitos relacionados con agua, sueño, ejercicio, alimentación, estado de ánimo y estudio.

La aplicación también incluye metas personalizadas, recordatorios, estadísticas, generación de reportes PDF y sincronización de información con servicios de AWS.

## Tecnologías utilizadas

### Aplicación Android

- Kotlin
- Jetpack Compose
- Room
- SharedPreferences
- Retrofit
- WorkManager

### Servicios AWS

- Amazon Cognito
- AWS Lambda
- Amazon DynamoDB
- IAM

## Estructura del repositorio

- `upnsalud/`: código fuente de la aplicación Android.
- `lambdas/UPN-Salud-API/`: código fuente de la función AWS Lambda.

## Funcionalidades principales

- Registro e inicio de sesión.
- Registro de hábitos diarios.
- Metas personalizadas.
- Creación y eliminación de recordatorios.
- Historial y estadísticas.
- Generación de reportes PDF.
- Almacenamiento local.
- Sincronización con AWS.

## Ejecución del proyecto Android

1. Abrir la carpeta `upnsalud` en Android Studio.
2. Sincronizar el proyecto con Gradle.
3. Configurar las variables locales necesarias.
4. Ejecutar la aplicación en un emulador o dispositivo Android.

## Lambda

El código fuente de AWS Lambda se encuentra en:

`lambdas/UPN-Salud-API/lambda_function.py`
# 🧰 Caja de Herramientas

Aplicación Android nativa hecha en **Kotlin + Jetpack Compose**. Una sola app con varias utilidades que consumen APIs públicas.

## ✨ Vistas

| Vista | Descripción | API |
|-------|-------------|-----|
| **Inicio** | Foto de una caja de herramientas y menú de acceso a todo. | — |
| **Género** | Predice el género de un nombre. Pinta la pantalla de **azul** (masculino) o **rosa** (femenino). | `https://api.genderize.io/?name=` |
| **Edad** | Estima la edad y clasifica en **joven / adulto / anciano** con imagen y número. | `https://api.agify.io/?name=` |
| **Universidades** | País en inglés → universidades con nombre, dominio y enlace web. | `https://adamix.net/proxy.php?country=` |
| **Clima RD** | Clima de hoy en Santo Domingo, República Dominicana. | `https://api.open-meteo.com/v1/forecast` |
| **Pokémon** | Foto, experiencia base, habilidades y **sonido (cry latest)**. | `https://pokeapi.co/api/v2/pokemon/` |
| **Noticias** | Logo de un sitio WordPress + 3 últimas noticias con enlace "Visitar". | `https://kinsta.com/wp-json/wp/v2/posts` |
| **Acerca de** | Foto y datos de contacto para trabajos. | — |

## 🛠️ Tecnologías

- Kotlin 2.0.21 · Jetpack Compose (Material 3)
- Navigation Compose · Retrofit + Gson · Coil · MediaPlayer

## ▶️ Cómo ejecutar

1. Abre la carpeta `caja-herramientas-app` en **Android Studio** (Ladybug o superior).
2. Espera el *Gradle Sync* (descarga dependencias).
3. Si falta el wrapper, ejecuta en la terminal del proyecto: `gradle wrapper`.
4. Conecta un dispositivo o emulador (Android 8.0 / API 26+) y presiona **Run ▶**.

> Las llamadas usan HTTP/HTTPS reales; necesitas conexión a internet.

## 🖼️ Poner TU foto como ícono de la app

1. Click derecho en la carpeta `app/res` → **New → Image Asset**.
2. *Icon Type*: **Launcher Icons (Adaptive and Legacy)**.
3. *Foreground Layer* → *Asset Type*: **Image** → selecciona tu foto.
4. Finish. Esto reemplaza `ic_launcher`.

## 🙋 Poner TU foto en "Acerca de"

1. Copia tu foto a `app/src/main/res/drawable/foto_perfil.jpg`.
2. En `AboutScreen.kt`, cambia `R.drawable.ic_launcher_foreground` por `R.drawable.foto_perfil`.
3. Edita las constantes `FULL_NAME`, `EMAIL`, `PHONE`, `GITHUB` al inicio del archivo.

## 📢 API de WordPress (para publicar en el foro)

El API REST de WordPress utilizado en la vista de Noticias es:

```
https://kinsta.com/wp-json/wp/v2/posts?per_page=3
```

Publica ese enlace en el **Foro de las páginas de WordPress**.

## ☁️ Subir a control de versiones (GitHub)

```bash
cd caja-herramientas-app
git init
git add .
git commit -m "Caja de Herramientas - app Kotlin/Compose"
git branch -M main
git remote add origin https://github.com/TU-USUARIO/caja-herramientas.git
git push -u origin main
```

# TriviaBoom Web (React + Vite + Firebase)

Versión web de **TriviaBoom** totalmente compatible con la app Android: usa las mismas **84 preguntas** (incluyendo Cher, Madonna y Michael Jackson), los mismos **24 avatares**, 10 fondos, 12 accesorios y el mismo esquema de **Firebase Firestore** para que jugadores de **Android y Web** puedan conectarse a la **misma sala en vivo**.

## 1. Activar Web App en Firebase (una sola vez)

1. Abre **Firebase Console** -> proyecto `gen-lang-client-0419864761`.
2. Ve a **Configuración del proyecto -> Tus apps -> Agregar app Web (`</>`)**.
3. Copia los valores que te muestra Firebase (`apiKey` y `appId`).
4. En **Authentication -> Settings -> Authorized domains**, agrega tu dominio de **Netlify** (`tu-app.netlify.app`) o **Vercel** (`tu-app.vercel.app`) para que funcione el botón de Google Sign-In.

## 2. Variables de entorno

Copia `.env.example` a `.env` (o agrégalas en el panel de Netlify/Vercel):

```env
VITE_FIREBASE_API_KEY=tu_api_key
VITE_FIREBASE_AUTH_DOMAIN=gen-lang-client-0419864761.firebaseapp.com
VITE_FIREBASE_PROJECT_ID=gen-lang-client-0419864761
VITE_FIREBASE_STORAGE_BUCKET=gen-lang-client-0419864761.firebasestorage.app
VITE_FIREBASE_MESSAGING_SENDER_ID=803758998939
VITE_FIREBASE_APP_ID=tu_web_app_id
VITE_FIRESTORE_DATABASE_ID=ai-studio-android-triviabo-933ae248-df62-4b89-8bfb-5fca8b81a360
```

> Sin configurar Firebase, el **Modo Práctica Rápida** sigue funcionando al 100% con las 84 preguntas aleatorias y todos los avatares.

## 3. Desarrollo local

```bash
cd web
npm install
npm run dev
```

## 4. Desplegar en Netlify

1. Sube el proyecto a GitHub (o arrastra la carpeta `web` después de correr `npm run build`).
2. En Netlify selecciona **Base directory**: `web`, **Build command**: `npm run build`, **Publish directory**: `dist`.
3. Agrega las variables `VITE_FIREBASE_*` en **Site settings -> Environment variables**.

## 5. Desplegar en Vercel

1. Importa tu repositorio en Vercel y establece **Root Directory**: `web`.
2. Vercel detectará Vite automáticamente (`npm run build` -> `dist`).
3. Agrega las variables `VITE_FIREBASE_*` en **Settings -> Environment Variables**.

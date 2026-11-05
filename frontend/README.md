# Ágora UdeA

Frontend de la red social estudiantil Ágora UdeA. Está construido con React, TypeScript, Vite, React Router y Tailwind CSS.

## Desarrollo local

1. Instala las dependencias:
   ```bash
   pnpm install
   ```
2. Copia las variables de entorno y ajusta la URL del backend:
   ```bash
   cp .env.example .env
   ```
3. Inicia el servidor de desarrollo:
   ```bash
   pnpm dev
   ```

El backend debe implementar el contrato REST bajo `/api`. La URL base se configura mediante `VITE_API_URL`.

## Compilación y despliegue

Genera el sitio estático con:

```bash
pnpm build
```

Publica el contenido de `dist/` en tu proveedor de hosting. Como la aplicación usa enrutamiento del lado del cliente, configura una regla de reescritura para que cualquier ruta que no corresponda a un archivo estático responda con `/index.html` y estado `200`. Por ejemplo:

```text
/*  /index.html  200
```

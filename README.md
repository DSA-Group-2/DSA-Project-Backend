# Repositorio de vídeos de soporte
 
Ampliación de EETAC - The Last Exam para mostrar los vídeos de soporte del sistema en la app Android.

## Backend 17/12/2026
 
Ruta nueva: `GET /media`
 
```json
[
  {"video": "https://youtu.be/aqz-KE-bpKQ", "description": "Video de prueba examen 1"},
  {"video": "https://youtu.be/jNQXAC9IVRw", "description": "Video de prueba examen 2"}
]
```
 
Devuelve el código 201, igual que las rutas de `ProductService`.
 
- `Media`: modelo con el enlace (`video`) y la descripción (`description`).
- `MediaService`: publica la ruta `/media` y la documenta con Swagger.
- `MediaManager` / `MediaManagerImpl`: singleton que guarda la lista de vídeos.
 
Los vídeos se guardan en memoria, no en base de datos.

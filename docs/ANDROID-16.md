# Revisión para Android 16 (API 36) y anteriores

Revisión estática del APK 2.1. No sustituye la prueba en un TV.

| Punto | 2.0 | 2.1 |
|---|---|---|
| API objetivo | 33 | 36 |
| Tipo de servicio en primer plano (API 34) | Faltaba | `specialUse`, con permiso y motivo |
| Reinicio del servicio en segundo plano (API 31) | Podía cerrar la app | Se controla el rechazo |
| Botón Atrás (API 36) | Dejaría de llegar | `enableOnBackInvokedCallback="false"`, exclusión temporal |
| Lista de apps | `QUERY_ALL_PACKAGES` | `<queries>` limitado al lanzador |
| Copias entre equipos (API 31) | Sin reglas | Excluidas |
| Receptor de arranque | Exportado | Privado |
| Ícono y notificación | PNG | Adaptable y monocromo |
| Aviso previo de Accesibilidad | No | Pantalla de consentimiento |
| Margen seguro en TV | 32 dp | 48 dp |
| Firma | v1, v2, v3 | v1, v2, v3 |
| Páginas de 16 KB | Sin código nativo | Sin código nativo |

## Pendiente

- Probar en TV reales: Android 16 y al menos una versión anterior.
- Google Play pide un App Bundle (.aab), y formularios para Accesibilidad y `specialUse`. Este proyecto genera un APK.
- La exclusión del botón Atrás es temporal. Habrá que migrar a `OnBackInvokedCallback`.
- Android anuncia un permiso de red local para una versión posterior; el envío al home lab lo necesitará.

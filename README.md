# Mi Mesada

Aplicación Android educativa y completamente offline para que niños y adolescentes de 10 a 16 años registren ingresos, gastos, promesas de pago y metas de ahorro.

## Funciones incluidas

- Dashboard con saldo, resumen mensual, dinero por cobrar y ahorro.
- CRUD de ingresos, gastos, dinero por cobrar y metas.
- Aportes a metas con progreso visual.
- Historial unificado con filtros.
- Sección Aprende con consejos, historias, preguntas, desafíos y medallas.
- Onboarding con nombre de usuario.
- Configuración de moneda, modo educativo y borrado seguro de datos.
- Persistencia local con Room y preferencias con DataStore.
- Tema Material 3 claro y oscuro.
- Sin backend, login, publicidad, analíticas ni permisos de Internet.

## Cómo ejecutar

1. Abre esta carpeta en Android Studio.
2. Selecciona el JDK incluido con Android Studio (JDK 17 o superior).
3. Espera la sincronización de Gradle.
4. Inicia un emulador o conecta un dispositivo con Android 7.0/API 24 o superior.
5. Ejecuta la configuración `app`.

También puedes compilar desde una terminal:

```powershell
.\gradlew.bat assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura

- `data/local`: base Room, entidades y DAO.
- `data/preferences`: preferencias de usuario con DataStore.
- `data/repository`: operaciones de lectura y escritura.
- `domain/model`: modelos de resumen, historial, categorías y preferencias.
- `domain/usecase`: cálculos reactivos del dashboard y del historial.
- `ui/viewmodel`: ViewModels MVVM con corrutinas y Flow.
- `ui/navigation`: rutas, navegación inferior y mensajes globales.
- `ui/screens`: dashboard, Mi dinero, por cobrar, metas, historial, Aprende, configuración y onboarding.
- `ui/components`: tarjetas, campos monetarios, selector de fecha, diálogos y navegación inferior.
- `ui/theme`: colores y esquemas Material 3 para modo claro y oscuro.
- `utils`: formato de fechas y monedas.

## Cálculos

- Saldo disponible: ingresos totales − gastos totales − aportes a metas + deudas pagadas.
- Por cobrar: suma de deudas pendientes.
- Ahorrado: suma del monto actual de las metas.
- Resumen mensual: ingresos y gastos correspondientes al mes actual.

## Mejoras futuras

- PIN parental.
- Exportación de reportes PDF.
- Sincronización familiar opcional.
- Multiusuario para hermanos.
- Recordatorios de mesada.
- Gráficos mensuales y presupuestos por categoría.

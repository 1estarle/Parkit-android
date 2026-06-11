# Parkit - Aplicación Android

Aplicación Android nativa con Java para gestionar estacionamientos en tiempo real.

## ⚙️ Requisitos

- **Android Studio** 2022.1 o superior
- **JDK 11** o superior
- **Android 7.0 (API 24)** o superior
- **Gradle 7.4+**

## 📦 Instalación

### 1. Preparar el proyecto

El proyecto ya está estructurado y listo. Solo necesitas:

1. Abre Android Studio
2. Click en **File > Open** y selecciona la carpeta `ParkitApp`
3. Espera a que Gradle sincronice (puede tomar 2-3 minutos)

### 2. Configurar Google Maps API Key

1. Ve a [Google Cloud Console](https://console.cloud.google.com)
2. Crea un nuevo proyecto
3. Habilita la API de Google Maps
4. Crea una clave de API (Android)
5. Abre `AndroidManifest.xml` y reemplaza:
   ```xml
   android:value="YOUR_GOOGLE_MAPS_API_KEY_HERE"
   ```
   con tu clave de API

### 3. Compilar y ejecutar

```bash
# Compilar
./gradlew build

# Ejecutar en emulador o dispositivo
./gradlew installDebug
```

## 🏗️ Estructura del Proyecto

```
ParkitApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/parkit/
│   │   │   ├── activities/        # Pantallas (Activities)
│   │   │   ├── adapters/          # Adaptadores para RecyclerView
│   │   │   ├── models/            # Modelos de datos (POJOs)
│   │   │   ├── utils/             # Utilidades y helpers
│   │   │   └── context/           # Context/Contexto (futuro)
│   │   ├── res/
│   │   │   ├── layout/            # Layouts XML
│   │   │   ├── values/            # Strings, colors, styles
│   │   │   └── drawable/          # Drawables (iconos, fondos)
│   │   └── AndroidManifest.xml    # Configuración de la app
│   └── build.gradle               # Dependencias
└── build.gradle                   # Configuración global
```

## 📱 Pantallas Implementadas

### ✅ Completadas
- **SplashActivity**: Pantalla de bienvenida
- **LoginActivity**: Inicio de sesión
- **RegisterActivity**: Registro de usuarios
- **MainActivity**: Lista de estacionamientos
- **SpotDetailActivity**: Detalles del estacionamiento
- **BookingActivity**: Reserva de estacionamiento
- **ProfileActivity**: Perfil del usuario
- **MapActivity**: Mapa del estacionamiento
- **DashboardActivity**: Panel de arrendadores

## 🔧 Funcionalidades

### Autenticación
- ✅ Login/Registro de usuarios
- ✅ Almacenamiento seguro de sesión (SharedPreferences encriptadas)
- ✅ Roles de usuario (Cliente/Arrendador)

### Exploración
- ✅ Lista de estacionamientos
- ✅ Filtros por comuna
- ✅ Búsqueda por nombre/dirección
- ✅ Detalles del estacionamiento
- ✅ Galería de imágenes
- ✅ Calificaciones y reseñas
- ✅ Mapa interactivo

### Reservas
- ✅ Selector de fecha/hora entrada
- ✅ Selector de fecha/hora salida
- ✅ Cálculo automático de duración
- ✅ Cálculo de precio total
- ✅ Resumen de reserva

### Perfil
- ✅ Datos del usuario
- ✅ Avatar del usuario
- ✅ Rol de usuario
- ✅ Logout

## 📚 Dependencias Principales

```gradle
// AndroidX
androidx.appcompat:appcompat:1.6.1
androidx.constraintlayout:constraintlayout:2.1.4
androidx.recyclerview:recyclerview:1.3.0
com.google.android.material:material:1.9.0

// Networking
com.squareup.retrofit2:retrofit:2.9.0
com.squareup.retrofit2:converter-gson:2.9.0
com.squareup.okhttp3:okhttp:4.11.0

// Google Maps
com.google.android.gms:play-services-maps:18.2.0
com.google.android.gms:play-services-location:21.0.1

// Image Loading
com.github.bumptech.glide:glide:4.15.1

// Seguridad
androidx.security:security-crypto:1.1.0-alpha06

// Room Database
androidx.room:room-runtime:2.5.2
```

## 🎨 Temas y Colores

- **Primary**: #7c3aed (Violeta)
- **Secondary**: #06b6d4 (Cyan)
- **Background**: #0d0022 (Muy oscuro)
- **Surface**: #1e1040 (Oscuro)
- **Text Primary**: #ffffff (Blanco)
- **Text Secondary**: #d1d5db (Gris claro)

## 🔌 API Integration (Próximas versiones)

Se proporcionó la clase `ApiClient` con Retrofit para futuras integraciones:

```java
// Ejemplo de uso futuro
ParkitService service = ApiClient.createService(ParkitService.class);
service.getParkingSpots().enqueue(callback);
```

## 🧪 Datos de Prueba

La aplicación incluye datos simulados (MockData) para testing:

```java
List<ParkingSpot> spots = MockData.getParkingSpots();
```

5 espacios de estacionamiento de prueba incluidos:
- Parking Centro Ñuñoa
- Parking Providencia Mall
- Parking Las Condes Centro
- Parking Vitacura Residencial
- Parking Macul Shopping

## 📝 Notas Importantes

1. **Autenticación**: Actualmente simula login (reemplazar con API real)
2. **Reservas**: Guarda datos localmente (implementar sincronización con API)
3. **Imágenes**: Usa URLs externas (implementar carga desde servidor)
4. **Mapas**: Requiere Google Maps API Key válida
5. **Seguridad**: Implementar SSL pinning en producción

## 🚀 Próximas Mejoras

- [ ] Integración real con backend
- [ ] Implementar base de datos Room
- [ ] Notificaciones push
- [ ] Pagos in-app
- [ ] Historial de reservas
- [ ] Comentarios y reseñas
- [ ] Sistema de puntos/membresía
- [ ] Múltiples idiomas

## 💡 Tips de Desarrollo

### Agregar una nueva Activity

```java
// 1. Crear la clase
public class NewActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new);
    }
}

// 2. Agregar a AndroidManifest.xml
<activity android:name=".activities.NewActivity" android:exported="true" />

// 3. Crear layout en res/layout/activity_new.xml
```

### Hacer un llamado a API

```java
ParkitService service = ApiClient.createService(ParkitService.class);
service.getParkingSpots().enqueue(new Callback<List<ParkingSpot>>() {
    @Override
    public void onResponse(Call<List<ParkingSpot>> call, Response<List<ParkingSpot>> response) {
        if (response.isSuccessful()) {
            List<ParkingSpot> spots = response.body();
        }
    }

    @Override
    public void onFailure(Call<List<ParkingSpot>> call, Throwable t) {
        ToastUtil.showError(context, "Error: " + t.getMessage());
    }
});
```

## 📞 Soporte

Para problemas o preguntas:
1. Revisa los logs en Logcat
2. Verifica que todas las dependencias se descargaron
3. Limpia y reconstruye el proyecto: `./gradlew clean build`
4. Invalida caches: File > Invalidate Caches > Invalidate and Restart

## 📄 Licencia

Proyecto educativo - Uso libre para propósitos de desarrollo y aprendizaje.

---

**Hecho con ❤️ para Parkit**

# 📖 Guía de Desarrollo - Parkit Android

## Arquitectura y Estructura

### Patrón MVC + Utilities

```
Activities (Controllers)
    ↓
Models (Datos)
    ↓
Adapters (Views para RecyclerView)
    ↓
Utils (Lógica y helpers)
```

## Componentes Principales

### 1. **Activities** (Pantallas)

```
activities/
├── SplashActivity         # Pantalla inicial
├── LoginActivity          # Inicio de sesión
├── RegisterActivity       # Registro
├── MainActivity           # Lista principal
├── SpotDetailActivity     # Detalles
├── BookingActivity        # Reservas
├── ProfileActivity        # Perfil
├── MapActivity           # Mapas
└── DashboardActivity     # Panel arrendador
```

**Ciclo de vida de una Activity:**
```java
onCreate()       // Se crea la actividad
onStart()        // Se hace visible
onResume()       // Recibe input del usuario
onPause()        // Pierde el foco
onStop()         // Deja de ser visible
onDestroy()      // Se destruye
```

### 2. **Models** (Modelos de Datos)

```
models/
├── User.java            # Usuario
├── ParkingSpot.java     # Estacionamiento
└── Booking.java         # Reserva
```

**Anotaciones Gson:**
```java
@SerializedName("field_name")  // Para mapeo JSON
```

### 3. **Adapters** (para RecyclerView)

```
adapters/
├── ParkingSpotAdapter.java    # Lista de parkings
└── AmenityAdapter.java         # Amenities
```

**Estructura básica:**
```java
public class MyAdapter extends RecyclerView.Adapter<MyAdapter.ViewHolder> {
    
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflar el layout
    }
    
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        // Llenar datos
    }
    
    @Override
    public int getItemCount() {
        return data.size();
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        // Referencias a vistas
    }
}
```

### 4. **Utils** (Utilidades)

```
utils/
├── AuthManager.java      # Gestión de sesión/auth
├── ApiClient.java        # Cliente Retrofit
├── ToastUtil.java        # Mensajes Toast
└── MockData.java         # Datos de prueba
```

## Flujos Principales

### Flujo de Autenticación

```
1. Usuario abre app
2. SplashActivity verifica sesión
3. Si no hay sesión → LoginActivity
4. Si hay sesión → MainActivity
5. LoginActivity valida datos
6. AuthManager guarda sesión
7. Navigate a MainActivity
```

### Flujo de Visualización

```
1. MainActivity carga MockData
2. ParkingSpotAdapter muestra lista
3. Usuario selecciona un spot
4. Intent lleva a SpotDetailActivity
5. Muestra detalles + botón Reservar
```

### Flujo de Reserva

```
1. Usuario en SpotDetailActivity
2. Click en "Reservar" → BookingActivity
3. Selecciona fecha/hora entrada
4. Selecciona fecha/hora salida
5. Se calcula duración y precio
6. Click en "Confirmar"
7. Toast de éxito
8. Vuelve atrás
```

## Patrones Utilizados

### 1. **Intent para paso de datos**

```java
// Enviar
Intent intent = new Intent(CurrentActivity.this, NextActivity.class);
intent.putExtra("key", value);
startActivity(intent);

// Recibir
MyObject obj = (MyObject) getIntent().getSerializableExtra("key");
String value = getIntent().getStringExtra("key");
```

### 2. **SharedPreferences para almacenamiento**

```java
// Guardar
SharedPreferences prefs = context.getSharedPreferences("name", MODE_PRIVATE);
prefs.edit().putString("key", value).apply();

// Recuperar
String value = prefs.getString("key", "default");
```

### 3. **RecyclerView**

```java
// Setup
RecyclerView recycler = findViewById(R.id.recycler);
RecyclerView.LayoutManager manager = new LinearLayoutManager(this);
recycler.setLayoutManager(manager);

MyAdapter adapter = new MyAdapter(data);
recycler.setAdapter(adapter);

// Update
adapter.notifyDataSetChanged();
adapter.notifyItemChanged(position);
```

### 4. **Listeners/Callbacks**

```java
// Interface
interface OnItemClickListener {
    void onItemClick(MyObject item);
}

// En Adapter
public MyAdapter(List<MyObject> items, OnItemClickListener listener) {
    this.listener = listener;
}

// En ViewHolder
itemView.setOnClickListener(v -> listener.onItemClick(item));

// En Activity
MyAdapter adapter = new MyAdapter(items, item -> {
    // Handle click
});
```

## Mejores Prácticas

### 1. **Validación de Inputs**

```java
if (email.isEmpty()) {
    ToastUtil.showWarning(this, "Email requerido");
    return;
}

if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
    ToastUtil.showError(this, "Email inválido");
    return;
}
```

### 2. **Manejo de Null**

```java
if (user != null && user.isActive()) {
    // Safe operation
}
```

### 3. **Logging**

```java
Log.d("TAG", "Debug message");
Log.e("TAG", "Error message", exception);
```

### 4. **Thread Safety**

```java
// UI Thread
runOnUiThread(() -> {
    textView.setText("Updated");
});
```

## Integración API (Cuando sea necesario)

### Paso 1: Crear interfaz de servicio

```java
public interface ParkitService {
    @GET("parking-spots")
    Call<List<ParkingSpot>> getParkingSpots();
    
    @POST("bookings")
    Call<Booking> createBooking(@Body Booking booking);
    
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);
}
```

### Paso 2: Usar en Activity

```java
ParkitService service = ApiClient.createService(ParkitService.class);
service.getParkingSpots().enqueue(new Callback<List<ParkingSpot>>() {
    @Override
    public void onResponse(Call<List<ParkingSpot>> call, Response<List<ParkingSpot>> response) {
        if (response.isSuccessful()) {
            List<ParkingSpot> spots = response.body();
            adapter.updateData(spots);
        }
    }
    
    @Override
    public void onFailure(Call<List<ParkingSpot>> call, Throwable t) {
        Log.e("API", "Error", t);
        ToastUtil.showError(context, "Error al cargar datos");
    }
});
```

## Testing

### Test unitario

```java
@Test
public void testParkingSpotCalculations() {
    ParkingSpot spot = new ParkingSpot();
    spot.setPricePerMinute(500);
    
    int durationMinutes = 120;
    int expectedPrice = 60000;
    
    assertEquals(expectedPrice, durationMinutes * spot.getPricePerMinute());
}
```

### Test instrumental

```java
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
        new ActivityScenarioRule<>(MainActivity.class);
    
    @Test
    public void testActivityCreation() {
        // Activity fue creado exitosamente
    }
}
```

## Debugging

### AndroidStudio
1. **Breakpoints**: Click en el número de línea
2. **Logcat**: Filtrar logs por TAG
3. **Device Monitor**: Ver memoria y procesos
4. **Layout Inspector**: Inspeccionar vistas

### Adb
```bash
# Listar dispositivos
adb devices

# Instalar APK
adb install app.apk

# Ver logs
adb logcat

# Ejecutar comando
adb shell
```

## Recursos Útiles

### Documentación
- [Android Developers](https://developer.android.com)
- [Retrofit Docs](https://square.github.io/retrofit/)
- [Glide Docs](https://bumptech.github.io/glide/)

### Herramientas
- Android Studio
- Logcat (logs)
- Device Explorer (archivos)
- Layout Inspector (debugging UI)

## Common Issues & Solutions

### "ClassNotFoundException"
```
Problema: Clase no encontrada en runtime
Solución: Asegúrate de que está en AndroidManifest.xml
```

### "NullPointerException"
```
Problema: Acceso a objeto null
Solución: Añade null checks: if (obj != null) { ... }
```

### "Memory Leak"
```
Problema: Memoria no liberada
Solución: Cancela listeners en onDestroy()
```

### "ANR (Application Not Responding)"
```
Problema: La app se congela
Solución: Mueve operaciones pesadas a thread de fondo
```

---

## Checklist para Nueva Feature

- [ ] Crear Activity/Fragment
- [ ] Crear layout XML
- [ ] Agregar a AndroidManifest.xml
- [ ] Crear modelo si necesario
- [ ] Implementar lógica
- [ ] Agregar validaciones
- [ ] Testear en dispositivo
- [ ] Documentar cambios
- [ ] Hacer commit a git

---

¡Happy Coding! 🚀

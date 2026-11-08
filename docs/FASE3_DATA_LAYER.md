# Fase 3 — Capa de Datos (Data Layer) - IMPLEMENTADA

## Resumen de Implementación

Esta fase implementa la orquestación offline-first y mapeo de errores para la aplicación Simpsons Explorer.

## Estructura Implementada

### 1. DataSources (`:core:data`)

#### Interfaces
- **RemoteDataSource**: Contrato para obtener datos de la API
  - `getCharacters()`, `getCharacterById()`
  - `getEpisodes()`, `getEpisodeById()`

- **LocalDataSource**: Contrato para persistencia local (Room)
  - Operaciones CRUD para Characters y Episodes
  - Soporte para Flows reactivos
  - Gestión de favoritos

- **MemoryDataSource**: Contrato para caché en memoria
  - Almacenamiento temporal con LruCache
  - Keys específicas para characters/episodes

#### Implementaciones
- **RemoteDataSourceImpl**: Usa SimpsonsApiService (infra:network)
- **LocalDataSourceImpl**: Usa CharacterDao y EpisodeDao (infra:database)
- **MemoryDataSourceImpl**: Usa MemoryDataSource<String, Any> (infra:cache)

### 2. Repositories (`:core:data` → implementan interfaces en `:core:domain`)

#### CharacterRepositoryImpl
- **Estrategia offline-first para listas**:
  1. Emite datos de memoria inmediatamente (si existen)
  2. Emite datos locales de Room
  3. Intenta sincronizar con remoto
  4. Si éxito: actualiza local y memoria
  5. Si fallo: mantiene datos locales + emite error

- **Estrategia Memory → Local → Remote para detalle**:
  1. Busca en memoria (más rápido)
  2. Si no: busca en local
  3. Si no: busca en remoto y guarda en capas inferiores

- **Métodos**:
  - `getAllCharacters(): Flow<Result<List<Character>, DomainError>>`
  - `getCharacterById(id): Result<Character, DomainError>`
  - `getFavoriteCharacters(): Flow<Result<List<Character>, DomainError>>`
  - `updateFavoriteStatus(id, isFavorite): Result<Unit, DomainError>`
  - `syncCharacters(): Result<Unit, DomainError>`

#### EpisodeRepositoryImpl
- Misma estrategia que CharacterRepository
- Sin gestión de favoritos

### 3. Manejo de Errores

#### ErrorHandler.kt (ya existente, compatible)
```kotlin
Throwable.toDomainError() -> DomainError
- IOException → NetworkUnavailable
- HttpException(401) → Unauthorized
- HttpException(404) → NotFound
- HttpException(500) → ServerError
- Otros → Unknown
```

### 4. Inyección de Dependencias (Hilt)

#### Módulos Creados:
- **DataSourceModule**: Provee implementaciones de DataSources
- **RepositoryModule**: Provee implementaciones de Repositories
- **CacheModule**: Provee MemoryDataSource<String, Any>

### 5. Tests de Integración

#### CharacterRepositoryImplTest
- ✅ Emisión de datos desde memoria y local
- ✅ Estrategia Memory → Local → Remote
- ✅ Manejo de errores de red
- ✅ Sincronización manual
- ✅ Gestión de favoritos

#### EpisodeRepositoryImplTest
- ✅ Mismos casos de prueba para episodios

## Flujo de Datos Offline-First

```
UI Layer
    ↓ (solicita datos)
Repository
    ↓ (consulta capas en orden)
Memory Cache → Local DB → Remote API
    ↓ (si remoto tiene éxito)
Actualiza Local y Memory
    ↓
Emite datos actualizados
```

## Ventajas de la Arquitectura

1. **Resiliencia**: Funciona sin conexión usando datos locales
2. **Performance**: Caché en memoria para acceso instantáneo
3. **Reactividad**: Flows para actualizaciones automáticas
4. **Consistencia**: Railway Oriented Programming (Result<T, E>)
5. **Testabilidad**: Interfaces separadas permiten mocking

## Archivos Creados/Modificados

### Nuevos Archivos:
```
core/data/src/main/java/.../core/data/datasource/
├── RemoteDataSource.kt
├── LocalDataSource.kt
├── MemoryDataSource.kt
├── remote/RemoteDataSourceImpl.kt
├── local/LocalDataSourceImpl.kt
└── memory/MemoryDataSourceImpl.kt

core/data/src/main/java/.../core/data/di/
├── DataSourceModule.kt
└── RepositoryModule.kt

core/data/src/main/java/.../core/data/repository/
├── CharacterRepositoryImpl.kt
└── EpisodeRepositoryImpl.kt

core/domain/src/main/java/.../core/domain/repository/
├── CharacterRepository.kt
└── EpisodeRepository.kt

infra/cache/src/main/java/.../infra/cache/di/
└── CacheModule.kt

core/data/src/test/java/.../core/data/repository/
├── CharacterRepositoryImplTest.kt
└── EpisodeRepositoryImplTest.kt
```

### Modificados:
- `core/data/build.gradle.kts` - Agregadas dependencias
- `infra/cache/build.gradle.kts` - Agregada dependencia Hilt
- `gradle/libs.versions.toml` - Agregadas librerías de coroutines

## Próximos Pasos (Fase 4)

- Implementar Casos de Uso (UseCases) en :core:domain
- Crear ViewModels en feature modules
- Desarrollar UI con Jetpack Compose
- Implementar navegación

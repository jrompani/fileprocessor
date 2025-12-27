# Database Configuration Architecture

## Design Pattern: Abstract Factory + Strategy

Este proyecto usa **clases de configuración** que encapsulan toda la lógica específica de cada base de datos.

## Estructura

```
config/database/
├── DatabaseConfig.java           # Clase abstracta (Template)
├── H2DatabaseConfig.java          # Implementación para H2 (Default)
├── PostgreSQLDatabaseConfig.java  # Implementación para PostgreSQL
└── MySQLDatabaseConfig.java       # Implementación para MySQL (Template)
```

## ¿Cómo Funciona?

### 1. **Patrón Abstract Factory**
Cada clase de configuración es una "fábrica" que crea el `DataSource` apropiado.

### 2. **Patrón Strategy** 
Spring selecciona la estrategia (configuración) basándose en el perfil activo.

### 3. **Spring Profiles**
Los perfiles activan/desactivan configuraciones automáticamente.

## Agregar una Nueva Base de Datos

### Ejemplo: Agregar PostgreSQL

#### Paso 1: La clase YA existe
`PostgreSQLDatabaseConfig.java` ya está lista para usar.

#### Paso 2: Agregar dependencia en `build.gradle`
```gradle
dependencies {
    // Descomentar esta línea:
    runtimeOnly 'org.postgresql:postgresql'
}
```

#### Paso 3: Crear `application-postgresql.yml` (opcional)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/filesprocessor
    username: postgres
    password: tu_password
    hikari:
      maximum-pool-size: 20
```

#### Paso 4: Ejecutar con el perfil
```bash
./gradlew bootRun --args='--spring.profiles.active=postgresql'
```

**¡Eso es todo!** Cero cambios en el código de negocio.

## Agregar Otra Base de Datos (ej: Oracle)

### Paso 1: Crear clase de configuración
```java
@Configuration
@Profile("oracle")
public class OracleDatabaseConfig extends DatabaseConfig {
    
    @Bean
    @Primary
    public DataSource dataSource() {
        return createDataSource();
    }
    
    @Override
    protected DataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:oracle:thin:@localhost:1521:xe");
        config.setDriverClassName("oracle.jdbc.OracleDriver");
        config.setUsername("system");
        config.setPassword("oracle");
        return new HikariDataSource(config);
    }
    
    @Override
    protected String getDialect() {
        return "org.hibernate.dialect.OracleDialect";
    }
}
```

### Paso 2: Agregar dependencia
```gradle
runtimeOnly 'com.oracle.database.jdbc:ojdbc8'
```

### Paso 3: Usar
```bash
./gradlew bootRun --args='--spring.profiles.active=oracle'
```

## Ventajas de Este Diseño

### ✅ Sin Cambios de Código
- El código de negocio (`ProcessService`, `ProcessRepository`) no cambia
- Solo agregamos/activamos configuraciones

### ✅ Type-Safe Configuration
- Todo en Java, no solo en YAML
- El IDE autocompleta y detecta errores
- Refactoring seguro

### ✅ Extensibilidad
- Agregar BD = Crear 1 clase + Agregar dependencia
- No modificamos código existente (Open/Closed Principle)

### ✅ Testeable
- Cada configuración se puede probar independientemente
- Tests con H2, producción con PostgreSQL

### ✅ Documentación en Código
- JavaDoc explica cuándo usar cada BD
- Ejemplos de configuración incluidos

## Perfiles Disponibles

| Perfil       | Base de Datos | Estado  | Uso              |
|--------------|---------------|---------|------------------|
| `default`/`h2` | H2 (memoria) | ✅ Activo | Dev/Testing     |
| `postgresql` | PostgreSQL    | ✅ Listo | Producción       |
| `mysql`      | MySQL         | 📝 Template | Opcional     |

## Switching en Runtime

```bash
# Desarrollo (H2)
export SPRING_PROFILES_ACTIVE=h2
./gradlew bootRun

# Producción (PostgreSQL)
export SPRING_PROFILES_ACTIVE=postgresql
./gradlew bootRun

# Con argumentos
./gradlew bootRun --args='--spring.profiles.active=postgresql'
```

## Patrón vs Configuración Simple

### ❌ Enfoque Simple (Sin Patrón)
```yaml
# Tienes que cambiar application.yml manualmente
spring:
  datasource:
    url: jdbc:postgresql://... # cambiar aquí
```

### ✅ Enfoque con Patrón
```java
// Solo activas un perfil, la clase correcta se carga automáticamente
@Profile("postgresql")
public class PostgreSQLDatabaseConfig { ... }
```

## Conclusión

Este diseño permite:
1. **Agregar bases de datos creando solo UNA clase**
2. **Cambiar BD con un parámetro de línea de comandos**
3. **Cero impacto en código de negocio**
4. **Configuración type-safe en Java**

Es el mismo patrón que usamos para `FileProcessor` (Strategy) pero aplicado a configuración de base de datos!

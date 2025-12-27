# Validation Pattern Documentation

## Bean Validation (Jakarta Validation)

Este proyecto usa **Bean Validation** para validar entradas de forma declarativa.

## Patrón Implementado

### **Validation Pattern + Fail-Fast Pattern**

Las validaciones se ejecutan **antes** de que el código de negocio se ejecute,
garantizando que los datos siempre sean válidos.

## Arquitectura

```
Request → @Valid → Validator → Controller → Service
            ↓ (if invalid)
        Exception Handler → Error Response
```

## Validaciones Estándar Implementadas

### StartProcessRequest
```java
public record StartProcessRequest(
    @NotNull(message = "File type is required")
    FileType fileType,
    
    @NotBlank(message = "Input folder path is required")
    @Size(min = 1, max = 500)
    @Pattern(regexp = "^[^<>:|?*]*$", message = "Invalid characters")
    String inputFolder
) {}
```

### Validaciones Disponibles

| Anotación | Uso | Ejemplo |
|-----------|-----|---------|
| `@NotNull` | Campo no puede ser null | `@NotNull UUID id` |
| `@NotBlank` | String no vacío | `@NotBlank String name` |
| `@NotEmpty` | Collection no vacía | `@NotEmpty List items` |
| `@Size` | Longitud min/max | `@Size(min=1, max=100)` |
| `@Min` / `@Max` | Valor numérico | `@Min(1) @Max(100)` |
| `@Email` | Email válido | `@Email String email` |
| `@Pattern` | Regex | `@Pattern(regexp="...")` |
| `@Positive` | Número > 0 | `@Positive int count` |
| `@Future` | Fecha futura | `@Future LocalDate date` |

## Validación Personalizada

### Ejemplo: @ValidPath

```java
// 1. Definir anotación
@Constraint(validatedBy = PathValidator.class)
public @interface ValidPath {
    String message() default "Invalid path";
    boolean checkExists() default false;
}

// 2. Implementar validator
public class PathValidator implements ConstraintValidator<ValidPath, String> {
    @Override
    public boolean isValid(String path, ConstraintValidatorContext context) {
        // Lógica de validación
    }
}

// 3. Usar en DTO
public record Request(
    @ValidPath(checkExists = true)
    String folderPath
) {}
```

## Manejo de Errores

### GlobalExceptionHandler

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String, String>> handleValidation(
    MethodArgumentNotValidException ex) {
    
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getAllErrors().forEach(error -> {
        String field = ((FieldError) error).getField();
        String message = error.getDefaultMessage();
        errors.put(field, message);
    });
    
    return ResponseEntity.badRequest().body(errors);
}
```

### Respuesta de Error

```json
{
  "fileType": "File type is required",
  "inputFolder": "Input folder path is required"
}
```

## Integración con Swagger

Las validaciones aparecen automáticamente en Swagger UI:

```
fileType*    string    (required)
inputFolder* string    (required, minLength: 1, maxLength: 500, pattern: ^[^<>:|?*]*$)
```

## Validación en Múltiples Niveles

### 1. DTO Level (Declarativo)
```java
public record StartProcessRequest(
    @NotNull FileType fileType,
    @NotBlank String inputFolder
) {}
```

### 2. Service Level (Lógica de Negocio)
```java
public void start(StartProcessRequest request) {
    // Validaciones de negocio
    if (!Files.exists(Path.of(request.inputFolder()))) {
        throw new InvalidRequestException("Folder not found");
    }
}
```

### 3. Database Level (Constraints)
```java
@Entity
public class ProcessEntity {
    @Column(nullable = false)
    private ProcessStatus status;
}
```

## Grupos de Validación

Para validaciones condicionales:

```java
// Definir grupos
public interface OnCreate {}
public interface OnUpdate {}

// Usar en DTO
public record MyRequest(
    @Null(groups = OnCreate.class)
    @NotNull(groups = OnUpdate.class)
    UUID id,
    
    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    String name
) {}

// Activar en controller
@PostMapping
public Response create(@Validated(OnCreate.class) @RequestBody MyRequest req) {}

@PutMapping
public Response update(@Validated(OnUpdate.class) @RequestBody MyRequest req) {}
```

## Testing

```java
@Test
void shouldRejectInvalidRequest() {
    StartProcessRequest request = new StartProcessRequest(null, "");
    
    Set<ConstraintViolation<StartProcessRequest>> violations = 
        validator.validate(request);
    
    assertThat(violations).hasSize(2);
}
```

## Ventajas del Patrón

### ✅ Declarativo
- Validaciones visibles en el DTO
- Fácil de entender qué se valida

### ✅ Reutilizable
- Mismas validaciones en múltiples endpoints
- Validadores custom reusables

### ✅ Fail-Fast
- Errores detectados antes de procesar
- Ahorra recursos

### ✅ Self-Documenting
- Swagger muestra validaciones automáticamente
- Desarrolladores frontend saben qué enviar

### ✅ Consistente
- Formato de error uniforme
- Misma lógica en todo el API

## Mejores Prácticas

1. **Usar mensajes descriptivos**
   ```java
   @NotBlank(message = "El nombre del archivo es requerido")
   ```

2. **Validar en el DTO, no en el controller**
   ```java
   // ✅ Bueno
   public record Request(@NotNull String name) {}
   
   // ❌ Malo
   if (request.name() == null) throw new Exception();
   ```

3. **Combinar validaciones**
   ```java
   @NotBlank
   @Size(min = 3, max = 50)
   @Pattern(regexp = "^[a-zA-Z0-9_-]+$")
   String username
   ```

4. **Crear validadores custom cuando sea necesario**
   ```java
   @ValidPath(checkExists = true, mustBeDirectory = true)
   String folderPath
   ```

## Ejemplos de Uso

### Request Válido
```bash
curl -X POST http://localhost:8080/process/start \
  -H "Content-Type: application/json" \
  -d '{
    "fileType": "TXT",
    "inputFolder": "input"
  }'
```

### Request Inválido
```bash
curl -X POST http://localhost:8080/process/start \
  -H "Content-Type: application/json" \
  -d '{
    "fileType": null,
    "inputFolder": ""
  }'

# Respuesta:
{
  "fileType": "File type is required",
  "inputFolder": "Input folder path is required"
}
```

## Conclusión

Las validaciones declarativas con Bean Validation proporcionan:
- ✅ Código más limpio
- ✅ Validaciones consistentes
- ✅ Mejor documentación
- ✅ Menos bugs
- ✅ Mejor experiencia de desarrollo

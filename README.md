# API de empleados

Una API REST desarrollada con Java 21 y Spring Boot para administrar empleados. Los datos de los empleados se almacenan en una base de datos H2 integrada.

## Ejecución

Si no se establece `EMPLOYEES_API_TOKEN`, la aplicación genera un token temporal al iniciarse y lo muestra en la consola de Spring Boot. Ese token solo es válido durante la ejecución actual.

Para conservar el mismo token después de reiniciar la aplicación, establécelo en PowerShell antes de iniciarla:

```powershell
$env:EMPLOYEES_API_TOKEN = [guid]::NewGuid().ToString("N")
.\mvnw.cmd spring-boot:run
```

Ten a mano el token configurado para realizar solicitudes a la API.

La base de datos está en memoria y se vuelve a crear cuando se detiene la aplicación. Ejecuta las pruebas con:

```shell
.\mvnw.cmd test
```

## Pipeline de Jenkins y ejecución local

El `Jenkinsfile` ejecuta `mvnw clean verify` y archiva el archivo JAR ejecutable. En Jenkins, crea un trabajo de tipo **Pipeline**, selecciona **Pipeline script from SCM**, configura el repositorio y la rama de GitHub, y establece **Script Path** en `Jenkinsfile`. El agente de Jenkins debe tener Java 21 disponible.

Cuando la compilación termine correctamente, descarga el JAR desde la sección **Artifacts** de la compilación. Para ejecutarlo localmente, cópialo a una carpeta como `C:\apps\empleados`, abre PowerShell en esa ubicación y ejecuta:

```powershell
java -jar .\empleados-0.0.1-SNAPSHOT.jar
```

La API estará disponible en `http://localhost:8080`. Si no se estableció `EMPLOYEES_API_TOKEN`, copia el token temporal que aparece en la consola de Spring Boot y úsalo como ****** en Postman. H2 está en memoria, por lo que sus datos se pierden cuando se detiene el proceso.

## Uso de la API

Todos los endpoints comienzan con `/employees`. La creación acepta un objeto de empleado o un arreglo de objetos de empleado. Si se omite `active` al crear un empleado, su valor predeterminado es `true`. `dateOfBirth` usa el formato `dd-MM-yyyy`.

Todos los endpoints de `/employees` requieren el encabezado `Authorization: ******`. El token se obtiene de `EMPLOYEES_API_TOKEN` o se genera temporalmente si esa variable no está definida; no se almacena en el control de versiones. Swagger UI ofrece un control **Authorize** para introducir el mismo token. La consola de H2, la documentación OpenAPI y el endpoint de estado de salud siguen siendo accesibles sin este token de API durante el desarrollo local. En producción, configura `EMPLOYEES_API_TOKEN` mediante un mecanismo seguro en lugar de registrar un token generado.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/employees` | Listar empleados |
| GET | `/employees/{id}` | Obtener un empleado |
| POST | `/employees` | Crear uno o más empleados |
| PUT | `/employees/{id}` | Actualizar los campos proporcionados del empleado |
| DELETE | `/employees/{id}` | Eliminar un empleado |
| GET | `/employees/search?name={name}` | Buscar coincidencias parciales en los campos de nombre, sin distinguir entre mayúsculas y minúsculas |

La documentación interactiva de la API está disponible en `/swagger-ui.html`; el documento OpenAPI está en `/v3/api-docs`. La comprobación de estado está disponible en `/actuator/health`.

### Ejemplo de solicitud

```json
{
  "firstName": "Ana",
  "secondName": "Maria",
  "paternalLastName": "Lopez",
  "maternalLastName": "Garcia",
  "age": 35,
  "sex": "FEMALE",
  "dateOfBirth": "15-05-1990",
  "position": "Analyst"
}
```

La API devuelve los errores de validación en formato JSON mediante un arreglo `fieldErrors`. Los datos de los empleados contienen información personal; configura autenticación, autorización, TLS y una base de datos de producción antes de exponer el servicio fuera de un entorno local confiable.

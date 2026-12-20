# 🧠 Evaluación Final Transversal – Desarrollo Orientado a Objetos I 

## 👤 Autor del proyecto 
- **Nombre completo:** Fernando Maturana Arquero 
- **Carrera:** Analista Programador Computacional 
- **Sede:** Online

- ## 📘 Descripción general del sistema
Este proyecto corresponde a la Evaluación Final Transversal de la asignatura **Desarrollo Orientado a Objetos I**. Se trata de un prototipo de software modular desarrollado en **Java** para la agencia de turismo **Llanquihue Tour**, ubicada en la Región de Los Lagos.

El sistema permite modelar y gestionar las entidades clave del negocio —**clientes, guías, proveedores, productos turísticos, paquetes y reservas**— aplicando los principios fundamentales de la Programación Orientada a Objetos: **encapsulamiento, composición, herencia, polimorfismo e interfaces**. La solución está organizada en paquetes, utiliza archivos `.txt` como fuente de datos y cuenta con una interfaz gráfica (Swing) que permite registrar, consultar, filtrar y eliminar registros de forma centralizada.

El objetivo es entregar una base técnica reutilizable y escalable que permita digitalizar progresivamente los procesos administrativos y operativos de la agencia, reduciendo la duplicidad de información y los errores derivados de la gestión manual.

---
## Estructura general del proyecto
```plaintext
src/java/
├── app/          #Clase Principal 
│ ├── Main.java
│ ├── Graficos.java
├── model/        # Clases de dominio 
│ ├── Persoma.java
│ ├── Cliente.java
│ ├── Guia.java
│ ├── Proveedor.java
│ ├── Direccion.java
│ ├── Rut.java
│ ├── Producto.java
│ ├── PaqueteTuristico.java
│ └── Reserva.java
├── data/         # Carga, guarda y gestiona datos
│ └── GestorDatos.java
├── interfaces/   # Interfaz Registrable (contrato común)
│ └── Registrable.java
├── util/         # Excepciones personalizadas
├── DatoDuplicadoExcetion.java
├── DatoInvalidoExcetion.java
└── RutInvalidoException.java

````
## Principios de POO aplicados

- **Encapsulamiento:** atributos `private` con getters y setters; validaciones en los setters de correo y teléfono.
- **Composición:** `Persona` contiene `Rut` y `Direccion`; `PaqueteTuristico` contiene una lista de `Producto`; `Reserva` contiene `Cliente` y `PaqueteTuristico`.
- **Herencia:** `Cliente`, `Guia` y `Proveedor` extienden de `Persona`.
- **Polimorfismo:** lista polimórfica `List<Registrable>` en `GestorDatos.getTodos()`; uso de `instanceof` en los renderers de la interfaz gráfica.
- **Interfaces:** `Registrable` es implementada por `Persona`, `Producto`, `PaqueteTuristico` y `Reserva`.
- **Sobrescritura y sobrecarga:** `@Override` en `toString()`, `mostrarDatos()` y `registrar()`; sobrecarga de métodos de búsqueda y filtrado en `GestorDatos`.
- **Excepciones personalizadas:** validación de RUT, correo, teléfono y duplicidad de personas.

---

## Funcionalidades del sistema

1. **Registro de personas:** alta de clientes, guías y proveedores con validación de RUT, correo, teléfono y unicidad.
2. **Gestión de productos turísticos:** creación y listado de productos con tipo, precio y duración.
3. **Gestión de paquetes:** creación de paquetes que agrupan productos y cálculo automático del precio total.
4. **Gestión de reservas:** asociación de cliente y paquete, con fecha, estado y forma de pago.
5. **Visualización y filtrado:** panel de registros actuales con filtro de texto libre.
6. **Eliminación controlada:** eliminación de entidades con validación de integridad referencial (no se eliminan clientes o paquetes con reservas asociadas).
7. **Persistencia:** carga y guardado automático en archivos `.txt` dentro de `main/resources`.

---

## ⚙️ Instrucciones para clonar y ejecutar el proyecto
1. Clona el repositorio desde GitHub:

```bash
git clone https://github.com/Matulink/LlanquihueTourEFT.git
```

2. Abre el proyecto en IntelliJ IDEA.

3. Verifica que los archivos `.txt` estén correctamente ubicados.

4. Ejecuta el archivo `Main.java` desde el paquete `app`.

5. Sigue las instrucciones en consola o en la interfaz gráfica (si corresponde).


---
**Repositorio GitHub:**  https://github.com/Matulink/LlanquihueTourEFT.git
**Fecha de entrega:**  20/12/2026

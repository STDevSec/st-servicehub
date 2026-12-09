# Crear una solicitud

Doña Lupita no acepta comandas vacías, y el sistema de soporte no acepta solicitudes sin título.

**Tu tarea:** completa `crearSolicitud` en `starter/Solicitudes.java`.

- Con título: se guarda.
- Sin título (`null`, vacío o puros espacios): lanza `IllegalArgumentException` y no guarda nada.

```bash
cd starter
java Pruebas.java
```

Aquí las pruebas **fallan** al principio. Tu código debe hacerlas pasar.

**Listo cuando:** todas pasan y la revisión del título está en su propio método.

<details><summary>Pista 1</summary>

Primero revisa. Después guarda.

</details>

<details><summary>Pista 2</summary>

`titulo.isBlank()` detecta un texto vacío o con puros espacios. Antes comprueba que no sea `null`.

</details>

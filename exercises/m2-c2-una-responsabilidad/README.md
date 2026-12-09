# Una responsabilidad

`Caja` suma los precios y también escribe el ticket. Si cambia el diseño del ticket, hay que tocar el código que cobra.

**Tu tarea:** separa esos dos trabajos sin cambiar el resultado.

1. Crea `Cuenta.java`, que solo suma.
2. Crea `Ticket.java`, que solo escribe el texto.
3. Deja que `Caja` los coordine. No cambies `cobrar`: las pruebas lo usan.

Ejecuta las pruebas después de **cada** paso:

```bash
cd starter
java Pruebas.java
```

**Listo cuando:** puedes cambiar el texto del ticket sin abrir `Cuenta.java`.

<details><summary>Pista</summary>

Empieza por mover solo la suma a `Cuenta.sumar(precios)`. Prueba. Después sigue con el ticket.

</details>

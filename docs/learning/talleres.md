# Ramas para talleres

| Rama | Qué contiene | Quién la cambia |
|---|---|---|
| `main` | El proyecto completo y funcionando, como referencia | Instructor, con Pull Request |
| `base` | Punto de partida limpio: carpetas, guías y ejercicios, sin código de los servicios | Instructor, con Pull Request |
| `taller/<fecha>-<grupo>` | El trabajo de un grupo | El grupo, con Pull Request |
| `alumno/<nombre>/<tema>` | El trabajo de una persona | Esa persona |

```text
main   (referencia terminada)
base   (limpia)
 └── taller/2027-01-grupo-a
      ├── alumno/ana/crear-ticket
      └── alumno/luis/listar-clientes
```

El trabajo de un taller **nunca se integra en `main` ni en `base`**. Así la referencia no se sobrescribe y el siguiente grupo empieza limpio.

## Instructor: abrir un taller

```bash
git fetch origin
git switch --no-track -c taller/2027-01-grupo-a origin/base
git push -u origin taller/2027-01-grupo-a
```

## Alumno: empezar

Si no tienes permiso para subir ramas, haz primero un *fork* que incluya todas las ramas.

```bash
git fetch origin
git switch --no-track -c alumno/ana/crear-ticket origin/taller/2027-01-grupo-a
# trabaja y haz commits
git push -u origin alumno/ana/crear-ticket
```

Al abrir el Pull Request, cambia la rama de destino (**base branch**) a la de **tu taller**. GitHub propone `main` por defecto.

En un taller, estas reglas sustituyen a los nombres de rama y al destino `main` que indica [CONTRIBUTING.md](../../CONTRIBUTING.md). Lo demás sigue igual: spec, pruebas, revisión y sin secretos.

## Ver la referencia sin mezclarla

```bash
git diff origin/taller/2027-01-grupo-a origin/main -- services/ticket-service
```

Inténtalo primero. La referencia es una forma de resolverlo, no la única.

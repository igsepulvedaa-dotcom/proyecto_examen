# Guía fácil: subir la versión corregida a GitHub sin perder los commits

Repositorio del equipo: `https://github.com/igsepulvedaa-dotcom/proyecto_examen`

## A. Antes de hacer cambios

1. **No borres** tu repositorio ya clonado ni su carpeta `.git` (está oculta).
2. Haz una copia de seguridad de la carpeta que utilizas actualmente en IntelliJ.
3. Abre el repositorio **clonado de GitHub** (no el ZIP extraído) en IntelliJ.
4. Si el equipo ya hizo cambios nuevos en GitHub, ve a `Git → Pull` para sincronizar antes de empezar.
5. Crea una rama llamada `correccion-caso19` desde `main` (menú de ramas de arriba).

## B. Copiar el proyecto

6. Descomprime `VerdeUrbano_Caso19_LISTO_PARA_GITHUB.zip` en Descargas.
7. Abre la carpeta `VerdeUrbano` **dentro** del ZIP extraído.
8. Copia su contenido (`pom.xml`, `src`, `sql`, `docs`, `config`, `README.md`, `.gitignore`, etc.) **dentro de la carpeta del proyecto Maven en tu repositorio clonado**. Se trata de la carpeta que contiene `pom.xml` en GitHub. Si aún no hay `pom.xml`, suele ser la raíz de `proyecto_examen`.
9. Elige **reemplazar** los archivos antiguos correspondientes, siempre después de guardar la copia de seguridad. **Nunca reemplaces ni borres la carpeta oculta `.git`.**
10. Abre `config/bd.properties.example`, cópialo como `config/bd.properties` y ajusta tu usuario/contraseña de MySQL. `bd.properties` se ignora por Git y no debe subirse.
11. En phpMyAdmin ejecuta `sql/01_crear_bd_y_datos.sql`. Se utiliza la **base nueva** `verdeurbano_caso19`, para no perder los datos antiguos.
12. Selecciona **JDK 21**, recarga Maven y ejecuta `Launcher`. Antes de subir, prueba la búsqueda, las operaciones CRUD, R2/I2 y los dos precios oficiales.

## C. Guardar el trabajo en GitHub desde IntelliJ

13. Abre `Git → Commit` (o `Alt+0` / `Ctrl+K`, según versión).
14. Selecciona **los archivos fuente, FXML, CSS, SQL, MER y documentación** modificados. No selecciones `target`, `.idea`, contraseñas ni archivos privados.
15. Escribe un mensaje descriptivo, por ejemplo: `feat: adaptar VerdeUrbano al Caso 19 y validar R2 I2`.
16. Presiona **Commit**. Después usa `Git → Push` (atajo `Ctrl+Shift+K`).
17. En GitHub busca la rama `correccion-caso19`, abre **Compare & pull request** y crea un Pull Request hacia `main`.
18. Revisen ambos el cambio y fusionen (**Merge pull request**) en `main`. Asegúrense de que quede el historial real de ambos miembros.
19. Regresa a IntelliJ, cambia a `main` y selecciona `Git → Pull` para actualizar la rama principal.

**Si ya existen cambios de tu compañero en la misma carpeta, no uses 'Force Push' ni borres los archivos por error.** Coordinen qué versión se debe conservar. Si hay un conflicto de archivos, revísenlo antes de fusionar.

## D. Preparar el ZIP final para AVA

20. Desde el Explorador de Windows, abre la carpeta de **tu repositorio clonado** (donde está la carpeta `.git` verdadera). Activa `Vista → Mostrar → Elementos ocultos`.
21. Asegúrate de que el código probado está en la rama `main` después de la fusión.
22. Haz una **copia del repositorio completo** en otra carpeta llamada, por ejemplo, `VerdeUrbano_PARA_AVA`. Trabaja solo sobre esa copia de entrega, no borres nada de tu proyecto original.
23. **En la copia para AVA**, elimina `config/bd.properties` (contraseña privada), las carpetas `target` y `.idea`, y cualquier archivo descargado innecesario. **NO borres `.git`**, ni los archivos Java, FXML, CSS, SQL o MER. Comprueba además que el historial de `.git` no contenga credenciales que alguien haya subido anteriormente.
24. Comprime la **copia limpia** en un ZIP. Ábrelo y comprueba que contenga `.git`, `src`, `pom.xml`, `sql`, `docs/MER.png` y `config/bd.properties.example`.
25. **Cada integrante** debe enviar por **mensaje individual de AVA** el mismo proyecto definitivo antes del **miércoles 9 de diciembre de 2026 a las 12:00**.

## Opción por terminal (solo si prefieres comandos)

Ejecuta estos comandos **dentro de tu repositorio clonado**, después de copiar el contenido del ZIP al proyecto:

```bash
git status
git switch -c correccion-caso19
git add .gitignore README.md GUIA_SUBIR_A_GITHUB_Y_AVA.md pom.xml src sql docs config/bd.properties.example
git commit -m "feat: corregir VerdeUrbano Caso 19 R2 I2"
git push -u origin correccion-caso19
```

Después, abre el repositorio web y fusiona la rama con un Pull Request. Estos comandos **no crean commits retroactivos de tu compañero**; solo guardan los cambios reales que realices desde tu propia cuenta.

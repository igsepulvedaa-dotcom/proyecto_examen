# Cómo instalar la base de datos (sin borrar la anterior)

1. Abre XAMPP, inicia **MySQL** y entra a `http://localhost/phpmyadmin`.
2. En la pestaña **SQL**, abre y ejecuta `sql/01_crear_bd_y_datos.sql`.
3. El script crea una base **nueva** llamada `verdeurbano_caso19` para proteger la base antigua `verdeurbano`.
4. Ejecuta `sql/02_consultas_verificacion.sql`. Debes obtener `$3.000` para `JAR-0001` y `$12.000` para `JAR-0002`.
5. En la carpeta `config` del proyecto, copia `bd.properties.example` y renómbralo `bd.properties`.
6. Si tu MySQL usa el puerto `3306` y usuario `root` sin contraseña, no necesitas cambiar los valores de ejemplo. Si tienes otra configuración, ajusta **solo tu archivo privado**.
7. Abre la carpeta `VerdeUrbano` en IntelliJ, selecciona **JDK 21**, recarga Maven y ejecuta `Launcher.java`.

**NO** ejecutes scripts antiguos que contengan `DROP TABLE` sobre tu base con datos reales.

Para la defensa, como el ZIP no debe incluir contraseñas, recuerda copiar el archivo de configuración nuevamente en el computador asignado. La contraseña nunca se incluye en GitHub ni se muestra en capturas.

La base anterior `verdeurbano` conserva sus registros. Si deseas migrarlos, haz una copia de seguridad y revisa los valores antiguos: códigos `SOL-*`, sistemas `Manual` y sectores de texto libre son incompatibles con el Caso 19 y necesitan una decisión de conversión, no una sustitución automática.

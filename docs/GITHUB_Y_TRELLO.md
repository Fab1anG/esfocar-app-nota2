# GitHub y Trello – pasos para la entrega

Requisito: crear el repositorio en GitHub **y añadir al profesor**, y crear el tablero en Trello **y añadir al profesor**.

## 1. Repositorio en GitHub

1. En github.com: **New repository** → nombre `esfocar-app` → *Private* (recomendado) → **sin** README ni .gitignore (ya vienen en el proyecto).
2. En la carpeta del proyecto:

```bash
git init
git add .
git commit -m "Proyecto base ESFOCAR: Material 3, login, registro y gestión de documentos"
git branch -M main
git remote add origin https://github.com/<tu-usuario>/esfocar-app.git
git push -u origin main
```

3. **Añadir al profesor:** repositorio → **Settings → Collaborators → Add people** → escribir su usuario de GitHub o correo → enviar invitación. (Si el repo es público basta con compartir el link, pero igual conviene invitarlo.)
4. Invitar también a tu compañero de equipo.
5. Comprobar la invitación en **Settings → Collaborators** (debe aparecer como *Pending* o *Collaborator*).

### Ramas sugeridas

```bash
git checkout -b feature/<nombre-de-la-tarea>
# ...trabajar y hacer commits...
git push -u origin feature/<nombre-de-la-tarea>
# abrir Pull Request hacia main en GitHub
```

## 2. Tablero en Trello

1. trello.com → **Crear tablero** → nombre `ESFOCAR – App móvil (Encargo Nota 2)`.
2. Crear las listas: **Backlog · Por hacer · En progreso · En revisión · Hecho**.
3. **Añadir al profesor:** botón **Compartir** (arriba a la derecha) → pegar su correo → enviar invitación (rol Miembro). Se puede también copiar el enlace de invitación.
4. Invitar también a tu compañero.
5. Crear las tarjetas de abajo (puedes copiar y pegar los títulos).

### Tarjetas sugeridas (con checklist)

**Configuración**
- Crear proyecto Android con Compose y Material 3
- Configurar tema (colores verde/amarillo, modo oscuro)
- Crear repositorio GitHub y añadir al profesor
- Crear tablero Trello y añadir al profesor

**Autenticación**
- Vista de registro con validaciones
- Vista de inicio de sesión
- Vista de cierre de sesión
- Guardar usuarios y sesión en almacenamiento local

**Navegación y diseño**
- Menú lateral
- Barra superior e inferior
- Navegación entre pantallas con transiciones

**Documentos**
- Cargar documentos (PDF y Word)
- Visualizar documentos
- Eliminar documentos con confirmación

**Cierre**
- Animaciones
- Pruebas manuales en emulador
- README y preparación de la presentación

Sugerencia: mover a **Hecho** lo que ya está completo en el código (configuración, autenticación, navegación, documentos) y dejar en **Por hacer / En progreso** lo que falte (pruebas, presentación). Poner fechas de entrega y asignar cada tarjeta a un integrante.

### Etiquetas sugeridas
`UI` (azul) · `Datos` (verde) · `Navegación` (amarillo) · `Documentación` (gris) · `Bug` (rojo)

## 3. Antes de entregar

- [ ] El profesor aparece como colaborador en GitHub
- [ ] El profesor aparece como miembro del tablero de Trello
- [ ] El enlace al repositorio y al tablero están en el README o en la plataforma de entrega
- [ ] La app compila y corre en el emulador desde cero (`Build > Clean Project`, luego ▶)
- [ ] Hay al menos un commit por integrante

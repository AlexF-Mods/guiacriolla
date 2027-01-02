# Guía Criolla (`guiacriolla`)

Fabric, Minecraft 26.3, Java 25. Un libro que explica dentro del juego los mods del pack: qué hay, dónde sale y para qué sirve.

## Qué trae

- **La guía.** Clic derecho para abrirla. Tiene un índice y veintisiete capítulos, con los ítems de cada tema y los mitos, animales, comerciantes, vehículos y trenes dibujados en vivo.
- **Solo lo que tienes.** Un capítulo aparece si su mod está instalado; los demás no se ven.
- **Recetas a la vista.** Los mods del pack no desbloquean sus recetas por su cuenta, así que el libro de recetas del juego no las mostraba. Este mod las añade todas al entrar.
- **Cinco idiomas:** inglés y español de Colombia, México, España y Argentina.

Cada jugador recibe una guía la primera vez que entra, y solo esa vez. Si la pierde, se hace otra con un **libro** y **tinte amarillo**.

| Capítulo | Mod que hace falta |
|---|---|
| Primeros pasos | Ninguno |
| Máquinas de obra | `maquinaria` |
| Volar | `aerocriollo` |
| Ferretería | `ferreteria` |
| Armería | `armeria` |
| Tesoros y tumbas | `guacas` para el botín y `camposanto` para la tumba |
| Pesos y comercio, Encargos | `comerciocriollo` |
| Pueblos y caminos | `pueblocriollo` |
| Tu ciudad | `ciudadcriolla` |
| Vehículos | `garage` |
| Metro y cable | `metro` |
| Mitos y leyendas | `mitosyfauna` |
| Jefes y otros mundos | `otrosmundos` |
| Animales | `faunacriolla` |
| Animales del mundo | `faunamundial` |
| Seres de cuento | `otrosmundos` |
| Orden y carga | `todoenorden` para ordenar, `arriero` para cargar y `mochila` para las mochilas |
| Fotos | `fotocriolla` |
| El carriel | `carriel` |
| Cuidar la casa | `cerrojo` |
| Cultivos y comida | `gastronomia` |
| Música y picó | `musicacriolla` |
| Juegos | `juegoscriollos` |
| Tu casa | `homestead` o `puebloyparamo` |
| Martillos | `areatools` |
| Luz Criolla | `iris` en el cliente. El paquete es opcional |

## Controles

| Acción | Tecla |
|---|---|
| Pasar página | Flechas izquierda y derecha, Re Pág y Av Pág, rueda del ratón o las flechas del libro |
| Volver al índice | Retroceso o el botón Índice |
| Ver el nombre de un ítem | Pasar el ratón por encima |

El libro se vuelve a abrir en la página donde lo dejaste, mientras no cierres el juego.

## Instalación

Va en `mods/` junto a Fabric API, en el cliente y en el servidor.

## Ajustes

`config/guiacriolla.json`, en el servidor o en tu juego si juegas solo. Se crea al arrancar y los cambios se aplican al reiniciar.

| Clave | Por defecto | Qué hace |
|---|---|---|
| `giveGuideOnFirstJoin` | `true` | Da la guía a cada jugador la primera vez que entra |
| `unlockRecipes` | `true` | Añade las recetas del pack al libro de recetas |

## Añadir un capítulo desde otro mod

Cualquier mod o paquete de recursos puede poner el suyo en `assets/<mod>/guia/<nombre>.json`, sin depender de este:

```json
{
  "order": 200,
  "icon": "mimod:cosa",
  "title": "guia.mimod.titulo",
  "requires": ["mimod"],
  "entries": [
    {
      "title": "guia.mimod.tema",
      "text": "guia.mimod.tema.texto",
      "icons": ["mimod:cosa", "minecraft:stick"],
      "entity": "mimod:criatura",
      "zoom": 0.8,
      "requires": ["otromod"]
    }
  ]
}
```

`title` y `text` son claves de traducción. `icons`, `entity`, `zoom` y `requires` son opcionales. En el texto, `\n` cambia de línea y `\f` pasa de página. Un archivo dañado se avisa en el registro y se salta.

## Desarrollo

Los textos están en `tools/content.py`, y `tools/build_guide.py` genera los capítulos, los idiomas y las texturas. No edites esos archivos a mano.

```bash
python3 tools/build_guide.py
./gradlew test
```

## Licencia

CC0-1.0.

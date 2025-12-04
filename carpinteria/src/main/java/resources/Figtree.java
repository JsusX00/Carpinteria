package resources;

import java.awt.Font;
import java.io.IOException;
import java.io.InputStream;

public class Figtree {

    // Ruta de la fuente en el directorio de recursos

    /**
     * Carga la fuente personalizada con el estilo y tamaño especificados.
     *
     * @param style el estilo de la fuente (Font.PLAIN, Font.BOLD, Font.ITALIC)
     * @param size  el tamaño de la fuente
     * @return la fuente personalizada o null si no se pudo cargar
     */
    public static Font getCustomFont(int style, float size) {
        try (InputStream is = Figtree.class.getClassLoader().getResourceAsStream("resources/figfont.ttf")) {
            if (is != null) {
                // Cargar la fuente y aplicar estilo y tamaño
                Font font = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(style, size);
                return font;
            } else {
                System.err.println("No se encontró el archivo de fuente en resources/figfont.ttf");
            }
        } catch (Exception e) {
            System.err.println("Error al cargar la fuente personalizada: " + e.getMessage());
        }
        return null;
    }
}
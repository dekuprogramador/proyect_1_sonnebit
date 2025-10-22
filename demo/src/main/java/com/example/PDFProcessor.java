package com.example;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PDFProcessor {

    /**
     * Extrae todo el texto de un archivo PDF.
     */
    public static String extraerTexto(File file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            // Se puede usar PDFTextStripper para obtener el texto
            return new org.apache.pdfbox.text.PDFTextStripper().getText(document);
        }
    }

    /**
     * Genera una imagen (miniatura) de la primera página del PDF.
     * @param file El archivo PDF.
     * @param scale El factor de escala para la miniatura (ej: 0.25 para 25% del tamaño original).
     * @return Un objeto BufferedImage con la miniatura.
     * @throws IOException Si ocurre un error de lectura o renderizado.
     */
    public static BufferedImage generarMiniatura(File file, float scale) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            // La clase PDFRenderer se encarga de convertir páginas PDF a imágenes
            PDFRenderer renderer = new PDFRenderer(document);
            
            // Renderiza la página 0 (la primera página) a la escala dada
            return renderer.renderImage(0, scale);
        }
    }
}
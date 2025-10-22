package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage; // ⬅️ ¡ESTE ES EL IMPORT FALTANTE!

public class PDFThumbnailPanel extends JPanel {
    
    private final File pdfFile;
    private final JTextArea logArea;
    private final float SCALE = 0.2f; // Escala de la miniatura (20% del tamaño original)

    public PDFThumbnailPanel(File file, JTextArea logArea) throws IOException {
        this.pdfFile = file;
        this.logArea = logArea;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // 1. Generar la miniatura
        // Ahora BufferedImage está disponible
        BufferedImage image = PDFProcessor.generarMiniatura(file, SCALE); 
        JLabel imageLabel = new JLabel(new ImageIcon(image));
        
        // 2. Etiqueta para el nombre del archivo
        JLabel nameLabel = new JLabel(file.getName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        // 3. Agregar componentes
        add(imageLabel, BorderLayout.CENTER);
        add(nameLabel, BorderLayout.SOUTH);
        
        // 4. Agregar el Listener para el clic
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) { // Un solo clic
                    abrirVistaDetalle();
                }
            }
        });
    }
    
    private void abrirVistaDetalle() {
        logArea.append("\nAbriendo vista detallada para: " + pdfFile.getName() + "\n");
        try {
            // Extraer el contenido completo al hacer clic
            String content = PDFProcessor.extraerTexto(pdfFile);
            
            // Crear y mostrar la nueva ventana de detalles
            new DetailViewFrame(pdfFile.getName(), content);
            
        } catch (IOException e) {
            logArea.append("ERROR al extraer contenido para vista detallada: " + e.getMessage() + "\n");
        }
    }

    @Override
    public Dimension getPreferredSize() {
        // Establecer un tamaño fijo para la miniatura y el nombre
        return new Dimension(100, 150); 
    }
}
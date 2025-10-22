package com.example;

import javax.swing.*;
import java.awt.*;

public class DetailViewFrame extends JFrame {
    
    public DetailViewFrame(String filename, String content) {
        setTitle("Detalles de: " + filename);
        setSize(500, 600);
        setLayout(new BorderLayout());
        
        JTextArea contentArea = new JTextArea(content);
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(contentArea);
        
        // Agregar título al panel
        JLabel titleLabel = new JLabel("Contenido Extraído de: " + filename, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        setLocationRelativeTo(null); // Centrar en la pantalla
        setVisible(true);
    }
}
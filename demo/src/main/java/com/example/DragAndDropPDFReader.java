package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DragAndDropPDFReader extends JFrame {

    private JTextArea logArea;
    private JPanel previewPanel;
    
    // Lista para almacenar todos los archivos cargados (para acumulación)
    private final List<File> loadedPdfFiles = new ArrayList<>(); 

    public DragAndDropPDFReader() {
        setTitle("Lector de PDF por Drag and Drop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout(5, 5));

        // ⬅️ NUEVO: Panel de control superior con el botón
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton openButton = new JButton("Buscar PDF(s)");
        openButton.addActionListener(e -> openFileChooser()); // Asignar el listener al botón
        controlPanel.add(openButton);
        add(controlPanel, BorderLayout.SOUTH); // Colocar en la parte superior
        
        // --- Área de Miniaturas (Parte central superior) ---
        previewPanel = new JPanel();
        previewPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10)); 
        JScrollPane previewScrollPane = new JScrollPane(previewPanel);
        previewScrollPane.setPreferredSize(new Dimension(800, 250));
        
        // --- Área de Log (Parte central inferior) ---
        logArea = new JTextArea("Arrastra y suelta tus archivos PDF aquí, o usa el botón 'Buscar PDF(s)'.");
        logArea.setEditable(false);
        JScrollPane logScrollPane = new JScrollPane(logArea);

        // Asignar el DropTarget al panel de log para Drag and Drop
        new DropTarget(logArea, new FileDropHandler()); 
        
        // Dividir la ventana en dos secciones (Miniaturas y Log)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, previewScrollPane, logScrollPane);
        splitPane.setDividerLocation(250); 
        
        add(splitPane, BorderLayout.CENTER);
        
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DragAndDropPDFReader::new);
    }

    // --- NUEVO MÉTODO: JFileChooser ---
    
    private void openFileChooser() {
        JFileChooser fileChooser = new JFileChooser();
        // Permitir la selección de múltiples archivos
        fileChooser.setMultiSelectionEnabled(true); 
        fileChooser.setDialogTitle("Seleccionar Archivos PDF");
        
        // Opcional: Filtrar para mostrar solo archivos PDF
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".pdf");
            }

            @Override
            public String getDescription() {
                return "Archivos PDF (*.pdf)";
            }
        });

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();
            
            // Usar la misma lógica de confirmación y manejo que en el Drag and Drop
            if (selectedFiles.length > 0) {
                List<File> filesList = Arrays.asList(selectedFiles);
                handleConfirmationAndProcess(filesList);
            }
        }
    }

    // --- Lógica Común de Confirmación y Procesamiento ---
    
    private void handleConfirmationAndProcess(List<File> files) {
        // Contar cuántos son PDF (y no están ya cargados, aunque el filtro del JFileChooser ayuda)
        long pdfCount = files.stream()
            .filter(file -> file.getName().toLowerCase().endsWith(".pdf"))
            .count();
        
        if (pdfCount > 0) {
             int choice = JOptionPane.showConfirmDialog(
                this, 
                "¿Está seguro de procesar " + pdfCount + " archivos PDF?",
                "Confirmación de Proceso",
                JOptionPane.OK_CANCEL_OPTION
            );
            
            if (choice == JOptionPane.OK_OPTION) {
                handleDroppedFiles(files); 
            } else {
                logArea.append("\nProcesamiento cancelado por el usuario.\n");
            }
        } else {
            logArea.append("\nNo se seleccionaron archivos PDF válidos.\n");
        }
    }


    // --- Lógica de Procesamiento de Archivos (Mismo método, usado por D&D y JFileChooser) ---

    private void handleDroppedFiles(List<File> files) {
        // 1. Filtrar solo los archivos PDF que NO han sido cargados previamente
        List<File> newPdfFiles = files.stream()
            .filter(file -> file.getName().toLowerCase().endsWith(".pdf") && !loadedPdfFiles.contains(file))
            .collect(Collectors.toList());

        if (newPdfFiles.isEmpty()) {
            logArea.append("\nNo se encontraron nuevos archivos PDF válidos para procesar.\n");
            return;
        }

        logArea.append("\n\nProcesando y añadiendo " + newPdfFiles.size() + " nuevos archivos PDF...\n");
        
        // 2. Agregar los nuevos archivos a la lista de estado global
        loadedPdfFiles.addAll(newPdfFiles);
        
        // 3. Procesar y añadir solo las miniaturas de los archivos nuevos
        for (File file : newPdfFiles) {
            logArea.append("-----------------------------------------\n");
            logArea.append("Procesando PDF: " + file.getName() + "...\n");
            try {
                // Instanciar el panel de miniatura (llama a PDFProcessor.generarMiniatura)
                previewPanel.add(new PDFThumbnailPanel(file, logArea));
                logArea.append("  -> Miniatura generada y lista para previsualizar.\n");

            } catch (IOException e) {
                logArea.append("  -> ERROR al generar miniatura o leer PDF: " + e.getMessage() + "\n");
            }
        }
        
        // Forzar la actualización del layout del panel de miniaturas
        previewPanel.revalidate();
        previewPanel.repaint();
    }
    
    // --- Clase Interna para Manejar Drag and Drop (Ahora usa handleConfirmationAndProcess) ---

    private class FileDropHandler extends DropTargetAdapter {
        
        @Override
        public void drop(DropTargetDropEvent dtde) {
            dtde.acceptDrop(DnDConstants.ACTION_COPY);
            Transferable transferable = dtde.getTransferable();

            try {
                if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    
                    @SuppressWarnings("unchecked")
                    List<File> files = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                    
                    // Llamar a la nueva lógica común de confirmación
                    handleConfirmationAndProcess(files);
                    
                    dtde.dropComplete(true);
                    return;
                }
            } catch (Exception e) {
                logArea.append("Error en la operación Drag and Drop: " + e.getMessage() + "\n");
            }
            dtde.dropComplete(false);
        }
        
        @Override
        public void dragOver(DropTargetDragEvent dtde) {
            if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                dtde.acceptDrag(DnDConstants.ACTION_COPY);
            } else {
                dtde.rejectDrag();
            }
        }
    }
}
package com.cvut.koval;

import com.cvut.koval.core.ImageProcessor;
import com.cvut.koval.core.RLECodec;
import com.cvut.koval.io.ElseifWriter;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Main application class for the Else-if Lossy Encoding Image Format project.
 * Provides a Swing-based GUI for loading, compressing, and displaying images.
 */
public class Main extends JFrame {
    private JLabel originalImageLabel;
    private JLabel reconstructedImageLabel;
    private JLabel statusLabel;
    
    private BufferedImage originalImage;
    private BufferedImage reconstructedImage;
    private File currentElseifFile;
    
    public Main() {
        setTitle("Else-if Image Compression Tool");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        // Top panel with buttons
        JPanel topPanel = new JPanel();
        JButton loadButton = new JButton("Load Source Image");
        JButton saveButton = new JButton("Save as .elseif");
        JButton openButton = new JButton("Open .elseif");
        
        loadButton.addActionListener(e -> loadSourceImage());
        saveButton.addActionListener(e -> saveAsElseif());
        openButton.addActionListener(e -> openElseif());
        
        topPanel.add(loadButton);
        topPanel.add(saveButton);
        topPanel.add(openButton);
        
        // Center panel with image views
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        JPanel originalPanel = new JPanel(new BorderLayout());
        originalPanel.setBorder(BorderFactory.createTitledBorder("Original Image"));
        originalImageLabel = new JLabel("No image loaded", SwingConstants.CENTER);
        originalImageLabel.setPreferredSize(new Dimension(500, 500));
        originalPanel.add(new JScrollPane(originalImageLabel), BorderLayout.CENTER);
        
        JPanel reconstructedPanel = new JPanel(new BorderLayout());
        reconstructedPanel.setBorder(BorderFactory.createTitledBorder("Reconstructed Image"));
        reconstructedImageLabel = new JLabel("No image reconstructed", SwingConstants.CENTER);
        reconstructedImageLabel.setPreferredSize(new Dimension(500, 500));
        reconstructedPanel.add(new JScrollPane(reconstructedImageLabel), BorderLayout.CENTER);
        
        centerPanel.add(originalPanel);
        centerPanel.add(reconstructedPanel);
        
        // Bottom panel with status
        JPanel bottomPanel = new JPanel();
        statusLabel = new JLabel("Ready");
        bottomPanel.add(statusLabel);
        
        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadSourceImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "bmp"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                originalImage = ImageIO.read(file);
                
                if (originalImage != null) {
                    displayImage(originalImageLabel, originalImage);
                    long fileSize = file.length();
                    statusLabel.setText(String.format("Loaded: %s (%.2f KB)", 
                        file.getName(), fileSize / 1024.0));
                    
                    // Clear reconstructed image
                    reconstructedImageLabel.setIcon(null);
                    reconstructedImageLabel.setText("No image reconstructed");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to load image!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error loading image: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void saveAsElseif() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this, "Please load an image first!", 
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Else-if Image Format", "elseif"));
        fileChooser.setSelectedFile(new File("output.elseif"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".elseif")) {
                file = new File(file.getAbsolutePath() + ".elseif");
            }
            
            try {
                // Process and save image
                statusLabel.setText("Processing image...");
                
                ImageProcessor processor = new ImageProcessor(originalImage);
                byte[][] palette = processor.generatePalette();
                byte[] indices = processor.mapToPalette(palette);
                byte[] compressed = RLECodec.encode(indices);
                
                ElseifWriter.write(file, originalImage.getWidth(), originalImage.getHeight(), 
                    palette, compressed);
                
                currentElseifFile = file;
                long elseifSize = file.length();
                
                // Estimate original size (uncompressed RGB)
                long originalSize = originalImage.getWidth() * originalImage.getHeight() * 3;
                double ratio = (1.0 - (double) elseifSize / originalSize) * 100;
                
                statusLabel.setText(String.format(
                    "Saved: %s (%.2f KB) | Original RGB: %.2f KB | Reduced by: %.1f%%",
                    file.getName(), elseifSize / 1024.0, originalSize / 1024.0, ratio));
                
                // Immediately show reconstruction
                openElseifFile(file);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
    
    private void openElseif() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Else-if Image Format", "elseif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            openElseifFile(fileChooser.getSelectedFile());
        }
    }
    
    private void openElseifFile(File file) {
        try {
            ElseifWriter.ElseifData data = ElseifWriter.read(file);
            
            // Decompress RLE data
            byte[] indices = RLECodec.decode(data.compressedData);
            
            // Reconstruct image
            reconstructedImage = new BufferedImage(data.width, data.height, BufferedImage.TYPE_INT_RGB);
            
            int idx = 0;
            for (int y = 0; y < data.height; y++) {
                for (int x = 0; x < data.width; x++) {
                    int paletteIndex = indices[idx++] & 0xFF;
                    int r = data.palette[paletteIndex][0] & 0xFF;
                    int g = data.palette[paletteIndex][1] & 0xFF;
                    int b = data.palette[paletteIndex][2] & 0xFF;
                    int rgb = (r << 16) | (g << 8) | b;
                    reconstructedImage.setRGB(x, y, rgb);
                }
            }
            
            displayImage(reconstructedImageLabel, reconstructedImage);
            
            long fileSize = file.length();
            statusLabel.setText(String.format("Opened: %s (%.2f KB) | Dimensions: %dx%d",
                file.getName(), fileSize / 1024.0, data.width, data.height));
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void displayImage(JLabel label, BufferedImage image) {
        if (image == null) return;
        
        // Scale image to fit in display area while maintaining aspect ratio
        int maxWidth = 500;
        int maxHeight = 500;
        
        double scale = Math.min(
            (double) maxWidth / image.getWidth(),
            (double) maxHeight / image.getHeight()
        );
        
        if (scale < 1.0) {
            int scaledWidth = (int) (image.getWidth() * scale);
            int scaledHeight = (int) (image.getHeight() * scale);
            Image scaledImage = image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaledImage));
        } else {
            label.setIcon(new ImageIcon(image));
        }
        label.setText("");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}

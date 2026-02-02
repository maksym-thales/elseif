package com.cvut.koval.core;

import java.awt.image.BufferedImage;
import java.util.*;

/**
 * Handles image processing operations including:
 * - Extraction of RGB matrices from BufferedImage
 * - Median Cut color quantization to generate 256-color palette
 * - Mapping pixels to palette indices
 */
public class ImageProcessor {
    private final byte[] rMatrix;
    private final byte[] gMatrix;
    private final byte[] bMatrix;
    private final int width;
    private final int height;
    
    /**
     * Constructor extracts RGB values into separate matrices.
     * This satisfies the requirement for three distinct matrices (R, G, B).
     */
    public ImageProcessor(BufferedImage image) {
        this.width = image.getWidth();
        this.height = image.getHeight();
        int totalPixels = width * height;
        
        // Allocate three separate matrices for R, G, B
        this.rMatrix = new byte[totalPixels];
        this.gMatrix = new byte[totalPixels];
        this.bMatrix = new byte[totalPixels];
        
        // Extract pixel data into separate R, G, B arrays
        int idx = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                rMatrix[idx] = (byte) ((rgb >> 16) & 0xFF);
                gMatrix[idx] = (byte) ((rgb >> 8) & 0xFF);
                bMatrix[idx] = (byte) (rgb & 0xFF);
                idx++;
            }
        }
    }
    
    /**
     * Generates a 256-color palette using Median Cut algorithm.
     * Returns a 256x3 array where each entry is [R, G, B].
     */
    public byte[][] generatePalette() {
        // Collect all unique colors
        List<int[]> colors = new ArrayList<>();
        for (int i = 0; i < rMatrix.length; i++) {
            colors.add(new int[]{
                rMatrix[i] & 0xFF,
                gMatrix[i] & 0xFF,
                bMatrix[i] & 0xFF
            });
        }
        
        // Apply Median Cut to get 256 colors
        List<ColorBox> boxes = new ArrayList<>();
        boxes.add(new ColorBox(colors));
        
        // Split until we have 256 boxes
        while (boxes.size() < 256) {
            // Find the box with the largest range
            boxes.sort((a, b) -> Integer.compare(b.getRange(), a.getRange()));
            
            ColorBox largest = boxes.remove(0);
            ColorBox[] split = largest.split();
            
            if (split != null) {
                boxes.add(split[0]);
                boxes.add(split[1]);
            } else {
                // Can't split anymore
                boxes.add(largest);
                break;
            }
        }
        
        // Generate palette from boxes
        byte[][] palette = new byte[256][3];
        for (int i = 0; i < boxes.size() && i < 256; i++) {
            int[] avgColor = boxes.get(i).getAverageColor();
            palette[i][0] = (byte) avgColor[0];
            palette[i][1] = (byte) avgColor[1];
            palette[i][2] = (byte) avgColor[2];
        }
        
        // Fill remaining palette entries if we have fewer than 256 unique colors
        for (int i = boxes.size(); i < 256; i++) {
            palette[i][0] = 0;
            palette[i][1] = 0;
            palette[i][2] = 0;
        }
        
        return palette;
    }
    
    /**
     * Maps each pixel to the closest palette index.
     * Returns an array of palette indices (0-255).
     */
    public byte[] mapToPalette(byte[][] palette) {
        byte[] indices = new byte[rMatrix.length];
        
        for (int i = 0; i < rMatrix.length; i++) {
            int r = rMatrix[i] & 0xFF;
            int g = gMatrix[i] & 0xFF;
            int b = bMatrix[i] & 0xFF;
            
            indices[i] = (byte) findClosestPaletteIndex(r, g, b, palette);
        }
        
        return indices;
    }
    
    /**
     * Finds the closest palette entry using Euclidean distance in RGB space.
     */
    private int findClosestPaletteIndex(int r, int g, int b, byte[][] palette) {
        int closestIndex = 0;
        int minDistance = Integer.MAX_VALUE;
        
        for (int i = 0; i < palette.length; i++) {
            int pr = palette[i][0] & 0xFF;
            int pg = palette[i][1] & 0xFF;
            int pb = palette[i][2] & 0xFF;
            
            int dr = r - pr;
            int dg = g - pg;
            int db = b - pb;
            int distance = dr * dr + dg * dg + db * db;
            
            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        
        return closestIndex;
    }
    
    /**
     * Internal class representing a color box in the Median Cut algorithm.
     */
    private static class ColorBox {
        private List<int[]> colors;
        
        public ColorBox(List<int[]> colors) {
            this.colors = colors;
        }
        
        public int getRange() {
            if (colors.isEmpty()) return 0;
            
            int minR = 255, maxR = 0;
            int minG = 255, maxG = 0;
            int minB = 255, maxB = 0;
            
            for (int[] color : colors) {
                minR = Math.min(minR, color[0]);
                maxR = Math.max(maxR, color[0]);
                minG = Math.min(minG, color[1]);
                maxG = Math.max(maxG, color[1]);
                minB = Math.min(minB, color[2]);
                maxB = Math.max(maxB, color[2]);
            }
            
            int rangeR = maxR - minR;
            int rangeG = maxG - minG;
            int rangeB = maxB - minB;
            
            return Math.max(rangeR, Math.max(rangeG, rangeB));
        }
        
        public ColorBox[] split() {
            if (colors.size() <= 1) return null;
            
            // Determine which channel has the greatest range
            int minR = 255, maxR = 0;
            int minG = 255, maxG = 0;
            int minB = 255, maxB = 0;
            
            for (int[] color : colors) {
                minR = Math.min(minR, color[0]);
                maxR = Math.max(maxR, color[0]);
                minG = Math.min(minG, color[1]);
                maxG = Math.max(maxG, color[1]);
                minB = Math.min(minB, color[2]);
                maxB = Math.max(maxB, color[2]);
            }
            
            int rangeR = maxR - minR;
            int rangeG = maxG - minG;
            int rangeB = maxB - minB;
            
            // Sort by the channel with greatest range
            if (rangeR >= rangeG && rangeR >= rangeB) {
                colors.sort(Comparator.comparingInt(c -> c[0]));
            } else if (rangeG >= rangeR && rangeG >= rangeB) {
                colors.sort(Comparator.comparingInt(c -> c[1]));
            } else {
                colors.sort(Comparator.comparingInt(c -> c[2]));
            }
            
            // Split at median
            int median = colors.size() / 2;
            List<int[]> left = new ArrayList<>(colors.subList(0, median));
            List<int[]> right = new ArrayList<>(colors.subList(median, colors.size()));
            
            return new ColorBox[]{new ColorBox(left), new ColorBox(right)};
        }
        
        public int[] getAverageColor() {
            if (colors.isEmpty()) return new int[]{0, 0, 0};
            
            long sumR = 0, sumG = 0, sumB = 0;
            for (int[] color : colors) {
                sumR += color[0];
                sumG += color[1];
                sumB += color[2];
            }
            
            int count = colors.size();
            return new int[]{
                (int) (sumR / count),
                (int) (sumG / count),
                (int) (sumB / count)
            };
        }
    }
}

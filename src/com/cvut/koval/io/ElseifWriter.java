package com.cvut.koval.io;

import java.io.*;

/**
 * Handles reading and writing of .elseif binary files.
 * 
 * File Format:
 * - Magic Number (2 bytes): 0x45 0x49 (ASCII "EI" for Else-If)
 * - Width (4 bytes): Big Endian integer
 * - Height (4 bytes): Big Endian integer
 * - Palette (768 bytes): 256 entries of 3 bytes each (R, G, B)
 * - Compressed Data (variable): RLE-encoded palette indices
 */
public class ElseifWriter {
    
    private static final byte MAGIC_BYTE_1 = 0x45; // 'E'
    private static final byte MAGIC_BYTE_2 = 0x49; // 'I'
    
    /**
     * Writes image data to a .elseif file.
     */
    public static void write(File file, int width, int height, byte[][] palette, byte[] compressedData) 
            throws IOException {
        
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(file))) {
            // Write magic number
            dos.writeByte(MAGIC_BYTE_1);
            dos.writeByte(MAGIC_BYTE_2);
            
            // Write dimensions
            dos.writeInt(width);
            dos.writeInt(height);
            
            // Write palette (256 entries × 3 bytes = 768 bytes)
            for (int i = 0; i < 256; i++) {
                dos.writeByte(palette[i][0]);
                dos.writeByte(palette[i][1]);
                dos.writeByte(palette[i][2]);
            }
            
            // Write compressed data
            dos.write(compressedData);
        }
    }
    
    /**
     * Reads a .elseif file and returns the data.
     */
    public static ElseifData read(File file) throws IOException {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {
            // Read and verify magic number
            byte magic1 = dis.readByte();
            byte magic2 = dis.readByte();
            
            if (magic1 != MAGIC_BYTE_1 || magic2 != MAGIC_BYTE_2) {
                throw new IOException("Invalid file format: magic number mismatch");
            }
            
            // Read dimensions
            int width = dis.readInt();
            int height = dis.readInt();
            
            // Read palette
            byte[][] palette = new byte[256][3];
            for (int i = 0; i < 256; i++) {
                palette[i][0] = dis.readByte();
                palette[i][1] = dis.readByte();
                palette[i][2] = dis.readByte();
            }
            
            // Read compressed data
            ByteArrayOutputStream compressedDataStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = dis.read(buffer)) != -1) {
                compressedDataStream.write(buffer, 0, bytesRead);
            }
            byte[] compressedData = compressedDataStream.toByteArray();
            
            return new ElseifData(width, height, palette, compressedData);
        }
    }
    
    /**
     * Data class to hold decoded .elseif file contents.
     */
    public static class ElseifData {
        public final int width;
        public final int height;
        public final byte[][] palette;
        public final byte[] compressedData;
        
        public ElseifData(int width, int height, byte[][] palette, byte[] compressedData) {
            this.width = width;
            this.height = height;
            this.palette = palette;
            this.compressedData = compressedData;
        }
    }
}

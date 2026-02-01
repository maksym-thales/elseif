package com.cvut.koval.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Implements Run-Length Encoding (RLE) compression and decompression.
 * Format: [count][value] where count is the number of repetitions.
 */
public class RLECodec {
    
    /**
     * Encodes a byte array using Run-Length Encoding.
     * Format: For each run, write [count][value].
     * Count is stored as variable-length: if count < 255, use 1 byte, else use multiple segments.
     */
    public static byte[] encode(byte[] data) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }
        
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        
        int i = 0;
        while (i < data.length) {
            byte currentValue = data[i];
            int count = 1;
            
            // Count consecutive identical bytes
            while (i + count < data.length && data[i + count] == currentValue && count < 255) {
                count++;
            }
            
            // Write count and value
            output.write(count);
            output.write(currentValue & 0xFF);
            
            i += count;
        }
        
        return output.toByteArray();
    }
    
    /**
     * Decodes RLE-encoded data back to original byte array.
     */
    public static byte[] decode(byte[] encoded) {
        if (encoded == null || encoded.length == 0) {
            return new byte[0];
        }
        
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        
        for (int i = 0; i < encoded.length; i += 2) {
            if (i + 1 < encoded.length) {
                int count = encoded[i] & 0xFF;
                byte value = encoded[i + 1];
                
                // Write 'count' copies of 'value'
                for (int j = 0; j < count; j++) {
                    output.write(value);
                }
            }
        }
        
        return output.toByteArray();
    }
}

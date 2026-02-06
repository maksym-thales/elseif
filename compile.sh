#!/bin/bash
echo "Compiling Else-if Image Compression Tool..."

# Create bin directory if it doesn't exist
mkdir -p bin

# Compile all Java files
javac -d bin src/com/cvut/koval/*.java src/com/cvut/koval/core/*.java src/com/cvut/koval/io/*.java

if [ $? -eq 0 ]; then
    echo ""
    echo "Compilation successful!"
    echo "Run the application with: ./run.sh"
else
    echo ""
    echo "Compilation failed!"
fi

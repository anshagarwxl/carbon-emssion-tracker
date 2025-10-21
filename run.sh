#!/bin/bash

# Compile the Java application
echo "Compiling Java application..."
javac -cp "lib/*:src" -d out $(find src -name "*.java")

# Check if compilation was successful
if [ $? -eq 0 ]; then
    echo "Compilation successful. Running the application..."
    # Run the application starting from Login
    java -cp "lib/*:out" Gui.Login
else
    echo "Compilation failed. Please check for errors."
fi

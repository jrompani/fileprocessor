#!/bin/bash
# Quick Docker build and run script for Linux/Mac

echo "========================================"
echo "Building Files Processor Docker Image"
echo "========================================"
echo ""

docker build -t files-processor-kinetic:latest .

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Build failed!"
    exit 1
fi

echo ""
echo "========================================"
echo "✅ Build successful!"
echo "========================================"
echo ""
echo "To run the container:"
echo "  docker-compose up -d"
echo ""
echo "Or run directly:"
echo "  docker run -d -p 8080:8080 -v ./input:/app/input files-processor-kinetic:latest"
echo ""

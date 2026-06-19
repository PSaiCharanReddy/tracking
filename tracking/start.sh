#!/bin/bash

echo "🚀 Starting PerishLine Tracking System..."
echo ""

# Check if Maven wrapper exists
if [ ! -f "./mvnw" ]; then
    echo "❌ Maven wrapper not found. Please run from the project root directory."
    exit 1
fi

# Build the application
echo "📦 Building application..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Build failed. Please check the errors above."
    exit 1
fi

echo ""
echo "✅ Build successful!"
echo ""
echo "🌐 Starting web server..."
echo ""
echo "📊 Dashboard will be available at: http://localhost:8080"
echo "🔌 API will be available at: http://localhost:8080/api"
echo "🗄️  H2 Console will be available at: http://localhost:8080/h2-console"
echo ""
echo "Press Ctrl+C to stop the server"
echo ""

# Run the application
java -jar target/tracking-0.0.1-SNAPSHOT.jar

#!/bin/bash

# Call Center Management System - Simple Build Script

echo "Building Call Center Management System..."

# Create build directory
mkdir -p build/classes

echo "Compiling Java sources (without external dependencies for now)..."

# Compile all Java files without external dependencies
find src -name "*.java" -print0 | xargs -0 javac -d build/classes 2>/dev/null

if [ $? -eq 0 ]; then
    echo "Basic compilation successful!"
    
    # Create a simple JAR file
    echo "Creating JAR file..."
    cd build/classes
    jar cfe ../../ccms.jar com.ccms.CCMSApplication com/
    cd ../..
    
    echo "Build complete! JAR file created: ccms.jar"
    echo ""
    echo "NOTE: This build excludes external dependencies (MySQL, HikariCP, etc.)"
    echo "To run with full functionality, you'll need to:"
    echo "1. Set up MySQL database using database/schema.mysql"
    echo "2. Add required JAR dependencies to classpath"
    echo ""
    echo "For now, you can run: java -jar ccms.jar"
    echo "(Some features may not work without database setup)"
else
    echo "Compilation failed! Let's try a different approach..."
    
    # Try compiling individual packages
    echo "Trying to compile step by step..."
    
    # Compile utils first
    echo "Compiling utilities..."
    javac -d build/classes src/com/ccms/utils/*.java
    
    # Compile model entities
    echo "Compiling entities..."
    javac -cp build/classes -d build/classes src/com/ccms/model/entities/*.java
    
    # Compile DAO interfaces
    echo "Compiling DAO interfaces..."
    javac -cp build/classes -d build/classes src/com/ccms/model/dao/*.java
    
    # Skip DAO implementations for now (they need external dependencies)
    echo "Skipping DAO implementations (require external dependencies)"
    
    # Compile services (skip those requiring external deps)
    echo "Compiling basic services..."
    javac -cp build/classes -d build/classes src/com/ccms/service/AuthenticationService.java 2>/dev/null || echo "Skipped AuthenticationService (needs BCrypt)"
    javac -cp build/classes -d build/classes src/com/ccms/service/ReportingService.java 2>/dev/null || echo "Skipped ReportingService (needs iText)"
    
    # Compile views
    echo "Compiling UI components..."
    javac -cp build/classes -d build/classes src/com/ccms/view/*.java 2>/dev/null
    javac -cp build/classes -d build/classes src/com/ccms/view/*/*.java 2>/dev/null
    
    # Compile main application
    echo "Compiling main application..."
    javac -cp build/classes -d build/classes src/com/ccms/CCMSApplication.java 2>/dev/null || echo "Main application needs database dependencies"
    
    echo "Partial compilation completed."
fi
#!/bin/bash

# CCMS Demo Runner Script

echo "========================================"
echo "Call Center Management System - Demo"
echo "========================================"
echo ""

# Check if Java is available
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

# Display Java version
echo "☕ Java Version:"
java -version
echo ""

# Check if compiled classes exist
if [ ! -d "build/classes" ]; then
    echo "📦 Compiling application..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "❌ Compilation failed!"
        exit 1
    fi
else
    echo "✅ Using existing compiled classes"
fi

echo ""
echo "🚀 Starting CCMS Advanced Demo Application..."
echo ""
echo "✨ NEW ADVANCED FEATURES:"
echo "  • Modern professional UI with custom components"
echo "  • Gradient backgrounds and drop shadows"
echo "  • Real-time clock and live updates"
echo "  • Interactive navigation sidebar"
echo "  • Advanced dashboard with metrics cards"
echo "  • Professional color scheme and typography"
echo "  • Smooth hover effects and animations"
echo "  • Enterprise-grade visual design"
echo ""
echo "Demo Credentials:"
echo "  👨‍💼 Admin: admin / admin (Full dashboard access)"
echo "  👤 Agent: john.doe / password (Agent-specific view)"
echo ""
echo "🎯 Features to test:"
echo "  • Advanced login interface with branding"
echo "  • Professional dashboard with live metrics"
echo "  • Interactive sidebar navigation"
echo "  • Real-time activity feed"
echo "  • Performance charts and analytics"
echo "  • Role-based interface differences"
echo "  • Modern UI components and styling"
echo ""
echo "Note: This is an advanced demo showcasing enterprise UI design."
echo "The full version requires MySQL setup as described in README.md"
echo ""
echo "Press Ctrl+C to stop the application"
echo "========================================"
echo ""

# Run the advanced demo
java -cp build/classes com.ccms.demo.CCMSDemo

echo ""
echo "Demo application stopped."
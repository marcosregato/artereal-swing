#!/bin/bash

# Script para executar o ArteReal Swing

echo "🔨 Building ArteReal Swing Application..."

# Use PowerShell to execute commands on Windows
powershell.exe -Command "mvn clean package -DskipTests"

if [ $? -ne 0 ]; then
    echo "❌ Falha no build. Verifique os erros acima."
    exit 1
fi

echo "✅ Build concluído com sucesso!"
echo ""
echo "🚀 Iniciando ArteReal Swing Application..."
echo "📱 A aplicação abrirá em uma janela desktop"
echo ""
echo "📁 Banco de dados: ~/.artereal/artereal.db"
echo ""

# Executa a aplicação
powershell.exe -Command "java -jar target/artereal-swing-1.0.0-jar-with-dependencies.jar"

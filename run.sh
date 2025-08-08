#!/bin/bash

# Criar diretório bin se não existir
mkdir -p bin

# Compilar o projeto
javac -d bin src/model/*.java src/util/FileHandler.java src/App.java

if [ $? -eq 0 ]; then    
    # Executar a aplicação
    java -cp bin App
else
    echo "Erro na compilação!"
    exit 1
fi

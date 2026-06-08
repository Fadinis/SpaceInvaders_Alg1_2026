@echo off
echo Compilando Space Invaders – Algorithmic Defense...
javac -encoding UTF-8 -d out src\*.java
if %errorlevel% neq 0 (
    echo ERRO na compilacao. Verifique os arquivos .java.
    pause
    exit /b 1
)
echo Iniciando o jogo...
java "-Dfile.encoding=UTF-8" -cp out Main
pause

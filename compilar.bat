@echo off
echo Compilando Space Invaders – Algorithmic Defense...
javac -encoding UTF-8 -d out src\*.java
if %errorlevel% == 0 (
    echo.
    echo Compilacao concluida com sucesso!
) else (
    echo.
    echo ERRO na compilacao. Verifique os arquivos .java.
)
pause

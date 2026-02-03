@echo off
echo ========================================
echo   Demarrage du Backend Spring Boot
echo ========================================
echo.

echo Verification de Java...
java -version
if %errorlevel% neq 0 (
    echo ERREUR: Java n'est pas installe!
    pause
    exit /b 1
)
echo.

echo Verification de Maven...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven n'est pas installe.
    echo.
    echo OPTIONS:
    echo 1. Installer Maven manuellement depuis https://maven.apache.org/download.cgi
    echo 2. Utiliser votre IDE (IntelliJ IDEA, Eclipse, VS Code)
    echo    - Ouvrir le projet backend dans l'IDE
    echo    - Clic droit sur ReservationApiApplication.java
    echo    - Selectionner "Run" ou "Debug"
    echo.
    echo 3. Telecharger le wrapper Maven (recommande)
    pause
    
    echo.
    echo Telechargement du wrapper Maven...
    curl -o mvnw.cmd https://raw.githubusercontent.com/takari/maven-wrapper/master/mvnw.cmd
    curl -o mvnw https://raw.githubusercontent.com/takari/maven-wrapper/master/mvnw
    
    if exist mvnw.cmd (
        echo Wrapper Maven telecharge!
        echo Demarrage avec le wrapper...
        call mvnw.cmd spring-boot:run
    ) else (
        echo Echec du telechargement.
        echo Veuillez utiliser votre IDE pour demarrer l'application.
        pause
        exit /b 1
    )
) else (
    echo Maven est installe!
    echo Demarrage du backend...
    mvn spring-boot:run
)

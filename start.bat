@echo off
echo ========================================
echo   Demarrage du Projet Padel Reservation
echo ========================================
echo.

echo [1/3] Verification de PostgreSQL...
pg_isready -h localhost -p 5432
if %errorlevel% neq 0 (
    echo ERREUR: PostgreSQL n'est pas demarre!
    echo Veuillez demarrer PostgreSQL avant de continuer.
    pause
    exit /b 1
)
echo PostgreSQL est pret!
echo.

echo [2/3] Demarrage du Backend Spring Boot...
cd backend
start "Backend Spring Boot" cmd /k "mvn spring-boot:run"
echo Backend demarre dans une nouvelle fenetre...
echo.

timeout /t 10 /nobreak

echo [3/3] Demarrage du Frontend Angular...
cd ..\frontend
start "Frontend Angular" cmd /k "npm start"
echo Frontend demarre dans une nouvelle fenetre...
echo.

echo ========================================
echo   Projet demarre avec succes!
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:4200
echo.
echo Appuyez sur une touche pour fermer cette fenetre...
pause >nul

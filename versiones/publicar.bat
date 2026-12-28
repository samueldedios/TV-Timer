@echo off
rem Crea en GitHub Releases todas las versiones, con sus APK. Necesita GitHub CLI: https://cli.github.com
rem Una vez: gh auth login. Despues: versiones\publicar.bat   Si una version ya existe, solo le agrega los APK.
cd /d "%~dp0.."
gh auth status >nul 2>&1 || (echo Primero ejecuta: gh auth login & exit /b 1)
set R=samueldedios/TV-Timer
gh release view v2.0 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.0  -R %R% --target  --title "TV Timer 2.0" --notes-file versiones\2.0.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.0
gh release view v2.1 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.1  -R %R% --target  --title "TV Timer 2.1" --notes-file versiones\2.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.1
gh release view v2.2 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.2  -R %R% --target  --title "TV Timer 2.2" --notes-file versiones\2.2.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.2
gh release view v2.3 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.3  -R %R% --target  --title "TV Timer 2.3" --notes-file versiones\2.3.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.3
gh release view v2.6 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.6  -R %R% --target  --title "TV Timer 2.6" --notes-file versiones\2.6.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.6
gh release view v2.7 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.7  -R %R% --target  --title "TV Timer 2.7" --notes-file versiones\2.7.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.7
gh release view v2.8 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.8  -R %R% --target  --title "TV Timer 2.8" --notes-file versiones\2.8.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.8
gh release view v2.9 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.9  -R %R% --target  --title "TV Timer 2.9" --notes-file versiones\2.9.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.9
gh release view v2.10 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.10  -R %R% --target  --title "TV Timer 2.10" --notes-file versiones\2.10.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.10
gh release view v2.11 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.11  -R %R% --target  --title "TV Timer 2.11" --notes-file versiones\2.11.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.11
gh release view v2.12 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.12  -R %R% --target  --title "TV Timer 2.12" --notes-file versiones\2.12.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.12
gh release view v2.13 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.13  -R %R% --target  --title "TV Timer 2.13" --notes-file versiones\2.13.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.13
gh release view v2.14 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.14  -R %R% --target  --title "TV Timer 2.14" --notes-file versiones\2.14.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.14
gh release view v3.0 -R %R% >nul 2>&1 && (gh release upload v3.0 apk\TV-Timer-3.0-directa.apk apk\TV-Timer-3.0-directa.apk.sha256 apk\TV-Timer-3.0.apk apk\TV-Timer-3.0.apk.sha256 -R %R% --clobber) || gh release create v3.0 apk\TV-Timer-3.0-directa.apk apk\TV-Timer-3.0-directa.apk.sha256 apk\TV-Timer-3.0.apk apk\TV-Timer-3.0.apk.sha256 -R %R% --target  --title "TV Timer 3.0" --notes-file versiones\3.0.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.0
gh release view v3.1 -R %R% >nul 2>&1 && (gh release upload v3.1 apk\TV-Timer-3.1-directa.apk apk\TV-Timer-3.1-directa.apk.sha256 apk\TV-Timer-3.1.apk apk\TV-Timer-3.1.apk.sha256 -R %R% --clobber) || gh release create v3.1 apk\TV-Timer-3.1-directa.apk apk\TV-Timer-3.1-directa.apk.sha256 apk\TV-Timer-3.1.apk apk\TV-Timer-3.1.apk.sha256 -R %R% --target  --title "TV Timer 3.1" --notes-file versiones\3.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.1
gh release view v3.2 -R %R% >nul 2>&1 && (gh release upload v3.2 apk\TV-Timer-3.2-directa.apk apk\TV-Timer-3.2-directa.apk.sha256 apk\TV-Timer-3.2.apk apk\TV-Timer-3.2.apk.sha256 -R %R% --clobber) || gh release create v3.2 apk\TV-Timer-3.2-directa.apk apk\TV-Timer-3.2-directa.apk.sha256 apk\TV-Timer-3.2.apk apk\TV-Timer-3.2.apk.sha256 -R %R% --target  --title "TV Timer 3.2" --notes-file versiones\3.2.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.2
gh release view v3.3 -R %R% >nul 2>&1 && (gh release upload v3.3 apk\TV-Timer-3.3-directa.apk apk\TV-Timer-3.3-directa.apk.sha256 apk\TV-Timer-3.3.apk apk\TV-Timer-3.3.apk.sha256 -R %R% --clobber) || gh release create v3.3 apk\TV-Timer-3.3-directa.apk apk\TV-Timer-3.3-directa.apk.sha256 apk\TV-Timer-3.3.apk apk\TV-Timer-3.3.apk.sha256 -R %R% --target  --title "TV Timer 3.3" --notes-file versiones\3.3.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.3
gh release view v3.4 -R %R% >nul 2>&1 && (gh release upload v3.4 apk\TV-Timer-3.4-directa.apk apk\TV-Timer-3.4-directa.apk.sha256 apk\TV-Timer-3.4.apk apk\TV-Timer-3.4.apk.sha256 -R %R% --clobber) || gh release create v3.4 apk\TV-Timer-3.4-directa.apk apk\TV-Timer-3.4-directa.apk.sha256 apk\TV-Timer-3.4.apk apk\TV-Timer-3.4.apk.sha256 -R %R% --target  --title "TV Timer 3.4" --notes-file versiones\3.4.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.4
gh release view v3.5 -R %R% >nul 2>&1 && (gh release upload v3.5 apk\TV-Timer-3.5-directa.apk apk\TV-Timer-3.5-directa.apk.sha256 apk\TV-Timer-3.5.apk apk\TV-Timer-3.5.apk.sha256 -R %R% --clobber) || gh release create v3.5 apk\TV-Timer-3.5-directa.apk apk\TV-Timer-3.5-directa.apk.sha256 apk\TV-Timer-3.5.apk apk\TV-Timer-3.5.apk.sha256 -R %R% --target  --title "TV Timer 3.5" --notes-file versiones\3.5.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.5
gh release view v3.6 -R %R% >nul 2>&1 && (gh release upload v3.6 apk\TV-Timer-3.6-directa.apk apk\TV-Timer-3.6-directa.apk.sha256 apk\TV-Timer-3.6.apk apk\TV-Timer-3.6.apk.sha256 -R %R% --clobber) || gh release create v3.6 apk\TV-Timer-3.6-directa.apk apk\TV-Timer-3.6-directa.apk.sha256 apk\TV-Timer-3.6.apk apk\TV-Timer-3.6.apk.sha256 -R %R% --target  --title "TV Timer 3.6" --notes-file versiones\3.6.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.6
gh release view v3.7 -R %R% >nul 2>&1 && (gh release upload v3.7 apk\TV-Timer-3.7-directa.apk apk\TV-Timer-3.7-directa.apk.sha256 apk\TV-Timer-3.7.apk apk\TV-Timer-3.7.apk.sha256 -R %R% --clobber) || gh release create v3.7 apk\TV-Timer-3.7-directa.apk apk\TV-Timer-3.7-directa.apk.sha256 apk\TV-Timer-3.7.apk apk\TV-Timer-3.7.apk.sha256 -R %R% --target  --title "TV Timer 3.7" --notes-file versiones\3.7.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.7
gh release view v3.8 -R %R% >nul 2>&1 && (gh release upload v3.8 apk\TV-Timer-3.8-directa.apk apk\TV-Timer-3.8-directa.apk.sha256 apk\TV-Timer-3.8.apk apk\TV-Timer-3.8.apk.sha256 -R %R% --clobber) || gh release create v3.8 apk\TV-Timer-3.8-directa.apk apk\TV-Timer-3.8-directa.apk.sha256 apk\TV-Timer-3.8.apk apk\TV-Timer-3.8.apk.sha256 -R %R% --target  --title "TV Timer 3.8" --notes-file versiones\3.8.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.8
gh release view v3.9 -R %R% >nul 2>&1 && (gh release upload v3.9 apk\TV-Timer-3.9-directa.apk apk\TV-Timer-3.9-directa.apk.sha256 apk\TV-Timer-3.9.apk apk\TV-Timer-3.9.apk.sha256 -R %R% --clobber) || gh release create v3.9 apk\TV-Timer-3.9-directa.apk apk\TV-Timer-3.9-directa.apk.sha256 apk\TV-Timer-3.9.apk apk\TV-Timer-3.9.apk.sha256 -R %R% --target  --title "TV Timer 3.9" --notes-file versiones\3.9.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.9
gh release view v3.10 -R %R% >nul 2>&1 && (gh release upload v3.10 apk\TV-Timer-3.10-directa.apk apk\TV-Timer-3.10-directa.apk.sha256 apk\TV-Timer-3.10.apk apk\TV-Timer-3.10.apk.sha256 -R %R% --clobber) || gh release create v3.10 apk\TV-Timer-3.10-directa.apk apk\TV-Timer-3.10-directa.apk.sha256 apk\TV-Timer-3.10.apk apk\TV-Timer-3.10.apk.sha256 -R %R% --target  --title "TV Timer 3.10" --notes-file versiones\3.10.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.10
gh release view v3.11 -R %R% >nul 2>&1 && (gh release upload v3.11 apk\TV-Timer-3.11-directa.apk apk\TV-Timer-3.11-directa.apk.sha256 apk\TV-Timer-3.11.apk apk\TV-Timer-3.11.apk.sha256 -R %R% --clobber) || gh release create v3.11 apk\TV-Timer-3.11-directa.apk apk\TV-Timer-3.11-directa.apk.sha256 apk\TV-Timer-3.11.apk apk\TV-Timer-3.11.apk.sha256 -R %R% --target  --title "TV Timer 3.11" --notes-file versiones\3.11.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.11
gh release view v3.12 -R %R% >nul 2>&1 && (gh release upload v3.12 apk\TV-Timer-3.12-directa.apk apk\TV-Timer-3.12-directa.apk.sha256 apk\TV-Timer-3.12.apk apk\TV-Timer-3.12.apk.sha256 -R %R% --clobber) || gh release create v3.12 apk\TV-Timer-3.12-directa.apk apk\TV-Timer-3.12-directa.apk.sha256 apk\TV-Timer-3.12.apk apk\TV-Timer-3.12.apk.sha256 -R %R% --target  --title "TV Timer 3.12" --notes-file versiones\3.12.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.12
gh release view v3.13 -R %R% >nul 2>&1 && (gh release upload v3.13 apk\TV-Timer-3.13-directa.apk apk\TV-Timer-3.13-directa.apk.sha256 apk\TV-Timer-3.13.apk apk\TV-Timer-3.13.apk.sha256 -R %R% --clobber) || gh release create v3.13 apk\TV-Timer-3.13-directa.apk apk\TV-Timer-3.13-directa.apk.sha256 apk\TV-Timer-3.13.apk apk\TV-Timer-3.13.apk.sha256 -R %R% --target  --title "TV Timer 3.13" --notes-file versiones\3.13.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.13
gh release view v3.14 -R %R% >nul 2>&1 && (gh release upload v3.14 apk\TV-Timer-3.14-directa.apk apk\TV-Timer-3.14-directa.apk.sha256 apk\TV-Timer-3.14.apk apk\TV-Timer-3.14.apk.sha256 -R %R% --clobber) || gh release create v3.14 apk\TV-Timer-3.14-directa.apk apk\TV-Timer-3.14-directa.apk.sha256 apk\TV-Timer-3.14.apk apk\TV-Timer-3.14.apk.sha256 -R %R% --target  --title "TV Timer 3.14" --notes-file versiones\3.14.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.14
gh release view v3.15 -R %R% >nul 2>&1 && (gh release upload v3.15 apk\TV-Timer-3.15-directa.apk apk\TV-Timer-3.15-directa.apk.sha256 apk\TV-Timer-3.15.apk apk\TV-Timer-3.15.apk.sha256 -R %R% --clobber) || gh release create v3.15 apk\TV-Timer-3.15-directa.apk apk\TV-Timer-3.15-directa.apk.sha256 apk\TV-Timer-3.15.apk apk\TV-Timer-3.15.apk.sha256 -R %R% --target  --title "TV Timer 3.15" --notes-file versiones\3.15.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.15
gh release view v3.16 -R %R% >nul 2>&1 && (gh release upload v3.16 apk\TV-Timer-3.16-directa.apk apk\TV-Timer-3.16-directa.apk.sha256 apk\TV-Timer-3.16.apk apk\TV-Timer-3.16.apk.sha256 -R %R% --clobber) || gh release create v3.16 apk\TV-Timer-3.16-directa.apk apk\TV-Timer-3.16-directa.apk.sha256 apk\TV-Timer-3.16.apk apk\TV-Timer-3.16.apk.sha256 -R %R% --target  --title "TV Timer 3.16" --notes-file versiones\3.16.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.16
gh release view v3.17 -R %R% >nul 2>&1 && (gh release upload v3.17 apk\TV-Timer-3.17-directa.apk apk\TV-Timer-3.17-directa.apk.sha256 apk\TV-Timer-3.17.apk apk\TV-Timer-3.17.apk.sha256 -R %R% --clobber) || gh release create v3.17 apk\TV-Timer-3.17-directa.apk apk\TV-Timer-3.17-directa.apk.sha256 apk\TV-Timer-3.17.apk apk\TV-Timer-3.17.apk.sha256 -R %R% --target  --title "TV Timer 3.17" --notes-file versiones\3.17.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.17
gh release view v3.18 -R %R% >nul 2>&1 && (gh release upload v3.18 apk\TV-Timer-3.18-directa.apk apk\TV-Timer-3.18-directa.apk.sha256 apk\TV-Timer-3.18.apk apk\TV-Timer-3.18.apk.sha256 -R %R% --clobber) || gh release create v3.18 apk\TV-Timer-3.18-directa.apk apk\TV-Timer-3.18-directa.apk.sha256 apk\TV-Timer-3.18.apk apk\TV-Timer-3.18.apk.sha256 -R %R% --target  --title "TV Timer 3.18" --notes-file versiones\3.18.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.18
gh release view v3.19 -R %R% >nul 2>&1 && (gh release upload v3.19 apk\TV-Timer-3.19-directa.apk apk\TV-Timer-3.19-directa.apk.sha256 apk\TV-Timer-3.19.apk apk\TV-Timer-3.19.apk.sha256 -R %R% --clobber) || gh release create v3.19 apk\TV-Timer-3.19-directa.apk apk\TV-Timer-3.19-directa.apk.sha256 apk\TV-Timer-3.19.apk apk\TV-Timer-3.19.apk.sha256 -R %R% --target  --title "TV Timer 3.19" --notes-file versiones\3.19.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.19
gh release view v3.20 -R %R% >nul 2>&1 && (gh release upload v3.20 apk\TV-Timer-3.20-directa.apk apk\TV-Timer-3.20-directa.apk.sha256 apk\TV-Timer-3.20.apk apk\TV-Timer-3.20.apk.sha256 -R %R% --clobber) || gh release create v3.20 apk\TV-Timer-3.20-directa.apk apk\TV-Timer-3.20-directa.apk.sha256 apk\TV-Timer-3.20.apk apk\TV-Timer-3.20.apk.sha256 -R %R% --target  --title "TV Timer 3.20" --notes-file versiones\3.20.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.20
gh release view v3.21 -R %R% >nul 2>&1 && (gh release upload v3.21 apk\TV-Timer-3.21-directa.apk apk\TV-Timer-3.21-directa.apk.sha256 apk\TV-Timer-3.21.apk apk\TV-Timer-3.21.apk.sha256 -R %R% --clobber) || gh release create v3.21 apk\TV-Timer-3.21-directa.apk apk\TV-Timer-3.21-directa.apk.sha256 apk\TV-Timer-3.21.apk apk\TV-Timer-3.21.apk.sha256 -R %R% --target  --title "TV Timer 3.21" --notes-file versiones\3.21.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.21
gh release view v3.22 -R %R% >nul 2>&1 && (gh release upload v3.22 apk\TV-Timer-3.22-directa.apk apk\TV-Timer-3.22-directa.apk.sha256 apk\TV-Timer-3.22.apk apk\TV-Timer-3.22.apk.sha256 -R %R% --clobber) || gh release create v3.22 apk\TV-Timer-3.22-directa.apk apk\TV-Timer-3.22-directa.apk.sha256 apk\TV-Timer-3.22.apk apk\TV-Timer-3.22.apk.sha256 -R %R% --target  --title "TV Timer 3.22" --notes-file versiones\3.22.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.22
gh release view v3.23 -R %R% >nul 2>&1 && (gh release upload v3.23 apk\TV-Timer-3.23-directa.apk apk\TV-Timer-3.23-directa.apk.sha256 apk\TV-Timer-3.23.apk apk\TV-Timer-3.23.apk.sha256 -R %R% --clobber) || gh release create v3.23 apk\TV-Timer-3.23-directa.apk apk\TV-Timer-3.23-directa.apk.sha256 apk\TV-Timer-3.23.apk apk\TV-Timer-3.23.apk.sha256 -R %R% --target  --title "TV Timer 3.23" --notes-file versiones\3.23.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.23
gh release view v3.24 -R %R% >nul 2>&1 && (gh release upload v3.24 apk\TV-Timer-3.24-directa.apk apk\TV-Timer-3.24-directa.apk.sha256 apk\TV-Timer-3.24.apk apk\TV-Timer-3.24.apk.sha256 -R %R% --clobber) || gh release create v3.24 apk\TV-Timer-3.24-directa.apk apk\TV-Timer-3.24-directa.apk.sha256 apk\TV-Timer-3.24.apk apk\TV-Timer-3.24.apk.sha256 -R %R% --target  --title "TV Timer 3.24" --notes-file versiones\3.24.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.24
gh release view v3.25 -R %R% >nul 2>&1 && (gh release upload v3.25 apk\TV-Timer-3.25-directa.apk apk\TV-Timer-3.25-directa.apk.sha256 apk\TV-Timer-3.25.apk apk\TV-Timer-3.25.apk.sha256 -R %R% --clobber) || gh release create v3.25 apk\TV-Timer-3.25-directa.apk apk\TV-Timer-3.25-directa.apk.sha256 apk\TV-Timer-3.25.apk apk\TV-Timer-3.25.apk.sha256 -R %R% --target  --title "TV Timer 3.25" --notes-file versiones\3.25.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.25
gh release view v3.26 -R %R% >nul 2>&1 && (gh release upload v3.26 apk\TV-Timer-3.26-directa.apk apk\TV-Timer-3.26-directa.apk.sha256 apk\TV-Timer-3.26.apk apk\TV-Timer-3.26.apk.sha256 -R %R% --clobber) || gh release create v3.26 apk\TV-Timer-3.26-directa.apk apk\TV-Timer-3.26-directa.apk.sha256 apk\TV-Timer-3.26.apk apk\TV-Timer-3.26.apk.sha256 -R %R% --target  --title "TV Timer 3.26" --notes-file versiones\3.26.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.26
gh release view v3.27 -R %R% >nul 2>&1 && (gh release upload v3.27 apk\TV-Timer-3.27-directa.apk apk\TV-Timer-3.27-directa.apk.sha256 apk\TV-Timer-3.27.apk apk\TV-Timer-3.27.apk.sha256 -R %R% --clobber) || gh release create v3.27 apk\TV-Timer-3.27-directa.apk apk\TV-Timer-3.27-directa.apk.sha256 apk\TV-Timer-3.27.apk apk\TV-Timer-3.27.apk.sha256 -R %R% --target  --title "TV Timer 3.27" --notes-file versiones\3.27.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.27
gh release view v3.28 -R %R% >nul 2>&1 && (gh release upload v3.28 apk\TV-Timer-3.28-directa.apk apk\TV-Timer-3.28-directa.apk.sha256 apk\TV-Timer-3.28.apk apk\TV-Timer-3.28.apk.sha256 -R %R% --clobber) || gh release create v3.28 apk\TV-Timer-3.28-directa.apk apk\TV-Timer-3.28-directa.apk.sha256 apk\TV-Timer-3.28.apk apk\TV-Timer-3.28.apk.sha256 -R %R% --target  --title "TV Timer 3.28" --notes-file versiones\3.28.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.28
gh release view v3.29 -R %R% >nul 2>&1 && (gh release upload v3.29 apk\TV-Timer-3.29-directa.apk apk\TV-Timer-3.29-directa.apk.sha256 apk\TV-Timer-3.29.apk apk\TV-Timer-3.29.apk.sha256 -R %R% --clobber) || gh release create v3.29 apk\TV-Timer-3.29-directa.apk apk\TV-Timer-3.29-directa.apk.sha256 apk\TV-Timer-3.29.apk apk\TV-Timer-3.29.apk.sha256 -R %R% --target  --title "TV Timer 3.29" --notes-file versiones\3.29.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.29
gh release view v3.30 -R %R% >nul 2>&1 && (gh release upload v3.30 apk\TV-Timer-3.30-directa.apk apk\TV-Timer-3.30-directa.apk.sha256 apk\TV-Timer-3.30.apk apk\TV-Timer-3.30.apk.sha256 -R %R% --clobber) || gh release create v3.30 apk\TV-Timer-3.30-directa.apk apk\TV-Timer-3.30-directa.apk.sha256 apk\TV-Timer-3.30.apk apk\TV-Timer-3.30.apk.sha256 -R %R% --target  --title "TV Timer 3.30" --notes-file versiones\3.30.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.30
gh release view v3.31 -R %R% >nul 2>&1 && (gh release upload v3.31 apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 -R %R% --clobber) || gh release create v3.31 apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 -R %R% --target  --title "TV Timer 3.31" --notes-file versiones\3.31.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.31
gh release view v3.32 -R %R% >nul 2>&1 && (gh release upload v3.32 apk\TV-Timer-3.32-directa.apk apk\TV-Timer-3.32-directa.apk.sha256 apk\TV-Timer-3.32.apk apk\TV-Timer-3.32.apk.sha256 -R %R% --clobber) || gh release create v3.32 apk\TV-Timer-3.32-directa.apk apk\TV-Timer-3.32-directa.apk.sha256 apk\TV-Timer-3.32.apk apk\TV-Timer-3.32.apk.sha256 -R %R% --target  --title "TV Timer 3.32" --notes-file versiones\3.32.md --latest=true
if errorlevel 1 exit /b 1
echo Lista: 3.32

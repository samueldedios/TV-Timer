@echo off
rem Crea en GitHub Releases todas las versiones, con sus APK. Necesita GitHub CLI: https://cli.github.com
rem Una vez: gh auth login. Despues: versiones\publicar.bat   Si una version ya existe, solo le agrega los APK.
cd /d "%~dp0.."
gh auth status >nul 2>&1 || (echo Primero ejecuta: gh auth login & exit /b 1)
set R=samueldedios/TV-Timer
gh release view v2.0 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.0  -R %R% --target 0c8c949134f6b6f252c0069a9c60741e2845eb08 --title "TV Timer 2.0" --notes-file versiones\2.0.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.0
gh release view v2.1 -R %R% >nul 2>&1 && (gh release upload v2.1 apk\anteriores\PausaTV-2.1.apk apk\anteriores\PausaTV-2.1.apk.sha256 -R %R% --clobber) || gh release create v2.1 apk\anteriores\PausaTV-2.1.apk apk\anteriores\PausaTV-2.1.apk.sha256 -R %R% --target 986df330b94ce50bd2940ad09719018890416032 --title "TV Timer 2.1" --notes-file versiones\2.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.1
gh release view v2.2 -R %R% >nul 2>&1 && (gh release upload v2.2 apk\anteriores\PausaTV-2.2.apk apk\anteriores\PausaTV-2.2.apk.sha256 -R %R% --clobber) || gh release create v2.2 apk\anteriores\PausaTV-2.2.apk apk\anteriores\PausaTV-2.2.apk.sha256 -R %R% --target c894ddff4367c1eac1369019b68e8f2a8c83a25d --title "TV Timer 2.2" --notes-file versiones\2.2.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.2
gh release view v2.3 -R %R% >nul 2>&1 && (gh release upload v2.3 apk\anteriores\PausaTV-2.3-directa.apk apk\anteriores\PausaTV-2.3-directa.apk.sha256 apk\anteriores\PausaTV-2.3.apk apk\anteriores\PausaTV-2.3.apk.sha256 -R %R% --clobber) || gh release create v2.3 apk\anteriores\PausaTV-2.3-directa.apk apk\anteriores\PausaTV-2.3-directa.apk.sha256 apk\anteriores\PausaTV-2.3.apk apk\anteriores\PausaTV-2.3.apk.sha256 -R %R% --target 46d2ecd5319ab47fa7a0648a7b183c523023eb60 --title "TV Timer 2.3" --notes-file versiones\2.3.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.3
gh release view v2.6 -R %R% >nul 2>&1 && (gh release upload v2.6 apk\anteriores\PausaTV-2.6-directa.apk apk\anteriores\PausaTV-2.6-directa.apk.sha256 apk\anteriores\PausaTV-2.6.apk apk\anteriores\PausaTV-2.6.apk.sha256 -R %R% --clobber) || gh release create v2.6 apk\anteriores\PausaTV-2.6-directa.apk apk\anteriores\PausaTV-2.6-directa.apk.sha256 apk\anteriores\PausaTV-2.6.apk apk\anteriores\PausaTV-2.6.apk.sha256 -R %R% --target eed9f1a342a9c5ae37388be4bc640f44276994a0 --title "TV Timer 2.6" --notes-file versiones\2.6.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.6
gh release view v2.7 -R %R% >nul 2>&1 && (gh release upload v2.7 apk\anteriores\PausaTV-2.7-directa.apk apk\anteriores\PausaTV-2.7-directa.apk.sha256 apk\anteriores\PausaTV-2.7.apk apk\anteriores\PausaTV-2.7.apk.sha256 -R %R% --clobber) || gh release create v2.7 apk\anteriores\PausaTV-2.7-directa.apk apk\anteriores\PausaTV-2.7-directa.apk.sha256 apk\anteriores\PausaTV-2.7.apk apk\anteriores\PausaTV-2.7.apk.sha256 -R %R% --target 944c9b0a457e7bed4a6c664f568aeee435deca7f --title "TV Timer 2.7" --notes-file versiones\2.7.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.7
gh release view v2.8 -R %R% >nul 2>&1 && (gh release upload v2.8 apk\anteriores\PausaTV-2.8-directa.apk apk\anteriores\PausaTV-2.8-directa.apk.sha256 apk\anteriores\PausaTV-2.8.apk apk\anteriores\PausaTV-2.8.apk.sha256 -R %R% --clobber) || gh release create v2.8 apk\anteriores\PausaTV-2.8-directa.apk apk\anteriores\PausaTV-2.8-directa.apk.sha256 apk\anteriores\PausaTV-2.8.apk apk\anteriores\PausaTV-2.8.apk.sha256 -R %R% --target 98624f44d182897ced71bde83126d640c992b1e5 --title "TV Timer 2.8" --notes-file versiones\2.8.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.8
gh release view v2.9 -R %R% >nul 2>&1 && (gh release upload v2.9 apk\anteriores\PausaTV-2.9-directa.apk apk\anteriores\PausaTV-2.9-directa.apk.sha256 apk\anteriores\PausaTV-2.9.apk apk\anteriores\PausaTV-2.9.apk.sha256 -R %R% --clobber) || gh release create v2.9 apk\anteriores\PausaTV-2.9-directa.apk apk\anteriores\PausaTV-2.9-directa.apk.sha256 apk\anteriores\PausaTV-2.9.apk apk\anteriores\PausaTV-2.9.apk.sha256 -R %R% --target 5546101560a5356eb184c7e72e5f74a1e4143808 --title "TV Timer 2.9" --notes-file versiones\2.9.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.9
gh release view v2.10 -R %R% >nul 2>&1 && (gh release upload v2.10 apk\anteriores\PausaTV-2.10-directa.apk apk\anteriores\PausaTV-2.10-directa.apk.sha256 apk\anteriores\PausaTV-2.10.apk apk\anteriores\PausaTV-2.10.apk.sha256 -R %R% --clobber) || gh release create v2.10 apk\anteriores\PausaTV-2.10-directa.apk apk\anteriores\PausaTV-2.10-directa.apk.sha256 apk\anteriores\PausaTV-2.10.apk apk\anteriores\PausaTV-2.10.apk.sha256 -R %R% --target 9dc1457e8f5823948a68b77d6a3f82540b69bfd3 --title "TV Timer 2.10" --notes-file versiones\2.10.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.10
gh release view v2.11 -R %R% >nul 2>&1 && (gh release upload v2.11 apk\anteriores\PausaTV-2.11-directa.apk apk\anteriores\PausaTV-2.11-directa.apk.sha256 apk\anteriores\PausaTV-2.11.apk apk\anteriores\PausaTV-2.11.apk.sha256 -R %R% --clobber) || gh release create v2.11 apk\anteriores\PausaTV-2.11-directa.apk apk\anteriores\PausaTV-2.11-directa.apk.sha256 apk\anteriores\PausaTV-2.11.apk apk\anteriores\PausaTV-2.11.apk.sha256 -R %R% --target 6763179745d98fa9f7bcf90115b92e58ec85f5ba --title "TV Timer 2.11" --notes-file versiones\2.11.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.11
gh release view v2.12 -R %R% >nul 2>&1 && (gh release upload v2.12 apk\anteriores\PausaTV-2.12-directa.apk apk\anteriores\PausaTV-2.12-directa.apk.sha256 apk\anteriores\PausaTV-2.12.apk apk\anteriores\PausaTV-2.12.apk.sha256 -R %R% --clobber) || gh release create v2.12 apk\anteriores\PausaTV-2.12-directa.apk apk\anteriores\PausaTV-2.12-directa.apk.sha256 apk\anteriores\PausaTV-2.12.apk apk\anteriores\PausaTV-2.12.apk.sha256 -R %R% --target 846d8aff5ccc73381b531b24233bee07584ce881 --title "TV Timer 2.12" --notes-file versiones\2.12.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.12
gh release view v2.13 -R %R% >nul 2>&1 && (gh release upload v2.13 apk\anteriores\PausaTV-2.13-directa.apk apk\anteriores\PausaTV-2.13-directa.apk.sha256 apk\anteriores\PausaTV-2.13.apk apk\anteriores\PausaTV-2.13.apk.sha256 -R %R% --clobber) || gh release create v2.13 apk\anteriores\PausaTV-2.13-directa.apk apk\anteriores\PausaTV-2.13-directa.apk.sha256 apk\anteriores\PausaTV-2.13.apk apk\anteriores\PausaTV-2.13.apk.sha256 -R %R% --target f04229966c074b5c5d5074900191f3e37967da59 --title "TV Timer 2.13" --notes-file versiones\2.13.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.13
gh release view v2.14 -R %R% >nul 2>&1 && (gh release upload v2.14 apk\anteriores\TV-Timer-2.14-directa.apk apk\anteriores\TV-Timer-2.14-directa.apk.sha256 apk\anteriores\TV-Timer-2.14.apk apk\anteriores\TV-Timer-2.14.apk.sha256 -R %R% --clobber) || gh release create v2.14 apk\anteriores\TV-Timer-2.14-directa.apk apk\anteriores\TV-Timer-2.14-directa.apk.sha256 apk\anteriores\TV-Timer-2.14.apk apk\anteriores\TV-Timer-2.14.apk.sha256 -R %R% --target c24c8ba7db190fae65f5199d7b18d4c151c61675 --title "TV Timer 2.14" --notes-file versiones\2.14.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.14
gh release view v3.0 -R %R% >nul 2>&1 && (gh release upload v3.0 apk\anteriores\TV-Timer-3.0-directa.apk apk\anteriores\TV-Timer-3.0-directa.apk.sha256 apk\anteriores\TV-Timer-3.0.apk apk\anteriores\TV-Timer-3.0.apk.sha256 -R %R% --clobber) || gh release create v3.0 apk\anteriores\TV-Timer-3.0-directa.apk apk\anteriores\TV-Timer-3.0-directa.apk.sha256 apk\anteriores\TV-Timer-3.0.apk apk\anteriores\TV-Timer-3.0.apk.sha256 -R %R% --target beca31588d1ddd43785c8b42f4df52030dc81987 --title "TV Timer 3.0" --notes-file versiones\3.0.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.0
gh release view v3.1 -R %R% >nul 2>&1 && (gh release upload v3.1 apk\anteriores\TV-Timer-3.1-directa.apk apk\anteriores\TV-Timer-3.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.1.apk apk\anteriores\TV-Timer-3.1.apk.sha256 -R %R% --clobber) || gh release create v3.1 apk\anteriores\TV-Timer-3.1-directa.apk apk\anteriores\TV-Timer-3.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.1.apk apk\anteriores\TV-Timer-3.1.apk.sha256 -R %R% --target 95dde677128462e272421b6563aec2e0f501a8af --title "TV Timer 3.1" --notes-file versiones\3.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.1
gh release view v3.2 -R %R% >nul 2>&1 && (gh release upload v3.2 apk\anteriores\TV-Timer-3.2-directa.apk apk\anteriores\TV-Timer-3.2-directa.apk.sha256 apk\anteriores\TV-Timer-3.2.apk apk\anteriores\TV-Timer-3.2.apk.sha256 -R %R% --clobber) || gh release create v3.2 apk\anteriores\TV-Timer-3.2-directa.apk apk\anteriores\TV-Timer-3.2-directa.apk.sha256 apk\anteriores\TV-Timer-3.2.apk apk\anteriores\TV-Timer-3.2.apk.sha256 -R %R% --target ef79c0f4abdbbbf4313ace23e71ee2d6d60b3da3 --title "TV Timer 3.2" --notes-file versiones\3.2.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.2
gh release view v3.3 -R %R% >nul 2>&1 && (gh release upload v3.3 apk\anteriores\TV-Timer-3.3-directa.apk apk\anteriores\TV-Timer-3.3-directa.apk.sha256 apk\anteriores\TV-Timer-3.3.apk apk\anteriores\TV-Timer-3.3.apk.sha256 -R %R% --clobber) || gh release create v3.3 apk\anteriores\TV-Timer-3.3-directa.apk apk\anteriores\TV-Timer-3.3-directa.apk.sha256 apk\anteriores\TV-Timer-3.3.apk apk\anteriores\TV-Timer-3.3.apk.sha256 -R %R% --target 7f4614e1154573feca0891c457a0eaa4ce7af07b --title "TV Timer 3.3" --notes-file versiones\3.3.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.3
gh release view v3.4 -R %R% >nul 2>&1 && (gh release upload v3.4 apk\anteriores\TV-Timer-3.4-directa.apk apk\anteriores\TV-Timer-3.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.4.apk apk\anteriores\TV-Timer-3.4.apk.sha256 -R %R% --clobber) || gh release create v3.4 apk\anteriores\TV-Timer-3.4-directa.apk apk\anteriores\TV-Timer-3.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.4.apk apk\anteriores\TV-Timer-3.4.apk.sha256 -R %R% --target 095c00586279515e0c4f07def7d45e9c75540809 --title "TV Timer 3.4" --notes-file versiones\3.4.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.4
gh release view v3.5 -R %R% >nul 2>&1 && (gh release upload v3.5 apk\anteriores\TV-Timer-3.5-directa.apk apk\anteriores\TV-Timer-3.5-directa.apk.sha256 apk\anteriores\TV-Timer-3.5.apk apk\anteriores\TV-Timer-3.5.apk.sha256 -R %R% --clobber) || gh release create v3.5 apk\anteriores\TV-Timer-3.5-directa.apk apk\anteriores\TV-Timer-3.5-directa.apk.sha256 apk\anteriores\TV-Timer-3.5.apk apk\anteriores\TV-Timer-3.5.apk.sha256 -R %R% --target f94e0ac94b858b5bdd15496c82fcc37e2d133266 --title "TV Timer 3.5" --notes-file versiones\3.5.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.5
gh release view v3.6 -R %R% >nul 2>&1 && (gh release upload v3.6 apk\anteriores\TV-Timer-3.6-directa.apk apk\anteriores\TV-Timer-3.6-directa.apk.sha256 apk\anteriores\TV-Timer-3.6.apk apk\anteriores\TV-Timer-3.6.apk.sha256 -R %R% --clobber) || gh release create v3.6 apk\anteriores\TV-Timer-3.6-directa.apk apk\anteriores\TV-Timer-3.6-directa.apk.sha256 apk\anteriores\TV-Timer-3.6.apk apk\anteriores\TV-Timer-3.6.apk.sha256 -R %R% --target 8afcff24222c1ff61baade0b0a3db79675096dec --title "TV Timer 3.6" --notes-file versiones\3.6.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.6
gh release view v3.7 -R %R% >nul 2>&1 && (gh release upload v3.7 apk\anteriores\TV-Timer-3.7-directa.apk apk\anteriores\TV-Timer-3.7-directa.apk.sha256 apk\anteriores\TV-Timer-3.7.apk apk\anteriores\TV-Timer-3.7.apk.sha256 -R %R% --clobber) || gh release create v3.7 apk\anteriores\TV-Timer-3.7-directa.apk apk\anteriores\TV-Timer-3.7-directa.apk.sha256 apk\anteriores\TV-Timer-3.7.apk apk\anteriores\TV-Timer-3.7.apk.sha256 -R %R% --target 69ba9ee2a0b4cdf8c5000e21050a3a89fca530f4 --title "TV Timer 3.7" --notes-file versiones\3.7.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.7
gh release view v3.8 -R %R% >nul 2>&1 && (gh release upload v3.8 apk\anteriores\TV-Timer-3.8-directa.apk apk\anteriores\TV-Timer-3.8-directa.apk.sha256 apk\anteriores\TV-Timer-3.8.apk apk\anteriores\TV-Timer-3.8.apk.sha256 -R %R% --clobber) || gh release create v3.8 apk\anteriores\TV-Timer-3.8-directa.apk apk\anteriores\TV-Timer-3.8-directa.apk.sha256 apk\anteriores\TV-Timer-3.8.apk apk\anteriores\TV-Timer-3.8.apk.sha256 -R %R% --target be51627e0200a2e12a0e0a6e732892425fcbf943 --title "TV Timer 3.8" --notes-file versiones\3.8.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.8
gh release view v3.9 -R %R% >nul 2>&1 && (gh release upload v3.9 apk\anteriores\TV-Timer-3.9-directa.apk apk\anteriores\TV-Timer-3.9-directa.apk.sha256 apk\anteriores\TV-Timer-3.9.apk apk\anteriores\TV-Timer-3.9.apk.sha256 -R %R% --clobber) || gh release create v3.9 apk\anteriores\TV-Timer-3.9-directa.apk apk\anteriores\TV-Timer-3.9-directa.apk.sha256 apk\anteriores\TV-Timer-3.9.apk apk\anteriores\TV-Timer-3.9.apk.sha256 -R %R% --target 98c18d0d143bacc4fa2bc09b94ceb8158b22e5a8 --title "TV Timer 3.9" --notes-file versiones\3.9.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.9
gh release view v3.10 -R %R% >nul 2>&1 && (gh release upload v3.10 apk\anteriores\TV-Timer-3.10-directa.apk apk\anteriores\TV-Timer-3.10-directa.apk.sha256 apk\anteriores\TV-Timer-3.10.apk apk\anteriores\TV-Timer-3.10.apk.sha256 -R %R% --clobber) || gh release create v3.10 apk\anteriores\TV-Timer-3.10-directa.apk apk\anteriores\TV-Timer-3.10-directa.apk.sha256 apk\anteriores\TV-Timer-3.10.apk apk\anteriores\TV-Timer-3.10.apk.sha256 -R %R% --target cd57861288e01414634742528c2110cd2bd67702 --title "TV Timer 3.10" --notes-file versiones\3.10.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.10
gh release view v3.11 -R %R% >nul 2>&1 && (gh release upload v3.11 apk\anteriores\TV-Timer-3.11-directa.apk apk\anteriores\TV-Timer-3.11-directa.apk.sha256 apk\anteriores\TV-Timer-3.11.apk apk\anteriores\TV-Timer-3.11.apk.sha256 -R %R% --clobber) || gh release create v3.11 apk\anteriores\TV-Timer-3.11-directa.apk apk\anteriores\TV-Timer-3.11-directa.apk.sha256 apk\anteriores\TV-Timer-3.11.apk apk\anteriores\TV-Timer-3.11.apk.sha256 -R %R% --target c5b95a8bce7f4dbd090261b327dba7a6ac4d0334 --title "TV Timer 3.11" --notes-file versiones\3.11.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.11
gh release view v3.12 -R %R% >nul 2>&1 && (gh release upload v3.12 apk\anteriores\TV-Timer-3.12-directa.apk apk\anteriores\TV-Timer-3.12-directa.apk.sha256 apk\anteriores\TV-Timer-3.12.apk apk\anteriores\TV-Timer-3.12.apk.sha256 -R %R% --clobber) || gh release create v3.12 apk\anteriores\TV-Timer-3.12-directa.apk apk\anteriores\TV-Timer-3.12-directa.apk.sha256 apk\anteriores\TV-Timer-3.12.apk apk\anteriores\TV-Timer-3.12.apk.sha256 -R %R% --target d5b6d58d9585b227d868fbb6c6f101a5f6e01241 --title "TV Timer 3.12" --notes-file versiones\3.12.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.12
gh release view v3.13 -R %R% >nul 2>&1 && (gh release upload v3.13 apk\anteriores\TV-Timer-3.13-directa.apk apk\anteriores\TV-Timer-3.13-directa.apk.sha256 apk\anteriores\TV-Timer-3.13.apk apk\anteriores\TV-Timer-3.13.apk.sha256 -R %R% --clobber) || gh release create v3.13 apk\anteriores\TV-Timer-3.13-directa.apk apk\anteriores\TV-Timer-3.13-directa.apk.sha256 apk\anteriores\TV-Timer-3.13.apk apk\anteriores\TV-Timer-3.13.apk.sha256 -R %R% --target 12da696c5d0e3d7e7287b38d1e6999b418ca34ed --title "TV Timer 3.13" --notes-file versiones\3.13.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.13
gh release view v3.14 -R %R% >nul 2>&1 && (gh release upload v3.14 apk\anteriores\TV-Timer-3.14-directa.apk apk\anteriores\TV-Timer-3.14-directa.apk.sha256 apk\anteriores\TV-Timer-3.14.apk apk\anteriores\TV-Timer-3.14.apk.sha256 -R %R% --clobber) || gh release create v3.14 apk\anteriores\TV-Timer-3.14-directa.apk apk\anteriores\TV-Timer-3.14-directa.apk.sha256 apk\anteriores\TV-Timer-3.14.apk apk\anteriores\TV-Timer-3.14.apk.sha256 -R %R% --target 5e1d27af3266bb72f1fc22b5dc07d372722ed928 --title "TV Timer 3.14" --notes-file versiones\3.14.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.14
gh release view v3.15 -R %R% >nul 2>&1 && (gh release upload v3.15 apk\anteriores\TV-Timer-3.15-directa.apk apk\anteriores\TV-Timer-3.15-directa.apk.sha256 apk\anteriores\TV-Timer-3.15.apk apk\anteriores\TV-Timer-3.15.apk.sha256 -R %R% --clobber) || gh release create v3.15 apk\anteriores\TV-Timer-3.15-directa.apk apk\anteriores\TV-Timer-3.15-directa.apk.sha256 apk\anteriores\TV-Timer-3.15.apk apk\anteriores\TV-Timer-3.15.apk.sha256 -R %R% --target dc5536d3ce5338825947295186411e426e95be03 --title "TV Timer 3.15" --notes-file versiones\3.15.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.15
gh release view v3.16 -R %R% >nul 2>&1 && (gh release upload v3.16 apk\anteriores\TV-Timer-3.16-directa.apk apk\anteriores\TV-Timer-3.16-directa.apk.sha256 apk\anteriores\TV-Timer-3.16.apk apk\anteriores\TV-Timer-3.16.apk.sha256 -R %R% --clobber) || gh release create v3.16 apk\anteriores\TV-Timer-3.16-directa.apk apk\anteriores\TV-Timer-3.16-directa.apk.sha256 apk\anteriores\TV-Timer-3.16.apk apk\anteriores\TV-Timer-3.16.apk.sha256 -R %R% --target 254e0301c6d5565d92e6541418589112a4a8c584 --title "TV Timer 3.16" --notes-file versiones\3.16.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.16
gh release view v3.17 -R %R% >nul 2>&1 && (gh release upload v3.17 apk\anteriores\TV-Timer-3.17-directa.apk apk\anteriores\TV-Timer-3.17-directa.apk.sha256 apk\anteriores\TV-Timer-3.17.apk apk\anteriores\TV-Timer-3.17.apk.sha256 -R %R% --clobber) || gh release create v3.17 apk\anteriores\TV-Timer-3.17-directa.apk apk\anteriores\TV-Timer-3.17-directa.apk.sha256 apk\anteriores\TV-Timer-3.17.apk apk\anteriores\TV-Timer-3.17.apk.sha256 -R %R% --target fbeaa46645439ca9aa1b401e20df59a53df6a94b --title "TV Timer 3.17" --notes-file versiones\3.17.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.17
gh release view v3.18 -R %R% >nul 2>&1 && (gh release upload v3.18 apk\anteriores\TV-Timer-3.18-directa.apk apk\anteriores\TV-Timer-3.18-directa.apk.sha256 apk\anteriores\TV-Timer-3.18.apk apk\anteriores\TV-Timer-3.18.apk.sha256 -R %R% --clobber) || gh release create v3.18 apk\anteriores\TV-Timer-3.18-directa.apk apk\anteriores\TV-Timer-3.18-directa.apk.sha256 apk\anteriores\TV-Timer-3.18.apk apk\anteriores\TV-Timer-3.18.apk.sha256 -R %R% --target a637501c36788b7a082f9c31dfdc4fd872d62313 --title "TV Timer 3.18" --notes-file versiones\3.18.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.18
gh release view v3.19 -R %R% >nul 2>&1 && (gh release upload v3.19 apk\anteriores\TV-Timer-3.19-directa.apk apk\anteriores\TV-Timer-3.19-directa.apk.sha256 apk\anteriores\TV-Timer-3.19.apk apk\anteriores\TV-Timer-3.19.apk.sha256 -R %R% --clobber) || gh release create v3.19 apk\anteriores\TV-Timer-3.19-directa.apk apk\anteriores\TV-Timer-3.19-directa.apk.sha256 apk\anteriores\TV-Timer-3.19.apk apk\anteriores\TV-Timer-3.19.apk.sha256 -R %R% --target c8f8c1bfa536cff19b455d1d75844d94df427c9e --title "TV Timer 3.19" --notes-file versiones\3.19.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.19
gh release view v3.20 -R %R% >nul 2>&1 && (gh release upload v3.20 apk\anteriores\TV-Timer-3.20-directa.apk apk\anteriores\TV-Timer-3.20-directa.apk.sha256 apk\anteriores\TV-Timer-3.20.apk apk\anteriores\TV-Timer-3.20.apk.sha256 -R %R% --clobber) || gh release create v3.20 apk\anteriores\TV-Timer-3.20-directa.apk apk\anteriores\TV-Timer-3.20-directa.apk.sha256 apk\anteriores\TV-Timer-3.20.apk apk\anteriores\TV-Timer-3.20.apk.sha256 -R %R% --target 0fa48aa2061188d601df27acad9d396a73772fa5 --title "TV Timer 3.20" --notes-file versiones\3.20.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.20
gh release view v3.21 -R %R% >nul 2>&1 && (gh release upload v3.21 apk\anteriores\TV-Timer-3.21-directa.apk apk\anteriores\TV-Timer-3.21-directa.apk.sha256 apk\anteriores\TV-Timer-3.21.apk apk\anteriores\TV-Timer-3.21.apk.sha256 -R %R% --clobber) || gh release create v3.21 apk\anteriores\TV-Timer-3.21-directa.apk apk\anteriores\TV-Timer-3.21-directa.apk.sha256 apk\anteriores\TV-Timer-3.21.apk apk\anteriores\TV-Timer-3.21.apk.sha256 -R %R% --target 5ee8b32cae807f97cbbfd23efbfdebebfc63db52 --title "TV Timer 3.21" --notes-file versiones\3.21.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.21
gh release view v3.22 -R %R% >nul 2>&1 && (gh release upload v3.22 apk\anteriores\TV-Timer-3.22-directa.apk apk\anteriores\TV-Timer-3.22-directa.apk.sha256 apk\anteriores\TV-Timer-3.22.apk apk\anteriores\TV-Timer-3.22.apk.sha256 -R %R% --clobber) || gh release create v3.22 apk\anteriores\TV-Timer-3.22-directa.apk apk\anteriores\TV-Timer-3.22-directa.apk.sha256 apk\anteriores\TV-Timer-3.22.apk apk\anteriores\TV-Timer-3.22.apk.sha256 -R %R% --target f16448489907bbfaaa635439e51e24f148a7e063 --title "TV Timer 3.22" --notes-file versiones\3.22.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.22
gh release view v3.23 -R %R% >nul 2>&1 && (gh release upload v3.23 apk\anteriores\TV-Timer-3.23-directa.apk apk\anteriores\TV-Timer-3.23-directa.apk.sha256 apk\anteriores\TV-Timer-3.23.apk apk\anteriores\TV-Timer-3.23.apk.sha256 -R %R% --clobber) || gh release create v3.23 apk\anteriores\TV-Timer-3.23-directa.apk apk\anteriores\TV-Timer-3.23-directa.apk.sha256 apk\anteriores\TV-Timer-3.23.apk apk\anteriores\TV-Timer-3.23.apk.sha256 -R %R% --target 2dc1df02de5e74530c96e2b46e7469b0d0b8bb12 --title "TV Timer 3.23" --notes-file versiones\3.23.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.23
gh release view v3.24 -R %R% >nul 2>&1 && (gh release upload v3.24 apk\anteriores\TV-Timer-3.24-directa.apk apk\anteriores\TV-Timer-3.24-directa.apk.sha256 apk\anteriores\TV-Timer-3.24.apk apk\anteriores\TV-Timer-3.24.apk.sha256 -R %R% --clobber) || gh release create v3.24 apk\anteriores\TV-Timer-3.24-directa.apk apk\anteriores\TV-Timer-3.24-directa.apk.sha256 apk\anteriores\TV-Timer-3.24.apk apk\anteriores\TV-Timer-3.24.apk.sha256 -R %R% --target 1f1cb2cda9cf089760d8a4da3197a6717fa8fb02 --title "TV Timer 3.24" --notes-file versiones\3.24.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.24
gh release view v3.25 -R %R% >nul 2>&1 && (gh release upload v3.25 apk\anteriores\TV-Timer-3.25-directa.apk apk\anteriores\TV-Timer-3.25-directa.apk.sha256 apk\anteriores\TV-Timer-3.25.apk apk\anteriores\TV-Timer-3.25.apk.sha256 -R %R% --clobber) || gh release create v3.25 apk\anteriores\TV-Timer-3.25-directa.apk apk\anteriores\TV-Timer-3.25-directa.apk.sha256 apk\anteriores\TV-Timer-3.25.apk apk\anteriores\TV-Timer-3.25.apk.sha256 -R %R% --target 3def743809b028a5c8fbe514ba716f3bac35f72b --title "TV Timer 3.25" --notes-file versiones\3.25.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.25
gh release view v3.26 -R %R% >nul 2>&1 && (gh release upload v3.26 apk\anteriores\TV-Timer-3.26-directa.apk apk\anteriores\TV-Timer-3.26-directa.apk.sha256 apk\anteriores\TV-Timer-3.26.apk apk\anteriores\TV-Timer-3.26.apk.sha256 -R %R% --clobber) || gh release create v3.26 apk\anteriores\TV-Timer-3.26-directa.apk apk\anteriores\TV-Timer-3.26-directa.apk.sha256 apk\anteriores\TV-Timer-3.26.apk apk\anteriores\TV-Timer-3.26.apk.sha256 -R %R% --target c59aacdf80377918c8e7a76964a93b07c2dfc938 --title "TV Timer 3.26" --notes-file versiones\3.26.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.26
gh release view v3.27 -R %R% >nul 2>&1 && (gh release upload v3.27 apk\anteriores\TV-Timer-3.27-directa.apk apk\anteriores\TV-Timer-3.27-directa.apk.sha256 apk\anteriores\TV-Timer-3.27.apk apk\anteriores\TV-Timer-3.27.apk.sha256 -R %R% --clobber) || gh release create v3.27 apk\anteriores\TV-Timer-3.27-directa.apk apk\anteriores\TV-Timer-3.27-directa.apk.sha256 apk\anteriores\TV-Timer-3.27.apk apk\anteriores\TV-Timer-3.27.apk.sha256 -R %R% --target 5655be1dd69f3f11573a455a204487e6f8e57972 --title "TV Timer 3.27" --notes-file versiones\3.27.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.27
gh release view v3.28 -R %R% >nul 2>&1 && (gh release upload v3.28 apk\anteriores\TV-Timer-3.28-directa.apk apk\anteriores\TV-Timer-3.28-directa.apk.sha256 apk\anteriores\TV-Timer-3.28.apk apk\anteriores\TV-Timer-3.28.apk.sha256 -R %R% --clobber) || gh release create v3.28 apk\anteriores\TV-Timer-3.28-directa.apk apk\anteriores\TV-Timer-3.28-directa.apk.sha256 apk\anteriores\TV-Timer-3.28.apk apk\anteriores\TV-Timer-3.28.apk.sha256 -R %R% --target f60169f1e5dc73f0aaa77f426ca539558c78edfb --title "TV Timer 3.28" --notes-file versiones\3.28.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.28
gh release view v3.29 -R %R% >nul 2>&1 && (gh release upload v3.29 apk\anteriores\TV-Timer-3.29-directa.apk apk\anteriores\TV-Timer-3.29-directa.apk.sha256 apk\anteriores\TV-Timer-3.29.apk apk\anteriores\TV-Timer-3.29.apk.sha256 -R %R% --clobber) || gh release create v3.29 apk\anteriores\TV-Timer-3.29-directa.apk apk\anteriores\TV-Timer-3.29-directa.apk.sha256 apk\anteriores\TV-Timer-3.29.apk apk\anteriores\TV-Timer-3.29.apk.sha256 -R %R% --target 831bcae3e3b9063dd38a2dfa29c4c213a3bfc47b --title "TV Timer 3.29" --notes-file versiones\3.29.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.29
gh release view v3.30 -R %R% >nul 2>&1 && (gh release upload v3.30 apk\anteriores\TV-Timer-3.30-directa.apk apk\anteriores\TV-Timer-3.30-directa.apk.sha256 apk\anteriores\TV-Timer-3.30.apk apk\anteriores\TV-Timer-3.30.apk.sha256 -R %R% --clobber) || gh release create v3.30 apk\anteriores\TV-Timer-3.30-directa.apk apk\anteriores\TV-Timer-3.30-directa.apk.sha256 apk\anteriores\TV-Timer-3.30.apk apk\anteriores\TV-Timer-3.30.apk.sha256 -R %R% --target b60f00958bfe7e674753ed584f08264442eba493 --title "TV Timer 3.30" --notes-file versiones\3.30.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.30
gh release view v3.31 -R %R% >nul 2>&1 && (gh release upload v3.31 apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 -R %R% --clobber) || gh release create v3.31 apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 -R %R% --target bc63b4b796b77ee5c8ec362dd376bee027e5a041 --title "TV Timer 3.31" --notes-file versiones\3.31.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.31
gh release view v3.32 -R %R% >nul 2>&1 && (gh release upload v3.32 apk\anteriores\TV-Timer-3.32-directa.apk apk\anteriores\TV-Timer-3.32-directa.apk.sha256 apk\anteriores\TV-Timer-3.32.apk apk\anteriores\TV-Timer-3.32.apk.sha256 -R %R% --clobber) || gh release create v3.32 apk\anteriores\TV-Timer-3.32-directa.apk apk\anteriores\TV-Timer-3.32-directa.apk.sha256 apk\anteriores\TV-Timer-3.32.apk apk\anteriores\TV-Timer-3.32.apk.sha256 -R %R% --target 4a42ae0d9079af73115e8db8b7e98d29ca035155 --title "TV Timer 3.32" --notes-file versiones\3.32.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.32
gh release view v3.33 -R %R% >nul 2>&1 && (gh release upload v3.33 apk\anteriores\TV-Timer-3.33-directa.apk apk\anteriores\TV-Timer-3.33-directa.apk.sha256 apk\anteriores\TV-Timer-3.33.apk apk\anteriores\TV-Timer-3.33.apk.sha256 -R %R% --clobber) || gh release create v3.33 apk\anteriores\TV-Timer-3.33-directa.apk apk\anteriores\TV-Timer-3.33-directa.apk.sha256 apk\anteriores\TV-Timer-3.33.apk apk\anteriores\TV-Timer-3.33.apk.sha256 -R %R% --target 49134dd612867605c46c68a1f30f449e095ab3e3 --title "TV Timer 3.33" --notes-file versiones\3.33.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.33
gh release view v3.34 -R %R% >nul 2>&1 && (gh release upload v3.34 apk\anteriores\TV-Timer-3.34-directa.apk apk\anteriores\TV-Timer-3.34-directa.apk.sha256 apk\anteriores\TV-Timer-3.34.apk apk\anteriores\TV-Timer-3.34.apk.sha256 -R %R% --clobber) || gh release create v3.34 apk\anteriores\TV-Timer-3.34-directa.apk apk\anteriores\TV-Timer-3.34-directa.apk.sha256 apk\anteriores\TV-Timer-3.34.apk apk\anteriores\TV-Timer-3.34.apk.sha256 -R %R% --target e690e8122ecc286f3091befe3473f7efc3b72237 --title "TV Timer 3.34" --notes-file versiones\3.34.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.34
gh release view v3.35 -R %R% >nul 2>&1 && (gh release upload v3.35 apk\anteriores\TV-Timer-3.35-directa.apk apk\anteriores\TV-Timer-3.35-directa.apk.sha256 apk\anteriores\TV-Timer-3.35.apk apk\anteriores\TV-Timer-3.35.apk.sha256 -R %R% --clobber) || gh release create v3.35 apk\anteriores\TV-Timer-3.35-directa.apk apk\anteriores\TV-Timer-3.35-directa.apk.sha256 apk\anteriores\TV-Timer-3.35.apk apk\anteriores\TV-Timer-3.35.apk.sha256 -R %R% --target a253f6bf51b93189f40a7253cb2c6e7acdba5416 --title "TV Timer 3.35" --notes-file versiones\3.35.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.35
gh release view v3.36 -R %R% >nul 2>&1 && (gh release upload v3.36 apk\anteriores\TV-Timer-3.36-directa.apk apk\anteriores\TV-Timer-3.36-directa.apk.sha256 apk\anteriores\TV-Timer-3.36.apk apk\anteriores\TV-Timer-3.36.apk.sha256 -R %R% --clobber) || gh release create v3.36 apk\anteriores\TV-Timer-3.36-directa.apk apk\anteriores\TV-Timer-3.36-directa.apk.sha256 apk\anteriores\TV-Timer-3.36.apk apk\anteriores\TV-Timer-3.36.apk.sha256 -R %R% --target 843589a4602bbe5deee99271bb03bd8fec85275c --title "TV Timer 3.36" --notes-file versiones\3.36.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.36
gh release view v3.37 -R %R% >nul 2>&1 && (gh release upload v3.37 apk\TV-Timer-3.37-directa.apk apk\TV-Timer-3.37-directa.apk.sha256 apk\TV-Timer-3.37.apk apk\TV-Timer-3.37.apk.sha256 -R %R% --clobber) || gh release create v3.37 apk\TV-Timer-3.37-directa.apk apk\TV-Timer-3.37-directa.apk.sha256 apk\TV-Timer-3.37.apk apk\TV-Timer-3.37.apk.sha256 -R %R% --target cf10563cc05aea43a99c20067f26f35d5849471f --title "TV Timer 3.37" --notes-file versiones\3.37.md --latest=true
if errorlevel 1 exit /b 1
echo Lista: 3.37

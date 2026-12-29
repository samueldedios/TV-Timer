@echo off
rem Crea en GitHub Releases todas las versiones, con sus APK. Necesita GitHub CLI: https://cli.github.com
rem Una vez: gh auth login. Despues: versiones\publicar.bat   Si una version ya existe, solo le agrega los APK.
cd /d "%~dp0.."
gh auth status >nul 2>&1 || (echo Primero ejecuta: gh auth login & exit /b 1)
set R=samueldedios/TV-Timer
gh release view v2.0 -R %R% >nul 2>&1 && (ver >nul) || gh release create v2.0  -R %R% --target 0e330038923c1e0824f3da958b2b38e6ee623fc9 --title "TV Timer 2.0" --notes-file versiones\2.0.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.0
gh release view v2.1 -R %R% >nul 2>&1 && (gh release upload v2.1 apk\anteriores\PausaTV-2.1.apk apk\anteriores\PausaTV-2.1.apk.sha256 -R %R% --clobber) || gh release create v2.1 apk\anteriores\PausaTV-2.1.apk apk\anteriores\PausaTV-2.1.apk.sha256 -R %R% --target 1af40258a6550896da44648ac0d65f7b7eab3abb --title "TV Timer 2.1" --notes-file versiones\2.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.1
gh release view v2.2 -R %R% >nul 2>&1 && (gh release upload v2.2 apk\anteriores\PausaTV-2.2.apk apk\anteriores\PausaTV-2.2.apk.sha256 -R %R% --clobber) || gh release create v2.2 apk\anteriores\PausaTV-2.2.apk apk\anteriores\PausaTV-2.2.apk.sha256 -R %R% --target 237c988da95a88ad4a4ec4d95b0bffb16e836c1a --title "TV Timer 2.2" --notes-file versiones\2.2.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.2
gh release view v2.3 -R %R% >nul 2>&1 && (gh release upload v2.3 apk\anteriores\PausaTV-2.3-directa.apk apk\anteriores\PausaTV-2.3-directa.apk.sha256 apk\anteriores\PausaTV-2.3.apk apk\anteriores\PausaTV-2.3.apk.sha256 -R %R% --clobber) || gh release create v2.3 apk\anteriores\PausaTV-2.3-directa.apk apk\anteriores\PausaTV-2.3-directa.apk.sha256 apk\anteriores\PausaTV-2.3.apk apk\anteriores\PausaTV-2.3.apk.sha256 -R %R% --target d3da117aeb63af4d185ed3e7cf540061ae789360 --title "TV Timer 2.3" --notes-file versiones\2.3.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.3
gh release view v2.6 -R %R% >nul 2>&1 && (gh release upload v2.6 apk\anteriores\PausaTV-2.6-directa.apk apk\anteriores\PausaTV-2.6-directa.apk.sha256 apk\anteriores\PausaTV-2.6.apk apk\anteriores\PausaTV-2.6.apk.sha256 -R %R% --clobber) || gh release create v2.6 apk\anteriores\PausaTV-2.6-directa.apk apk\anteriores\PausaTV-2.6-directa.apk.sha256 apk\anteriores\PausaTV-2.6.apk apk\anteriores\PausaTV-2.6.apk.sha256 -R %R% --target 7b321d9ae20fae2037d6a3955de8c7f233756687 --title "TV Timer 2.6" --notes-file versiones\2.6.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.6
gh release view v2.7 -R %R% >nul 2>&1 && (gh release upload v2.7 apk\anteriores\PausaTV-2.7-directa.apk apk\anteriores\PausaTV-2.7-directa.apk.sha256 apk\anteriores\PausaTV-2.7.apk apk\anteriores\PausaTV-2.7.apk.sha256 -R %R% --clobber) || gh release create v2.7 apk\anteriores\PausaTV-2.7-directa.apk apk\anteriores\PausaTV-2.7-directa.apk.sha256 apk\anteriores\PausaTV-2.7.apk apk\anteriores\PausaTV-2.7.apk.sha256 -R %R% --target 246aae9d126713d94e05d32476671109c4febc45 --title "TV Timer 2.7" --notes-file versiones\2.7.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.7
gh release view v2.8 -R %R% >nul 2>&1 && (gh release upload v2.8 apk\anteriores\PausaTV-2.8-directa.apk apk\anteriores\PausaTV-2.8-directa.apk.sha256 apk\anteriores\PausaTV-2.8.apk apk\anteriores\PausaTV-2.8.apk.sha256 -R %R% --clobber) || gh release create v2.8 apk\anteriores\PausaTV-2.8-directa.apk apk\anteriores\PausaTV-2.8-directa.apk.sha256 apk\anteriores\PausaTV-2.8.apk apk\anteriores\PausaTV-2.8.apk.sha256 -R %R% --target 669bf344ed53984bffa7e4e32ee728c48ac57662 --title "TV Timer 2.8" --notes-file versiones\2.8.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.8
gh release view v2.9 -R %R% >nul 2>&1 && (gh release upload v2.9 apk\anteriores\PausaTV-2.9-directa.apk apk\anteriores\PausaTV-2.9-directa.apk.sha256 apk\anteriores\PausaTV-2.9.apk apk\anteriores\PausaTV-2.9.apk.sha256 -R %R% --clobber) || gh release create v2.9 apk\anteriores\PausaTV-2.9-directa.apk apk\anteriores\PausaTV-2.9-directa.apk.sha256 apk\anteriores\PausaTV-2.9.apk apk\anteriores\PausaTV-2.9.apk.sha256 -R %R% --target b53339e2addd7b650620553f5516370285460a7b --title "TV Timer 2.9" --notes-file versiones\2.9.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.9
gh release view v2.10 -R %R% >nul 2>&1 && (gh release upload v2.10 apk\anteriores\PausaTV-2.10-directa.apk apk\anteriores\PausaTV-2.10-directa.apk.sha256 apk\anteriores\PausaTV-2.10.apk apk\anteriores\PausaTV-2.10.apk.sha256 -R %R% --clobber) || gh release create v2.10 apk\anteriores\PausaTV-2.10-directa.apk apk\anteriores\PausaTV-2.10-directa.apk.sha256 apk\anteriores\PausaTV-2.10.apk apk\anteriores\PausaTV-2.10.apk.sha256 -R %R% --target d43a781cb18693baacb8bb44407a94c1c67764f6 --title "TV Timer 2.10" --notes-file versiones\2.10.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.10
gh release view v2.11 -R %R% >nul 2>&1 && (gh release upload v2.11 apk\anteriores\PausaTV-2.11-directa.apk apk\anteriores\PausaTV-2.11-directa.apk.sha256 apk\anteriores\PausaTV-2.11.apk apk\anteriores\PausaTV-2.11.apk.sha256 -R %R% --clobber) || gh release create v2.11 apk\anteriores\PausaTV-2.11-directa.apk apk\anteriores\PausaTV-2.11-directa.apk.sha256 apk\anteriores\PausaTV-2.11.apk apk\anteriores\PausaTV-2.11.apk.sha256 -R %R% --target 2d081b9cc215b1f9fed0dd7f55b4ad297dca3eaa --title "TV Timer 2.11" --notes-file versiones\2.11.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.11
gh release view v2.12 -R %R% >nul 2>&1 && (gh release upload v2.12 apk\anteriores\PausaTV-2.12-directa.apk apk\anteriores\PausaTV-2.12-directa.apk.sha256 apk\anteriores\PausaTV-2.12.apk apk\anteriores\PausaTV-2.12.apk.sha256 -R %R% --clobber) || gh release create v2.12 apk\anteriores\PausaTV-2.12-directa.apk apk\anteriores\PausaTV-2.12-directa.apk.sha256 apk\anteriores\PausaTV-2.12.apk apk\anteriores\PausaTV-2.12.apk.sha256 -R %R% --target 65b9a67c720253a8c2075b2c89a61cb2bfdf2bec --title "TV Timer 2.12" --notes-file versiones\2.12.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.12
gh release view v2.13 -R %R% >nul 2>&1 && (gh release upload v2.13 apk\anteriores\PausaTV-2.13-directa.apk apk\anteriores\PausaTV-2.13-directa.apk.sha256 apk\anteriores\PausaTV-2.13.apk apk\anteriores\PausaTV-2.13.apk.sha256 -R %R% --clobber) || gh release create v2.13 apk\anteriores\PausaTV-2.13-directa.apk apk\anteriores\PausaTV-2.13-directa.apk.sha256 apk\anteriores\PausaTV-2.13.apk apk\anteriores\PausaTV-2.13.apk.sha256 -R %R% --target 9226a9846c7b961535ed539d930393626077ccc3 --title "TV Timer 2.13" --notes-file versiones\2.13.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.13
gh release view v2.14 -R %R% >nul 2>&1 && (gh release upload v2.14 apk\anteriores\TV-Timer-2.14-directa.apk apk\anteriores\TV-Timer-2.14-directa.apk.sha256 apk\anteriores\TV-Timer-2.14.apk apk\anteriores\TV-Timer-2.14.apk.sha256 -R %R% --clobber) || gh release create v2.14 apk\anteriores\TV-Timer-2.14-directa.apk apk\anteriores\TV-Timer-2.14-directa.apk.sha256 apk\anteriores\TV-Timer-2.14.apk apk\anteriores\TV-Timer-2.14.apk.sha256 -R %R% --target 9a1f4f2a5121353421cbd403de2cf58b94f835c4 --title "TV Timer 2.14" --notes-file versiones\2.14.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 2.14
gh release view v3.0 -R %R% >nul 2>&1 && (gh release upload v3.0 apk\anteriores\TV-Timer-3.0-directa.apk apk\anteriores\TV-Timer-3.0-directa.apk.sha256 apk\anteriores\TV-Timer-3.0.apk apk\anteriores\TV-Timer-3.0.apk.sha256 -R %R% --clobber) || gh release create v3.0 apk\anteriores\TV-Timer-3.0-directa.apk apk\anteriores\TV-Timer-3.0-directa.apk.sha256 apk\anteriores\TV-Timer-3.0.apk apk\anteriores\TV-Timer-3.0.apk.sha256 -R %R% --target 80742387be1ec327cf61b6e23a4ddbb482c5f8d8 --title "TV Timer 3.0" --notes-file versiones\3.0.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.0
gh release view v3.1 -R %R% >nul 2>&1 && (gh release upload v3.1 apk\anteriores\TV-Timer-3.1-directa.apk apk\anteriores\TV-Timer-3.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.1.apk apk\anteriores\TV-Timer-3.1.apk.sha256 -R %R% --clobber) || gh release create v3.1 apk\anteriores\TV-Timer-3.1-directa.apk apk\anteriores\TV-Timer-3.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.1.apk apk\anteriores\TV-Timer-3.1.apk.sha256 -R %R% --target 36d989b3c81fabe06e300b1da18f3c5adb0969f0 --title "TV Timer 3.1" --notes-file versiones\3.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.1
gh release view v3.2 -R %R% >nul 2>&1 && (gh release upload v3.2 apk\anteriores\TV-Timer-3.2-directa.apk apk\anteriores\TV-Timer-3.2-directa.apk.sha256 apk\anteriores\TV-Timer-3.2.apk apk\anteriores\TV-Timer-3.2.apk.sha256 -R %R% --clobber) || gh release create v3.2 apk\anteriores\TV-Timer-3.2-directa.apk apk\anteriores\TV-Timer-3.2-directa.apk.sha256 apk\anteriores\TV-Timer-3.2.apk apk\anteriores\TV-Timer-3.2.apk.sha256 -R %R% --target 2362212766accb3d2d106c6eba0f5bc3253027a7 --title "TV Timer 3.2" --notes-file versiones\3.2.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.2
gh release view v3.3 -R %R% >nul 2>&1 && (gh release upload v3.3 apk\anteriores\TV-Timer-3.3-directa.apk apk\anteriores\TV-Timer-3.3-directa.apk.sha256 apk\anteriores\TV-Timer-3.3.apk apk\anteriores\TV-Timer-3.3.apk.sha256 -R %R% --clobber) || gh release create v3.3 apk\anteriores\TV-Timer-3.3-directa.apk apk\anteriores\TV-Timer-3.3-directa.apk.sha256 apk\anteriores\TV-Timer-3.3.apk apk\anteriores\TV-Timer-3.3.apk.sha256 -R %R% --target 1307de1e7c66642264f46fb18024f47f6b3bc878 --title "TV Timer 3.3" --notes-file versiones\3.3.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.3
gh release view v3.4 -R %R% >nul 2>&1 && (gh release upload v3.4 apk\anteriores\TV-Timer-3.4-directa.apk apk\anteriores\TV-Timer-3.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.4.apk apk\anteriores\TV-Timer-3.4.apk.sha256 -R %R% --clobber) || gh release create v3.4 apk\anteriores\TV-Timer-3.4-directa.apk apk\anteriores\TV-Timer-3.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.4.apk apk\anteriores\TV-Timer-3.4.apk.sha256 -R %R% --target 56fa6ebf053f75d55f0214a2233c3ad05b3f1683 --title "TV Timer 3.4" --notes-file versiones\3.4.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.4
gh release view v3.5 -R %R% >nul 2>&1 && (gh release upload v3.5 apk\anteriores\TV-Timer-3.5-directa.apk apk\anteriores\TV-Timer-3.5-directa.apk.sha256 apk\anteriores\TV-Timer-3.5.apk apk\anteriores\TV-Timer-3.5.apk.sha256 -R %R% --clobber) || gh release create v3.5 apk\anteriores\TV-Timer-3.5-directa.apk apk\anteriores\TV-Timer-3.5-directa.apk.sha256 apk\anteriores\TV-Timer-3.5.apk apk\anteriores\TV-Timer-3.5.apk.sha256 -R %R% --target 7b0bb57bd3ebea8b64d9e252c79c1e71b67efe89 --title "TV Timer 3.5" --notes-file versiones\3.5.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.5
gh release view v3.6 -R %R% >nul 2>&1 && (gh release upload v3.6 apk\anteriores\TV-Timer-3.6-directa.apk apk\anteriores\TV-Timer-3.6-directa.apk.sha256 apk\anteriores\TV-Timer-3.6.apk apk\anteriores\TV-Timer-3.6.apk.sha256 -R %R% --clobber) || gh release create v3.6 apk\anteriores\TV-Timer-3.6-directa.apk apk\anteriores\TV-Timer-3.6-directa.apk.sha256 apk\anteriores\TV-Timer-3.6.apk apk\anteriores\TV-Timer-3.6.apk.sha256 -R %R% --target 244bb5107f50840dfb8b71c14e89a78e22d1afcb --title "TV Timer 3.6" --notes-file versiones\3.6.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.6
gh release view v3.7 -R %R% >nul 2>&1 && (gh release upload v3.7 apk\anteriores\TV-Timer-3.7-directa.apk apk\anteriores\TV-Timer-3.7-directa.apk.sha256 apk\anteriores\TV-Timer-3.7.apk apk\anteriores\TV-Timer-3.7.apk.sha256 -R %R% --clobber) || gh release create v3.7 apk\anteriores\TV-Timer-3.7-directa.apk apk\anteriores\TV-Timer-3.7-directa.apk.sha256 apk\anteriores\TV-Timer-3.7.apk apk\anteriores\TV-Timer-3.7.apk.sha256 -R %R% --target 96ec52c5d8240eb806444bafc606a2f13c9b7d72 --title "TV Timer 3.7" --notes-file versiones\3.7.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.7
gh release view v3.8 -R %R% >nul 2>&1 && (gh release upload v3.8 apk\anteriores\TV-Timer-3.8-directa.apk apk\anteriores\TV-Timer-3.8-directa.apk.sha256 apk\anteriores\TV-Timer-3.8.apk apk\anteriores\TV-Timer-3.8.apk.sha256 -R %R% --clobber) || gh release create v3.8 apk\anteriores\TV-Timer-3.8-directa.apk apk\anteriores\TV-Timer-3.8-directa.apk.sha256 apk\anteriores\TV-Timer-3.8.apk apk\anteriores\TV-Timer-3.8.apk.sha256 -R %R% --target e6b8d51158bb56bbdc128083877295c30ea0a6ea --title "TV Timer 3.8" --notes-file versiones\3.8.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.8
gh release view v3.9 -R %R% >nul 2>&1 && (gh release upload v3.9 apk\anteriores\TV-Timer-3.9-directa.apk apk\anteriores\TV-Timer-3.9-directa.apk.sha256 apk\anteriores\TV-Timer-3.9.apk apk\anteriores\TV-Timer-3.9.apk.sha256 -R %R% --clobber) || gh release create v3.9 apk\anteriores\TV-Timer-3.9-directa.apk apk\anteriores\TV-Timer-3.9-directa.apk.sha256 apk\anteriores\TV-Timer-3.9.apk apk\anteriores\TV-Timer-3.9.apk.sha256 -R %R% --target 70dbd9f9c800d0465781d94e724461c92225b0d0 --title "TV Timer 3.9" --notes-file versiones\3.9.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.9
gh release view v3.10 -R %R% >nul 2>&1 && (gh release upload v3.10 apk\anteriores\TV-Timer-3.10-directa.apk apk\anteriores\TV-Timer-3.10-directa.apk.sha256 apk\anteriores\TV-Timer-3.10.apk apk\anteriores\TV-Timer-3.10.apk.sha256 -R %R% --clobber) || gh release create v3.10 apk\anteriores\TV-Timer-3.10-directa.apk apk\anteriores\TV-Timer-3.10-directa.apk.sha256 apk\anteriores\TV-Timer-3.10.apk apk\anteriores\TV-Timer-3.10.apk.sha256 -R %R% --target fd4401217184b37cfedbef7737d87a9623216c79 --title "TV Timer 3.10" --notes-file versiones\3.10.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.10
gh release view v3.11 -R %R% >nul 2>&1 && (gh release upload v3.11 apk\anteriores\TV-Timer-3.11-directa.apk apk\anteriores\TV-Timer-3.11-directa.apk.sha256 apk\anteriores\TV-Timer-3.11.apk apk\anteriores\TV-Timer-3.11.apk.sha256 -R %R% --clobber) || gh release create v3.11 apk\anteriores\TV-Timer-3.11-directa.apk apk\anteriores\TV-Timer-3.11-directa.apk.sha256 apk\anteriores\TV-Timer-3.11.apk apk\anteriores\TV-Timer-3.11.apk.sha256 -R %R% --target d5724a94de1022fab0c4cb23847b4cc42473da7c --title "TV Timer 3.11" --notes-file versiones\3.11.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.11
gh release view v3.12 -R %R% >nul 2>&1 && (gh release upload v3.12 apk\anteriores\TV-Timer-3.12-directa.apk apk\anteriores\TV-Timer-3.12-directa.apk.sha256 apk\anteriores\TV-Timer-3.12.apk apk\anteriores\TV-Timer-3.12.apk.sha256 -R %R% --clobber) || gh release create v3.12 apk\anteriores\TV-Timer-3.12-directa.apk apk\anteriores\TV-Timer-3.12-directa.apk.sha256 apk\anteriores\TV-Timer-3.12.apk apk\anteriores\TV-Timer-3.12.apk.sha256 -R %R% --target 4940f6d73a01e2a5cac1e1c26230fe02ae30e6af --title "TV Timer 3.12" --notes-file versiones\3.12.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.12
gh release view v3.13 -R %R% >nul 2>&1 && (gh release upload v3.13 apk\anteriores\TV-Timer-3.13-directa.apk apk\anteriores\TV-Timer-3.13-directa.apk.sha256 apk\anteriores\TV-Timer-3.13.apk apk\anteriores\TV-Timer-3.13.apk.sha256 -R %R% --clobber) || gh release create v3.13 apk\anteriores\TV-Timer-3.13-directa.apk apk\anteriores\TV-Timer-3.13-directa.apk.sha256 apk\anteriores\TV-Timer-3.13.apk apk\anteriores\TV-Timer-3.13.apk.sha256 -R %R% --target ca416fc9c5b57754c3b44a27a807ecaefceb01e5 --title "TV Timer 3.13" --notes-file versiones\3.13.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.13
gh release view v3.14 -R %R% >nul 2>&1 && (gh release upload v3.14 apk\anteriores\TV-Timer-3.14-directa.apk apk\anteriores\TV-Timer-3.14-directa.apk.sha256 apk\anteriores\TV-Timer-3.14.apk apk\anteriores\TV-Timer-3.14.apk.sha256 -R %R% --clobber) || gh release create v3.14 apk\anteriores\TV-Timer-3.14-directa.apk apk\anteriores\TV-Timer-3.14-directa.apk.sha256 apk\anteriores\TV-Timer-3.14.apk apk\anteriores\TV-Timer-3.14.apk.sha256 -R %R% --target c5a2cdafd57a54b0696b123baecd9577d72a3870 --title "TV Timer 3.14" --notes-file versiones\3.14.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.14
gh release view v3.15 -R %R% >nul 2>&1 && (gh release upload v3.15 apk\anteriores\TV-Timer-3.15-directa.apk apk\anteriores\TV-Timer-3.15-directa.apk.sha256 apk\anteriores\TV-Timer-3.15.apk apk\anteriores\TV-Timer-3.15.apk.sha256 -R %R% --clobber) || gh release create v3.15 apk\anteriores\TV-Timer-3.15-directa.apk apk\anteriores\TV-Timer-3.15-directa.apk.sha256 apk\anteriores\TV-Timer-3.15.apk apk\anteriores\TV-Timer-3.15.apk.sha256 -R %R% --target f1ae7205f06e79fd7a82520641792955246b2c3f --title "TV Timer 3.15" --notes-file versiones\3.15.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.15
gh release view v3.16 -R %R% >nul 2>&1 && (gh release upload v3.16 apk\anteriores\TV-Timer-3.16-directa.apk apk\anteriores\TV-Timer-3.16-directa.apk.sha256 apk\anteriores\TV-Timer-3.16.apk apk\anteriores\TV-Timer-3.16.apk.sha256 -R %R% --clobber) || gh release create v3.16 apk\anteriores\TV-Timer-3.16-directa.apk apk\anteriores\TV-Timer-3.16-directa.apk.sha256 apk\anteriores\TV-Timer-3.16.apk apk\anteriores\TV-Timer-3.16.apk.sha256 -R %R% --target 70618f43cd913e53abef9cd1f5cc94638cb6c54f --title "TV Timer 3.16" --notes-file versiones\3.16.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.16
gh release view v3.17 -R %R% >nul 2>&1 && (gh release upload v3.17 apk\anteriores\TV-Timer-3.17-directa.apk apk\anteriores\TV-Timer-3.17-directa.apk.sha256 apk\anteriores\TV-Timer-3.17.apk apk\anteriores\TV-Timer-3.17.apk.sha256 -R %R% --clobber) || gh release create v3.17 apk\anteriores\TV-Timer-3.17-directa.apk apk\anteriores\TV-Timer-3.17-directa.apk.sha256 apk\anteriores\TV-Timer-3.17.apk apk\anteriores\TV-Timer-3.17.apk.sha256 -R %R% --target cf2e39bedaaf61d6faef13b3d8bcb240f29235b0 --title "TV Timer 3.17" --notes-file versiones\3.17.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.17
gh release view v3.18 -R %R% >nul 2>&1 && (gh release upload v3.18 apk\anteriores\TV-Timer-3.18-directa.apk apk\anteriores\TV-Timer-3.18-directa.apk.sha256 apk\anteriores\TV-Timer-3.18.apk apk\anteriores\TV-Timer-3.18.apk.sha256 -R %R% --clobber) || gh release create v3.18 apk\anteriores\TV-Timer-3.18-directa.apk apk\anteriores\TV-Timer-3.18-directa.apk.sha256 apk\anteriores\TV-Timer-3.18.apk apk\anteriores\TV-Timer-3.18.apk.sha256 -R %R% --target aeba2a55cb8ea39cf26e02c16b0421a35904cd0e --title "TV Timer 3.18" --notes-file versiones\3.18.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.18
gh release view v3.19 -R %R% >nul 2>&1 && (gh release upload v3.19 apk\anteriores\TV-Timer-3.19-directa.apk apk\anteriores\TV-Timer-3.19-directa.apk.sha256 apk\anteriores\TV-Timer-3.19.apk apk\anteriores\TV-Timer-3.19.apk.sha256 -R %R% --clobber) || gh release create v3.19 apk\anteriores\TV-Timer-3.19-directa.apk apk\anteriores\TV-Timer-3.19-directa.apk.sha256 apk\anteriores\TV-Timer-3.19.apk apk\anteriores\TV-Timer-3.19.apk.sha256 -R %R% --target ad66c9b75ca8a8d3017ab231d9cc7acec6cb5185 --title "TV Timer 3.19" --notes-file versiones\3.19.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.19
gh release view v3.20 -R %R% >nul 2>&1 && (gh release upload v3.20 apk\anteriores\TV-Timer-3.20-directa.apk apk\anteriores\TV-Timer-3.20-directa.apk.sha256 apk\anteriores\TV-Timer-3.20.apk apk\anteriores\TV-Timer-3.20.apk.sha256 -R %R% --clobber) || gh release create v3.20 apk\anteriores\TV-Timer-3.20-directa.apk apk\anteriores\TV-Timer-3.20-directa.apk.sha256 apk\anteriores\TV-Timer-3.20.apk apk\anteriores\TV-Timer-3.20.apk.sha256 -R %R% --target cabd4f4efd612085fdf1db18e5b60ecb6c51bec4 --title "TV Timer 3.20" --notes-file versiones\3.20.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.20
gh release view v3.21 -R %R% >nul 2>&1 && (gh release upload v3.21 apk\anteriores\TV-Timer-3.21-directa.apk apk\anteriores\TV-Timer-3.21-directa.apk.sha256 apk\anteriores\TV-Timer-3.21.apk apk\anteriores\TV-Timer-3.21.apk.sha256 -R %R% --clobber) || gh release create v3.21 apk\anteriores\TV-Timer-3.21-directa.apk apk\anteriores\TV-Timer-3.21-directa.apk.sha256 apk\anteriores\TV-Timer-3.21.apk apk\anteriores\TV-Timer-3.21.apk.sha256 -R %R% --target 68c0651d6aa30ce60f073ecf5f41d7d60aa4af40 --title "TV Timer 3.21" --notes-file versiones\3.21.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.21
gh release view v3.22 -R %R% >nul 2>&1 && (gh release upload v3.22 apk\anteriores\TV-Timer-3.22-directa.apk apk\anteriores\TV-Timer-3.22-directa.apk.sha256 apk\anteriores\TV-Timer-3.22.apk apk\anteriores\TV-Timer-3.22.apk.sha256 -R %R% --clobber) || gh release create v3.22 apk\anteriores\TV-Timer-3.22-directa.apk apk\anteriores\TV-Timer-3.22-directa.apk.sha256 apk\anteriores\TV-Timer-3.22.apk apk\anteriores\TV-Timer-3.22.apk.sha256 -R %R% --target e0bc552fd1794ef2eebecd9f7c63c762be3ecd94 --title "TV Timer 3.22" --notes-file versiones\3.22.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.22
gh release view v3.23 -R %R% >nul 2>&1 && (gh release upload v3.23 apk\anteriores\TV-Timer-3.23-directa.apk apk\anteriores\TV-Timer-3.23-directa.apk.sha256 apk\anteriores\TV-Timer-3.23.apk apk\anteriores\TV-Timer-3.23.apk.sha256 -R %R% --clobber) || gh release create v3.23 apk\anteriores\TV-Timer-3.23-directa.apk apk\anteriores\TV-Timer-3.23-directa.apk.sha256 apk\anteriores\TV-Timer-3.23.apk apk\anteriores\TV-Timer-3.23.apk.sha256 -R %R% --target 38abf4db5a1cb9e2b7a22606ba6cca83bc7374d2 --title "TV Timer 3.23" --notes-file versiones\3.23.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.23
gh release view v3.24 -R %R% >nul 2>&1 && (gh release upload v3.24 apk\anteriores\TV-Timer-3.24-directa.apk apk\anteriores\TV-Timer-3.24-directa.apk.sha256 apk\anteriores\TV-Timer-3.24.apk apk\anteriores\TV-Timer-3.24.apk.sha256 -R %R% --clobber) || gh release create v3.24 apk\anteriores\TV-Timer-3.24-directa.apk apk\anteriores\TV-Timer-3.24-directa.apk.sha256 apk\anteriores\TV-Timer-3.24.apk apk\anteriores\TV-Timer-3.24.apk.sha256 -R %R% --target a757ec3743840ce93f60d20c5e7ab47d395e80c2 --title "TV Timer 3.24" --notes-file versiones\3.24.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.24
gh release view v3.25 -R %R% >nul 2>&1 && (gh release upload v3.25 apk\anteriores\TV-Timer-3.25-directa.apk apk\anteriores\TV-Timer-3.25-directa.apk.sha256 apk\anteriores\TV-Timer-3.25.apk apk\anteriores\TV-Timer-3.25.apk.sha256 -R %R% --clobber) || gh release create v3.25 apk\anteriores\TV-Timer-3.25-directa.apk apk\anteriores\TV-Timer-3.25-directa.apk.sha256 apk\anteriores\TV-Timer-3.25.apk apk\anteriores\TV-Timer-3.25.apk.sha256 -R %R% --target 9b1242a9a6db8558bc6c9d63fcc21bef86dbe7f0 --title "TV Timer 3.25" --notes-file versiones\3.25.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.25
gh release view v3.26 -R %R% >nul 2>&1 && (gh release upload v3.26 apk\anteriores\TV-Timer-3.26-directa.apk apk\anteriores\TV-Timer-3.26-directa.apk.sha256 apk\anteriores\TV-Timer-3.26.apk apk\anteriores\TV-Timer-3.26.apk.sha256 -R %R% --clobber) || gh release create v3.26 apk\anteriores\TV-Timer-3.26-directa.apk apk\anteriores\TV-Timer-3.26-directa.apk.sha256 apk\anteriores\TV-Timer-3.26.apk apk\anteriores\TV-Timer-3.26.apk.sha256 -R %R% --target 099750b5c961cd473ac100cead40205206ce45c1 --title "TV Timer 3.26" --notes-file versiones\3.26.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.26
gh release view v3.27 -R %R% >nul 2>&1 && (gh release upload v3.27 apk\anteriores\TV-Timer-3.27-directa.apk apk\anteriores\TV-Timer-3.27-directa.apk.sha256 apk\anteriores\TV-Timer-3.27.apk apk\anteriores\TV-Timer-3.27.apk.sha256 -R %R% --clobber) || gh release create v3.27 apk\anteriores\TV-Timer-3.27-directa.apk apk\anteriores\TV-Timer-3.27-directa.apk.sha256 apk\anteriores\TV-Timer-3.27.apk apk\anteriores\TV-Timer-3.27.apk.sha256 -R %R% --target d3978b091b21bb626883a48f5eb92e02c04cabe2 --title "TV Timer 3.27" --notes-file versiones\3.27.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.27
gh release view v3.28 -R %R% >nul 2>&1 && (gh release upload v3.28 apk\anteriores\TV-Timer-3.28-directa.apk apk\anteriores\TV-Timer-3.28-directa.apk.sha256 apk\anteriores\TV-Timer-3.28.apk apk\anteriores\TV-Timer-3.28.apk.sha256 -R %R% --clobber) || gh release create v3.28 apk\anteriores\TV-Timer-3.28-directa.apk apk\anteriores\TV-Timer-3.28-directa.apk.sha256 apk\anteriores\TV-Timer-3.28.apk apk\anteriores\TV-Timer-3.28.apk.sha256 -R %R% --target 0d395d4813ce9e5ca98c39ccefa922265d996ed5 --title "TV Timer 3.28" --notes-file versiones\3.28.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.28
gh release view v3.29 -R %R% >nul 2>&1 && (gh release upload v3.29 apk\anteriores\TV-Timer-3.29-directa.apk apk\anteriores\TV-Timer-3.29-directa.apk.sha256 apk\anteriores\TV-Timer-3.29.apk apk\anteriores\TV-Timer-3.29.apk.sha256 -R %R% --clobber) || gh release create v3.29 apk\anteriores\TV-Timer-3.29-directa.apk apk\anteriores\TV-Timer-3.29-directa.apk.sha256 apk\anteriores\TV-Timer-3.29.apk apk\anteriores\TV-Timer-3.29.apk.sha256 -R %R% --target 1d894f6ec14b8af341559d3599023a14489d69bc --title "TV Timer 3.29" --notes-file versiones\3.29.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.29
gh release view v3.30 -R %R% >nul 2>&1 && (gh release upload v3.30 apk\anteriores\TV-Timer-3.30-directa.apk apk\anteriores\TV-Timer-3.30-directa.apk.sha256 apk\anteriores\TV-Timer-3.30.apk apk\anteriores\TV-Timer-3.30.apk.sha256 -R %R% --clobber) || gh release create v3.30 apk\anteriores\TV-Timer-3.30-directa.apk apk\anteriores\TV-Timer-3.30-directa.apk.sha256 apk\anteriores\TV-Timer-3.30.apk apk\anteriores\TV-Timer-3.30.apk.sha256 -R %R% --target 7af5fbd5563425fd8fd6f1bc6f71b3575242aa58 --title "TV Timer 3.30" --notes-file versiones\3.30.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.30
gh release view v3.31 -R %R% >nul 2>&1 && (gh release upload v3.31 apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 -R %R% --clobber) || gh release create v3.31 apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 -R %R% --target 3d750e6e2bee2d6fba5027e3f11a4fa1f19407ba --title "TV Timer 3.31" --notes-file versiones\3.31.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.31
gh release view v3.32 -R %R% >nul 2>&1 && (gh release upload v3.32 apk\anteriores\TV-Timer-3.32-directa.apk apk\anteriores\TV-Timer-3.32-directa.apk.sha256 apk\anteriores\TV-Timer-3.32.apk apk\anteriores\TV-Timer-3.32.apk.sha256 -R %R% --clobber) || gh release create v3.32 apk\anteriores\TV-Timer-3.32-directa.apk apk\anteriores\TV-Timer-3.32-directa.apk.sha256 apk\anteriores\TV-Timer-3.32.apk apk\anteriores\TV-Timer-3.32.apk.sha256 -R %R% --target ed9d3f2a72af0f2fe7663667843dcf3467eaa03f --title "TV Timer 3.32" --notes-file versiones\3.32.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.32
gh release view v3.33 -R %R% >nul 2>&1 && (gh release upload v3.33 apk\anteriores\TV-Timer-3.33-directa.apk apk\anteriores\TV-Timer-3.33-directa.apk.sha256 apk\anteriores\TV-Timer-3.33.apk apk\anteriores\TV-Timer-3.33.apk.sha256 -R %R% --clobber) || gh release create v3.33 apk\anteriores\TV-Timer-3.33-directa.apk apk\anteriores\TV-Timer-3.33-directa.apk.sha256 apk\anteriores\TV-Timer-3.33.apk apk\anteriores\TV-Timer-3.33.apk.sha256 -R %R% --target feea06dab2d820b9497654e7b325d6e6ddbea1ec --title "TV Timer 3.33" --notes-file versiones\3.33.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.33
gh release view v3.34 -R %R% >nul 2>&1 && (gh release upload v3.34 apk\anteriores\TV-Timer-3.34-directa.apk apk\anteriores\TV-Timer-3.34-directa.apk.sha256 apk\anteriores\TV-Timer-3.34.apk apk\anteriores\TV-Timer-3.34.apk.sha256 -R %R% --clobber) || gh release create v3.34 apk\anteriores\TV-Timer-3.34-directa.apk apk\anteriores\TV-Timer-3.34-directa.apk.sha256 apk\anteriores\TV-Timer-3.34.apk apk\anteriores\TV-Timer-3.34.apk.sha256 -R %R% --target d3a16264c69282f31506f440d9e8be7bc7f46d93 --title "TV Timer 3.34" --notes-file versiones\3.34.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.34
gh release view v3.35 -R %R% >nul 2>&1 && (gh release upload v3.35 apk\anteriores\TV-Timer-3.35-directa.apk apk\anteriores\TV-Timer-3.35-directa.apk.sha256 apk\anteriores\TV-Timer-3.35.apk apk\anteriores\TV-Timer-3.35.apk.sha256 -R %R% --clobber) || gh release create v3.35 apk\anteriores\TV-Timer-3.35-directa.apk apk\anteriores\TV-Timer-3.35-directa.apk.sha256 apk\anteriores\TV-Timer-3.35.apk apk\anteriores\TV-Timer-3.35.apk.sha256 -R %R% --target 16123d5e5ee78daa9a393014abcebaab1932f31b --title "TV Timer 3.35" --notes-file versiones\3.35.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.35
gh release view v3.36 -R %R% >nul 2>&1 && (gh release upload v3.36 apk\anteriores\TV-Timer-3.36-directa.apk apk\anteriores\TV-Timer-3.36-directa.apk.sha256 apk\anteriores\TV-Timer-3.36.apk apk\anteriores\TV-Timer-3.36.apk.sha256 -R %R% --clobber) || gh release create v3.36 apk\anteriores\TV-Timer-3.36-directa.apk apk\anteriores\TV-Timer-3.36-directa.apk.sha256 apk\anteriores\TV-Timer-3.36.apk apk\anteriores\TV-Timer-3.36.apk.sha256 -R %R% --target 11ae71426e216f48ffbd621c939899d8c443ad27 --title "TV Timer 3.36" --notes-file versiones\3.36.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.36
gh release view v3.37 -R %R% >nul 2>&1 && (gh release upload v3.37 apk\anteriores\TV-Timer-3.37-directa.apk apk\anteriores\TV-Timer-3.37-directa.apk.sha256 apk\anteriores\TV-Timer-3.37.apk apk\anteriores\TV-Timer-3.37.apk.sha256 -R %R% --clobber) || gh release create v3.37 apk\anteriores\TV-Timer-3.37-directa.apk apk\anteriores\TV-Timer-3.37-directa.apk.sha256 apk\anteriores\TV-Timer-3.37.apk apk\anteriores\TV-Timer-3.37.apk.sha256 -R %R% --target 779830319a9e71c9124d91a98e2766ee834316be --title "TV Timer 3.37" --notes-file versiones\3.37.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.37
gh release view v3.38 -R %R% >nul 2>&1 && (gh release upload v3.38 apk\anteriores\TV-Timer-3.38-directa.apk apk\anteriores\TV-Timer-3.38-directa.apk.sha256 apk\anteriores\TV-Timer-3.38.apk apk\anteriores\TV-Timer-3.38.apk.sha256 -R %R% --clobber) || gh release create v3.38 apk\anteriores\TV-Timer-3.38-directa.apk apk\anteriores\TV-Timer-3.38-directa.apk.sha256 apk\anteriores\TV-Timer-3.38.apk apk\anteriores\TV-Timer-3.38.apk.sha256 -R %R% --target 057c5b347660ed4e9673749ea07edcfd43f17be6 --title "TV Timer 3.38" --notes-file versiones\3.38.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.38
gh release view v3.39 -R %R% >nul 2>&1 && (gh release upload v3.39 apk\anteriores\TV-Timer-3.39-directa.apk apk\anteriores\TV-Timer-3.39-directa.apk.sha256 apk\anteriores\TV-Timer-3.39.apk apk\anteriores\TV-Timer-3.39.apk.sha256 -R %R% --clobber) || gh release create v3.39 apk\anteriores\TV-Timer-3.39-directa.apk apk\anteriores\TV-Timer-3.39-directa.apk.sha256 apk\anteriores\TV-Timer-3.39.apk apk\anteriores\TV-Timer-3.39.apk.sha256 -R %R% --target 7bbc25fbb58ce476a6bc51bfda6fe9a4101d1718 --title "TV Timer 3.39" --notes-file versiones\3.39.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.39
gh release view v3.39.1 -R %R% >nul 2>&1 && (gh release upload v3.39.1 apk\anteriores\TV-Timer-3.39.1-directa.apk apk\anteriores\TV-Timer-3.39.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.39.1.apk apk\anteriores\TV-Timer-3.39.1.apk.sha256 -R %R% --clobber) || gh release create v3.39.1 apk\anteriores\TV-Timer-3.39.1-directa.apk apk\anteriores\TV-Timer-3.39.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.39.1.apk apk\anteriores\TV-Timer-3.39.1.apk.sha256 -R %R% --target 6673fa09595f7be6d559ea9965994ecfde907ffb --title "TV Timer 3.39.1" --notes-file versiones\3.39.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.39.1
gh release view v3.40 -R %R% >nul 2>&1 && (gh release upload v3.40 apk\anteriores\TV-Timer-3.40-directa.apk apk\anteriores\TV-Timer-3.40-directa.apk.sha256 apk\anteriores\TV-Timer-3.40.apk apk\anteriores\TV-Timer-3.40.apk.sha256 -R %R% --clobber) || gh release create v3.40 apk\anteriores\TV-Timer-3.40-directa.apk apk\anteriores\TV-Timer-3.40-directa.apk.sha256 apk\anteriores\TV-Timer-3.40.apk apk\anteriores\TV-Timer-3.40.apk.sha256 -R %R% --target d5a450c0afe277f3fae550df0f09fd9d8792a841 --title "TV Timer 3.40" --notes-file versiones\3.40.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.40
gh release view v3.40.1 -R %R% >nul 2>&1 && (gh release upload v3.40.1 apk\anteriores\TV-Timer-3.40.1-directa.apk apk\anteriores\TV-Timer-3.40.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.40.1.apk apk\anteriores\TV-Timer-3.40.1.apk.sha256 -R %R% --clobber) || gh release create v3.40.1 apk\anteriores\TV-Timer-3.40.1-directa.apk apk\anteriores\TV-Timer-3.40.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.40.1.apk apk\anteriores\TV-Timer-3.40.1.apk.sha256 -R %R% --target 1499fdd4999dab2e3c220ff941d50445850ef05d --title "TV Timer 3.40.1" --notes-file versiones\3.40.1.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.40.1
gh release view v3.41 -R %R% >nul 2>&1 && (gh release upload v3.41 apk\anteriores\TV-Timer-3.41-directa.apk apk\anteriores\TV-Timer-3.41-directa.apk.sha256 apk\anteriores\TV-Timer-3.41.apk apk\anteriores\TV-Timer-3.41.apk.sha256 -R %R% --clobber) || gh release create v3.41 apk\anteriores\TV-Timer-3.41-directa.apk apk\anteriores\TV-Timer-3.41-directa.apk.sha256 apk\anteriores\TV-Timer-3.41.apk apk\anteriores\TV-Timer-3.41.apk.sha256 -R %R% --target 3dc58ca39fba41697b24ec93c1530de2eb542766 --title "TV Timer 3.41" --notes-file versiones\3.41.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.41
gh release view v3.42 -R %R% >nul 2>&1 && (gh release upload v3.42 apk\anteriores\TV-Timer-3.42-directa.apk apk\anteriores\TV-Timer-3.42-directa.apk.sha256 apk\anteriores\TV-Timer-3.42.apk apk\anteriores\TV-Timer-3.42.apk.sha256 -R %R% --clobber) || gh release create v3.42 apk\anteriores\TV-Timer-3.42-directa.apk apk\anteriores\TV-Timer-3.42-directa.apk.sha256 apk\anteriores\TV-Timer-3.42.apk apk\anteriores\TV-Timer-3.42.apk.sha256 -R %R% --target b9690bb3f857cc832ad9ca521c87682ec1a5ea2b --title "TV Timer 3.42" --notes-file versiones\3.42.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.42
gh release view v3.43.4 -R %R% >nul 2>&1 && (gh release upload v3.43.4 apk\anteriores\TV-Timer-3.43.4-directa.apk apk\anteriores\TV-Timer-3.43.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.43.4.apk apk\anteriores\TV-Timer-3.43.4.apk.sha256 -R %R% --clobber) || gh release create v3.43.4 apk\anteriores\TV-Timer-3.43.4-directa.apk apk\anteriores\TV-Timer-3.43.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.43.4.apk apk\anteriores\TV-Timer-3.43.4.apk.sha256 -R %R% --target 210522d9dc2f68c3141d8e2238e067f79ea5e51a --title "TV Timer 3.43.4" --notes-file versiones\3.43.4.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.43.4
gh release view v3.44 -R %R% >nul 2>&1 && (gh release upload v3.44 apk\anteriores\TV-Timer-3.44-directa.apk apk\anteriores\TV-Timer-3.44-directa.apk.sha256 apk\anteriores\TV-Timer-3.44.apk apk\anteriores\TV-Timer-3.44.apk.sha256 -R %R% --clobber) || gh release create v3.44 apk\anteriores\TV-Timer-3.44-directa.apk apk\anteriores\TV-Timer-3.44-directa.apk.sha256 apk\anteriores\TV-Timer-3.44.apk apk\anteriores\TV-Timer-3.44.apk.sha256 -R %R% --target 4969d1a41c9149202c4a093d1166c9f3b4163bc2 --title "TV Timer 3.44" --notes-file versiones\3.44.md --latest=false
if errorlevel 1 exit /b 1
echo Lista: 3.44
gh release view v3.45 -R %R% >nul 2>&1 && (gh release upload v3.45 apk\TV-Timer-3.45-directa.apk apk\TV-Timer-3.45-directa.apk.sha256 apk\TV-Timer-3.45.apk apk\TV-Timer-3.45.apk.sha256 -R %R% --clobber) || gh release create v3.45 apk\TV-Timer-3.45-directa.apk apk\TV-Timer-3.45-directa.apk.sha256 apk\TV-Timer-3.45.apk apk\TV-Timer-3.45.apk.sha256 -R %R% --target 32ee49813426dc55770861ba41a71e254f78e1af --title "TV Timer 3.45" --notes-file versiones\3.45.md --latest=true
if errorlevel 1 exit /b 1
echo Lista: 3.45

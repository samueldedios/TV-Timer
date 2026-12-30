@echo off
rem Crea en GitHub Releases las versiones que falten, con sus APK. Necesita GitHub CLI: https://cli.github.com
rem Una vez: gh auth login. Despues: versiones\publicar.bat   Las que ya existen no se tocan.
cd /d "%~dp0.."
gh auth status >nul 2>&1 || (echo Primero ejecuta: gh auth login & exit /b 1)
set R=samueldedios/TV-Timer
call :publicar 2.0 0e330038923c1e0824f3da958b2b38e6ee623fc9 false || exit /b 1
call :publicar 2.1 1af40258a6550896da44648ac0d65f7b7eab3abb false apk\anteriores\PausaTV-2.1.apk apk\anteriores\PausaTV-2.1.apk.sha256 || exit /b 1
call :publicar 2.2 237c988da95a88ad4a4ec4d95b0bffb16e836c1a false apk\anteriores\PausaTV-2.2.apk apk\anteriores\PausaTV-2.2.apk.sha256 || exit /b 1
call :publicar 2.3 d3da117aeb63af4d185ed3e7cf540061ae789360 false apk\anteriores\PausaTV-2.3-directa.apk apk\anteriores\PausaTV-2.3-directa.apk.sha256 apk\anteriores\PausaTV-2.3.apk apk\anteriores\PausaTV-2.3.apk.sha256 || exit /b 1
call :publicar 2.6 7b321d9ae20fae2037d6a3955de8c7f233756687 false apk\anteriores\PausaTV-2.6-directa.apk apk\anteriores\PausaTV-2.6-directa.apk.sha256 apk\anteriores\PausaTV-2.6.apk apk\anteriores\PausaTV-2.6.apk.sha256 || exit /b 1
call :publicar 2.7 246aae9d126713d94e05d32476671109c4febc45 false apk\anteriores\PausaTV-2.7-directa.apk apk\anteriores\PausaTV-2.7-directa.apk.sha256 apk\anteriores\PausaTV-2.7.apk apk\anteriores\PausaTV-2.7.apk.sha256 || exit /b 1
call :publicar 2.8 669bf344ed53984bffa7e4e32ee728c48ac57662 false apk\anteriores\PausaTV-2.8-directa.apk apk\anteriores\PausaTV-2.8-directa.apk.sha256 apk\anteriores\PausaTV-2.8.apk apk\anteriores\PausaTV-2.8.apk.sha256 || exit /b 1
call :publicar 2.9 b53339e2addd7b650620553f5516370285460a7b false apk\anteriores\PausaTV-2.9-directa.apk apk\anteriores\PausaTV-2.9-directa.apk.sha256 apk\anteriores\PausaTV-2.9.apk apk\anteriores\PausaTV-2.9.apk.sha256 || exit /b 1
call :publicar 2.10 d43a781cb18693baacb8bb44407a94c1c67764f6 false apk\anteriores\PausaTV-2.10-directa.apk apk\anteriores\PausaTV-2.10-directa.apk.sha256 apk\anteriores\PausaTV-2.10.apk apk\anteriores\PausaTV-2.10.apk.sha256 || exit /b 1
call :publicar 2.11 2d081b9cc215b1f9fed0dd7f55b4ad297dca3eaa false apk\anteriores\PausaTV-2.11-directa.apk apk\anteriores\PausaTV-2.11-directa.apk.sha256 apk\anteriores\PausaTV-2.11.apk apk\anteriores\PausaTV-2.11.apk.sha256 || exit /b 1
call :publicar 2.12 65b9a67c720253a8c2075b2c89a61cb2bfdf2bec false apk\anteriores\PausaTV-2.12-directa.apk apk\anteriores\PausaTV-2.12-directa.apk.sha256 apk\anteriores\PausaTV-2.12.apk apk\anteriores\PausaTV-2.12.apk.sha256 || exit /b 1
call :publicar 2.13 9226a9846c7b961535ed539d930393626077ccc3 false apk\anteriores\PausaTV-2.13-directa.apk apk\anteriores\PausaTV-2.13-directa.apk.sha256 apk\anteriores\PausaTV-2.13.apk apk\anteriores\PausaTV-2.13.apk.sha256 || exit /b 1
call :publicar 2.14 9a1f4f2a5121353421cbd403de2cf58b94f835c4 false apk\anteriores\TV-Timer-2.14-directa.apk apk\anteriores\TV-Timer-2.14-directa.apk.sha256 apk\anteriores\TV-Timer-2.14.apk apk\anteriores\TV-Timer-2.14.apk.sha256 || exit /b 1
call :publicar 3.0 80742387be1ec327cf61b6e23a4ddbb482c5f8d8 false apk\anteriores\TV-Timer-3.0-directa.apk apk\anteriores\TV-Timer-3.0-directa.apk.sha256 apk\anteriores\TV-Timer-3.0.apk apk\anteriores\TV-Timer-3.0.apk.sha256 || exit /b 1
call :publicar 3.1 36d989b3c81fabe06e300b1da18f3c5adb0969f0 false apk\anteriores\TV-Timer-3.1-directa.apk apk\anteriores\TV-Timer-3.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.1.apk apk\anteriores\TV-Timer-3.1.apk.sha256 || exit /b 1
call :publicar 3.2 2362212766accb3d2d106c6eba0f5bc3253027a7 false apk\anteriores\TV-Timer-3.2-directa.apk apk\anteriores\TV-Timer-3.2-directa.apk.sha256 apk\anteriores\TV-Timer-3.2.apk apk\anteriores\TV-Timer-3.2.apk.sha256 || exit /b 1
call :publicar 3.3 1307de1e7c66642264f46fb18024f47f6b3bc878 false apk\anteriores\TV-Timer-3.3-directa.apk apk\anteriores\TV-Timer-3.3-directa.apk.sha256 apk\anteriores\TV-Timer-3.3.apk apk\anteriores\TV-Timer-3.3.apk.sha256 || exit /b 1
call :publicar 3.4 56fa6ebf053f75d55f0214a2233c3ad05b3f1683 false apk\anteriores\TV-Timer-3.4-directa.apk apk\anteriores\TV-Timer-3.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.4.apk apk\anteriores\TV-Timer-3.4.apk.sha256 || exit /b 1
call :publicar 3.5 7b0bb57bd3ebea8b64d9e252c79c1e71b67efe89 false apk\anteriores\TV-Timer-3.5-directa.apk apk\anteriores\TV-Timer-3.5-directa.apk.sha256 apk\anteriores\TV-Timer-3.5.apk apk\anteriores\TV-Timer-3.5.apk.sha256 || exit /b 1
call :publicar 3.6 244bb5107f50840dfb8b71c14e89a78e22d1afcb false apk\anteriores\TV-Timer-3.6-directa.apk apk\anteriores\TV-Timer-3.6-directa.apk.sha256 apk\anteriores\TV-Timer-3.6.apk apk\anteriores\TV-Timer-3.6.apk.sha256 || exit /b 1
call :publicar 3.7 96ec52c5d8240eb806444bafc606a2f13c9b7d72 false apk\anteriores\TV-Timer-3.7-directa.apk apk\anteriores\TV-Timer-3.7-directa.apk.sha256 apk\anteriores\TV-Timer-3.7.apk apk\anteriores\TV-Timer-3.7.apk.sha256 || exit /b 1
call :publicar 3.8 e6b8d51158bb56bbdc128083877295c30ea0a6ea false apk\anteriores\TV-Timer-3.8-directa.apk apk\anteriores\TV-Timer-3.8-directa.apk.sha256 apk\anteriores\TV-Timer-3.8.apk apk\anteriores\TV-Timer-3.8.apk.sha256 || exit /b 1
call :publicar 3.9 70dbd9f9c800d0465781d94e724461c92225b0d0 false apk\anteriores\TV-Timer-3.9-directa.apk apk\anteriores\TV-Timer-3.9-directa.apk.sha256 apk\anteriores\TV-Timer-3.9.apk apk\anteriores\TV-Timer-3.9.apk.sha256 || exit /b 1
call :publicar 3.10 fd4401217184b37cfedbef7737d87a9623216c79 false apk\anteriores\TV-Timer-3.10-directa.apk apk\anteriores\TV-Timer-3.10-directa.apk.sha256 apk\anteriores\TV-Timer-3.10.apk apk\anteriores\TV-Timer-3.10.apk.sha256 || exit /b 1
call :publicar 3.11 d5724a94de1022fab0c4cb23847b4cc42473da7c false apk\anteriores\TV-Timer-3.11-directa.apk apk\anteriores\TV-Timer-3.11-directa.apk.sha256 apk\anteriores\TV-Timer-3.11.apk apk\anteriores\TV-Timer-3.11.apk.sha256 || exit /b 1
call :publicar 3.12 4940f6d73a01e2a5cac1e1c26230fe02ae30e6af false apk\anteriores\TV-Timer-3.12-directa.apk apk\anteriores\TV-Timer-3.12-directa.apk.sha256 apk\anteriores\TV-Timer-3.12.apk apk\anteriores\TV-Timer-3.12.apk.sha256 || exit /b 1
call :publicar 3.13 ca416fc9c5b57754c3b44a27a807ecaefceb01e5 false apk\anteriores\TV-Timer-3.13-directa.apk apk\anteriores\TV-Timer-3.13-directa.apk.sha256 apk\anteriores\TV-Timer-3.13.apk apk\anteriores\TV-Timer-3.13.apk.sha256 || exit /b 1
call :publicar 3.14 c5a2cdafd57a54b0696b123baecd9577d72a3870 false apk\anteriores\TV-Timer-3.14-directa.apk apk\anteriores\TV-Timer-3.14-directa.apk.sha256 apk\anteriores\TV-Timer-3.14.apk apk\anteriores\TV-Timer-3.14.apk.sha256 || exit /b 1
call :publicar 3.15 f1ae7205f06e79fd7a82520641792955246b2c3f false apk\anteriores\TV-Timer-3.15-directa.apk apk\anteriores\TV-Timer-3.15-directa.apk.sha256 apk\anteriores\TV-Timer-3.15.apk apk\anteriores\TV-Timer-3.15.apk.sha256 || exit /b 1
call :publicar 3.16 70618f43cd913e53abef9cd1f5cc94638cb6c54f false apk\anteriores\TV-Timer-3.16-directa.apk apk\anteriores\TV-Timer-3.16-directa.apk.sha256 apk\anteriores\TV-Timer-3.16.apk apk\anteriores\TV-Timer-3.16.apk.sha256 || exit /b 1
call :publicar 3.17 cf2e39bedaaf61d6faef13b3d8bcb240f29235b0 false apk\anteriores\TV-Timer-3.17-directa.apk apk\anteriores\TV-Timer-3.17-directa.apk.sha256 apk\anteriores\TV-Timer-3.17.apk apk\anteriores\TV-Timer-3.17.apk.sha256 || exit /b 1
call :publicar 3.18 aeba2a55cb8ea39cf26e02c16b0421a35904cd0e false apk\anteriores\TV-Timer-3.18-directa.apk apk\anteriores\TV-Timer-3.18-directa.apk.sha256 apk\anteriores\TV-Timer-3.18.apk apk\anteriores\TV-Timer-3.18.apk.sha256 || exit /b 1
call :publicar 3.19 ad66c9b75ca8a8d3017ab231d9cc7acec6cb5185 false apk\anteriores\TV-Timer-3.19-directa.apk apk\anteriores\TV-Timer-3.19-directa.apk.sha256 apk\anteriores\TV-Timer-3.19.apk apk\anteriores\TV-Timer-3.19.apk.sha256 || exit /b 1
call :publicar 3.20 cabd4f4efd612085fdf1db18e5b60ecb6c51bec4 false apk\anteriores\TV-Timer-3.20-directa.apk apk\anteriores\TV-Timer-3.20-directa.apk.sha256 apk\anteriores\TV-Timer-3.20.apk apk\anteriores\TV-Timer-3.20.apk.sha256 || exit /b 1
call :publicar 3.21 68c0651d6aa30ce60f073ecf5f41d7d60aa4af40 false apk\anteriores\TV-Timer-3.21-directa.apk apk\anteriores\TV-Timer-3.21-directa.apk.sha256 apk\anteriores\TV-Timer-3.21.apk apk\anteriores\TV-Timer-3.21.apk.sha256 || exit /b 1
call :publicar 3.22 e0bc552fd1794ef2eebecd9f7c63c762be3ecd94 false apk\anteriores\TV-Timer-3.22-directa.apk apk\anteriores\TV-Timer-3.22-directa.apk.sha256 apk\anteriores\TV-Timer-3.22.apk apk\anteriores\TV-Timer-3.22.apk.sha256 || exit /b 1
call :publicar 3.23 38abf4db5a1cb9e2b7a22606ba6cca83bc7374d2 false apk\anteriores\TV-Timer-3.23-directa.apk apk\anteriores\TV-Timer-3.23-directa.apk.sha256 apk\anteriores\TV-Timer-3.23.apk apk\anteriores\TV-Timer-3.23.apk.sha256 || exit /b 1
call :publicar 3.24 a757ec3743840ce93f60d20c5e7ab47d395e80c2 false apk\anteriores\TV-Timer-3.24-directa.apk apk\anteriores\TV-Timer-3.24-directa.apk.sha256 apk\anteriores\TV-Timer-3.24.apk apk\anteriores\TV-Timer-3.24.apk.sha256 || exit /b 1
call :publicar 3.25 9b1242a9a6db8558bc6c9d63fcc21bef86dbe7f0 false apk\anteriores\TV-Timer-3.25-directa.apk apk\anteriores\TV-Timer-3.25-directa.apk.sha256 apk\anteriores\TV-Timer-3.25.apk apk\anteriores\TV-Timer-3.25.apk.sha256 || exit /b 1
call :publicar 3.26 099750b5c961cd473ac100cead40205206ce45c1 false apk\anteriores\TV-Timer-3.26-directa.apk apk\anteriores\TV-Timer-3.26-directa.apk.sha256 apk\anteriores\TV-Timer-3.26.apk apk\anteriores\TV-Timer-3.26.apk.sha256 || exit /b 1
call :publicar 3.27 d3978b091b21bb626883a48f5eb92e02c04cabe2 false apk\anteriores\TV-Timer-3.27-directa.apk apk\anteriores\TV-Timer-3.27-directa.apk.sha256 apk\anteriores\TV-Timer-3.27.apk apk\anteriores\TV-Timer-3.27.apk.sha256 || exit /b 1
call :publicar 3.28 0d395d4813ce9e5ca98c39ccefa922265d996ed5 false apk\anteriores\TV-Timer-3.28-directa.apk apk\anteriores\TV-Timer-3.28-directa.apk.sha256 apk\anteriores\TV-Timer-3.28.apk apk\anteriores\TV-Timer-3.28.apk.sha256 || exit /b 1
call :publicar 3.29 1d894f6ec14b8af341559d3599023a14489d69bc false apk\anteriores\TV-Timer-3.29-directa.apk apk\anteriores\TV-Timer-3.29-directa.apk.sha256 apk\anteriores\TV-Timer-3.29.apk apk\anteriores\TV-Timer-3.29.apk.sha256 || exit /b 1
call :publicar 3.30 7af5fbd5563425fd8fd6f1bc6f71b3575242aa58 false apk\anteriores\TV-Timer-3.30-directa.apk apk\anteriores\TV-Timer-3.30-directa.apk.sha256 apk\anteriores\TV-Timer-3.30.apk apk\anteriores\TV-Timer-3.30.apk.sha256 || exit /b 1
call :publicar 3.31 3d750e6e2bee2d6fba5027e3f11a4fa1f19407ba false apk\anteriores\TV-Timer-3.31-directa.apk apk\anteriores\TV-Timer-3.31-directa.apk.sha256 apk\anteriores\TV-Timer-3.31.apk apk\anteriores\TV-Timer-3.31.apk.sha256 || exit /b 1
call :publicar 3.32 ed9d3f2a72af0f2fe7663667843dcf3467eaa03f false apk\anteriores\TV-Timer-3.32-directa.apk apk\anteriores\TV-Timer-3.32-directa.apk.sha256 apk\anteriores\TV-Timer-3.32.apk apk\anteriores\TV-Timer-3.32.apk.sha256 || exit /b 1
call :publicar 3.33 feea06dab2d820b9497654e7b325d6e6ddbea1ec false apk\anteriores\TV-Timer-3.33-directa.apk apk\anteriores\TV-Timer-3.33-directa.apk.sha256 apk\anteriores\TV-Timer-3.33.apk apk\anteriores\TV-Timer-3.33.apk.sha256 || exit /b 1
call :publicar 3.34 d3a16264c69282f31506f440d9e8be7bc7f46d93 false apk\anteriores\TV-Timer-3.34-directa.apk apk\anteriores\TV-Timer-3.34-directa.apk.sha256 apk\anteriores\TV-Timer-3.34.apk apk\anteriores\TV-Timer-3.34.apk.sha256 || exit /b 1
call :publicar 3.35 16123d5e5ee78daa9a393014abcebaab1932f31b false apk\anteriores\TV-Timer-3.35-directa.apk apk\anteriores\TV-Timer-3.35-directa.apk.sha256 apk\anteriores\TV-Timer-3.35.apk apk\anteriores\TV-Timer-3.35.apk.sha256 || exit /b 1
call :publicar 3.36 11ae71426e216f48ffbd621c939899d8c443ad27 false apk\anteriores\TV-Timer-3.36-directa.apk apk\anteriores\TV-Timer-3.36-directa.apk.sha256 apk\anteriores\TV-Timer-3.36.apk apk\anteriores\TV-Timer-3.36.apk.sha256 || exit /b 1
call :publicar 3.37 779830319a9e71c9124d91a98e2766ee834316be false apk\anteriores\TV-Timer-3.37-directa.apk apk\anteriores\TV-Timer-3.37-directa.apk.sha256 apk\anteriores\TV-Timer-3.37.apk apk\anteriores\TV-Timer-3.37.apk.sha256 || exit /b 1
call :publicar 3.38 057c5b347660ed4e9673749ea07edcfd43f17be6 false apk\anteriores\TV-Timer-3.38-directa.apk apk\anteriores\TV-Timer-3.38-directa.apk.sha256 apk\anteriores\TV-Timer-3.38.apk apk\anteriores\TV-Timer-3.38.apk.sha256 || exit /b 1
call :publicar 3.39 7bbc25fbb58ce476a6bc51bfda6fe9a4101d1718 false apk\anteriores\TV-Timer-3.39-directa.apk apk\anteriores\TV-Timer-3.39-directa.apk.sha256 apk\anteriores\TV-Timer-3.39.apk apk\anteriores\TV-Timer-3.39.apk.sha256 || exit /b 1
call :publicar 3.39.1 6673fa09595f7be6d559ea9965994ecfde907ffb false apk\anteriores\TV-Timer-3.39.1-directa.apk apk\anteriores\TV-Timer-3.39.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.39.1.apk apk\anteriores\TV-Timer-3.39.1.apk.sha256 || exit /b 1
call :publicar 3.40 d5a450c0afe277f3fae550df0f09fd9d8792a841 false apk\anteriores\TV-Timer-3.40-directa.apk apk\anteriores\TV-Timer-3.40-directa.apk.sha256 apk\anteriores\TV-Timer-3.40.apk apk\anteriores\TV-Timer-3.40.apk.sha256 || exit /b 1
call :publicar 3.40.1 1499fdd4999dab2e3c220ff941d50445850ef05d false apk\anteriores\TV-Timer-3.40.1-directa.apk apk\anteriores\TV-Timer-3.40.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.40.1.apk apk\anteriores\TV-Timer-3.40.1.apk.sha256 || exit /b 1
call :publicar 3.41 3dc58ca39fba41697b24ec93c1530de2eb542766 false apk\anteriores\TV-Timer-3.41-directa.apk apk\anteriores\TV-Timer-3.41-directa.apk.sha256 apk\anteriores\TV-Timer-3.41.apk apk\anteriores\TV-Timer-3.41.apk.sha256 || exit /b 1
call :publicar 3.42 b9690bb3f857cc832ad9ca521c87682ec1a5ea2b false apk\anteriores\TV-Timer-3.42-directa.apk apk\anteriores\TV-Timer-3.42-directa.apk.sha256 apk\anteriores\TV-Timer-3.42.apk apk\anteriores\TV-Timer-3.42.apk.sha256 || exit /b 1
call :publicar 3.43.4 210522d9dc2f68c3141d8e2238e067f79ea5e51a false apk\anteriores\TV-Timer-3.43.4-directa.apk apk\anteriores\TV-Timer-3.43.4-directa.apk.sha256 apk\anteriores\TV-Timer-3.43.4.apk apk\anteriores\TV-Timer-3.43.4.apk.sha256 || exit /b 1
call :publicar 3.44 4969d1a41c9149202c4a093d1166c9f3b4163bc2 false apk\anteriores\TV-Timer-3.44-directa.apk apk\anteriores\TV-Timer-3.44-directa.apk.sha256 apk\anteriores\TV-Timer-3.44.apk apk\anteriores\TV-Timer-3.44.apk.sha256 || exit /b 1
call :publicar 3.45 32ee49813426dc55770861ba41a71e254f78e1af false apk\anteriores\TV-Timer-3.45-directa.apk apk\anteriores\TV-Timer-3.45-directa.apk.sha256 apk\anteriores\TV-Timer-3.45.apk apk\anteriores\TV-Timer-3.45.apk.sha256 || exit /b 1
call :publicar 3.46.1 89a4174b662dde05ff7a5ba5f02ce4bcb1aaf21f false apk\anteriores\TV-Timer-3.46.1-directa.apk apk\anteriores\TV-Timer-3.46.1-directa.apk.sha256 apk\anteriores\TV-Timer-3.46.1.apk apk\anteriores\TV-Timer-3.46.1.apk.sha256 || exit /b 1
call :publicar 3.48.2 6c1fef28ed3d240aa6bf43ceaa9416967462639b true apk\TV-Timer-3.48.2-directa.apk apk\TV-Timer-3.48.2-directa.apk.sha256 apk\TV-Timer-3.48.2.apk apk\TV-Timer-3.48.2.apk.sha256 || exit /b 1
echo Listo: https://github.com/%R%/releases
exit /b 0

:publicar
gh release view v%1 -R %R% >nul 2>&1
if not errorlevel 1 goto :estaba
gh release create v%1 %4 %5 %6 %7 -R %R% --target %2 --title "TV Timer %1" --notes-file versiones\%1.md --latest=%3
if errorlevel 1 goto :fallo
echo Creada: %1
exit /b 0
:estaba
echo Ya estaba: %1
exit /b 0
:fallo
echo No se pudo: %1
exit /b 1

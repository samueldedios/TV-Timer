#!/bin/sh
# Crea en GitHub Releases todas las versiones, con sus APK. Necesita GitHub CLI: https://cli.github.com
# Una vez: gh auth login. Después: ./versiones/publicar.sh   Si una versión ya existe, solo le agrega los APK.
cd "$(dirname "$0")/.." || exit 1
gh auth status >/dev/null 2>&1 || { echo "Primero ejecuta: gh auth login"; exit 1; }
R=samueldedios/TV-Timer
publicar() {
  v=$1; c=$2; u=$3; shift 3
  if gh release view "v$v" -R $R >/dev/null 2>&1; then
    [ $# -eq 0 ] || gh release upload "v$v" "$@" -R $R --clobber || exit 1
  else
    gh release create "v$v" "$@" -R $R --target "$c" --title "TV Timer $v" --notes-file "versiones/$v.md" --latest=$u || exit 1
  fi
  echo "Lista: $v"
}
publicar 2.0  false
publicar 2.1  false
publicar 2.2  false
publicar 2.3  false
publicar 2.6  false
publicar 2.7  false
publicar 2.8  false
publicar 2.9  false
publicar 2.10  false
publicar 2.11  false
publicar 2.12  false
publicar 2.13  false
publicar 2.14  false
publicar 3.0  false apk/TV-Timer-3.0-directa.apk apk/TV-Timer-3.0-directa.apk.sha256 apk/TV-Timer-3.0.apk apk/TV-Timer-3.0.apk.sha256
publicar 3.1  false apk/TV-Timer-3.1-directa.apk apk/TV-Timer-3.1-directa.apk.sha256 apk/TV-Timer-3.1.apk apk/TV-Timer-3.1.apk.sha256
publicar 3.2  false apk/TV-Timer-3.2-directa.apk apk/TV-Timer-3.2-directa.apk.sha256 apk/TV-Timer-3.2.apk apk/TV-Timer-3.2.apk.sha256
publicar 3.3  false apk/TV-Timer-3.3-directa.apk apk/TV-Timer-3.3-directa.apk.sha256 apk/TV-Timer-3.3.apk apk/TV-Timer-3.3.apk.sha256
publicar 3.4  false apk/TV-Timer-3.4-directa.apk apk/TV-Timer-3.4-directa.apk.sha256 apk/TV-Timer-3.4.apk apk/TV-Timer-3.4.apk.sha256
publicar 3.5  false apk/TV-Timer-3.5-directa.apk apk/TV-Timer-3.5-directa.apk.sha256 apk/TV-Timer-3.5.apk apk/TV-Timer-3.5.apk.sha256
publicar 3.6  false apk/TV-Timer-3.6-directa.apk apk/TV-Timer-3.6-directa.apk.sha256 apk/TV-Timer-3.6.apk apk/TV-Timer-3.6.apk.sha256
publicar 3.7  false apk/TV-Timer-3.7-directa.apk apk/TV-Timer-3.7-directa.apk.sha256 apk/TV-Timer-3.7.apk apk/TV-Timer-3.7.apk.sha256
publicar 3.8  false apk/TV-Timer-3.8-directa.apk apk/TV-Timer-3.8-directa.apk.sha256 apk/TV-Timer-3.8.apk apk/TV-Timer-3.8.apk.sha256
publicar 3.9  false apk/TV-Timer-3.9-directa.apk apk/TV-Timer-3.9-directa.apk.sha256 apk/TV-Timer-3.9.apk apk/TV-Timer-3.9.apk.sha256
publicar 3.10  false apk/TV-Timer-3.10-directa.apk apk/TV-Timer-3.10-directa.apk.sha256 apk/TV-Timer-3.10.apk apk/TV-Timer-3.10.apk.sha256
publicar 3.11  false apk/TV-Timer-3.11-directa.apk apk/TV-Timer-3.11-directa.apk.sha256 apk/TV-Timer-3.11.apk apk/TV-Timer-3.11.apk.sha256
publicar 3.12  false apk/TV-Timer-3.12-directa.apk apk/TV-Timer-3.12-directa.apk.sha256 apk/TV-Timer-3.12.apk apk/TV-Timer-3.12.apk.sha256
publicar 3.13  false apk/TV-Timer-3.13-directa.apk apk/TV-Timer-3.13-directa.apk.sha256 apk/TV-Timer-3.13.apk apk/TV-Timer-3.13.apk.sha256
publicar 3.14  false apk/TV-Timer-3.14-directa.apk apk/TV-Timer-3.14-directa.apk.sha256 apk/TV-Timer-3.14.apk apk/TV-Timer-3.14.apk.sha256
publicar 3.15  false apk/TV-Timer-3.15-directa.apk apk/TV-Timer-3.15-directa.apk.sha256 apk/TV-Timer-3.15.apk apk/TV-Timer-3.15.apk.sha256
publicar 3.16  false apk/TV-Timer-3.16-directa.apk apk/TV-Timer-3.16-directa.apk.sha256 apk/TV-Timer-3.16.apk apk/TV-Timer-3.16.apk.sha256
publicar 3.17  false apk/TV-Timer-3.17-directa.apk apk/TV-Timer-3.17-directa.apk.sha256 apk/TV-Timer-3.17.apk apk/TV-Timer-3.17.apk.sha256
publicar 3.18  false apk/TV-Timer-3.18-directa.apk apk/TV-Timer-3.18-directa.apk.sha256 apk/TV-Timer-3.18.apk apk/TV-Timer-3.18.apk.sha256
publicar 3.19  false apk/TV-Timer-3.19-directa.apk apk/TV-Timer-3.19-directa.apk.sha256 apk/TV-Timer-3.19.apk apk/TV-Timer-3.19.apk.sha256
publicar 3.20  false apk/TV-Timer-3.20-directa.apk apk/TV-Timer-3.20-directa.apk.sha256 apk/TV-Timer-3.20.apk apk/TV-Timer-3.20.apk.sha256
publicar 3.21  false apk/TV-Timer-3.21-directa.apk apk/TV-Timer-3.21-directa.apk.sha256 apk/TV-Timer-3.21.apk apk/TV-Timer-3.21.apk.sha256
publicar 3.22  false apk/TV-Timer-3.22-directa.apk apk/TV-Timer-3.22-directa.apk.sha256 apk/TV-Timer-3.22.apk apk/TV-Timer-3.22.apk.sha256
publicar 3.23  false apk/TV-Timer-3.23-directa.apk apk/TV-Timer-3.23-directa.apk.sha256 apk/TV-Timer-3.23.apk apk/TV-Timer-3.23.apk.sha256
publicar 3.24  false apk/TV-Timer-3.24-directa.apk apk/TV-Timer-3.24-directa.apk.sha256 apk/TV-Timer-3.24.apk apk/TV-Timer-3.24.apk.sha256
publicar 3.25  false apk/TV-Timer-3.25-directa.apk apk/TV-Timer-3.25-directa.apk.sha256 apk/TV-Timer-3.25.apk apk/TV-Timer-3.25.apk.sha256
publicar 3.26  false apk/TV-Timer-3.26-directa.apk apk/TV-Timer-3.26-directa.apk.sha256 apk/TV-Timer-3.26.apk apk/TV-Timer-3.26.apk.sha256
publicar 3.27  false apk/TV-Timer-3.27-directa.apk apk/TV-Timer-3.27-directa.apk.sha256 apk/TV-Timer-3.27.apk apk/TV-Timer-3.27.apk.sha256
publicar 3.28  false apk/TV-Timer-3.28-directa.apk apk/TV-Timer-3.28-directa.apk.sha256 apk/TV-Timer-3.28.apk apk/TV-Timer-3.28.apk.sha256
publicar 3.29  false apk/TV-Timer-3.29-directa.apk apk/TV-Timer-3.29-directa.apk.sha256 apk/TV-Timer-3.29.apk apk/TV-Timer-3.29.apk.sha256
publicar 3.30  false apk/TV-Timer-3.30-directa.apk apk/TV-Timer-3.30-directa.apk.sha256 apk/TV-Timer-3.30.apk apk/TV-Timer-3.30.apk.sha256
publicar 3.31  false apk/anteriores/TV-Timer-3.31-directa.apk apk/anteriores/TV-Timer-3.31-directa.apk.sha256 apk/anteriores/TV-Timer-3.31.apk apk/anteriores/TV-Timer-3.31.apk.sha256
publicar 3.32  true apk/TV-Timer-3.32-directa.apk apk/TV-Timer-3.32-directa.apk.sha256 apk/TV-Timer-3.32.apk apk/TV-Timer-3.32.apk.sha256

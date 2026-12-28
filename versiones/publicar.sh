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
publicar 2.0 0c8c949134f6b6f252c0069a9c60741e2845eb08 false
publicar 2.1 986df330b94ce50bd2940ad09719018890416032 false apk/anteriores/PausaTV-2.1.apk apk/anteriores/PausaTV-2.1.apk.sha256
publicar 2.2 c894ddff4367c1eac1369019b68e8f2a8c83a25d false apk/anteriores/PausaTV-2.2.apk apk/anteriores/PausaTV-2.2.apk.sha256
publicar 2.3 46d2ecd5319ab47fa7a0648a7b183c523023eb60 false apk/anteriores/PausaTV-2.3-directa.apk apk/anteriores/PausaTV-2.3-directa.apk.sha256 apk/anteriores/PausaTV-2.3.apk apk/anteriores/PausaTV-2.3.apk.sha256
publicar 2.6 eed9f1a342a9c5ae37388be4bc640f44276994a0 false apk/anteriores/PausaTV-2.6-directa.apk apk/anteriores/PausaTV-2.6-directa.apk.sha256 apk/anteriores/PausaTV-2.6.apk apk/anteriores/PausaTV-2.6.apk.sha256
publicar 2.7 944c9b0a457e7bed4a6c664f568aeee435deca7f false apk/anteriores/PausaTV-2.7-directa.apk apk/anteriores/PausaTV-2.7-directa.apk.sha256 apk/anteriores/PausaTV-2.7.apk apk/anteriores/PausaTV-2.7.apk.sha256
publicar 2.8 98624f44d182897ced71bde83126d640c992b1e5 false apk/anteriores/PausaTV-2.8-directa.apk apk/anteriores/PausaTV-2.8-directa.apk.sha256 apk/anteriores/PausaTV-2.8.apk apk/anteriores/PausaTV-2.8.apk.sha256
publicar 2.9 5546101560a5356eb184c7e72e5f74a1e4143808 false apk/anteriores/PausaTV-2.9-directa.apk apk/anteriores/PausaTV-2.9-directa.apk.sha256 apk/anteriores/PausaTV-2.9.apk apk/anteriores/PausaTV-2.9.apk.sha256
publicar 2.10 9dc1457e8f5823948a68b77d6a3f82540b69bfd3 false apk/anteriores/PausaTV-2.10-directa.apk apk/anteriores/PausaTV-2.10-directa.apk.sha256 apk/anteriores/PausaTV-2.10.apk apk/anteriores/PausaTV-2.10.apk.sha256
publicar 2.11 6763179745d98fa9f7bcf90115b92e58ec85f5ba false apk/anteriores/PausaTV-2.11-directa.apk apk/anteriores/PausaTV-2.11-directa.apk.sha256 apk/anteriores/PausaTV-2.11.apk apk/anteriores/PausaTV-2.11.apk.sha256
publicar 2.12 846d8aff5ccc73381b531b24233bee07584ce881 false apk/anteriores/PausaTV-2.12-directa.apk apk/anteriores/PausaTV-2.12-directa.apk.sha256 apk/anteriores/PausaTV-2.12.apk apk/anteriores/PausaTV-2.12.apk.sha256
publicar 2.13 f04229966c074b5c5d5074900191f3e37967da59 false apk/anteriores/PausaTV-2.13-directa.apk apk/anteriores/PausaTV-2.13-directa.apk.sha256 apk/anteriores/PausaTV-2.13.apk apk/anteriores/PausaTV-2.13.apk.sha256
publicar 2.14 c24c8ba7db190fae65f5199d7b18d4c151c61675 false apk/anteriores/TV-Timer-2.14-directa.apk apk/anteriores/TV-Timer-2.14-directa.apk.sha256 apk/anteriores/TV-Timer-2.14.apk apk/anteriores/TV-Timer-2.14.apk.sha256
publicar 3.0 beca31588d1ddd43785c8b42f4df52030dc81987 false apk/anteriores/TV-Timer-3.0-directa.apk apk/anteriores/TV-Timer-3.0-directa.apk.sha256 apk/anteriores/TV-Timer-3.0.apk apk/anteriores/TV-Timer-3.0.apk.sha256
publicar 3.1 95dde677128462e272421b6563aec2e0f501a8af false apk/anteriores/TV-Timer-3.1-directa.apk apk/anteriores/TV-Timer-3.1-directa.apk.sha256 apk/anteriores/TV-Timer-3.1.apk apk/anteriores/TV-Timer-3.1.apk.sha256
publicar 3.2 ef79c0f4abdbbbf4313ace23e71ee2d6d60b3da3 false apk/anteriores/TV-Timer-3.2-directa.apk apk/anteriores/TV-Timer-3.2-directa.apk.sha256 apk/anteriores/TV-Timer-3.2.apk apk/anteriores/TV-Timer-3.2.apk.sha256
publicar 3.3 7f4614e1154573feca0891c457a0eaa4ce7af07b false apk/anteriores/TV-Timer-3.3-directa.apk apk/anteriores/TV-Timer-3.3-directa.apk.sha256 apk/anteriores/TV-Timer-3.3.apk apk/anteriores/TV-Timer-3.3.apk.sha256
publicar 3.4 095c00586279515e0c4f07def7d45e9c75540809 false apk/anteriores/TV-Timer-3.4-directa.apk apk/anteriores/TV-Timer-3.4-directa.apk.sha256 apk/anteriores/TV-Timer-3.4.apk apk/anteriores/TV-Timer-3.4.apk.sha256
publicar 3.5 f94e0ac94b858b5bdd15496c82fcc37e2d133266 false apk/anteriores/TV-Timer-3.5-directa.apk apk/anteriores/TV-Timer-3.5-directa.apk.sha256 apk/anteriores/TV-Timer-3.5.apk apk/anteriores/TV-Timer-3.5.apk.sha256
publicar 3.6 8afcff24222c1ff61baade0b0a3db79675096dec false apk/anteriores/TV-Timer-3.6-directa.apk apk/anteriores/TV-Timer-3.6-directa.apk.sha256 apk/anteriores/TV-Timer-3.6.apk apk/anteriores/TV-Timer-3.6.apk.sha256
publicar 3.7 69ba9ee2a0b4cdf8c5000e21050a3a89fca530f4 false apk/anteriores/TV-Timer-3.7-directa.apk apk/anteriores/TV-Timer-3.7-directa.apk.sha256 apk/anteriores/TV-Timer-3.7.apk apk/anteriores/TV-Timer-3.7.apk.sha256
publicar 3.8 be51627e0200a2e12a0e0a6e732892425fcbf943 false apk/anteriores/TV-Timer-3.8-directa.apk apk/anteriores/TV-Timer-3.8-directa.apk.sha256 apk/anteriores/TV-Timer-3.8.apk apk/anteriores/TV-Timer-3.8.apk.sha256
publicar 3.9 98c18d0d143bacc4fa2bc09b94ceb8158b22e5a8 false apk/anteriores/TV-Timer-3.9-directa.apk apk/anteriores/TV-Timer-3.9-directa.apk.sha256 apk/anteriores/TV-Timer-3.9.apk apk/anteriores/TV-Timer-3.9.apk.sha256
publicar 3.10 cd57861288e01414634742528c2110cd2bd67702 false apk/anteriores/TV-Timer-3.10-directa.apk apk/anteriores/TV-Timer-3.10-directa.apk.sha256 apk/anteriores/TV-Timer-3.10.apk apk/anteriores/TV-Timer-3.10.apk.sha256
publicar 3.11 c5b95a8bce7f4dbd090261b327dba7a6ac4d0334 false apk/anteriores/TV-Timer-3.11-directa.apk apk/anteriores/TV-Timer-3.11-directa.apk.sha256 apk/anteriores/TV-Timer-3.11.apk apk/anteriores/TV-Timer-3.11.apk.sha256
publicar 3.12 d5b6d58d9585b227d868fbb6c6f101a5f6e01241 false apk/anteriores/TV-Timer-3.12-directa.apk apk/anteriores/TV-Timer-3.12-directa.apk.sha256 apk/anteriores/TV-Timer-3.12.apk apk/anteriores/TV-Timer-3.12.apk.sha256
publicar 3.13 12da696c5d0e3d7e7287b38d1e6999b418ca34ed false apk/anteriores/TV-Timer-3.13-directa.apk apk/anteriores/TV-Timer-3.13-directa.apk.sha256 apk/anteriores/TV-Timer-3.13.apk apk/anteriores/TV-Timer-3.13.apk.sha256
publicar 3.14 5e1d27af3266bb72f1fc22b5dc07d372722ed928 false apk/anteriores/TV-Timer-3.14-directa.apk apk/anteriores/TV-Timer-3.14-directa.apk.sha256 apk/anteriores/TV-Timer-3.14.apk apk/anteriores/TV-Timer-3.14.apk.sha256
publicar 3.15 dc5536d3ce5338825947295186411e426e95be03 false apk/anteriores/TV-Timer-3.15-directa.apk apk/anteriores/TV-Timer-3.15-directa.apk.sha256 apk/anteriores/TV-Timer-3.15.apk apk/anteriores/TV-Timer-3.15.apk.sha256
publicar 3.16 254e0301c6d5565d92e6541418589112a4a8c584 false apk/anteriores/TV-Timer-3.16-directa.apk apk/anteriores/TV-Timer-3.16-directa.apk.sha256 apk/anteriores/TV-Timer-3.16.apk apk/anteriores/TV-Timer-3.16.apk.sha256
publicar 3.17 fbeaa46645439ca9aa1b401e20df59a53df6a94b false apk/anteriores/TV-Timer-3.17-directa.apk apk/anteriores/TV-Timer-3.17-directa.apk.sha256 apk/anteriores/TV-Timer-3.17.apk apk/anteriores/TV-Timer-3.17.apk.sha256
publicar 3.18 a637501c36788b7a082f9c31dfdc4fd872d62313 false apk/anteriores/TV-Timer-3.18-directa.apk apk/anteriores/TV-Timer-3.18-directa.apk.sha256 apk/anteriores/TV-Timer-3.18.apk apk/anteriores/TV-Timer-3.18.apk.sha256
publicar 3.19 c8f8c1bfa536cff19b455d1d75844d94df427c9e false apk/anteriores/TV-Timer-3.19-directa.apk apk/anteriores/TV-Timer-3.19-directa.apk.sha256 apk/anteriores/TV-Timer-3.19.apk apk/anteriores/TV-Timer-3.19.apk.sha256
publicar 3.20 0fa48aa2061188d601df27acad9d396a73772fa5 false apk/anteriores/TV-Timer-3.20-directa.apk apk/anteriores/TV-Timer-3.20-directa.apk.sha256 apk/anteriores/TV-Timer-3.20.apk apk/anteriores/TV-Timer-3.20.apk.sha256
publicar 3.21 5ee8b32cae807f97cbbfd23efbfdebebfc63db52 false apk/anteriores/TV-Timer-3.21-directa.apk apk/anteriores/TV-Timer-3.21-directa.apk.sha256 apk/anteriores/TV-Timer-3.21.apk apk/anteriores/TV-Timer-3.21.apk.sha256
publicar 3.22 f16448489907bbfaaa635439e51e24f148a7e063 false apk/anteriores/TV-Timer-3.22-directa.apk apk/anteriores/TV-Timer-3.22-directa.apk.sha256 apk/anteriores/TV-Timer-3.22.apk apk/anteriores/TV-Timer-3.22.apk.sha256
publicar 3.23 2dc1df02de5e74530c96e2b46e7469b0d0b8bb12 false apk/anteriores/TV-Timer-3.23-directa.apk apk/anteriores/TV-Timer-3.23-directa.apk.sha256 apk/anteriores/TV-Timer-3.23.apk apk/anteriores/TV-Timer-3.23.apk.sha256
publicar 3.24 1f1cb2cda9cf089760d8a4da3197a6717fa8fb02 false apk/anteriores/TV-Timer-3.24-directa.apk apk/anteriores/TV-Timer-3.24-directa.apk.sha256 apk/anteriores/TV-Timer-3.24.apk apk/anteriores/TV-Timer-3.24.apk.sha256
publicar 3.25 3def743809b028a5c8fbe514ba716f3bac35f72b false apk/anteriores/TV-Timer-3.25-directa.apk apk/anteriores/TV-Timer-3.25-directa.apk.sha256 apk/anteriores/TV-Timer-3.25.apk apk/anteriores/TV-Timer-3.25.apk.sha256
publicar 3.26 c59aacdf80377918c8e7a76964a93b07c2dfc938 false apk/anteriores/TV-Timer-3.26-directa.apk apk/anteriores/TV-Timer-3.26-directa.apk.sha256 apk/anteriores/TV-Timer-3.26.apk apk/anteriores/TV-Timer-3.26.apk.sha256
publicar 3.27 5655be1dd69f3f11573a455a204487e6f8e57972 false apk/anteriores/TV-Timer-3.27-directa.apk apk/anteriores/TV-Timer-3.27-directa.apk.sha256 apk/anteriores/TV-Timer-3.27.apk apk/anteriores/TV-Timer-3.27.apk.sha256
publicar 3.28 f60169f1e5dc73f0aaa77f426ca539558c78edfb false apk/anteriores/TV-Timer-3.28-directa.apk apk/anteriores/TV-Timer-3.28-directa.apk.sha256 apk/anteriores/TV-Timer-3.28.apk apk/anteriores/TV-Timer-3.28.apk.sha256
publicar 3.29 831bcae3e3b9063dd38a2dfa29c4c213a3bfc47b false apk/anteriores/TV-Timer-3.29-directa.apk apk/anteriores/TV-Timer-3.29-directa.apk.sha256 apk/anteriores/TV-Timer-3.29.apk apk/anteriores/TV-Timer-3.29.apk.sha256
publicar 3.30 b60f00958bfe7e674753ed584f08264442eba493 false apk/anteriores/TV-Timer-3.30-directa.apk apk/anteriores/TV-Timer-3.30-directa.apk.sha256 apk/anteriores/TV-Timer-3.30.apk apk/anteriores/TV-Timer-3.30.apk.sha256
publicar 3.31 bc63b4b796b77ee5c8ec362dd376bee027e5a041 false apk/anteriores/TV-Timer-3.31-directa.apk apk/anteriores/TV-Timer-3.31-directa.apk.sha256 apk/anteriores/TV-Timer-3.31.apk apk/anteriores/TV-Timer-3.31.apk.sha256
publicar 3.32 4a42ae0d9079af73115e8db8b7e98d29ca035155 false apk/anteriores/TV-Timer-3.32-directa.apk apk/anteriores/TV-Timer-3.32-directa.apk.sha256 apk/anteriores/TV-Timer-3.32.apk apk/anteriores/TV-Timer-3.32.apk.sha256
publicar 3.33 49134dd612867605c46c68a1f30f449e095ab3e3 false apk/anteriores/TV-Timer-3.33-directa.apk apk/anteriores/TV-Timer-3.33-directa.apk.sha256 apk/anteriores/TV-Timer-3.33.apk apk/anteriores/TV-Timer-3.33.apk.sha256
publicar 3.34 e690e8122ecc286f3091befe3473f7efc3b72237 false apk/anteriores/TV-Timer-3.34-directa.apk apk/anteriores/TV-Timer-3.34-directa.apk.sha256 apk/anteriores/TV-Timer-3.34.apk apk/anteriores/TV-Timer-3.34.apk.sha256
publicar 3.35 a253f6bf51b93189f40a7253cb2c6e7acdba5416 false apk/anteriores/TV-Timer-3.35-directa.apk apk/anteriores/TV-Timer-3.35-directa.apk.sha256 apk/anteriores/TV-Timer-3.35.apk apk/anteriores/TV-Timer-3.35.apk.sha256
publicar 3.36 843589a4602bbe5deee99271bb03bd8fec85275c false apk/anteriores/TV-Timer-3.36-directa.apk apk/anteriores/TV-Timer-3.36-directa.apk.sha256 apk/anteriores/TV-Timer-3.36.apk apk/anteriores/TV-Timer-3.36.apk.sha256
publicar 3.37 cf10563cc05aea43a99c20067f26f35d5849471f true apk/TV-Timer-3.37-directa.apk apk/TV-Timer-3.37-directa.apk.sha256 apk/TV-Timer-3.37.apk apk/TV-Timer-3.37.apk.sha256

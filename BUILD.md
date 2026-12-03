# Build e release

O build local precisa de Android SDK, Gradle e um host compatível com o AAPT2 distribuído pelo SDK. Para a release, o workflow `.github/workflows/release.yml` usa um runner Ubuntu x86-64 do GitHub Actions, restaura o keystore por secrets privados, gera `app-release.apk` e publica o artefato no GitHub Release quando uma tag `v*` é enviada.

Os secrets necessários são `KINSER_KEYSTORE_B64`, `KINSER_STORE_PASSWORD` e `KINSER_KEY_PASSWORD`. O arquivo `.jks` nunca deve ser commitado.

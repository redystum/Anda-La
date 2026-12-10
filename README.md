 <div align="center">
  <img src="logo.png" alt="Anda Lá Logo" width="120" height="120" />

# Anda Lá

**Planeie as suas viagens ferroviárias entre Pousadas de Juventude para desfrutar do Voucher ANDA.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min_SDK-24-informational?style=flat)
![License](https://img.shields.io/badge/License-MIT-pink?style=flat)
</div>

---

## Sobre o Projeto

**Anda Lá** é uma aplicação Android desenvolvida para facilitar o planeamento de viagens no âmbito do **Voucher ANDA** (*ANDA Conhecer Portugal*).

Permite explorar Pousadas de Juventude portuguesas, criar itinerários e consultar ligações ferroviárias entre destinos. A aplicação utiliza armazenamento local para guardar viagens e respetivos dados, permitindo consultar itinerários sem ligação à Internet.

## Funcionalidades

- **Explorar Pousadas:** Mapa interativo com as 42 Pousadas de Juventude elegíveis.
- **Pesquisa e Filtragem:** Pesquisa por nome ou localização, sincronizada entre o mapa e a lista.
- **Planeamento de Viagens:** Seleção de até 3 pousadas, com validação das regras de estadia do programa ANDA.
- **Organização de Itinerários:** Reordenação das paragens através de *drag-and-drop*.
- **Rotas Ferroviárias:** Pesquisa de ligações de comboio através da Google Routes API, com alternativas ordenadas por duração.
- **Persistência Local:** Armazenamento de viagens e trajetos numa base de dados Room.
- **Interface:** Desenvolvida com Jetpack Compose e Material 3, incluindo um processo de *onboarding*.

## Ecrãs

1. **Onboarding:** Apresentação das funcionalidades e do funcionamento da aplicação.
2. **Explorar:** Mapa de Portugal com pesquisa e seleção de pousadas.
3. **Planear Viagem:** Seleção das estações de origem e destino, organização das paragens e validação das regras de estadia.
4. **Resultado da Rota:** Visualização dos trajetos e seleção das ligações ferroviárias disponíveis.
5. **Viagens Guardadas:** Lista de itinerários armazenados localmente.
6. **Detalhe da Viagem:** Consulta das paragens, horários, transbordos e duração dos percursos.

## Stack Tecnológica

| Categoria | Tecnologia |
| :--- | :--- |
| Linguagem | Kotlin |
| Interface | Jetpack Compose + Material 3 |
| Base de Dados | Room + KSP |
| Comunicação | Ktor Client |
| Mapas | osmdroid + OpenStreetMap |
| Serviços Google | Google Routes API + Google Places SDK (New) |
| Imagens | Coil 3 |

## Configuração e Instalação

### Pré-requisitos

- Android Studio Ladybug (`2024.2.1`) ou superior.
- JDK 17.
- Android SDK API 37.
- Chave da Google Cloud com as APIs Routes e Places ativadas.

### Configuração da API Key

Adiciona a tua chave da Google Cloud ao ficheiro `local.properties`, na raiz do projeto:

```properties
sdk.dir=/caminho/para/o/Android/Sdk
MAPS_API_KEY=SUA_CHAVE_API_GOOGLE_MAPS
```

O `secrets-gradle-plugin` disponibiliza automaticamente a chave através de `BuildConfig.MAPS_API_KEY`.

### Compilação e Execução

**Android Studio**

1. Abre o projeto através de `File → Open → AndaLa`.
2. Aguarda pela sincronização do Gradle.
3. Executa a aplicação num dispositivo ou emulador com Android 7.0 (API 24) ou superior.

**Linha de comandos**

```bash
# Gerar APK de Debug
./gradlew assembleDebug

# Instalar num dispositivo ligado
./gradlew installDebug

# Gerar APK de Release (não assinado)
./gradlew assembleRelease
```

## Licença

Este projeto está distribuído sob a licença **MIT**. Consulta o ficheiro [LICENSE](LICENSE) para mais informações.

Copyright © 2026 **Rúben Alves**.
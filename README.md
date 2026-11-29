 <div align="center">
  <img src="logo.png" alt="Anda Lá Logo" width="120" height="120" />

# Anda Lá

**Planeador de viagens ferroviárias entre Pousadas de Juventude portuguesas, no âmbito do programa Voucher ANDA.**

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-informational?style=for-the-badge" alt="Min SDK 24" />
    <img src="https://img.shields.io/badge/License-MIT-pink?style=for-the-badge" alt="MIT License" />
  </p>

[Funcionalidades](#-funcionalidades) • [Ecrãs e Fluxo](#-ecrãs-e-fluxo) • [Stack Tecnológica](#-stack-tecnológica) • [Configuração](#-configuração-e-instalação) • [Arquitetura](#-arquitetura-e-detalhes-técnicos)

</div>

---

## 📖 Sobre o Projeto

**Anda Lá** é uma aplicação Android nativa desenvolvida para simplificar o planeamento de viagens no âmbito do **Voucher ANDA** (*ANDA Conhecer Portugal*), permitindo explorar e ligar Pousadas de Juventude portuguesas através da rede ferroviária.

A aplicação centraliza todo o processo de planeamento num único local, desde a descoberta de alojamentos até à organização de itinerários e consulta de ligações ferroviárias. Combina uma abordagem *offline-first*, com persistência local das viagens e dos respetivos dados, com serviços da Google para calcular rotas de comboio.

---

## ✨ Funcionalidades

- **Explorar Pousadas:** Mapa interativo com as 42 Pousadas de Juventude elegíveis, utilizando OpenStreetMap.
- **Pesquisa e Filtragem:** Pesquisa por nome ou localização, com atualização sincronizada entre o mapa e a lista de pousadas.
- **Planeamento de Viagens:** Seleção de até 3 pousadas, com validação automática das regras de estadia do programa ANDA (2 a 6 noites por pousada e um máximo de 6 noites no total).
- **Organização de Itinerários:** Reordenação intuitiva das paragens através de *drag-and-drop*.
- **Rotas Ferroviárias:** Pesquisa de ligações de comboio entre etapas através da Google Routes API, com apresentação e ordenação das alternativas pela duração da viagem.
- **Persistência Local:** Armazenamento de viagens, paragens e trajetos numa base de dados Room, permitindo consultar itinerários guardados sem depender de uma ligação à Internet.
- **Interface Material 3:** Interface moderna desenvolvida com Jetpack Compose, incluindo um processo de *onboarding* interativo de 5 passos.

---

## 📱 Ecrãs e Fluxo

1. **Onboarding** - Carrossel interativo de 5 passos que apresenta as principais funcionalidades e o funcionamento da aplicação.
2. **Explorar** - Mapa interativo de Portugal com as pousadas disponíveis, pesquisa e um *bottom sheet* para consultar e selecionar destinos.
3. **Planear Viagem** - Definição das estações de origem e chegada, com *autocomplete* através do Google Places, organização das paragens e validação das regras de estadia.
4. **Resultado da Rota** - Visualização dos trajetos no mapa através de *polylines* e seleção das ligações ferroviárias disponíveis para cada percurso.
5. **Viagens Guardadas** - Histórico de itinerários armazenados localmente, com acesso rápido aos respetivos detalhes.
6. **Detalhe da Viagem** - Consulta completa de um itinerário guardado, incluindo paragens, horários, transbordos e duração dos percursos.

---

## 🛠️ Stack Tecnológica

| Categoria | Tecnologia |
| :--- | :--- |
| **Linguagem** | Kotlin `2.4.10` |
| **Interface** | Jetpack Compose + Material 3 |
| **Arquitetura** | MVVM (`ViewModel` + `StateFlow`) |
| **Navegação** | Navigation Compose (*Type-Safe Routes*) |
| **Base de Dados** | Room + KSP |
| **Comunicação e Serialização** | Ktor Client + `kotlinx.serialization` |
| **Mapas** | osmdroid + OpenStreetMap |
| **Serviços Google** | Google Routes API + Google Places SDK (New) |
| **Carregamento de Imagens** | Coil 3 |
| **Compatibilidade** | `minSdk 24` · `targetSdk 37` |

---

## ⚙️ Configuração e Instalação

### Pré-requisitos

- **Android Studio:** Ladybug (`2024.2.1`) ou superior.
- **JDK:** 17 (configurado através do Foojay resolver em `settings.gradle.kts`).
- **Android SDK:** API 37 (`compileSdk`) e API 24 ou superior (`minSdk`).
- **Google Cloud:** Projeto com as APIs necessárias ativadas, incluindo Routes API e Places API (New).

### 1. Configuração da API Key

Na raiz do projeto, cria um ficheiro `.env`, utilizando o `.env.example` como referência, caso esteja disponível.

Adiciona a tua chave da Google Cloud:

```env
GG_ROUTES_API=SUA_CHAVE_API_GOOGLE_MAPS
```

O `secrets-gradle-plugin` disponibiliza automaticamente esta variável através de `BuildConfig.MAPS_API_KEY` durante a compilação.

> **Nota:** É necessária uma chave válida da Google Cloud Console, com as APIs correspondentes ativadas e as restrições de utilização devidamente configuradas. Não partilhes a tua chave nem a incluas em commits públicos.

### 2. Compilação e Execução

**Android Studio (recomendado)**

1. Abre o projeto através de `File → Open → AndaLa`.
2. Aguarda pela sincronização do Gradle.
3. Executa a aplicação (`Shift + F10`) num dispositivo físico ou emulador com Android 7.0 (API 24) ou superior.

**Linha de comandos**

```bash
# Gerar APK de Debug
./gradlew assembleDebug

# Instalar num dispositivo ou emulador ligado
./gradlew installDebug

# Gerar APK de Release (não assinado)
./gradlew assembleRelease
```

---

## 🏗️ Arquitetura e Detalhes Técnicos

### Catálogo de Pousadas

- O catálogo inclui 42 Pousadas de Juventude, com identificadores internos e de reserva, moradas, coordenadas geográficas (`lat`/`lng`) e URLs das fotografias oficiais.
- Os dados são incluídos diretamente na aplicação, tendo sido originalmente recolhidos através do script `get_pousadas.py`, a partir do portal oficial das Pousadas de Juventude (`pousadasjuventude.e-gds.com`).
- Esta abordagem permite disponibilizar o catálogo imediatamente, sem necessidade de pedidos externos para carregar os dados das pousadas.
- **Pousadas excluídas:** Braga, Melgaço, Serra da Estrela, Setúbal, Viseu e Arrifana.

### Cálculo de Rotas

- Integração com o endpoint `computeRoutes` da Google Routes API, utilizando o modo de transporte ferroviário (`TRANSIT` / `TRAIN`).
- As pesquisas são atualmente efetuadas para o dia seguinte, com partida às `07:00`.
- Os resultados são desduplicados através de uma assinatura do trajeto (linha e paragens) e ordenados pela duração total da viagem.
- O `TripViewModel` mantém uma cache em memória, indexada pela estação de origem e sequência de pousadas, para evitar pedidos redundantes à API.

### Persistência de Dados

A aplicação utiliza Room para armazenar localmente os itinerários e os respetivos percursos, através de três tabelas principais:

| Tabela | Descrição |
| :--- | :--- |
| `saved_trips` | Metadados da viagem, incluindo estação de origem, número total de noites, duração e *timestamp*. |
| `saved_trip_stops` | Paragens do itinerário, respetiva ordem e número de noites em cada pousada. |
| `saved_trip_routes` | Trajetos ferroviários selecionados para cada percurso, armazenados em formato JSON. |

---

## 📄 Licença e Créditos

Este projeto está distribuído sob a licença **MIT**. Consulta o ficheiro [LICENSE](LICENSE) para mais informações.

Copyright © 2026 **Rúben Alves**.
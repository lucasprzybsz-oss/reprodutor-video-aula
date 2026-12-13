# Reprodutor de Aulas em Áudio

Aplicativo Android desenvolvido em **Java** para reprodução de aulas em áudio, com execução em segundo plano, notificação persistente durante a reprodução e acompanhamento do progresso.

Projeto da disciplina de **Programação para Dispositivos Móveis**.

## Funcionalidades

- Seleção entre duas aulas: **Aula Service** e **Aula Broadcast**.
- Reprodução de arquivos MP3 incorporados ao aplicativo.
- Continuidade da reprodução ao sair da tela do aplicativo.
- Notificação com o título da aula, permitindo retornar ao reprodutor.
- Exibição de título, tempo decorrido, duração total e barra de progresso.
- Atualização do progresso a cada segundo.
- Encerramento manual ou automático ao terminar o áudio.
- Recuperação do estado da reprodução quando a interface volta a ficar visível.

## Tecnologias

- **Linguagem:** Java
- **Plataforma:** Android
- **Interface:** XML
- **Reprodução:** `MediaPlayer`
- **Segundo plano:** `Service` em primeiro plano (*Foreground Service*)
- **Comunicação:** `Intent` e `BroadcastReceiver`
- **Atualização periódica:** `Handler` e `Runnable`
- **Notificações:** `NotificationCompat` e `NotificationChannel`

## Arquitetura do projeto

A interface e a reprodução possuem responsabilidades separadas. A `MainActivity` envia comandos para o `AudioService`, que controla o `MediaPlayer` e comunica o estado da execução por meio de broadcasts.

```mermaid
flowchart TD
    U["Usuário"] --> A["MainActivity"]
    A -->|"Intent: PLAY / STOP / GET_ESTADO"| S["AudioService"]
    S --> M["MediaPlayer"]
    S --> N["AudioNotificationManager"]
    N -->|"Toque na notificação"| A
    S -->|"Broadcast: ACTION_PROGRESSO"| A
    A --> AU["Aula"]
    A --> TF["TimeFormatter"]
    A -.-> AC["AudioContract"]
    S -.-> AC
```

### Fluxograma da reprodução

```mermaid
flowchart TD
    I(["Abrir aplicativo"]) --> SE["Selecionar aula"]
    SE --> C{"Aula selecionada?"}
    C -->|Não| AV["Exibir aviso"]
    AV --> SE
    C -->|Sim| PLAY["Enviar ACTION_PLAY"]
    PLAY --> SV["AudioService inicia o MediaPlayer"]
    SV --> NO["Exibir notificação"]
    NO --> P["Enviar progresso a cada segundo"]
    P --> UI["Atualizar barra, tempo e título"]
    UI --> F{"Áudio terminou ou usuário parou?"}
    F -->|Não| P
    F -->|Sim| ST["Liberar MediaPlayer e remover notificação"]
    ST --> R["Voltar à seleção de aulas"]
```

> **Reprodução em segundo plano:** ao sair da `MainActivity`, o receptor de progresso é desregistrado, mas o serviço mantém a reprodução. Ao retornar, a interface envia `ACTION_GET_ESTADO` e recupera as informações atuais.

## Organização das classes

Estrutura dos arquivos Java e dos principais recursos da implementação:

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/reprodutoraula/
│   ├── MainActivity.java
│   ├── audio/
│   │   ├── AudioContract.java
│   │   ├── AudioNotificationManager.java
│   │   └── AudioService.java
│   ├── model/
│   │   └── Aula.java
│   └── util/
│       └── TimeFormatter.java
└── res/
    ├── layout/
    │   └── activity_main.xml
    └── raw/
        ├── aula_service.mp3
        └── aula_broadcast.mp3
```

| Classe | Responsabilidade |
|---|---|
| `MainActivity` | Controla a seleção das aulas e atualiza a interface com o progresso recebido. |
| `Aula` | Representa uma aula por seu título e identificador de recurso. |
| `AudioContract` | Centraliza as ações e as chaves dos dados transmitidos por Intents. |
| `AudioService` | Gerencia o MediaPlayer, a reprodução, o progresso e o ciclo de vida do serviço. |
| `AudioNotificationManager` | Cria o canal de notificações e a notificação de reprodução. |
| `TimeFormatter` | Converte o tempo de milissegundos para `MM:SS`. |

## Comunicação entre os componentes

| Ação | Origem | Resultado |
|---|---|---|
| `ACTION_PLAY` | `MainActivity` | Inicia a aula selecionada. |
| `ACTION_STOP` | `MainActivity` | Interrompe e libera a reprodução. |
| `ACTION_GET_ESTADO` | `MainActivity` | Solicita o estado atual do serviço. |
| `ACTION_PROGRESSO` | `AudioService` | Informa título, posição, duração e estado da reprodução. |

## Como executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/lucasprzybsz-oss/reprodutor-video-aula.git
   ```
2. Abra o projeto no **Android Studio**, depois que os arquivos do projeto Android estiverem publicados no repositório.
3. Aguarde a sincronização do Gradle.
4. Execute o aplicativo em um emulador ou dispositivo Android compatível.
5. Selecione uma aula e pressione **Reproduzir**.

## Observações

- O aplicativo utiliza áudios locais armazenados em `res/raw`; não depende de conexão com a internet para reproduzi-los.
- O serviço não implementa pausa/retomada nem armazenamento permanente da posição da aula.
- O projeto declara permissões para serviço em primeiro plano e notificações no `AndroidManifest.xml`.
- A funcionalidade foi descrita com base nos arquivos-fonte da Atividade Prática 05. **Publique também o código Android neste repositório** para disponibilizar a implementação documentada.

## Autor

**Lucas Przybsz** — [lucasprzybsz-oss](https://github.com/lucasprzybsz-oss)

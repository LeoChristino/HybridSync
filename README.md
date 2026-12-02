# HybridSync

App Android para gestão de trabalho híbrido: o colaborador vê o calendário do mês, marca presença,
reserva uma mesa na planta do escritório e consulta quem estará presente. A administração acompanha
a ocupação (diária, semanal e mensal), a presença por equipe e controla a capacidade máxima.

Projeto da disciplina, baseado no documento de especificações (RF-001 a RF-012, RN-001 e RN-002, RNF-003 e RNF-005).

## Tecnologias

- Kotlin 2.2 e Jetpack Compose (Material 3)
- Banco de dados local SQLite com Room (sem servidor)
- Arquitetura em camadas: `view`, `controller`, `model`, `dao` e `connected`

## Estrutura

```
app/src/main/java/com/hybridsync/
  view/        telas e componentes (Compose)
  controller/  regras de negócio (colaborador, reserva, presença, relatório)
  model/       entidades e consultas
  dao/         acesso ao banco (Room)
  connected/   conexão com o banco e dados de demonstração
```

- RN-001 (uma reserva por colaborador por dia): chave primária `(cpf, dataReserva)`.
- RN-002 (uma mesa por reserva ativa): índice único `(escritório, mesa, dataAtiva)`.
- Senhas guardadas com hash PBKDF2 (RNF-005).

## Telas

Login, cadastro, calendário, dia, planta de mesas, reserva confirmada, minhas reservas, equipe presencial,
perfil, relatório de ocupação (diário, semanal e mensal, com controle de capacidade) e relatório de presença.

## Como rodar

1. Abra a pasta no Android Studio (JDK 17 a 21) ou use `./gradlew assembleDebug`.
2. Instale `app/build/outputs/apk/debug/app-debug.apk` em um celular ou emulador (Android 8.0 ou mais novo).
3. Os dados de demonstração são criados na primeira abertura, em relação à data daquele dia.

Contas de teste (senha `123456`):

| Perfil | E-mail |
|---|---|
| Colaborador | leonardo@hybridsync.com |
| Administradora | carla@hybridsync.com |

## Integrantes

- Débora Ramalho Carneiro
- Karis Megumi Shimizu
- Leonardo Christino Cordeiro dos Santos

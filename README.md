# TrendMaxx Remote

Recriação moderna do controle **DuoSat Trend Maxx**, baseada na análise do APK/descompilação em `../reference/`.

- **Pacote:** `com.trendmaxx.remote`

## Estado atual

- **Fase 1 concluída:** scaffold Android com Kotlin, Jetpack Compose, Material 3, navegação e tema neutro/moderno.
- **Fase 2 concluída:** protocolo com `RemoteKey` (ordinais originais), discovery UDP, cliente TCP/HTTP-like ALiPlay, parsing e testes.
- **Fase 3 concluída:** persistência do dispositivo pareado via DataStore Preferences.
- **Fase 4 concluída:** UI de descoberta/pareamento ligada ao protocolo real.
- **Fase 5 concluída:** controle remoto ligado ao envio de `key_command`.
- **Fase 6 parcial:** polimento base feito; falta validação com receptor real e ajustes finos de firmware/rede.

## Stack

- Kotlin, Gradle Kotlin DSL
- Jetpack Compose + Material 3
- Navigation Compose
- Coroutines
- DataStore (dependência já incluída para fase 3)
- JUnit 4 + `org.json` para testes de protocolo

## Abrir e rodar

1. Abra a pasta `trendmaxx-remote/` no Android Studio.
2. Use um JDK 17+ e Android SDK com API 35 instalada.
3. Se o Gradle wrapper jar não estiver presente, o Android Studio pode gerar/usar o wrapper; alternativamente execute `gradle wrapper`.
4. Rode os testes:

```bash
./gradlew test
```

5. Execute o app em um dispositivo/emulador Android (minSdk 26).

## Protocolo legado (referência)

- Discovery: UDP broadcast `255.255.255.255:18888`, payload `{"version":"2.0","os":"Android"}`.
- Comando: TCP HTTP-like para o IP/porta do receptor, `User-Agent: ALiPlay 2.0 @ Android`.
- Pairing: `{"request":"pairing","code":"..."}`.
- Key command: `{"request":"key_command","device_id":"...","key":N}`.
- `N` é o ordinal do enum original `KEYS` — não reordenar `RemoteKey`.

## Observações

- O app antigo falhava em Androids novos principalmente por cleartext/target SDK antigos; este projeto já inclui `usesCleartextTraffic` e `network_security_config`.
- Validação final requer um receptor Trend/DuoSat compatível na mesma rede.

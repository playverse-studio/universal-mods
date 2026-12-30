# Universal Mods

Minecraft 1.21.1 · Fabric

[최신 릴리스에서 JAR 다운로드](https://github.com/playverse-studio/universal-mods/releases/latest)

- [Universal Nickname](https://github.com/playverse-studio/universal-nickname)
- [Universal Team](https://github.com/playverse-studio/universal-team)
- [Universal Mission](https://github.com/playverse-studio/universal-mission)

설치에 필요한 의존성은 각 모드의 README에서 확인하세요.

## 배포

Actions → Release → Run workflow에서 세 소스 레포에 공통으로 존재하는 태그(예: 1.0.0)를 입력하세요. 각 태그를 빌드해 JAR 3개와 SHA256SUMS를 같은 버전의 GitHub Release에 올립니다.

## Fabric 및 NeoForge 동시 빌드

JDK 21과 이 프로젝트의 형제 디렉터리인 `mods` 아래에 Universal Config, Nickname, Team, Mission, Timer, Window 소스가 필요합니다. 이 저장소에서 다음 명령을 실행하세요.

```sh
bash ../mods/universal-timer/gradlew -p multiloader distribution
```

Architectury Loom이 Minecraft 1.21.1용 모드 6종을 로더별로 빌드합니다. 결과물은 `multiloader/build/libs`에서 파일명의 `-fabric-` 또는 `-neoforge-`로 구분합니다.

Fabric에서는 Fabric API와 Fabric Language Kotlin을, NeoForge에서는 Kotlin for Forge를 설치하세요. Universal Window는 클라이언트 전용이며 해당 로더의 Modern UI가 필요합니다.

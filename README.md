# CustomCropsLimit - 청크당 Pot 개수 제한 플러그인

CustomCrops 플러그인과 연동하여 청크당 pot 개수를 제한하는 Paper 플러그인입니다.

## 📋 개요

이 플러그인은 CustomCrops 플러그인의 pot 배치를 관리하고, 한 청크에 배치할 수 있는 pot의 최대 개수를 제한합니다. 이를 통해 서버의 균형잡힌 리소스 배분과 플레이어 간의 공정한 게임 환경을 유지할 수 있습니다.

## ✨ 주요 기능

- **청크당 pot 개수 제한**: 한 청크(16×16) 내에서 pot을 배치할 수 있는 최대 개수를 설정
- **설정 가능한 제한**: config.yml을 통해 제한 개수를 쉽게 커스터마이징
- **사용자 정의 메시지**: 제한 초과 시 표시할 메시지를 자유롭게 설정
- **메시지 변수 치환**: `{max-pots}`를 현재 제한 개수로 자동 치환
- **디버그 모드**: 플러그인의 동작을 상세히 모니터링할 수 있음
- **런타임 설정 변경**: 서버를 재시작하지 않고 콘솔/인게임 명령어로 제한값 변경 가능
- **간단한 구현**: 최소한의 오버헤드로 높은 호환성 제공

## 🚀 설치

### 사전 요구사항
- **Minecraft Paper Server 1.21.x**
- **CustomCrops 플러그인 3.6.40 이상**
- **Java 17 이상**

### 설치 단계

1. **JAR 파일 다운로드 또는 빌드**
   ```bash
   # 빌드 방법
   git clone https://github.com/yourusername/CustomCropsLimit.git
   cd CustomCropsLimit
   mvn clean package
   ```

2. **플러그인 설치**
   ```bash
   # target/customcrops-limit-1.0.0.jar를 server/plugins 폴더로 복사
   cp target/customcrops-limit-1.0.0.jar /path/to/server/plugins/
   ```

3. **서버 시작**
   ```bash
   java -jar server.jar nogui
   ```

4. **설정 파일 수정** (선택사항)
   ```
   plugins/CustomCropsLimit/config.yml
   ```

## ⚙️ 설정 (config.yml)

### 기본 설정

```yaml
pot-limit:
  # 기능 활성화 여부
  enabled: true
  
  # 청크당 최대 pot 개수
  # -1: 무제한
  # 0 이상: 제한 개수 (권장: 5~20)
  max-pots-per-chunk: 10
  
  # 제한 초과 시 플레이어에게 표시할 메시지
  # {max-pots}: 현재 최대 pot 개수로 자동 치환
  # &c: 빨강, &a: 초록, &e: 노랑, &6: 금색, &l: 굵게, &o: 기울임
  limit-exceeded-message: "&c청크에 pot의 최대 개수(&e{max-pots}&c)에 도달했습니다!"

# 디버그 모드 (콘솔에 상세 정보 출력)
debug: false
```

### 설정 예제

#### 예제 1: 청크당 5개로 제한
```yaml
pot-limit:
  enabled: true
  max-pots-per-chunk: 5
  limit-exceeded-message: "&c이 지역에는 더 이상 작물을 심을 수 없습니다!"
```

#### 예제 2: 무제한 (기능 비활성화)
```yaml
pot-limit:
  enabled: true
  max-pots-per-chunk: -1
```

#### 예제 3: 엄격한 제한 + 디버그
```yaml
pot-limit:
  enabled: true
  max-pots-per-chunk: 3
  limit-exceeded-message: "&6[작물 제한] &c최대 {max-pots}개까지 배치 가능합니다."

debug: true
```

## ⌨️ 명령어

서버 재시작 없이 콘솔/인게임에서 즉시 적용할 수 있습니다.

```text
/potlimit set <개수>      - 청크당 최대 pot 개수 설정 (음수 = 무제한)
/potlimit get             - 현재 설정값 조회
/potlimit enable          - 제한 기능 활성화
/potlimit disable         - 제한 기능 비활성화
/potlimit reload          - config.yml 다시 로드
/potlimit status          - 현재 상태 확인
```

### 콘솔 사용 예시

```text
potlimit set 12
potlimit reload
potlimit status
```

### 권한

```text
customcropslimit.command  (default: op)
```

## 📊 동작 방식

```
플레이어가 pot 배치 시도
    ↓
PotPlaceEvent 감지
    ↓
현재 청크의 pot 개수 계산
    ↓
제한값과 비교
    ├─ 초과 → 배치 취소 + 메시지 전송
    └─ 이내 → 배치 진행
```

## 💾 저장 구조

```
plugins/
└── CustomCropsLimit/
    ├── config.yml          # 플러그인 설정 파일
    └── (플러그인 데이터)
```

## 🔧 개발자 정보

### 프로젝트 구조

```
CustomCropsLimitPlugin/
├── pom.xml                                    # Maven 설정
├── README.md                                  # 이 파일
├── BUILD.md                                   # 빌드 가이드
├── ROADMAP.md                                 # 개발 계획
└── src/main/
    ├── java/com/example/customcropslimit/
    │   ├── CustomCropsLimitPlugin.java        # 메인 플러그인 클래스
    │   ├── config/
    │   │   └── ConfigManager.java             # 설정 관리
    │   ├── listener/
    │   │   └── PotPlaceListener.java          # 이벤트 리스닝
    │   └── util/
    │       └── CustomCropsUtil.java           # 유틸리티
    └── resources/
        ├── plugin.yml                         # 플러그인 정보
        └── config.yml                         # 기본 설정
```

### 빌드 방법

```bash
# 필수 요구사항
- JDK 17+
- Maven 3.8+

# 빌드
mvn clean package

# 결과
target/customcrops-limit-1.0.0.jar
```

자세한 빌드 가이드는 [BUILD.md](BUILD.md)를 참고하세요.

## 🐛 문제 해결

### pot이 감지되지 않음
- CustomCrops 플러그인이 정상 작동하는지 확인
- 서버 로그에서 오류 메시지 확인
- 디버그 모드 활성화하여 상세 정보 확인

### 메시지가 제대로 표시되지 않음
- config.yml의 인코딩이 UTF-8인지 확인
- 색상 코드(&c, &a 등)가 올바른지 확인

### 성능 문제
- 청크당 pot 개수가 많은 경우 계산이 느릴 수 있음
- 향후 버전에서 성능 최적화 예정

## 📋 라이선스

**GPL v3** - 자유롭게 수정 및 배포 가능하지만 오픈소스 유지 필요

## 🤝 기여

이 프로젝트에 기여하고 싶다면 GitHub에서 Pull Request를 제출하세요.

## 📝 변경 이력

### v1.0.0 (2026-03-20)
- 초기 버전 출시
- 청크당 pot 개수 제한 기능
- Config 파일 시스템
- PotPlaceEvent 리스닝
- 제한 메시지 `{max-pots}` 변수 지원
- `/potlimit` 명령어로 런타임 설정 변경 지원

## 📞 지원

문제가 발생하거나 기능을 제안하고 싶으면:
- GitHub Issues에 보고하기
- 디버그 모드 활성화하여 로그 확인

---

**작성자**: Your Name  
**마지막 업데이트**: 2026-03-20  
**버전**: 1.0.0  
**호환 버전**: Minecraft 1.21.x  
**의존성**: CustomCrops 3.6.40+, Paper API 1.21+

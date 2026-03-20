# 빌드 및 배포 가이드

## 사전 요구사항

- **JDK 17 이상** 설치
- **Maven 3.8 이상** 설치 (또는 IDE의 내장 Maven)
- **Minecraft Paper Server 1.21.x** 서버

## 빌드 방법

### 1. Maven을 사용한 빌드

프로젝트 루트 디렉토리에서:

```bash
# 프로젝트 클린 및 빌드
mvn clean package

# 또는 간단히
mvn package
```

빌드 결과:
- `target/customcrops-limit-1.0.0.jar` - 완성된 플러그인 JAR 파일

### 2. IDE를 사용한 빌드

#### IntelliJ IDEA:
1. 프로젝트 열기
2. 우측 Maven 패널 열기
3. `customcrops-limit` → `Lifecycle` → `package` 더블클릭

#### Eclipse:
1. 프로젝트 우클릭
2. `Run As` → `Maven package` 선택

#### VS Code:
1. 확장 프로그램 "Maven for Java" 설치
2. 좌측 Maven 탐색기에서 `package` 실행

## 배포 방법

### 1. Paper 서버에 설치

```bash
# 생성된 JAR 파일을 서버의 plugins 폴더에 복사
cp target/customcrops-limit-1.0.0.jar /path/to/server/plugins/

# 또는 Windows의 경우
copy target\customcrops-limit-1.0.0.jar "C:\path\to\server\plugins\"
```

### 2. 서버 시작

```bash
java -jar server.jar nogui
# 또는 start.sh (Linux/Mac)
```

### 3. 설정 파일 수정

서버 시작 후 다음 경로의 설정 파일을 수정합니다:
```
plugins/CustomCropsLimit/config.yml
```

설정 후 다음 명령으로 재로드합니다:
```
/reload
```

## 설정 파일 예제

### config.yml 설정값

```yaml
# true: 기능 활성화, false: 비활성화
pot-limit:
  enabled: true
  
  # 청크당 최대 pot 개수
  # -1 = 무제한, 0 이상 = 제한 개수
  max-pots-per-chunk: 10
  
  # 제한 초과 시 플레이어에게 표시할 메시지
  # &c = 빨강, &a = 초록, &e = 노랑, &6 = 금색
  limit-exceeded-message: "&c청크에 pot의 최대 개수에 도달했습니다!"

# 콘솔에 상세 정보 출력
debug: false
```

## 빌드 문제 해결

### Java 버전 오류

```
[ERROR] Source option 17 is not supported. Use 8 or less
```

**해결책:**
- `JAVA_HOME` 환경 변수를 JDK 17 이상으로 설정
- `pom.xml`의 `<source>` 및 `<target>` 버전 변경

### Maven 의존성 오류

```
[ERROR] Failed to execute goal on project customcrops-limit
```

**해결책:**
```bash
# Maven 캐시 초기화
mvn clean install -U

# 또는 로컬 저장소 삭제
rm -rf ~/.m2/repository
mvn clean install
```

### CustomCrops 플러그인을 찾을 수 없음

**해결책:**
1. CustomCrops 플러그인이 Paper 서버에 설치되어 있는지 확인
2. 서버의 `plugins/` 폴더에 `CustomCrops-*.jar` 파일이 있는지 확인
3. 플러그인 의존성 순서 확인 (CustomCrops가 먼저 로드되어야 함)

## 개발 환경 설정

### Visual Studio Code

필요한 확장 프로그램:
- Extension Pack for Java
- Maven for Java
- Debugger for Java

### IntelliJ IDEA

1. File > New > Project from Existing Sources
2. pom.xml 선택
3. Maven 프로젝트로 열기

### Eclipse

1. File > Import > Existing Maven Projects
2. 프로젝트 루트 폴더 선택

## 다음 단계

1. **더 많은 기능 추가**
   - `/croplimit reload` 명령 추가
   - 플레이어별 설정
   - 동적 제한 조정

2. **성능 최적화**
   - 비동기 pot 개수 계산
   - 캐싱 시스템 추가

3. **CustomCrops 깊은 통합**
   - CustomCrops API를 직접 사용한 효율적인 pot 감지
   - 고급 필터링 옵션 추가

4. **다국어 지원**
   - 한국어, 영어, 일본어 등 지원
   - 메시지 커스터마이징 개선

## 라이선스

이 플러그인은 GPL v3 라이선스 하에 배포됩니다.

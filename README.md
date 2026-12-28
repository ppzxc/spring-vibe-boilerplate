# spring-vibe-boilerplate

규칙을 어기면 빌드가 실패하는 hexagonal 멀티모듈 Spring Boot 템플릿이다. 이 문서는 적용된 요소와 강도, 수치를 정리한다. 작업 지침은 [AGENTS.md](AGENTS.md)에 있다.

## 시작하기

JDK 25가 필요하다. `qodanaScan`에는 Docker도 필요하다.

```bash
git config core.hooksPath .githooks       # clone마다 한 번
./gradlew :boilerplate-boot:bootRun       # 실행, http://localhost:8080
./gradlew spotlessApply                   # 포맷 적용
./gradlew build pitest                    # 변경을 넘기기 전
./gradlew build pitest qodanaScan         # 전체 검사
```

## 강도 표기

| 강도 | 의미 |
|---|---|
| **build** | `./gradlew build`가 실패한다. pre-push 훅과 CI에서도 실행한다 |
| **pitest** | `./gradlew pitest`가 실패한다. `build`에는 포함되지 않고 CI에서 실행한다 |
| **qodana** | `./gradlew qodanaScan`이 실패한다. `build`에는 포함되지 않고 CI에서 실행한다 |
| **CI** | CI에서만 실패한다 |
| **로컬 훅** | `core.hooksPath`를 설정한 clone에서만 막는다 |
| **에이전트** | Claude Code의 작업만 막거나 사용자에게 묻는다 |
| **권고** | 어겨도 실패하지 않는다 |

CI의 모든 job은 필수 check인 `ci-ok`로 모인다. 그래서 **build**, **pitest**, **qodana**, **CI** 위반은 모두 `main` 병합을 막는다.

## 한눈에 보는 수치

| 항목 | 기준 | 강도 |
|---|---|---|
| ArchUnit 규칙 | 46개, 위반 0건 | build |
| Branch 커버리지 | 클래스마다 90% 이상 | build |
| Line 커버리지 | 클래스마다 90% 이상 | build |
| Mutation score | 모듈마다 100% | pitest |
| Property test 시도 횟수 | property마다 1,000회 | build |
| Qodana 지적 | 0건 | qodana |
| Test strength | 모듈마다 100% | pitest |
| 정적 분석 지적과 컴파일 경고 | 0건, baseline 없음 | build |
| 주석, Javadoc, `@SuppressWarnings` | 0건 | build |
| 중복 코드 | 50 token 이상이면 실패 | build |

## 기술 스택

버전은 [libs.versions.toml](gradle/libs.versions.toml)에서 관리한다.

| 요소 | 버전 | 용도 |
|---|---|---|
| ArchUnit | 1.5.1 | 아키텍처 규칙 |
| Error Prone | 2.54.0 | 컴파일 시점 버그 검사 |
| Find Security Bugs | 1.14.0 | SpotBugs 보안 규칙 |
| Gradle | 9.9.4 | 빌드 |
| JaCoCo | 0.8.16 | 커버리지 |
| Java | 25 | 언어, toolchain |
| jqwik | 1.10.2 | Property test |
| JSpecify | 1.0.1 | Null 표기 |
| NullAway | 0.14.4 | Null 안전성 검사 |
| Palantir Java Format | 2.103.0 | Java 포맷 |
| PIT | 1.31.1 | Mutation test |
| PMD, CPD | 7.30.0 | 정적 분석, 중복 검사 |
| Qodana Gradle plugin | 2026.3.4 | IntelliJ 검사 |
| Spotless Gradle plugin | 8.12.0 | 포맷 실행 |
| SpotBugs | 4.10.5 | 바이트코드 분석 |
| Spring Boot | 4.2.1 | 애플리케이션 프레임워크 |

JUnit Jupiter와 AssertJ의 버전은 Spring Boot BOM을 따른다.

## 모듈

`checkModule`이 모듈 이름과 의존성을 검사한다. 강도는 **build**다. 아래 종류에 맞지 않는 모듈 이름도 실패한다.

| 모듈 | 허용하는 모듈 의존성 | 외부 라이브러리 | Mutation test |
|---|---|---|---|
| `*-adapter-input-*` | `application` | 허용 | 필수 |
| `*-adapter-output-*` | `application`, `domain` | 허용 | 필수 |
| `*-application` | `domain` | JSpecify만 | 필수 |
| `*-application-autoconfigure` | `application` | 허용 | 필수 |
| `*-architecture-test` | 없음 (테스트 의존성만) | 허용 | 제외 |
| `*-boot` | `application-autoconfigure`, 모든 adapter | 허용 | 제외 |
| `*-domain` | 없음 | JSpecify만 | 필수 |

## 품질 검사

| 요소 | 적용 수준 | 끈 규칙 | 강도 | 설정 |
|---|---|---|---|---|
| `checkComments` | `boilerplate/`의 Java 코드와 모듈 빌드 파일에서 주석, Javadoc, `@SuppressWarnings` 금지 | 없음 | build | [CheckCommentsTask](build-logic/src/main/kotlin/CheckCommentsTask.kt) |
| CPD | 50 token, 전체 모듈의 main과 test | 없음 | build | [repository-checks](build-logic/src/main/kotlin/repository-checks.gradle.kts) |
| Error Prone | 기본으로 꺼진 검사와 제안까지 모두 켬 | 8개 | build | [disabled-checks](config/errorprone/disabled-checks.properties) |
| JaCoCo | 클래스마다 line 90%, branch 90%. 모든 모듈의 결과를 합쳐 계산 | 없음 | build | [coverage-conventions](build-logic/src/main/kotlin/coverage-conventions.gradle.kts) |
| javac | `-Xlint:all -Werror` | 없음 | build | [compiler-checks](build-logic/src/main/kotlin/compiler-checks.gradle.kts) |
| NullAway | error, JSpecify mode. `@NullMarked` 표기 필수 | 없음 | build | [compiler-checks](build-logic/src/main/kotlin/compiler-checks.gradle.kts) |
| PIT | mutation, line coverage, test strength 모두 100%. `STRONGER`와 mutator 4개 추가 | 없음 | pitest | [mutation-conventions](build-logic/src/main/kotlin/mutation-conventions.gradle.kts) |
| PMD | Java 규칙 8개 범주 전체, 가장 낮은 priority 5까지 | main 8개, test 9개 | build | [config/pmd](config/pmd) |
| Qodana | 모든 inspection, fail threshold 0, 제한 시간 20분 | 99개 | qodana | [config/qodana](config/qodana) |
| Spotless | Palantir Java Format과 다르면 실패. 사용하지 않는 import 금지 | 없음 | build | [format-checks](build-logic/src/main/kotlin/format-checks.gradle.kts) |
| SpotBugs, Find Security Bugs | effort `MAX`, confidence `LOW`부터 보고, 선택 detector 16개 추가 | 2개 (하나는 domain에만) | build | [static-analysis](build-logic/src/main/kotlin/static-analysis.gradle.kts), [exclude](config/spotbugs/exclude.xml) |

규칙을 끌 때는 설정 파일에 이유를 함께 적는다. Error Prone은 이유가 비어 있으면 빌드가 실패한다. PMD, Qodana, SpotBugs의 이유는 사람이 확인한다.

## 아키텍처 규칙

ArchUnit 규칙은 46개이고 강도는 모두 **build**다. 코드는 [boilerplate-architecture-test](boilerplate/boilerplate-architecture-test/src/test/java/io/github/ppzxc/boilerplate/architecture)에 있다.

| 테스트 | 규칙 수 | 주요 내용 |
|---|---|---|
| `DependencyRulesTest` | 9 | 계층 의존 방향, 패키지 순환 금지, core에서 시스템 시계 읽기 금지, field injection 금지, 일반 예외와 표준 출력 금지 |
| `NamingRulesTest` | 17 | 계층별 클래스 이름, `Impl`·`Util`·`Dto` 같은 모호한 이름과 약어 금지, use case 메서드에 업무 동작 이름 사용 |
| `RegistrationRulesTest` | 3 | component scan 금지, 모든 service와 adapter를 `@AutoConfiguration`으로 등록, imports 파일 일치 |
| `ShapeRulesTest` | 6 | port마다 메서드 1개, service마다 같은 이름의 use case 1개, domain 필드는 모두 `final` |
| `TestPresenceRulesTest` | 3 | service, adapter, controller, auto-configuration마다 자체 테스트 필수, end-to-end 테스트 1개 이상 |
| `TestRulesTest` | 8 | 모든 domain 타입에 property test 필수, 테스트 비활성화 금지, 시도 횟수 변경 금지, 커버리지 제외 금지 |

## 테스트

| 요소 | 적용 수준 | 강도 |
|---|---|---|
| End-to-end | `@SpringBootTest`로 `main` 메서드부터 실행 | build |
| `build-logic` 테스트 | `checkComments`와 `checkModule`의 판정 로직 검사 | build |
| jqwik | 1,000회, 실행마다 새 입력, 실패 데이터베이스 없음. 고정 seed를 남기면 실패 | build |
| JUnit Jupiter, AssertJ | 단위 테스트와 adapter 테스트 | build |

## 훅과 에이전트 보호

| 요소 | 동작 | 강도 |
|---|---|---|
| `.editorconfig` | UTF-8, LF, 들여쓰기 기본 2칸, Java 4칸에 한 줄 120자, Kotlin은 tab | 권고 |
| `block-dangerous-git.sh` | `--no-verify`, force push, `reset --hard`, `clean -f` 차단 | 에이전트 (차단) |
| `commit-msg` | Conventional Commits 형식이 아니면 거부. CI는 커밋 메시지를 검사하지 않음 | 로컬 훅 |
| `pre-push` | `./gradlew build` 실행 | 로컬 훅 |
| `protect-rules.sh`, `permissions.ask` | 빌드 규칙, 아키텍처 테스트, Claude Code 설정을 바꾸기 전에 확인 요청 | 에이전트 (질문) |

두 셸 스크립트는 명령의 텍스트만 비교하므로 우회할 수 있다. 보안 경계로 쓰지 않는다.

## CI와 저장소

CI는 PR, `main` push, 매주 일요일 18:00 UTC에 실행한다. 설정은 [ci.yml](.github/workflows/ci.yml)에 있다.

| 요소 | 적용 수준 | 강도 |
|---|---|---|
| Action 고정 | 모든 action을 commit SHA로 고정 | 권고 |
| `ci-ok` | 모든 job이 `success`여야 통과. 건너뛰거나 취소한 job도 실패로 처리 | CI (필수 check) |
| CodeQL | `security-and-quality`, 지적 0건, 제한 시간 30분 | CI |
| Dependabot | Gradle과 GitHub Actions, 매주, 새 버전은 7일 뒤 반영 | 자동 PR |
| gitleaks | 전체 git 기록을 받아 비밀 정보 검사, 제한 시간 10분 | CI |
| Gradle job | `build`, `pitest`, `qodanaScan`을 따로 실행, 제한 시간 각 30분 | CI |
| 훅 테스트 | git 훅과 Claude Code 훅의 동작 검사, 제한 시간 5분 | CI |
| `main` ruleset | PR과 `ci-ok` 필수, 삭제와 force push 금지, 우회 권한 없음, 필수 승인 0명 | GitHub 설정 |

`main` ruleset은 GitHub에만 있는 설정이다. 이 템플릿으로 만든 새 저장소에는 직접 추가한다.

## 샘플: `todo`

`todo`는 모든 계층을 한 번씩 지나가는 예제다. 새 기능은 이 구조를 따른다. 먼저 새 기능을 추가하고 나서 샘플을 지운다. 계층이 비면 아키텍처 규칙이 실패한다.

| 요청 | 성공 | 실패 |
|---|---|---|
| `POST /todos` | 201, `Location` 헤더 | 400: 제목이 비었거나 100자 초과 |
| `GET /todos/{id}` | 200 | 404: 없는 id |
| `POST /todos/{id}/complete` | 204 | 404: 없는 id |

데이터는 메모리에만 저장하므로 재시작하면 사라진다. 데이터베이스, 인증, 컨테이너 이미지, 배포 설정은 들어 있지 않다.

## 라이선스

[MIT](LICENSE)

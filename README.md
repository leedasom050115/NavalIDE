# NavalIDE

**조선해양공학 특화 프로그래밍 언어(DSL)와 통합 개발 환경(IDE)**

NavalIDE는 선박, 보 구조물, 파동과 같은 공학적 개념을 직관적인 문법으로 표현하고 계산할 수 있도록 설계한 개발 환경입니다. Java 8과 Swing을 기반으로 전용 언어의 어휘 분석기, 구문 분석기, 인터프리터부터 코드 편집기와 시각화 기능까지 구현했습니다.

![NavalIDE 실행 화면](docs/images/ide.png)

## 개발 배경

조선해양공학과 컴퓨터공학을 함께 공부하며, 전공 문제를 코드로 옮기는 과정에 어려움을 느꼈습니다. 생성형 AI로 코드를 작성할 수 있어도 변수와 함수의 의미를 이해하지 못하면 오류를 해결하거나 코드를 수정하기 어렵습니다. 또한 반복되는 공학 계산을 매번 수식과 코드로 구현하는 것은 비효율적이었습니다.

이를 개선하기 위해 계산식을 단순히 자동으로 실행하는 프로그램보다, 사용자가 직접 이해하고 수정할 수 있는 전용 문법과 개발 환경을 설계했습니다. 전공 물리량과 반복 계산을 언어 자체의 기능으로 제공해 사용자가 문제 정의와 계산 결과 분석에 집중할 수 있도록 했습니다.

## 주요 기능

| 기능 | 구현 내용 |
| --- | --- |
| 도메인 특화 언어 | `ship`, `beam`, `wave` 객체 정의 및 변수, 연산, 배열, 행렬, 조건문, 반복문, 함수 지원 |
| 언어 처리 | Lexer, Parser, Interpreter를 거쳐 작성된 DSL을 실행 |
| 공학 계산 | 선박 배수량, 프루드 수, 보의 굽힘응력과 처짐, 파속 등 도메인 내장 함수 |
| 단위 및 입력 검증 | 물리량의 단위와 입력 범위를 확인하고 잘못된 입력을 경고 또는 오류로 안내 |
| 확장성 | 일반 함수 및 도메인 전용 사용자 함수를 등록하고 다른 DSL 파일에서 재사용 |
| 개발 환경 | 문법 강조, 전공 변수 및 함수 안내, 파일 저장/불러오기, 오류 위치 표시, 라이트/다크 모드 |
| 시각화 | 선 그래프, 막대그래프, 선박·보·파동의 2D 모델; 보의 하중 및 지지점 위치를 마우스로 조작 |

## DSL 사용 예시

길이 5 m의 단순지지보 중앙에 10 kN의 집중하중이 작용하는 문제입니다.

```text
beam B1 {
    L = 5 m
    E = 200000000000 Pa
    I = 0.00001 m4
    c = 0.1 m
    P = 10000 N
    loadPos = 2.5 m
    supportA = 0 m
    supportB = 5 m
}

print(B1.pointLoadMoment())
print(B1.pointLoadStress())
print(B1.pointLoadDeflection())
model(B1)
```

| 결과 | 계산값 |
| --- | ---: |
| 최대 굽힘모멘트 | 12,500 N·m |
| 최대 굽힘응력 | 125 MPa |
| 중앙 처짐 | 약 13.021 mm |

위 결과는 최종 프로젝트 보고서에서 MATLAB과 동일한 조건으로 비교한 결과와 일치합니다. 이 예제는 동봉된 JAR의 인터프리터로도 실행해 확인했습니다.

### 일반 코드와 DSL의 차이

예를 들어 일반 Java 코드에서는 중앙 집중하중 조건에서 처짐과 굽힘모멘트 등의 계산식을 직접 구현합니다.

```java
#java 언어로 구현한 버전
double L = 5.0, E = 200e9, I = 1e-5;
double P = 10000.0, c = 0.1;

double moment = P * L / 4.0;
double stress = moment * c / I;
double deflection = P * Math.pow(L, 3) / (48 * E * I);

System.out.println(moment);
System.out.println(stress);
System.out.println(deflection);
```

NavalIDE에서는 필요한 물리량을 객체에 정의한 후 내장 함수를 호출합니다. 계산식의 구현을 언어 내부로 옮겼기 때문에 동일한 함수를 다른 하중이나 지지점 조건에서도 재사용할 수 있습니다. 별도의 그래프 코드 없이 `model(B1)`으로 모델을 확인할 수 있습니다.

### 사용자 함수

```text
domainfunction beam supportRatio() {
    return (supportB - supportA) / L
}
```

사용자 함수 등록 기능을 통해 작성한 함수를 저장하고 재사용할 수 있습니다. 배열, 행렬, 일반 함수 및 그래프 호출 예시는 [numerical.dsl](examples/numerical.dsl)에서 확인할 수 있습니다.

## 실행 화면

**선박 2D 모델링**

![Ship 모델](docs/images/ship-model.png)

**파동 2D 모델링**

![Wave 모델](docs/images/wave-model.png)

**하중 및 지지점 위치를 조작한 보 구조물의 2D 모델**

![보 구조물 모델](docs/images/beam-model.jpg)

**하중에 따른 중앙 처짐 그래프**

![하중과 처짐 그래프](docs/images/plot.png)

## 시스템 구조

```mermaid
flowchart LR
    A["DSL 코드"] --> B["Lexer: 토큰화"]
    B --> C["Parser: 구문 트리"]
    C --> D["Interpreter: 실행"]
    E["DomainCatalog / Ship / Beam / Wave"] --> D
    F["사용자 정의 함수"] --> D
    D --> G["계산 결과"]
    D --> H["그래프 / 2D 모델"]
```

| 구성 요소 | 역할 |
| --- | --- |
| [Lexer.java](src/navalide/Lexer.java) | 입력 문자열을 토큰으로 분리 |
| [Parser.java](src/navalide/Parser.java) | 토큰의 문법 구조 분석 및 구문 노드 생성 |
| [Interpreter.java](src/navalide/Interpreter.java) | 명령 실행, 변수 범위와 함수 관리, 계산 및 결과 처리 |
| [DomainCatalog.java](src/navalide/DomainCatalog.java) | 도메인별 변수, 내장 함수, 입력 조건 정의 |
| [Ship.java](src/navalide/Ship.java), [Beam.java](src/navalide/Beam.java), [Wave.java](src/navalide/Wave.java) | 계산 객체 및 공학 계산 구현 |
| [IDEFrame.java](src/navalide/IDEFrame.java), [SyntaxEditor.java](src/navalide/SyntaxEditor.java) | 편집 및 실행 환경, 문법 강조, 결과 출력 |
| [UserFunctionLibrary.java](src/navalide/UserFunctionLibrary.java) | 사용자 함수 저장 및 검증 |
| [PlotPanel.java](src/navalide/PlotPanel.java), [ModelPanel.java](src/navalide/ModelPanel.java) | 계산 결과 시각화 |

## 실행 방법

**요구 환경:** Java 8 이상, GUI를 실행할 수 있는 데스크톱 환경

저장소를 다운로드한 뒤 프로젝트 폴더에서 다음 명령을 실행합니다.

```bash
java -jar NavalIDE_FINAL.jar
```

프로그램에서 **열기**를 선택해 `examples/`의 DSL 파일을 불러오거나 직접 작성한 후, **실행(Ctrl+Enter)**을 누르면 계산 결과를 확인할 수 있습니다.

### 소스코드에서 실행

JDK가 설치된 환경에서 다음과 같이 빌드할 수 있습니다. 별도의 외부 라이브러리는 필요하지 않습니다.

```bash
mkdir -p out
javac -encoding UTF-8 -source 8 -target 8 -d out src/navalide/*.java
java -cp out navalide.Main
```

Windows의 Eclipse에서는 Existing Projects into Workspace로 열고 `Main.java`를 Java Application으로 실행할 수 있습니다.

## 예제 파일

- [ship.dsl](examples/ship.dsl): 배수용적, 배수량, 프루드 수, 유효동력
- [beam.dsl](examples/beam.dsl): 단순지지보의 굽힘모멘트, 응력, 처짐
- [beam-offset.dsl](examples/beam-offset.dsl): 하중 및 지지점 위치가 다른 보 모델
- [wave.dsl](examples/wave.dsl): 파속 및 주파수
- [numerical.dsl](examples/numerical.dsl): 사용자 함수, 반복문, 그래프, 행렬 곱셈

## 기술 스택

- Java 8
- Java Swing, Graphics2D
- DSL, Lexer, Parser, Interpreter

NavalIDE는 학부 개인 개발 프로젝트로, 전공 계산과 프로그래밍을 연결하기 위해 제작했습니다. 구현된 계산 모델은 학습과 개념 검증을 목적으로 하며 전문 설계 해석 도구를 대체하지 않습니다.

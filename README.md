# NavalIDE

**조선해양공학 전용 프로그래밍 언어(DSL)와 통합 개발 환경(IDE)**

NavalIDE는 조선해양공학의 계산 대상을 중심으로 코드를 작성할 수 있도록 설계한 전용 언어와 개발 환경입니다. Java 8과 Swing을 기반으로 언어 해석기, 코드 편집기, 공학 계산 및 2D 모델링 기능을 구현했습니다.

![NavalIDE 실행 화면](docs/images/ide.png)

## 1. 개발 배경 및 목표

조선해양공학과 컴퓨터공학을 함께 공부하면서 전공 문제를 코드로 해결하는 다양한 경험을 했습니다. 생성형 AI를 활용하면 코드 작성 자체는 비교적 쉬워졌지만, 작성된 코드의 구조와 변수의 의미를 이해하지 못한 상태에서는 오류를 해결하거나 원하는 기능을 수정하기 어려웠습니다.

특히 프로그래밍에 익숙하지 않은 공학자가 복잡한 문법을 배우고 반복되는 계산식을 매번 구현하는 과정에는 많은 부담이 있었습니다. 이에 공학적 개념을 직관적으로 표현할 수 있는 전용 언어를 설계하고, 계산과 시각화 기능을 하나의 개발 환경에 통합하고자 했습니다.

## 2. 시스템 구성 및 처리 흐름

```mermaid
flowchart LR
    A["DSL 코드 편집"] --> B["Lexer"]
    B --> C["Parser"]
    C --> D["Interpreter"]
    E["Ship / Beam / Wave"] --> D
    F["사용자 정의 함수"] --> D
    D --> G["수치 결과"]
    D --> H["그래프와 2D 모델"]
```

| 구성 | 주요 역할 |
| --- | --- |
| [Main.java](src/navalide/Main.java), [IDEFrame.java](src/navalide/IDEFrame.java) | 프로그램 실행과 통합 개발 환경 관리 |
| [Lexer.java](src/navalide/Lexer.java) | 토큰 생성 |
| [Parser.java](src/navalide/Parser.java) | 구문 분석과 AST 생성 |
| [Interpreter.java](src/navalide/Interpreter.java) | 코드 실행, 변수와 함수 관리 |
| [DomainCatalog.java](src/navalide/DomainCatalog.java) | 전공 변수, 함수, 입력 조건 관리 |
| [Ship](src/navalide/Ship.java), [Beam](src/navalide/Beam.java), [Wave](src/navalide/Wave.java) | 공학 계산 객체 |
| [UserFunctionLibrary.java](src/navalide/UserFunctionLibrary.java) | 사용자 정의 함수 저장과 검증 |
| [SyntaxEditor.java](src/navalide/SyntaxEditor.java) | 문법 강조 및 코드 편집 |
| [PlotPanel.java](src/navalide/PlotPanel.java), [ModelPanel.java](src/navalide/ModelPanel.java) | 그래프 및 2D 모델링 |

## 3. 전용 프로그래밍 언어(DSL) 설계

### 3.1 계산 대상 정의 문법

처음 C++을 배우면서 클래스와 객체를 정의하는 문법뿐만 아니라, 클래스를 실제 계산에 왜 사용해야 하는지 이해하기 어려웠습니다. 이를 바탕으로 사용자가 클래스의 구현 과정을 직접 작성하기보다 전공에서 사용하는 계산 대상을 먼저 정의할 수 있도록 문법을 설계했습니다.

**C++에서 객체를 정의하는 예시**

```cpp
#include <iostream>

class Ship {
public:
    double LWL, B, T, Cb;

    Ship(double l, double b, double t, double cb)
        : LWL(l), B(b), T(t), Cb(cb) {}

    double volume() const {
        return LWL * B * T * Cb;
    }
};

int main() {
    Ship A(60, 10, 3, 0.7);
    std::cout << A.volume();
}
```

**NavalIDE에서 동일한 계산 대상을 정의하는 예시**

```text
ship A {
    LWL = 60 m
    B = 10 m
    T = 3 m
    Cb = 0.7
}

print(A.volume())
```

실행 결과: `1,260 m³`

NavalIDE에서는 클래스와 생성자를 직접 정의하지 않고도 `ship`, `beam`, `wave` 키워드를 이용해 계산 대상을 생성할 수 있습니다. 변수명과 단위를 함께 입력하고 내장 함수를 호출하는 방식으로 계산식의 의미에 집중할 수 있도록 했습니다.

| 계산 대상 | 정의 문법 | 주요 용도 |
| --- | --- | --- |
| 선박 | `ship A { ... }` | 선박 제원 및 성능 계산 |
| 보 구조물 | `beam B1 { ... }` | 굽힘모멘트, 응력, 처짐 계산 |
| 파동 | `wave W1 { ... }` | 파속 및 주파수 계산 |

### 3.2 기본 프로그래밍 문법

NavalIDE는 객체 정의와 공학 내장 함수에만 한정된 계산 프로그램이 아닙니다. MATLAB의 간결한 수식 및 행렬 표현과 Java, C++의 중괄호 제어문을 참고하여 기본 프로그래밍 기능을 함께 구현했습니다.

| 구분 | 문법 예시 |
| --- | --- |
| 변수와 연산 | `x = 10`, `y = x * 2` |
| 배열 | `a = [1, 2, 3]` |
| 행렬 | `M = [[1, 2], [3, 4]]` |
| 조건문 | `if (x > 5) { ... }` |
| 반복문 | `for i = 1 to 10 { ... }` |
| 일반 함수 | `function square(x) { ... }` |
| 객체 내장 함수 | `A.volume()` |
| 결과 출력 | `print(x)` |
| 그래프 | `plot(x, y)`, `bar(x, y)` |
| 2D 모델링 | `model(A)` |

```text
function square(x) {
    return x * x
}

for i = 1 to 3 {
    print(square(i))
}

x = 10

if (x > 5) {
    print(x)
}
```

## 4. 언어 처리 시스템

### 4.1 Lexer

입력된 DSL 코드를 문자 단위로 분석하여 토큰으로 분리합니다. Java의 enum으로 토큰의 종류를 정의하고, 토큰의 종류, 문자열, 코드 줄 번호를 보관합니다.

예를 들어 `LWL = 60 m`은 다음과 같이 분석됩니다.

| 입력 | 토큰 종류 |
| --- | --- |
| LWL | IDENTIFIER |
| = | EQUALS |
| 60 | NUMBER |
| m | IDENTIFIER |

분리된 토큰을 ArrayList에 저장하여 Parser로 전달합니다. 공백과 주석을 처리하고 잘못된 문자가 입력되면 오류가 발생한 위치를 확인할 수 있습니다.

### 4.2 Parser

토큰의 순서와 조합을 분석하여 추상 구문 트리(AST)를 생성합니다. Statement와 Expression 인터페이스를 기준으로 각 명령과 수식을 구분했습니다.

| 구문 노드 | 역할 |
| --- | --- |
| Definition | 계산 객체 정의 |
| Assignment | 변수 대입 |
| NumberExpr | 숫자 표현 |
| BinaryExpr | 이항 연산 |
| FunctionDef | 사용자 함수 정의 |
| ForStatement | 반복문 |

연산자 우선순위와 문법 오류를 처리하여 Interpreter에 실행할 수 있는 명령 구조를 전달합니다.

### 4.3 Interpreter

구문 분석 결과를 순서대로 실행합니다. Map과 LinkedHashMap으로 변수, 계산 객체와 사용자 정의 함수를 관리하며, 객체 생성, 함수 호출, 조건문, 반복문 및 수치 연산을 수행합니다. 실행 결과는 출력 문자열, 그래프 데이터, 2D 모델 데이터로 구성하여 개발 환경에 전달합니다.

## 5. 공학 계산 객체와 내장 함수

### 5.1 객체 구조

서로 다른 공학 계산 대상을 공통 구조로 관리하기 위해 Java의 상속과 다형성을 활용했습니다.

```mermaid
classDiagram
    EngineeringObject <|-- Ship
    EngineeringObject <|-- Beam
    EngineeringObject <|-- Wave
    class EngineeringObject {
        +calculate(function, line)
    }
    class Ship
    class Beam
    class Wave
```

공통 부모 클래스인 EngineeringObject를 상속한 각 클래스에서 calculate()를 오버라이딩하여 대상별 계산을 수행합니다. 전공 계산을 추가하거나 확장할 때 기존 객체의 공통 기능을 재사용할 수 있습니다.

### 5.2 내장 변수 및 함수

| 도메인 | 주요 변수 | 내장 함수 |
| --- | --- | --- |
| Ship | LWL, B, T, Cb, rho, V, RT | volume(), displacement(), froude(), effectivePower() |
| Beam | L, P, E, I, c, M, loadPos, supportA, supportB | sectionModulus(), bendingStress(), pointLoadMoment(), pointLoadStress(), pointLoadDeflection() |
| Wave | H, lambda, Tw | waveSpeed(), waveFrequency() |

변수의 의미, 단위, 계산식을 안내창에서 확인할 수 있도록 설계했습니다. 입력 단위와 허용 범위도 검사합니다.

### 5.3 사용자 정의 함수 등록 및 재사용

개발 환경에서 계산 대상, 함수명, 계산식을 입력하면 DSL 함수로 변환하여 저장할 수 있습니다. 등록된 함수는 다른 DSL 파일에서도 재사용할 수 있습니다.

```text
domainfunction ship slenderness() {
    return LWL / B
}

ship S1 {
    LWL = 60 m
    B = 10 m
}

print(S1.slenderness())
```

실행 결과: `6`

함수 등록 시 중복 이름과 문법 오류 등을 검증하고, 등록된 함수는 프로젝트의 `data/user-functions.dsl`에 저장됩니다.

## 6. 공학 수치 계산

구조해석과 수치해석에서 배열과 행렬을 활용할 수 있도록 수치 계산 기능을 구현했습니다. 복잡한 자료형 선언 없이 배열과 행렬을 정의하고 연산할 수 있습니다.

### 6.1 배열 연산

```text
p = [1, 2, 3]
q = [4, 5, 6]

print(p + q)
```

실행 결과: `[5, 7, 9]`

### 6.2 행렬 연산

```text
A = [[1, 2], [3, 4]]
B = [[5, 6], [7, 8]]

print(A + B)
print(matmul(A, B))
print(transpose(A))
```

실행 결과:

```text
A+B = [[6, 8], [10, 12]]
matmul(A,B) = [[19, 22], [43, 50]]
transpose(A) = [[1, 3], [2, 4]]
```

행렬 곱셈은 두 행렬의 크기를 검사하고, 반복문을 통해 각 원소의 곱과 합을 계산하는 방식으로 구현했습니다.

[행렬 연산 구현 코드 보기](src/navalide/Interpreter.java)

## 7. 그래프 및 2D 모델링

### 7.1 데이터 시각화

배열과 사용자 함수를 이용하여 계산 데이터를 생성하고 선 그래프와 막대그래프로 출력할 수 있습니다.

```text
function resistance(v) {
    return 450 * v * v + 5000
}

speed = [2, 4, 6, 8, 10]
R = [resistance(2), resistance(4), resistance(6), resistance(8), resistance(10)]

plot(speed, R)
bar(speed, R)
```

위 저항식은 데이터 시각화를 설명하기 위한 가상 모델입니다. 그래프는 Java Swing의 JPanel과 Graphics2D를 이용해 직접 구현했습니다.

![하중과 처짐 그래프](docs/images/plot.png)

*위 실행 화면은 하중과 중앙 처짐의 관계를 시각화한 별도 예제입니다.*

### 7.2 Ship: 선박 모델링

입력된 선박의 주요 제원에 따라 측면과 평면의 개략 형상을 표시합니다.

![Ship 2D 모델링](docs/images/ship-model.png)

### 7.3 Beam: 보 구조물 모델링

입력된 하중과 지지 조건을 기반으로 보의 변형 형상을 표시합니다. 마우스로 하중과 지지점의 위치를 변경할 수 있습니다.

![Beam 2D 모델링](docs/images/beam-model.jpg)

### 7.4 Wave: 파동 모델링

파고, 파장, 주기를 입력하면 파형을 표시하고, 계산된 파속에 따라 파형의 이동을 시각화할 수 있습니다.

![Wave 2D 모델링](docs/images/wave-model.png)

## 8. 개발 환경과 편의 기능

- 문법 강조, 줄 번호 및 커서 위치 표시
- 전공 변수와 함수 안내 및 코드 자동 삽입
- 사용자 정의 함수 등록, 수정, 삭제
- DSL 파일 저장 및 불러오기
- 문법 오류와 계산 오류의 위치 및 원인 안내
- 라이트 모드와 다크 모드

## 9. 실행 결과 검증

길이 5 m의 단순지지보 중앙에 10,000 N의 집중하중이 작용하는 조건에서 MATLAB과 NavalIDE의 계산 결과를 비교했습니다.

```text
beam B1 {
    L = 5 m
    E = 200000000000 Pa
    I = 0.00001 m4
    c = 0.1 m
    P = 10000 N
    supportA = 0 m
    supportB = 5 m
    loadPos = 2.5 m
}

print(B1.pointLoadMoment())
print(B1.pointLoadStress())
print(B1.pointLoadDeflection())
model(B1)
```

| 항목 | MATLAB 비교값 | NavalIDE |
| --- | ---: | ---: |
| 최대 굽힘모멘트 | 12,500 N·m | 12,500 N·m |
| 최대 굽힘응력 | 125 MPa | 125 MPa |
| 중앙 처짐 | 약 13.021 mm | 약 13.021 mm |

최종 보고서에 기록된 MATLAB 비교값이며, NavalIDE의 수치 결과는 제공된 JAR의 인터프리터로도 확인했습니다.

MATLAB에서는 계산식과 처짐선도 출력 코드를 작성해야 하지만, NavalIDE에서는 물리량을 입력하고 내장 함수와 `model()`을 호출하여 계산 및 시각화를 수행할 수 있습니다.

## 10. 실행 방법

**요구 환경:** Java 8 이상, 데스크톱 GUI 환경

저장소를 내려받고 프로젝트 폴더에서 실행합니다.

```bash
java -jar NavalIDE_FINAL.jar
```

프로그램에서 원하는 DSL 파일을 열거나 직접 작성하고 실행(Ctrl+Enter)을 누릅니다.

### 소스코드에서 실행

```bash
mkdir -p out
javac -encoding UTF-8 -source 8 -target 8 -d out src/navalide/*.java
java -cp out navalide.Main
```

Eclipse에서는 Java 프로젝트로 열고 Main.java를 Java Application으로 실행할 수도 있습니다.

### 실행 예제

- [선박 계산](examples/ship.dsl)
- [단순지지보 계산](examples/beam.dsl)
- [편심 하중 및 지지점 변경](examples/beam-offset.dsl)
- [파동 계산](examples/wave.dsl)
- [사용자 함수, 반복문, 그래프, 행렬 연산](examples/numerical.dsl)

## 11. 개발 경험

개발 과정에서는 DSL 문법과 필요한 기능, 언어 처리 구조를 먼저 구상하고 AI를 세부 코드 구현과 테스트 예제 생성에 활용했습니다. 기능을 실제 실행하며 결과를 확인하고 수정하는 과정을 반복했습니다.

**기술 스택:** Java 8, Java Swing, Graphics2D, DSL, Lexer, Parser, Interpreter

본 프로젝트는 공학 개념과 프로그래밍을 연결하기 위한 학부 프로젝트입니다. 구현된 계산 모델은 학습과 개념 검증을 목적으로 하며 전문 설계 해석 도구를 대체하지 않습니다.

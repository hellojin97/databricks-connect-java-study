# Databricks Java SDK 실습

Databricks Java SDK로 실행 테스트

## 통신 흐름

```mermaid
sequenceDiagram
    participant M as Main.java
    participant S as Java SDK
    participant C as .databrickscfg
    participant W as 작업 공간 REST API
    participant H as SQL 웨어하우스

    M->>S: WorkspaceClient 생성 (프로필 이름)
    S->>C: 프로필 읽기
    C-->>S: host, token

    Note over S,W: 모든 요청은 HTTPS + 헤더 Authorization Bearer 토큰

    M->>S: currentUser().me()
    S->>W: GET /api/2.0/preview/scim/v2/Me
    W-->>M: 사용자 정보

    M->>S: warehouses().list()
    S->>W: GET /api/2.0/sql/warehouses
    W-->>M: 웨어하우스 목록

    M->>S: statementExecution().executeStatement(SQL, 웨어하우스 ID)
    S->>W: POST /api/2.0/sql/statements (최대 30초 대기)
    W->>H: SQL 실행 (꺼져 있으면 자동 시작)
    H-->>W: 실행 결과
    loop 상태가 PENDING 또는 RUNNING 인 동안 2초마다
        M->>S: getStatement(statement ID)
        S->>W: GET /api/2.0/sql/statements/{statement_id}
    end
    W-->>M: 컬럼 정보 (manifest) + 데이터 (result)
```

- SDK는 Databricks REST API를 감싼 Java 라이브러리
- 응답 JSON은 SDK가 Java 객체 (`User`, `EndpointInfo`, `StatementResponse`)로 변환
- SQL 결과 값은 모두 문자열로 전달됨

## 준비

- Java 17 이상
- Maven
- Databricks CLI 프로필 (`databricks auth login -p <프로필>`)

## 실행

```powershell
cd databricks-java
mvn -q compile exec:java
```

## 참고

- 프로필 이름ㆍ웨어하우스 ID는 `databricks-java/src/main/java/com/example/Main.java` 에서 변경
- SLF4J 경고는 무시해도 됨
- SQL 웨어하우스는 켜져 있는 동안 비용 발생

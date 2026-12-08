# Databricks Java SDK 실습

Databricks Java SDK로 실행 테스트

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

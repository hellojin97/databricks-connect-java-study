package com.example;

import java.util.Collection;

import com.databricks.sdk.WorkspaceClient;
import com.databricks.sdk.core.DatabricksConfig;
import com.databricks.sdk.service.iam.MeRequest;
import com.databricks.sdk.service.iam.User;
import com.databricks.sdk.service.sql.ColumnInfo;
import com.databricks.sdk.service.sql.EndpointInfo;
import com.databricks.sdk.service.sql.ExecuteStatementRequest;
import com.databricks.sdk.service.sql.ListWarehousesRequest;
import com.databricks.sdk.service.sql.StatementResponse;
import com.databricks.sdk.service.sql.StatementState;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // 1. 프로필로 접속 설정 만들기
        DatabricksConfig config = new DatabricksConfig().setProfile("in4u-use-hjkim");

        // 2. 설정으로 작업 공간 창구 만들기
        WorkspaceClient w = new WorkspaceClient(config);

        // 3. "나는 누구인가" 요청 보내기
        User me = w.currentUser().me(new MeRequest());

        System.out.println("접속한 곳: " + w.config().getHost());
        System.out.println("나: " + me.getUserName());

        // 4. SQL 웨어하우스 목록 가져오기
        System.out.println("SQL 웨어하우스 ---------\n");
        for (EndpointInfo wh : w.warehouses().list(new ListWarehousesRequest())) {
            System.out.println(wh.getName() + " | " + wh.getId() + " | " + wh.getState());
        }

                // 5. SQL 실행 (함수 호출)
        String warehouseId = "b64b650d5e848769"; // Serverless Starter Warehouse
        runSql(w, warehouseId, "SELECT current_user() AS me, current_date() AS today");
        runSql(w, warehouseId, "SELECT * FROM samples.nyctaxi.trips LIMIT 5");
        runSql(w, warehouseId,
                "SELECT pickup_zip, COUNT(*) AS trips FROM samples.nyctaxi.trips "
                + "GROUP BY pickup_zip ORDER BY trips DESC LIMIT 5");
    }

    static void runSql(WorkspaceClient w, String warehouseId, String sql) throws InterruptedException {
        
        StatementResponse resp = w.statementExecution().executeStatement(
            new ExecuteStatementRequest()
                .setWarehouseId(warehouseId)
                .setStatement(sql)
                .setWaitTimeout("30s")
        );

        while (resp.getStatus().getState() == StatementState.PENDING 
            || resp.getStatus().getState() == StatementState.RUNNING) {
            Thread.sleep(2000);
            resp = w.statementExecution().getStatement(resp.getStatementId());
        }

        if (resp.getStatus().getState() != StatementState.SUCCEEDED) {
            System.out.println("실패: " + resp.getStatus().getState() + " " + resp.getStatus().getError());
        }

        for (ColumnInfo col: resp.getManifest().getSchema().getColumns()) {
            System.out.print(col.getName() + " | ");
        }
        System.out.println();

        System.out.println("---- 결과 ----");
        for (Collection<String> row: resp.getResult().getDataArray()) {
            System.out.println(row);
        }
    }
}
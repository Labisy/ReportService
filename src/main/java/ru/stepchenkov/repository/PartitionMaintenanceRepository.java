package ru.stepchenkov.repository;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;

@Repository
@RequiredArgsConstructor
public class PartitionMaintenanceRepository {

    private final DSLContext dsl;

    public void createMonthlyPartition(String tableName, LocalDate monthStart) {
        dsl.execute("SELECT create_monthly_partition({0}, {1})", tableName, monthStart);
    }

    public void detachAndDropPartition(String tableName, YearMonth month) {
        String partitionName = tableName + "_" + month.toString().replace("-", "_");
        dsl.execute("ALTER TABLE {0} DETACH PARTITION {1}",
                org.jooq.impl.DSL.name(tableName), org.jooq.impl.DSL.name(partitionName));
        dsl.execute("DROP TABLE IF EXISTS {0}", org.jooq.impl.DSL.name(partitionName));
    }

    public boolean partitionExists(String partitionName) {
        Integer count = dsl.fetchOne(
                "SELECT COUNT(*) FROM pg_tables WHERE tablename = {0}", partitionName
        ).into(Integer.class);
        return count != null && count > 0;
    }
}
package ru.stepchenkov.shedulers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.stepchenkov.repository.PartitionMaintenanceRepository;

import java.time.LocalDate;
import java.time.YearMonth;

@Slf4j
@Component
@RequiredArgsConstructor
public class PartitionMaintenanceScheduler {

    private static final int RETENTION_MONTHS = 6;
    private static final String[] PARTITIONED_TABLES = {"operations", "operation_history"};

    private final PartitionMaintenanceRepository partitionRepository;

    @Scheduled(cron = "0 0 2 1 * *")
    public void createFuturePartitions() {
        LocalDate futureMonth = LocalDate.now().plusMonths(2).withDayOfMonth(1);
        for (String table : PARTITIONED_TABLES) {
            log.info("Create partition {} to {}", table, futureMonth);
            partitionRepository.createMonthlyPartition(table, futureMonth);
        }
    }

    @Scheduled(cron = "0 0 3 2 * *")
    public void dropOldPartitions() {
        YearMonth cutoffMonth = YearMonth.now().minusMonths(RETENTION_MONTHS);

        for (String table : PARTITIONED_TABLES) {
            String partitionName = table + "_" + cutoffMonth.toString().replace("-", "_");

            if (partitionRepository.partitionExists(partitionName)) {
                log.warn("Delete partition {} (older {} month)", partitionName, RETENTION_MONTHS);
                try {
                    partitionRepository.detachAndDropPartition(table, cutoffMonth);
                    log.info("Partition {} success deleted", partitionName);
                } catch (Exception ex) {
                    log.error("Partition doesn't deleted {}: {}", partitionName, ex.getMessage(), ex);
                }
            } else {
                log.debug("Not found partition {}, skip", partitionName);
            }
        }
    }
}

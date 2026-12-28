package io.dataease.commons.query;

import io.dataease.exception.DataEaseException;
import io.dataease.i18n.Translator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Component
public class QueryGuard {

    @Value("${dataease.query.max-rows:50000}")
    private long maxRows;

    @Value("${dataease.query.max-data-bytes:33554432}")
    private long maxDataBytes;

    @Value("${dataease.query.max-concurrent:2}")
    private int maxConcurrent;

    @Value("${dataease.query.pull-page-size:500}")
    private long pullPageSize;

    @Value("${dataease.query.acquire-timeout-ms:10000}")
    private long acquireTimeoutMs;

    private Semaphore semaphore;

    @PostConstruct
    public void init() {
        semaphore = new Semaphore(Math.max(1, maxConcurrent), true);
    }

    public Permit acquire() {
        if (semaphore == null) {
            init();
        }
        boolean acquired = false;
        try {
            acquired = semaphore.tryAcquire(Math.max(0L, acquireTimeoutMs), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (!acquired) {
            DataEaseException.throwException(Translator.get("i18n_query_concurrency_limit"));
        }
        return new Permit();
    }

    public long getMaxRows() {
        return maxRows;
    }

    public long getMaxDataBytes() {
        return maxDataBytes;
    }

    public long getPullRowLimit() {
        return maxRows > 0 ? maxRows + 1 : 0;
    }

    public long getPullPageSize() {
        return pullPageSize > 0 ? pullPageSize : 500;
    }

    public long estimateRowBytes(String[] row) {
        long bytes = 16L + 4L * (row == null ? 0 : row.length);
        if (row != null) {
            for (String cell : row) {
                if (cell != null) {
                    bytes += 40L + 2L * cell.length();
                }
            }
        }
        return bytes;
    }

    public String rowLimitMessage() {
        return Translator.get("i18n_query_row_limit_exceeded", maxRows);
    }

    public String dataLimitMessage() {
        return Translator.get("i18n_query_data_limit_exceeded", formatMb(maxDataBytes));
    }

    public void validateRows(List<String[]> rows) {
        if (rows == null) {
            return;
        }
        long total = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (maxRows > 0 && i + 1 > maxRows) {
                DataEaseException.throwException(rowLimitMessage());
            }
            total += estimateRowBytes(rows.get(i));
            if (maxDataBytes > 0 && total > maxDataBytes) {
                DataEaseException.throwException(dataLimitMessage());
            }
        }
    }

    private String formatMb(long bytes) {
        if (bytes % 1048576L == 0) {
            return String.valueOf(bytes / 1048576L);
        }
        return String.format(Locale.ROOT, "%.1f", bytes / 1048576.0);
    }

    public final class Permit implements AutoCloseable {
        private boolean released;

        @Override
        public void close() {
            if (!released) {
                released = true;
                semaphore.release();
            }
        }
    }
}

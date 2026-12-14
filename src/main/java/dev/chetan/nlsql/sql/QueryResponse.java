package dev.chetan.nlsql.sql;

import java.util.List;
import java.util.Map;

public record QueryResponse(
        String question,
        boolean answerable,
        String sql,
        String explanation,
        List<String> columns,
        List<Map<String, Object>> rows,
        boolean truncated,
        long inputTokens,
        long outputTokens,
        long latencyMs) {
}

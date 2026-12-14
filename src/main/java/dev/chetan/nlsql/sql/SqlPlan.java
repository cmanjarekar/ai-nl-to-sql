package dev.chetan.nlsql.sql;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** The JSON shape Claude must return. */
public record SqlPlan(
        @JsonPropertyDescription("False if the question cannot be answered from this schema, or is not a read-only question")
        boolean answerable,
        @JsonPropertyDescription("A single H2-compatible SELECT query. Empty string if not answerable")
        String sql,
        @JsonPropertyDescription("One or two plain-English sentences explaining what the query does, "
                + "or why the question can't be answered and what to ask instead")
        String explanation) {
}

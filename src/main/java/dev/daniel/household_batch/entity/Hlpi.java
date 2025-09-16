package dev.daniel.household_batch.entity;

public record Hlpi(
        String name,
        String seriesRef,
        String quarter,
        String type,
        String nzhec, //decimal
        String nzhecName,
        String nzhecShort,
        String level,
        String index, //double
        String changeQ, //decimal or NA
        String changeA //decimal or NA
) {}


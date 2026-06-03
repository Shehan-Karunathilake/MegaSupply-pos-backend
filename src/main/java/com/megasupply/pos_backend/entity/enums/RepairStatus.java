package com.megasupply.pos_backend.entity.enums;

/**
 * Enum defining the current status of a repair job.
 */
public enum RepairStatus {
    RECEIVED,    // ෆෝන් එක කඩේට භාර ගත්තා
    IN_PROGRESS, // කාර්මිකයා ෆෝන් එක හදමින් ඉන්නේ
    COMPLETED,   // හදලා ඉවරයි, කස්ටමර්ට අරන් යන්න පුළුවන්
    DELIVERED    // කස්ටමර් ඇවිත් අරගෙන ගියා
}
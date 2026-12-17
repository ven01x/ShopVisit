package com.example.shopvisit.data.model

enum class VisitOutcome(val displayName: String) {
    SALE("Sale Completed"),
    FOLLOW_UP("Follow Up Needed"),
    NO_SALE("No Sale"),
    CLOSED("Shop Closed");

    companion object {
        fun fromString(name: String): VisitOutcome {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: NO_SALE
        }
    }
}

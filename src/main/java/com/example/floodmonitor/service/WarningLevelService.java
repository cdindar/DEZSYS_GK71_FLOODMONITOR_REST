package com.example.floodmonitor.service;

import com.example.floodmonitor.model.Measurement;
import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.WarningLevel;
import org.springframework.stereotype.Service;

/**
 * Berechnet die Warnstufe serverseitig (der Client kann sie nie vorgeben).
 *
 * Regeln:
 *   keine Messung oder ungueltiger Wert  -> UNKNOWN
 *   Wasserstand >= criticalWaterLevel    -> CRITICAL
 *   Wasserstand >= warningWaterLevel     -> WARNING
 *   sonst                                -> NORMAL
 */
@Service
public class WarningLevelService {

    public WarningLevel calculate(Station station, Measurement measurement) {
        if (measurement == null) {
            return WarningLevel.UNKNOWN;
        }
        double level = measurement.getWaterLevel();
        if (Double.isNaN(level) || level < 0) {
            return WarningLevel.UNKNOWN;
        }
        if (level >= station.getCriticalWaterLevel()) {
            return WarningLevel.CRITICAL;
        }
        if (level >= station.getWarningWaterLevel()) {
            return WarningLevel.WARNING;
        }
        return WarningLevel.NORMAL;
    }
}

package com.example.floodmonitor;

import com.example.floodmonitor.model.Location;
import com.example.floodmonitor.model.Measurement;
import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.StationStatus;
import com.example.floodmonitor.model.WarningLevel;
import com.example.floodmonitor.service.WarningLevelService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Prueft die Warnstufen-Regeln (Warnwert 400 cm, kritisch 550 cm). */
class WarningLevelServiceTest {

    private final WarningLevelService service = new WarningLevelService();
    private final Station station = new Station("ST-T", "Test", "Donau", new Location(0, 0),
            250, 400, 550, true, StationStatus.ONLINE);

    private Measurement withLevel(double waterLevel) {
        Measurement m = new Measurement();
        m.setWaterLevel(waterLevel);
        return m;
    }

    @Test
    void normal() {
        assertEquals(WarningLevel.NORMAL, service.calculate(station, withLevel(399.9)));
    }

    @Test
    void warning() {
        assertEquals(WarningLevel.WARNING, service.calculate(station, withLevel(400)));
        assertEquals(WarningLevel.WARNING, service.calculate(station, withLevel(549.9)));
    }

    @Test
    void critical() {
        assertEquals(WarningLevel.CRITICAL, service.calculate(station, withLevel(550)));
    }

    @Test
    void unknownWithoutMeasurement() {
        assertEquals(WarningLevel.UNKNOWN, service.calculate(station, null));
    }
}

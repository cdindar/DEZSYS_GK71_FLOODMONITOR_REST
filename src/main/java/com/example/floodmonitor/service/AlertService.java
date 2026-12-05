package com.example.floodmonitor.service;

import com.example.floodmonitor.model.Alert;
import com.example.floodmonitor.model.Measurement;
import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.WarningLevel;
import com.example.floodmonitor.repository.StationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Aktuelle Warnungen = Stationen, deren letzte Messung WARNING oder CRITICAL ist. */
@Service
public class AlertService {

    private final StationRepository repository;

    public AlertService(StationRepository repository) {
        this.repository = repository;
    }

    public List<Alert> getAlerts(WarningLevel warningLevel, String river) {
        List<Alert> alerts = new ArrayList<>();
        for (Station s : repository.findAll()) {
            if (river != null && !s.getRiver().equalsIgnoreCase(river)) continue;
            Measurement latest = repository.findLatestMeasurement(s.getId()).orElse(null);
            if (latest == null) continue;
            WarningLevel level = latest.getWarningLevel();
            if (level != WarningLevel.WARNING && level != WarningLevel.CRITICAL) continue;
            if (warningLevel != null && level != warningLevel) continue;
            alerts.add(new Alert(s, latest));
        }
        return alerts;
    }
}

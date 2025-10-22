package be.kdg.programming3.int3t15.presentation;


import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.service.SensorDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Controller("/SensorData")
@RequestMapping
public class SensorDataController {
    SensorDataService sensorDataService;

    public SensorDataController(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @GetMapping("/SensorData")
    public String showSensorData(Model model) {

        List<SensorData> sensorData = sensorDataService.findAllSensorData();
        log.info("Found sensor data {}", sensorData.size());

        model.addAttribute("sensor", sensorData);
        return "SensorData";
    }

}

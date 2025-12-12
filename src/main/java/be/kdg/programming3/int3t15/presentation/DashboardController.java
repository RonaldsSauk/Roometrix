package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.DeviceService;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for all dashboard pages
 * Handles real-time monitoring, analytics, and data visualization pages
 * Requires authentication - user object should be in session
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class DashboardController {

    private final SensorDataService sensorDataService;
    private final DeviceService deviceService;

    public DashboardController(SensorDataService sensorDataService, DeviceService deviceService) {
        this.sensorDataService = sensorDataService;
        this.deviceService = deviceService;
    }

    /**
     * Get device IDs for the current user
     */
    private List<Long> getUserDeviceIds(User user) {
        if (user == null) {
            return List.of();
        }
        // For admin, show all devices; for regular users, show only their devices
        if (user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN")) {
            return sensorDataService.getAllDeviceIds();
        }

        // Get devices through subscription - user sees only their own devices
        return deviceService.getDeviceIdsByUserId(user.getId());
    }

    /**
     * Real-Time Devices Panel Dashboard
     * Shows current sensor readings, charts, and active alerts
     */
    @GetMapping("/realtime-panel")
    public String showRealtimePanel(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        // Get sensor data only for user's devices
        List<Long> userDeviceIds = getUserDeviceIds(user);
        SensorData latest = userDeviceIds.isEmpty()
            ? null
            : sensorDataService.getLatestSensorDataForDevices(userDeviceIds);

        DecimalFormat df = new DecimalFormat("#0.0");

        // Add mock sensor data - replace with actual service calls
        if (latest != null) {
            model.addAttribute("temperature", safeFormat(latest.getTemperatureLast(), df));
            model.addAttribute("humidity", safeFormat(latest.getHumidityLast(), df));
            model.addAttribute("co2", safeFormat(latest.getCo2Last(), df));
            model.addAttribute("noise", safeFormat(latest.getNoiseLast(), df));
            model.addAttribute("tvoc", safeFormat(latest.getTvocLast(), df));
        } else {

            model.addAttribute("temperature", "--");
            model.addAttribute("humidity", "--");
            model.addAttribute("co2", "--");
            model.addAttribute("noise", "--");
            model.addAttribute("tvoc", "--");
        }
        log.info("Showing real-time panel dashboard");
        return "dashboard/realtime-panel";
    }

    /**
     * REST endpoint for fetching latest sensor data
     * Used by AJAX calls to update the dashboard in real-time
     */
    @GetMapping("/api/latest-sensor-data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getLatestSensorData(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        List<Long> userDeviceIds = getUserDeviceIds(user);
        
        SensorData latest = userDeviceIds.isEmpty() 
            ? null 
            : sensorDataService.getLatestSensorDataForDevices(userDeviceIds);
        
        Map<String, Object> response = new HashMap<>();

        if (latest != null) {
            DecimalFormat df = new DecimalFormat("#0.0");

            response.put("temperature", safeFormat(latest.getTemperatureLast(), df));
            response.put("humidity", safeFormat(latest.getHumidityLast(), df));
            response.put("co2", safeFormat(latest.getCo2Last(), df));
            response.put("noise", safeFormat(latest.getNoiseLast(), df));
            response.put("tvoc", safeFormat(latest.getTvocLast(), df));

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            response.put("timestamp", latest.getTimestamp().format(formatter));
            response.put("success", true);
        } else {
            response.put("success", false);
            response.put("message", "No sensor data available for your devices");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Threshold Exceedance Events Page
     * Shows history of threshold violations and event tracking
     */
    @GetMapping("/threshold-events")
    public String showThresholdEvents(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing threshold events page");
        return "dashboard/threshold-events";
    }

    /**
     * Active Alerts Page
     * Shows current critical, warning, and info alerts
     */
    @GetMapping("/active-alerts")
    public String showActiveAlerts(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing active alerts page");
        return "dashboard/active-alerts";
    }

    /**
     * Occupancy Heatmap Page
     * Shows occupancy visualization by day/hour
     */
    @GetMapping("/occupancy-heatmap")
    public String showOccupancyHeatmap(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing occupancy heatmap page");
        return "dashboard/occupancy-heatmap";
    }

    /**
     * Occupancy Summary Page
     * Shows detailed occupancy statistics and trends
     */
    @GetMapping("/occupancy-summary")
    public String showOccupancySummary(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing occupancy summary page");
        return "dashboard/occupancy-summary";
    }

    /**
     * Time-Series Trends Page
     * Shows trend charts for all sensor metrics over time
     */
    @GetMapping("/time-trends")
    public String showTimeTrends(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing time-series trends page");
        return "dashboard/time-trends";
    }

    /**
     * Combined Metrics Overview Page
     * Shows all metrics in a unified dashboard view
     */
    @GetMapping("/combined-metrics")
    public String showCombinedMetrics(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing combined metrics page");
        return "dashboard/combined-metrics";
    }

    /**
     * Distribution Analysis Page
     * Shows statistical distribution histograms for all metrics
     */
    @GetMapping("/distribution")
    public String showDistribution(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing distribution analysis page");
        return "dashboard/distribution";
    }

    /**
     * Correlation Analysis Page
     * Shows correlation matrix and scatter plots between metrics
     */
    @GetMapping("/correlation")
    public String showCorrelation(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing correlation analysis page");
        return "dashboard/correlation";
    }

    /**
     * Predictive Analytics Page
     * Shows AI-powered predictions for comfort and safety indices
     */
    @GetMapping("/predictive-analytics")
    public String showPredictiveAnalytics(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing predictive analytics page");
        return "dashboard/predictive-analytics";
    }

    /**
     * 24-Hour Forecast Page
     * Shows predictions for next 24 hours for all metrics
     */
    @GetMapping("/forecast")
    public String showForecast(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing 24-hour forecast page");
        return "dashboard/forecast";
    }

    /**
     * Data-Driven Recommendations Page
     * Shows AI-generated recommendations for optimization
     */
    @GetMapping("/recommendations")
    public String showRecommendations(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing recommendations page");
        return "dashboard/recommendations";
    }

    /**
     * Test Page - Simple page to verify routing works
     */
    @GetMapping("/test")
    public String showTest(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing test page - redirecting to realtime panel");
        return "redirect:/pages/realtime-panel";
    }

    private String safeFormat(Double value, DecimalFormat df) {
        if (value == null) return "--";
        log.info("There has been a formatting issue " +
                "Formatting value: {}", value);
        try {
            return df.format(value);
        } catch (Exception e) {
            return "--";
        }
    }

}


package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.SensorDataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.text.DecimalFormat;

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

    public DashboardController(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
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

        SensorData latest = sensorDataService.getLatestSensorData();

        DecimalFormat df = new DecimalFormat("#0.0");

        // Add mock sensor data - replace with actual service calls
        if (latest != null) {
            model.addAttribute("temperature", df.format(latest.getTemperatureLast()));
            model.addAttribute("humidity", df.format(latest.getHumidityLast()));
            model.addAttribute("co2", df.format(latest.getCo2Last()));
            model.addAttribute("noise", df.format(latest.getNoiseLast()));
        } else {

            model.addAttribute("temperature", "--");
            model.addAttribute("humidity", "--");
            model.addAttribute("co2", "--");
            model.addAttribute("noise", "--");
        }
        log.info("Showing real-time panel dashboard");
        return "dashboard/realtime-panel";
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
}


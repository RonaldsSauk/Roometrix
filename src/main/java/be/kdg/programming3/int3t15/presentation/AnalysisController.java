package be.kdg.programming3.int3t15.presentation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping
public class AnalysisController {

    @GetMapping("/Analysis")
    public String showAnalysisPage() {
        return "Analysis";
    }
}

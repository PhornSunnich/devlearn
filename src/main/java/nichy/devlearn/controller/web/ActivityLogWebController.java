package nichy.devlearn.controller;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.service.ActivityLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/activity-logs")
@RequiredArgsConstructor
public class ActivityLogWebController {

    private final ActivityLogService activityLogService;

    @GetMapping
    public String viewActivityLogs(Model model) {
        model.addAttribute("logs", activityLogService.getRecentLogs());
        return "activity-logs";
    }
}
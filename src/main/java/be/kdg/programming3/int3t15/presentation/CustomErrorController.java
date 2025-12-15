package be.kdg.programming3.int3t15.presentation;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
@Controller
@Slf4j
public class CustomErrorController implements ErrorController {
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        int statusCode = status != null ? Integer.parseInt(status.toString()) : 500;
        log.warn("Error occurred - Status: {}, Path: {}, Message: {}", statusCode, path, message);
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorPath", path != null ? path : "/");
        String errorTitle, errorMessage, errorIcon, suggestionMessage;
        switch (statusCode) {
            case 400 -> { errorTitle = "Bad Request"; errorMessage = "The request could not be understood."; errorIcon = "exclamation-circle"; suggestionMessage = "Please check your input."; }
            case 401 -> { errorTitle = "Unauthorized"; errorMessage = "You need to log in."; errorIcon = "lock"; suggestionMessage = "Please log in to continue."; }
            case 403 -> { errorTitle = "Access Denied"; errorMessage = "You don't have permission."; errorIcon = "ban"; suggestionMessage = "Contact administrator."; }
            case 404 -> { errorTitle = "Page Not Found"; errorMessage = "The page doesn't exist."; errorIcon = "search"; suggestionMessage = "Check the URL."; }
            case 500 -> { errorTitle = "Internal Server Error"; errorMessage = "Something went wrong."; errorIcon = "server"; suggestionMessage = "Try again later."; }
            default -> { errorTitle = "Error"; errorMessage = message != null ? message.toString() : "An unexpected error occurred."; errorIcon = "exclamation-triangle"; suggestionMessage = "Please try again."; }
        }
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("errorIcon", errorIcon);
        model.addAttribute("suggestionMessage", suggestionMessage);
        model.addAttribute("pageTitle", errorTitle + " - Roometrix");
        model.addAttribute("showLoginButton", statusCode == 401 || statusCode == 403);
        return "error";
    }
}

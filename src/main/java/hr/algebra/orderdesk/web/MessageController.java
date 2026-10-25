package hr.algebra.orderdesk.web;

import hr.algebra.orderdesk.model.CustomerMessage;
import hr.algebra.orderdesk.model.MessageCategory;
import hr.algebra.orderdesk.service.AiUnavailableException;
import hr.algebra.orderdesk.service.MessageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // The inbox: all messages on the left, the selected one (or the newest) on the right
    @GetMapping("/messages")
    public String inbox(@RequestParam(required = false) Long selected, Model model) {
        List<CustomerMessage> messages = messageService.findAll();
        model.addAttribute("messages", messages);
        if (selected != null) {
            model.addAttribute("selected", messageService.findById(selected));
        } else if (!messages.isEmpty()) {
            model.addAttribute("selected", messages.getFirst());
        }
        model.addAttribute("categories", MessageCategory.values());
        return "messages/inbox";
    }

    @PostMapping("/messages/{id}/suggest")
    public String suggest(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            messageService.suggest(id);
        } catch (AiUnavailableException e) {
            redirect.addFlashAttribute("error", "message.aiUnavailable");
        }
        return "redirect:/messages?selected=" + id;
    }

    @PostMapping("/messages/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam MessageCategory category, @RequestParam String reply,
                          RedirectAttributes redirect) {
        if (reply.isBlank()) {
            redirect.addFlashAttribute("error", "message.replyRequired");
        } else {
            messageService.approve(id, category, reply);
            redirect.addFlashAttribute("success", "message.approved");
        }
        return "redirect:/messages?selected=" + id;
    }

    @PostMapping("/messages/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirect) {
        messageService.reject(id);
        redirect.addFlashAttribute("success", "message.rejected");
        return "redirect:/messages?selected=" + id;
    }

    // A customer sends a message from their order page
    @PostMapping("/orders/{orderId}/messages")
    public String send(@PathVariable Long orderId, @RequestParam String text, Principal principal,
                       RedirectAttributes redirect) {
        if (text.isBlank()) {
            redirect.addFlashAttribute("error", "message.textRequired");
        } else {
            messageService.send(orderId, text, principal.getName());
            redirect.addFlashAttribute("success", "message.sent");
        }
        return "redirect:/orders/" + orderId;
    }
}

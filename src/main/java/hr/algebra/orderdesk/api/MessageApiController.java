package hr.algebra.orderdesk.api;

import hr.algebra.orderdesk.service.MessageService;
import hr.algebra.orderdesk.service.Suggestion;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// The AI feature through the API: same as the "Ask AI" button in the inbox
@RestController
@RequestMapping("/api/messages")
public class MessageApiController {

    private final MessageService messageService;

    public MessageApiController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/{id}/suggestion")
    public Suggestion suggest(@PathVariable Long id) {
        return messageService.suggest(id);
    }
}

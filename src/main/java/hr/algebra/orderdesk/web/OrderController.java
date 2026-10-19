package hr.algebra.orderdesk.web;

import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.model.OrderLine;
import hr.algebra.orderdesk.service.LineRequest;
import hr.algebra.orderdesk.service.NotEnoughStockException;
import hr.algebra.orderdesk.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String list(@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        model.addAttribute("page", orderService.findAll(pageable));
        return "orders/list";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "orders/detail";
    }

    @GetMapping("/orders/new")
    public String newForm(Model model) {
        OrderForm form = new OrderForm();
        // A new id for every form; the database accepts only one order per id
        form.setRequestId(UUID.randomUUID());
        form.addEmptyRows();
        return showForm(form, null, model);
    }

    @PostMapping("/orders")
    public String create(@Valid @ModelAttribute("form") OrderForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        List<LineRequest> lines = readLines(form, result);
        if (result.hasErrors()) {
            return showForm(form, null, model);
        }
        try {
            Order order = orderService.create(form.getRequestId(), form.getCustomerId(), form.getShippingAddress(),
                    lines, principal.getName());
            redirect.addFlashAttribute("success", "order.created");
            return "redirect:/orders/" + order.getId();
        } catch (NotEnoughStockException e) {
            rejectStock(form, result, e);
            return showForm(form, null, model);
        }
    }

    @GetMapping("/orders/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id);
        if (!order.isEditable()) {
            return "redirect:/orders/" + id;
        }
        OrderForm form = new OrderForm();
        form.setCustomerId(order.getCustomer().getId());
        form.setShippingAddress(order.getShippingAddress());
        for (OrderLine line : order.getLines()) {
            OrderForm.LineForm lineForm = new OrderForm.LineForm();
            lineForm.setProductId(line.getProduct().getId());
            lineForm.setQuantity(line.getQuantity());
            form.getLines().add(lineForm);
        }
        form.addEmptyRows();
        return showForm(form, id, model);
    }

    @PostMapping("/orders/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") OrderForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        List<LineRequest> lines = readLines(form, result);
        if (result.hasErrors()) {
            return showForm(form, id, model);
        }
        try {
            orderService.update(id, form.getCustomerId(), form.getShippingAddress(), lines);
        } catch (NotEnoughStockException e) {
            rejectStock(form, result, e);
            return showForm(form, id, model);
        }
        redirect.addFlashAttribute("success", "order.updated");
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        orderService.delete(id);
        redirect.addFlashAttribute("success", "order.deleted");
        return "redirect:/orders";
    }

    private String showForm(OrderForm form, Long orderId, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("orderId", orderId);
        model.addAttribute("customers", orderService.findCustomers());
        model.addAttribute("products", orderService.findProducts());
        return "orders/form";
    }

    // Turns the filled rows into LineRequests; empty rows (no product) are skipped
    private List<LineRequest> readLines(OrderForm form, BindingResult result) {
        List<LineRequest> lines = new ArrayList<>();
        for (int i = 0; i < form.getLines().size(); i++) {
            OrderForm.LineForm line = form.getLines().get(i);
            if (line.getProductId() == null) {
                continue;
            }
            if (line.getQuantity() == null) {
                result.rejectValue("lines[" + i + "].quantity", "order.quantity.required");
            } else {
                lines.add(new LineRequest(line.getProductId(), line.getQuantity()));
            }
        }
        if (lines.isEmpty() && !result.hasErrors()) {
            result.reject("order.lines.required");
        }
        return lines;
    }

    // Shows "Only N in stock" under the quantity of the product that ran out
    private void rejectStock(OrderForm form, BindingResult result, NotEnoughStockException e) {
        for (int i = 0; i < form.getLines().size(); i++) {
            if (e.getProductId().equals(form.getLines().get(i).getProductId())) {
                result.rejectValue("lines[" + i + "].quantity", "order.stock.notEnough",
                        new Object[]{e.getAvailable()}, null);
                return;
            }
        }
    }
}

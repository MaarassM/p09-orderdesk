package hr.algebra.orderdesk.web;

import hr.algebra.orderdesk.model.StockItem;
import hr.algebra.orderdesk.service.DuplicateSkuException;
import hr.algebra.orderdesk.service.ProductService;
import hr.algebra.orderdesk.service.StockBelowReservedException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public String list(Model model) {
        model.addAttribute("stockItems", productService.findAll());
        return "products/list";
    }

    @GetMapping("/products/new")
    public String newForm(Model model) {
        return showForm(new ProductForm(), null, model);
    }

    @PostMapping("/products")
    public String create(@Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, null, model);
        }
        try {
            productService.create(form.getSku(), form.getName(), form.getPrice(), form.getOnShelf());
        } catch (DuplicateSkuException e) {
            result.rejectValue("sku", "product.sku.duplicate");
            return showForm(form, null, model);
        }
        redirect.addFlashAttribute("success", "product.saved");
        return "redirect:/products";
    }

    @GetMapping("/products/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        StockItem stock = productService.findByProductId(id);
        ProductForm form = new ProductForm();
        form.setName(stock.getProduct().getName());
        form.setSku(stock.getProduct().getSku());
        form.setPrice(stock.getProduct().getPrice());
        form.setOnShelf(stock.getOnShelf());
        return showForm(form, id, model);
    }

    @PostMapping("/products/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(form, id, model);
        }
        try {
            productService.update(id, form.getSku(), form.getName(), form.getPrice(), form.getOnShelf());
        } catch (DuplicateSkuException e) {
            result.rejectValue("sku", "product.sku.duplicate");
            return showForm(form, id, model);
        } catch (StockBelowReservedException e) {
            result.rejectValue("onShelf", "product.onShelf.belowReserved", new Object[]{e.getReserved()}, null);
            return showForm(form, id, model);
        }
        redirect.addFlashAttribute("success", "product.saved");
        return "redirect:/products";
    }

    private String showForm(ProductForm form, Long productId, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("productId", productId);
        return "products/form";
    }
}

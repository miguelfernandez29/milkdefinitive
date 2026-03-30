package com.example.app.controller.web;

import com.example.app.dto.LookupDTO;
import com.example.app.dto.TransactionDTO;
import com.example.app.service.CustomerService;
import com.example.app.service.ProductService;
import com.example.app.service.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/transactions")
public class TransactionWebController {

    private final TransactionService transactionService;
    private final CustomerService customerService;
    private final ProductService productService;

    public TransactionWebController(TransactionService transactionService,
                                    CustomerService customerService,
                                    ProductService productService) {
        this.transactionService = transactionService;
        this.customerService = customerService;
        this.productService = productService;
    }

    @GetMapping
    public String listTransactions(Model model) {
        List<TransactionDTO> transactions = transactionService.findAll();
        model.addAttribute("transactions", transactions);
        model.addAttribute("mode", "IDLE");
        return "transactions/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        TransactionDTO transaction = new TransactionDTO();
        transaction.setTDate(LocalDate.now());
        model.addAttribute("transaction", transaction);
        model.addAttribute("mode", "ADD");
        addLookupData(model);
        return "transactions/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<TransactionDTO> transactionOpt = transactionService.findById(id);
        if (transactionOpt.isPresent()) {
            model.addAttribute("transaction", transactionOpt.get());
            model.addAttribute("mode", "EDIT");
            addLookupData(model);
            return "transactions/form";
        }
        redirectAttributes.addFlashAttribute("error", "Transaction not found");
        return "redirect:/transactions";
    }

    @GetMapping("/delete/{id}")
    public String showDeleteForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<TransactionDTO> transactionOpt = transactionService.findById(id);
        if (transactionOpt.isPresent()) {
            model.addAttribute("transaction", transactionOpt.get());
            model.addAttribute("mode", "DELETE");
            addLookupData(model);
            return "transactions/form";
        }
        redirectAttributes.addFlashAttribute("error", "Transaction not found");
        return "redirect:/transactions";
    }

    @PostMapping("/save")
    public String saveTransaction(@Valid @ModelAttribute("transaction") TransactionDTO transaction,
                                  BindingResult result,
                                  @RequestParam String mode,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("mode", mode);
            addLookupData(model);
            return "transactions/form";
        }

        try {
            if ("ADD".equals(mode)) {
                transactionService.create(transaction);
                redirectAttributes.addFlashAttribute("success", "Transaction created successfully");
            } else if ("EDIT".equals(mode)) {
                transactionService.update(transaction.getId(), transaction);
                redirectAttributes.addFlashAttribute("success", "Transaction updated successfully");
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("mode", mode);
            addLookupData(model);
            return "transactions/form";
        }

        return "redirect:/transactions";
    }

    @PostMapping("/delete/{id}")
    public String deleteTransaction(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transactionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Transaction deleted successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/transactions";
    }

    private void addLookupData(Model model) {
        List<LookupDTO> customers = customerService.findAllForLookup();
        List<LookupDTO> products = productService.findAllForLookup();
        model.addAttribute("customers", customers);
        model.addAttribute("products", products);
    }
}
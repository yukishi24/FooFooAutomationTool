package com.FooFooAutomationTool.Module.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.FooFooAutomationTool.Module.model.OperationForm;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class OperationController {
    @GetMapping("/")
    public String getHome(Model model) {
        model.addAttribute("operationForm", new OperationForm());
        return "home";
    }

    @PostMapping("/execute")
    public String execute(
            @Valid @ModelAttribute("operationForm") OperationForm form,
            BindingResult result,
            RedirectAttributes attrs) {
        if (form.getDateFrom() != null && form.getDateTo() != null
                && form.getDateFrom().isAfter(form.getDateTo())) {
            result.reject("dateRange", "終了日付は開始日以降を指定してください");
        }
        if (result.hasErrors()) {
            return "home";
        }

        attrs.addFlashAttribute("message", "入力を受け付けました(自動処理は未実装です)");
        return "redirect:/";
    }

    @PostMapping("/exit")
    @ResponseBody
    public void exit() {
        new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.exit(0);
        }).start();
    }
}

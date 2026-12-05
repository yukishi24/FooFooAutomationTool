package com.FooFooAutomationTool.Module.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OperationForm {
    @NotBlank(message = "ユーザー名を入力してください。")
    private String username;

    @NotBlank(message = "パスワードを入力してください。")
    private String password;

    @NotNull(message = "開始日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFrom;

    @NotNull(message = "終了日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateTo;
}

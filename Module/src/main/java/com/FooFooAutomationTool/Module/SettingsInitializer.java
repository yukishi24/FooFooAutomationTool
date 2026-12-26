package com.FooFooAutomationTool.Module;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.FooFooAutomationTool.Module.service.SettingsService;

/**
 * 起動時に、設定ファイル（{@code ~/.foofoo/settings.json}）が無ければ空の設定で作成する。
 */
@Component
public class SettingsInitializer implements ApplicationRunner {

    private final SettingsService settingsService;

    public SettingsInitializer(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @Override
    public void run(ApplicationArguments args) {
        settingsService.initializeIfAbsent();
    }
}

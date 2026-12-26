package com.FooFooAutomationTool.Module.model;

import java.util.List;

import lombok.Getter;

/**
 * 実行全体の結果。日付ごとの成否を持つ。
 *
 * <p>
 * {@code allSuccess} は {@code dateResults} から算出する（個別にセットしない）。
 * </p>
 */
@Getter
public class ProcessResult {

    private final List<DateProcessResult> dateResults;

    public ProcessResult(List<DateProcessResult> dateResults) {
        this.dateResults = List.copyOf(dateResults);
    }

    /** すべての日付が成功していれば {@code true}。 */
    public boolean isAllSuccess() {
        return dateResults.stream().allMatch(DateProcessResult::isSuccess);
    }
}

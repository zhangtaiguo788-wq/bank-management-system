package com.bank.controller;

import com.bank.common.Result;
import com.bank.entity.CreditAssessment;
import com.bank.service.CreditAssessmentService;
import com.bank.vo.CreditAssessmentRequest;
import com.bank.vo.CreditAssessmentSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/credit-assessments")
public class CreditAssessmentController {

    private final CreditAssessmentService creditAssessmentService;

    @PostMapping("/generate")
    public Result<CreditAssessment> generate(@RequestBody CreditAssessmentRequest request) {
        try {
            return Result.success(creditAssessmentService.generateAssessment(request));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/latest")
    public Result<CreditAssessmentSummaryVO> latest(@RequestParam Long accountId) {
        try {
            return Result.success(creditAssessmentService.getLatestSummary(accountId));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}

package com.bank.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bank.entity.CreditAssessment;
import com.bank.vo.CreditAssessmentRequest;
import com.bank.vo.CreditAssessmentSummaryVO;

import java.math.BigDecimal;

public interface CreditAssessmentService extends IService<CreditAssessment> {

    CreditAssessment generateAssessment(CreditAssessmentRequest request);

    CreditAssessment getLatestAssessment(Long accountId);

    CreditAssessmentSummaryVO getLatestSummary(Long accountId);

    BigDecimal getMaxLoanAmount(String creditLevel);

    BigDecimal calculateDebtRatio(BigDecimal existingDebt, BigDecimal monthlyIncome);
}

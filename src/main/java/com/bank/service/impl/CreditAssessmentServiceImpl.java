package com.bank.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bank.config.CreditScoreProperties;
import com.bank.entity.CreditAssessment;
import com.bank.mapper.CreditAssessmentMapper;
import com.bank.mapper.LoanMapper;
import com.bank.service.CreditAssessmentService;
import com.bank.vo.CreditAssessmentRequest;
import com.bank.vo.CreditAssessmentSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CreditAssessmentServiceImpl extends ServiceImpl<CreditAssessmentMapper, CreditAssessment>
        implements CreditAssessmentService {

    private static final BigDecimal MAX_LEVEL_A = new BigDecimal("500000");
    private static final BigDecimal MAX_LEVEL_B = new BigDecimal("200000");
    private static final BigDecimal MAX_LEVEL_C = new BigDecimal("50000");
    private static final BigDecimal MAX_LEVEL_D = BigDecimal.ZERO;

    private final CreditScoreProperties properties;
    private final LoanMapper loanMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreditAssessment generateAssessment(CreditAssessmentRequest request) {
        validateRequest(request);
        BigDecimal existingDebt = loanMapper.sumActiveLoanAmount(request.getAccountId());
        if (existingDebt == null) {
            existingDebt = BigDecimal.ZERO;
        }

        Integer historicalLoanCount = request.getHistoricalLoanCount();
        if (historicalLoanCount == null) {
            historicalLoanCount = loanMapper.countHistoricalLoans(request.getAccountId());
        }

        BigDecimal debtRatio = calculateDebtRatio(existingDebt, request.getMonthlyIncome());
        int creditScore = calculateCreditScore(request, historicalLoanCount, debtRatio);

        CreditAssessment assessment = new CreditAssessment();
        assessment.setAccountId(request.getAccountId());
        assessment.setCreditScore(creditScore);
        assessment.setMonthlyIncome(request.getMonthlyIncome());
        assessment.setExistingDebt(existingDebt);
        assessment.setOverdueCount(defaultInt(request.getOverdueCount()));
        assessment.setAge(request.getAge());
        assessment.setWorkYears(defaultInt(request.getWorkYears()));
        assessment.setHistoricalLoanCount(historicalLoanCount);
        assessment.setCreditLevel(resolveCreditLevel(creditScore));
        assessment.setAssessmentTime(LocalDateTime.now());
        save(assessment);
        return assessment;
    }

    @Override
    public CreditAssessment getLatestAssessment(Long accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("账户ID不能为空");
        }
        return baseMapper.selectLatestByAccountId(accountId);
    }

    @Override
    public CreditAssessmentSummaryVO getLatestSummary(Long accountId) {
        CreditAssessment assessment = getLatestAssessment(accountId);
        CreditAssessmentSummaryVO summary = new CreditAssessmentSummaryVO();
        summary.setAssessment(assessment);
        if (assessment != null) {
            summary.setMaxLoanAmount(getMaxLoanAmount(assessment.getCreditLevel()));
            summary.setDebtRatio(calculateDebtRatio(assessment.getExistingDebt(), assessment.getMonthlyIncome()));
        } else {
            summary.setMaxLoanAmount(BigDecimal.ZERO);
            summary.setDebtRatio(BigDecimal.ZERO);
        }
        return summary;
    }

    @Override
    public BigDecimal getMaxLoanAmount(String creditLevel) {
        if ("A".equalsIgnoreCase(creditLevel)) {
            return MAX_LEVEL_A;
        }
        if ("B".equalsIgnoreCase(creditLevel)) {
            return MAX_LEVEL_B;
        }
        if ("C".equalsIgnoreCase(creditLevel)) {
            return MAX_LEVEL_C;
        }
        return MAX_LEVEL_D;
    }

    @Override
    public BigDecimal calculateDebtRatio(BigDecimal existingDebt, BigDecimal monthlyIncome) {
        if (monthlyIncome == null || monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }
        BigDecimal debt = existingDebt == null ? BigDecimal.ZERO : existingDebt;
        return debt.divide(monthlyIncome, 4, RoundingMode.HALF_UP);
    }

    private int calculateCreditScore(CreditAssessmentRequest request,
                                     Integer historicalLoanCount,
                                     BigDecimal debtRatio) {
        BigDecimal score = BigDecimal.valueOf(properties.getBaseScore());
        score = score.add(incomeBonus(request.getMonthlyIncome()));
        score = score.add(ageBonus(request.getAge()));
        score = score.add(workYearBonus(defaultInt(request.getWorkYears())));
        score = score.add(historicalLoanBonus(defaultInt(historicalLoanCount)));
        score = score.subtract(properties.getOverduePenalty().multiply(BigDecimal.valueOf(defaultInt(request.getOverdueCount()))));
        score = score.subtract(properties.getDebtRatioPenaltyWeight().multiply(debtRatio));
        int rounded = score.setScale(0, RoundingMode.HALF_UP).intValue();
        return Math.max(0, Math.min(100, rounded));
    }

    private BigDecimal incomeBonus(BigDecimal monthlyIncome) {
        BigDecimal income = monthlyIncome == null ? BigDecimal.ZERO : monthlyIncome;
        if (properties.getIncomeUnit().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal raw = income.divide(properties.getIncomeUnit(), 4, RoundingMode.HALF_UP)
                .multiply(properties.getIncomeWeight());
        return raw.min(BigDecimal.valueOf(properties.getIncomeMaxBonus()));
    }

    private BigDecimal ageBonus(Integer age) {
        if (age == null || age <= 0) {
            return BigDecimal.ZERO;
        }
        int distance = Math.abs(age - properties.getIdealAge());
        int base = Math.max(0, properties.getAgeMaxBonus() - distance);
        return BigDecimal.valueOf(base).multiply(properties.getAgeWeight())
                .min(BigDecimal.valueOf(properties.getAgeMaxBonus()));
    }

    private BigDecimal workYearBonus(Integer workYears) {
        return BigDecimal.valueOf(Math.max(0, workYears))
                .multiply(properties.getWorkYearWeight())
                .min(BigDecimal.valueOf(properties.getWorkYearMaxBonus()));
    }

    private BigDecimal historicalLoanBonus(Integer historicalLoanCount) {
        return BigDecimal.valueOf(Math.max(0, historicalLoanCount))
                .multiply(properties.getHistoricalLoanWeight())
                .min(BigDecimal.valueOf(properties.getHistoricalLoanMaxBonus()));
    }

    private String resolveCreditLevel(int creditScore) {
        if (creditScore >= 90) {
            return "A";
        }
        if (creditScore >= 75) {
            return "B";
        }
        if (creditScore >= 60) {
            return "C";
        }
        return "D";
    }

    private void validateRequest(CreditAssessmentRequest request) {
        if (request == null || request.getAccountId() == null) {
            throw new IllegalArgumentException("账户ID不能为空");
        }
        if (request.getMonthlyIncome() == null || request.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("月收入必须大于0");
        }
        if (request.getAge() == null || request.getAge() <= 0) {
            throw new IllegalArgumentException("年龄必须大于0");
        }
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}

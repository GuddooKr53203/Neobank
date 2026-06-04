package com.neobank.service;

import com.neobank.dto.*;
import com.neobank.entity.*;
import com.neobank.repository.LoanAccountRepository;
import com.neobank.repository.LoanApplicationRepository;
import com.neobank.repository.LoanProductRepository;
import com.neobank.repository.LoanRepaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanService {

    private final LoanProductRepository loanProductRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final LoanAccountRepository loanAccountRepository;
    private final LoanRepaymentRepository loanRepaymentRepository;
    private final CurrentUserService currentUserService;

    public LoanService(LoanProductRepository loanProductRepository,
                       LoanApplicationRepository loanApplicationRepository,
                       LoanAccountRepository loanAccountRepository,
                       LoanRepaymentRepository loanRepaymentRepository,
                       CurrentUserService currentUserService) {
        this.loanProductRepository = loanProductRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.loanAccountRepository = loanAccountRepository;
        this.loanRepaymentRepository = loanRepaymentRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public LoanProductResponse createLoanProduct(LoanProductRequest request) {
        validateProductRequest(request);

        LoanProduct product = new LoanProduct();
        product.setProductName(request.productName().trim());
        product.setMinAmount(request.minAmount().setScale(2, RoundingMode.HALF_UP));
        product.setMaxAmount(request.maxAmount().setScale(2, RoundingMode.HALF_UP));
        product.setAnnualInterestRate(request.annualInterestRate().setScale(4, RoundingMode.HALF_UP));
        product.setAllowedTenures(normalizedTenures(request.allowedTenures()));

        return toProductResponse(loanProductRepository.save(product));
    }

    @Transactional
    public LoanProductResponse updateLoanProduct(Long loanProductId, LoanProductRequest request) {
        validateProductRequest(request);

        LoanProduct product = loanProductRepository.findById(loanProductId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan product not found"));

        product.setProductName(request.productName().trim());
        product.setMinAmount(request.minAmount().setScale(2, RoundingMode.HALF_UP));
        product.setMaxAmount(request.maxAmount().setScale(2, RoundingMode.HALF_UP));
        product.setAnnualInterestRate(request.annualInterestRate().setScale(4, RoundingMode.HALF_UP));
        product.setAllowedTenures(normalizedTenures(request.allowedTenures()));

        return toProductResponse(loanProductRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<LoanProductResponse> listLoanProducts() {
        return loanProductRepository.findAll().stream().map(this::toProductResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanProductResponse getLoanProduct(Long productId) {
        LoanProduct product = loanProductRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan product not found"));
        return toProductResponse(product);
    }

    @Transactional
    public LoanApplicationResponse apply(LoanApplicationRequest request) {
        User me = currentUserService.getCurrentUser();

        if (me.getRole() != User.Role.CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only customers can apply for loans");
        }

        LoanProduct product = loanProductRepository.findById(request.loanProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid loan product"));

        validateApplicationAgainstProduct(request, product);

        boolean duplicatePending = loanApplicationRepository.existsByUser_IdAndLoanProduct_IdAndStatus(
                me.getId(),
                product.getId(),
                LoanApplicationStatus.PENDING
        );

        if (duplicatePending) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A pending application already exists for this loan product");
        }

        LoanApplication app = new LoanApplication();
        app.setUser(me);
        app.setLoanProduct(product);
        app.setRequestedAmount(request.requestedAmount().setScale(2, RoundingMode.HALF_UP));
        app.setRequestedTenureMonths(request.requestedTenureMonths());
        app.setStatus(LoanApplicationStatus.PENDING);

        return toApplicationResponse(loanApplicationRepository.save(app));
    }

    @Transactional
    public LoanApplicationResponse decide(Long loanApplicationId, LoanDecisionRequest request) {
        LoanApplication app = loanApplicationRepository.findById(loanApplicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan application not found"));

        if (app.getStatus() != LoanApplicationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Loan application has already been actioned");
        }

        app.setAdminRemarks(request.adminRemarks());
        app.setDecidedAt(LocalDateTime.now());

        if (request.decision() == LoanDecision.REJECTED) {
            app.setStatus(LoanApplicationStatus.REJECTED);
            return toApplicationResponse(loanApplicationRepository.save(app));
        }

        app.setStatus(LoanApplicationStatus.APPROVED);
        LoanApplication saved = loanApplicationRepository.save(app);
        createLoanAccountAndSchedule(saved);
        return toApplicationResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> listMyApplications() {
        User me = currentUserService.getCurrentUser();
        return loanApplicationRepository.findByUser_IdOrderByCreatedAtDesc(me.getId())
                .stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> listPendingApplications() {
        return loanApplicationRepository.findByStatusOrderByCreatedAtAsc(LoanApplicationStatus.PENDING)
                .stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> listAdminApplications(LoanApplicationStatus status) {
        List<LoanApplication> applications = status == null
                ? loanApplicationRepository.findAllByOrderByCreatedAtDesc()
                : loanApplicationRepository.findByStatusOrderByCreatedAtDesc(status);

        return applications.stream().map(this::toApplicationResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanAccountResponse> listMyLoanAccounts() {
        User me = currentUserService.getCurrentUser();
        return loanAccountRepository.findByUser_IdOrderByCreatedAtDesc(me.getId())
                .stream()
                .map(this::toLoanAccountResponse)
                .toList();
    }

    @Transactional
    public List<LoanRepaymentResponse> getRepayments(Long loanAccountId) {
        return getRepayments(loanAccountId, null, null, null);
    }

    @Transactional
    public List<LoanRepaymentResponse> getRepayments(Long loanAccountId,
                                                     LoanRepaymentStatus status,
                                                     Integer page,
                                                     Integer size) {
        LoanAccount account = loanAccountRepository.findById(loanAccountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan account not found"));

        User me = currentUserService.getCurrentUser();
        if (me.getRole() != User.Role.ADMIN && !account.getUser().getId().equals(me.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden");
        }

        boolean usePagination = page != null || size != null;
        if (usePagination) {
            int resolvedPage = page == null || page < 0 ? 0 : page;
            int resolvedSize = size == null || size <= 0 ? 20 : Math.min(size, 200);
            Pageable pageable = PageRequest.of(resolvedPage, resolvedSize);

            Page<LoanRepayment> repaymentPage = status == null
                    ? loanRepaymentRepository.findByLoanAccount_IdOrderByInstallmentNumberAsc(loanAccountId, pageable)
                    : loanRepaymentRepository.findByLoanAccount_IdAndPaymentStatusOrderByInstallmentNumberAsc(loanAccountId, status, pageable);

            List<LoanRepayment> normalized = normalizeOverdueStatuses(repaymentPage.getContent());
            return normalized.stream().map(this::toRepaymentResponse).toList();
        }

        List<LoanRepayment> repayments = loanRepaymentRepository.findByLoanAccount_IdOrderByInstallmentNumberAsc(loanAccountId);
        if (status != null) {
            repayments = repayments.stream()
                    .filter(r -> r.getPaymentStatus() == status)
                    .toList();
        }
        List<LoanRepayment> normalized = normalizeOverdueStatuses(repayments);
        return normalized.stream().map(this::toRepaymentResponse).toList();
    }

    @Transactional
    public LoanRepaymentResponse markRepaymentPaid(Long loanAccountId, Long repaymentId) {
        LoanAccount account = loanAccountRepository.findById(loanAccountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan account not found"));

        User me = currentUserService.getCurrentUser();
        if (me.getRole() != User.Role.ADMIN && !account.getUser().getId().equals(me.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden");
        }

        LoanRepayment repayment = loanRepaymentRepository.findByIdAndLoanAccount_Id(repaymentId, loanAccountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan repayment not found"));

        if (repayment.getPaymentStatus() == LoanRepaymentStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Repayment installment already paid");
        }

        repayment.setPaymentStatus(LoanRepaymentStatus.PAID);
        repayment.setPaidAt(LocalDateTime.now());
        return toRepaymentResponse(loanRepaymentRepository.save(repayment));
    }

    private List<LoanRepayment> normalizeOverdueStatuses(List<LoanRepayment> repayments) {
        LocalDate today = LocalDate.now();
        boolean updated = false;

        for (LoanRepayment repayment : repayments) {
            if (repayment.getPaymentStatus() == LoanRepaymentStatus.PENDING
                    && repayment.getDueDate().isBefore(today)) {
                repayment.setPaymentStatus(LoanRepaymentStatus.OVERDUE);
                updated = true;
            }
        }

        if (updated) {
            loanRepaymentRepository.saveAll(repayments);
        }

        return repayments;
    }

    private void createLoanAccountAndSchedule(LoanApplication application) {
        BigDecimal principal = application.getRequestedAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal annualRate = application.getLoanProduct().getAnnualInterestRate();
        int tenure = application.getRequestedTenureMonths();

        BigDecimal emi = LoanEmiCalculator.calculateMonthlyEmi(principal, annualRate, tenure);

        LoanAccount account = new LoanAccount();
        account.setUser(application.getUser());
        account.setLoanApplication(application);
        account.setPrincipalAmount(principal);
        account.setAnnualInterestRate(annualRate);
        account.setTenureMonths(tenure);
        account.setEmiAmount(emi);
        account.setStartDate(LocalDate.now());

        LoanAccount savedAccount = loanAccountRepository.save(account);

        List<LoanRepayment> schedule = buildSchedule(savedAccount);
        loanRepaymentRepository.saveAll(schedule);
    }

    private List<LoanRepayment> buildSchedule(LoanAccount account) {
        List<LoanRepayment> repayments = new ArrayList<>();

        BigDecimal monthlyRate = LoanEmiCalculator.monthlyRate(account.getAnnualInterestRate());
        BigDecimal balance = account.getPrincipalAmount();
        BigDecimal standardEmi = account.getEmiAmount();
        LocalDate start = account.getStartDate();

        for (int installmentNo = 1; installmentNo <= account.getTenureMonths(); installmentNo++) {
            BigDecimal interest = balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalComponent = standardEmi.subtract(interest).setScale(2, RoundingMode.HALF_UP);
            BigDecimal installmentEmi = standardEmi;

            if (installmentNo == account.getTenureMonths()) {
                principalComponent = balance.setScale(2, RoundingMode.HALF_UP);
                installmentEmi = principalComponent.add(interest).setScale(2, RoundingMode.HALF_UP);
            } else if (principalComponent.compareTo(balance) > 0) {
                principalComponent = balance.setScale(2, RoundingMode.HALF_UP);
                installmentEmi = principalComponent.add(interest).setScale(2, RoundingMode.HALF_UP);
            }

            LoanRepayment repayment = new LoanRepayment();
            repayment.setLoanAccount(account);
            repayment.setInstallmentNumber(installmentNo);
            repayment.setDueDate(start.plusMonths(installmentNo));
            repayment.setEmiAmount(installmentEmi);
            repayment.setPrincipalComponent(principalComponent);
            repayment.setInterestComponent(interest);
            repayment.setPaymentStatus(LoanRepaymentStatus.PENDING);
            repayments.add(repayment);

            balance = balance.subtract(principalComponent).setScale(2, RoundingMode.HALF_UP);
        }

        return repayments;
    }

    private void validateProductRequest(LoanProductRequest request) {
        if (request.minAmount().compareTo(request.maxAmount()) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum amount must be less than maximum amount");
        }

        if (request.annualInterestRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Annual interest rate must be greater than zero");
        }

        List<Integer> tenures = normalizedTenures(request.allowedTenures());
        if (tenures.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one valid tenure is required");
        }
    }

    private void validateApplicationAgainstProduct(LoanApplicationRequest request, LoanProduct product) {
        BigDecimal requested = request.requestedAmount();

        if (requested.compareTo(product.getMinAmount()) < 0 || requested.compareTo(product.getMaxAmount()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Requested amount is outside allowed product limits");
        }

        if (!product.getAllowedTenures().contains(request.requestedTenureMonths())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Requested tenure is not allowed for this product");
        }
    }

    private List<Integer> normalizedTenures(List<Integer> input) {
        return input.stream()
                .filter(t -> t != null && t > 0)
                .distinct()
                .sorted()
                .toList();
    }

    private LoanProductResponse toProductResponse(LoanProduct p) {
        return new LoanProductResponse(
                p.getId(),
                p.getProductName(),
                p.getMinAmount(),
                p.getMaxAmount(),
                p.getAnnualInterestRate(),
                p.getAllowedTenures(),
                p.getCreatedAt()
        );
    }

    private LoanApplicationResponse toApplicationResponse(LoanApplication a) {
        Long loanAccountId = a.getLoanAccount() != null ? a.getLoanAccount().getId() : null;
        return new LoanApplicationResponse(
                a.getId(),
                a.getUser().getId(),
                a.getLoanProduct().getId(),
                a.getLoanProduct().getProductName(),
                a.getRequestedAmount(),
                a.getRequestedTenureMonths(),
                a.getStatus(),
                a.getAdminRemarks(),
                a.getCreatedAt(),
                a.getDecidedAt(),
                loanAccountId
        );
    }

    private LoanAccountResponse toLoanAccountResponse(LoanAccount a) {
        return new LoanAccountResponse(
                a.getId(),
                a.getLoanApplication().getId(),
                a.getPrincipalAmount(),
                a.getAnnualInterestRate(),
                a.getTenureMonths(),
                a.getEmiAmount(),
                a.getStartDate(),
                a.getCreatedAt()
        );
    }

    private LoanRepaymentResponse toRepaymentResponse(LoanRepayment r) {
        return new LoanRepaymentResponse(
                r.getId(),
                r.getInstallmentNumber(),
                r.getDueDate(),
                r.getEmiAmount(),
                r.getPrincipalComponent(),
                r.getInterestComponent(),
                r.getPaymentStatus()
        );
    }
}

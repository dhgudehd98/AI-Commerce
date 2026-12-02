package com.sh.aicommerce.entity;

import com.sh.aicommerce.common.exception.payment.PaymentException;
import com.sh.aicommerce.enums.payment.*;
import com.sh.aicommerce.payment.dto.request.PaymentRequestDto;
import com.sh.aicommerce.toss.dto.payment.request.TossPaymentRequestDto;
import com.sh.aicommerce.toss.dto.response.TossPaymentRequestHistoryResponseDto;
import com.sh.aicommerce.toss.dto.response.TossPaymentSuccessResponseDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Orders order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    private String provider;

    private String cardCode;
    @Enumerated(EnumType.STRING)
    private CardCompany cardCompany;

    private Integer installmentMonths; // 0 || 1 -> 일시불 , 그 외 할부

    private Long savedCardId;
    private Long savedAccountId;

    @Column(nullable = false)
    private String paymentProvider;

    @Column(nullable = false)
    private String paymentMethodLabel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private Integer amount;

    private String transactionKey;
    @Column(unique = true)
    private String paymentKey; // 결제사(PG)가 발급하는 결제 건의 식별자

    private String approvedNumber; // 승인번호

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime paidAt;

    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean compensationRequired;

    public void requireCompensation() {
        this.compensationRequired = true;
    }

    private String failReason; // 토스 결제 실패 사유 추가

    public static Payment createPayment(PaymentRequestDto dto, Integer totalPrice) {
        Payment payment = new Payment();
        payment.paymentMethod = dto.getPaymentMethod();
        payment.status = PaymentStatus.READY;
        payment.amount = totalPrice;
        payment.createdAt = LocalDateTime.now();
        payment.updatedAt = LocalDateTime.now();

        if (dto.getPaymentMethod() == PaymentMethod.SAVED_CARD) {
            payment.savedCardId = dto.getSavedCardId();
            payment.paymentProvider = "PG_BILLING_CARD";
            payment.paymentMethodLabel = "등록 카드 간편결제";
            return payment;
        }

        if (dto.getPaymentMethod() == PaymentMethod.SAVED_ACCOUNT) {
            payment.savedAccountId = dto.getSavedAccountId();
            payment.paymentProvider = "PG_BILLING_ACCOUNT";
            payment.paymentMethodLabel = "등록 계좌 간편결제";
            return payment;
        }

        if (dto.getPaymentMethod() == PaymentMethod.TOSS) {
            payment.paymentProvider = "TOSS_PAYMENTS";
            payment.paymentMethodLabel = "토스페이먼츠 일반결제";

            return payment;

        }

        return payment;
    }
    // 결제 관련 상태 값 변경 - 자동Billing(카드 / 계좌)
    public void updatePaymentStatusToProcessingByBilling() {
        if(this.status == PaymentStatus.PAID)
            throw new PaymentException("결제 승인 가능한 상태가 아닙니다.");
        this.status = PaymentStatus.PROCESSING;
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePaymentByBillingCard(TossPaymentSuccessResponseDto response) {
        if (response == null) {
            throw new PaymentException("토스 결제 승인 응답이 존재하지 않습니다.");
        }
        if (!"DONE".equals(response.getStatus())) {
            throw new PaymentException("토스 자동결제 승인이 완료되지 않았 습니다.");
        }

        this.paidAt = LocalDateTime.now();
        this.paymentKey = response.getPaymentKey();
        this.provider = response.getMethod(); // "카드"
        this.approvedNumber = response.getCard().getApproveNo();
        this.cardCode = response.getCard().getIssuerCode();
        this.cardCompany = CardCompany.fromCode(response.getCard().getIssuerCode());
        this.installmentMonths = response.getCard().getInstallmentPlanMonths();
        this.updatedAt = LocalDateTime.now();
        this.status = PaymentStatus.PAID;
        this.transactionKey = response.getLastTransactionKey();
    }

    public void updatePaymentByBillingCard(TossPaymentRequestHistoryResponseDto response) {
        if (response == null) {
            throw new PaymentException("토스 결제 승인 응답이 존재하지 않습니다.");
        }
        if (!"DONE".equals(response.getStatus())) {
            throw new PaymentException("토스 자동결제 승인이 완료되지 않았 습니다.");
        }

        this.paidAt = response.getApprovedAt().toLocalDateTime();
        this.paymentKey = response.getPaymentKey();
        this.provider = response.getMethod(); // "카드"
        this.approvedNumber = response.getCard().getApproveNo();
        this.cardCode = response.getCard().getIssuerCode();
        this.cardCompany = CardCompany.fromCode(response.getCard().getIssuerCode());
        this.installmentMonths = response.getCard().getInstallmentPlanMonths();
        this.updatedAt = LocalDateTime.now();
        this.status = PaymentStatus.PAID;
        this.transactionKey = response.getLastTransactionKey();
    }

    // 결제 관련 상태 값 변경 - 토스 위젯 결제
    public void updatePaymentStatusToProcessingByWidget(String paymentKey) {
        if (this.status != PaymentStatus.READY) {
            throw new PaymentException("결제 승인 가능한 상태가 아닙니다.");
        }
        this.paymentKey = paymentKey;
        this.updatedAt = LocalDateTime.now();
        this.status = PaymentStatus.PROCESSING;
    }


    public void updateCardPaymentByTossWidget(TossPaymentRequestDto request, TossPaymentSuccessResponseDto response) {
        if (response == null) {
            throw new PaymentException("토스 결제 승인 응답이 존재하지 않습니다.");
        }

        if (response.getCard() == null) {
            throw new PaymentException("카드 결제 승인 정보가 존재하지 않습니다.");
        }

        if (!"DONE".equals(response.getStatus())) {
            throw new PaymentException("토스 결제 승인이 완료되지 않았 습니다.");
        }

        this.paidAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.provider = response.getMethod();
        this.approvedNumber = response.getCard().getApproveNo();
        this.paymentKey = request.getPaymentKey();
        this.cardCode = response.getCard().getIssuerCode();
        this.cardCompany =
                CardCompany.fromCode(response.getCard().getIssuerCode());
        this.status = PaymentStatus.PAID;
        this.installmentMonths =
                response.getCard().getInstallmentPlanMonths();
    }

    public void updateEasyPaymentByTossWidget(TossPaymentRequestDto request, TossPaymentSuccessResponseDto response) {
        this.paidAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.paymentKey = request.getPaymentKey();
        this.provider = response.getEasyPay().getProvider();
        this.status = PaymentStatus.PAID;
    }




    public void setOrder(Orders orders) {
        this.order = orders;
    }

    public void updateStatusToRejected(String failReason) {
        this.status = PaymentStatus.PAYMENT_REJECTED;
        this.updatedAt = LocalDateTime.now();
        this.failReason = failReason;

    }

    public void updateCancelStatus() {

        if(this.status == PaymentStatus.CANCELED) return ;
        if (this.status != PaymentStatus.PAID) {
            throw new PaymentException("결제가 완료된 건만 취소 완료로 변경할 수 있습니다.");
        }
        this.status = PaymentStatus.CANCELED;
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePaymentStatusToCancelFailed() {
        if(this.status != PaymentStatus.PAID)
            throw new PaymentException("결제가 완료된 건만 취소 실패로 변경할 수 있습니다.");
        this.updatedAt = LocalDateTime.now();
        this.status = PaymentStatus.CANCEL_FAILED;
    }

    public void updateStatusToUnknown(String failReason) {
        this.failReason = failReason;
        this.updatedAt = LocalDateTime.now();
        this.status = PaymentStatus.UNKNOWN;
    }

    public void updateStatusToPaymentFailed() {
        this.status = PaymentStatus.PAYMENT_FAILED;
    }

    public void updatePaymentStatusToCanceled() {
        this.status = PaymentStatus.CANCELED;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateStatusToCompensationPending() {
        this.status = PaymentStatus.COMPENSATION_PENDING;
        this.updatedAt = LocalDateTime.now();
    }

    /** 보상 취소를 위한 승인 사실만 기록합니다. 주문 완료·출고는 생성하지 않습니다. */
    public void recordApprovalForCompensation(TossPaymentRequestHistoryResponseDto response) {
        this.paymentKey = response.getPaymentKey();
        this.paidAt = response.getApprovedAt().toLocalDateTime();
        this.provider = response.getMethod();
        this.status = PaymentStatus.PAID;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateStatusToUserAbandoned(String message) {
        this.status = PaymentStatus.USER_ABORTED;
        this.failReason = message;
        this.updatedAt = LocalDateTime.now();
    }
}

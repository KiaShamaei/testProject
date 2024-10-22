package ir.rahgozin.loan.retail.utils.mockhandler;

import java.math.RoundingMode;
import java.time.ZonedDateTime;

import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineResponseDto;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditStateScoreDto;
import ir.rahgozin.loan.retail.client.creditengine.model.LoanProductCreditStateDto;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.*;

@Profile("test")
public class CreditEngineMockHandler {

    public CreditEngineResponseDto getConditionCreditState(CreditEngineResponseDto.CreditStateScoreStatus status) {
        CreditEngineResponseDto responseDto = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto = new CreditStateScoreDto();
        stateScoreDto.setReason("vip");
        stateScoreDto.setStatus(status);
        responseDto.setState(stateScoreDto);
        responseDto.setAllocationCount(1);
        responseDto.setWhitelistCount(1);
        responseDto.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto = new LoanProductCreditStateDto();
        loanProductCreditStateDto.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto.setKey("user_passed");
        loanProductCreditStateDto.setValue("true");
        responseDto.setCheckList(List.of(loanProductCreditStateDto));
        return responseDto;
    }

    public CreditEngineResponseDto mockWaitingCreditState() {
        CreditEngineResponseDto responseDto = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto = new CreditStateScoreDto();
        stateScoreDto.setReason("pending_whitelist");
        stateScoreDto.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.WAITING);
        responseDto.setState(stateScoreDto);
        responseDto.setAllocationCount(2);
        responseDto.setWhitelistCount(1);
        responseDto.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        responseDto.setMinLevelAmount(BigDecimal.valueOf(10000000));
        return responseDto;
    }

    public static List<CreditEngineResponseDto> mockInProgressCreditStates() {
        ArrayList<CreditEngineResponseDto> creditEngineResponseDtos = new ArrayList<>();

        CreditEngineResponseDto response1 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto1 = new CreditStateScoreDto();
        stateScoreDto1.setReason("0_step_passed_current_step_pass");
        stateScoreDto1.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        response1.setState(stateScoreDto1);
        response1.setAllocationCount(0);
        response1.setWhitelistCount(1);
        response1.setCurrentStepAmount(BigDecimal.valueOf(100000000));
        response1.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response1.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response1.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto1_1 = new LoanProductCreditStateDto();
        loanProductCreditStateDto1_1.setStatus(LoanProductCreditStateDto.Status.INPROGRESS);
        loanProductCreditStateDto1_1.setKey("تیر");
        loanProductCreditStateDto1_1.setValue("80000000");
        LoanProductCreditStateDto loanProductCreditStateDto2_1 = new LoanProductCreditStateDto();
        loanProductCreditStateDto2_1.setStatus(LoanProductCreditStateDto.Status.PENDING);
        loanProductCreditStateDto2_1.setKey("مرداد");
        loanProductCreditStateDto2_1.setValue("آغاز نشده");
        LoanProductCreditStateDto loanProductCreditStateDto3_1 = new LoanProductCreditStateDto();
        loanProductCreditStateDto3_1.setStatus(LoanProductCreditStateDto.Status.PENDING);
        loanProductCreditStateDto3_1.setKey("شهریور");
        loanProductCreditStateDto3_1.setValue("آغاز نشده");
        response1.setCheckList(List.of(loanProductCreditStateDto1_1, loanProductCreditStateDto2_1, loanProductCreditStateDto3_1));
        creditEngineResponseDtos.add(response1);

        CreditEngineResponseDto response2 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto2 = new CreditStateScoreDto();
        stateScoreDto2.setReason("0_step_passed_current_step_not_pass");
        stateScoreDto2.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        response2.setState(stateScoreDto2);
        response2.setAllocationCount(0);
        response2.setWhitelistCount(1);
        response2.setCurrentStepAmount(BigDecimal.valueOf(100000000));
        response2.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response2.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response2.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto1_2 = new LoanProductCreditStateDto();
        loanProductCreditStateDto1_2.setStatus(LoanProductCreditStateDto.Status.INPROGRESS);
        loanProductCreditStateDto1_2.setKey("تیر");
        loanProductCreditStateDto1_2.setValue("10000000");
        LoanProductCreditStateDto loanProductCreditStateDto2_2 = new LoanProductCreditStateDto();
        loanProductCreditStateDto2_2.setStatus(LoanProductCreditStateDto.Status.PENDING);
        loanProductCreditStateDto2_2.setKey("مرداد");
        loanProductCreditStateDto2_2.setValue("آغاز نشده");
        LoanProductCreditStateDto loanProductCreditStateDto3_2 = new LoanProductCreditStateDto();
        loanProductCreditStateDto3_2.setStatus(LoanProductCreditStateDto.Status.PENDING);
        loanProductCreditStateDto3_2.setKey("شهریور");
        loanProductCreditStateDto3_2.setValue("آغاز نشده");
        response2.setCheckList(List.of(loanProductCreditStateDto1_2, loanProductCreditStateDto2_2, loanProductCreditStateDto3_2));
        creditEngineResponseDtos.add(response2);

        CreditEngineResponseDto response3 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto3 = new CreditStateScoreDto();
        stateScoreDto3.setReason("1_step_passed_current_step_pass");
        stateScoreDto3.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        response3.setState(stateScoreDto3);
        response3.setAllocationCount(0);
        response3.setWhitelistCount(1);
        response3.setCurrentStepAmount(BigDecimal.valueOf(100000000));
        response3.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response3.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response3.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto1_3 = new LoanProductCreditStateDto();
        loanProductCreditStateDto1_3.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto1_3.setKey("تیر");
        loanProductCreditStateDto1_3.setValue("80000000");
        LoanProductCreditStateDto loanProductCreditStateDto2_3 = new LoanProductCreditStateDto();
        loanProductCreditStateDto2_3.setStatus(LoanProductCreditStateDto.Status.INPROGRESS);
        loanProductCreditStateDto2_3.setKey("مرداد");
        loanProductCreditStateDto2_3.setValue("50000000");
        LoanProductCreditStateDto loanProductCreditStateDto3_3 = new LoanProductCreditStateDto();
        loanProductCreditStateDto3_3.setStatus(LoanProductCreditStateDto.Status.PENDING);
        loanProductCreditStateDto3_3.setKey("شهریور");
        loanProductCreditStateDto3_3.setValue("آغاز نشده");
        response3.setCheckList(List.of(loanProductCreditStateDto1_3, loanProductCreditStateDto2_3, loanProductCreditStateDto3_3));
        creditEngineResponseDtos.add(response3);

        CreditEngineResponseDto response4 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto4 = new CreditStateScoreDto();
        stateScoreDto4.setReason("1_step_passed_current_step_not_pass");
        stateScoreDto4.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        response4.setState(stateScoreDto4);
        response4.setAllocationCount(0);
        response4.setWhitelistCount(1);
        response4.setCurrentStepAmount(BigDecimal.valueOf(100000000));
        response4.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response4.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response4.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto1_4 = new LoanProductCreditStateDto();
        loanProductCreditStateDto1_4.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto1_4.setKey("تیر");
        loanProductCreditStateDto1_4.setValue("80000000");
        LoanProductCreditStateDto loanProductCreditStateDto2_4 = new LoanProductCreditStateDto();
        loanProductCreditStateDto2_4.setStatus(LoanProductCreditStateDto.Status.INPROGRESS);
        loanProductCreditStateDto2_4.setKey("مرداد");
        loanProductCreditStateDto2_4.setValue("10000000");
        LoanProductCreditStateDto loanProductCreditStateDto3_4 = new LoanProductCreditStateDto();
        loanProductCreditStateDto3_4.setStatus(LoanProductCreditStateDto.Status.PENDING);
        loanProductCreditStateDto3_4.setKey("شهریور");
        loanProductCreditStateDto3_4.setValue("آغاز نشده");
        response4.setCheckList(List.of(loanProductCreditStateDto1_4, loanProductCreditStateDto2_4, loanProductCreditStateDto3_4));
        creditEngineResponseDtos.add(response4);

        CreditEngineResponseDto response5 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto5 = new CreditStateScoreDto();
        stateScoreDto5.setReason("2_step_passed_current_step_pass");
        stateScoreDto5.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        response5.setState(stateScoreDto5);
        response5.setAllocationCount(0);
        response5.setWhitelistCount(1);
        response5.setCurrentStepAmount(BigDecimal.valueOf(100000000));
        response5.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response5.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response5.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto1_5 = new LoanProductCreditStateDto();
        loanProductCreditStateDto1_5.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto1_5.setKey("تیر");
        loanProductCreditStateDto1_5.setValue("80000000");
        LoanProductCreditStateDto loanProductCreditStateDto2_5 = new LoanProductCreditStateDto();
        loanProductCreditStateDto2_5.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto2_5.setKey("مرداد");
        loanProductCreditStateDto2_5.setValue("50000000");
        LoanProductCreditStateDto loanProductCreditStateDto3_5 = new LoanProductCreditStateDto();
        loanProductCreditStateDto3_5.setStatus(LoanProductCreditStateDto.Status.INPROGRESS);
        loanProductCreditStateDto3_5.setKey("شهریور");
        loanProductCreditStateDto3_5.setValue("50000000");
        response5.setCheckList(List.of(loanProductCreditStateDto1_5, loanProductCreditStateDto2_5, loanProductCreditStateDto3_5));
        creditEngineResponseDtos.add(response5);

        CreditEngineResponseDto response6 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto6 = new CreditStateScoreDto();
        stateScoreDto6.setReason("2_step_passed_current_step_not_pass");
        stateScoreDto6.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.INPROGRESS);
        response6.setState(stateScoreDto6);
        response6.setAllocationCount(0);
        response6.setWhitelistCount(1);
        response6.setCurrentStepAmount(BigDecimal.valueOf(100000000));
        response6.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response6.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response6.setAvailableAmount(BigDecimal.valueOf(100000000));
        LoanProductCreditStateDto loanProductCreditStateDto1_6 = new LoanProductCreditStateDto();
        loanProductCreditStateDto1_6.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto1_6.setKey("تیر");
        loanProductCreditStateDto1_6.setValue("80000000");
        LoanProductCreditStateDto loanProductCreditStateDto2_6 = new LoanProductCreditStateDto();
        loanProductCreditStateDto2_6.setStatus(LoanProductCreditStateDto.Status.PASSED);
        loanProductCreditStateDto2_6.setKey("مرداد");
        loanProductCreditStateDto2_6.setValue("50000000");
        LoanProductCreditStateDto loanProductCreditStateDto3_6 = new LoanProductCreditStateDto();
        loanProductCreditStateDto3_6.setStatus(LoanProductCreditStateDto.Status.INPROGRESS);
        loanProductCreditStateDto3_6.setKey("شهریور");
        loanProductCreditStateDto3_6.setValue("1000000");
        response6.setCheckList(List.of(loanProductCreditStateDto1_6, loanProductCreditStateDto2_6, loanProductCreditStateDto3_6));
        creditEngineResponseDtos.add(response6);
        return creditEngineResponseDtos;
    }


    public static List<CreditEngineResponseDto> mockCompletedCreditStates(int allocationCount) {
        ArrayList<CreditEngineResponseDto> creditEngineResponseDtos = new ArrayList<>();

        CreditEngineResponseDto response1 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto1 = new CreditStateScoreDto();
        stateScoreDto1.setReason("step_pass");
        stateScoreDto1.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED);
        response1.setState(stateScoreDto1);
        response1.setAllocationCount(allocationCount);
        response1.setWhitelistCount(1);
        response1.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response1.setMinLevelAmount(BigDecimal.valueOf(10000000));
        if (allocationCount < 1) {
            LoanProductCreditStateDto loanProductCreditStateDto1_1 = new LoanProductCreditStateDto();
            loanProductCreditStateDto1_1.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto1_1.setKey("تیر");
            loanProductCreditStateDto1_1.setValue("80000000");
            LoanProductCreditStateDto loanProductCreditStateDto2_1 = new LoanProductCreditStateDto();
            loanProductCreditStateDto2_1.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto2_1.setKey("مرداد");
            loanProductCreditStateDto2_1.setValue("10000000");
            LoanProductCreditStateDto loanProductCreditStateDto3_1 = new LoanProductCreditStateDto();
            loanProductCreditStateDto3_1.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto3_1.setKey("شهریور");
            loanProductCreditStateDto3_1.setValue("80000000");
            response1.setCheckList(List.of(loanProductCreditStateDto1_1, loanProductCreditStateDto2_1, loanProductCreditStateDto3_1));
        }
        creditEngineResponseDtos.add(response1);

        CreditEngineResponseDto response3 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto3 = new CreditStateScoreDto();
        stateScoreDto3.setReason("settlement_loan_by_good_customer");
        stateScoreDto3.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED);
        response3.setState(stateScoreDto3);
        response3.setAllocationCount(allocationCount);
        response3.setWhitelistCount(1);
        response3.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response3.setMinLevelAmount(BigDecimal.valueOf(10000000));
        if (allocationCount < 1) {
            LoanProductCreditStateDto loanProductCreditStateDto1_3 = new LoanProductCreditStateDto();
            loanProductCreditStateDto1_3.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto1_3.setKey("تیر");
            loanProductCreditStateDto1_3.setValue("80000000");
            LoanProductCreditStateDto loanProductCreditStateDto2_3 = new LoanProductCreditStateDto();
            loanProductCreditStateDto2_3.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto2_3.setKey("مرداد");
            loanProductCreditStateDto2_3.setValue("10000000");
            LoanProductCreditStateDto loanProductCreditStateDto3_3 = new LoanProductCreditStateDto();
            loanProductCreditStateDto3_3.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto3_3.setKey("شهریور");
            loanProductCreditStateDto3_3.setValue("80000000");
            response3.setCheckList(List.of(loanProductCreditStateDto1_3, loanProductCreditStateDto2_3, loanProductCreditStateDto3_3));
        }
        creditEngineResponseDtos.add(response3);

        CreditEngineResponseDto response4 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto4 = new CreditStateScoreDto();
        stateScoreDto4.setReason("pending_whitelist");
        stateScoreDto4.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED);
        response4.setState(stateScoreDto4);
        response4.setAllocationCount(allocationCount);
        response4.setWhitelistCount(1);
        response4.setMaxLevelAmount(BigDecimal.valueOf(100000000));
        response4.setMinLevelAmount(BigDecimal.valueOf(10000000));
        response4.setAvailableAmount(BigDecimal.valueOf(100000000));
        if (allocationCount < 1) {
            LoanProductCreditStateDto loanProductCreditStateDto1_4 = new LoanProductCreditStateDto();
            loanProductCreditStateDto1_4.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto1_4.setKey("تیر");
            loanProductCreditStateDto1_4.setValue("80000000");
            LoanProductCreditStateDto loanProductCreditStateDto2_4 = new LoanProductCreditStateDto();
            loanProductCreditStateDto2_4.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto2_4.setKey("مرداد");
            loanProductCreditStateDto2_4.setValue("10000000");
            LoanProductCreditStateDto loanProductCreditStateDto3_4 = new LoanProductCreditStateDto();
            loanProductCreditStateDto3_4.setStatus(LoanProductCreditStateDto.Status.PASSED);
            loanProductCreditStateDto3_4.setKey("شهریور");
            loanProductCreditStateDto3_4.setValue("80000000");
            response4.setCheckList(List.of(loanProductCreditStateDto1_4, loanProductCreditStateDto2_4, loanProductCreditStateDto3_4));
        }
        creditEngineResponseDtos.add(response4);

        return creditEngineResponseDtos;
    }


    public static List<CreditEngineResponseDto> mockUserBlockCreditStates() {
        ArrayList<CreditEngineResponseDto> creditEngineResponseDtos = new ArrayList<>();

        CreditEngineResponseDto response1 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto1 = new CreditStateScoreDto();
        stateScoreDto1.setReason("bad_user");
        stateScoreDto1.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK);
        response1.setState(stateScoreDto1);
        response1.setMaxLevelAmount(BigDecimal.valueOf(400000000));
        response1.setMinLevelAmount(BigDecimal.valueOf(10000000));
        creditEngineResponseDtos.add(response1);

        CreditEngineResponseDto response2 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto2 = new CreditStateScoreDto();
        stateScoreDto2.setReason("black_list");
        stateScoreDto2.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK);
        response2.setState(stateScoreDto2);
        response2.setMaxLevelAmount(BigDecimal.valueOf(400000000));
        response2.setMinLevelAmount(BigDecimal.valueOf(10000000));
        creditEngineResponseDtos.add(response2);
        return creditEngineResponseDtos;
    }


    public static List<CreditEngineResponseDto> mockLoanBlockCreditStates() {
        ArrayList<CreditEngineResponseDto> creditEngineResponseDtos = new ArrayList<>();

        CreditEngineResponseDto response1 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto3 = new CreditStateScoreDto();
        stateScoreDto3.setReason("whitelist_loan");
        stateScoreDto3.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK);
        response1.setState(stateScoreDto3);
        response1.setMaxLevelAmount(BigDecimal.valueOf(400000000));
        response1.setMinLevelAmount(BigDecimal.valueOf(10000000));
        creditEngineResponseDtos.add(response1);

        CreditEngineResponseDto response2 = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto4 = new CreditStateScoreDto();
        stateScoreDto4.setReason("in_progress_loan");
        stateScoreDto4.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.BLOCK);
        response2.setState(stateScoreDto4);
        response2.setMaxLevelAmount(BigDecimal.valueOf(400000000));
        response2.setMinLevelAmount(BigDecimal.valueOf(10000000));
        creditEngineResponseDtos.add(response2);

        return creditEngineResponseDtos;
    }

    public CreditEngineResponseDto mockVipCreditStates() {
        CreditEngineResponseDto response = new CreditEngineResponseDto();
        CreditStateScoreDto stateScoreDto2 = new CreditStateScoreDto();
        stateScoreDto2.setReason("vip");
        stateScoreDto2.setStatus(CreditEngineResponseDto.CreditStateScoreStatus.COMPLETED);
        response.setState(stateScoreDto2);
        response.setAllocationCount(2);
        response.setWhitelistCount(1);
        response.setAvailableAmount(BigDecimal.valueOf(500000000));
        response.setMaxLevelAmount(BigDecimal.valueOf(500000000));
        response.setMinLevelAmount(BigDecimal.valueOf(10000000));
        return response;
    }

    public static List<CreditEngineCustomerActionDto> mockUserActions(int count, BigDecimal maxAmount) {
        List<CreditEngineCustomerActionDto> userActionDtos = new LinkedList<>();
        Random rand = new Random();
        long max = 0;
        for (int i = 0; i < count; i++) {
            CreditEngineCustomerActionDto actionDto = new CreditEngineCustomerActionDto();
            long randomAmount = rand.nextLong(maxAmount.longValue() - 10000L + 1) + 10000L;
            max += randomAmount;
            if (randomAmount > max) {
                break;
            }
            actionDto.setAmount(BigDecimal.valueOf(randomAmount));
            actionDto.setDescription("Transaction ".concat(String.valueOf(i + 1)));
            actionDto.setEffectiveDate(ZonedDateTime.now());
            actionDto.setReferenceNumber(UUID.randomUUID().toString());
            userActionDtos.add(actionDto);
        }
        return userActionDtos;
    }

    public List<CreditEngineCustomerActionDto> mockUserActions(List<String> referenceNumbers, BigDecimal sumOfAmounts) {
        List<CreditEngineCustomerActionDto> userActionDtos = new LinkedList<>();
        BigDecimal eachTransactionAmount = sumOfAmounts.divide(BigDecimal.valueOf(referenceNumbers.size()), RoundingMode.DOWN);
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (int i = 0; i < referenceNumbers.size(); i++) {
            String id = referenceNumbers.get(i);
            CreditEngineCustomerActionDto actionDto = new CreditEngineCustomerActionDto();
            if (i == referenceNumbers.size() - 1) {
                actionDto.setAmount(sumOfAmounts.subtract(totalAmount));
            } else {
                actionDto.setAmount(eachTransactionAmount);
                totalAmount = totalAmount.add(eachTransactionAmount);
            }
            actionDto.setDescription("Transaction");
            actionDto.setEffectiveDate(ZonedDateTime.now());
            actionDto.setReferenceNumber(id);
            userActionDtos.add(actionDto);
        }

        return userActionDtos;
    }
}

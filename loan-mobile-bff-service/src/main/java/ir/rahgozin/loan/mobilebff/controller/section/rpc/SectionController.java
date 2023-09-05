package ir.rahgozin.loan.mobilebff.controller.section.rpc;

import ir.rahgozin.loan.mobilebff.service.SelfFacadeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import solutions.saman.bluebank.services.GetSectionsResponse;

@RequiredArgsConstructor
@Log4j2
@RestController
@RequestMapping("loan/sections")
public class SectionController {

    final SelfFacadeService selfFacadeService;

    @PostMapping("/get")
    public GetSectionsResponse getTransactionByReferenceNumber() {
        return selfFacadeService.mockSectionList();
    }

}

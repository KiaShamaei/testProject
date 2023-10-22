package ir.rahgozin.loan.mobilebff.controller.section.rpc;

import ir.rahgozin.loan.mobilebff.service.sectioninquiry.SectionInquiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import solutions.saman.bluebank.services.GetSectionsRequest;
import solutions.saman.bluebank.services.GetSectionsResponse;

@RequiredArgsConstructor
@Log4j2
@RestController
@RequestMapping("loan/sections")
public class SectionController {
    final SectionInquiryService sectionInquiryService;

    @PostMapping("get")
    public GetSectionsResponse sectionInquiry(@RequestBody GetSectionsRequest request) {
        return sectionInquiryService.sectionInquiry(request.getContext());
    }

}

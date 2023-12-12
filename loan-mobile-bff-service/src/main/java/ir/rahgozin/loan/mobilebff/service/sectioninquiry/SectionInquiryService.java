package ir.rahgozin.loan.mobilebff.service.sectioninquiry;

import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.services.GetSectionsResponse;

public interface SectionInquiryService {
    GetSectionsResponse sectionInquiry(RequestContext context);
}
